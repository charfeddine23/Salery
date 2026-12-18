package com.example.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Realm-scoped persistent store for user-selected display containers, layouts,
 * tabs, filters, sort directions, converter choices, and active routes.
 *
 * Security boundary: strictly stores non-sensitive UI/layout metadata (never PANs,
 * CVCs, passwords, CCP numbers, or raw SMS text) and isolates Cloud sessions per UID.
 */
object VaultDisplayStateStore {

    private const val PREFS_NAME = "vaultix_display_containers_v1"
    private const val DELIM = "\u001F"

    private val RESTORABLE_ROUTES = setOf(
        "cards",
        "keys",
        "ccps",
        "square",
        "dashboard_details",
        "income",
        "expenses",
        "debts",
        "baridimob_sync",
        "insights",
        "assets_vault",
        "gold_asset_editor",
        "visa_coming_soon",
        "binance_wallet",
        "settings_account",
        "settings_backups_restore",
        "settings_authorisation",
        "settings_appearance",
        "settings_security",
        "settings_language",
        "settings_developer",
        "settings_web_version",
        "theme_engine",
        "access_permissions",
        "liquid_glass_demo"
    )

    private val SETTINGS_ORIGIN_ROUTES = setOf(
        "cards",
        "keys",
        "ccps",
        "square",
        "dashboard_details",
        "income",
        "expenses",
        "debts",
        "baridimob_sync",
        "insights",
        "assets_vault",
        "visa_coming_soon",
        "binance_wallet"
    )

    internal fun normalizeRealmKey(raw: String): String? {
        val trimmed = raw.trim()
        return when {
            trimmed == "guest_local" -> "guest_local"
            trimmed.startsWith("cloud_") -> {
                val uid = trimmed.removePrefix("cloud_").trim()
                if (uid.isNotEmpty() && uid != "session") "cloud_$uid" else null
            }
            else -> null
        }
    }

    internal fun sanitizeRestorableRoute(route: String): String =
        route.takeIf { it in RESTORABLE_ROUTES } ?: "cards"

    internal fun sanitizeSettingsOriginRoute(route: String): String =
        route.takeIf { it in SETTINGS_ORIGIN_ROUTES } ?: "cards"

    internal fun encodeLongSet(ids: Set<Long>): String =
        ids.asSequence().sorted().joinToString(",")

    internal fun decodeLongSet(raw: String): Set<Long> {
        if (raw.isBlank()) return emptySet()
        return raw.split(',')
            .mapNotNull { it.trim().toLongOrNull() }
            .toSet()
    }

    internal fun encodeStringSet(ids: Set<String>): String =
        ids.asSequence()
            .map { it.replace(DELIM, "").trim() }
            .filter { it.isNotEmpty() }
            .sorted()
            .joinToString(DELIM)

    internal fun decodeStringSet(raw: String): Set<String> {
        if (raw.isBlank()) return emptySet()
        return raw.split(DELIM)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()
    }

    inline fun <reified T : Enum<T>> resolveEnum(raw: String?, default: T): T {
        val clean = raw?.trim().orEmpty()
        if (clean.isEmpty()) return default
        return enumValues<T>().firstOrNull { it.name == clean } ?: default
    }

    internal fun resolveStickyWindowIndex(
        itemIds: List<String>,
        savedItemId: String?,
        savedIndex: Int
    ): Int {
        if (itemIds.isEmpty()) return 0
        val cleanId = savedItemId?.trim().orEmpty()
        if (cleanId.isNotEmpty()) {
            val byId = itemIds.indexOf(cleanId)
            if (byId >= 0) return byId
        }
        return savedIndex.coerceIn(0, itemIds.lastIndex)
    }

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun key(realmKey: String, field: String): String? {
        val norm = normalizeRealmKey(realmKey) ?: return null
        return "${norm}__$field"
    }

    private fun getString(context: Context, realmKey: String, field: String, default: String = ""): String {
        val k = key(realmKey, field) ?: return default
        return prefs(context).getString(k, default) ?: default
    }

    private fun getNullableString(context: Context, realmKey: String, field: String): String? {
        val k = key(realmKey, field) ?: return null
        return prefs(context).getString(k, null)?.takeIf { it.isNotBlank() }
    }

    private fun setString(context: Context, realmKey: String, field: String, value: String?) {
        val k = key(realmKey, field) ?: return
        val editor = prefs(context).edit()
        if (value == null) editor.remove(k) else editor.putString(k, value)
        editor.commit()
    }

    private fun getBoolean(context: Context, realmKey: String, field: String, default: Boolean): Boolean {
        val k = key(realmKey, field) ?: return default
        return prefs(context).getBoolean(k, default)
    }

