package com.example.ui.screens

import android.content.ContextWrapper
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.security.BiometricAuthManager
import com.example.ui.components.AuraVioletActionButton
import com.example.ui.components.VaultixLogoContainer
import com.example.ui.components.hubDisplayFont
import com.example.ui.i18n.APP_NAME
import com.example.ui.i18n.APP_VERSION
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.ArabicStrings
import com.example.ui.i18n.DEVELOPER_NAME
import com.example.ui.i18n.isolateLtr
import com.example.ui.theme.LocalAdaptiveDimens
import com.example.ui.theme.LocalAdaptiveLayoutInfo
import com.example.ui.theme.LocalPowerSavingMode
import com.example.ui.theme.LocalReduceMotionEnabled

@Composable
fun LockScreen(
    onBiometricUnlock: () -> Unit = {},
    onFallbackDisableLock: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = AppStrings.current
    val isArabic = strings is ArabicStrings
    val dimens = LocalAdaptiveDimens.current
    val layoutInfo = LocalAdaptiveLayoutInfo.current
    val font = hubDisplayFont(isArabic)

    val activity = remember(context) {
        var ctx = context
        while (ctx is ContextWrapper) {
            if (ctx is FragmentActivity) return@remember ctx
            ctx = ctx.baseContext
        }
        null
    }

    val canUseBiometrics = activity != null && BiometricAuthManager.isBiometricAvailable(activity)
    val canUseAnyDeviceAuth = activity != null && BiometricAuthManager.canAuthenticateWithDeviceFallback(activity)

    var isVerifying by remember { mutableStateOf(false) }
    var statusText by remember(isArabic, canUseBiometrics, canUseAnyDeviceAuth) {
        mutableStateOf(
            when {
                canUseBiometrics -> if (isArabic) "المس مستشعر البصمة للمتابعة" else "Touch fingerprint sensor to continue"
                canUseAnyDeviceAuth -> if (isArabic) "استخدم رمز أو نقش الجهاز للمتابعة" else "Use device PIN, pattern, or password to unlock"
                else -> if (isArabic) "لم تعد البصمة أو قفل الشاشة مفعّلاً على هذا الجهاز" else "Biometrics and device screen lock are unavailable on this device"
            }
        )
    }
    var isError by remember { mutableStateOf(false) }

    fun launchBiometricPrompt() {
        if (activity == null) return
        if (!canUseAnyDeviceAuth) {
            isVerifying = false
            isError = true
            statusText = if (isArabic) {
                "لا يوجد قفل بصمة أو رمز جهاز نشط — يمكنك المتابعة وتعطيل القفل"
            } else {
                "No device biometric or screen lock found — continue to disable app lock"
            }
            return
        }
        isVerifying = true
        isError = false
        BiometricAuthManager.authenticate(
            activity = activity,
            title = strings.biometricPromptTitle,
            subtitle = strings.biometricPromptSubtitle,
            negativeButtonText = strings.cancel,
            allowDeviceCredential = true,
            onSuccess = {
                isVerifying = false
                isError = false
                statusText = if (isArabic) "تم التحقق بنجاح" else "Verified"
                onBiometricUnlock()
            },
            onError = { errString ->
                isVerifying = false
                isError = true
                statusText = errString
            },
            onFailed = {
                isVerifying = false
                isError = true
                statusText = if (isArabic) "لم يتم التعرف على البصمة. أعد المحاولة." else "Biometrics unverified. Tap to retry."
            }
        )
    }

    LaunchedEffect(canUseAnyDeviceAuth) {
        if (canUseAnyDeviceAuth) {
            launchBiometricPrompt()
        }
    }

    val reduceMotion = LocalReduceMotionEnabled.current || LocalPowerSavingMode.current
    val pulseScale = if (reduceMotion) {
        1f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "lock_pulse")
        val animatedScale by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "lock_pulse_scale"
        )
        animatedScale
    }

    val outerRingSize = if (layoutInfo.isCompactPhone) 128.dp else 148.dp
    val innerRingSize = if (layoutInfo.isCompactPhone) 94.dp else 110.dp
    val ringTint = if (isError) Color(0xFFF43F5E) else Color(0xFF9E82FF)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A0D4F),
                        Color(0xFF0C0724),
                        Color(0xFF05040C)
                    )
                )
            )
    ) {
        // Subtle Royal Indigo radial spotlight matching AuthTransitionLuxuryScreen
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.44f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF5D34FF).copy(alpha = if (isError) 0.12f else 0.22f),
                        Color(0xFF28107D).copy(alpha = 0.09f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = size.minDimension * 0.72f
                ),
                center = Offset(cx, cy),
                radius = size.minDimension * 0.72f
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimens.screenPaddingH, vertical = dimens.spacingLg),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Brand Emblem + Vaultix Identity Pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    AuraGeometricMark(modifier = Modifier.size(22.dp))
                    Text(
                        text = APP_NAME,
                        color = Color.White,
                        fontFamily = font,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.4.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                VaultixLogoContainer(
                    size = if (layoutInfo.isCompactPhone) 54.dp else 64.dp,
                    cornerRadius = 18.dp,
                    padding = 6.dp
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = Color(0xFFB79BFF),
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = strings.biometricSettingsTitle,
                        color = Color.White.copy(alpha = 0.90f),
                        fontFamily = font,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(34.dp))

                // Royal Indigo Pulsing Biometric Target
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(outerRingSize)
                        .scale(if (isVerifying) pulseScale else 1f)
                        .clip(CircleShape)
                        .background(ringTint.copy(alpha = 0.13f))
                        .border(1.5.dp, ringTint.copy(alpha = 0.46f), CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = false, radius = 64.dp, color = Color.White),
                            onClick = { launchBiometricPrompt() }
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .size(innerRingSize)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        ringTint.copy(alpha = 0.28f),
                                        ringTint.copy(alpha = 0.12f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = if (isArabic) "مستشعر البصمة" else "Fingerprint Sensor",
                            tint = if (isError) Color(0xFFFCA5A5) else Color.White,
                            modifier = Modifier.size(if (layoutInfo.isCompactPhone) 52.dp else 60.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Instruction / Status Text
                Text(
                    text = statusText,
                    color = if (isError) Color(0xFFFCA5A5) else Color.White.copy(alpha = 0.78f),
                    fontFamily = font,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Primary Royal Violet Gradient Unlock Pill
                AuraVioletActionButton(
                    text = if (canUseAnyDeviceAuth) {
                        strings.biometricUnlockAction
                    } else if (isArabic) {
                        "فتح القفل وتعطيل الحماية"
                    } else {
                        "Unlock & Disable Lock"
                    },
                    icon = Icons.Default.Fingerprint,
                    accentOverride = if (isError) Color(0xFFE11D48) else null,
                    onClick = {
                        if (canUseAnyDeviceAuth) launchBiometricPrompt() else onFallbackDisableLock()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 320.dp)
                        .testTag("biometric_unlock_button")
                )

                Spacer(modifier = Modifier.height(44.dp))

                // Developer Credit & Version
                Text(
                    text = "${strings.developer}: $DEVELOPER_NAME",
                    color = Color.White.copy(alpha = 0.56f),
                    fontFamily = font,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${isolateLtr("v$APP_VERSION")} • ${strings.updatedLabel}: ${strings.buildDate}",
                    color = Color.White.copy(alpha = 0.40f),
                    fontFamily = font,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
