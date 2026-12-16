package com.example.cloud

import android.content.Context
import android.content.SharedPreferences
import com.example.security.VaultCryptoManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class GoogleDriveAutoBackupConfig(
    val enabled: Boolean = false,
    val intervalHours: Int = 24,
    val wifiOnly: Boolean = true,
    val encryptAutoBackup: Boolean = false,
    val hasSavedPassphrase: Boolean = false,
    val drivePermissionGranted: Boolean = false,
    val driveAccountEmail: String = "",
    val lastAutoBackupTimestamp: Long = 0L,
    val lastAutoBackupStatus: String = "", // "", "SUCCESS", "NEEDS_AUTH", "ERROR"
    val lastAutoBackupError: String = ""
) {
    companion object {
        val SUPPORTED_INTERVAL_HOURS = listOf(6, 12, 24, 72, 168)
    }
}

object GoogleDriveBackupPrefs {
    private const val PREFS_NAME = "vaultix_gdrive_auto_backup_v1"
    private const val KEY_ENABLED = "auto_backup_enabled"
    private const val KEY_INTERVAL_HOURS = "auto_backup_interval_hours"
    private const val KEY_WIFI_ONLY = "auto_backup_wifi_only"
    private const val KEY_ENCRYPT_AUTO = "auto_backup_encrypt"
    private const val KEY_PASSPHRASE_ENC = "auto_backup_passphrase_enc"
    private const val KEY_DRIVE_GRANTED = "drive_permission_granted"
    private const val KEY_DRIVE_ACCOUNT_EMAIL = "drive_account_email"
    private const val KEY_LAST_AUTO_TS = "last_auto_backup_ts"
    private const val KEY_LAST_AUTO_STATUS = "last_auto_backup_status"
    private const val KEY_LAST_AUTO_ERROR = "last_auto_backup_error"

    const val STATUS_SUCCESS = "SUCCESS"
    const val STATUS_NEEDS_AUTH = "NEEDS_AUTH"
    const val STATUS_ERROR = "ERROR"

    @Volatile
    private var initialized = false
    private val _configFlow = MutableStateFlow(GoogleDriveAutoBackupConfig())

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun observe(context: Context): StateFlow<GoogleDriveAutoBackupConfig> {
        if (!initialized) {
            synchronized(this) {
                if (!initialized) {
                    _configFlow.value = readConfig(context)
                    initialized = true
                }
            }
        }
        return _configFlow.asStateFlow()
    }

    @Synchronized
    fun readConfig(context: Context): GoogleDriveAutoBackupConfig {
        val p = prefs(context)
        val rawInterval = p.getInt(KEY_INTERVAL_HOURS, 24)
        val normalizedInterval = if (rawInterval in GoogleDriveAutoBackupConfig.SUPPORTED_INTERVAL_HOURS) {
            rawInterval
        } else {
            24
        }
        val savedEnc = p.getString(KEY_PASSPHRASE_ENC, "").orEmpty()
        val hasPassphrase = savedEnc.isNotBlank() &&
            !VaultCryptoManager.decryptSensitiveOrNull(savedEnc).isNullOrBlank()
        val encryptFlag = p.getBoolean(KEY_ENCRYPT_AUTO, false) && hasPassphrase
        val loaded = GoogleDriveAutoBackupConfig(
            enabled = p.getBoolean(KEY_ENABLED, false),
            intervalHours = normalizedInterval,
            wifiOnly = p.getBoolean(KEY_WIFI_ONLY, true),
            encryptAutoBackup = encryptFlag,
            hasSavedPassphrase = hasPassphrase,
            drivePermissionGranted = p.getBoolean(KEY_DRIVE_GRANTED, false),
            driveAccountEmail = p.getString(KEY_DRIVE_ACCOUNT_EMAIL, "").orEmpty().trim(),
            lastAutoBackupTimestamp = p.getLong(KEY_LAST_AUTO_TS, 0L).coerceAtLeast(0L),
            lastAutoBackupStatus = p.getString(KEY_LAST_AUTO_STATUS, "").orEmpty(),
            lastAutoBackupError = p.getString(KEY_LAST_AUTO_ERROR, "").orEmpty()
        )
        _configFlow.value = loaded
        initialized = true
        return loaded
    }

    @Synchronized
    fun updateConfig(
        context: Context,
        transform: (GoogleDriveAutoBackupConfig) -> GoogleDriveAutoBackupConfig
    ): GoogleDriveAutoBackupConfig {
        val current = readConfig(context)
        val nextRaw = transform(current)
        val nextInterval = if (nextRaw.intervalHours in GoogleDriveAutoBackupConfig.SUPPORTED_INTERVAL_HOURS) {
            nextRaw.intervalHours
        } else {
            current.intervalHours
        }
        val next = nextRaw.copy(intervalHours = nextInterval)
        prefs(context).edit()
            .putBoolean(KEY_ENABLED, next.enabled)
            .putInt(KEY_INTERVAL_HOURS, next.intervalHours)
            .putBoolean(KEY_WIFI_ONLY, next.wifiOnly)
            .putBoolean(KEY_ENCRYPT_AUTO, next.encryptAutoBackup && next.hasSavedPassphrase)
            .putBoolean(KEY_DRIVE_GRANTED, next.drivePermissionGranted)
            .putString(KEY_DRIVE_ACCOUNT_EMAIL, next.driveAccountEmail.trim().take(160))
            .putLong(KEY_LAST_AUTO_TS, next.lastAutoBackupTimestamp.coerceAtLeast(0L))
            .putString(KEY_LAST_AUTO_STATUS, next.lastAutoBackupStatus.take(32))
            .putString(KEY_LAST_AUTO_ERROR, next.lastAutoBackupError.take(240))
            .commit()
        _configFlow.value = next
        initialized = true
        return next
    }

    @Synchronized
    fun saveEncryptedPassphrase(context: Context, passphrase: String): GoogleDriveAutoBackupConfig {
        val clean = passphrase.trim()
        val editor = prefs(context).edit()
        if (clean.length >= 6) {
            val encrypted = VaultCryptoManager.encryptSensitive(clean)
            editor.putString(KEY_PASSPHRASE_ENC, encrypted)
                .putBoolean(KEY_ENCRYPT_AUTO, true)
                .commit()
        } else {
            editor.remove(KEY_PASSPHRASE_ENC)
                .putBoolean(KEY_ENCRYPT_AUTO, false)
                .commit()
        }
        return readConfig(context)
    }

    @Synchronized
    fun clearSavedPassphrase(context: Context): GoogleDriveAutoBackupConfig {
        prefs(context).edit()
            .remove(KEY_PASSPHRASE_ENC)
            .putBoolean(KEY_ENCRYPT_AUTO, false)
            .commit()
        return readConfig(context)
    }

    fun readDecryptedPassphrase(context: Context): String {
        val enc = prefs(context).getString(KEY_PASSPHRASE_ENC, "").orEmpty()
        if (enc.isBlank()) return ""
        return VaultCryptoManager.decryptSensitiveOrNull(enc)?.takeIf { it.isNotBlank() }.orEmpty()
    }
}
