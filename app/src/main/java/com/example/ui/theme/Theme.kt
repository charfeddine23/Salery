package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

private object NoOpHapticFeedback : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
}

@Composable
fun VaultixTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    designStyle: String = "LIQUID_GLASS",
    isArabic: Boolean = false,
    amoledBlackEnabled: Boolean = false,
    glassIntensity: String = "BALANCED",
    cornerStyle: String = "ROUNDED",
    fontStylePreference: String = "DEFAULT",
    tabularNumbersEnabled: Boolean = false,
    layoutDensity: String = "COMFORTABLE",
    reduceMotionEnabled: Boolean = false,
    powerSavingModeEnabled: Boolean = false,
    hapticFeedbackEnabled: Boolean = true,
    liquidGlassOptics: LiquidGlassOpticsConfig = LiquidGlassOpticsConfig(),
    content: @Composable () -> Unit
) {
    val effectiveReduceMotion = reduceMotionEnabled || powerSavingModeEnabled
    val effectiveGlassIntensity = if (powerSavingModeEnabled) "SOLID" else glassIntensity
    val effectiveOptics = if (powerSavingModeEnabled) {
        liquidGlassOptics.copy(enabled = false)
    } else {
        liquidGlassOptics
    }

    val baseGlassColors = ThemeEngineCatalog.resolveColors(
        designStyle = designStyle,
        isDark = darkTheme
    )
    val glassColors = remember(baseGlassColors, amoledBlackEnabled, effectiveGlassIntensity, effectiveOptics) {
        baseGlassColors.applyAppearanceOverrides(
            amoledBlack = amoledBlackEnabled,
            glassIntensity = effectiveGlassIntensity,
            liquidGlassOptics = effectiveOptics
        )
    }

    val onPrimaryColor = glassColors.primaryNeon.contrastInk()
    val onSecondaryColor = glassColors.secondaryNeon.contrastInk()

    val materialColors = if (darkTheme) {
        darkColorScheme(
            primary = glassColors.primaryNeon,
            onPrimary = onPrimaryColor,
            primaryContainer = glassColors.primaryNeon.copy(alpha = 0.24f),
            onPrimaryContainer = glassColors.textPrimary,
            secondary = glassColors.secondaryNeon,
            onSecondary = onSecondaryColor,
            background = glassColors.bgStart,
            onBackground = glassColors.textPrimary,
            surface = glassColors.glassSurface,
            onSurface = glassColors.textPrimary,
            surfaceVariant = glassColors.glassCard,
            onSurfaceVariant = glassColors.textSecondary,
            outline = glassColors.glassBorderSubtle,
            error = glassColors.errorColor,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = glassColors.primaryNeon,
            onPrimary = onPrimaryColor,
            primaryContainer = glassColors.primaryNeon.copy(alpha = 0.16f),
            onPrimaryContainer = glassColors.textPrimary,
            secondary = glassColors.secondaryNeon,
            onSecondary = onSecondaryColor,
            background = glassColors.bgStart,
            onBackground = glassColors.textPrimary,
            surface = glassColors.glassSurface,
            onSurface = glassColors.textPrimary,
            surfaceVariant = glassColors.glassCard,
            onSurfaceVariant = glassColors.textSecondary,
            outline = glassColors.glassBorderSubtle,
            error = glassColors.errorColor,
            onError = Color.White
        )
    }

    val activeTypography = remember(
        isArabic,
        fontStylePreference,
        tabularNumbersEnabled
    ) {
        buildAppTypography(
            isArabic = isArabic,
            fontStylePreference = fontStylePreference,
            tabularNumbersEnabled = tabularNumbersEnabled
        )
    }

    val visualConfig = remember(
        amoledBlackEnabled,
        effectiveGlassIntensity,
        cornerStyle,
        layoutDensity,
        effectiveReduceMotion,
        powerSavingModeEnabled,
        hapticFeedbackEnabled,
        tabularNumbersEnabled,
        fontStylePreference,
        effectiveOptics
    ) {
        AppearanceVisualConfig(
            amoledBlackEnabled = amoledBlackEnabled,
            glassIntensity = effectiveGlassIntensity,
            cornerStyle = cornerStyle,
            layoutDensity = layoutDensity,
            reduceMotionEnabled = effectiveReduceMotion,
            powerSavingModeEnabled = powerSavingModeEnabled,
            hapticFeedbackEnabled = hapticFeedbackEnabled,
            tabularNumbersEnabled = tabularNumbersEnabled,
            fontStylePreference = fontStylePreference,
            liquidGlassOptics = effectiveOptics
        )
    }

    val systemHaptic = LocalHapticFeedback.current
    val effectiveHaptic = if (hapticFeedbackEnabled) systemHaptic else NoOpHapticFeedback

    ProvideAdaptiveDesign(
        layoutDensity = layoutDensity,
        cornerStyle = cornerStyle
    ) {
        CompositionLocalProvider(
            LocalBaseThemeColors provides baseGlassColors,
            LocalLiquidGlass provides glassColors,
            LocalReduceMotionEnabled provides effectiveReduceMotion,
            LocalPowerSavingMode provides powerSavingModeEnabled,
            LocalAppearanceVisualConfig provides visualConfig,
            LocalHapticFeedback provides effectiveHaptic
        ) {
            MaterialTheme(
                colorScheme = materialColors,
                typography = activeTypography,
                content = content
            )
        }
    }
}