    private fun setBoolean(context: Context, realmKey: String, field: String, value: Boolean) {
        val k = key(realmKey, field) ?: return
        prefs(context).edit().putBoolean(k, value).commit()
    }

    private fun getInt(context: Context, realmKey: String, field: String, default: Int): Int {
        val k = key(realmKey, field) ?: return default
        return prefs(context).getInt(k, default)
    }

    private fun setInt(context: Context, realmKey: String, field: String, value: Int) {
        val k = key(realmKey, field) ?: return
        prefs(context).edit().putInt(k, value).commit()
    }

    fun clearCloudRealm(context: Context, uid: String) {
        val cleanUid = uid.trim()
        if (cleanUid.isEmpty()) return
        val prefix = "cloud_${cleanUid}__"
        val sp = prefs(context)
        val editor = sp.edit()
        for (existingKey in sp.all.keys) {
            if (existingKey.startsWith(prefix)) {
                editor.remove(existingKey)
            }
        }
        editor.commit()
    }

    // Navigation & Route Containers
    fun getCurrentRoute(context: Context, realmKey: String): String =
        sanitizeRestorableRoute(getString(context, realmKey, "current_route", "cards"))

    fun setCurrentRoute(context: Context, realmKey: String, route: String) =
        setString(context, realmKey, "current_route", sanitizeRestorableRoute(route))

    fun getRouteBeforeSettings(context: Context, realmKey: String): String =
        sanitizeSettingsOriginRoute(getString(context, realmKey, "route_before_settings", "cards"))

    fun setRouteBeforeSettings(context: Context, realmKey: String, route: String) =
        setString(context, realmKey, "route_before_settings", sanitizeSettingsOriginRoute(route))

    fun getActiveVisaIsThirdCard(context: Context, realmKey: String): Boolean =
        getBoolean(context, realmKey, "active_visa_is_third", false)

    fun setActiveVisaIsThirdCard(context: Context, realmKey: String, isThird: Boolean) =
        setBoolean(context, realmKey, "active_visa_is_third", isThird)

    fun getEditingGoldHoldingId(context: Context, realmKey: String): String? =
        getNullableString(context, realmKey, "editing_gold_holding_id")

    fun setEditingGoldHoldingId(context: Context, realmKey: String, id: String?) =
        setString(context, realmKey, "editing_gold_holding_id", id?.takeIf { it.isNotBlank() })

    // Cards Hub Containers
    fun getCardHubPageIndex(context: Context, realmKey: String): Int =
        getInt(context, realmKey, "card_hub_page_index", 0).coerceAtLeast(0)

    fun setCardHubPageIndex(context: Context, realmKey: String, index: Int) =
        setInt(context, realmKey, "card_hub_page_index", index.coerceAtLeast(0))

    fun getCardHubSlotName(context: Context, realmKey: String): String? =
        getNullableString(context, realmKey, "card_hub_slot_name")

    fun setCardHubSlotName(context: Context, realmKey: String, slotName: String?) =
        setString(context, realmKey, "card_hub_slot_name", slotName?.takeIf { it.isNotBlank() })

    fun getCardHubRevealed(context: Context, realmKey: String): Boolean =
        getBoolean(context, realmKey, "card_hub_revealed", false)

    fun setCardHubRevealed(context: Context, realmKey: String, revealed: Boolean) =
        setBoolean(context, realmKey, "card_hub_revealed", revealed)

    // Square Containers
    fun getSquarePrimaryTab(context: Context, realmKey: String): String =
        getString(context, realmKey, "square_primary_tab", "ALL")

    fun setSquarePrimaryTab(context: Context, realmKey: String, tabName: String) =
        setString(context, realmKey, "square_primary_tab", tabName)

    fun getSquareVenueFilter(context: Context, realmKey: String): String =
        getString(context, realmKey, "square_venue_filter", "ALL")

    fun setSquareVenueFilter(context: Context, realmKey: String, venueName: String) =
        setString(context, realmKey, "square_venue_filter", venueName)

    fun getSquareSortColumn(context: Context, realmKey: String): String =
        getString(context, realmKey, "square_sort_column", "DEFAULT")

    fun setSquareSortColumn(context: Context, realmKey: String, colName: String) =
        setString(context, realmKey, "square_sort_column", colName)

    fun getSquareSortDirection(context: Context, realmKey: String): String =
        getString(context, realmKey, "square_sort_direction", "NONE")

    fun setSquareSortDirection(context: Context, realmKey: String, dirName: String) =
        setString(context, realmKey, "square_sort_direction", dirName)

    fun getSquareExpandedRowId(context: Context, realmKey: String): String? =
        getNullableString(context, realmKey, "square_expanded_row_id")

    fun setSquareExpandedRowId(context: Context, realmKey: String, rowId: String?) =
        setString(context, realmKey, "square_expanded_row_id", rowId)

