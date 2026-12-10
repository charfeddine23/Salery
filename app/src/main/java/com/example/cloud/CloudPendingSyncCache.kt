package com.example.cloud

import android.content.Context
import android.content.SharedPreferences
import com.example.data.CardHubOrder
import com.example.data.CcpAccountEntry
import com.example.data.HubVaultCodec
import com.example.data.UserSettings
import com.example.data.VaultKeyEntry
import com.example.security.VaultCryptoManager
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

/**
 * UID-scoped AES-256-GCM encrypted pending sync cache for Cloud sessions.
 *
 * Ensures cards (PAN/CVC/metadata), vault passwords/keys, CCP postal accounts, and settings
 * added or edited while offline or prior to network flush survive app restarts and failed syncs,
 * without ever writing plaintext secrets or mixing records across accounts.
 */
object CloudPendingSyncCache {

    private const val PREFS_NAME = "vaultix_cloud_pending_v1"
    private const val KEY_PREFIX = "pending_envelope_"
    private const val APPEARANCE_DIRTY_PREFIX = "pending_appearance_dirty_"

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val settingsAdapter by lazy {
        moshi.adapter(UserSettings::class.java)
    }

    data class CloudSmsConfigSnapshot(
        val baridiMobSmsSyncEnabled: Boolean = false,
        val smsSyncBaselineTimestampMillis: Long = 0L,
        val language: String = "en"
    )

    data class CloudQueuedSmsItem(
        val sender: String,
        val body: String,
        val timestampMillis: Long
    )

    private val smsConfigAdapter by lazy {
        moshi.adapter(CloudSmsConfigSnapshot::class.java)
    }

    private val smsQueueAdapter by lazy {
        val listType = Types.newParameterizedType(List::class.java, CloudQueuedSmsItem::class.java)
        moshi.adapter<List<CloudQueuedSmsItem>>(listType)
    }

    private const val SMS_CFG_PREFIX = "cloud_sms_cfg_"
    private const val SMS_QUEUE_PREFIX = "cloud_sms_queue_"

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    internal fun serializeSettings(settings: UserSettings): String =
        settingsAdapter.toJson(settings)

    internal fun deserializeSettings(json: String): UserSettings? {
        if (json.isBlank()) return null
        return runCatching { settingsAdapter.fromJson(json) }.getOrNull()
    }

    fun hasPendingAppearanceDirty(context: Context, uid: String): Boolean {
        val cleanUid = uid.trim()
        if (cleanUid.isEmpty()) return false
        return prefs(context).getBoolean("$APPEARANCE_DIRTY_PREFIX$cleanUid", false)
    }

    fun savePending(
        context: Context,
        uid: String,
        settings: UserSettings,
        markAppearanceDirty: Boolean = false,
        commitSync: Boolean = false
    ) {
        val cleanUid = uid.trim()
        if (cleanUid.isEmpty()) return
        runCatching {
            val plainJson = serializeSettings(settings)
            val encrypted = VaultCryptoManager.encryptCloudVaultSecrets(plainJson, cleanUid)
            val editor = prefs(context).edit().putString("$KEY_PREFIX$cleanUid", encrypted)
            if (markAppearanceDirty) {
                editor.putBoolean("$APPEARANCE_DIRTY_PREFIX$cleanUid", true)
            }
            if (commitSync) {
                editor.commit()
            } else {
                editor.apply()
            }
        }
    }

    fun loadPending(context: Context, uid: String): UserSettings? {
        val cleanUid = uid.trim()
        if (cleanUid.isEmpty()) return null
        val envelope = prefs(context).getString("$KEY_PREFIX$cleanUid", null)
            ?.takeIf { it.isNotBlank() && VaultCryptoManager.isCloudSecretsEnvelope(it) }
            ?: return null
        val plainJson = VaultCryptoManager.decryptCloudVaultSecrets(envelope, cleanUid) ?: return null
        return deserializeSettings(plainJson)
    }

    fun clear(context: Context, uid: String) {
        val cleanUid = uid.trim()
        if (cleanUid.isEmpty()) return
        prefs(context).edit()
            .remove("$KEY_PREFIX$cleanUid")
            .remove("$APPEARANCE_DIRTY_PREFIX$cleanUid")
            .apply()
    }

