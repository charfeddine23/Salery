package com.example

import com.example.data.VaultDisplayStateStore
import com.example.ui.screens.computeCardRevealSettleTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VaultDisplayStateUnitTest {

    private enum class SampleFilter { ALL, ACTIVE, ARCHIVED }

    @Test
    fun normalizeRealmKeyIsolatesGuestAndValidCloudRealmsOnly() {
        assertEquals("guest_local", VaultDisplayStateStore.normalizeRealmKey("guest_local"))
        assertEquals("cloud_uid_123", VaultDisplayStateStore.normalizeRealmKey("  cloud_uid_123  "))

        assertNull(VaultDisplayStateStore.normalizeRealmKey(""))
        assertNull(VaultDisplayStateStore.normalizeRealmKey("signed_out"))
        assertNull(VaultDisplayStateStore.normalizeRealmKey("cloud_session"))
        assertNull(VaultDisplayStateStore.normalizeRealmKey("cloud_"))
        assertNull(VaultDisplayStateStore.normalizeRealmKey("random_realm"))
    }

    @Test
    fun routeSanitizersRejectTransientAndUnknownRoutes() {
        assertEquals("square", VaultDisplayStateStore.sanitizeRestorableRoute("square"))
        assertEquals("settings_appearance", VaultDisplayStateStore.sanitizeRestorableRoute("settings_appearance"))
        assertEquals("gold_asset_editor", VaultDisplayStateStore.sanitizeRestorableRoute("gold_asset_editor"))
        assertEquals("cards", VaultDisplayStateStore.sanitizeRestorableRoute("unknown_route"))
        assertEquals("cards", VaultDisplayStateStore.sanitizeRestorableRoute(""))

        assertEquals("debts", VaultDisplayStateStore.sanitizeSettingsOriginRoute("debts"))
        assertEquals("cards", VaultDisplayStateStore.sanitizeSettingsOriginRoute("settings_appearance"))
        assertEquals("cards", VaultDisplayStateStore.sanitizeSettingsOriginRoute("gold_asset_editor"))
    }

    @Test
    fun setCodecsAndEnumResolverHandleRoundTripAndInvalidInputs() {
        val longIds = setOf(42L, 7L, 99L)
        val encodedLongs = VaultDisplayStateStore.encodeLongSet(longIds)
        assertEquals("7,42,99", encodedLongs)
        assertEquals(longIds, VaultDisplayStateStore.decodeLongSet(encodedLongs))
        assertEquals(setOf(5L), VaultDisplayStateStore.decodeLongSet("5, bad, "))

        val stringIds = setOf("ccp-b", "ccp-a")
        val encodedStrings = VaultDisplayStateStore.encodeStringSet(stringIds)
        assertEquals(stringIds, VaultDisplayStateStore.decodeStringSet(encodedStrings))
        assertEquals(emptySet<String>(), VaultDisplayStateStore.decodeStringSet(""))

        assertEquals(SampleFilter.ARCHIVED, VaultDisplayStateStore.resolveEnum("ARCHIVED", SampleFilter.ALL))
        assertEquals(SampleFilter.ALL, VaultDisplayStateStore.resolveEnum("INVALID", SampleFilter.ALL))
        assertEquals(SampleFilter.ACTIVE, VaultDisplayStateStore.resolveEnum(null, SampleFilter.ACTIVE))
    }

    @Test
    fun cardRevealSettleRequiresDeliberatePullOrStrongFlingToOpen() {
        val revealDistance = 744f // ~248.dp at xhdpi/xxhdpi scaled threshold check
        val openFling = 1860f     // ~620.dp/s
        val foldFling = 750f

        // Light pull below 0.45 threshold snaps shut
        assertEquals(
            0f,
            computeCardRevealSettleTarget(
                currentVal = 0.30f,
                velocityY = 120f,
                isCardSettledOpen = false,
                revealDistancePx = revealDistance,
                openFlingVelocityPx = openFling,
                foldFlingVelocityPx = foldFling
            ),
            0.001f
        )

        // Moderate fling below 620.dp/s threshold snaps shut
        assertEquals(
            0f,
            computeCardRevealSettleTarget(
                currentVal = 0.18f,
                velocityY = 1100f,
                isCardSettledOpen = false,
                revealDistancePx = revealDistance,
                openFlingVelocityPx = openFling,
                foldFlingVelocityPx = foldFling
            ),
            0.001f
        )

        // Deliberate pull >= 0.45 snaps open
        assertEquals(
            1f,
            computeCardRevealSettleTarget(
                currentVal = 0.46f,
                velocityY = 0f,
                isCardSettledOpen = false,
                revealDistancePx = revealDistance,
                openFlingVelocityPx = openFling,
                foldFlingVelocityPx = foldFling
            ),
            0.001f
        )

        // Strong downward fling past threshold snaps open
        assertEquals(
            1f,
            computeCardRevealSettleTarget(
                currentVal = 0.22f,
                velocityY = 2100f,
                isCardSettledOpen = false,
                revealDistancePx = revealDistance,
                openFlingVelocityPx = openFling,
                foldFlingVelocityPx = foldFling
            ),
            0.001f
        )

        // Settled open card folds back on upward pull or upward fling
        assertEquals(
            0f,
            computeCardRevealSettleTarget(
                currentVal = 0.68f,
                velocityY = -100f,
                isCardSettledOpen = true,
                revealDistancePx = revealDistance,
                openFlingVelocityPx = openFling,
                foldFlingVelocityPx = foldFling
            ),
            0.001f
        )
    }

    @Test
    fun stickyWindowResolverTracksSwipedWindowAcrossReordersAndFallbacks() {
        val slides = listOf("fx_EUR", "fx_USD", "fx_GBP", "gold_24")

        // Matches saved window ID even if its position shifted after reorder/pinning
        assertEquals(
            2,
            VaultDisplayStateStore.resolveStickyWindowIndex(
                itemIds = listOf("fx_EUR", "fx_CAD", "fx_GBP", "gold_24"),
                savedItemId = "fx_GBP",
                savedIndex = 1
            )
        )

        // Falls back to clamped saved index if saved window ID was removed
        assertEquals(
            3,
            VaultDisplayStateStore.resolveStickyWindowIndex(
                itemIds = slides,
                savedItemId = "key_deleted",
                savedIndex = 9
            )
        )

        // Empty list returns 0 safely
        assertEquals(
            0,
            VaultDisplayStateStore.resolveStickyWindowIndex(
                itemIds = emptyList(),
                savedItemId = "fx_USD",
                savedIndex = 2
            )
        )
    }
}
