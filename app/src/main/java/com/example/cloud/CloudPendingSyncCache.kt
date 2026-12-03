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

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val settingsAdapter by lazy {
        moshi.adapter(UserSettings::class.java)
    }

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    internal fun serializeSettings(settings: UserSettings): String =
        settingsAdapter.toJson(settings)

    internal fun deserializeSettings(json: String): UserSettings? {
        if (json.isBlank()) return null
        return runCatching { settingsAdapter.fromJson(json) }.getOrNull()
    }

    fun hasPending(context: Context, uid: String): Boolean {
        val cleanUid = uid.trim()
        if (cleanUid.isEmpty()) return false
        return !prefs(context).getString("$KEY_PREFIX$cleanUid", null).isNullOrBlank()
    }

    fun savePending(context: Context, uid: String, settings: UserSettings) {
        val cleanUid = uid.trim()
        if (cleanUid.isEmpty()) return
        runCatching {
            val plainJson = serializeSettings(settings)
            val encrypted = VaultCryptoManager.encryptCloudVaultSecrets(plainJson, cleanUid)
            prefs(context).edit().putString("$KEY_PREFIX$cleanUid", encrypted).apply()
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
        prefs(context).edit().remove("$KEY_PREFIX$cleanUid").apply()
    }

    fun clearAll(context: Context) {
        prefs(context).edit().clear().apply()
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
     * so neither remote cloud secrets nor offline-created cards, passwords, or CCP accounts are lost.
     */
    fun mergeCloudAndLocalSettings(
        cloud: UserSettings,
        localPending: UserSettings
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
            latestSmsBalanceRawSnippet = localPending.latestSmsBalanceRawSnippet.ifBlank { cloud.latestSmsBalanceRawSnippet }
        )
    }

    fun hasMeaningfulVaultData(
        settings: UserSettings,
        txCount: Int,
        debtCount: Int
    ): Boolean {
        if (txCount > 0 || debtCount > 0) return true
        if (settings.classicCardNumber.isNotBlank() || settings.classicCardCvc.isNotBlank()) return true
        if (settings.visaCardNumber.isNotBlank() || settings.visaCardCvc.isNotBlank()) return true
        if (settings.thirdCardEnabled || settings.thirdCardNumber.isNotBlank() || settings.thirdCardCvc.isNotBlank()) return true
        if (HubVaultCodec.parseVaultKeys(settings.vaultKeysJson).isNotEmpty()) return true
        if (HubVaultCodec.parseCcpAccounts(settings.ccpAccountsJson).isNotEmpty()) return true
        if (settings.savingsWalletBalance > 0.0 || settings.savingsGoalAmount > 0.0) return true
        if (settings.goldAssetHoldingsJson != "[]" && settings.goldAssetHoldingsJson.isNotBlank()) return true
        if (settings.binanceHoldingsJson != "[]" && settings.binanceHoldingsJson.isNotBlank()) return true
        return false
    }
}
