package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.security.VaultCryptoManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserSettings(
    val salaryAmount: Double = 85000.0,
    val salaryPayday: Int = 25,
    val salaryEmployer: String = "Enterprise Algiers",
    val salaryAutoCredit: Boolean = true,
    val lastCreditedMonthYear: String = "",
    val biometricEnabled: Boolean = false,
    val autoLockTimeoutSeconds: Int = 30,
    val language: String = "en", // "en" or "ar"
    val themeMode: String = "DARK", // "DARK", "LIGHT", or "SYSTEM"
    val designStyle: String = "AURA_FINTECH", // "AURA_FINTECH", "LIQUID_GLASS", "NEUMORPHISM", etc.
    val lastBackupTimestamp: Long = 0L,
    val stealthMode: Boolean = false,
    val savingsWalletBalance: Double = 0.0,
    val savingsExternalBalance: Double = 0.0,
    val savingsGoalAmount: Double = 0.0,
    val savingsHistoryJson: String = "[]",
    val includeAssetsInSavingsTotal: Boolean = false,
    val goldAssetHoldingsJson: String = "[]",
    val classicCardBankStyle: String = "EDAHABIA",
    val classicCardHolderName: String = "CARDHOLDER",
    val classicCardNumber: String = "",
    val classicCardExpiry: String = "11/29",
    val classicCardCvc: String = "",
    val breathingGlowEnabled: Boolean = true,
    val screenshotProtectionEnabled: Boolean = false,
    val vaultKeysJson: String = "[]",
    val ccpAccountsJson: String = "[]",
    val visaCardProvider: String = "DEFAULT", // "DEFAULT", "REDOTPAY", "BYBIT", "BINANCE"
    val visaCardHolderName: String = "CARDHOLDER",
    val visaCardNumber: String = "",
    val visaCardExpiry: String = "08/28",
    val visaCardCvc: String = "",
    val visaCardBalance: Double = 0.0,
    val thirdCardEnabled: Boolean = false,
    val thirdCardProvider: String = "BINANCE", // "DEFAULT", "REDOTPAY", "BYBIT", "BINANCE"
    val thirdCardHolderName: String = "CARDHOLDER",
    val thirdCardNumber: String = "",
    val thirdCardExpiry: String = "08/28",
    val thirdCardCvc: String = "",
    val thirdCardBalance: Double = 0.0,
    val binanceHoldingsJson: String = "[]",
    val binancePricesJson: String = "[]",
    val binanceLastPriceSyncMillis: Long = 0L,
    val squareMarketSnapshotJson: String = "",
    val squareLastPriceSyncMillis: Long = 0L,
    val squareDailyBaselineJson: String = "",
    val squarePinnedIdsJson: String = "[\"XAU_SPOT\",\"XAU_24K\",\"XAU_18K\",\"EUR\",\"USD\"]",
    val squareSyncIntervalMinutes: Int = 60,
    val squareEnabledSourceIdsJson: String = "",
    val baridiMobSmsSyncEnabled: Boolean = true,
    val pendingSmsSuggestionsJson: String = "[]",
    val processedSmsKeysJson: String = "[]",
    val smsSyncBaselineTimestampMillis: Long = 0L,
    val latestSmsBalanceAmount: Double = -1.0,
    val latestSmsBalanceUpdatedAt: Long = 0L,
    val latestSmsBalanceRawSnippet: String = "",
    val smsBalanceHistoryJson: String = "[]",
    val detectedSmsTaxesJson: String = "[]",
    val detectedFailedSmsTransactionsJson: String = "[]",
    val dismissedFailedSmsIdsJson: String = "[]",
    val autoAddTaxesEnabled: Boolean = false,
    val autoAddTaxesBaselineMillis: Long = 0L,
    val hasCompletedPermissionsOnboarding: Boolean = false,
    val hasLocalAccount: Boolean = false,
    val localUsername: String = "",
    val localWilayaCode: String = "",
    val localWilayaName: String = "",
    val localCommuneName: String = "",
    val cardHubOrderJson: String = CardHubOrder.DEFAULT_JSON,
    val firstName: String = "",
    val lastName: String = "",
    val profileAvatarPath: String = "",
    val amoledBlackEnabled: Boolean = false,
    val glassIntensity: String = "BALANCED", // "TRANSLUCENT", "BALANCED", "SOLID"
    val cornerStyle: String = "ROUNDED", // "SHARP", "MEDIUM", "ROUNDED", "PILL"
    val fontStylePreference: String = "DEFAULT", // "DEFAULT", "MODERN", "ROUNDED", "MONO"
    val tabularNumbersEnabled: Boolean = false,
    val layoutDensity: String = "COMFORTABLE", // "COMPACT", "COMFORTABLE", "LARGE"
    val reduceMotionEnabled: Boolean = false,
    val powerSavingModeEnabled: Boolean = false,
    val hapticFeedbackEnabled: Boolean = true,
    val stealthOnLaunch: Boolean = false,
    val liquidGlassLabEnabled: Boolean = false,
    val liquidGlassCornerRadiusDp: Float = 26f,
    val liquidGlassBlurRadiusDp: Float = 22f,
    val liquidGlassRefractionStrength: Float = 16f,
    val liquidGlassEdgeFalloff: Float = 0.28f,
    val liquidGlassLensZoom: Float = 1.04f,
    val liquidGlassRefractionCurve: Float = 2.2f,
    val liquidGlassChromaticDispersion: Float = 0.08f,
    val liquidGlassSpecularStrength: Float = 0.85f,
    val liquidGlassTintAlpha: Float = 0.40f,
    val liquidGlassAccentGlowAlpha: Float = 0.24f
)

enum class PrefsPersistenceMode {
    GUEST_LOCAL,
    CLOUD_MEMORY,
    SIGNED_OUT
}

object SessionMetaStore {
    private const val META_PREFS_NAME = "vaultix_session_meta"
    private const val AUTH_UI_PREFS_NAME = "vaultix_auth_ui_prefs"
    private const val CLOUD_APPEARANCE_PREFS_NAME = "vaultix_cloud_appearance_mirror"
    private const val LEGACY_SHARED_PREFS_NAME = "salerypelse_prefs"

    const val REALM_NONE = "NONE"
    const val REALM_GUEST = "GUEST"
    const val REALM_CLOUD = "CLOUD"

    private fun metaPrefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(META_PREFS_NAME, Context.MODE_PRIVATE)

    private fun authUiPrefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(AUTH_UI_PREFS_NAME, Context.MODE_PRIVATE)

    private fun cloudAppearancePrefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(CLOUD_APPEARANCE_PREFS_NAME, Context.MODE_PRIVATE)

    fun getSessionRealm(context: Context): String =
        metaPrefs(context).getString("session_realm", "").orEmpty()

    fun setSessionRealm(context: Context, realm: String, cloudUid: String = "") {
        metaPrefs(context).edit()
            .putString("session_realm", realm)
            .putString("cloud_uid", if (realm == REALM_CLOUD) cloudUid else "")
            .commit()
    }

    fun getLastCloudUid(context: Context): String =
        metaPrefs(context).getString("cloud_uid", "").orEmpty()

    fun isExplicitGoogleSignedOut(context: Context): Boolean =
        metaPrefs(context).getBoolean("google_explicit_signed_out", false)

    fun setExplicitGoogleSignedOut(context: Context, value: Boolean) {
        metaPrefs(context).edit().putBoolean("google_explicit_signed_out", value).commit()
    }

    fun getLastCloudSyncMillis(context: Context): Long =
        metaPrefs(context).getLong("last_cloud_sync_millis", 0L)

