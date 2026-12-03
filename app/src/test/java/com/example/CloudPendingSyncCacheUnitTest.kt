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
}
