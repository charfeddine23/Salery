package com.example.ui.components

import android.graphics.PixelFormat
import android.os.Build
import android.view.WindowManager
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import com.example.ui.theme.LiquidGlassTheme
import com.example.ui.theme.LocalAppearanceVisualConfig
import com.example.ui.theme.LocalBaseThemeColors
import com.example.ui.theme.LocalForceOpaqueSettings
import com.example.ui.theme.LocalFullBlurDialogActive
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.LocalModalBlurController
import com.example.ui.theme.LocalReduceMotionEnabled
import com.example.ui.theme.ModalBlurController
import com.example.ui.theme.resolveFullBlurDialogColors

@Composable
fun rememberModalBlurController(): ModalBlurController = remember { ModalBlurController() }

/**
 * Wraps the main Activity content tree so whenever any full-blur modal (data-entry or update dialog)
 * is open, the entire underlying screen blurs 100% via hardware RenderEffect (API 31+) with an
 * atmospheric frosted scrim fallback for older Android versions.
 */
@Composable
fun ModalBlurBackdropHost(
    controller: ModalBlurController,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val reduceMotion = LocalReduceMotionEnabled.current
    val powerSaving = com.example.ui.theme.LocalPowerSavingMode.current
    val isDark = LiquidGlassTheme.colors.isDark
    val isBlurred = controller.isBlurred
    val animatedBlurDp by animateFloatAsState(
        targetValue = if (isBlurred && !powerSaving) 44f else 0f,
        animationSpec = tween(
            durationMillis = if (reduceMotion) 0 else 210,
            easing = FastOutSlowInEasing
        ),
        label = "modal_host_full_blur"
    )
    val animatedFallbackScrim by animateFloatAsState(
        targetValue = if (isBlurred) {
            if (!powerSaving && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (isDark) 0.22f else 0.14f
            } else {
                if (isDark) 0.56f else 0.42f
            }
        } else {
            0f
        },
        animationSpec = tween(
            durationMillis = if (reduceMotion) 0 else 210,
            easing = FastOutSlowInEasing
        ),
        label = "modal_host_scrim"
    )

    val blurModifier = if (!powerSaving && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && animatedBlurDp > 0.5f) {
        Modifier.blur(
            radius = animatedBlurDp.dp,
            edgeTreatment = BlurredEdgeTreatment.Rectangle
        )
    } else {
        Modifier
    }

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(blurModifier),
            content = content
        )
        if (animatedFallbackScrim > 0.005f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (isDark) {
                            Color(0xFF040812).copy(alpha = animatedFallbackScrim)
                        } else {
                            Color(0xFF0F172A).copy(alpha = animatedFallbackScrim)
                        }
                    )
            )
        }
    }
}

/**
 * Replaces raw transparency inside data-entry dialogs & update modals with 100% real-time blur:
 * 1. Acquires [LocalModalBlurController] so the entire Activity host blurs at 44dp behind the dialog.
 * 2. Configures native Android Dialog window blur (FLAG_BLUR_BEHIND + backgroundBlurRadius = 110px on API 31+).
 * 3. Provides solid opaque inner surfaces (cards, inputs, pills) with a frosted crystal dialog shell on API 31+
 *    (and 100% opaque fallback on API < 31) so sharp underlying UI never bleeds through.
 */
@Composable
fun ProvideFullBlurDialogSurface(
    content: @Composable () -> Unit
) {
    val blurController = LocalModalBlurController.current
    DisposableEffect(blurController) {
        blurController?.acquire()
        onDispose {
            blurController?.release()
        }
    }

    val baseThemeColors = LocalBaseThemeColors.current
    val visualConfig = LocalAppearanceVisualConfig.current
    val powerSaving = com.example.ui.theme.LocalPowerSavingMode.current
    val hardwareBlurSupported = !powerSaving && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val dialogColors = remember(baseThemeColors, visualConfig.amoledBlackEnabled, hardwareBlurSupported) {
        baseThemeColors.resolveFullBlurDialogColors(
            amoledBlack = visualConfig.amoledBlackEnabled,
            isHardwareBlurSupported = hardwareBlurSupported
        )
    }
    val modalVisualConfig = remember(visualConfig) {
        visualConfig.copy(
            glassIntensity = "SOLID",
            liquidGlassOptics = visualConfig.liquidGlassOptics.copy(enabled = false)
        )
    }

    val view = LocalView.current
    val isDark = dialogColors.isDark
    if (!view.isInEditMode) {
        SideEffect {
            val dialogWindow = (view.parent as? DialogWindowProvider)?.window ?: return@SideEffect
            runCatching {
                dialogWindow.setFormat(PixelFormat.TRANSLUCENT)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (!powerSaving) {
                        dialogWindow.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                        val params = dialogWindow.attributes
                        if (params.blurBehindRadius != 110) {
                            params.blurBehindRadius = 110
                            dialogWindow.attributes = params
                        }
                        dialogWindow.setBackgroundBlurRadius(110)
                        dialogWindow.setDimAmount(if (isDark) 0.26f else 0.16f)
                    } else {
                        dialogWindow.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                        dialogWindow.setBackgroundBlurRadius(0)
                        dialogWindow.setDimAmount(if (isDark) 0.56f else 0.42f)
                    }
                } else {
                    dialogWindow.setDimAmount(if (isDark) 0.56f else 0.42f)
                }
            }
        }
    }

    CompositionLocalProvider(
        LocalLiquidGlass provides dialogColors,
        LocalForceOpaqueSettings provides true,
        LocalFullBlurDialogActive provides true,
        LocalAppearanceVisualConfig provides modalVisualConfig,
        content = content
    )
}