    fun setLastCloudSyncMillis(context: Context, millis: Long) {
        metaPrefs(context).edit().putLong("last_cloud_sync_millis", millis).commit()
    }

    fun hasCloudBiometricGate(context: Context, uid: String): Boolean {
        if (uid.isBlank()) return false
        return metaPrefs(context).contains("cloud_biometric_gate_$uid")
    }

    fun isCloudBiometricGateEnabled(context: Context, uid: String): Boolean {
        if (uid.isBlank()) return false
        return metaPrefs(context).getBoolean("cloud_biometric_gate_$uid", false)
    }

    fun setCloudBiometricGate(context: Context, uid: String, enabled: Boolean) {
        if (uid.isBlank()) return
        metaPrefs(context).edit().putBoolean("cloud_biometric_gate_$uid", enabled).commit()
    }

    fun clearCloudBiometricGate(context: Context, uid: String) {
        if (uid.isBlank()) return
        metaPrefs(context).edit().remove("cloud_biometric_gate_$uid").commit()
    }

    fun getQuickAccountActive(context: Context): Boolean =
        metaPrefs(context).getBoolean("saved_quick_account_active", false)

    fun getQuickAccountName(context: Context): String =
        metaPrefs(context).getString("saved_quick_account_name", "").orEmpty()

    fun getQuickAccountEmail(context: Context): String =
        metaPrefs(context).getString("saved_quick_account_email", "").orEmpty()

    fun getQuickAccountIsCloud(context: Context): Boolean =
        metaPrefs(context).getBoolean("saved_quick_account_is_cloud", false)

    fun getQuickAccountUid(context: Context): String =
        metaPrefs(context).getString("saved_quick_account_uid", "").orEmpty()

    fun saveQuickAccount(
        context: Context,
        displayName: String,
        email: String = "",
        isCloudLinked: Boolean = false,
        uid: String = ""
    ) {
        metaPrefs(context).edit()
            .putBoolean("saved_quick_account_active", true)
            .putString("saved_quick_account_name", displayName)
            .putString("saved_quick_account_email", email)
            .putBoolean("saved_quick_account_is_cloud", isCloudLinked)
            .putString("saved_quick_account_uid", uid)
            .commit()
    }

    fun clearQuickAccount(context: Context) {
        metaPrefs(context).edit()
            .putBoolean("saved_quick_account_active", false)
            .remove("saved_quick_account_name")
            .remove("saved_quick_account_email")
            .remove("saved_quick_account_is_cloud")
            .remove("saved_quick_account_uid")
            .commit()
    }

    fun readAuthUiLanguage(context: Context): String =
        authUiPrefs(context).getString("auth_ui_language", "en") ?: "en"

    fun readAuthUiThemeMode(context: Context): String =
        authUiPrefs(context).getString("auth_ui_theme_mode", "DARK") ?: "DARK"

    fun writeAuthUiPreferences(context: Context, language: String? = null, themeMode: String? = null) {
        authUiPrefs(context).edit().apply {
            if (language != null) putString("auth_ui_language", language)
            if (themeMode != null) putString("auth_ui_theme_mode", themeMode)
        }.commit()
    }

    fun resetAuthUiPreferences(context: Context) {
        authUiPrefs(context).edit().clear().commit()
    }

    fun saveCloudAppearanceMirror(
        context: Context,
        uid: String,
        settings: UserSettings,
        commitSync: Boolean = false
    ) {
        val cleanUid = uid.trim()
        if (cleanUid.isEmpty()) return
        val editor = cloudAppearancePrefs(context).edit()
            .putBoolean("${cleanUid}_has_mirror", true)
            .putString("${cleanUid}_language", settings.language)
            .putString("${cleanUid}_theme_mode", settings.themeMode)
            .putString("${cleanUid}_design_style", settings.designStyle)
            .putBoolean("${cleanUid}_amoled_black", settings.amoledBlackEnabled)
            .putString("${cleanUid}_glass_intensity", settings.glassIntensity)
            .putString("${cleanUid}_corner_style", settings.cornerStyle)
            .putString("${cleanUid}_font_style", settings.fontStylePreference)
            .putBoolean("${cleanUid}_tabular_numbers", settings.tabularNumbersEnabled)
            .putString("${cleanUid}_layout_density", settings.layoutDensity)
            .putBoolean("${cleanUid}_reduce_motion", settings.reduceMotionEnabled)
            .putBoolean("${cleanUid}_power_saving", settings.powerSavingModeEnabled)
            .putBoolean("${cleanUid}_haptic_feedback", settings.hapticFeedbackEnabled)
            .putBoolean("${cleanUid}_stealth_mode", settings.stealthMode)
            .putBoolean("${cleanUid}_stealth_on_launch", settings.stealthOnLaunch)
            .putBoolean("${cleanUid}_breathing_glow", settings.breathingGlowEnabled)
            .putBoolean("${cleanUid}_screenshot_protection", settings.screenshotProtectionEnabled)
            .putInt("${cleanUid}_auto_lock_timeout", settings.autoLockTimeoutSeconds)
            .putString("${cleanUid}_card_hub_order", settings.cardHubOrderJson)
            .putString("${cleanUid}_classic_card_bank_style", settings.classicCardBankStyle)
            .putString("${cleanUid}_classic_card_expiry", settings.classicCardExpiry)
            .putString("${cleanUid}_visa_card_provider", settings.visaCardProvider)
            .putString("${cleanUid}_visa_card_expiry", settings.visaCardExpiry)
            .putBoolean("${cleanUid}_third_card_enabled", settings.thirdCardEnabled)
            .putString("${cleanUid}_third_card_provider", settings.thirdCardProvider)
            .putString("${cleanUid}_third_card_expiry", settings.thirdCardExpiry)
            .putBoolean("${cleanUid}_include_assets_in_savings", settings.includeAssetsInSavingsTotal)
            .putBoolean("${cleanUid}_sms_sync_enabled", settings.baridiMobSmsSyncEnabled)
            .putBoolean("${cleanUid}_auto_add_taxes_enabled", settings.autoAddTaxesEnabled)
            .putLong("${cleanUid}_auto_add_taxes_baseline", settings.autoAddTaxesBaselineMillis)
            .putLong("${cleanUid}_sms_sync_baseline", settings.smsSyncBaselineTimestampMillis)
            .putString("${cleanUid}_salary_amount", settings.salaryAmount.toString())
            .putInt("${cleanUid}_salary_payday", settings.salaryPayday)
            .putString("${cleanUid}_salary_employer", settings.salaryEmployer)
            .putBoolean("${cleanUid}_salary_auto_credit", settings.salaryAutoCredit)
            .putString("${cleanUid}_square_pinned_ids", settings.squarePinnedIdsJson)
            .putInt("${cleanUid}_square_sync_interval", settings.squareSyncIntervalMinutes.coerceIn(0, 1440))
            .putString("${cleanUid}_square_enabled_sources", settings.squareEnabledSourceIdsJson)
            .putBoolean("${cleanUid}_permissions_onboarded", settings.hasCompletedPermissionsOnboarding)
            .putLong("${cleanUid}_last_backup_ts", settings.lastBackupTimestamp)
            .putBoolean("${cleanUid}_lg_lab_enabled", settings.liquidGlassLabEnabled)
            .putFloat("${cleanUid}_lg_corner_radius", settings.liquidGlassCornerRadiusDp.coerceIn(8f, 36f))
            .putFloat("${cleanUid}_lg_blur_radius", settings.liquidGlassBlurRadiusDp.coerceIn(0f, 34f))
            .putFloat("${cleanUid}_lg_refraction", settings.liquidGlassRefractionStrength.coerceIn(0f, 28f))
            .putFloat("${cleanUid}_lg_edge_falloff", settings.liquidGlassEdgeFalloff.coerceIn(0.10f, 0.60f))
            .putFloat("${cleanUid}_lg_lens_zoom", settings.liquidGlassLensZoom.coerceIn(0.90f, 1.15f))
            .putFloat("${cleanUid}_lg_refraction_curve", settings.liquidGlassRefractionCurve.coerceIn(1.0f, 4.0f))
            .putFloat("${cleanUid}_lg_dispersion", settings.liquidGlassChromaticDispersion.coerceIn(0.0f, 0.30f))
            .putFloat("${cleanUid}_lg_specular", settings.liquidGlassSpecularStrength.coerceIn(0f, 1.4f))
            .putFloat("${cleanUid}_lg_tint_alpha", settings.liquidGlassTintAlpha.coerceIn(0.12f, 0.78f))
            .putFloat("${cleanUid}_lg_accent_glow", settings.liquidGlassAccentGlowAlpha.coerceIn(0f, 0.50f))
        if (commitSync) {
            editor.commit()
        } else {
            editor.apply()
        }
    }

