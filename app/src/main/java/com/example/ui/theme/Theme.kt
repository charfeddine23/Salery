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
    luxDesignEnabled: Boolean = false,
    isArabic: Boolean = false,
    amoledBlackEnabled: Boolean = false,
    glassIntensity: String = "BALANCED",
    cornerStyle: String = "ROUNDED",
    fontStylePreference: String = "DEFAULT",
    tabularNumbersEnabled: Boolean = false,
    layoutDensity: String = "COMFORTABLE",
    reduceMotionEnabled: Boolean = false,
    hapticFeedbackEnabled: Boolean = true,
    liquidGlassOptics: LiquidGlassOpticsConfig = LiquidGlassOpticsConfig(),
    content: @Composable () -> Unit
) {
    val baseGlassColors = ThemeEngineCatalog.resolveColors(
        designStyle = designStyle,
        isDark = darkTheme
    )
    val glassColors = remember(baseGlassColors, amoledBlackEnabled, glassIntensity) {
        baseGlassColors.applyAppearanceOverrides(
            amoledBlack = amoledBlackEnabled,
            glassIntensity = glassIntensity
        )
    }

    val onPrimaryColor = if (glassColors.primaryNeon.luminance() > 0.42f) {
        Color(0xFF0A1220)
    } else {
        Color.White
    }
    val onSecondaryColor = if (glassColors.secondaryNeon.luminance() > 0.42f) {
        Color(0xFF0A1220)
    } else {
        Color.White
    }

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
        luxDesignEnabled,
        tabularNumbersEnabled
    ) {
        buildAppTypography(
            isArabic = isArabic,
            fontStylePreference = fontStylePreference,
            luxDesignEnabled = luxDesignEnabled,
            tabularNumbersEnabled = tabularNumbersEnabled
        )
    }

    val visualConfig = remember(
        amoledBlackEnabled,
        glassIntensity,
        cornerStyle,
        layoutDensity,
        reduceMotionEnabled,
        hapticFeedbackEnabled,
        tabularNumbersEnabled,
        fontStylePreference,
        liquidGlassOptics
    ) {
        AppearanceVisualConfig(
            amoledBlackEnabled = amoledBlackEnabled,
            glassIntensity = glassIntensity,
            cornerStyle = cornerStyle,
            layoutDensity = layoutDensity,
            reduceMotionEnabled = reduceMotionEnabled,
            hapticFeedbackEnabled = hapticFeedbackEnabled,
            tabularNumbersEnabled = tabularNumbersEnabled,
            fontStylePreference = fontStylePreference,
            liquidGlassOptics = liquidGlassOptics
        )
    }

    val systemHaptic = LocalHapticFeedback.current
    val effectiveHaptic = if (hapticFeedbackEnabled) systemHaptic else NoOpHapticFeedback

    ProvideAdaptiveDesign(
        layoutDensity = layoutDensity,
        cornerStyle = cornerStyle
    ) {
        CompositionLocalProvider(
            LocalLiquidGlass provides glassColors,
            LocalLuxDesignEnabled provides luxDesignEnabled,
            LocalReduceMotionEnabled provides reduceMotionEnabled,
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
