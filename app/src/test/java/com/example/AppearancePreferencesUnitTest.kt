package com.example

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.example.data.BackupPayload
import com.example.data.UserSettings
import com.example.ui.theme.DarkLiquidGlassColors
import com.example.ui.theme.DarkNeumorphicColors
import com.example.ui.theme.LightLiquidGlassColors
import com.example.ui.theme.LiquidGlassOpticsConfig
import com.example.ui.theme.LuxArabicFontFamily
import com.example.ui.theme.LuxDisplayFontFamily
import com.example.ui.theme.LuxMonoFontFamily
import com.example.ui.theme.LuxRoundedFontFamily
import com.example.ui.theme.ModalBlurController
import com.example.ui.theme.applyAppearanceOverrides
import com.example.ui.theme.buildAppTypography
import com.example.ui.theme.resolveCornerRadiusOverride
import com.example.ui.theme.resolveFullBlurDialogColors
import com.example.ui.theme.resolveOpaqueSettingsColors
import com.example.ui.theme.resolvePreferredFontFamily
import com.example.ui.theme.solidOver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppearancePreferencesUnitTest {

    @Test
    fun userSettings_appearanceDefaults_areSafeAndPredictable() {
        val defaults = UserSettings()
        assertFalse(defaults.amoledBlackEnabled)
        assertEquals("BALANCED", defaults.glassIntensity)
        assertEquals("ROUNDED", defaults.cornerStyle)
        assertEquals("DEFAULT", defaults.fontStylePreference)
        assertFalse(defaults.tabularNumbersEnabled)
        assertEquals("COMFORTABLE", defaults.layoutDensity)
        assertFalse(defaults.reduceMotionEnabled)
        assertFalse(defaults.powerSavingModeEnabled)
        assertTrue(defaults.hapticFeedbackEnabled)
        assertFalse(defaults.stealthOnLaunch)
        assertFalse(defaults.liquidGlassLabEnabled)
        assertEquals(26f, defaults.liquidGlassCornerRadiusDp, 0.0001f)
        assertEquals(22f, defaults.liquidGlassBlurRadiusDp, 0.0001f)
        assertEquals(16f, defaults.liquidGlassRefractionStrength, 0.0001f)
        assertEquals(0.28f, defaults.liquidGlassEdgeFalloff, 0.0001f)
        assertEquals(1.04f, defaults.liquidGlassLensZoom, 0.0001f)
        assertEquals(2.2f, defaults.liquidGlassRefractionCurve, 0.0001f)
        assertEquals(0.08f, defaults.liquidGlassChromaticDispersion, 0.0001f)
        assertEquals(0.85f, defaults.liquidGlassSpecularStrength, 0.0001f)
        assertEquals(0.40f, defaults.liquidGlassTintAlpha, 0.0001f)
        assertEquals(0.24f, defaults.liquidGlassAccentGlowAlpha, 0.0001f)
    }

    @Test
    fun applyAppearanceOverrides_amoledSetsPitchBlackOnlyInDarkMode() {
        val amoledDark = DarkLiquidGlassColors.applyAppearanceOverrides(
            amoledBlack = true,
            glassIntensity = "BALANCED"
        )
        assertEquals(Color.Black, amoledDark.bgStart)
        assertEquals(Color.Black, amoledDark.bgEnd)

        val amoledLight = LightLiquidGlassColors.applyAppearanceOverrides(
            amoledBlack = true,
            glassIntensity = "BALANCED"
        )
        assertEquals(LightLiquidGlassColors.bgStart, amoledLight.bgStart)
    }

    @Test
    fun applyAppearanceOverrides_glassIntensityScalesAlphaCorrectly() {
        val translucent = DarkLiquidGlassColors.applyAppearanceOverrides(
            amoledBlack = false,
            glassIntensity = "TRANSLUCENT"
        )
        val solid = DarkLiquidGlassColors.applyAppearanceOverrides(
            amoledBlack = false,
            glassIntensity = "SOLID"
        )
        assertTrue(translucent.glassCard.alpha < DarkLiquidGlassColors.glassCard.alpha)
        assertTrue(solid.glassCard.alpha >= 0.88f)
    }

    @Test
    fun resolveCornerRadiusOverride_mapsAllFourCornerStyles() {
        assertEquals(20.dp, resolveCornerRadiusOverride(20.dp, "ROUNDED"))
        assertTrue(resolveCornerRadiusOverride(20.dp, "SHARP") < resolveCornerRadiusOverride(20.dp, "MEDIUM"))
        assertTrue(resolveCornerRadiusOverride(20.dp, "MEDIUM") < resolveCornerRadiusOverride(20.dp, "ROUNDED"))
        assertTrue(resolveCornerRadiusOverride(20.dp, "PILL") > resolveCornerRadiusOverride(20.dp, "ROUNDED"))
    }

    @Test
    fun applyAppearanceOverrides_liquidGlassOpticsTransformsNeumorphicAndLightSurfacesToGlass() {
        val optics = LiquidGlassOpticsConfig(
            enabled = true,
            tintAlpha = 0.36f,
            specularStrength = 1.0f
        )
        val glassOverNeumorphic = DarkNeumorphicColors.applyAppearanceOverrides(
            amoledBlack = false,
            glassIntensity = "BALANCED",
            liquidGlassOptics = optics
        )
        assertTrue(glassOverNeumorphic.glassCard.alpha in 0.34f..0.38f)
        assertTrue(glassOverNeumorphic.glassSurface.alpha < glassOverNeumorphic.glassCard.alpha)
        assertTrue(glassOverNeumorphic.dialogBackground.alpha in 0.68f..0.88f)

        val glassLight = LightLiquidGlassColors.applyAppearanceOverrides(
            amoledBlack = false,
            glassIntensity = "BALANCED",
            liquidGlassOptics = optics
        )
        assertTrue(glassLight.glassCard.alpha in 0.50f..0.55f)
        assertTrue(glassLight.dialogBackground.alpha >= 0.76f)
    }

    @Test
    fun typographyResolution_respectsFontStyleAndTabularFlag() {
        assertEquals(
            FontFamily.Default,
            resolvePreferredFontFamily(isArabic = false, fontStylePreference = "DEFAULT")
        )
        assertEquals(
            LuxDisplayFontFamily,
            resolvePreferredFontFamily(isArabic = false, fontStylePreference = "MODERN")
        )
        assertEquals(
            LuxArabicFontFamily,
            resolvePreferredFontFamily(isArabic = true, fontStylePreference = "MODERN")
        )
        assertEquals(
            LuxRoundedFontFamily,
            resolvePreferredFontFamily(isArabic = false, fontStylePreference = "ROUNDED")
        )
        assertEquals(
            LuxMonoFontFamily,
            resolvePreferredFontFamily(isArabic = true, fontStylePreference = "MONO")
        )

        val withTnum = buildAppTypography(
            isArabic = false,
            fontStylePreference = "MODERN",
            tabularNumbersEnabled = true
        )
        assertEquals("tnum", withTnum.bodyLarge.fontFeatureSettings)

        val withoutTnum = buildAppTypography(
            isArabic = false,
            fontStylePreference = "MODERN",
            tabularNumbersEnabled = false
        )
        assertNull(withoutTnum.bodyLarge.fontFeatureSettings)
    }

    @Test
    fun liquidGlassStyle_defaultsAreDarkModeOpticsReady() {
        val style = com.example.ui.components.LiquidGlassStyle()
        assertEquals(24.dp, style.cornerRadius)
        assertEquals(22.dp, style.blurRadius)
        assertTrue(style.tintAlpha in 0.25f..0.60f)
        assertTrue(style.specularStrength >= 0.7f)
        assertTrue(style.refractionStrength > 0f)
        assertEquals(0.28f, style.edgeFalloff, 0.0001f)
        assertEquals(1.04f, style.lensZoom, 0.0001f)
        assertEquals(2.2f, style.refractionCurve, 0.0001f)
        assertEquals(0.08f, style.chromaticDispersion, 0.0001f)
        assertTrue(style.accentGlowAlpha in 0.10f..0.35f)
    }

    @Test
    fun backupPayload_preservesAppearancePreferencesAndLegacyDefaults() {
        val payload = BackupPayload(
            exportTimestamp = 1700000000000L,
            appVersion = "1.0.5",
            developer = "Test",
            transactions = emptyList(),
            debts = emptyList(),
            salaryAmount = 85000.0,
            salaryPayday = 25,
            salaryEmployer = "Enterprise",
            amoledBlackEnabled = true,
            glassIntensity = "TRANSLUCENT",
            cornerStyle = "PILL",
            fontStylePreference = "MONO",
            tabularNumbersEnabled = true,
            layoutDensity = "COMPACT",
            reduceMotionEnabled = true,
            powerSavingModeEnabled = true,
            hapticFeedbackEnabled = false,
            stealthOnLaunch = true,
            breathingGlowEnabled = false
        )
        assertEquals(true, payload.amoledBlackEnabled)
        assertEquals("TRANSLUCENT", payload.glassIntensity)
        assertEquals("PILL", payload.cornerStyle)
        assertEquals("MONO", payload.fontStylePreference)
        assertEquals(true, payload.tabularNumbersEnabled)
        assertEquals("COMPACT", payload.layoutDensity)
        assertEquals(true, payload.reduceMotionEnabled)
        assertEquals(true, payload.powerSavingModeEnabled)
        assertEquals(false, payload.hapticFeedbackEnabled)
        assertEquals(true, payload.stealthOnLaunch)
        assertEquals(false, payload.breathingGlowEnabled)

        val legacyPayload = BackupPayload(
            exportTimestamp = 1700000000000L,
            appVersion = "1.0.0",
            developer = "Test",
            transactions = emptyList(),
            debts = emptyList(),
            salaryAmount = 50000.0,
            salaryPayday = 1,
            salaryEmployer = "Org"
        )
        assertNull(legacyPayload.glassIntensity)
        assertNull(legacyPayload.liquidGlassLabEnabled)
        assertNull(legacyPayload.powerSavingModeEnabled)
    }

    @Test
    fun backupPayload_preservesLiquidGlassLabOpticsAndConfigDefaults() {
        val opticsConfig = com.example.ui.theme.LiquidGlassOpticsConfig()
        assertFalse(opticsConfig.enabled)
        assertEquals(26f, opticsConfig.cornerRadiusDp, 0.0001f)
        assertEquals(22f, opticsConfig.blurRadiusDp, 0.0001f)
        assertEquals(16f, opticsConfig.refractionStrength, 0.0001f)
        assertEquals(0.28f, opticsConfig.edgeFalloff, 0.0001f)
        assertEquals(1.04f, opticsConfig.lensZoom, 0.0001f)
        assertEquals(2.2f, opticsConfig.refractionCurve, 0.0001f)
        assertEquals(0.08f, opticsConfig.chromaticDispersion, 0.0001f)
        assertEquals(0.85f, opticsConfig.specularStrength, 0.0001f)
        assertEquals(0.40f, opticsConfig.tintAlpha, 0.0001f)
        assertEquals(0.24f, opticsConfig.accentGlowAlpha, 0.0001f)

        val payload = BackupPayload(
            exportTimestamp = 1700000000000L,
            appVersion = "1.0.5",
            developer = "Test",
            transactions = emptyList(),
            debts = emptyList(),
            salaryAmount = 85000.0,
            salaryPayday = 25,
            salaryEmployer = "Enterprise",
            liquidGlassLabEnabled = true,
            liquidGlassCornerRadiusDp = 30f,
            liquidGlassBlurRadiusDp = 28f,
            liquidGlassRefractionStrength = 21f,
            liquidGlassEdgeFalloff = 0.35f,
            liquidGlassLensZoom = 1.08f,
            liquidGlassRefractionCurve = 2.8f,
            liquidGlassChromaticDispersion = 0.14f,
            liquidGlassSpecularStrength = 1.1f,
            liquidGlassTintAlpha = 0.48f,
            liquidGlassAccentGlowAlpha = 0.32f
        )
        assertEquals(true, payload.liquidGlassLabEnabled)
        assertEquals(30f, payload.liquidGlassCornerRadiusDp ?: -1f, 0.01f)
        assertEquals(28f, payload.liquidGlassBlurRadiusDp ?: -1f, 0.01f)
        assertEquals(21f, payload.liquidGlassRefractionStrength ?: -1f, 0.01f)
        assertEquals(0.35f, payload.liquidGlassEdgeFalloff ?: -1f, 0.005f)
        assertEquals(1.08f, payload.liquidGlassLensZoom ?: -1f, 0.005f)
        assertEquals(2.8f, payload.liquidGlassRefractionCurve ?: -1f, 0.01f)
        assertEquals(0.14f, payload.liquidGlassChromaticDispersion ?: -1f, 0.005f)
        assertEquals(1.1f, payload.liquidGlassSpecularStrength ?: -1f, 0.01f)
        assertEquals(0.48f, payload.liquidGlassTintAlpha ?: -1f, 0.005f)
        assertEquals(0.32f, payload.liquidGlassAccentGlowAlpha ?: -1f, 0.005f)
    }

    @Test
    fun resolveOpaqueSettingsColors_forcesFullAlphaEvenWhenTranslucentAndGlassLabActive() {
        val optics = LiquidGlassOpticsConfig(
            enabled = true,
            tintAlpha = 0.28f,
            specularStrength = 1.0f
        )
        listOf(DarkLiquidGlassColors, LightLiquidGlassColors, DarkNeumorphicColors).forEach { preset ->
            val translucentBase = preset.applyAppearanceOverrides(
                amoledBlack = false,
                glassIntensity = "TRANSLUCENT",
                liquidGlassOptics = optics
            )
            assertTrue(translucentBase.glassCard.alpha < 0.9f)

            val opaqueSettings = preset.resolveOpaqueSettingsColors(amoledBlack = false)
            assertEquals(1f, opaqueSettings.bgStart.alpha, 0.0001f)
            assertEquals(1f, opaqueSettings.bgCenter.alpha, 0.0001f)
            assertEquals(1f, opaqueSettings.bgEnd.alpha, 0.0001f)
            assertEquals(1f, opaqueSettings.glassCard.alpha, 0.0001f)
            assertEquals(1f, opaqueSettings.glassSurface.alpha, 0.0001f)
            assertEquals(1f, opaqueSettings.dialogBackground.alpha, 0.0001f)
            assertEquals(1f, opaqueSettings.glassBorder.alpha, 0.0001f)
            assertEquals(1f, opaqueSettings.glassBorderSubtle.alpha, 0.0001f)

            val amoledSettings = preset.resolveOpaqueSettingsColors(amoledBlack = true)
            assertEquals(1f, amoledSettings.glassCard.alpha, 0.0001f)
            assertEquals(1f, amoledSettings.dialogBackground.alpha, 0.0001f)
            if (preset.isDark) {
                assertEquals(Color.Black, amoledSettings.bgStart)
                assertEquals(Color.Black, amoledSettings.bgEnd)
            }
        }

        val blended = Color(0xFF38BDF8).copy(alpha = 0.16f).solidOver(Color(0xFF0A111D))
        assertEquals(1f, blended.alpha, 0.0001f)
    }

    @Test
    fun modalBlurController_tracksNestedAcquiredDialogsSafely() {
        val controller = ModalBlurController()
        assertFalse(controller.isBlurred)

        controller.acquire()
        assertTrue(controller.isBlurred)

        // Stacked modal dialog (e.g., AddOrEditVaultKeyDialog -> AppPresetPickerDialog)
        controller.acquire()
        assertTrue(controller.isBlurred)

        controller.release()
        assertTrue(controller.isBlurred)

        controller.release()
        assertFalse(controller.isBlurred)

        // Extra release must clamp safely at 0 and never go negative
        controller.release()
        assertFalse(controller.isBlurred)
        controller.acquire()
        assertTrue(controller.isBlurred)
    }

    @Test
    fun resolveFullBlurDialogColors_keepsInnerSurfacesOpaqueAndEnablesFrostedShellOnApi31() {
        listOf(DarkLiquidGlassColors, LightLiquidGlassColors, DarkNeumorphicColors).forEach { preset ->
            listOf(false, true).forEach { amoled ->
                val api31Colors = preset.resolveFullBlurDialogColors(
                    amoledBlack = amoled,
                    isHardwareBlurSupported = true
                )
                assertEquals(1f, api31Colors.glassCard.alpha, 0.0001f)
                assertEquals(1f, api31Colors.glassSurface.alpha, 0.0001f)
                assertEquals(1f, api31Colors.glassBorder.alpha, 0.0001f)
                assertEquals(1f, api31Colors.glassBorderSubtle.alpha, 0.0001f)
                val expectedShellAlpha = if (preset.isDark) 0.82f else 0.86f
                assertEquals(expectedShellAlpha, api31Colors.dialogBackground.alpha, 0.005f)

                val legacyColors = preset.resolveFullBlurDialogColors(
                    amoledBlack = amoled,
                    isHardwareBlurSupported = false
                )
                assertEquals(1f, legacyColors.glassCard.alpha, 0.0001f)
                assertEquals(1f, legacyColors.glassSurface.alpha, 0.0001f)
                assertEquals(1f, legacyColors.glassBorder.alpha, 0.0001f)
                assertEquals(1f, legacyColors.glassBorderSubtle.alpha, 0.0001f)
                assertEquals(1f, legacyColors.dialogBackground.alpha, 0.0001f)
            }
        }
    }
}