    fun readCloudMirroredLanguage(context: Context, uid: String): String? {
        val cleanUid = uid.trim()
        if (cleanUid.isEmpty()) return null
        val prefs = cloudAppearancePrefs(context)
        if (!prefs.getBoolean("${cleanUid}_has_mirror", false)) return null
        return prefs.getString("${cleanUid}_language", null)?.takeIf { it == "ar" || it == "en" }
    }

    fun applyCloudAppearanceMirror(
        context: Context,
        uid: String,
        base: UserSettings
    ): UserSettings {
        val cleanUid = uid.trim()
        if (cleanUid.isEmpty()) return base
        val prefs = cloudAppearancePrefs(context)
        if (!prefs.getBoolean("${cleanUid}_has_mirror", false)) return base
        fun safeFloat(key: String, default: Float, min: Float, max: Float): Float {
            val v = runCatching { prefs.getFloat(key, default) }.getOrDefault(default)
            return if (v.isFinite()) v.coerceIn(min, max) else default
        }
        val parsedSalaryAmount = prefs.getString("${cleanUid}_salary_amount", null)
            ?.toDoubleOrNull()
            ?.takeIf { it.isFinite() && it >= 0.0 }
            ?: base.salaryAmount
        return base.copy(
            language = prefs.getString("${cleanUid}_language", base.language)
                ?.takeIf { it == "ar" || it == "en" } ?: base.language,
            themeMode = prefs.getString("${cleanUid}_theme_mode", base.themeMode)
                ?.takeIf { it in setOf("DARK", "LIGHT", "SYSTEM") } ?: base.themeMode,
            designStyle = prefs.getString("${cleanUid}_design_style", base.designStyle)
                ?.takeIf { it.isNotBlank() } ?: base.designStyle,
            amoledBlackEnabled = prefs.getBoolean("${cleanUid}_amoled_black", base.amoledBlackEnabled),
            glassIntensity = prefs.getString("${cleanUid}_glass_intensity", base.glassIntensity)
                ?.takeIf { it in setOf("TRANSLUCENT", "BALANCED", "SOLID") } ?: base.glassIntensity,
            cornerStyle = prefs.getString("${cleanUid}_corner_style", base.cornerStyle)
                ?.takeIf { it in setOf("SHARP", "MEDIUM", "ROUNDED", "PILL") } ?: base.cornerStyle,
            fontStylePreference = prefs.getString("${cleanUid}_font_style", base.fontStylePreference)
                ?.takeIf { it in setOf("DEFAULT", "MODERN", "ROUNDED", "MONO") } ?: base.fontStylePreference,
            tabularNumbersEnabled = prefs.getBoolean("${cleanUid}_tabular_numbers", base.tabularNumbersEnabled),
            layoutDensity = prefs.getString("${cleanUid}_layout_density", base.layoutDensity)
                ?.takeIf { it in setOf("COMPACT", "COMFORTABLE", "LARGE") } ?: base.layoutDensity,
            reduceMotionEnabled = prefs.getBoolean("${cleanUid}_reduce_motion", base.reduceMotionEnabled),
            powerSavingModeEnabled = prefs.getBoolean("${cleanUid}_power_saving", base.powerSavingModeEnabled),
            hapticFeedbackEnabled = prefs.getBoolean("${cleanUid}_haptic_feedback", base.hapticFeedbackEnabled),
            stealthMode = prefs.getBoolean("${cleanUid}_stealth_mode", base.stealthMode),
            stealthOnLaunch = prefs.getBoolean("${cleanUid}_stealth_on_launch", base.stealthOnLaunch),
            breathingGlowEnabled = prefs.getBoolean("${cleanUid}_breathing_glow", base.breathingGlowEnabled),
            screenshotProtectionEnabled = prefs.getBoolean("${cleanUid}_screenshot_protection", base.screenshotProtectionEnabled),
            autoLockTimeoutSeconds = prefs.getInt("${cleanUid}_auto_lock_timeout", base.autoLockTimeoutSeconds),
            cardHubOrderJson = prefs.getString("${cleanUid}_card_hub_order", base.cardHubOrderJson)
                ?.takeIf { it.isNotBlank() } ?: base.cardHubOrderJson,
            classicCardBankStyle = prefs.getString("${cleanUid}_classic_card_bank_style", base.classicCardBankStyle)
                ?.takeIf { it.isNotBlank() } ?: base.classicCardBankStyle,
            classicCardExpiry = prefs.getString("${cleanUid}_classic_card_expiry", base.classicCardExpiry)
                ?.takeIf { it.isNotBlank() } ?: base.classicCardExpiry,
            visaCardProvider = prefs.getString("${cleanUid}_visa_card_provider", base.visaCardProvider)
                ?.takeIf { it.isNotBlank() } ?: base.visaCardProvider,
            visaCardExpiry = prefs.getString("${cleanUid}_visa_card_expiry", base.visaCardExpiry)
                ?.takeIf { it.isNotBlank() } ?: base.visaCardExpiry,
            thirdCardEnabled = prefs.getBoolean("${cleanUid}_third_card_enabled", base.thirdCardEnabled),
            thirdCardProvider = prefs.getString("${cleanUid}_third_card_provider", base.thirdCardProvider)
                ?.takeIf { it.isNotBlank() } ?: base.thirdCardProvider,
            thirdCardExpiry = prefs.getString("${cleanUid}_third_card_expiry", base.thirdCardExpiry)
                ?.takeIf { it.isNotBlank() } ?: base.thirdCardExpiry,
            includeAssetsInSavingsTotal = prefs.getBoolean("${cleanUid}_include_assets_in_savings", base.includeAssetsInSavingsTotal),
            baridiMobSmsSyncEnabled = prefs.getBoolean("${cleanUid}_sms_sync_enabled", base.baridiMobSmsSyncEnabled),
            autoAddTaxesEnabled = prefs.getBoolean("${cleanUid}_auto_add_taxes_enabled", base.autoAddTaxesEnabled),
            autoAddTaxesBaselineMillis = prefs.getLong("${cleanUid}_auto_add_taxes_baseline", base.autoAddTaxesBaselineMillis),
            smsSyncBaselineTimestampMillis = prefs.getLong("${cleanUid}_sms_sync_baseline", base.smsSyncBaselineTimestampMillis),
            salaryAmount = parsedSalaryAmount,
            salaryPayday = prefs.getInt("${cleanUid}_salary_payday", base.salaryPayday).coerceIn(1, 31),
            salaryEmployer = prefs.getString("${cleanUid}_salary_employer", base.salaryEmployer)
                ?: base.salaryEmployer,
            salaryAutoCredit = prefs.getBoolean("${cleanUid}_salary_auto_credit", base.salaryAutoCredit),
            squarePinnedIdsJson = prefs.getString("${cleanUid}_square_pinned_ids", base.squarePinnedIdsJson)
                ?.takeIf { it.isNotBlank() } ?: base.squarePinnedIdsJson,
            squareSyncIntervalMinutes = prefs.getInt("${cleanUid}_square_sync_interval", base.squareSyncIntervalMinutes).coerceIn(0, 1440),
            squareEnabledSourceIdsJson = prefs.getString("${cleanUid}_square_enabled_sources", base.squareEnabledSourceIdsJson)
                ?: base.squareEnabledSourceIdsJson,
            hasCompletedPermissionsOnboarding = prefs.getBoolean("${cleanUid}_permissions_onboarded", base.hasCompletedPermissionsOnboarding),
            lastBackupTimestamp = prefs.getLong("${cleanUid}_last_backup_ts", base.lastBackupTimestamp),
            liquidGlassLabEnabled = prefs.getBoolean("${cleanUid}_lg_lab_enabled", base.liquidGlassLabEnabled),
            liquidGlassCornerRadiusDp = safeFloat("${cleanUid}_lg_corner_radius", base.liquidGlassCornerRadiusDp, 8f, 36f),
            liquidGlassBlurRadiusDp = safeFloat("${cleanUid}_lg_blur_radius", base.liquidGlassBlurRadiusDp, 0f, 34f),
            liquidGlassRefractionStrength = safeFloat("${cleanUid}_lg_refraction", base.liquidGlassRefractionStrength, 0f, 28f),
            liquidGlassEdgeFalloff = safeFloat("${cleanUid}_lg_edge_falloff", base.liquidGlassEdgeFalloff, 0.10f, 0.60f),
            liquidGlassLensZoom = safeFloat("${cleanUid}_lg_lens_zoom", base.liquidGlassLensZoom, 0.90f, 1.15f),
            liquidGlassRefractionCurve = safeFloat("${cleanUid}_lg_refraction_curve", base.liquidGlassRefractionCurve, 1.0f, 4.0f),
            liquidGlassChromaticDispersion = safeFloat("${cleanUid}_lg_dispersion", base.liquidGlassChromaticDispersion, 0.0f, 0.30f),
            liquidGlassSpecularStrength = safeFloat("${cleanUid}_lg_specular", base.liquidGlassSpecularStrength, 0f, 1.4f),
            liquidGlassTintAlpha = safeFloat("${cleanUid}_lg_tint_alpha", base.liquidGlassTintAlpha, 0.12f, 0.78f),
            liquidGlassAccentGlowAlpha = safeFloat("${cleanUid}_lg_accent_glow", base.liquidGlassAccentGlowAlpha, 0f, 0.50f)
        )
    }

