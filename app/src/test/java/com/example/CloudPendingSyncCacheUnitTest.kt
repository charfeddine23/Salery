package com.example

import com.example.cloud.CloudPendingSyncCache
import com.example.data.CcpAccountEntry
import com.example.data.HubVaultCodec
import com.example.data.UserSettings
import com.example.data.VaultKeyEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CloudPendingSyncCacheUnitTest {

    @Test
    fun serializeAndDeserializeSettingsPreservesCardsKeysAndCcp() {
        val keysJson = HubVaultCodec.encodeVaultKeys(
            listOf(
                VaultKeyEntry(
                    id = "k1",
                    label = "BaridiMob",
                    username = "user@poste.dz",
                    secretValue = "s3cr3t-pass",
                    category = "BANK"
                )
            )
        )
        val ccpJson = HubVaultCodec.encodeCcpAccounts(
            listOf(
                CcpAccountEntry(
                    id = "c1",
                    holderName = "AHMED BENALI",
                    ccpNumber = "0012345678",
                    ccpKey = "42",
                    ripFull = "00799999001234567842",
                    agencyNote = "Algiers Center"
                )
            )
        )
        val original = UserSettings(
            hasLocalAccount = true,
            firstName = "Ahmed",
            lastName = "Benali",
            classicCardHolderName = "AHMED BENALI",
            classicCardNumber = "6280123456789012",
            classicCardExpiry = "09/30",
            classicCardCvc = "321",
            visaCardProvider = "REDOTPAY",
            visaCardHolderName = "AHMED BENALI",
            visaCardNumber = "4532111122223333",
            visaCardExpiry = "04/29",
            visaCardCvc = "654",
            thirdCardEnabled = true,
            thirdCardProvider = "BINANCE",
            thirdCardNumber = "5241999988887777",
            thirdCardCvc = "987",
            vaultKeysJson = keysJson,
            ccpAccountsJson = ccpJson
        )

        val serialized = CloudPendingSyncCache.serializeSettings(original)
        val restored = CloudPendingSyncCache.deserializeSettings(serialized)

        assertNotNull(restored)
        assertEquals(original, restored)
    }

    @Test
    fun mergeCloudAndLocalSettingsPreservesBothCloudAndOfflineSecrets() {
        val cloudKeys = HubVaultCodec.encodeVaultKeys(
            listOf(
                VaultKeyEntry(
                    id = "cloud-key",
                    label = "Gmail",
                    username = "cloud@gmail.com",
                    secretValue = "cloud-pass-1",
                    category = "EMAIL"
                )
            )
        )
        val offlineKeys = HubVaultCodec.encodeVaultKeys(
            listOf(
                VaultKeyEntry(
                    id = "offline-key",
                    label = "CCP Web",
                    username = "00112233",
                    secretValue = "offline-pin-99",
                    category = "BANK"
                )
            )
        )
        val cloudCcp = HubVaultCodec.encodeCcpAccounts(
            listOf(
                CcpAccountEntry(
                    id = "ccp-cloud",
                    holderName = "CLOUD HOLDER",
                    ccpNumber = "0099887766",
                    ccpKey = "11",
                    ripFull = "00799999009988776611"
                )
            )
        )
        val offlineCcp = HubVaultCodec.encodeCcpAccounts(
            listOf(
                CcpAccountEntry(
                    id = "ccp-offline",
                    holderName = "OFFLINE HOLDER",
                    ccpNumber = "0044556677",
                    ccpKey = "22",
                    ripFull = "00799999004455667722"
                )
            )
        )

        val cloud = UserSettings(
            hasLocalAccount = true,
            firstName = "Karim",
            classicCardHolderName = "KARIM CLOUD",
            classicCardNumber = "6280000011112222",
            classicCardCvc = "111",
            vaultKeysJson = cloudKeys,
            ccpAccountsJson = cloudCcp
        )
        val localOffline = UserSettings(
            hasLocalAccount = true,
            visaCardProvider = "BYBIT",
            visaCardHolderName = "KARIM OFFLINE",
            visaCardNumber = "4111222233334444",
            visaCardCvc = "222",
            vaultKeysJson = offlineKeys,
            ccpAccountsJson = offlineCcp
        )

        val merged = CloudPendingSyncCache.mergeCloudAndLocalSettings(cloud, localOffline)

        // Cloud classic card preserved because offline edit did not set classic card
        assertEquals("6280000011112222", merged.classicCardNumber)
        assertEquals("111", merged.classicCardCvc)
        // Offline visa card preserved alongside cloud secrets
        assertEquals("4111222233334444", merged.visaCardNumber)
        assertEquals("222", merged.visaCardCvc)
        assertEquals("BYBIT", merged.visaCardProvider)

        val mergedKeys = HubVaultCodec.parseVaultKeys(merged.vaultKeysJson)
        assertEquals(2, mergedKeys.size)
        assertTrue(mergedKeys.any { it.id == "cloud-key" && it.secretValue == "cloud-pass-1" })
        assertTrue(mergedKeys.any { it.id == "offline-key" && it.secretValue == "offline-pin-99" })

        val mergedCcps = HubVaultCodec.parseCcpAccounts(merged.ccpAccountsJson)
        assertEquals(2, mergedCcps.size)
        assertTrue(mergedCcps.any { it.id == "ccp-cloud" && it.ccpNumber == "0099887766" })
        assertTrue(mergedCcps.any { it.id == "ccp-offline" && it.ccpNumber == "0044556677" })
    }

    @Test
    fun mergeVaultKeysDeduplicatesMatchingIdAndContent() {
        val cloudKeys = HubVaultCodec.encodeVaultKeys(
            listOf(
                VaultKeyEntry(id = "same-id", label = "App", username = "u", secretValue = "old"),
                VaultKeyEntry(id = "dup-content", label = "Bank", username = "b", secretValue = "pin")
            )
        )
        val localKeys = HubVaultCodec.encodeVaultKeys(
            listOf(
                VaultKeyEntry(id = "same-id", label = "App", username = "u", secretValue = "new-pass"),
                VaultKeyEntry(id = "different-id", label = "Bank", username = "b", secretValue = "pin")
            )
        )

        val merged = HubVaultCodec.parseVaultKeys(
            CloudPendingSyncCache.mergeVaultKeysJson(cloudKeys, localKeys)
        )
        assertEquals(2, merged.size)
        assertEquals("new-pass", merged.first { it.id == "same-id" }.secretValue)
    }

    @Test
    fun hasMeaningfulVaultDataDetectsCardsPasswordsCcpOrTransactions() {
        val empty = UserSettings(hasLocalAccount = true)
        assertFalse(CloudPendingSyncCache.hasMeaningfulVaultData(empty, txCount = 0, debtCount = 0))

        assertTrue(
            CloudPendingSyncCache.hasMeaningfulVaultData(
                empty.copy(classicCardNumber = "6280111122223333"),
                txCount = 0,
                debtCount = 0
            )
        )
        assertTrue(
            CloudPendingSyncCache.hasMeaningfulVaultData(
                empty.copy(
                    vaultKeysJson = HubVaultCodec.encodeVaultKeys(
                        listOf(VaultKeyEntry(label = "Email", secretValue = "1234"))
                    )
                ),
                txCount = 0,
                debtCount = 0
            )
        )
        assertTrue(
            CloudPendingSyncCache.hasMeaningfulVaultData(
                empty.copy(
                    ccpAccountsJson = HubVaultCodec.encodeCcpAccounts(
                        listOf(CcpAccountEntry(holderName = "TEST", ccpNumber = "0011223344"))
                    )
                ),
                txCount = 0,
                debtCount = 0
            )
        )
        assertTrue(CloudPendingSyncCache.hasMeaningfulVaultData(empty, txCount = 1, debtCount = 0))
    }

    @Test
    fun serializeAndDeserializeSettingsPreservesLiquidGlassAndAppearance() {
        val original = UserSettings(
            hasLocalAccount = true,
            language = "en",
            themeMode = "DARK",
            designStyle = "CYBER_NEON",
            amoledBlackEnabled = true,
            liquidGlassLabEnabled = true,
            liquidGlassCornerRadiusDp = 30f,
            liquidGlassBlurRadiusDp = 24f,
            liquidGlassRefractionStrength = 0.85f,
            liquidGlassEdgeFalloff = 0.42f,
            liquidGlassLensZoom = 1.11f,
            liquidGlassRefractionCurve = 3.1f,
            liquidGlassChromaticDispersion = 0.22f,
            liquidGlassSpecularStrength = 0.9f,
            liquidGlassTintAlpha = 0.28f,
            liquidGlassAccentGlowAlpha = 0.36f
        )

        val serialized = CloudPendingSyncCache.serializeSettings(original)
        val restored = CloudPendingSyncCache.deserializeSettings(serialized)

        assertNotNull(restored)
        assertEquals(original, restored)
    }

    @Test
    fun mergeCloudAndLocalSettingsPreservesOfflineLiquidGlassEdits() {
        val cloud = UserSettings(hasLocalAccount = true)
        val localOffline = UserSettings(
            hasLocalAccount = true,
            themeMode = "DARK",
            amoledBlackEnabled = true,
            liquidGlassLabEnabled = true,
            liquidGlassCornerRadiusDp = 28f,
            liquidGlassBlurRadiusDp = 22f,
            liquidGlassRefractionStrength = 0.72f,
            liquidGlassEdgeFalloff = 0.35f,
            liquidGlassLensZoom = 1.09f,
            liquidGlassRefractionCurve = 2.8f,
            liquidGlassChromaticDispersion = 0.16f,
            liquidGlassSpecularStrength = 0.88f,
            liquidGlassTintAlpha = 0.21f,
            liquidGlassAccentGlowAlpha = 0.31f
        )

        val merged = CloudPendingSyncCache.mergeCloudAndLocalSettings(
            cloud = cloud,
            localPending = localOffline,
            preferLocalAppearance = false
        )

        assertEquals("DARK", merged.themeMode)
        assertTrue(merged.amoledBlackEnabled)
        assertTrue(merged.liquidGlassLabEnabled)
        assertEquals(28f, merged.liquidGlassCornerRadiusDp, 0.001f)
        assertEquals(22f, merged.liquidGlassBlurRadiusDp, 0.001f)
        assertEquals(0.72f, merged.liquidGlassRefractionStrength, 0.001f)
        assertEquals(0.35f, merged.liquidGlassEdgeFalloff, 0.001f)
        assertEquals(1.09f, merged.liquidGlassLensZoom, 0.001f)
        assertEquals(2.8f, merged.liquidGlassRefractionCurve, 0.001f)
        assertEquals(0.16f, merged.liquidGlassChromaticDispersion, 0.001f)
        assertEquals(0.88f, merged.liquidGlassSpecularStrength, 0.001f)
        assertEquals(0.21f, merged.liquidGlassTintAlpha, 0.001f)
        assertEquals(0.31f, merged.liquidGlassAccentGlowAlpha, 0.001f)
    }

    @Test
    fun mergeCloudAndLocalSettingsRespectsPreferLocalAppearanceForResetAndDisable() {
        val cloudCustom = UserSettings(
            hasLocalAccount = true,
            amoledBlackEnabled = true,
            liquidGlassLabEnabled = true,
            liquidGlassCornerRadiusDp = 31f,
            liquidGlassLensZoom = 1.14f,
            liquidGlassChromaticDispersion = 0.25f
        )
        val localReset = UserSettings(hasLocalAccount = true)

        val merged = CloudPendingSyncCache.mergeCloudAndLocalSettings(
            cloud = cloudCustom,
            localPending = localReset,
            preferLocalAppearance = true
        )

        assertFalse(merged.amoledBlackEnabled)
        assertFalse(merged.liquidGlassLabEnabled)
        assertEquals(localReset.liquidGlassCornerRadiusDp, merged.liquidGlassCornerRadiusDp, 0.001f)
        assertEquals(localReset.liquidGlassLensZoom, merged.liquidGlassLensZoom, 0.001f)
        assertEquals(localReset.liquidGlassChromaticDispersion, merged.liquidGlassChromaticDispersion, 0.001f)
    }

    @Test
    fun serializeAndDeserializeEnvelopePreservesDirtyFieldsAndLegacyFallback() {
        val settings = UserSettings(
            hasLocalAccount = true,
            salaryAmount = 95000.0,
            autoLockTimeoutSeconds = 300,
            squareSyncIntervalMinutes = 15,
            baridiMobSmsSyncEnabled = true
        )
        val dirty = setOf("salaryAmount", "autoLockTimeoutSeconds", "squareSyncIntervalMinutes", "baridiMobSmsSyncEnabled")
        val envelope = CloudPendingSyncCache.PendingCloudEnvelope(settings = settings, dirtyFields = dirty)

        val serialized = CloudPendingSyncCache.serializeEnvelope(envelope)
        val restored = CloudPendingSyncCache.deserializeEnvelope(serialized)

        assertNotNull(restored)
        assertEquals(settings, restored!!.settings)
        assertEquals(dirty, restored.dirtyFields)

        val legacyJson = CloudPendingSyncCache.serializeSettings(settings)
        val legacyRestored = CloudPendingSyncCache.deserializeEnvelope(legacyJson)
        assertNotNull(legacyRestored)
        assertEquals(settings, legacyRestored!!.settings)
        assertTrue(legacyRestored.dirtyFields.isEmpty())
    }

    @Test
    fun computeChangedSettingFieldsDetectsNonAppearanceAndLiquidGlassDeltas() {
        val base = UserSettings(hasLocalAccount = true)
        val edited = base.copy(
            salaryAmount = 120000.0,
            autoLockTimeoutSeconds = 60,
            biometricEnabled = true,
            baridiMobSmsSyncEnabled = false,
            squareSyncIntervalMinutes = 30,
            liquidGlassEdgeFalloff = 0.41f
        )

        val changed = CloudPendingSyncCache.computeChangedSettingFields(base, edited)
        assertEquals(
            setOf(
                "salaryAmount",
                "autoLockTimeoutSeconds",
                "biometricEnabled",
                "baridiMobSmsSyncEnabled",
                "squareSyncIntervalMinutes",
                "liquidGlassEdgeFalloff"
            ),
            changed
        )
        assertTrue(CloudPendingSyncCache.computeChangedSettingFields(base, base).isEmpty())
    }

    @Test
    fun mergeCloudAndLocalSettingsPreservesOfflineResetToDefaultsViaDirtyFields() {
        val defaults = UserSettings(hasLocalAccount = true)
        val cloudCustom = defaults.copy(
            salaryAmount = 140000.0,
            autoLockTimeoutSeconds = 600,
            biometricEnabled = true,
            baridiMobSmsSyncEnabled = false,
            squareSyncIntervalMinutes = 30,
            reduceMotionEnabled = true,
            liquidGlassTintAlpha = 0.25f
        )
        // User turned settings back to default values while offline
        val localReset = defaults
        val dirty = CloudPendingSyncCache.computeChangedSettingFields(cloudCustom, localReset)

        val merged = CloudPendingSyncCache.mergeCloudAndLocalSettings(
            cloud = cloudCustom,
            localPending = localReset,
            preferLocalAppearance = false,
            dirtyFields = dirty
        )

        assertEquals(defaults.salaryAmount, merged.salaryAmount, 0.001)
        assertEquals(defaults.autoLockTimeoutSeconds, merged.autoLockTimeoutSeconds)
        assertEquals(defaults.biometricEnabled, merged.biometricEnabled)
        assertEquals(defaults.baridiMobSmsSyncEnabled, merged.baridiMobSmsSyncEnabled)
        assertEquals(defaults.squareSyncIntervalMinutes, merged.squareSyncIntervalMinutes)
        assertEquals(defaults.reduceMotionEnabled, merged.reduceMotionEnabled)
        assertEquals(defaults.liquidGlassTintAlpha, merged.liquidGlassTintAlpha, 0.0001f)
    }

    @Test
    fun mergeCloudAndLocalSettingsHonorsOfflineDeletionsWithoutResurrection() {
        val cloudKeys = HubVaultCodec.encodeVaultKeys(
            listOf(
                VaultKeyEntry(id = "key-deleted", label = "Old Service", secretValue = "old"),
                VaultKeyEntry(id = "key-remote-new", label = "Remote New", secretValue = "new")
            )
        )
        val cloudCcps = HubVaultCodec.encodeCcpAccounts(
            listOf(
                CcpAccountEntry(id = "ccp-deleted", holderName = "OLD", ccpNumber = "0011223344", ripFull = "00799999001122334411"),
                CcpAccountEntry(id = "ccp-remote-new", holderName = "REMOTE", ccpNumber = "0099887766", ripFull = "00799999009988776622")
            )
        )

        val cloud = UserSettings(
            hasLocalAccount = true,
            vaultKeysJson = cloudKeys,
            ccpAccountsJson = cloudCcps
        )
        // User deleted both their local key and last CCP offline
        val localOffline = UserSettings(
            hasLocalAccount = true,
            vaultKeysJson = "[]",
            ccpAccountsJson = "[]"
        )

        val envelope = CloudPendingSyncCache.PendingCloudEnvelope(
            settings = localOffline,
            dirtyFields = setOf("vaultKeysJson", "ccpAccountsJson"),
            deletedVaultKeyIds = setOf("key-deleted"),
            deletedCcpIds = setOf("ccp-deleted")
        )
        val roundTripped = CloudPendingSyncCache.deserializeEnvelope(CloudPendingSyncCache.serializeEnvelope(envelope))
        assertNotNull(roundTripped)
        assertEquals(setOf("key-deleted"), roundTripped!!.deletedVaultKeyIds)
        assertEquals(setOf("ccp-deleted"), roundTripped.deletedCcpIds)

        val merged = CloudPendingSyncCache.mergeCloudAndLocalSettings(
            cloud = cloud,
            localPending = roundTripped.settings,
            dirtyFields = roundTripped.dirtyFields,
            deletedVaultKeyIds = roundTripped.deletedVaultKeyIds,
            deletedCcpIds = roundTripped.deletedCcpIds
        )

        val mergedKeys = HubVaultCodec.parseVaultKeys(merged.vaultKeysJson)
        assertEquals(1, mergedKeys.size)
        assertEquals("key-remote-new", mergedKeys[0].id)

        val mergedCcps = HubVaultCodec.parseCcpAccounts(merged.ccpAccountsJson)
        assertEquals(1, mergedCcps.size)
        assertEquals("ccp-remote-new", mergedCcps[0].id)
    }

    @Test
    fun stablePositiveEntityIdPreservesNumericIdsAndProducesUniquePositiveHashes() {
        val seen = HashSet<Long>()
        val id1 = com.example.security.VaultCryptoManager.stablePositiveEntityId("tx_42", "tx_", seen)
        val id2 = com.example.security.VaultCryptoManager.stablePositiveEntityId("debt_99", "debt_", HashSet())
        val uuidA = com.example.security.VaultCryptoManager.stablePositiveEntityId("f47ac10b-58cc-4372-a567-0e02b2c3d479", "tx_", seen)
        val uuidB = com.example.security.VaultCryptoManager.stablePositiveEntityId("f47ac10b-58cc-4372-a567-0e02b2c3d479", "tx_", seen)

        assertEquals(42L, id1)
        assertEquals(99L, id2)
        assertTrue(uuidA > 0L)
        assertTrue(uuidB > 0L)
        assertTrue(uuidA != uuidB) // duplicate collision resolved cleanly in same seen set
    }
}