    fun saveCloudSmsConfig(
        context: Context,
        uid: String,
        baridiMobSmsSyncEnabled: Boolean,
        smsSyncBaselineTimestampMillis: Long,
        language: String
    ) {
        val cleanUid = uid.trim()
        if (cleanUid.isEmpty()) return
        runCatching {
            val json = smsConfigAdapter.toJson(
                CloudSmsConfigSnapshot(
                    baridiMobSmsSyncEnabled = baridiMobSmsSyncEnabled,
                    smsSyncBaselineTimestampMillis = smsSyncBaselineTimestampMillis,
                    language = language
                )
            )
            val encrypted = VaultCryptoManager.encryptCloudVaultSecrets(json, cleanUid)
            prefs(context).edit().putString("$SMS_CFG_PREFIX$cleanUid", encrypted).apply()
        }
    }

    fun loadCloudSmsConfig(context: Context, uid: String): CloudSmsConfigSnapshot? {
        val cleanUid = uid.trim()
        if (cleanUid.isEmpty()) return null
        val envelope = prefs(context).getString("$SMS_CFG_PREFIX$cleanUid", null)
            ?.takeIf { it.isNotBlank() && VaultCryptoManager.isCloudSecretsEnvelope(it) }
            ?: return null
        val plainJson = VaultCryptoManager.decryptCloudVaultSecrets(envelope, cleanUid) ?: return null
        return runCatching { smsConfigAdapter.fromJson(plainJson) }.getOrNull()
    }

    @Synchronized
    fun appendCloudQueuedSms(
        context: Context,
        uid: String,
        newItems: List<CloudQueuedSmsItem>
    ) {
        val cleanUid = uid.trim()
        if (cleanUid.isEmpty() || newItems.isEmpty()) return
        runCatching {
            val existing = loadCloudQueuedSmsLocked(context, cleanUid)
            val merged = (existing + newItems)
                .distinctBy { "${it.sender.trim()}|${it.timestampMillis}|${it.body.trim()}" }
                .takeLast(80)
            val json = smsQueueAdapter.toJson(merged)
            val encrypted = VaultCryptoManager.encryptCloudVaultSecrets(json, cleanUid)
            prefs(context).edit().putString("$SMS_QUEUE_PREFIX$cleanUid", encrypted).commit()
        }
    }

    @Synchronized
    fun drainCloudQueuedSms(context: Context, uid: String): List<CloudQueuedSmsItem> {
        val cleanUid = uid.trim()
        if (cleanUid.isEmpty()) return emptyList()
        val items = loadCloudQueuedSmsLocked(context, cleanUid)
        if (items.isNotEmpty()) {
            prefs(context).edit().remove("$SMS_QUEUE_PREFIX$cleanUid").commit()
        }
        return items
    }

    private fun loadCloudQueuedSmsLocked(context: Context, cleanUid: String): List<CloudQueuedSmsItem> {
        val envelope = prefs(context).getString("$SMS_QUEUE_PREFIX$cleanUid", null)
            ?.takeIf { it.isNotBlank() && VaultCryptoManager.isCloudSecretsEnvelope(it) }
            ?: return emptyList()
        val plainJson = VaultCryptoManager.decryptCloudVaultSecrets(envelope, cleanUid) ?: return emptyList()
        return runCatching { smsQueueAdapter.fromJson(plainJson) }.getOrNull().orEmpty()
    }

    fun clearCloudSmsStorage(context: Context, uid: String) {
        val cleanUid = uid.trim()
        if (cleanUid.isEmpty()) return
        prefs(context).edit()
            .remove("$SMS_CFG_PREFIX$cleanUid")
            .remove("$SMS_QUEUE_PREFIX$cleanUid")
            .apply()
    }

    private fun isDefaultCardHolder(name: String): Boolean {
        val trimmed = name.trim()
        return trimmed.isEmpty() || trimmed.equals("CARDHOLDER", ignoreCase = true)
    }

