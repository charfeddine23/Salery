package com.example.ui.screens

import android.accounts.Account
import android.accounts.AccountManager
import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cloud.DriveApiDisabledException
import com.example.cloud.DriveAuthResult
import com.example.cloud.DriveBackupFileEntry
import com.example.cloud.DriveUnauthorizedException
import com.example.cloud.GoogleAuthUiState
import com.example.cloud.GoogleDriveAutoBackupConfig
import com.example.cloud.GoogleDriveBackupPrefs
import com.example.security.StepUpAuthHelper
import com.example.security.VaultCryptoManager
import com.example.ui.components.GlassCard
import com.example.ui.components.edgeFadeVerticalContentPadding
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.ArabicStrings
import com.example.ui.i18n.formatDate
import com.example.ui.i18n.isolateLtr
import com.example.ui.theme.LiquidGlassTheme
import com.example.ui.theme.LocalAdaptiveDimens
import com.example.ui.theme.solidOver
import com.example.viewmodel.BackupRestoreOutcome
import kotlinx.coroutines.launch

private enum class PendingDriveOperation {
    NONE,
    AUTHORIZE_ONLY,
    ENABLE_AUTO_BACKUP,
    BACKUP_NOW,
    RESTORE_NOW
}

@Composable
fun BackupRestoreScreen(
    lastBackupTimestamp: Long,
    requireStepUpAuth: Boolean,
    googleAuthState: GoogleAuthUiState,
    googleDriveConfig: GoogleDriveAutoBackupConfig,
    onSelectSyncAccountEmail: (String) -> Unit,
    onAuthorizeGoogleDrive: suspend (String?) -> DriveAuthResult,
    onHandleGoogleDriveConsentResult: (Intent?) -> Result<String>,
    onToggleAutoDriveBackup: (Boolean) -> Unit,
    onSelectAutoDriveIntervalHours: (Int) -> Unit,
    onToggleAutoDriveWifiOnly: (Boolean) -> Unit,
    onBackupNowToGoogleDrive: suspend (accessToken: String, passphrase: String) -> Result<DriveBackupFileEntry>,
    onListGoogleDriveBackups: suspend (accessToken: String) -> Result<List<DriveBackupFileEntry>>,
    onDownloadGoogleDriveBackup: suspend (accessToken: String, fileId: String) -> Result<String>,
    onRestoreBackup: suspend (rawJson: String, passphrase: String) -> BackupRestoreOutcome,
    onBeforeExternalFlow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = AppStrings.current
    val isArabic = strings is ArabicStrings
    val colors = LiquidGlassTheme.colors
    val dimens = LocalAdaptiveDimens.current
    val scope = rememberCoroutineScope()

    val signedInEmail = (googleAuthState as? GoogleAuthUiState.SignedIn)?.email?.trim().orEmpty()
    val effectiveAccountEmail = googleDriveConfig.driveAccountEmail.ifBlank { signedInEmail }.trim()
    val effectiveLastTs = maxOf(lastBackupTimestamp, googleDriveConfig.lastAutoBackupTimestamp)

    var isBackingUp by remember { mutableStateOf(false) }
    var isRestoring by remember { mutableStateOf(false) }
    var isAuthorizingAccount by remember { mutableStateOf(false) }
    var pendingOperation by remember { mutableStateOf(PendingDriveOperation.NONE) }

    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var feedbackIsError by remember { mutableStateOf(false) }
    var driveApiEnableUrl by remember { mutableStateOf<String?>(null) }

    // Inline decryption prompt only when the latest downloaded backup is password-encrypted
    var pendingEncryptedPayload by remember { mutableStateOf<String?>(null) }
    var decryptPassphrase by remember { mutableStateOf("") }
    var decryptError by remember { mutableStateOf<String?>(null) }
    var isDecryptingRestore by remember { mutableStateOf(false) }

    val isBusy = isBackingUp || isRestoring || isAuthorizingAccount || isDecryptingRestore

    fun showSuccess(message: String) {
        feedbackMessage = message
        feedbackIsError = false
        driveApiEnableUrl = null
    }

    fun showError(err: Throwable?, fallback: String) {
        feedbackIsError = true
        if (err is DriveApiDisabledException) {
            driveApiEnableUrl = err.enableUrl
            feedbackMessage = if (isArabic) {
                "Google Drive API غير مفعّل في هذا المشروع (${err.projectId}). اضغط على تفعيل الخدمة ثم أعد المحاولة."
            } else {
                "Google Drive API is disabled for project ${err.projectId}. Enable it and try again."
            }
        } else {
            driveApiEnableUrl = null
            feedbackMessage = err?.localizedMessage?.takeIf { it.isNotBlank() } ?: fallback
        }
    }

    suspend fun runBackupWithToken(initialToken: String) {
        isBackingUp = true
        feedbackMessage = null
        driveApiEnableUrl = null
        try {
            val savedPass = if (googleDriveConfig.encryptAutoBackup) {
                GoogleDriveBackupPrefs.readDecryptedPassphrase(context)
            } else {
                ""
            }
            var result = onBackupNowToGoogleDrive(initialToken, savedPass)
            if (result.exceptionOrNull() is DriveUnauthorizedException) {
                when (val retryAuth = onAuthorizeGoogleDrive(effectiveAccountEmail.ifBlank { null })) {
                    is DriveAuthResult.Authorized -> {
                        result = onBackupNowToGoogleDrive(retryAuth.accessToken, savedPass)
                    }
                    is DriveAuthResult.NeedsUserConsent -> {
                        pendingOperation = PendingDriveOperation.BACKUP_NOW
                        onBeforeExternalFlow()
                        return
                    }
                    is DriveAuthResult.Failed -> {
                        showError(null, retryAuth.message)
                        return
                    }
                }
            }
            result.onSuccess { entry ->
                val sizeKb = (entry.sizeBytes / 1024L).coerceAtLeast(1L)
                showSuccess(
                    if (isArabic) "تم حفظ النسخة الاحتياطية على Google Drive (${sizeKb} KB) ✓"
                    else "Backup uploaded to Google Drive (${sizeKb} KB) ✓"
                )
            }.onFailure { err ->
                showError(err, if (isArabic) "فشل رفع النسخة الاحتياطية" else "Failed to upload backup")
            }
        } finally {
            isBackingUp = false
        }
    }

    suspend fun applyDownloadedBackup(rawContent: String) {
        if (VaultCryptoManager.isEncryptedBackupEnvelope(rawContent)) {
            val savedPass = GoogleDriveBackupPrefs.readDecryptedPassphrase(context)
            if (savedPass.isNotBlank()) {
                when (onRestoreBackup(rawContent, savedPass)) {
                    BackupRestoreOutcome.SUCCESS -> {
                        pendingEncryptedPayload = null
                        decryptPassphrase = ""
                        decryptError = null
                        showSuccess(
                            if (isArabic) "تمت استعادة بياناتك بنجاح من Google Drive ✓"
                            else "Data restored successfully from Google Drive ✓"
                        )
                        return
                    }
                    BackupRestoreOutcome.WRONG_PASSWORD_OR_TAMPERED -> Unit
                    BackupRestoreOutcome.INVALID_FORMAT -> {
                        showError(null, strings.restoreError)
                        return
                    }
                }
            }
            pendingEncryptedPayload = rawContent
            decryptPassphrase = ""
            decryptError = null
            feedbackMessage = null
            return
        }

        when (onRestoreBackup(rawContent, "")) {
            BackupRestoreOutcome.SUCCESS -> {
                pendingEncryptedPayload = null
                showSuccess(
                    if (isArabic) "تمت استعادة بياناتك بنجاح من Google Drive ✓"
                    else "Data restored successfully from Google Drive ✓"
                )
            }
            BackupRestoreOutcome.WRONG_PASSWORD_OR_TAMPERED,
            BackupRestoreOutcome.INVALID_FORMAT -> {
                showError(null, strings.restoreError)
            }
        }
    }

    suspend fun runRestoreWithToken(initialToken: String) {
        isRestoring = true
        feedbackMessage = null
        driveApiEnableUrl = null
        pendingEncryptedPayload = null
        try {
            var token = initialToken
            var listRes = onListGoogleDriveBackups(token)
            if (listRes.exceptionOrNull() is DriveUnauthorizedException) {
                when (val retryAuth = onAuthorizeGoogleDrive(effectiveAccountEmail.ifBlank { null })) {
                    is DriveAuthResult.Authorized -> {
                        token = retryAuth.accessToken
                        listRes = onListGoogleDriveBackups(token)
                    }
                    is DriveAuthResult.NeedsUserConsent -> {
                        pendingOperation = PendingDriveOperation.RESTORE_NOW
                        return
                    }
                    is DriveAuthResult.Failed -> {
                        showError(null, retryAuth.message)
                        return
                    }
                }
            }

            val backups = listRes.getOrElse { err ->
                showError(err, if (isArabic) "تعذر جلب النسخ الاحتياطية من Google Drive" else "Could not fetch Google Drive backups")
                return
            }

            val latestBackup = backups.firstOrNull()
            if (latestBackup == null) {
                showError(
                    null,
                    if (isArabic) "لا توجد أي نسخة احتياطية محفوظة في هذا الحساب"
                    else "No backups found in this Google Drive account"
                )
                return
            }

            val downloadRes = onDownloadGoogleDriveBackup(token, latestBackup.id)
            val content = downloadRes.getOrElse { err ->
                showError(err, if (isArabic) "فشل تحميل النسخة الاحتياطية" else "Failed to download backup")
                return
            }

            applyDownloadedBackup(content)
        } finally {
            isRestoring = false
        }
    }

    val driveConsentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        val op = pendingOperation
        pendingOperation = PendingDriveOperation.NONE
        isAuthorizingAccount = false
        if (result.resultCode == Activity.RESULT_OK) {
            onHandleGoogleDriveConsentResult(result.data)
                .onSuccess { token ->
                    scope.launch {
                        when (op) {
                            PendingDriveOperation.ENABLE_AUTO_BACKUP -> {
                                onToggleAutoDriveBackup(true)
                                showSuccess(
                                    if (isArabic) "تم ربط الحساب وتفعيل النسخ التلقائي ✓"
                                    else "Account connected & Auto-Backup enabled ✓"
                                )
                            }
                            PendingDriveOperation.BACKUP_NOW -> runBackupWithToken(token)
                            PendingDriveOperation.RESTORE_NOW -> runRestoreWithToken(token)
                            PendingDriveOperation.AUTHORIZE_ONLY,
                            PendingDriveOperation.NONE -> {
                                showSuccess(
                                    if (isArabic) "تم ربط حساب Google Drive بنجاح ✓"
                                    else "Google Drive account connected ✓"
                                )
                            }
                        }
                    }
                }
                .onFailure { err ->
                    isBackingUp = false
                    isRestoring = false
                    showError(err, if (isArabic) "تعذر تأكيد صلاحية Google Drive" else "Failed to confirm Drive permission")
                }
        } else {
            isBackingUp = false
            isRestoring = false
            showError(
                null,
                if (isArabic) "تم إلغاء منح صلاحية Google Drive"
                else "Google Drive permission cancelled"
            )
        }
    }

    fun startDriveOperation(operation: PendingDriveOperation, accountEmailOverride: String? = null) {
        if (isBusy) return
        feedbackMessage = null
        driveApiEnableUrl = null
        pendingOperation = operation
        when (operation) {
            PendingDriveOperation.BACKUP_NOW -> isBackingUp = true
            PendingDriveOperation.RESTORE_NOW -> isRestoring = true
            else -> isAuthorizingAccount = true
        }
        scope.launch {
            val targetEmail = accountEmailOverride?.trim()?.ifBlank { null }
                ?: effectiveAccountEmail.ifBlank { null }
            when (val authRes = onAuthorizeGoogleDrive(targetEmail)) {
                is DriveAuthResult.Authorized -> {
                    pendingOperation = PendingDriveOperation.NONE
                    isAuthorizingAccount = false
                    when (operation) {
                        PendingDriveOperation.ENABLE_AUTO_BACKUP -> {
                            onToggleAutoDriveBackup(true)
                            showSuccess(
                                if (isArabic) "تم تفعيل النسخ التلقائي ✓"
                                else "Auto-Backup enabled ✓"
                            )
                        }
                        PendingDriveOperation.BACKUP_NOW -> runBackupWithToken(authRes.accessToken)
                        PendingDriveOperation.RESTORE_NOW -> runRestoreWithToken(authRes.accessToken)
                        PendingDriveOperation.AUTHORIZE_ONLY,
                        PendingDriveOperation.NONE -> {
                            showSuccess(
                                if (isArabic) "تم تحديد حساب المزامنة بنجاح ✓"
                                else "Sync account ready ✓"
                            )
                        }
                    }
                }
                is DriveAuthResult.NeedsUserConsent -> {
                    isAuthorizingAccount = false
                    isBackingUp = false
                    isRestoring = false
                    onBeforeExternalFlow()
                    driveConsentLauncher.launch(
                        IntentSenderRequest.Builder(authRes.pendingIntent.intentSender).build()
                    )
                }
                is DriveAuthResult.Failed -> {
                    pendingOperation = PendingDriveOperation.NONE
                    isAuthorizingAccount = false
                    isBackingUp = false
                    isRestoring = false
                    showError(null, authRes.message)
                }
            }
        }
    }

    val accountPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val pickedEmail = result.data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)?.trim().orEmpty()
            if (pickedEmail.isNotEmpty()) {
                onSelectSyncAccountEmail(pickedEmail)
                startDriveOperation(PendingDriveOperation.AUTHORIZE_ONLY, accountEmailOverride = pickedEmail)
            }
        }
    }

    fun launchAccountChooser() {
        if (isBusy) return
        val preselected = effectiveAccountEmail
            .takeIf { it.isNotBlank() }
            ?.let { Account(it, "com.google") }
        val intent = AccountManager.newChooseAccountIntent(
            preselected,
            null,
            arrayOf("com.google"),
            null,
            null,
            null,
            null
        )
        runCatching {
            onBeforeExternalFlow()
            accountPickerLauncher.launch(intent)
        }.onFailure {
            startDriveOperation(PendingDriveOperation.AUTHORIZE_ONLY)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimens.screenPaddingH)
                .padding(edgeFadeVerticalContentPadding(extraTop = 10.dp, extraBottom = 28.dp)),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Sync Account Selection Card
            val accountAccent = when {
                googleDriveConfig.drivePermissionGranted && effectiveAccountEmail.isNotBlank() -> colors.adaptiveEmerald
                effectiveAccountEmail.isNotBlank() -> colors.adaptiveCyan
                else -> colors.adaptiveAmber
            }
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(enabled = !isBusy, onClick = { launchAccountChooser() })
                    .testTag("backup_select_sync_account_button"),
                backgroundColor = colors.glassCard,
                borderColor = accountAccent.copy(alpha = 0.34f).solidOver(colors.glassCard),
                shape = RoundedCornerShape(22.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(accountAccent.copy(alpha = 0.14f).solidOver(colors.glassCard))
                            .border(1.dp, accountAccent.copy(alpha = 0.38f).solidOver(colors.glassCard), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isAuthorizingAccount) {
                            CircularProgressIndicator(
                                color = accountAccent,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else if (effectiveAccountEmail.isNotBlank()) {
                            Text(
                                text = effectiveAccountEmail.first().uppercase(),
                                color = accountAccent,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = null,
                                tint = accountAccent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "حساب المزامنة" else "Sync Account",
                            color = colors.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (effectiveAccountEmail.isNotBlank()) {
                                isolateLtr(effectiveAccountEmail)
                            } else {
                                if (isArabic) "اختر حساب Google للمزامنة" else "Choose Google account"
                            },
                            color = colors.textPrimary,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(accountAccent.copy(alpha = 0.13f).solidOver(colors.glassCard))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = if (effectiveAccountEmail.isNotBlank()) {
                                if (isArabic) "تغيير" else "Change"
                            } else {
                                if (isArabic) "اختيار" else "Select"
                            },
                            color = accountAccent,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // 2. Minimal, Professional Auto-Backup Container
            val autoEnabled = googleDriveConfig.enabled
            val autoAccent = if (autoEnabled) colors.adaptiveEmerald else colors.textMuted
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("backup_auto_container"),
                backgroundColor = colors.glassCard,
                borderColor = if (autoEnabled) {
                    colors.adaptiveEmerald.copy(alpha = 0.4f).solidOver(colors.glassCard)
                } else {
                    colors.glassBorderSubtle
                },
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !isBusy) {
                                if (!autoEnabled && !googleDriveConfig.drivePermissionGranted) {
                                    startDriveOperation(PendingDriveOperation.ENABLE_AUTO_BACKUP)
                                } else {
                                    onToggleAutoDriveBackup(!autoEnabled)
                                }
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(
                                    (if (autoEnabled) colors.adaptiveEmerald else colors.adaptiveCyan)
                                        .copy(alpha = 0.13f)
                                        .solidOver(colors.glassCard)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Autorenew,
                                contentDescription = null,
                                tint = if (autoEnabled) colors.adaptiveEmerald else colors.adaptiveCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Auto-Backup",
                                color = colors.textPrimary,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            val autoSubtitle = if (autoEnabled) {
                                val freq = formatAutoBackupIntervalLabel(googleDriveConfig.intervalHours, isArabic)
                                val net = if (googleDriveConfig.wifiOnly) {
                                    if (isArabic) "واي فاي فقط" else "Wi-Fi only"
                                } else {
                                    if (isArabic) "أي شبكة" else "Any network"
                                }
                                "$freq • $net"
                            } else if (effectiveLastTs > 0L) {
                                val dateStr = isolateLtr(formatDate(effectiveLastTs, isArabic))
                                if (isArabic) "آخر نسخة: $dateStr" else "Last backup: $dateStr"
                            } else {
                                if (isArabic) "جدولة تلقائية في الخلفية" else "Automatic background backup"
                            }
                            Text(
                                text = autoSubtitle,
                                color = if (autoEnabled) colors.adaptiveEmerald else colors.textMuted,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Switch(
                            checked = autoEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled && !googleDriveConfig.drivePermissionGranted) {
                                    startDriveOperation(PendingDriveOperation.ENABLE_AUTO_BACKUP)
                                } else {
                                    onToggleAutoDriveBackup(enabled)
                                }
                            },
                            enabled = !isBusy,
                            modifier = Modifier.testTag("backup_auto_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = if (colors.isDark) colors.adaptiveEmerald else Color.White,
                                checkedTrackColor = if (colors.isDark) {
                                    colors.adaptiveEmerald.copy(alpha = 0.35f)
                                } else {
                                    colors.adaptiveEmerald
                                },
                                uncheckedThumbColor = colors.textMuted,
                                uncheckedTrackColor = colors.glassSurface
                            )
                        )
                    }

                    AnimatedVisibility(visible = autoEnabled) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HorizontalDivider(color = colors.glassBorderSubtle, thickness = 0.7.dp)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GoogleDriveAutoBackupConfig.SUPPORTED_INTERVAL_HOURS.forEach { hours ->
                                    val selected = googleDriveConfig.intervalHours == hours
                                    val chipBg = if (selected) {
                                        colors.adaptiveEmerald.copy(alpha = 0.18f).solidOver(colors.glassSurface)
                                    } else {
                                        colors.glassSurface
                                    }
                                    val chipBorder = if (selected) {
                                        colors.adaptiveEmerald.copy(alpha = 0.68f).solidOver(colors.glassSurface)
                                    } else {
                                        colors.glassBorderSubtle
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(chipBg)
                                            .border(1.dp, chipBorder, RoundedCornerShape(11.dp))
                                            .clickable { onSelectAutoDriveIntervalHours(hours) }
                                            .padding(vertical = 8.dp, horizontal = 4.dp)
                                            .testTag("backup_auto_interval_$hours"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = formatAutoBackupChipLabel(hours, isArabic),
                                            color = if (selected) colors.adaptiveEmerald else colors.textSecondary,
                                            fontSize = 12.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            val wifiOn = googleDriveConfig.wifiOnly
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.glassSurface)
                                    .border(1.dp, colors.glassBorderSubtle, RoundedCornerShape(12.dp))
                                    .clickable { onToggleAutoDriveWifiOnly(!wifiOn) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("backup_auto_wifi_button"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Wifi,
                                    contentDescription = null,
                                    tint = if (wifiOn) colors.adaptiveCyan else autoAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (isArabic) "النسخ عبر Wi-Fi فقط" else "Back up on Wi-Fi only",
                                    color = colors.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (wifiOn) {
                                        if (isArabic) "مفعل" else "On"
                                    } else {
                                        if (isArabic) "إيقاف" else "Off"
                                    },
                                    color = if (wifiOn) colors.adaptiveCyan else colors.textMuted,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (effectiveLastTs > 0L) {
                                val dateStr = isolateLtr(formatDate(effectiveLastTs, isArabic))
                                Text(
                                    text = if (isArabic) "آخر نسخة محفوظة: $dateStr" else "Last saved backup: $dateStr",
                                    color = colors.textMuted,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    }
                }
            }

            // 3. Direct Action Buttons: Backup & Restore
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val backupBg = colors.adaptiveEmerald.copy(alpha = 0.16f).solidOver(colors.glassCard)
                val backupBorder = colors.adaptiveEmerald.copy(alpha = 0.52f).solidOver(colors.glassCard)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 58.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(backupBg)
                        .border(1.dp, backupBorder, RoundedCornerShape(18.dp))
                        .clickable(enabled = !isBusy) {
                            StepUpAuthHelper.verifyIfEnabled(
                                context = context,
                                requireBiometric = requireStepUpAuth,
                                title = if (isArabic) "تأكيد الهوية" else "Verify Identity",
                                subtitle = if (isArabic) "تحقق لرفع النسخة الاحتياطية" else "Authenticate to upload backup",
                                cancelText = strings.cancel,
                                onVerified = {
                                    startDriveOperation(PendingDriveOperation.BACKUP_NOW)
                                },
                                onRejected = { err ->
                                    if (!err.isNullOrBlank()) {
                                        showError(null, err)
                                    }
                                }
                            )
                        }
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                        .testTag("backup_now_direct_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (isBackingUp) {
                            CircularProgressIndicator(
                                color = colors.adaptiveEmerald,
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.CloudUpload,
                                contentDescription = null,
                                tint = colors.adaptiveEmerald,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Backup",
                            color = colors.adaptiveEmerald,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                val restoreBg = colors.adaptiveCyan.copy(alpha = 0.15f).solidOver(colors.glassCard)
                val restoreBorder = colors.adaptiveCyan.copy(alpha = 0.50f).solidOver(colors.glassCard)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 58.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(restoreBg)
                        .border(1.dp, restoreBorder, RoundedCornerShape(18.dp))
                        .clickable(enabled = !isBusy) {
                            startDriveOperation(PendingDriveOperation.RESTORE_NOW)
                        }
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                        .testTag("restore_now_direct_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (isRestoring) {
                            CircularProgressIndicator(
                                color = colors.adaptiveCyan,
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.CloudDownload,
                                contentDescription = null,
                                tint = colors.adaptiveCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Restore",
                            color = colors.adaptiveCyan,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 4. Inline Passphrase Entry (only shown if downloaded Drive backup is encrypted and needs password)
            AnimatedVisibility(visible = pendingEncryptedPayload != null) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = colors.glassCard,
                    borderColor = colors.adaptiveAmber.copy(alpha = 0.45f).solidOver(colors.glassCard),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = colors.adaptiveAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isArabic) "النسخة مشفرة — أدخل كلمة المرور للاستعادة" else "Encrypted backup — enter password to restore",
                                color = colors.textPrimary,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        OutlinedTextField(
                            value = decryptPassphrase,
                            onValueChange = {
                                decryptPassphrase = it
                                decryptError = null
                            },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            label = {
                                Text(if (isArabic) "كلمة مرور النسخة" else "Backup password")
                            },
                            isError = decryptError != null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("backup_inline_decrypt_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.adaptiveAmber,
                                unfocusedBorderColor = colors.glassBorderSubtle,
                                focusedTextColor = colors.textPrimary,
                                unfocusedTextColor = colors.textPrimary
                            ),
                            shape = RoundedCornerShape(14.dp)
                        )
                        if (!decryptError.isNullOrBlank()) {
                            Text(
                                text = decryptError!!,
                                color = colors.adaptiveRose,
                                fontSize = 12.sp
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.glassSurface)
                                    .clickable(enabled = !isDecryptingRestore) {
                                        pendingEncryptedPayload = null
                                        decryptPassphrase = ""
                                        decryptError = null
                                    }
                                    .padding(vertical = 11.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = strings.cancel,
                                    color = colors.textSecondary,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.adaptiveCyan.copy(alpha = 0.2f).solidOver(colors.glassCard))
                                    .border(1.dp, colors.adaptiveCyan.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                    .clickable(enabled = !isDecryptingRestore && decryptPassphrase.isNotBlank()) {
                                        val payload = pendingEncryptedPayload ?: return@clickable
                                        scope.launch {
                                            isDecryptingRestore = true
                                            try {
                                                when (onRestoreBackup(payload, decryptPassphrase)) {
                                                    BackupRestoreOutcome.SUCCESS -> {
                                                        pendingEncryptedPayload = null
                                                        decryptPassphrase = ""
                                                        decryptError = null
                                                        showSuccess(
                                                            if (isArabic) "تمت استعادة البيانات بنجاح ✓"
                                                            else "Data restored successfully ✓"
                                                        )
                                                    }
                                                    BackupRestoreOutcome.WRONG_PASSWORD_OR_TAMPERED -> {
                                                        decryptError = if (isArabic) "كلمة المرور غير صحيحة" else "Incorrect backup password"
                                                    }
                                                    BackupRestoreOutcome.INVALID_FORMAT -> {
                                                        decryptError = strings.restoreError
                                                    }
                                                }
                                            } finally {
                                                isDecryptingRestore = false
                                            }
                                        }
                                    }
                                    .padding(vertical = 11.dp)
                                    .testTag("backup_inline_decrypt_confirm"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isDecryptingRestore) {
                                    CircularProgressIndicator(
                                        color = colors.adaptiveCyan,
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text(
                                        text = if (isArabic) "استعادة" else "Restore",
                                        color = colors.adaptiveCyan,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Clean Inline Status Feedback Banner
            AnimatedVisibility(visible = !feedbackMessage.isNullOrBlank()) {
                val msg = feedbackMessage.orEmpty()
                val msgTint = if (feedbackIsError) colors.adaptiveRose else colors.adaptiveEmerald
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = msgTint.copy(alpha = 0.12f).solidOver(colors.glassCard),
                    borderColor = msgTint.copy(alpha = 0.42f).solidOver(colors.glassCard),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (feedbackIsError) Icons.Default.ErrorOutline else Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = msgTint,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = msg,
                                color = colors.textPrimary,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    feedbackMessage = null
                                    driveApiEnableUrl = null
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = strings.cancel,
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        if (!driveApiEnableUrl.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.adaptiveCyan.copy(alpha = 0.16f).solidOver(colors.glassCard))
                                    .border(1.dp, colors.adaptiveCyan.copy(alpha = 0.48f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        val url = driveApiEnableUrl ?: return@clickable
                                        runCatching {
                                            onBeforeExternalFlow()
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                        contentDescription = null,
                                        tint = colors.adaptiveCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isArabic) "تفعيل Google Drive API" else "Enable Google Drive API",
                                        color = colors.adaptiveCyan,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatAutoBackupIntervalLabel(hours: Int, isArabic: Boolean): String = when (hours) {
    6 -> if (isArabic) "كل 6 ساعات" else "Every 6h"
    12 -> if (isArabic) "كل 12 ساعة" else "Every 12h"
    24 -> if (isArabic) "يومياً" else "Daily"
    72 -> if (isArabic) "كل 3 أيام" else "Every 3d"
    168 -> if (isArabic) "أسبوعياً" else "Weekly"
    else -> if (isArabic) "كل $hours ساعة" else "Every ${hours}h"
}

private fun formatAutoBackupChipLabel(hours: Int, isArabic: Boolean): String = when (hours) {
    6 -> if (isArabic) "6س" else "6h"
    12 -> if (isArabic) "12س" else "12h"
    24 -> if (isArabic) "24س" else "24h"
    72 -> if (isArabic) "3أ" else "3d"
    168 -> if (isArabic) "7أ" else "7d"
    else -> "${hours}h"
}