    fun getSquareConverterIsGold(context: Context, realmKey: String): Boolean =
        getBoolean(context, realmKey, "square_conv_is_gold", true)

    fun setSquareConverterIsGold(context: Context, realmKey: String, isGold: Boolean) =
        setBoolean(context, realmKey, "square_conv_is_gold", isGold)

    fun getSquareConverterUsedGold(context: Context, realmKey: String): Boolean =
        getBoolean(context, realmKey, "square_conv_used_gold", false)

    fun setSquareConverterUsedGold(context: Context, realmKey: String, usedGold: Boolean) =
        setBoolean(context, realmKey, "square_conv_used_gold", usedGold)

    fun getSquareConverterInput(context: Context, realmKey: String): String =
        getString(context, realmKey, "square_conv_input", "10")

    fun setSquareConverterInput(context: Context, realmKey: String, value: String) =
        setString(context, realmKey, "square_conv_input", value)

    fun getSquareSelectedKarat(context: Context, realmKey: String): Int =
        getInt(context, realmKey, "square_selected_karat", 18)

    fun setSquareSelectedKarat(context: Context, realmKey: String, karat: Int) =
        setInt(context, realmKey, "square_selected_karat", karat)

    fun getSquareSelectedCurrencyCode(context: Context, realmKey: String): String =
        getString(context, realmKey, "square_selected_currency", "EUR")

    fun setSquareSelectedCurrencyCode(context: Context, realmKey: String, code: String) =
        setString(context, realmKey, "square_selected_currency", code)

    fun getSquareSyncDialogSection(context: Context, realmKey: String): Int =
        getInt(context, realmKey, "square_sync_dialog_section", 0).coerceIn(0, 1)

    fun setSquareSyncDialogSection(context: Context, realmKey: String, section: Int) =
        setInt(context, realmKey, "square_sync_dialog_section", section.coerceIn(0, 1))

    fun getSquareHeroPageIndex(context: Context, realmKey: String): Int =
        getInt(context, realmKey, "square_hero_page_index", 0).coerceAtLeast(0)

    fun setSquareHeroPageIndex(context: Context, realmKey: String, index: Int) =
        setInt(context, realmKey, "square_hero_page_index", index.coerceAtLeast(0))

    fun getSquareHeroSlideId(context: Context, realmKey: String): String? =
        getNullableString(context, realmKey, "square_hero_slide_id")

    fun setSquareHeroSlideId(context: Context, realmKey: String, slideId: String?) =
        setString(context, realmKey, "square_hero_slide_id", slideId?.takeIf { it.isNotBlank() })

    // Debt Ledger Containers
    fun getDebtActiveTab(context: Context, realmKey: String): String =
        getString(context, realmKey, "debt_active_tab", "OWED_BY_ME")

    fun setDebtActiveTab(context: Context, realmKey: String, tabName: String) =
        setString(context, realmKey, "debt_active_tab", tabName)

    fun getDebtStatusFilter(context: Context, realmKey: String): String =
        getString(context, realmKey, "debt_status_filter", "ALL")

    fun setDebtStatusFilter(context: Context, realmKey: String, filterName: String) =
        setString(context, realmKey, "debt_status_filter", filterName)

    fun getDebtSortMode(context: Context, realmKey: String): String =
        getString(context, realmKey, "debt_sort_mode", "SOONEST")

    fun setDebtSortMode(context: Context, realmKey: String, sortName: String) =
        setString(context, realmKey, "debt_sort_mode", sortName)

    fun getDebtExpandedIds(context: Context, realmKey: String): Set<Long> =
        decodeLongSet(getString(context, realmKey, "debt_expanded_ids", ""))

    fun setDebtExpandedIds(context: Context, realmKey: String, ids: Set<Long>) =
        setString(context, realmKey, "debt_expanded_ids", encodeLongSet(ids))

    // BaridiMob SMS Sync Containers
    fun getSmsActiveTab(context: Context, realmKey: String): String =
        getString(context, realmKey, "sms_active_tab", "TAXES")

    fun setSmsActiveTab(context: Context, realmKey: String, tabName: String) =
        setString(context, realmKey, "sms_active_tab", tabName)

    fun getSmsControlsExpanded(context: Context, realmKey: String): Boolean =
        getBoolean(context, realmKey, "sms_controls_expanded", false)

    fun setSmsControlsExpanded(context: Context, realmKey: String, expanded: Boolean) =
        setBoolean(context, realmKey, "sms_controls_expanded", expanded)

    fun getSmsShowAllHistory(context: Context, realmKey: String): Boolean =
        getBoolean(context, realmKey, "sms_show_all_history", false)