    internal fun mergeVaultKeysJson(cloudJson: String, localJson: String): String {
        val cloudList = HubVaultCodec.parseVaultKeys(cloudJson)
        val localList = HubVaultCodec.parseVaultKeys(localJson)
        if (localList.isEmpty()) return if (cloudList.isEmpty()) "[]" else HubVaultCodec.encodeVaultKeys(cloudList)
        if (cloudList.isEmpty()) return HubVaultCodec.encodeVaultKeys(localList)

        val mergedById = LinkedHashMap<String, VaultKeyEntry>(cloudList.size + localList.size)
        val seenContent = HashSet<String>(cloudList.size + localList.size)

        fun contentSig(entry: VaultKeyEntry): String =
            "${entry.label.trim().lowercase()}|${entry.username.trim().lowercase()}|${entry.secretValue.trim()}"

        for (entry in cloudList) {
            mergedById[entry.id] = entry
            seenContent.add(contentSig(entry))
        }
        for (entry in localList) {
            val sig = contentSig(entry)
            if (mergedById.containsKey(entry.id)) {
                mergedById[entry.id] = entry
                seenContent.add(sig)
            } else if (seenContent.add(sig)) {
                mergedById[entry.id] = entry
            }
        }
        return HubVaultCodec.encodeVaultKeys(mergedById.values.toList())
    }

    internal fun mergeCcpAccountsJson(cloudJson: String, localJson: String): String {
        val cloudList = HubVaultCodec.parseCcpAccounts(cloudJson)
        val localList = HubVaultCodec.parseCcpAccounts(localJson)
        if (localList.isEmpty()) return if (cloudList.isEmpty()) "[]" else HubVaultCodec.encodeCcpAccounts(cloudList)
        if (cloudList.isEmpty()) return HubVaultCodec.encodeCcpAccounts(localList)

        val mergedById = LinkedHashMap<String, CcpAccountEntry>(cloudList.size + localList.size)
        val seenContent = HashSet<String>(cloudList.size + localList.size)

        fun contentSig(entry: CcpAccountEntry): String =
            "${entry.holderName.trim().lowercase()}|${entry.ccpNumber.trim()}|${entry.ripFull.trim()}"

        for (entry in cloudList) {
            mergedById[entry.id] = entry
            seenContent.add(contentSig(entry))
        }
        for (entry in localList) {
            val sig = contentSig(entry)
            if (mergedById.containsKey(entry.id)) {
                mergedById[entry.id] = entry
                seenContent.add(sig)
            } else if (seenContent.add(sig) && mergedById.size < HubVaultCodec.MAX_CCP_PROFILES) {
                mergedById[entry.id] = entry
            }
        }
        return HubVaultCodec.encodeCcpAccounts(mergedById.values.toList())
    }