    fun clearCloudAppearanceMirror(context: Context, uid: String) {
        val cleanUid = uid.trim()
        if (cleanUid.isEmpty()) return
        val prefs = cloudAppearancePrefs(context)
        val prefix = "${cleanUid}_"
        val editor = prefs.edit()
        for (k in prefs.all.keys) {
            if (k.startsWith(prefix)) {
                editor.remove(k)
            }
        }
        editor.commit()
    }

    fun purgeLegacySharedStorageOnce(context: Context) {
        val meta = metaPrefs(context)
        if (meta.getBoolean("legacy_shared_storage_purged_v1", false)) return
        val appCtx = context.applicationContext
        val legacyPrefs = appCtx.getSharedPreferences(LEGACY_SHARED_PREFS_NAME, Context.MODE_PRIVATE)
        if (!meta.contains("google_explicit_signed_out") && legacyPrefs.contains("google_explicit_signed_out")) {
            meta.edit()
                .putBoolean(
                    "google_explicit_signed_out",
                    legacyPrefs.getBoolean("google_explicit_signed_out", false)
                )
                .commit()
        }
        legacyPrefs.edit().clear().commit()
        AppDatabase.deleteLegacySharedDatabaseIfPresent(appCtx)
        runCatching { java.io.File(appCtx.filesDir, "profile_avatar.jpg").delete() }
        meta.edit().putBoolean("legacy_shared_storage_purged_v1", true).commit()
    }

    fun resolveStartupRealm(context: Context): String {
        val appCtx = context.applicationContext
        purgeLegacySharedStorageOnce(appCtx)
        return when (getSessionRealm(appCtx)) {
            REALM_CLOUD -> REALM_CLOUD
            REALM_NONE -> REALM_NONE
            REALM_GUEST -> REALM_GUEST
            else -> {
                val guestHasAccount = appCtx
                    .getSharedPreferences("vaultix_guest_prefs", Context.MODE_PRIVATE)
                    .getBoolean("has_local_account_v1", false)
                if (guestHasAccount) REALM_GUEST else REALM_NONE
            }
        }
    }
}

class PreferencesManager(context: Context) {
    private val appContext: Context = context.applicationContext
    private val guestPrefs: SharedPreferences =
        appContext.getSharedPreferences(GUEST_PREFS_NAME, Context.MODE_PRIVATE)

    @Volatile
    private var persistenceMode: PrefsPersistenceMode = when (SessionMetaStore.resolveStartupRealm(appContext)) {
        SessionMetaStore.REALM_CLOUD -> PrefsPersistenceMode.CLOUD_MEMORY
        SessionMetaStore.REALM_GUEST -> PrefsPersistenceMode.GUEST_LOCAL
        else -> PrefsPersistenceMode.SIGNED_OUT
    }

    @Volatile
    private var preservedEncryptedBlobs: Map<String, String> = emptyMap()

    @Volatile
    private var secretsWarmed: Boolean = false

    @Volatile
    private var hasExternalPrefChange: Boolean = true

    private val cachedEncryptedSecrets = HashMap<String, Pair<String, String>>()

    private val _settingsFlow = MutableStateFlow(
        when (persistenceMode) {
            PrefsPersistenceMode.GUEST_LOCAL -> loadSettings(decryptSecrets = false)
            PrefsPersistenceMode.CLOUD_MEMORY -> {
                val lastUid = SessionMetaStore.getLastCloudUid(appContext)
                SessionMetaStore.applyCloudAppearanceMirror(
                    appContext,
                    lastUid,
                    UserSettings(
                        hasLocalAccount = true,
                        biometricEnabled = SessionMetaStore.isCloudBiometricGateEnabled(
                            appContext,
                            lastUid
                        ),
                        language = SessionMetaStore.readAuthUiLanguage(appContext),
                        themeMode = SessionMetaStore.readAuthUiThemeMode(appContext)
                    )
                )
            }
            PrefsPersistenceMode.SIGNED_OUT -> buildCleanSignedOutSettings()
        }
    )
    val settingsFlow: StateFlow<UserSettings> = _settingsFlow.asStateFlow()

    @Volatile
    private var isSelfUpdating = false

    @Volatile
    var onCloudMemoryUpdated: ((UserSettings, UserSettings, Boolean) -> Unit)? = null

