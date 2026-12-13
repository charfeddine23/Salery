package com.example.ui.components

import android.app.Activity
import android.content.ClipData
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.core.content.FileProvider
import com.example.cloud.DriveApiDisabledException
import com.example.cloud.DriveAuthResult
import com.example.cloud.DriveBackupFileEntry
import com.example.cloud.DriveUnauthorizedException
import com.example.cloud.GoogleDriveAutoBackupConfig
import com.example.security.StepUpAuthHelper
import com.example.security.VaultCryptoManager
import com.example.ui.i18n.APP_NAME
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.ArabicStrings
import com.example.ui.i18n.formatDate
import com.example.ui.i18n.isolateLtr
import com.example.ui.theme.LiquidGlassTheme
import com.example.ui.theme.solidOver
import com.example.viewmodel.BackupRestoreOutcome
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class PendingDriveAction {
    GRANT_ONLY,
    ENABLE_AUTO,
    UPLOAD_NOW,
    LIST_FILES,
    RESTORE_FILE,
    DELETE_FILE
}

/**
 * Full-featured Google Drive Permissions, Scheduled Auto-Backups, 1-Tap Cloud/Drive Restore,
 * Local SAF JSON Export/Import, and Encrypted Cloud Vault dialog.
 */
@Composable
fun BackupRestoreDialog(
    lastBackupTimestamp: Long,
    requireStepUpAuth: Boolean = false,
    isGoogleSignedIn: Boolean = false,
    googleDriveConfig: GoogleDriveAutoBackupConfig = GoogleDriveAutoBackupConfig(),
    onBeforeExternalFlow: () -> Unit = {},
    onDismiss: () -> Unit,
    onExportBackup: suspend (passphrase: String) -> String,
    onRestoreBackup: suspend (rawContent: String, passphrase: String) -> BackupRestoreOutcome,
    onAuthorizeGoogleDrive: suspend () -> DriveAuthResult = { DriveAuthResult.Failed("Unavailable") },
    onHandleGoogleDriveConsentResult: (Intent?) -> Result<String> = { Result.failure(IllegalStateException("Unavailable")) },
    onBackupNowToGoogleDrive: suspend (accessToken: String, passphrase: String) -> Result<DriveBackupFileEntry> = { _, _ -> Result.failure(IllegalStateException("Unavailable")) },
    onListGoogleDriveBackups: suspend (accessToken: String) -> Result<List<DriveBackupFileEntry>> = { Result.success(emptyList()) },
    onDownloadGoogleDriveBackup: suspend (accessToken: String, fileId: String) -> Result<String> = { _, _ -> Result.failure(IllegalStateException("Unavailable")) },
    onDeleteGoogleDriveBackup: suspend (accessToken: String, fileId: String) -> Result<Unit> = { _, _ -> Result.success(Unit) },
    onToggleAutoDriveBackup: (Boolean) -> Unit = {},
    onSelectAutoDriveIntervalHours: (Int) -> Unit = {},
    onToggleAutoDriveWifiOnly: (Boolean) -> Unit = {},
    onConfigureAutoDriveEncryption: (enabled: Boolean, passphrase: String) -> Unit = { _, _ -> },
    onUploadEncryptedCloudBackup: (suspend (passphrase: String) -> Result<Unit>)? = null,
    onRestoreEncryptedCloudBackup: (suspend (passphrase: String) -> Result<BackupRestoreOutcome>)? = null
) {
    val strings = AppStrings.current
    val isArabic = strings is ArabicStrings
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isErrorMessage by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var showManualPaste by remember { mutableStateOf(false) }
    var manualJsonText by remember { mutableStateOf("") }
    var pendingExportJson by remember { mutableStateOf<String?>(null) }

    // Optional AES-256 backup encryption state
    var encryptBackupWithPassword by remember { mutableStateOf(false) }
    var exportPassphrase by remember { mutableStateOf("") }
    var showExportPassphrase by remember { mutableStateOf(false) }
    var savePassphraseForAuto by remember { mutableStateOf(googleDriveConfig.encryptAutoBackup) }

    // Encrypted backup restore prompt state
    var pendingEncryptedRestoreContent by remember { mutableStateOf<String?>(null) }
    var restorePassphrase by remember { mutableStateOf("") }
    var showRestorePassphrase by remember { mutableStateOf(false) }

    // Real Google Drive API state
    var cachedDriveToken by remember { mutableStateOf<String?>(null) }
    var driveFiles by remember { mutableStateOf<List<DriveBackupFileEntry>>(emptyList()) }
    var driveListLoaded by remember { mutableStateOf(false) }
    var isDriveBusy by remember { mutableStateOf(false) }
    var pendingDriveAction by remember { mutableStateOf<PendingDriveAction?>(null) }
    var pendingDriveFileId by remember { mutableStateOf<String?>(null) }
    var pendingDriveUploadPass by remember { mutableStateOf("") }
    var driveDisabledHelpUrl by remember { mutableStateOf<String?>(null) }

    fun applyDriveError(err: Throwable, fallbackMsg: String) {
        if (err is DriveApiDisabledException) {
            driveDisabledHelpUrl = err.enableUrl
            statusMessage = if (isArabic) {
                "خدمة Google Drive API غير مفعّلة في مشروع Google Cloud (${err.projectId}). اضغط زر التفعيل أدناه ثم انتظر دقيقة وأعد المحاولة."
            } else {
                "Google Drive API is disabled for Google Cloud project ${err.projectId}. Tap below to enable it, wait a minute, and retry."
            }
        } else {
            driveDisabledHelpUrl = null
            statusMessage = err.localizedMessage ?: fallbackMsg
        }
        isErrorMessage = true
    }

    fun handleRestoreInput(rawContent: String, passphrase: String = "") {
        val trimmed = rawContent.trim()
        if (trimmed.isBlank()) {
            statusMessage = strings.restoreError
            isErrorMessage = true
            return
        }
        if (VaultCryptoManager.isEncryptedBackupEnvelope(trimmed) && passphrase.isBlank()) {
            pendingEncryptedRestoreContent = trimmed
            restorePassphrase = ""
            statusMessage = if (isArabic) {
                "هذه النسخة مشفّرة. أدخل كلمة المرور لفك التشفير والاستعادة."
            } else {
                "This backup is encrypted. Enter its password to decrypt & restore."
            }
            isErrorMessage = false
            return
        }

        isLoading = true
        scope.launch {
            try {
                when (onRestoreBackup(trimmed, passphrase)) {
                    BackupRestoreOutcome.SUCCESS -> {
                        statusMessage = strings.restoreSuccess
                        isErrorMessage = false
                        pendingEncryptedRestoreContent = null
                        restorePassphrase = ""
                        manualJsonText = ""
                        showManualPaste = false
                    }
                    BackupRestoreOutcome.WRONG_PASSWORD_OR_TAMPERED -> {
                        statusMessage = if (isArabic) {
                            "كلمة مرور النسخة الاحتياطية غير صحيحة أو الملف معدّل."
                        } else {
                            "Incorrect backup password or file integrity check failed."
                        }
                        isErrorMessage = true
                    }
                    BackupRestoreOutcome.INVALID_FORMAT -> {
                        statusMessage = strings.restoreError
                        isErrorMessage = true
                        pendingEncryptedRestoreContent = null
                    }
                }
            } catch (e: Exception) {
                statusMessage = "${strings.restoreError}: ${e.localizedMessage ?: "Failed"}"
                isErrorMessage = true
            } finally {
                isLoading = false
            }
        }
    }

    suspend fun refreshDriveFilesWithToken(token: String) {
        val res = onListGoogleDriveBackups(token)
        res.onSuccess { list ->
            driveDisabledHelpUrl = null
            driveFiles = list
            driveListLoaded = true
        }.onFailure { err ->
            if (err is DriveUnauthorizedException) throw err
            applyDriveError(err, if (isArabic) "تعذر جلب ملفات جوجل درايف" else "Could not load Google Drive backups")
        }
    }

    suspend fun performUploadWithToken(token: String, pass: String) {
        val uploadRes = onBackupNowToGoogleDrive(token, pass)
        uploadRes.onSuccess { entry ->
            driveDisabledHelpUrl = null
            if (savePassphraseForAuto && pass.length >= 6) {
                onConfigureAutoDriveEncryption(true, pass)
            }
            statusMessage = if (isArabic) {
                "تم رفع النسخة إلى جوجل درايف بنجاح ✓"
            } else {
                "Uploaded to Google Drive: ${entry.name} ✓"
            }
            isErrorMessage = false
            runCatching { refreshDriveFilesWithToken(token) }
        }.onFailure { err ->
            if (err is DriveUnauthorizedException) throw err
            applyDriveError(err, if (isArabic) "فشل الرفع إلى جوجل درايف" else "Google Drive upload failed")
        }
    }

    suspend fun performDownloadRestoreWithToken(token: String, fileId: String) {
        val dlRes = onDownloadGoogleDriveBackup(token, fileId)
        dlRes.onSuccess { content ->
            driveDisabledHelpUrl = null
            handleRestoreInput(content)
        }.onFailure { err ->
            if (err is DriveUnauthorizedException) throw err
            applyDriveError(err, strings.restoreError)
        }
    }

    suspend fun performDeleteWithToken(token: String, fileId: String) {
        val delRes = onDeleteGoogleDriveBackup(token, fileId)
        delRes.onSuccess {
            driveDisabledHelpUrl = null
            driveFiles = driveFiles.filterNot { it.id == fileId }
            statusMessage = if (isArabic) "تم حذف النسخة من جوجل درايف" else "Deleted backup from Google Drive"
            isErrorMessage = false
        }.onFailure { err ->
            if (err is DriveUnauthorizedException) throw err
            applyDriveError(err, if (isArabic) "تعذر حذف الملف" else "Failed to delete Drive backup")
        }
    }

    val driveConsentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        val action = pendingDriveAction
        val fileId = pendingDriveFileId
        val uploadPass = pendingDriveUploadPass
        pendingDriveAction = null
        pendingDriveFileId = null
        pendingDriveUploadPass = ""

        if (result.resultCode == Activity.RESULT_OK) {
            onHandleGoogleDriveConsentResult(result.data)
                .onSuccess { token ->
                    cachedDriveToken = token
                    isDriveBusy = true
                    scope.launch {
                        try {
                            when (action) {
                                PendingDriveAction.GRANT_ONLY -> {
                                    statusMessage = if (isArabic) "تم منح صلاحية جوجل درايف بنجاح ✓" else "Google Drive permission granted ✓"
                                    isErrorMessage = false
                                    refreshDriveFilesWithToken(token)
                                }
                                PendingDriveAction.ENABLE_AUTO -> {
                                    onToggleAutoDriveBackup(true)
                                    statusMessage = if (isArabic) "تم تفعيل النسخ التلقائي إلى جوجل درايف ✓" else "Auto-backup to Google Drive enabled ✓"
                                    isErrorMessage = false
                                    refreshDriveFilesWithToken(token)
                                }
                                PendingDriveAction.UPLOAD_NOW -> performUploadWithToken(token, uploadPass)
                                PendingDriveAction.LIST_FILES -> refreshDriveFilesWithToken(token)
                                PendingDriveAction.RESTORE_FILE -> if (!fileId.isNullOrBlank()) performDownloadRestoreWithToken(token, fileId)
                                PendingDriveAction.DELETE_FILE -> if (!fileId.isNullOrBlank()) performDeleteWithToken(token, fileId)
                                null -> refreshDriveFilesWithToken(token)
                            }
                        } catch (e: Exception) {
                            statusMessage = e.localizedMessage ?: "Google Drive error"
                            isErrorMessage = true
                        } finally {
                            isDriveBusy = false
                        }
                    }
                }
                .onFailure { err ->
                    isDriveBusy = false
                    statusMessage = err.localizedMessage ?: (if (isArabic) "فشل تأكيد صلاحية جوجل درايف" else "Failed to verify Drive permission")
                    isErrorMessage = true
                }
        } else {
            isDriveBusy = false
            statusMessage = if (isArabic) "تم إلغاء صلاحية جوجل درايف" else "Google Drive permission cancelled"
            isErrorMessage = true
        }
    }

    fun launchWithDriveToken(
        action: PendingDriveAction,
        targetFileId: String? = null,
        uploadPassphrase: String = ""
    ) {
        if (isDriveBusy || isLoading) return
        isDriveBusy = true
        statusMessage = null
        driveDisabledHelpUrl = null
        scope.launch {
            suspend fun resolveFreshToken(): String? {
                val existing = cachedDriveToken
                if (!existing.isNullOrBlank()) return existing
                return when (val res = onAuthorizeGoogleDrive()) {
                    is DriveAuthResult.Authorized -> {
                        cachedDriveToken = res.accessToken
                        res.accessToken
                    }
                    is DriveAuthResult.NeedsUserConsent -> {
                        pendingDriveAction = action
                        pendingDriveFileId = targetFileId
                        pendingDriveUploadPass = uploadPassphrase
                        onBeforeExternalFlow()
                        driveConsentLauncher.launch(
                            IntentSenderRequest.Builder(res.pendingIntent.intentSender).build()
                        )
                        null
                    }
                    is DriveAuthResult.Failed -> {
                        statusMessage = res.message
                        isErrorMessage = true
                        null
                    }
                }
            }

            suspend fun executeAction(token: String) {
                when (action) {
                    PendingDriveAction.GRANT_ONLY -> {
                        statusMessage = if (isArabic) "صلاحية جوجل درايف مفعّلة ✓" else "Google Drive permission active ✓"
                        isErrorMessage = false
                        refreshDriveFilesWithToken(token)
                    }
                    PendingDriveAction.ENABLE_AUTO -> {
                        onToggleAutoDriveBackup(true)
                        statusMessage = if (isArabic) "تم تفعيل النسخ التلقائي إلى جوجل درايف ✓" else "Auto-backup to Google Drive enabled ✓"
                        isErrorMessage = false
                        refreshDriveFilesWithToken(token)
                    }
                    PendingDriveAction.UPLOAD_NOW -> performUploadWithToken(token, uploadPassphrase)
                    PendingDriveAction.LIST_FILES -> refreshDriveFilesWithToken(token)
                    PendingDriveAction.RESTORE_FILE -> if (!targetFileId.isNullOrBlank()) performDownloadRestoreWithToken(token, targetFileId)
                    PendingDriveAction.DELETE_FILE -> if (!targetFileId.isNullOrBlank()) performDeleteWithToken(token, targetFileId)
                }
            }

            try {
                val token = resolveFreshToken()
                if (token != null) {
                    try {
                        executeAction(token)
                    } catch (_: DriveUnauthorizedException) {
                        cachedDriveToken = null
                        val retryToken = resolveFreshToken()
                        if (retryToken != null) {
                            executeAction(retryToken)
                        }
                    }
                }
            } catch (e: Exception) {
                applyDriveError(e, "Google Drive error")
            } finally {
                if (pendingDriveAction == null) {
                    isDriveBusy = false
                }
            }
        }
    }

    // Quietly hydrate Drive backup list if permission was previously granted
    LaunchedEffect(googleDriveConfig.drivePermissionGranted) {
        if (googleDriveConfig.drivePermissionGranted && !driveListLoaded && cachedDriveToken == null) {
            val auth = onAuthorizeGoogleDrive()
            if (auth is DriveAuthResult.Authorized) {
                cachedDriveToken = auth.accessToken
                runCatching { refreshDriveFilesWithToken(auth.accessToken) }
            }
        }
    }

    // 1. SAF Create Document Launcher (Local Device Export)
    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        val jsonToWrite = pendingExportJson
        if (uri != null && jsonToWrite != null) {
            isLoading = true
            scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { output ->
                            output.write(jsonToWrite.toByteArray(Charsets.UTF_8))
                        }
                    }
                    statusMessage = if (encryptBackupWithPassword) {
                        if (isArabic) "تم حفظ النسخة المشفرة محلياً بأمان ✓"
                        else "Encrypted local backup saved (AES-256) ✓"
                    } else {
                        if (isArabic) "تم حفظ ملف النسخة على الجهاز ✓" else "Local backup file saved ✓"
                    }
                    isErrorMessage = false
                } catch (e: Exception) {
                    statusMessage = if (isArabic) {
                        "خطأ في الكتابة: ${e.localizedMessage ?: "تعذر الحفظ"}"
                    } else {
                        "Write error: ${e.localizedMessage ?: "Failed to save"}"
                    }
                    isErrorMessage = true
                } finally {
                    isLoading = false
                    pendingExportJson = null
                }
            }
        } else {
            isLoading = false
            pendingExportJson = null
        }
    }

    // 2. SAF Open Document Launcher (Local Device Restore)
    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            isLoading = true
            scope.launch {
                try {
                    val content = withContext(Dispatchers.IO) {
                        val maxChars = 10 * 1024 * 1024
                        context.contentResolver.openInputStream(uri)?.use { stream ->
                            stream.bufferedReader().use { reader ->
                                val sb = StringBuilder()
                                val buffer = CharArray(8192)
                                while (true) {
                                    val count = reader.read(buffer)
                                    if (count == -1) break
                                    if (sb.length + count > maxChars) {
                                        throw IllegalArgumentException(
                                            if (isArabic) "ملف النسخة الاحتياطية يتجاوز الحد المسموح (10 ميغابايت)"
                                            else "Backup file exceeds maximum allowed size (10 MB)"
                                        )
                                    }
                                    sb.append(buffer, 0, count)
                                }
                                sb.toString()
                            }
                        }
                    }
                    isLoading = false
                    if (!content.isNullOrBlank()) {
                        handleRestoreInput(content)
                    } else {
                        statusMessage = strings.restoreError
                        isErrorMessage = true
                    }
                } catch (e: Exception) {
                    isLoading = false
                    statusMessage = "${strings.restoreError}: ${e.localizedMessage ?: "Failed to read"}"
                    isErrorMessage = true
                }
            }
        }
    }

    fun executeVerifiedDriveUpload() {
        if (encryptBackupWithPassword && exportPassphrase.length < 6) {
            statusMessage = if (isArabic) {
                "أدخل كلمة مرور من 6 أحرف على الأقل لتشفير النسخة."
            } else {
                "Enter at least a 6-character password to encrypt this backup."
            }
            isErrorMessage = true
            return
        }
        val activePass = if (encryptBackupWithPassword) exportPassphrase else ""
        StepUpAuthHelper.verifyIfEnabled(
            context = context,
            requireBiometric = requireStepUpAuth,
            title = if (isArabic) "تأكيد الهوية للنسخ الاحتياطي" else "Verify Identity to Back Up",
            subtitle = if (isArabic) "تحقق بالبصمة قبل رفع بياناتك إلى جوجل درايف" else "Confirm biometrics before uploading to Google Drive",
            cancelText = strings.cancel,
            onVerified = {
                launchWithDriveToken(
                    action = PendingDriveAction.UPLOAD_NOW,
                    uploadPassphrase = activePass
                )
            },
            onRejected = { err ->
                if (!err.isNullOrBlank()) {
                    statusMessage = err
                    isErrorMessage = true
                }
            }
        )
    }

    fun executeVerifiedLocalExport(shareMode: Boolean) {
        if (encryptBackupWithPassword && exportPassphrase.length < 6) {
            statusMessage = if (isArabic) {
                "أدخل كلمة مرور من 6 أحرف على الأقل لتشفير النسخة."
            } else {
                "Enter at least a 6-character password to encrypt this backup."
            }
            isErrorMessage = true
            return
        }

        StepUpAuthHelper.verifyIfEnabled(
            context = context,
            requireBiometric = requireStepUpAuth,
            title = if (isArabic) "تأكيد الهوية لتصدير النسخة" else "Verify Identity to Export",
            subtitle = if (isArabic) "تحقق بالبصمة قبل تصدير بياناتك المالية" else "Confirm biometrics before exporting your vault",
            cancelText = strings.cancel,
            onVerified = {
                isLoading = true
                scope.launch {
                    try {
                        val activePass = if (encryptBackupWithPassword) exportPassphrase else ""
                        val exported = onExportBackup(activePass)
                        if (shareMode) {
                            val shareFilename = if (encryptBackupWithPassword) {
                                "Vaultix_Encrypted_Backup.json"
                            } else {
                                "Vaultix_Backup.json"
                            }
                            val shareUri = withContext(Dispatchers.IO) {
                                val shareDir = File(context.cacheDir, "backups").apply { mkdirs() }
                                shareDir.listFiles()?.forEach { old ->
                                    if (old.isFile && old.name.endsWith(".json")) old.delete()
                                }
                                val shareFile = File(shareDir, shareFilename)
                                shareFile.writeText(exported, Charsets.UTF_8)
                                FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    shareFile
                                )
                            }
                            isLoading = false
                            onBeforeExternalFlow()
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/json"
                                putExtra(Intent.EXTRA_STREAM, shareUri)
                                putExtra(
                                    Intent.EXTRA_SUBJECT,
                                    if (isArabic) {
                                        "نسخة احتياطية $APP_NAME (${formatDate(System.currentTimeMillis(), true)})"
                                    } else {
                                        "$APP_NAME Backup (${formatDate(System.currentTimeMillis(), false)})"
                                    }
                                )
                                putExtra(Intent.EXTRA_TITLE, shareFilename)
                                clipData = ClipData.newRawUri(shareFilename, shareUri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(
                                Intent.createChooser(
                                    sendIntent,
                                    if (isArabic) "مشاركة النسخة عبر جوجل درايف / التطبيقات" else "Share Backup to Apps"
                                )
                            )
                        } else {
                            pendingExportJson = exported
                            onBeforeExternalFlow()
                            val filename = if (encryptBackupWithPassword) {
                                "Vaultix_Encrypted_Backup.json"
                            } else {
                                "Vaultix_Backup.json"
                            }
                            createDocumentLauncher.launch(filename)
                        }
                    } catch (e: Exception) {
                        isLoading = false
                        statusMessage = if (isArabic) {
                            "خطأ في النسخ الاحتياطي: ${e.localizedMessage ?: "خطأ غير معروف"}"
                        } else {
                            "Backup error: ${e.localizedMessage ?: "Unknown"}"
                        }
                        isErrorMessage = true
                    }
                }
            },
            onRejected = { err ->
                if (!err.isNullOrBlank()) {
                    statusMessage = err
                    isErrorMessage = true
                }
            }
        )
    }

    val colors = LiquidGlassTheme.colors
    val innerBase = colors.glassSurface
    val effectiveLastTs = maxOf(lastBackupTimestamp, googleDriveConfig.lastAutoBackupTimestamp)
    val permGranted = googleDriveConfig.drivePermissionGranted || cachedDriveToken != null
    val permTint = if (permGranted) colors.adaptiveEmerald else colors.adaptiveAmber

    var selectedTab by remember { mutableStateOf(0) } // 0 = Back up, 1 = Restore
    var showAdvancedOptions by remember { mutableStateOf(false) }

    AuraBottomSheetDialog(
        onDismiss = onDismiss,
        title = strings.backupDriveTitle,
        subtitle = null
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 1. Compact Cloud Sync & Schedule Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.glassCard)
                    .border(
                        width = 1.dp,
                        color = permTint.copy(alpha = 0.34f).solidOver(colors.glassCard),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(permTint.copy(alpha = 0.14f).solidOver(colors.glassCard)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (permGranted) Icons.Default.CloudDone else Icons.Default.CloudOff,
                            contentDescription = null,
                            tint = permTint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (permGranted) {
                                if (isArabic) "Google Drive متصل" else "Google Drive Connected"
                            } else {
                                if (isArabic) "ربط Google Drive" else "Connect Google Drive"
                            },
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        val lastSyncLabel = if (effectiveLastTs > 0L) {
                            val formatted = isolateLtr(formatDate(effectiveLastTs, isArabic))
                            if (isArabic) "آخر نسخة: $formatted" else "Last: $formatted"
                        } else {
                            if (isArabic) "لا توجد نسخ بعد" else "No backups yet"
                        }
                        Text(
                            text = lastSyncLabel,
                            color = colors.textMuted,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(permTint.copy(alpha = if (permGranted) 0.14f else 0.22f).solidOver(colors.glassCard))
                            .border(1.dp, permTint.copy(alpha = 0.45f).solidOver(colors.glassCard), RoundedCornerShape(12.dp))
                            .clickable(enabled = !isDriveBusy && !isLoading) {
                                launchWithDriveToken(PendingDriveAction.GRANT_ONLY)
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                            .testTag("dialog_drive_permission_pill"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (permGranted) {
                                if (isArabic) "متصل ✓" else "Active ✓"
                            } else {
                                if (isArabic) "ربط" else "Connect"
                            },
                            color = permTint,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = colors.glassBorderSubtle, thickness = 0.7.dp)
                Spacer(modifier = Modifier.height(8.dp))

                // Compact Auto-Backup Schedule Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val next = !googleDriveConfig.enabled
                            if (next && !permGranted) {
                                launchWithDriveToken(PendingDriveAction.ENABLE_AUTO)
                            } else {
                                onToggleAutoDriveBackup(next)
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = if (googleDriveConfig.enabled) colors.adaptiveEmerald else colors.textMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "النسخ التلقائي" else "Auto-Backup",
                        color = colors.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    if (googleDriveConfig.enabled) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(colors.adaptiveEmerald.copy(alpha = 0.14f).solidOver(colors.glassCard))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = formatDialogIntervalChip(googleDriveConfig.intervalHours, isArabic),
                                color = colors.adaptiveEmerald,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Switch(
                        checked = googleDriveConfig.enabled,
                        onCheckedChange = { enabled ->
                            if (enabled && !permGranted) {
                                launchWithDriveToken(PendingDriveAction.ENABLE_AUTO)
                            } else {
                                onToggleAutoDriveBackup(enabled)
                            }
                        },
                        modifier = Modifier.testTag("dialog_auto_drive_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = if (colors.isDark) colors.adaptiveEmerald else Color.White,
                            checkedTrackColor = if (colors.isDark) colors.adaptiveEmerald.copy(alpha = 0.35f) else colors.adaptiveEmerald,
                            uncheckedThumbColor = colors.textMuted,
                            uncheckedTrackColor = colors.glassSurface
                        )
                    )
                }

                AnimatedVisibility(visible = googleDriveConfig.enabled) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GoogleDriveAutoBackupConfig.SUPPORTED_INTERVAL_HOURS.forEach { hours ->
                            val selected = googleDriveConfig.intervalHours == hours
                            val chipBg = if (selected) {
                                colors.adaptiveEmerald.copy(alpha = 0.22f).solidOver(innerBase)
                            } else {
                                colors.glassSurface
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(chipBg)
                                    .border(
                                        1.dp,
                                        if (selected) colors.adaptiveEmerald else colors.glassBorderSubtle,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { onSelectAutoDriveIntervalHours(hours) }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = formatDialogIntervalChip(hours, isArabic),
                                    color = if (selected) colors.adaptiveEmerald else colors.textSecondary,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }

                        val wifiOn = googleDriveConfig.wifiOnly
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (wifiOn) colors.adaptiveCyan.copy(alpha = 0.2f).solidOver(innerBase)
                                    else colors.glassSurface
                                )
                                .border(
                                    1.dp,
                                    if (wifiOn) colors.adaptiveCyan else colors.glassBorderSubtle,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onToggleAutoDriveWifiOnly(!wifiOn) }
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Wifi,
                                contentDescription = if (isArabic) "واي فاي فقط" else "Wi-Fi only",
                                tint = if (wifiOn) colors.adaptiveCyan else colors.textMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Segmented 2-Tab Switcher: Back up | Restore
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.glassSurface)
                    .border(1.dp, colors.glassBorderSubtle, RoundedCornerShape(16.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val tabs = listOf(
                    0 to (if (isArabic) "نسخ احتياطي" else "Back up"),
                    1 to (if (isArabic) "استعادة" else "Restore")
                )
                tabs.forEach { (idx, label) ->
                    val isSelected = selectedTab == idx
                    val activeAccent = if (idx == 0) colors.primaryNeon else colors.adaptiveCyan
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) activeAccent.copy(alpha = 0.2f).solidOver(colors.glassCard)
                                else Color.Transparent
                            )
                            .border(
                                width = if (isSelected) 1.dp else 0.dp,
                                color = if (isSelected) activeAccent.copy(alpha = 0.45f).solidOver(colors.glassCard) else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                selectedTab = idx
                                if (idx == 1 && permGranted && !driveListLoaded && !isDriveBusy) {
                                    launchWithDriveToken(PendingDriveAction.LIST_FILES)
                                }
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (idx == 0) Icons.Default.CloudUpload else Icons.Default.CloudDownload,
                                contentDescription = null,
                                tint = if (isSelected) activeAccent else colors.textMuted,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = label,
                                color = if (isSelected) colors.textPrimary else colors.textMuted,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3. Focused Tab Content
            if (selectedTab == 0) {
                // BACK UP TAB
                AuraVioletActionButton(
                    text = if (isArabic) "رفع نسخة إلى Google Drive" else "Back up to Google Drive",
                    icon = Icons.Default.CloudUpload,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("backup_to_drive_now_button"),
                    enabled = !isLoading && !isDriveBusy,
                    onClick = { executeVerifiedDriveUpload() }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Compact Password Lock Option
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (encryptBackupWithPassword) colors.adaptiveEmerald.copy(alpha = 0.08f).solidOver(innerBase)
                            else colors.glassCard
                        )
                        .border(
                            1.dp,
                            if (encryptBackupWithPassword) colors.adaptiveEmerald.copy(alpha = 0.42f).solidOver(innerBase)
                            else colors.glassBorderSubtle,
                            RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { encryptBackupWithPassword = !encryptBackupWithPassword },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (encryptBackupWithPassword) colors.adaptiveEmerald else colors.textMuted,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(9.dp))
                        Text(
                            text = if (isArabic) "تشفير النسخة بكلمة مرور" else "Password protection",
                            color = colors.textPrimary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = encryptBackupWithPassword,
                            onCheckedChange = { encryptBackupWithPassword = it },
                            modifier = Modifier.testTag("encrypt_backup_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = if (colors.isDark) colors.adaptiveEmerald else Color.White,
                                checkedTrackColor = if (colors.isDark) colors.adaptiveEmerald.copy(alpha = 0.35f) else colors.adaptiveEmerald,
                                uncheckedThumbColor = colors.textMuted,
                                uncheckedTrackColor = colors.glassSurface
                            )
                        )
                    }

                    AnimatedVisibility(visible = encryptBackupWithPassword) {
                        Column(modifier = Modifier.padding(top = 6.dp, bottom = 6.dp)) {
                            AuraPillTextField(
                                value = exportPassphrase,
                                onValueChange = { exportPassphrase = it },
                                singleLine = true,
                                label = if (isArabic) "كلمة المرور (6+ أحرف)" else "Password (6+ chars)",
                                visualTransformation = if (showExportPassphrase) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingContent = {
                                    IconButton(onClick = { showExportPassphrase = !showExportPassphrase }) {
                                        Icon(
                                            imageVector = if (showExportPassphrase) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                            contentDescription = null,
                                            tint = colors.textSecondary
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("export_passphrase_input")
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val next = !savePassphraseForAuto
                                        savePassphraseForAuto = next
                                        if (!next) {
                                            onConfigureAutoDriveEncryption(false, "")
                                        } else if (exportPassphrase.length >= 6) {
                                            onConfigureAutoDriveEncryption(true, exportPassphrase)
                                        }
                                    },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isArabic) "تطبيق على النسخ التلقائي" else "Use for Auto-Backup",
                                    color = colors.textSecondary,
                                    fontSize = 11.5.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = savePassphraseForAuto,
                                    onCheckedChange = { next ->
                                        savePassphraseForAuto = next
                                        if (!next) {
                                            onConfigureAutoDriveEncryption(false, "")
                                        } else if (exportPassphrase.length >= 6) {
                                            onConfigureAutoDriveEncryption(true, exportPassphrase)
                                        }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = if (colors.isDark) colors.adaptiveEmerald else Color.White,
                                        checkedTrackColor = if (colors.isDark) colors.adaptiveEmerald.copy(alpha = 0.35f) else colors.adaptiveEmerald,
                                        uncheckedThumbColor = colors.textMuted,
                                        uncheckedTrackColor = colors.glassCard
                                    )
                                )
                            }
                        }
                    }
                }
            } else {
                // RESTORE TAB
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.glassCard)
                        .border(1.dp, colors.glassBorderSubtle, RoundedCornerShape(18.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isArabic) "النسخ على Google Drive" else "Google Drive Backups",
                            color = colors.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = { launchWithDriveToken(PendingDriveAction.LIST_FILES) },
                            enabled = !isDriveBusy && !isLoading,
                            modifier = Modifier.testTag("refresh_drive_backups_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = if (isArabic) "تحديث" else "Refresh",
                                tint = colors.adaptiveCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (!driveListLoaded) {
                        Spacer(modifier = Modifier.height(6.dp))
                        AuraSecondaryPillButton(
                            text = if (isArabic) "جلب النسخ المحفوظة" else "Load Drive Backups",
                            icon = Icons.Default.CloudDownload,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("load_drive_backups_button"),
                            enabled = !isDriveBusy && !isLoading,
                            onClick = { launchWithDriveToken(PendingDriveAction.LIST_FILES) }
                        )
                    } else if (driveFiles.isEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudOff,
                                contentDescription = null,
                                tint = colors.textMuted,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (isArabic) "لا توجد نسخ محفوظة بعد" else "No backups found yet",
                                color = colors.textMuted,
                                fontSize = 12.sp
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.height(4.dp))
                        driveFiles.take(6).forEachIndexed { idx, entry ->
                            if (idx > 0) {
                                HorizontalDivider(
                                    color = colors.glassBorderSubtle,
                                    thickness = 0.6.dp,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                            DriveBackupEntryRow(
                                entry = entry,
                                isArabic = isArabic,
                                enabled = !isDriveBusy && !isLoading,
                                onRestoreClick = {
                                    launchWithDriveToken(
                                        action = PendingDriveAction.RESTORE_FILE,
                                        targetFileId = entry.id
                                    )
                                },
                                onDeleteClick = {
                                    launchWithDriveToken(
                                        action = PendingDriveAction.DELETE_FILE,
                                        targetFileId = entry.id
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // Encrypted Restore Passphrase Prompt (when user selects an encrypted backup)
            AnimatedVisibility(visible = pendingEncryptedRestoreContent != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.adaptiveAmber.copy(alpha = 0.09f).solidOver(innerBase))
                        .border(1.dp, colors.adaptiveAmber.copy(alpha = 0.45f).solidOver(innerBase), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = colors.adaptiveAmber,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isArabic) "أدخل كلمة مرور فك التشفير" else "Enter Decryption Password",
                            color = colors.textPrimary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    AuraPillTextField(
                        value = restorePassphrase,
                        onValueChange = { restorePassphrase = it },
                        singleLine = true,
                        label = if (isArabic) "كلمة المرور..." else "Password...",
                        visualTransformation = if (showRestorePassphrase) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingContent = {
                            IconButton(onClick = { showRestorePassphrase = !showRestorePassphrase }) {
                                Icon(
                                    imageVector = if (showRestorePassphrase) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null,
                                    tint = colors.textSecondary
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("restore_passphrase_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    AuraVioletActionButton(
                        text = if (isArabic) "استعادة" else "Decrypt & Restore",
                        icon = Icons.Default.LockOpen,
                        accentOverride = colors.adaptiveAmber,
                        enabled = restorePassphrase.isNotBlank() && !isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            pendingEncryptedRestoreContent?.let { raw ->
                                handleRestoreInput(raw, restorePassphrase)
                            }
                        }
                    )
                }
            }

            // Loading Indicator
            if (isLoading || isDriveBusy) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        color = colors.primaryNeon,
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "جاري المزامنة..." else "Syncing...",
                        color = colors.textSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            // Status / Error Banner
            statusMessage?.let { currentStatusMessage ->
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isErrorMessage) colors.adaptiveRose.copy(alpha = 0.12f).solidOver(innerBase)
                            else colors.adaptiveEmerald.copy(alpha = 0.12f).solidOver(innerBase)
                        )
                        .border(
                            1.dp,
                            if (isErrorMessage) colors.adaptiveRose.copy(alpha = 0.35f).solidOver(innerBase)
                            else colors.adaptiveEmerald.copy(alpha = 0.35f).solidOver(innerBase),
                            RoundedCornerShape(14.dp)
                        )
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isErrorMessage) Icons.Default.ErrorOutline else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (isErrorMessage) colors.adaptiveRose else colors.adaptiveEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = currentStatusMessage,
                            color = if (isErrorMessage) colors.adaptiveRose else colors.adaptiveEmerald,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    val helpUrl = driveDisabledHelpUrl
                    if (isErrorMessage && !helpUrl.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.adaptiveRose.copy(alpha = 0.18f).solidOver(innerBase))
                                .border(1.dp, colors.adaptiveRose.copy(alpha = 0.45f).solidOver(innerBase), RoundedCornerShape(10.dp))
                                .clickable {
                                    onBeforeExternalFlow()
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(helpUrl)))
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("enable_drive_api_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null,
                                tint = colors.adaptiveRose,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isArabic) "تفعيل Google Drive API الآن" else "Enable Google Drive API Now",
                                color = colors.adaptiveRose,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 4. Collapsed Secondary Options Drawer (Local file, Share, Firebase Vault, Paste JSON)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showAdvancedOptions = !showAdvancedOptions }
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "خيارات محلية ومتقدمة" else "Local & advanced options",
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Icon(
                    imageVector = if (showAdvancedOptions) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(18.dp)
                )
            }

            AnimatedVisibility(
                visible = showAdvancedOptions,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AuraSecondaryPillButton(
                            text = if (isArabic) "حفظ ملف" else "Save File",
                            icon = Icons.Default.Save,
                            modifier = Modifier.weight(1f),
                            enabled = !isLoading && !isDriveBusy,
                            onClick = { executeVerifiedLocalExport(shareMode = false) }
                        )
                        AuraSecondaryPillButton(
                            text = if (isArabic) "استيراد" else "Import",
                            icon = Icons.Default.FolderOpen,
                            modifier = Modifier.weight(1f),
                            enabled = !isLoading && !isDriveBusy,
                            onClick = {
                                onBeforeExternalFlow()
                                openDocumentLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            }
                        )
                        AuraSecondaryPillButton(
                            text = if (isArabic) "مشاركة" else "Share",
                            icon = Icons.Default.Share,
                            modifier = Modifier.weight(1f),
                            enabled = !isLoading && !isDriveBusy,
                            onClick = { executeVerifiedLocalExport(shareMode = true) }
                        )
                    }

                    if (isGoogleSignedIn && onUploadEncryptedCloudBackup != null && onRestoreEncryptedCloudBackup != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        var cloudPassphrase by remember { mutableStateOf("") }
                        var showCloudPass by remember { mutableStateOf(false) }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.primaryNeon.copy(alpha = 0.08f).solidOver(innerBase))
                                .border(1.dp, colors.primaryNeon.copy(alpha = 0.35f).solidOver(innerBase), RoundedCornerShape(16.dp))
                                .padding(12.dp)
                                .testTag("encrypted_cloud_vault_section")
                        ) {
                            Text(
                                text = if (isArabic) "خزنة السحابة المشفرة (Firebase)" else "Encrypted Cloud Vault",
                                color = colors.textPrimary,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            AuraPillTextField(
                                value = cloudPassphrase,
                                onValueChange = { cloudPassphrase = it },
                                singleLine = true,
                                label = if (isArabic) "كلمة المرور (6+ أحرف)" else "Passphrase (6+ chars)",
                                visualTransformation = if (showCloudPass) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingContent = {
                                    IconButton(onClick = { showCloudPass = !showCloudPass }) {
                                        Icon(
                                            imageVector = if (showCloudPass) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                            contentDescription = null,
                                            tint = colors.textSecondary
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("cloud_vault_passphrase_input")
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AuraVioletActionButton(
                                    text = if (isArabic) "رفع" else "Upload",
                                    icon = Icons.Default.CloudUpload,
                                    modifier = Modifier.weight(1f),
                                    enabled = !isLoading && !isDriveBusy && cloudPassphrase.length >= 6,
                                    onClick = {
                                        isLoading = true
                                        scope.launch {
                                            val res = onUploadEncryptedCloudBackup(cloudPassphrase)
                                            isLoading = false
                                            res.onSuccess {
                                                statusMessage = if (isArabic) "تم الرفع المشفر بنجاح ✓" else "Encrypted backup uploaded ✓"
                                                isErrorMessage = false
                                            }.onFailure { err ->
                                                statusMessage = err.localizedMessage ?: strings.restoreError
                                                isErrorMessage = true
                                            }
                                        }
                                    }
                                )
                                AuraSecondaryPillButton(
                                    text = if (isArabic) "استعادة" else "Restore",
                                    icon = Icons.Default.CloudDownload,
                                    modifier = Modifier.weight(1f),
                                    enabled = !isLoading && !isDriveBusy && cloudPassphrase.length >= 6,
                                    onClick = {
                                        isLoading = true
                                        scope.launch {
                                            val res = onRestoreEncryptedCloudBackup(cloudPassphrase)
                                            isLoading = false
                                            res.onSuccess { outcome ->
                                                when (outcome) {
                                                    BackupRestoreOutcome.SUCCESS -> {
                                                        statusMessage = strings.restoreSuccess
                                                        isErrorMessage = false
                                                        cloudPassphrase = ""
                                                    }
                                                    BackupRestoreOutcome.WRONG_PASSWORD_OR_TAMPERED -> {
                                                        statusMessage = if (isArabic) "كلمة المرور غير صحيحة." else "Incorrect passphrase."
                                                        isErrorMessage = true
                                                    }
                                                    BackupRestoreOutcome.INVALID_FORMAT -> {
                                                        statusMessage = strings.restoreError
                                                        isErrorMessage = true
                                                    }
                                                }
                                            }.onFailure { err ->
                                                statusMessage = err.localizedMessage ?: strings.restoreError
                                                isErrorMessage = true
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showManualPaste = !showManualPaste }
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ContentPaste,
                                contentDescription = null,
                                tint = colors.textMuted,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.pasteJsonFallback,
                                color = colors.textSecondary,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Icon(
                            imageVector = if (showManualPaste) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    AnimatedVisibility(visible = showManualPaste) {
                        Column(modifier = Modifier.padding(top = 6.dp)) {
                            AuraPillTextField(
                                value = manualJsonText,
                                onValueChange = { manualJsonText = it },
                                label = "{\"exportTimestamp\": ...}",
                                singleLine = false,
                                maxLines = 4,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            AuraVioletActionButton(
                                text = strings.restoreBackup,
                                icon = Icons.Default.FileDownload,
                                enabled = manualJsonText.isNotBlank() && !isLoading,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { handleRestoreInput(manualJsonText) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DriveBackupEntryRow(
    entry: DriveBackupFileEntry,
    isArabic: Boolean,
    enabled: Boolean,
    onRestoreClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val colors = LiquidGlassTheme.colors
    val timeLabel = remember(entry.modifiedTimeMillis, isArabic) {
        if (entry.modifiedTimeMillis > 0L) {
            val locale = if (isArabic) Locale.forLanguageTag("ar") else Locale.US
            SimpleDateFormat("dd MMM yyyy, HH:mm", locale).format(Date(entry.modifiedTimeMillis))
        } else {
            ""
        }
    }
    val sizeKb = remember(entry.sizeBytes) {
        if (entry.sizeBytes > 0L) {
            val kb = (entry.sizeBytes / 1024.0).coerceAtLeast(0.1)
            String.format(Locale.US, "%.1f KB", kb)
        } else {
            ""
        }
    }
    val displayTitle = if (entry.isAutoBackup) {
        if (isArabic) "نسخة تلقائية" else "Auto Backup"
    } else {
        if (isArabic) "نسخة يدوية" else "Manual Backup"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("drive_backup_entry_${entry.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = displayTitle,
                    color = colors.textPrimary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (entry.isEncrypted) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = colors.adaptiveAmber,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            val meta = listOfNotNull(
                timeLabel.takeIf { it.isNotBlank() }?.let { isolateLtr(it) },
                sizeKb.takeIf { it.isNotBlank() }?.let { isolateLtr(it) }
            ).joinToString(" • ")
            Text(
                text = meta.ifBlank { entry.name },
                color = colors.textMuted,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .background(colors.adaptiveEmerald.copy(alpha = 0.16f).solidOver(colors.glassCard))
                .border(1.dp, colors.adaptiveEmerald.copy(alpha = 0.45f).solidOver(colors.glassCard), RoundedCornerShape(10.dp))
                .clickable(enabled = enabled, onClick = onRestoreClick)
                .padding(horizontal = 11.dp, vertical = 7.dp)
                .testTag("restore_drive_file_${entry.id}"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isArabic) "استعادة" else "Restore",
                color = colors.adaptiveEmerald,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold
            )
        }
        IconButton(
            onClick = onDeleteClick,
            enabled = enabled,
            modifier = Modifier.testTag("delete_drive_file_${entry.id}")
        ) {
            Icon(
                imageVector = Icons.Default.DeleteOutline,
                contentDescription = if (isArabic) "حذف" else "Delete",
                tint = colors.adaptiveRose,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

private fun formatDialogIntervalChip(hours: Int, isArabic: Boolean): String = when (hours) {
    6 -> if (isArabic) "6س" else "6h"
    12 -> if (isArabic) "12س" else "12h"
    24 -> if (isArabic) "24س" else "24h"
    72 -> if (isArabic) "3أ" else "3d"
    168 -> if (isArabic) "7أ" else "7d"
    else -> "${hours}h"
}
