package com.example.cloud

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.PreferencesManager
import com.example.data.SessionMetaStore
import java.util.concurrent.TimeUnit

class GoogleDriveAutoBackupWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val config = GoogleDriveBackupPrefs.readConfig(applicationContext)
        if (!config.enabled) {
            return Result.success()
        }

        val authResult = GoogleDriveBackupManager.authorizeDrive(applicationContext)
        val token = when (authResult) {
            is DriveAuthResult.Authorized -> authResult.accessToken
            is DriveAuthResult.NeedsUserConsent -> {
                GoogleDriveBackupPrefs.updateConfig(applicationContext) {
                    it.copy(
                        drivePermissionGranted = false,
                        lastAutoBackupStatus = GoogleDriveBackupPrefs.STATUS_NEEDS_AUTH,
                        lastAutoBackupError = "Google Drive permission required"
                    )
                }
                return Result.success()
            }
            is DriveAuthResult.Failed -> {
                GoogleDriveBackupPrefs.updateConfig(applicationContext) {
                    it.copy(
                        lastAutoBackupStatus = GoogleDriveBackupPrefs.STATUS_ERROR,
                        lastAutoBackupError = authResult.message.take(200)
                    )
                }
                return if (runAttemptCount < 2) Result.retry() else Result.success()
            }
        }

        val passphrase = if (config.encryptAutoBackup) {
            GoogleDriveBackupPrefs.readDecryptedPassphrase(applicationContext)
        } else {
            ""
        }
        val useEncryption = config.encryptAutoBackup && passphrase.length >= 6

        val payloadJson = GoogleDriveBackupManager.buildBackupPayloadFromStorage(
            context = applicationContext,
            passphrase = if (useEncryption) passphrase else ""
        ).getOrElse { err ->
            GoogleDriveBackupPrefs.updateConfig(applicationContext) {
                it.copy(
                    lastAutoBackupStatus = GoogleDriveBackupPrefs.STATUS_ERROR,
                    lastAutoBackupError = (err.localizedMessage ?: "Export error").take(200)
                )
            }
            return Result.retry()
        }

        var uploadRes = GoogleDriveBackupManager.uploadBackupToDrive(
            accessToken = token,
            backupContent = payloadJson,
            isAuto = true,
            isEncrypted = useEncryption
        )

        if (uploadRes.exceptionOrNull() is DriveUnauthorizedException) {
            val retryAuth = GoogleDriveBackupManager.authorizeDrive(applicationContext)
            if (retryAuth is DriveAuthResult.Authorized) {
                uploadRes = GoogleDriveBackupManager.uploadBackupToDrive(
                    accessToken = retryAuth.accessToken,
                    backupContent = payloadJson,
                    isAuto = true,
                    isEncrypted = useEncryption
                )
            }
        }

        return uploadRes.fold(
            onSuccess = {
                val now = System.currentTimeMillis()
                GoogleDriveBackupPrefs.updateConfig(applicationContext) {
                    it.copy(
                        drivePermissionGranted = true,
                        lastAutoBackupTimestamp = now,
                        lastAutoBackupStatus = GoogleDriveBackupPrefs.STATUS_SUCCESS,
                        lastAutoBackupError = ""
                    )
                }
                if (SessionMetaStore.resolveStartupRealm(applicationContext) == SessionMetaStore.REALM_GUEST) {
                    runCatching {
                        PreferencesManager(applicationContext)
                            .updateSettings(commitSync = true) { settings ->
                                settings.copy(lastBackupTimestamp = now)
                            }
                    }
                }
                Result.success()
            },
            onFailure = { err ->
                val isAuthErr = err is DriveUnauthorizedException
                val isApiDisabled = err is DriveApiDisabledException
                GoogleDriveBackupPrefs.updateConfig(applicationContext) {
                    it.copy(
                        drivePermissionGranted = if (isAuthErr) false else it.drivePermissionGranted,
                        lastAutoBackupStatus = if (isAuthErr) {
                            GoogleDriveBackupPrefs.STATUS_NEEDS_AUTH
                        } else {
                            GoogleDriveBackupPrefs.STATUS_ERROR
                        },
                        lastAutoBackupError = if (err is DriveApiDisabledException) {
                            "Google Drive API disabled in project ${err.projectId}. Enable drive.googleapis.com and retry."
                        } else {
                            (err.localizedMessage ?: "Upload failed").take(200)
                        }
                    )
                }
                if (!isAuthErr && !isApiDisabled && runAttemptCount < 2) Result.retry() else Result.success()
            }
        )
    }
}

object GoogleDriveBackupScheduler {
    private const val UNIQUE_WORK_NAME = "vaultix_gdrive_auto_backup_periodic"

    fun syncSchedule(context: Context, config: GoogleDriveAutoBackupConfig) {
        val appCtx = context.applicationContext
        val wm = runCatching { WorkManager.getInstance(appCtx) }.getOrNull() ?: return
        if (!config.enabled || config.intervalHours <= 0) {
            wm.cancelUniqueWork(UNIQUE_WORK_NAME)
            return
        }
        val intervalHours = config.intervalHours.coerceIn(1, 720).toLong()
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(
                if (config.wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED
            )
            .build()

        val request = PeriodicWorkRequestBuilder<GoogleDriveAutoBackupWorker>(
            intervalHours,
            TimeUnit.HOURS
        )
            .setConstraints(constraints)
            .build()

        wm.enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }
}