    /**
     * Merges unsynced offline/local [localPending] edits cleanly onto a freshly pulled [cloud] state
     * so neither remote cloud secrets nor offline-created cards, passwords, CCP accounts, or
     * Liquid Glass Lab / appearance settings are lost.
     */
    fun mergeCloudAndLocalSettings(
        cloud: UserSettings,
        localPending: UserSettings,
        preferLocalAppearance: Boolean = false
    ): UserSettings {
        val mergedClassicHolder = if (!isDefaultCardHolder(localPending.classicCardHolderName)) {
            localPending.classicCardHolderName
        } else {
            cloud.classicCardHolderName
        }
        val mergedVisaHolder = if (!isDefaultCardHolder(localPending.visaCardHolderName)) {
            localPending.visaCardHolderName
        } else {
            cloud.visaCardHolderName
        }
        val mergedThirdHolder = if (!isDefaultCardHolder(localPending.thirdCardHolderName)) {
            localPending.thirdCardHolderName
        } else {
            cloud.thirdCardHolderName
        }

        val mergedVaultKeys = mergeVaultKeysJson(cloud.vaultKeysJson, localPending.vaultKeysJson)
        val mergedCcpAccounts = mergeCcpAccountsJson(cloud.ccpAccountsJson, localPending.ccpAccountsJson)

        val defaultPrefs = UserSettings()
        fun pickString(cloudVal: String, localVal: String, defaultVal: String): String =
            if (preferLocalAppearance || (localVal.isNotBlank() && localVal != defaultVal)) localVal else cloudVal
        fun pickBool(cloudVal: Boolean, localVal: Boolean, defaultVal: Boolean): Boolean =
            if (preferLocalAppearance || localVal != defaultVal) localVal else cloudVal
        fun pickFloat(cloudVal: Float, localVal: Float, defaultVal: Float): Float =
            if (preferLocalAppearance || kotlin.math.abs(localVal - defaultVal) > 0.0001f) localVal else cloudVal

        return cloud.copy(
            hasLocalAccount = true,
            firstName = localPending.firstName.ifBlank { cloud.firstName },
            lastName = localPending.lastName.ifBlank { cloud.lastName },
            localUsername = localPending.localUsername.ifBlank { cloud.localUsername },
            localWilayaCode = localPending.localWilayaCode.ifBlank { cloud.localWilayaCode },
            localWilayaName = localPending.localWilayaName.ifBlank { cloud.localWilayaName },
            localCommuneName = localPending.localCommuneName.ifBlank { cloud.localCommuneName },
            profileAvatarPath = localPending.profileAvatarPath.ifBlank { cloud.profileAvatarPath },
            classicCardBankStyle = if (localPending.classicCardBankStyle != defaultPrefs.classicCardBankStyle || cloud.classicCardBankStyle.isBlank()) {
                localPending.classicCardBankStyle
            } else {
                cloud.classicCardBankStyle
            },
            classicCardHolderName = mergedClassicHolder,
            classicCardNumber = localPending.classicCardNumber.ifBlank { cloud.classicCardNumber },
            classicCardExpiry = if (localPending.classicCardExpiry.isNotBlank() && (localPending.classicCardExpiry != defaultPrefs.classicCardExpiry || cloud.classicCardExpiry.isBlank())) {
                localPending.classicCardExpiry
            } else {
                cloud.classicCardExpiry
            },
            classicCardCvc = localPending.classicCardCvc.ifBlank { cloud.classicCardCvc },
            visaCardProvider = if (localPending.visaCardProvider != defaultPrefs.visaCardProvider || cloud.visaCardProvider.isBlank()) {
                localPending.visaCardProvider
            } else {
                cloud.visaCardProvider
            },
            visaCardHolderName = mergedVisaHolder,
            visaCardNumber = localPending.visaCardNumber.ifBlank { cloud.visaCardNumber },
            visaCardExpiry = if (localPending.visaCardExpiry.isNotBlank() && (localPending.visaCardExpiry != defaultPrefs.visaCardExpiry || cloud.visaCardExpiry.isBlank())) {
                localPending.visaCardExpiry
            } else {
                cloud.visaCardExpiry
            },
            visaCardCvc = localPending.visaCardCvc.ifBlank { cloud.visaCardCvc },
            visaCardBalance = if (cloud.visaCardBalance == 0.0 && localPending.visaCardBalance > 0.0) {
                localPending.visaCardBalance
            } else {
                cloud.visaCardBalance
            },
            thirdCardEnabled = cloud.thirdCardEnabled || localPending.thirdCardEnabled,
            thirdCardProvider = if (localPending.thirdCardProvider != defaultPrefs.thirdCardProvider || cloud.thirdCardProvider.isBlank()) {
                localPending.thirdCardProvider
            } else {
                cloud.thirdCardProvider
            },
            thirdCardHolderName = mergedThirdHolder,
            thirdCardNumber = localPending.thirdCardNumber.ifBlank { cloud.thirdCardNumber },
            thirdCardExpiry = if (localPending.thirdCardExpiry.isNotBlank() && (localPending.thirdCardExpiry != defaultPrefs.thirdCardExpiry || cloud.thirdCardExpiry.isBlank())) {
                localPending.thirdCardExpiry
            } else {
                cloud.thirdCardExpiry
            },
            thirdCardCvc = localPending.thirdCardCvc.ifBlank { cloud.thirdCardCvc },
            thirdCardBalance = if (cloud.thirdCardBalance == 0.0 && localPending.thirdCardBalance > 0.0) {
                localPending.thirdCardBalance
            } else {
                cloud.thirdCardBalance
            },
            cardHubOrderJson = if (localPending.cardHubOrderJson.isNotBlank() && localPending.cardHubOrderJson != CardHubOrder.DEFAULT_JSON) {
                localPending.cardHubOrderJson
            } else {
                cloud.cardHubOrderJson
            },
            vaultKeysJson = mergedVaultKeys,
            ccpAccountsJson = mergedCcpAccounts,
            salaryAmount = if (localPending.salaryAmount != defaultPrefs.salaryAmount && cloud.salaryAmount == defaultPrefs.salaryAmount) {
                localPending.salaryAmount
            } else {
                cloud.salaryAmount
            },
            salaryPayday = if (localPending.salaryPayday != defaultPrefs.salaryPayday && cloud.salaryPayday == defaultPrefs.salaryPayday) {
                localPending.salaryPayday
            } else {
                cloud.salaryPayday
            },
            salaryEmployer = if (localPending.salaryEmployer.isNotBlank() && localPending.salaryEmployer != defaultPrefs.salaryEmployer && cloud.salaryEmployer == defaultPrefs.salaryEmployer) {
                localPending.salaryEmployer
            } else {
                cloud.salaryEmployer
            },
            savingsWalletBalance = if (cloud.savingsWalletBalance == 0.0 && localPending.savingsWalletBalance > 0.0) {
                localPending.savingsWalletBalance
            } else {
                cloud.savingsWalletBalance
            },
            savingsGoalAmount = if (cloud.savingsGoalAmount == 0.0 && localPending.savingsGoalAmount > 0.0) {
                localPending.savingsGoalAmount
            } else {
                cloud.savingsGoalAmount
            },
            savingsHistoryJson = if (cloud.savingsHistoryJson == "[]" && localPending.savingsHistoryJson != "[]") {
                localPending.savingsHistoryJson
            } else {
                cloud.savingsHistoryJson
            },
            goldAssetHoldingsJson = if (cloud.goldAssetHoldingsJson == "[]" && localPending.goldAssetHoldingsJson != "[]") {
                localPending.goldAssetHoldingsJson
            } else {
                cloud.goldAssetHoldingsJson
            },
            binanceHoldingsJson = if (cloud.binanceHoldingsJson == "[]" && localPending.binanceHoldingsJson != "[]") {
                localPending.binanceHoldingsJson
            } else {
                cloud.binanceHoldingsJson
            },
            latestSmsBalanceAmount = if (cloud.latestSmsBalanceAmount < 0.0 && localPending.latestSmsBalanceAmount >= 0.0) {
                localPending.latestSmsBalanceAmount
            } else {
                cloud.latestSmsBalanceAmount
            },
            latestSmsBalanceUpdatedAt = maxOf(cloud.latestSmsBalanceUpdatedAt, localPending.latestSmsBalanceUpdatedAt),
            latestSmsBalanceRawSnippet = localPending.latestSmsBalanceRawSnippet.ifBlank { cloud.latestSmsBalanceRawSnippet },
            language = pickString(cloud.language, localPending.language, defaultPrefs.language),
            themeMode = pickString(cloud.themeMode, localPending.themeMode, defaultPrefs.themeMode),
            designStyle = pickString(cloud.designStyle, localPending.designStyle, defaultPrefs.designStyle),
            stealthMode = pickBool(cloud.stealthMode, localPending.stealthMode, defaultPrefs.stealthMode),
            breathingGlowEnabled = pickBool(cloud.breathingGlowEnabled, localPending.breathingGlowEnabled, defaultPrefs.breathingGlowEnabled),
            screenshotProtectionEnabled = pickBool(cloud.screenshotProtectionEnabled, localPending.screenshotProtectionEnabled, defaultPrefs.screenshotProtectionEnabled),
            amoledBlackEnabled = pickBool(cloud.amoledBlackEnabled, localPending.amoledBlackEnabled, defaultPrefs.amoledBlackEnabled),
            glassIntensity = pickString(cloud.glassIntensity, localPending.glassIntensity, defaultPrefs.glassIntensity),
            cornerStyle = pickString(cloud.cornerStyle, localPending.cornerStyle, defaultPrefs.cornerStyle),
            fontStylePreference = pickString(cloud.fontStylePreference, localPending.fontStylePreference, defaultPrefs.fontStylePreference),
            tabularNumbersEnabled = pickBool(cloud.tabularNumbersEnabled, localPending.tabularNumbersEnabled, defaultPrefs.tabularNumbersEnabled),
            layoutDensity = pickString(cloud.layoutDensity, localPending.layoutDensity, defaultPrefs.layoutDensity),
            reduceMotionEnabled = pickBool(cloud.reduceMotionEnabled, localPending.reduceMotionEnabled, defaultPrefs.reduceMotionEnabled),
            powerSavingModeEnabled = pickBool(cloud.powerSavingModeEnabled, localPending.powerSavingModeEnabled, defaultPrefs.powerSavingModeEnabled),
            hapticFeedbackEnabled = pickBool(cloud.hapticFeedbackEnabled, localPending.hapticFeedbackEnabled, defaultPrefs.hapticFeedbackEnabled),
            stealthOnLaunch = pickBool(cloud.stealthOnLaunch, localPending.stealthOnLaunch, defaultPrefs.stealthOnLaunch),
            liquidGlassLabEnabled = pickBool(cloud.liquidGlassLabEnabled, localPending.liquidGlassLabEnabled, defaultPrefs.liquidGlassLabEnabled),
            liquidGlassCornerRadiusDp = pickFloat(cloud.liquidGlassCornerRadiusDp, localPending.liquidGlassCornerRadiusDp, defaultPrefs.liquidGlassCornerRadiusDp),
            liquidGlassBlurRadiusDp = pickFloat(cloud.liquidGlassBlurRadiusDp, localPending.liquidGlassBlurRadiusDp, defaultPrefs.liquidGlassBlurRadiusDp),
            liquidGlassRefractionStrength = pickFloat(cloud.liquidGlassRefractionStrength, localPending.liquidGlassRefractionStrength, defaultPrefs.liquidGlassRefractionStrength),
            liquidGlassEdgeFalloff = pickFloat(cloud.liquidGlassEdgeFalloff, localPending.liquidGlassEdgeFalloff, defaultPrefs.liquidGlassEdgeFalloff),
            liquidGlassLensZoom = pickFloat(cloud.liquidGlassLensZoom, localPending.liquidGlassLensZoom, defaultPrefs.liquidGlassLensZoom),
            liquidGlassRefractionCurve = pickFloat(cloud.liquidGlassRefractionCurve, localPending.liquidGlassRefractionCurve, defaultPrefs.liquidGlassRefractionCurve),
            liquidGlassChromaticDispersion = pickFloat(cloud.liquidGlassChromaticDispersion, localPending.liquidGlassChromaticDispersion, defaultPrefs.liquidGlassChromaticDispersion),
            liquidGlassSpecularStrength = pickFloat(cloud.liquidGlassSpecularStrength, localPending.liquidGlassSpecularStrength, defaultPrefs.liquidGlassSpecularStrength),
            liquidGlassTintAlpha = pickFloat(cloud.liquidGlassTintAlpha, localPending.liquidGlassTintAlpha, defaultPrefs.liquidGlassTintAlpha),
            liquidGlassAccentGlowAlpha = pickFloat(cloud.liquidGlassAccentGlowAlpha, localPending.liquidGlassAccentGlowAlpha, defaultPrefs.liquidGlassAccentGlowAlpha)
        )
    }

    fun hasMeaningfulVaultData(
        settings: UserSettings,
        txCount: Int,
        debtCount: Int
    ): Boolean {
        if (txCount > 0 || debtCount > 0) return true
        if (settings.classicCardNumber.isNotBlank() || settings.classicCardCvc.isNotBlank()) return true
        if (settings.visaCardNumber.isNotBlank() || settings.visaCardCvc.isNotBlank() || settings.visaCardBalance > 0.0) return true
        if (settings.thirdCardEnabled || settings.thirdCardNumber.isNotBlank() || settings.thirdCardCvc.isNotBlank() || settings.thirdCardBalance > 0.0) return true
        if (HubVaultCodec.parseVaultKeys(settings.vaultKeysJson).isNotEmpty()) return true
        if (HubVaultCodec.parseCcpAccounts(settings.ccpAccountsJson).isNotEmpty()) return true
        if (settings.savingsWalletBalance > 0.0 || settings.savingsGoalAmount > 0.0) return true
        if (settings.goldAssetHoldingsJson != "[]" && settings.goldAssetHoldingsJson.isNotBlank()) return true
        if (settings.binanceHoldingsJson != "[]" && settings.binanceHoldingsJson.isNotBlank()) return true
        return false
    }
}
