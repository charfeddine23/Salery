package com.example.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cloud.GoogleAuthUiState
import com.example.security.StepUpAuthHelper
import com.example.ui.components.GlassCard
import com.example.ui.components.WebVaultPortalHelper
import com.example.ui.components.edgeFadeVerticalContentPadding
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.ArabicStrings
import com.example.ui.i18n.WEB_PORTAL_DEFAULT_URL
import com.example.ui.i18n.isolateLtr
import com.example.ui.theme.LiquidGlassTheme
import com.example.ui.theme.LocalAdaptiveDimens
import com.example.ui.theme.contrastInk
import com.example.ui.theme.solidOver
import kotlinx.coroutines.launch

@Composable
fun WebVersionScreen(
    googleAuthState: GoogleAuthUiState,
    requireStepUpAuth: Boolean,
    onGoogleSignIn: () -> Unit,
    onCheckSyncPinStatus: suspend () -> Result<Boolean>,
    onUpdateSyncPin: suspend (String?) -> Result<Boolean>,
    onBeforeExternalFlow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = AppStrings.current
    val isArabic = strings is ArabicStrings
    val colors = LiquidGlassTheme.colors
    val dimens = LocalAdaptiveDimens.current
    val scope = rememberCoroutineScope()

    val signedIn = googleAuthState as? GoogleAuthUiState.SignedIn

    var activeUrl by remember { mutableStateOf(WebVaultPortalHelper.getUrl(context)) }
    var urlInput by remember { mutableStateOf(activeUrl) }
    var urlFeedback by remember { mutableStateOf<String?>(null) }
    var urlFeedbackIsError by remember { mutableStateOf(false) }

    var isCheckingPinStatus by remember { mutableStateOf(false) }
    var isSyncPinActive by remember { mutableStateOf<Boolean?>(null) }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var showNewPin by remember { mutableStateOf(false) }
    var showConfirmPin by remember { mutableStateOf(false) }
    var isUpdatingPin by remember { mutableStateOf(false) }
    var pinFeedback by remember { mutableStateOf<String?>(null) }
    var pinFeedbackIsError by remember { mutableStateOf(false) }

    LaunchedEffect(signedIn?.uid) {
        if (signedIn == null) {
            isSyncPinActive = null
            isCheckingPinStatus = false
            return@LaunchedEffect
        }
        isCheckingPinStatus = true
        onCheckSyncPinStatus()
            .onSuccess { active -> isSyncPinActive = active }
            .onFailure { isSyncPinActive = null }
        isCheckingPinStatus = false
    }

    fun applySaveUrl(raw: String): Boolean {
        val result = WebVaultPortalHelper.saveUrl(context, raw)
        return result.fold(
            onSuccess = { saved ->
                activeUrl = saved
                urlInput = saved
                urlFeedback = if (isArabic) "تم حفظ رابط الموقع بنجاح ✓" else "Website URL saved ✓"
                urlFeedbackIsError = false
                true
            },
            onFailure = {
                urlFeedback = if (isArabic) "أدخل رابطاً صحيحاً يبدأ بـ https://" else "Enter a valid URL starting with https://"
                urlFeedbackIsError = true
                false
            }
        )
    }

    fun submitPinUpdate(targetPin: String?) {
        if (isUpdatingPin) return
        pinFeedback = null
        pinFeedbackIsError = false

        if (targetPin != null) {
            val clean = targetPin.trim()
            if (clean.length < 4) {
                pinFeedback = if (isArabic) {
                    "الرقم السري للمزامنة يجب أن يكون 4 أحرف أو أرقام على الأقل"
                } else {
                    "Sync password must be at least 4 characters"
                }
                pinFeedbackIsError = true
                return
            }
            if (clean != confirmPin.trim()) {
                pinFeedback = if (isArabic) {
                    "الرقمان السريان غير متطابقين"
                } else {
                    "Sync passwords do not match"
                }
                pinFeedbackIsError = true
                return
            }
        }

        StepUpAuthHelper.verifyIfEnabled(
            context = context,
            requireBiometric = requireStepUpAuth,
            title = if (isArabic) "تأكيد الهوية" else "Verify Identity",
            subtitle = if (isArabic) {
                "تحقق لتعديل الرقم السري للمزامنة"
            } else {
                "Authenticate to update your sync password"
            },
            cancelText = strings.cancel,
            onVerified = {
                scope.launch {
                    isUpdatingPin = true
                    onUpdateSyncPin(targetPin?.trim())
                        .onSuccess { active ->
                            isSyncPinActive = active
                            newPin = ""
                            confirmPin = ""
                            pinFeedbackIsError = false
                            pinFeedback = if (active) {
                                if (isArabic) "تم تحديث الرقم السري للمزامنة بنجاح ✓" else "Sync password updated successfully ✓"
                            } else {
                                if (isArabic) "تم إزالة قفل الرقم السري للمزامنة ✓" else "Sync password lock removed ✓"
                            }
                        }
                        .onFailure { err ->
                            pinFeedbackIsError = true
                            pinFeedback = err.localizedMessage?.takeIf { it.isNotBlank() }
                                ?: if (isArabic) "تعذر تحديث الرقم السري للمزامنة" else "Failed to update sync password"
                        }
                    isUpdatingPin = false
                }
            },
            onRejected = { err ->
                if (!err.isNullOrBlank()) {
                    pinFeedbackIsError = true
                    pinFeedback = err
                }
            }
        )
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
            // 1. Website Settings Card
            val siteAccent = colors.adaptiveCyan
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("web_version_site_settings_card"),
                backgroundColor = colors.glassCard,
                borderColor = siteAccent.copy(alpha = 0.36f).solidOver(colors.glassCard),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(siteAccent.copy(alpha = 0.14f).solidOver(colors.glassCard)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = null,
                                tint = siteAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) "إعدادات الموقع" else "Website Settings",
                                color = colors.textPrimary,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (signedIn != null) {
                                    isolateLtr(signedIn.email.ifBlank { signedIn.displayName })
                                } else {
                                    if (isArabic) "المزامنة السحابية غير متصلة" else "Cloud sync disconnected"
                                },
                                color = if (signedIn != null) colors.adaptiveEmerald else colors.textMuted,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        val statusColor = if (signedIn != null) colors.adaptiveEmerald else colors.adaptiveAmber
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(statusColor.copy(alpha = 0.14f).solidOver(colors.glassCard))
                                .border(1.dp, statusColor.copy(alpha = 0.42f).solidOver(colors.glassCard), CircleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (signedIn != null) {
                                    if (isArabic) "متصل" else "Synced"
                                } else {
                                    if (isArabic) "محلي" else "Local"
                                },
                                color = statusColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        OutlinedTextField(
                            value = urlInput,
                            onValueChange = {
                                urlInput = it
                                urlFeedback = null
                            },
                            singleLine = true,
                            label = {
                                Text(if (isArabic) "رابط الموقع" else "Website URL")
                            },
                            placeholder = {
                                Text(WEB_PORTAL_DEFAULT_URL)
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Uri,
                                imeAction = ImeAction.Done
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("web_version_url_input"),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = siteAccent,
                                unfocusedBorderColor = colors.glassBorderSubtle,
                                focusedTextColor = colors.textPrimary,
                                unfocusedTextColor = colors.textPrimary,
                                focusedLabelColor = siteAccent,
                                unfocusedLabelColor = colors.textMuted
                            )
                        )
                    }

                    AnimatedVisibility(visible = !urlFeedback.isNullOrBlank()) {
                        val fbColor = if (urlFeedbackIsError) colors.adaptiveRose else colors.adaptiveEmerald
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(fbColor.copy(alpha = 0.12f).solidOver(colors.glassCard))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (urlFeedbackIsError) Icons.Default.ErrorOutline else Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = fbColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = urlFeedback.orEmpty(),
                                color = fbColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Save URL
                        Box(
                            modifier = Modifier
                                .weight(1.25f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(13.dp))
                                .background(siteAccent.copy(alpha = 0.16f).solidOver(colors.glassCard))
                                .border(1.dp, siteAccent.copy(alpha = 0.45f).solidOver(colors.glassCard), RoundedCornerShape(13.dp))
                                .clickable { applySaveUrl(urlInput) }
                                .padding(horizontal = 10.dp, vertical = 10.dp)
                                .testTag("web_version_save_url_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Save,
                                    contentDescription = null,
                                    tint = siteAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isArabic) "حفظ الرابط" else "Save URL",
                                    color = siteAccent,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }

                        // Copy URL
                        Box(
                            modifier = Modifier
                                .weight(0.95f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(13.dp))
                                .background(colors.glassSurface)
                                .border(1.dp, colors.glassBorderSubtle, RoundedCornerShape(13.dp))
                                .clickable {
                                    val copyTarget = urlInput.trim().ifBlank { activeUrl }
                                    WebVaultPortalHelper.copyUrlToClipboard(context, copyTarget, isArabic)
                                }
                                .padding(horizontal = 10.dp, vertical = 10.dp)
                                .testTag("web_version_copy_url_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = null,
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (isArabic) "نسخ" else "Copy",
                                    color = colors.textPrimary,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }

                        // Reset to default URL
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(13.dp))
                                .background(colors.glassSurface)
                                .border(1.dp, colors.glassBorderSubtle, RoundedCornerShape(13.dp))
                                .clickable { applySaveUrl(WEB_PORTAL_DEFAULT_URL) }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("web_version_default_url_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.RestartAlt,
                                contentDescription = if (isArabic) "استعادة الافتراضي" else "Reset default URL",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // 2. Sync Password / PIN Card
            val pinAccent = when {
                signedIn == null -> colors.adaptiveAmber
                isSyncPinActive == true -> colors.adaptiveEmerald
                else -> colors.primaryNeon
            }
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("web_version_sync_pin_card"),
                backgroundColor = colors.glassCard,
                borderColor = pinAccent.copy(alpha = 0.36f).solidOver(colors.glassCard),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(pinAccent.copy(alpha = 0.14f).solidOver(colors.glassCard)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = pinAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) "الرقم السري للمزامنة" else "Sync Password",
                                color = colors.textPrimary,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isArabic) {
                                    "تشفير AES-256-GCM لفتح نسخة الويب ومزامنتها"
                                } else {
                                    "AES-256-GCM lock synced with your Web vault"
                                },
                                color = colors.textMuted,
                                fontSize = 11.5.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        if (isCheckingPinStatus) {
                            CircularProgressIndicator(
                                color = pinAccent,
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            val badgeText = when {
                                signedIn == null -> if (isArabic) "غير مسجل" else "Sign In"
                                isSyncPinActive == true -> if (isArabic) "مفعل" else "Active"
                                isSyncPinActive == false -> if (isArabic) "غير معيّن" else "Not Set"
                                else -> if (isArabic) "سحابي" else "Cloud"
                            }
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(pinAccent.copy(alpha = 0.14f).solidOver(colors.glassCard))
                                    .border(1.dp, pinAccent.copy(alpha = 0.42f).solidOver(colors.glassCard), CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = badgeText,
                                    color = pinAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = colors.glassBorderSubtle, thickness = 0.7.dp)

                    if (signedIn == null) {
                        Text(
                            text = if (isArabic) {
                                "سجّل الدخول بحسابك السحابي لتعيين أو تغيير الرقم السري للمزامنة مع نسخة الويب."
                            } else {
                                "Sign in with your Cloud account to set or change the sync password for the Web Version."
                            },
                            color = colors.textSecondary,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.adaptiveEmerald.copy(alpha = 0.16f).solidOver(colors.glassCard))
                                .border(1.dp, colors.adaptiveEmerald.copy(alpha = 0.45f).solidOver(colors.glassCard), RoundedCornerShape(14.dp))
                                .clickable(onClick = onGoogleSignIn)
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("web_version_cloud_signin_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CloudUpload,
                                    contentDescription = null,
                                    tint = colors.adaptiveEmerald,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isArabic) "تسجيل الدخول السحابي" else "Cloud Sign In",
                                    color = colors.adaptiveEmerald,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = newPin,
                            onValueChange = {
                                newPin = it
                                pinFeedback = null
                            },
                            enabled = !isUpdatingPin,
                            singleLine = true,
                            label = {
                                Text(if (isArabic) "الرقم السري الجديد للمزامنة" else "New Sync Password")
                            },
                            placeholder = {
                                Text(if (isArabic) "4 أحرف أو أرقام على الأقل" else "At least 4 characters")
                            },
                            visualTransformation = if (showNewPin) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Next
                            ),
                            trailingIcon = {
                                IconButton(
                                    onClick = { showNewPin = !showNewPin },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = if (showNewPin) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (isArabic) "إظهار أو إخفاء" else "Toggle visibility",
                                        tint = colors.textMuted
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("web_version_new_pin_input"),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = pinAccent,
                                unfocusedBorderColor = colors.glassBorderSubtle,
                                focusedTextColor = colors.textPrimary,
                                unfocusedTextColor = colors.textPrimary,
                                focusedLabelColor = pinAccent,
                                unfocusedLabelColor = colors.textMuted
                            )
                        )

                        OutlinedTextField(
                            value = confirmPin,
                            onValueChange = {
                                confirmPin = it
                                pinFeedback = null
                            },
                            enabled = !isUpdatingPin,
                            singleLine = true,
                            label = {
                                Text(if (isArabic) "تأكيد الرقم السري للمزامنة" else "Confirm Sync Password")
                            },
                            visualTransformation = if (showConfirmPin) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            trailingIcon = {
                                IconButton(
                                    onClick = { showConfirmPin = !showConfirmPin },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = if (showConfirmPin) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (isArabic) "إظهار أو إخفاء" else "Toggle visibility",
                                        tint = colors.textMuted
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("web_version_confirm_pin_input"),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = pinAccent,
                                unfocusedBorderColor = colors.glassBorderSubtle,
                                focusedTextColor = colors.textPrimary,
                                unfocusedTextColor = colors.textPrimary,
                                focusedLabelColor = pinAccent,
                                unfocusedLabelColor = colors.textMuted
                            )
                        )

                        AnimatedVisibility(visible = !pinFeedback.isNullOrBlank()) {
                            val fbColor = if (pinFeedbackIsError) colors.adaptiveRose else colors.adaptiveEmerald
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(fbColor.copy(alpha = 0.12f).solidOver(colors.glassCard))
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (pinFeedbackIsError) Icons.Default.ErrorOutline else Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = fbColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = pinFeedback.orEmpty(),
                                    color = fbColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1.4f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(pinAccent.copy(alpha = 0.18f).solidOver(colors.glassCard))
                                    .border(1.dp, pinAccent.copy(alpha = 0.52f).solidOver(colors.glassCard), RoundedCornerShape(14.dp))
                                    .clickable(enabled = !isUpdatingPin) { submitPinUpdate(newPin) }
                                    .padding(horizontal = 12.dp, vertical = 12.dp)
                                    .testTag("web_version_update_pin_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isUpdatingPin) {
                                        CircularProgressIndicator(
                                            color = pinAccent,
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = null,
                                            tint = pinAccent,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(7.dp))
                                    Text(
                                        text = if (isSyncPinActive == true) {
                                            if (isArabic) "تغيير الرقم السري" else "Change Sync Password"
                                        } else {
                                            if (isArabic) "حفظ الرقم السري" else "Set Sync Password"
                                        },
                                        color = pinAccent,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            if (isSyncPinActive == true) {
                                val removeBg = colors.adaptiveRose.copy(alpha = 0.13f).solidOver(colors.glassCard)
                                Box(
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(removeBg)
                                        .border(1.dp, colors.adaptiveRose.copy(alpha = 0.45f).solidOver(colors.glassCard), RoundedCornerShape(14.dp))
                                        .clickable(enabled = !isUpdatingPin) { submitPinUpdate(null) }
                                        .padding(horizontal = 10.dp, vertical = 12.dp)
                                        .testTag("web_version_remove_pin_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = null,
                                            tint = colors.adaptiveRose,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = if (isArabic) "إزالة" else "Remove",
                                            color = colors.adaptiveRose,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Direct Navigate Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 58.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(siteAccent)
                    .clickable {
                        val targetUrl = if (urlInput.trim() != activeUrl) {
                            if (applySaveUrl(urlInput)) activeUrl else return@clickable
                        } else {
                            activeUrl
                        }
                        onBeforeExternalFlow()
                        WebVaultPortalHelper.openInAnyBrowser(context, targetUrl, isArabic)
                    }
                    .padding(horizontal = 18.dp, vertical = 14.dp)
                    .testTag("web_version_navigate_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = siteAccent.contrastInk(),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Navigate",
                        color = siteAccent.contrastInk(),
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