    fun setSmsShowAllHistory(context: Context, realmKey: String, showAll: Boolean) =
        setBoolean(context, realmKey, "sms_show_all_history", showAll)

    fun getSmsShowAllArchive(context: Context, realmKey: String): Boolean =
        getBoolean(context, realmKey, "sms_show_all_archive", false)

    fun setSmsShowAllArchive(context: Context, realmKey: String, showAll: Boolean) =
        setBoolean(context, realmKey, "sms_show_all_archive", showAll)

    // Keys & CCPs Containers
    fun getKeysActiveFilter(context: Context, realmKey: String): String =
        getString(context, realmKey, "keys_active_filter", "ALL")

    fun setKeysActiveFilter(context: Context, realmKey: String, filterName: String) =
        setString(context, realmKey, "keys_active_filter", filterName)

    fun getKeysDeckPageIndex(context: Context, realmKey: String): Int =
        getInt(context, realmKey, "keys_deck_page_index", 0).coerceAtLeast(0)

    fun setKeysDeckPageIndex(context: Context, realmKey: String, index: Int) =
        setInt(context, realmKey, "keys_deck_page_index", index.coerceAtLeast(0))

    fun getKeysDeckItemId(context: Context, realmKey: String): String? =
        getNullableString(context, realmKey, "keys_deck_item_id")

    fun setKeysDeckItemId(context: Context, realmKey: String, itemId: String?) =
        setString(context, realmKey, "keys_deck_item_id", itemId?.takeIf { it.isNotBlank() })

    fun getCcpsActiveFilter(context: Context, realmKey: String): String =
        getString(context, realmKey, "ccps_active_filter", "ALL")

    fun setCcpsActiveFilter(context: Context, realmKey: String, filterName: String) =
        setString(context, realmKey, "ccps_active_filter", filterName)

    fun getCcpsDeckPageIndex(context: Context, realmKey: String): Int =
        getInt(context, realmKey, "ccps_deck_page_index", 0).coerceAtLeast(0)

    fun setCcpsDeckPageIndex(context: Context, realmKey: String, index: Int) =
        setInt(context, realmKey, "ccps_deck_page_index", index.coerceAtLeast(0))

    fun getCcpsDeckItemId(context: Context, realmKey: String): String? =
        getNullableString(context, realmKey, "ccps_deck_item_id")

    fun setCcpsDeckItemId(context: Context, realmKey: String, itemId: String?) =
        setString(context, realmKey, "ccps_deck_item_id", itemId?.takeIf { it.isNotBlank() })

    fun getHiddenCcpIds(context: Context, realmKey: String): Set<String> =
        decodeStringSet(getString(context, realmKey, "hidden_ccp_ids", ""))

    fun setHiddenCcpIds(context: Context, realmKey: String, ids: Set<String>) =
        setString(context, realmKey, "hidden_ccp_ids", encodeStringSet(ids))

    // Income & Expense Filters
    fun getIncomeCategoryFilter(context: Context, realmKey: String): String? =
        getNullableString(context, realmKey, "income_category_filter")

    fun setIncomeCategoryFilter(context: Context, realmKey: String, category: String?) =
        setString(context, realmKey, "income_category_filter", category)

    fun getExpenseCategoryFilter(context: Context, realmKey: String): String? =
        getNullableString(context, realmKey, "expense_category_filter")

    fun setExpenseCategoryFilter(context: Context, realmKey: String, category: String?) =
        setString(context, realmKey, "expense_category_filter", category)

    // Theme Engine, Savings & Liquid Glass Lab Containers
    fun getThemeCategory(context: Context, realmKey: String): String =
        getString(context, realmKey, "theme_category", "ALL")

    fun setThemeCategory(context: Context, realmKey: String, categoryName: String) =
        setString(context, realmKey, "theme_category", categoryName)

    fun getSavingsBottomView(context: Context, realmKey: String): String =
        getString(context, realmKey, "savings_bottom_view", "LEDGER")

    fun setSavingsBottomView(context: Context, realmKey: String, viewName: String) =
        setString(context, realmKey, "savings_bottom_view", viewName)

    fun getSavingsLedgerShowAll(context: Context, realmKey: String): Boolean =
        getBoolean(context, realmKey, "savings_ledger_show_all", false)

    fun setSavingsLedgerShowAll(context: Context, realmKey: String, showAll: Boolean) =
        setBoolean(context, realmKey, "savings_ledger_show_all", showAll)

    fun getLiquidGlassControlsVisible(context: Context, realmKey: String): Boolean =
        getBoolean(context, realmKey, "liquid_glass_controls_visible", true)

    fun setLiquidGlassControlsVisible(context: Context, realmKey: String, visible: Boolean) =
        setBoolean(context, realmKey, "liquid_glass_controls_visible", visible)
}