    private val prefChangeListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        if (!isSelfUpdating && persistenceMode == PrefsPersistenceMode.GUEST_LOCAL) {
            hasExternalPrefChange = true
            _settingsFlow.value = loadSettings(decryptSecrets = secretsWarmed)
        }
    }

    init {
        guestPrefs.registerOnSharedPreferenceChangeListener(prefChangeListener)
    }

    @Synchronized
    fun snapshotGuestSettingsDecrypted(): UserSettings {
        secretsWarmed = true
        return loadSettings(decryptSecrets = true)
    }

    private fun buildCleanSignedOutSettings(): UserSettings {
        return UserSettings(
            hasLocalAccount = false,
            language = SessionMetaStore.readAuthUiLanguage(appContext),
            themeMode = SessionMetaStore.readAuthUiThemeMode(appContext)
        )
    }

    @Synchronized
    fun switchToGuestMode(activateAccount: Boolean? = null) {
        persistenceMode = PrefsPersistenceMode.GUEST_LOCAL
        secretsWarmed = true
        hasExternalPrefChange = true
        cachedEncryptedSecrets.clear()
        val loaded = loadSettings(decryptSecrets = true)
        if (activateAccount != null && loaded.hasLocalAccount != activateAccount) {
            writeGuestSettings(loaded.copy(hasLocalAccount = activateAccount), commitSync = true)
        } else {
            _settingsFlow.value = loaded
        }
    }

    @Synchronized
    fun switchToCloudMemoryMode(initialSettings: UserSettings) {
        persistenceMode = PrefsPersistenceMode.CLOUD_MEMORY
        secretsWarmed = true
        hasExternalPrefChange = false
        preservedEncryptedBlobs = emptyMap()
        cachedEncryptedSecrets.clear()
        SessionMetaStore.writeAuthUiPreferences(
            context = appContext,
            language = initialSettings.language,
            themeMode = initialSettings.themeMode
        )
        val activeUid = SessionMetaStore.getLastCloudUid(appContext)
        if (activeUid.isNotBlank()) {
            SessionMetaStore.saveCloudAppearanceMirror(appContext, activeUid, initialSettings)
        }
        _settingsFlow.value = initialSettings
    }

    @Synchronized
    fun switchToSignedOutMode(resetAuthUiPreferences: Boolean = true) {
        persistenceMode = PrefsPersistenceMode.SIGNED_OUT
        secretsWarmed = true
        hasExternalPrefChange = false
        preservedEncryptedBlobs = emptyMap()
        cachedEncryptedSecrets.clear()
        if (resetAuthUiPreferences) {
            SessionMetaStore.resetAuthUiPreferences(appContext)
        }
        _settingsFlow.value = buildCleanSignedOutSettings()
    }

    /**
     * Decrypts Android Keystore-protected secrets off the Main Thread after Frame 1 completes
     * (only applicable for Guest local storage; Cloud sessions hold secrets strictly in RAM).
     */
    @Synchronized
    fun warmDecryptedSecrets() {
        if (secretsWarmed) return
        secretsWarmed = true
        if (persistenceMode == PrefsPersistenceMode.GUEST_LOCAL && preservedEncryptedBlobs.isNotEmpty()) {
            _settingsFlow.value = loadSettings(decryptSecrets = true)
        }
    }

    private fun safeDouble(all: Map<String, *>, key: String, default: Double): Double {
        return try {
            when (val raw = all[key]) {
                is Double -> raw
                is Number -> raw.toDouble()
                is String -> raw.toDoubleOrNull() ?: default
                else -> default
            }
        } catch (_: Exception) {
            default
        }
    }

    private fun safeInt(all: Map<String, *>, key: String, default: Int): Int {
        return try {
            when (val raw = all[key]) {
                is Int -> raw
                is Number -> raw.toInt()
                is String -> raw.toIntOrNull() ?: default
                else -> default
            }
        } catch (_: Exception) {
            default
        }
    }

    private fun safeLong(all: Map<String, *>, key: String, default: Long): Long {
        return try {
            when (val raw = all[key]) {
                is Long -> raw
                is Number -> raw.toLong()
                is String -> raw.toLongOrNull() ?: default
                else -> default
            }
        } catch (_: Exception) {
            default
        }
    }

    private fun safeFloat(all: Map<String, *>, key: String, default: Float, min: Float, max: Float): Float {
        return try {
            val parsed = when (val raw = all[key]) {
                is Float -> raw
                is Number -> raw.toFloat()
                is String -> raw.toFloatOrNull() ?: default
                else -> default
            }
            if (parsed.isFinite()) parsed.coerceIn(min, max) else default
        } catch (_: Exception) {
            default
        }
    }

    private fun safeBoolean(all: Map<String, *>, key: String, default: Boolean): Boolean {
        return try {
            when (val raw = all[key]) {
                is Boolean -> raw
                is String -> raw.toBooleanStrictOrNull() ?: default
                else -> default
            }
        } catch (_: Exception) {
            default
        }
    }

    private fun safeString(all: Map<String, *>, key: String, default: String): String {
        return try {
            when (val raw = all[key]) {
                is String -> raw
                null -> default
                else -> raw.toString()
            }
        } catch (_: Exception) {
            default
        }
    }

    private fun safeDecryptedString(
        all: Map<String, *>,
        key: String,
        default: String,
        preserved: MutableMap<String, String>,
        decryptSecrets: Boolean
    ): String {
        val raw = safeString(all, key, default)
        if (raw == default && raw.isEmpty()) return default
        if (!decryptSecrets && raw.startsWith("v1_gcm$")) {
            preserved[key] = raw
            return default
        }
        val decrypted = VaultCryptoManager.decryptSensitiveOrNull(raw)
        if (decrypted == null) {
            preserved[key] = raw
            return default
        }
        return decrypted.ifEmpty { default }
    }

    private fun encodeSensitiveOrPreserve(
        key: String,
        value: String,
        default: String,
        preserved: Map<String, String>
    ): String {
        val failedBlob = preserved[key]
        if (failedBlob != null && value == default) {
            return failedBlob
        }
        val cached = cachedEncryptedSecrets[key]
        if (cached != null && cached.first == value && cached.second.isNotBlank()) {
            return cached.second
        }
        val encrypted = VaultCryptoManager.encryptSensitive(value)
        cachedEncryptedSecrets[key] = value to encrypted
        return encrypted
    }

    private fun loadSettings(decryptSecrets: Boolean = true): UserSettings {
        val all = guestPrefs.all
        val vaultFallback = safeDouble(all, "vault_locked_amount", 0.0)
        val savedSavings = safeDouble(all, "savings_wallet_balance", vaultFallback)
        val failedEncrypted = HashMap<String, String>()
        val loaded = UserSettings(
            salaryAmount = safeDouble(all, "salary_amount", 85000.0),
            salaryPayday = safeInt(all, "salary_payday", 25),
            salaryEmployer = safeString(all, "salary_employer", "Enterprise Algiers"),
            salaryAutoCredit = safeBoolean(all, "salary_auto_credit", true),
            lastCreditedMonthYear = safeString(all, "last_credited_month", ""),
            biometricEnabled = safeBoolean(all, "biometric_enabled", false),
            autoLockTimeoutSeconds = safeInt(all, "auto_lock_timeout_seconds", 30),
            language = safeString(all, "app_language", "en"),
            themeMode = safeString(all, "theme_mode", "DARK"),
            designStyle = safeString(all, "design_style", "AURA_FINTECH"),
            lastBackupTimestamp = safeLong(all, "last_backup_time", 0L),
            stealthMode = safeBoolean(all, "stealth_mode", false),
            savingsWalletBalance = savedSavings,
            savingsExternalBalance = safeDouble(all, "savings_external_balance", 0.0).coerceAtLeast(0.0),
            savingsGoalAmount = safeDouble(all, "savings_goal_amount", 0.0),
            savingsHistoryJson = safeString(all, "savings_history_json", "[]"),
            includeAssetsInSavingsTotal = safeBoolean(all, "include_assets_in_savings_total", false),
            goldAssetHoldingsJson = safeString(all, "gold_asset_holdings_json", "[]"),
            classicCardBankStyle = safeString(all, "classic_card_bank_style", "EDAHABIA"),
            classicCardHolderName = safeString(all, "classic_card_holder", "CARDHOLDER"),
            classicCardNumber = safeDecryptedString(all, "classic_card_number", "", failedEncrypted, decryptSecrets),
            classicCardExpiry = safeString(all, "classic_card_expiry", "11/29"),
            classicCardCvc = safeDecryptedString(all, "classic_card_cvc", "", failedEncrypted, decryptSecrets),
            breathingGlowEnabled = safeBoolean(all, "breathing_glow_enabled", true),
            screenshotProtectionEnabled = safeBoolean(all, "screenshot_protection_enabled", false),
            vaultKeysJson = safeDecryptedString(all, "vault_keys_json", "[]", failedEncrypted, decryptSecrets),
            ccpAccountsJson = safeDecryptedString(all, "ccp_accounts_json", "[]", failedEncrypted, decryptSecrets),
            visaCardProvider = safeString(all, "visa_card_provider", "DEFAULT"),
            visaCardHolderName = safeString(all, "visa_card_holder", "CARDHOLDER"),
            visaCardNumber = safeDecryptedString(all, "visa_card_number", "", failedEncrypted, decryptSecrets),
            visaCardExpiry = safeString(all, "visa_card_expiry", "08/28"),
            visaCardCvc = safeDecryptedString(all, "visa_card_cvc", "", failedEncrypted, decryptSecrets),
            visaCardBalance = safeDouble(all, "visa_card_balance", 0.0).coerceAtLeast(0.0),
            thirdCardEnabled = safeBoolean(all, "third_card_enabled", false),
            thirdCardProvider = safeString(all, "third_card_provider", "BINANCE"),
            thirdCardHolderName = safeString(all, "third_card_holder", "CARDHOLDER"),
            thirdCardNumber = safeDecryptedString(all, "third_card_number", "", failedEncrypted, decryptSecrets),
            thirdCardExpiry = safeString(all, "third_card_expiry", "08/28"),
            thirdCardCvc = safeDecryptedString(all, "third_card_cvc", "", failedEncrypted, decryptSecrets),
            thirdCardBalance = safeDouble(all, "third_card_balance", 0.0).coerceAtLeast(0.0),
            binanceHoldingsJson = safeString(all, "binance_holdings_json", "[]"),
            binancePricesJson = safeString(all, "binance_prices_json", "[]"),
            binanceLastPriceSyncMillis = safeLong(all, "binance_last_price_sync_millis", 0L),
            squareMarketSnapshotJson = safeString(all, "square_market_snapshot_json", ""),
            squareLastPriceSyncMillis = safeLong(all, "square_last_price_sync_millis", 0L),
            squareDailyBaselineJson = safeString(all, "square_daily_baseline_json", ""),
            squarePinnedIdsJson = safeString(all, "square_pinned_ids_json", "[\"XAU_SPOT\",\"XAU_24K\",\"XAU_18K\",\"EUR\",\"USD\"]"),
            squareSyncIntervalMinutes = safeInt(all, "square_sync_interval_minutes", 60).coerceIn(0, 1440),
            squareEnabledSourceIdsJson = safeString(all, "square_enabled_source_ids_json", ""),
            baridiMobSmsSyncEnabled = safeBoolean(all, "baridimob_sms_sync_enabled", true),
            pendingSmsSuggestionsJson = safeString(all, "pending_sms_suggestions_json", "[]"),
            processedSmsKeysJson = safeString(all, "processed_sms_keys_json", "[]"),
            smsSyncBaselineTimestampMillis = safeLong(all, "sms_sync_baseline_millis", 0L),
            latestSmsBalanceAmount = safeDouble(all, "latest_sms_balance_amount", -1.0),
            latestSmsBalanceUpdatedAt = safeLong(all, "latest_sms_balance_updated_at", 0L),
            latestSmsBalanceRawSnippet = safeString(all, "latest_sms_balance_snippet", ""),
            smsBalanceHistoryJson = safeString(all, "sms_balance_history_json", "[]"),
            detectedSmsTaxesJson = safeString(all, "detected_sms_taxes_json", "[]"),
            detectedFailedSmsTransactionsJson = safeString(all, "detected_failed_sms_transactions_json", "[]"),
            dismissedFailedSmsIdsJson = safeString(all, "dismissed_failed_sms_ids_json", "[]"),
            autoAddTaxesEnabled = safeBoolean(all, "auto_add_taxes_enabled", false),
            autoAddTaxesBaselineMillis = safeLong(all, "auto_add_taxes_baseline_millis", 0L),
            hasCompletedPermissionsOnboarding = safeBoolean(all, "has_completed_permissions_onboarding", false),
            hasLocalAccount = safeBoolean(all, "has_local_account_v1", false),
            localUsername = safeString(all, "local_username_v1", ""),
            localWilayaCode = safeString(all, "local_wilaya_code_v1", ""),
            localWilayaName = safeString(all, "local_wilaya_name_v1", ""),
            localCommuneName = safeString(all, "local_commune_name_v1", ""),
            cardHubOrderJson = safeString(all, "card_hub_order_json_v1", CardHubOrder.DEFAULT_JSON),
            firstName = safeString(all, "local_first_name_v1", ""),
            lastName = safeString(all, "local_last_name_v1", ""),
            profileAvatarPath = safeString(all, "profile_avatar_path_v1", ""),
            amoledBlackEnabled = safeBoolean(all, "amoled_black_enabled", false),
            glassIntensity = safeString(all, "glass_intensity", "BALANCED")
                .takeIf { it in setOf("TRANSLUCENT", "BALANCED", "SOLID") } ?: "BALANCED",
            cornerStyle = safeString(all, "corner_style", "ROUNDED")
                .takeIf { it in setOf("SHARP", "MEDIUM", "ROUNDED", "PILL") } ?: "ROUNDED",
            fontStylePreference = safeString(all, "font_style_preference", "DEFAULT")
                .takeIf { it in setOf("DEFAULT", "MODERN", "ROUNDED", "MONO") } ?: "DEFAULT",
            tabularNumbersEnabled = safeBoolean(all, "tabular_numbers_enabled", false),
            layoutDensity = safeString(all, "layout_density", "COMFORTABLE")
                .takeIf { it in setOf("COMPACT", "COMFORTABLE", "LARGE") } ?: "COMFORTABLE",
            reduceMotionEnabled = safeBoolean(all, "reduce_motion_enabled", false),
            powerSavingModeEnabled = safeBoolean(all, "power_saving_mode_enabled", false),
            hapticFeedbackEnabled = safeBoolean(all, "haptic_feedback_enabled", true),
            stealthOnLaunch = safeBoolean(all, "stealth_on_launch", false),
            liquidGlassLabEnabled = safeBoolean(all, "liquid_glass_lab_enabled", false),
            liquidGlassCornerRadiusDp = safeFloat(all, "liquid_glass_corner_radius_dp", 26f, 8f, 36f),
            liquidGlassBlurRadiusDp = safeFloat(all, "liquid_glass_blur_radius_dp", 22f, 0f, 34f),
            liquidGlassRefractionStrength = safeFloat(all, "liquid_glass_refraction_strength", 16f, 0f, 28f),
            liquidGlassEdgeFalloff = safeFloat(all, "liquid_glass_edge_falloff", 0.28f, 0.10f, 0.60f),
            liquidGlassLensZoom = safeFloat(all, "liquid_glass_lens_zoom", 1.04f, 0.90f, 1.15f),
            liquidGlassRefractionCurve = safeFloat(all, "liquid_glass_refraction_curve", 2.2f, 1.0f, 4.0f),
            liquidGlassChromaticDispersion = safeFloat(all, "liquid_glass_chromatic_dispersion", 0.08f, 0.0f, 0.30f),
            liquidGlassSpecularStrength = safeFloat(all, "liquid_glass_specular_strength", 0.85f, 0f, 1.4f),
            liquidGlassTintAlpha = safeFloat(all, "liquid_glass_tint_alpha", 0.40f, 0.12f, 0.78f),
            liquidGlassAccentGlowAlpha = safeFloat(all, "liquid_glass_accent_glow_alpha", 0.24f, 0f, 0.50f)
        )
        preservedEncryptedBlobs = failedEncrypted
        if (decryptSecrets) {
            hasExternalPrefChange = false
        }
        return loaded
    }

    @Synchronized
    fun updateSettings(
        commitSync: Boolean = false,
        transform: (UserSettings) -> UserSettings
    ) {
        when (persistenceMode) {
            PrefsPersistenceMode.GUEST_LOCAL -> {
                val currentLatest = if (secretsWarmed && !hasExternalPrefChange) {
                    _settingsFlow.value
                } else {
                    secretsWarmed = true
                    loadSettings(decryptSecrets = true)
                }
                val finalUpdated = transform(currentLatest)
                writeGuestSettings(finalUpdated, commitSync = commitSync)
            }
            PrefsPersistenceMode.CLOUD_MEMORY -> {
                // Strictly in-memory for vault secrets; Cloud accounts only mirror
                // non-sensitive UI preferences (theme, language, Liquid Glass Lab optics) locally.
                val prev = _settingsFlow.value
                val finalUpdated = transform(prev)
                if (finalUpdated.language != prev.language || finalUpdated.themeMode != prev.themeMode) {
                    SessionMetaStore.writeAuthUiPreferences(
                        context = appContext,
                        language = finalUpdated.language,
                        themeMode = finalUpdated.themeMode
                    )
                }
                val activeUid = SessionMetaStore.getLastCloudUid(appContext)
                if (activeUid.isNotBlank()) {
                    SessionMetaStore.saveCloudAppearanceMirror(
                        context = appContext,
                        uid = activeUid,
                        settings = finalUpdated,
                        commitSync = commitSync
                    )
                }
                _settingsFlow.value = finalUpdated
                onCloudMemoryUpdated?.invoke(prev, finalUpdated, commitSync)
            }
            PrefsPersistenceMode.SIGNED_OUT -> {
                val prev = _settingsFlow.value
                val finalUpdated = transform(prev)
                if (finalUpdated.language != prev.language || finalUpdated.themeMode != prev.themeMode) {
                    SessionMetaStore.writeAuthUiPreferences(
                        context = appContext,
                        language = finalUpdated.language,
                        themeMode = finalUpdated.themeMode
                    )
                }
                _settingsFlow.value = finalUpdated
            }
        }
    }

    @Synchronized
    fun flushPendingToDisk(cloudUid: String = "") {
        when (persistenceMode) {
            PrefsPersistenceMode.GUEST_LOCAL -> {
                writeGuestSettings(_settingsFlow.value, commitSync = true)
            }
            PrefsPersistenceMode.CLOUD_MEMORY -> {
                val resolvedUid = cloudUid.ifBlank { SessionMetaStore.getLastCloudUid(appContext) }
                if (resolvedUid.isNotBlank()) {
                    SessionMetaStore.saveCloudAppearanceMirror(
                        context = appContext,
                        uid = resolvedUid,
                        settings = _settingsFlow.value,
                        commitSync = true
                    )
                }
            }
            PrefsPersistenceMode.SIGNED_OUT -> Unit
        }
    }

    private fun writeGuestSettings(
        finalUpdated: UserSettings,
        commitSync: Boolean = false
    ) {
        val preserved = preservedEncryptedBlobs
        isSelfUpdating = true
        try {
            val editor = guestPrefs.edit()
                .putString("salary_amount", finalUpdated.salaryAmount.toString())
                .putInt("salary_payday", finalUpdated.salaryPayday)
                .putString("salary_employer", finalUpdated.salaryEmployer)
                .putBoolean("salary_auto_credit", finalUpdated.salaryAutoCredit)
                .putString("last_credited_month", finalUpdated.lastCreditedMonthYear)
                .remove("pattern_lock_enabled")
                .remove("pattern_lock_hash")
                .putBoolean("biometric_enabled", finalUpdated.biometricEnabled)
                .putInt("auto_lock_timeout_seconds", finalUpdated.autoLockTimeoutSeconds)
                .putString("app_language", finalUpdated.language)
                .putString("theme_mode", finalUpdated.themeMode)
                .putString("design_style", finalUpdated.designStyle)
                .putLong("last_backup_time", finalUpdated.lastBackupTimestamp)
                .putBoolean("stealth_mode", finalUpdated.stealthMode)
                .putString("savings_wallet_balance", finalUpdated.savingsWalletBalance.toString())
                .putString("savings_external_balance", finalUpdated.savingsExternalBalance.coerceAtLeast(0.0).toString())
                .putString("savings_goal_amount", finalUpdated.savingsGoalAmount.toString())
                .putString("savings_history_json", finalUpdated.savingsHistoryJson)
                .putBoolean("include_assets_in_savings_total", finalUpdated.includeAssetsInSavingsTotal)
                .putString("gold_asset_holdings_json", finalUpdated.goldAssetHoldingsJson)
                .putString("classic_card_bank_style", finalUpdated.classicCardBankStyle)
                .putString("classic_card_holder", finalUpdated.classicCardHolderName)
                .putString(
                    "classic_card_number",
                    encodeSensitiveOrPreserve("classic_card_number", finalUpdated.classicCardNumber, "", preserved)
                )
                .putString("classic_card_expiry", finalUpdated.classicCardExpiry)
                .putString(
                    "classic_card_cvc",
                    encodeSensitiveOrPreserve("classic_card_cvc", finalUpdated.classicCardCvc, "", preserved)
                )
                .putBoolean("breathing_glow_enabled", finalUpdated.breathingGlowEnabled)
                .putBoolean("screenshot_protection_enabled", finalUpdated.screenshotProtectionEnabled)
                .putString(
                    "vault_keys_json",
                    encodeSensitiveOrPreserve("vault_keys_json", finalUpdated.vaultKeysJson, "[]", preserved)
                )
                .putString(
                    "ccp_accounts_json",
                    encodeSensitiveOrPreserve("ccp_accounts_json", finalUpdated.ccpAccountsJson, "[]", preserved)
                )
                .putString("visa_card_provider", finalUpdated.visaCardProvider)
                .putString("visa_card_holder", finalUpdated.visaCardHolderName)
                .putString(
                    "visa_card_number",
                    encodeSensitiveOrPreserve("visa_card_number", finalUpdated.visaCardNumber, "", preserved)
                )
                .putString("visa_card_expiry", finalUpdated.visaCardExpiry)
                .putString(
                    "visa_card_cvc",
                    encodeSensitiveOrPreserve("visa_card_cvc", finalUpdated.visaCardCvc, "", preserved)
                )
                .putString("visa_card_balance", finalUpdated.visaCardBalance.toString())
                .putBoolean("third_card_enabled", finalUpdated.thirdCardEnabled)
                .putString("third_card_provider", finalUpdated.thirdCardProvider)
                .putString("third_card_holder", finalUpdated.thirdCardHolderName)
                .putString(
                    "third_card_number",
                    encodeSensitiveOrPreserve("third_card_number", finalUpdated.thirdCardNumber, "", preserved)
                )
                .putString("third_card_expiry", finalUpdated.thirdCardExpiry)
                .putString(
                    "third_card_cvc",
                    encodeSensitiveOrPreserve("third_card_cvc", finalUpdated.thirdCardCvc, "", preserved)
                )
                .putString("third_card_balance", finalUpdated.thirdCardBalance.toString())
                .putString("binance_holdings_json", finalUpdated.binanceHoldingsJson)
                .putString("binance_prices_json", finalUpdated.binancePricesJson)
                .putLong("binance_last_price_sync_millis", finalUpdated.binanceLastPriceSyncMillis)
                .putString("square_market_snapshot_json", finalUpdated.squareMarketSnapshotJson)
                .putLong("square_last_price_sync_millis", finalUpdated.squareLastPriceSyncMillis)
                .putString("square_daily_baseline_json", finalUpdated.squareDailyBaselineJson)
                .putString("square_pinned_ids_json", finalUpdated.squarePinnedIdsJson)
                .putInt("square_sync_interval_minutes", finalUpdated.squareSyncIntervalMinutes.coerceIn(0, 1440))
                .putString("square_enabled_source_ids_json", finalUpdated.squareEnabledSourceIdsJson)
                .putBoolean("baridimob_sms_sync_enabled", finalUpdated.baridiMobSmsSyncEnabled)
                .putString("pending_sms_suggestions_json", finalUpdated.pendingSmsSuggestionsJson)
                .putString("processed_sms_keys_json", finalUpdated.processedSmsKeysJson)
                .putLong("sms_sync_baseline_millis", finalUpdated.smsSyncBaselineTimestampMillis)
                .putString("latest_sms_balance_amount", finalUpdated.latestSmsBalanceAmount.toString())
                .putLong("latest_sms_balance_updated_at", finalUpdated.latestSmsBalanceUpdatedAt)
                .putString("latest_sms_balance_snippet", finalUpdated.latestSmsBalanceRawSnippet)
                .putString("sms_balance_history_json", finalUpdated.smsBalanceHistoryJson)
                .putString("detected_sms_taxes_json", finalUpdated.detectedSmsTaxesJson)
                .putString("detected_failed_sms_transactions_json", finalUpdated.detectedFailedSmsTransactionsJson)
                .putString("dismissed_failed_sms_ids_json", finalUpdated.dismissedFailedSmsIdsJson)
                .putBoolean("auto_add_taxes_enabled", finalUpdated.autoAddTaxesEnabled)
                .putLong("auto_add_taxes_baseline_millis", finalUpdated.autoAddTaxesBaselineMillis)
                .putBoolean("has_completed_permissions_onboarding", finalUpdated.hasCompletedPermissionsOnboarding)
                .putBoolean("has_local_account_v1", finalUpdated.hasLocalAccount)
                .putString("local_username_v1", finalUpdated.localUsername)
                .putString("local_wilaya_code_v1", finalUpdated.localWilayaCode)
                .putString("local_wilaya_name_v1", finalUpdated.localWilayaName)
                .putString("local_commune_name_v1", finalUpdated.localCommuneName)
                .putString("card_hub_order_json_v1", finalUpdated.cardHubOrderJson)
                .putString("local_first_name_v1", finalUpdated.firstName)
                .putString("local_last_name_v1", finalUpdated.lastName)
                .putString("profile_avatar_path_v1", finalUpdated.profileAvatarPath)
                .putBoolean("amoled_black_enabled", finalUpdated.amoledBlackEnabled)
                .putString("glass_intensity", finalUpdated.glassIntensity)
                .putString("corner_style", finalUpdated.cornerStyle)
                .putString("font_style_preference", finalUpdated.fontStylePreference)
                .putBoolean("tabular_numbers_enabled", finalUpdated.tabularNumbersEnabled)
                .putString("layout_density", finalUpdated.layoutDensity)
                .putBoolean("reduce_motion_enabled", finalUpdated.reduceMotionEnabled)
                .putBoolean("power_saving_mode_enabled", finalUpdated.powerSavingModeEnabled)
                .putBoolean("haptic_feedback_enabled", finalUpdated.hapticFeedbackEnabled)
                .putBoolean("stealth_on_launch", finalUpdated.stealthOnLaunch)
                .putBoolean("liquid_glass_lab_enabled", finalUpdated.liquidGlassLabEnabled)
                .putFloat("liquid_glass_corner_radius_dp", finalUpdated.liquidGlassCornerRadiusDp.coerceIn(8f, 36f))
                .putFloat("liquid_glass_blur_radius_dp", finalUpdated.liquidGlassBlurRadiusDp.coerceIn(0f, 34f))
                .putFloat("liquid_glass_refraction_strength", finalUpdated.liquidGlassRefractionStrength.coerceIn(0f, 28f))
                .putFloat("liquid_glass_edge_falloff", finalUpdated.liquidGlassEdgeFalloff.coerceIn(0.10f, 0.60f))
                .putFloat("liquid_glass_lens_zoom", finalUpdated.liquidGlassLensZoom.coerceIn(0.90f, 1.15f))
                .putFloat("liquid_glass_refraction_curve", finalUpdated.liquidGlassRefractionCurve.coerceIn(1.0f, 4.0f))
                .putFloat("liquid_glass_chromatic_dispersion", finalUpdated.liquidGlassChromaticDispersion.coerceIn(0.0f, 0.30f))
                .putFloat("liquid_glass_specular_strength", finalUpdated.liquidGlassSpecularStrength.coerceIn(0f, 1.4f))
                .putFloat("liquid_glass_tint_alpha", finalUpdated.liquidGlassTintAlpha.coerceIn(0.12f, 0.78f))
                .putFloat("liquid_glass_accent_glow_alpha", finalUpdated.liquidGlassAccentGlowAlpha.coerceIn(0f, 0.50f))
            if (commitSync) {
                editor.commit()
            } else {
                editor.apply()
            }
            _settingsFlow.value = finalUpdated
        } finally {
            isSelfUpdating = false
        }
    }

    companion object {
        private const val GUEST_PREFS_NAME = "vaultix_guest_prefs"

        fun readLanguageFast(context: Context): String {
            return runCatching {
                val appCtx = context.applicationContext
                when (SessionMetaStore.resolveStartupRealm(appCtx)) {
                    SessionMetaStore.REALM_GUEST -> {
                        appCtx.getSharedPreferences(GUEST_PREFS_NAME, Context.MODE_PRIVATE)
                            .getString("app_language", null)
                            ?: SessionMetaStore.readAuthUiLanguage(appCtx)
                    }
                    SessionMetaStore.REALM_CLOUD -> {
                        val lastUid = SessionMetaStore.getLastCloudUid(appCtx)
                        SessionMetaStore.readCloudMirroredLanguage(appCtx, lastUid)
                            ?: SessionMetaStore.readAuthUiLanguage(appCtx)
                    }
                    else -> SessionMetaStore.readAuthUiLanguage(appCtx)
                }
            }.getOrDefault("en")
        }
    }
}
