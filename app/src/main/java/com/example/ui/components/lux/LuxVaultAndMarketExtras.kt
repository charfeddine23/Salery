@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.ui.components.lux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.SecureFlagPolicy
import com.example.crypto.BinanceCryptoCatalog
import com.example.crypto.CryptoHoldingEntry
import com.example.crypto.CryptoMarketPriceEntry
import com.example.data.CcpAccountEntry
import com.example.data.HubVaultCodec
import com.example.data.PasswordStrengthAnalyzer
import com.example.data.PasswordStrengthLevel
import com.example.data.VaultAppPresets
import com.example.data.VaultKeyEntry
import com.example.market.SquareMarketSnapshot
import com.example.ui.components.AppPresetPickerDialog
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPill
import com.example.ui.components.SquarePrimaryTab
import com.example.ui.components.SquareTickerRowModel
import com.example.ui.components.SquareVenueFilter
import com.example.ui.components.buildSquareTickerRows
import com.example.ui.components.rememberContactPickerFlow
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.ArabicStrings
import com.example.ui.i18n.isolateLtr
import com.example.ui.theme.AmberNeon
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.LiquidGlassTheme
import com.example.ui.theme.RoseNeon
import java.util.Locale
import kotlin.math.abs

private fun luxFormatUsd(value: Double): String = String.format(Locale.US, "$%,.2f", value)

private fun luxFormatCryptoQty(qty: Double): String = when {
    qty == 0.0 -> "0"
    qty >= 100.0 -> String.format(Locale.US, "%,.2f", qty)
    qty >= 1.0 -> String.format(Locale.US, "%.4f", qty)
    else -> String.format(Locale.US, "%.6f", qty)
}

private fun luxFormatCryptoQtyInput(qty: Double): String {
    if (qty <= 0.0) return ""
    return String.format(Locale.US, "%.6f", qty).trimEnd('0').trimEnd('.')
}

private fun luxFormatUnitPrice(price: Double): String = when {
    price <= 0.0 -> "---"
    price >= 100.0 -> String.format(Locale.US, "$%,.2f", price)
    price >= 1.0 -> String.format(Locale.US, "$%.3f", price)
    else -> String.format(Locale.US, "$%.5f", price)
}

/**
 * Lux Square Watchlist Strip + Official vs Parallel Spread Indicator.
 */
@Composable
fun LuxSquareWatchlistCard(
    snapshot: SquareMarketSnapshot,
    pinnedIds: Set<String>,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LiquidGlassTheme.colors
    val tnumStyle = remember { TextStyle(fontFeatureSettings = "tnum") }

    val pinnedTickers = remember(snapshot, pinnedIds) {
        buildSquareTickerRows(
            snapshot = snapshot,
            primaryTab = SquarePrimaryTab.FAVORITES,
            venueFilter = SquareVenueFilter.SQUARE,
            pinnedIds = pinnedIds,
            searchQuery = ""
        ).filter { it.id in pinnedIds }.take(4)
    }

    val usdRate = snapshot.currencies.firstOrNull { it.code.equals("USD", ignoreCase = true) }
    val eurRate = snapshot.currencies.firstOrNull { it.code.equals("EUR", ignoreCase = true) }
    val usdOfficial = usdRate?.bankRateDzd?.takeIf { it > 0.0 }
    val usdParallel = usdRate?.parallelSellDzd?.takeIf { it > 0.0 }
    val eurOfficial = eurRate?.bankRateDzd?.takeIf { it > 0.0 }
    val eurParallel = eurRate?.parallelSellDzd?.takeIf { it > 0.0 }

    if (pinnedTickers.isEmpty() && usdOfficial == null && eurOfficial == null) return

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        cornerRadius = 20.dp,
        backgroundColor = colors.glassCard,
        borderColor = AmberNeon.copy(alpha = 0.28f),
        borderWidth = 0.75.dp,
        breathingGlow = false
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = AmberNeon, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "مفضلة السكوار وفارق الصرف" else "Square Watchlist & Spread",
                        color = colors.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (pinnedTickers.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pinnedTickers.forEach { row ->
                        val (chipCode, chipValueText) = when (row) {
                            is SquareTickerRowModel.CurrencyFx -> row.rate.code to "${row.rate.parallelSellDzd.toInt()} DZD"
                            is SquareTickerRowModel.GoldKarat -> "${row.item.karat}K" to "${row.item.pricePerGramDzdParallel.toInt()} DZD/g"
                            is SquareTickerRowModel.SpotGold -> "XAU" to "${row.dzdPerGram24KParallel.toInt()} DZD/g"
                        }
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.glassSurface)
                                .border(0.75.dp, AmberNeon.copy(alpha = 0.32f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = chipCode,
                                color = AmberNeon,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = isolateLtr(chipValueText),
                                color = colors.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                style = tnumStyle
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (usdOfficial != null && usdParallel != null) {
                    val spreadPct = ((usdParallel - usdOfficial) / usdOfficial * 100.0)
                    LuxSpreadBadge(
                        code = "USD",
                        official = usdOfficial,
                        parallel = usdParallel,
                        spreadPct = spreadPct,
                        isArabic = isArabic,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (eurOfficial != null && eurParallel != null) {
                    val spreadPct = ((eurParallel - eurOfficial) / eurOfficial * 100.0)
                    LuxSpreadBadge(
                        code = "EUR",
                        official = eurOfficial,
                        parallel = eurParallel,
                        spreadPct = spreadPct,
                        isArabic = isArabic,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LuxSpreadBadge(
    code: String,
    official: Double,
    parallel: Double,
    spreadPct: Double,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LiquidGlassTheme.colors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CyanNeon.copy(alpha = 0.10f))
            .border(0.75.dp, CyanNeon.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = if (isArabic) "فارق $code" else "$code Spread",
                color = colors.textMuted,
                fontSize = 10.sp
            )
            Text(
                text = isolateLtr("+${String.format(Locale.US, "%.0f", parallel - official)} دج"),
                color = colors.textPrimary,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = isolateLtr("+${String.format(Locale.US, "%.0f%%", spreadPct)}"),
            color = CyanNeon,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

/**
 * Stacked Crypto Portfolio Allocation Bar for BinanceWalletScreen.
 */
@Composable
fun LuxCryptoAllocationBar(
    holdings: List<CryptoHoldingEntry>,
    prices: Map<String, CryptoMarketPriceEntry>,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LiquidGlassTheme.colors
    val slices = remember(holdings, prices) {
        val grouped = holdings.groupBy { it.symbol.uppercase() }.map { (sym, items) ->
            val qty = items.sumOf { it.quantity }
            val unitPrice = prices[sym]?.priceUsd ?: if (sym == "USDT" || sym == "USDC") 1.0 else 0.0
            val asset = BinanceCryptoCatalog.findBySymbol(sym)
            Triple(sym, (qty * unitPrice).coerceAtLeast(0.0), Color(asset?.accentHex ?: 0xFFF0B90B))
        }.filter { it.second > 0.0 }.sortedByDescending { it.second }
        val total = grouped.sumOf { it.second }.coerceAtLeast(1e-6)
        grouped.take(5).map { Triple(it.first, (it.second / total).toFloat(), it.third) }
    }

    if (slices.isEmpty()) return

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        cornerRadius = 20.dp,
        backgroundColor = colors.glassCard,
        borderColor = colors.glassBorderSubtle,
        borderWidth = 0.75.dp,
        breathingGlow = false
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = if (isArabic) "توزيع محفظة بينانس" else "Portfolio Allocation",
                color = colors.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(50)),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                slices.forEach { (_, frac, col) ->
                    if (frac > 0.01f) {
                        Box(
                            modifier = Modifier
                                .weight(frac)
                                .fillMaxHeight()
                                .background(col)
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                slices.forEach { (sym, frac, col) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(col))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = isolateLtr("$sym ${(frac * 100).toInt()}%"),
                            color = colors.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

/**
 * ModalBottomSheet for Adding or Editing Vault Keys with live Password Strength Meter & Generator.
 */
@Composable
fun LuxVaultKeyEditorSheet(
    existing: VaultKeyEntry?,
    secureScreenshots: Boolean,
    onDismiss: () -> Unit,
    onSave: (label: String, username: String, secret: String, category: String, note: String, isPinned: Boolean, appPresetId: String) -> Unit
) {
    val strings = AppStrings.current
    val colors = LiquidGlassTheme.colors
    val isArabic = strings is ArabicStrings

    val initialPreset = remember(existing) {
        if (existing != null) VaultAppPresets.resolveForEntry(existing).id else "custom"
    }
    var selectedPresetId by remember(existing) { mutableStateOf(initialPreset) }
    var userExplicitlyPickedPreset by remember(existing) { mutableStateOf(existing != null && initialPreset != "custom") }
    var showAppPickerModal by remember { mutableStateOf(false) }

    var label by remember(existing) { mutableStateOf(existing?.label ?: "") }
    var username by remember(existing) { mutableStateOf(existing?.username ?: "") }
    var secret by remember(existing) { mutableStateOf(existing?.secretValue ?: "") }
    var category by remember(existing) { mutableStateOf(existing?.category ?: "APP") }
    var note by remember(existing) { mutableStateOf(existing?.note ?: "") }
    var isPinned by remember(existing) { mutableStateOf(existing?.isPinned ?: false) }
    var showPassword by remember { mutableStateOf(true) }

    val activePreset = remember(selectedPresetId) { VaultAppPresets.findById(selectedPresetId) }
    val presetAccent = Color(activePreset.primaryColorHex)
    val liveAnalysis = remember(secret, username, label) {
        PasswordStrengthAnalyzer.analyze(password = secret, username = username, label = label, duplicateCount = 1)
    }
    val strengthColor = when (liveAnalysis.level) {
        PasswordStrengthLevel.STRONG, PasswordStrengthLevel.GOOD -> EmeraldNeon
        PasswordStrengthLevel.FAIR -> AmberNeon
        else -> RoseNeon
    }

    if (showAppPickerModal) {
        AppPresetPickerDialog(
            selectedPresetId = selectedPresetId,
            isArabic = isArabic,
            onSelect = { chosen ->
                selectedPresetId = chosen.id
                userExplicitlyPickedPreset = chosen.id != "custom"
                if (chosen.id != "custom" && label.isBlank()) {
                    label = if (isArabic) chosen.nameAr else chosen.nameEn
                }
                if (chosen.id != "custom") category = chosen.defaultCategory
                showAppPickerModal = false
            },
            onDismiss = { showAppPickerModal = false }
        )
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.dialogBackground,
        contentColor = colors.textPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.glassBorder) },
        properties = ModalBottomSheetProperties(
            securePolicy = if (secureScreenshots) SecureFlagPolicy.SecureOn else SecureFlagPolicy.SecureOff
        )
    ) {
        CompositionLocalProvider(
            LocalLayoutDirection provides if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (existing == null) (if (isArabic) "إضافة حساب وكلمة سر" else "Add Account & Password")
                        else (if (isArabic) "تعديل الحساب" else "Edit Account"),
                        color = colors.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = strings.cancel, tint = colors.textSecondary)
                    }
                }

                // App Preset Banner
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(presetAccent.copy(alpha = 0.14f))
                        .border(0.8.dp, presetAccent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .clickable { showAppPickerModal = true }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Apps, contentDescription = null, tint = presetAccent, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isArabic) activePreset.nameAr else activePreset.nameEn,
                            color = colors.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = if (isArabic) "تغيير" else "Choose",
                        color = presetAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                OutlinedTextField(
                    value = label,
                    onValueChange = { txt ->
                        label = txt
                        if (!userExplicitlyPickedPreset) {
                            VaultAppPresets.detectFromLabel(txt)?.let {
                                selectedPresetId = it.id
                                category = it.defaultCategory
                            }
                        }
                    },
                    label = { Text(if (isArabic) "اسم التطبيق / الخدمة" else "Service Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text(if (isArabic) "اسم المستخدم أو البريد" else "Username / Email") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = secret,
                    onValueChange = { secret = it },
                    label = { Text(if (isArabic) "كلمة السر / الرمز" else "Password / PIN") },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        Row {
                            IconButton(
                                onClick = {
                                    secret = PasswordStrengthAnalyzer.generateStrongPassword(14)
                                    showPassword = true
                                },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(Icons.Default.AutoFixHigh, contentDescription = if (isArabic) "توليد" else "Generate", tint = EmeraldNeon)
                            }
                            IconButton(onClick = { showPassword = !showPassword }, modifier = Modifier.size(44.dp)) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null,
                                    tint = colors.textMuted
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (secret.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(strengthColor.copy(alpha = 0.10f))
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Shield, contentDescription = null, tint = strengthColor, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isArabic) "القوة: ${liveAnalysis.score}%" else "Strength: ${liveAnalysis.score}%",
                                    color = strengthColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (liveAnalysis.score / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(50)),
                            color = strengthColor,
                            trackColor = colors.glassSurface
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(if (isArabic) "ملاحظة (اختياري)" else "Note (optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.glassCard)
                        .clickable { isPinned = !isPinned }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PushPin, contentDescription = null, tint = if (isPinned) AmberNeon else colors.textMuted)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isArabic) "تثبيت في الأعلى" else "Pin to top", color = colors.textPrimary, fontSize = 13.sp)
                    }
                    Switch(checked = isPinned, onCheckedChange = { isPinned = it })
                }

                GlassButton(
                    text = strings.save,
                    enabled = label.isNotBlank() && secret.isNotBlank(),
                    containerColor = presetAccent,
                    contentColor = Color.White,
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    onClick = {
                        onSave(label.trim(), username.trim(), secret, category, note.trim(), isPinned, selectedPresetId)
                        onDismiss()
                    }
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

/**
 * ModalBottomSheet for Adding or Editing CCP Account Profiles with live RIP/CCP formatted preview.
 */
@Composable
fun LuxCcpAccountEditorSheet(
    existing: CcpAccountEntry?,
    secureScreenshots: Boolean,
    isAtCapacity: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        firstName: String,
        lastName: String,
        ccpNumber: String,
        ccpKey: String,
        ripNumber: String,
        agencyNote: String,
        contactName: String,
        contactUri: String,
        contactPhone: String,
        isPinned: Boolean,
        appPresetId: String
    ) -> Unit
) {
    val strings = AppStrings.current
    val colors = LiquidGlassTheme.colors
    val isArabic = strings is ArabicStrings

    val initialPreset = remember(existing) {
        if (existing != null) VaultAppPresets.resolveForCcpEntry(existing).id else "algerie_poste"
    }
    var selectedPresetId by remember(existing) { mutableStateOf(initialPreset) }
    var showAppPickerModal by remember { mutableStateOf(false) }

    var firstName by remember(existing) { mutableStateOf(existing?.firstName ?: "") }
    var lastName by remember(existing) { mutableStateOf(existing?.lastName ?: "") }
    var ccpNumber by remember(existing) { mutableStateOf(existing?.ccpNumber ?: "") }
    var ccpKey by remember(existing) { mutableStateOf(existing?.ccpKey ?: "") }
    var ripNumber by remember(existing) { mutableStateOf(existing?.ripFull ?: "") }
    var agencyNote by remember(existing) { mutableStateOf(existing?.agencyNote ?: "") }
    var contactName by remember(existing) { mutableStateOf(existing?.contactName ?: "") }
    var contactUri by remember(existing) { mutableStateOf(existing?.contactUri ?: "") }
    var contactPhone by remember(existing) { mutableStateOf(existing?.contactPhone ?: "") }
    var isPinned by remember(existing) { mutableStateOf(existing?.isPinned ?: false) }

    val activePreset = remember(selectedPresetId) { VaultAppPresets.findById(selectedPresetId) }
    val presetAccent = Color(activePreset.primaryColorHex)

    val contactPicker = rememberContactPickerFlow(secureScreenshots = secureScreenshots) { name, phone, uriStr ->
        contactUri = uriStr
        if (name.isNotBlank()) {
            contactName = name
            val (fn, ln) = HubVaultCodec.splitFullName(name)
            if (firstName.isBlank()) firstName = fn
            if (lastName.isBlank()) lastName = ln
        }
        if (phone.isNotBlank()) contactPhone = phone
    }

    if (showAppPickerModal) {
        AppPresetPickerDialog(
            selectedPresetId = selectedPresetId,
            isArabic = isArabic,
            onSelect = { chosen ->
                selectedPresetId = chosen.id
                showAppPickerModal = false
            },
            onDismiss = { showAppPickerModal = false }
        )
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.dialogBackground,
        contentColor = colors.textPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.glassBorder) },
        properties = ModalBottomSheetProperties(
            securePolicy = if (secureScreenshots) SecureFlagPolicy.SecureOn else SecureFlagPolicy.SecureOff
        )
    ) {
        CompositionLocalProvider(
            LocalLayoutDirection provides if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (existing == null) (if (isArabic) "إضافة حساب بريدي" else "Add CCP Profile")
                        else (if (isArabic) "تعديل الحساب البريدي" else "Edit CCP Profile"),
                        color = colors.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Row {
                        IconButton(onClick = { contactPicker.openPicker() }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Default.ContactPhone, contentDescription = if (isArabic) "ربط جهة اتصال" else "Link Contact", tint = EmeraldNeon)
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Default.Close, contentDescription = strings.cancel, tint = colors.textSecondary)
                        }
                    }
                }

                // Live Formatted CCP & RIP Preview
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(presetAccent.copy(alpha = 0.14f))
                        .border(0.8.dp, presetAccent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                        .clickable { showAppPickerModal = true }
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = listOf(firstName.trim(), lastName.trim()).filter { it.isNotBlank() }.joinToString(" ")
                            .ifBlank { if (isArabic) "الاسم الكامل" else "Full Name" },
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = isolateLtr(
                            if (ccpNumber.isBlank()) "CCP ••••••••  Clé ••"
                            else "CCP $ccpNumber  ${if (ccpKey.isNotBlank()) "Clé $ccpKey" else ""}"
                        ),
                        color = presetAccent,
                        fontSize = 12.5.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    if (ripNumber.isNotBlank()) {
                        Text(
                            text = isolateLtr("RIP ${ripNumber.chunked(4).joinToString(" ")}"),
                            color = EmeraldNeon,
                            fontSize = 11.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = firstName,
                        onValueChange = { firstName = it },
                        label = { Text(if (isArabic) "الاسم" else "First Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = lastName,
                        onValueChange = { lastName = it },
                        label = { Text(if (isArabic) "اللقب" else "Last Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ccpNumber,
                        onValueChange = { ccpNumber = it.filter { ch -> ch.isDigit() }.take(10) },
                        label = { Text(if (isArabic) "رقم الحساب CCP" else "CCP Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1.7f)
                    )
                    OutlinedTextField(
                        value = ccpKey,
                        onValueChange = { ccpKey = it.filter { ch -> ch.isDigit() }.take(2) },
                        label = { Text(if (isArabic) "المفتاح" else "Clé") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(0.8f)
                    )
                }

                OutlinedTextField(
                    value = ripNumber,
                    onValueChange = { ripNumber = it.filter { ch -> ch.isDigit() }.take(20) },
                    label = { Text(if (isArabic) "رقم الهوية البريدية RIP (20 رقماً)" else "RIP (20 digits)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = agencyNote,
                    onValueChange = { agencyNote = it },
                    label = { Text(if (isArabic) "ملاحظة (اختياري)" else "Note (optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                val canSave = (firstName.isNotBlank() || lastName.isNotBlank()) &&
                    (ccpNumber.isNotBlank() || ripNumber.isNotBlank()) && !isAtCapacity

                GlassButton(
                    text = strings.save,
                    enabled = canSave,
                    containerColor = presetAccent,
                    contentColor = Color(0xFF04202C),
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    onClick = {
                        onSave(
                            firstName, lastName, ccpNumber, ccpKey, ripNumber,
                            agencyNote, contactName, contactUri, contactPhone,
                            isPinned, selectedPresetId
                        )
                        onDismiss()
                    }
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

/**
 * ModalBottomSheet for Adding or Editing Crypto Holdings with Set vs Add More mode.
 */
@Composable
fun LuxCryptoEditorSheet(
    existing: CryptoHoldingEntry?,
    existingHoldings: List<CryptoHoldingEntry>,
    prices: Map<String, CryptoMarketPriceEntry>,
    secureScreenshots: Boolean,
    initialSymbol: String = BinanceCryptoCatalog.majorAssets.first().symbol,
    onDismiss: () -> Unit,
    onSave: (symbol: String, quantity: Double, note: String) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val strings = AppStrings.current
    val colors = LiquidGlassTheme.colors
    val isArabic = strings is ArabicStrings
    val binanceGold = Color(0xFFF0B90B)
    val isEditing = existing != null

    var selectedSymbol by remember(existing?.id, initialSymbol) {
        mutableStateOf(existing?.symbol ?: initialSymbol.uppercase(Locale.US))
    }
    val initialQuantity = existing?.quantity ?: 0.0
    var isAddMoreMode by remember(existing?.id) { mutableStateOf(false) }
    var quantityText by remember(existing?.id) {
        mutableStateOf(existing?.let { luxFormatCryptoQtyInput(it.quantity) } ?: "")
    }
    var addMoreText by remember(existing?.id) { mutableStateOf("") }
    var noteText by remember(existing?.id) { mutableStateOf(existing?.note ?: "") }

    val selectedAsset = remember(selectedSymbol) {
        BinanceCryptoCatalog.findBySymbol(selectedSymbol) ?: BinanceCryptoCatalog.majorAssets.first()
    }
    val unitPrice = prices[selectedAsset.symbol]?.priceUsd ?: if (selectedAsset.isStablecoin) 1.0 else 0.0

    val parsedQty = quantityText.replace(',', '.').trim().toDoubleOrNull()
    val parsedAddMore = addMoreText.replace(',', '.').trim().toDoubleOrNull()
    val effectiveQty = if (isEditing && isAddMoreMode) {
        if (parsedAddMore != null && parsedAddMore > 0.0) initialQuantity + parsedAddMore else null
    } else parsedQty
    val canSave = effectiveQty != null && effectiveQty > 0.0 && !effectiveQty.isNaN() && !effectiveQty.isInfinite()

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.dialogBackground,
        contentColor = colors.textPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.glassBorder) },
        properties = ModalBottomSheetProperties(
            securePolicy = if (secureScreenshots) SecureFlagPolicy.SecureOn else SecureFlagPolicy.SecureOff
        )
    ) {
        CompositionLocalProvider(
            LocalLayoutDirection provides if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEditing) (if (isArabic) "تعديل رصيد العملة" else "Edit Crypto Holding")
                        else (if (isArabic) "إضافة عملة رقمية" else "Add Cryptocurrency"),
                        color = colors.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f)
                    )
                    if (onDelete != null) {
                        IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = if (isArabic) "حذف" else "Delete", tint = RoseNeon)
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = strings.cancel, tint = colors.textSecondary)
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(BinanceCryptoCatalog.majorAssets, key = { it.symbol }) { asset ->
                        val isSel = asset.symbol == selectedAsset.symbol
                        val accent = Color(asset.accentHex)
                        Row(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSel) accent.copy(alpha = 0.22f) else colors.glassCard)
                                .border(if (isSel) 1.4.dp else 0.75.dp, if (isSel) accent else colors.glassBorderSubtle, RoundedCornerShape(12.dp))
                                .clickable { selectedSymbol = asset.symbol }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(accent))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isArabic) asset.nameAr else asset.symbol,
                                color = colors.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.Medium
                            )
                        }
                    }
                }

                if (isEditing) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassPill(
                            text = if (isArabic) "تحديد الإجمالي" else "Set Exact",
                            isSelected = !isAddMoreMode,
                            onClick = { isAddMoreMode = false }
                        )
                        GlassPill(
                            text = if (isArabic) "إضافة المزيد (+)" else "Add More (+)",
                            isSelected = isAddMoreMode,
                            onClick = { isAddMoreMode = true }
                        )
                    }
                }

                OutlinedTextField(
                    value = if (isEditing && isAddMoreMode) addMoreText else quantityText,
                    onValueChange = { raw ->
                        val filtered = raw.filter { it.isDigit() || it == '.' || it == ',' }.take(18)
                        if (isEditing && isAddMoreMode) addMoreText = filtered else quantityText = filtered
                    },
                    label = {
                        Text(
                            if (isEditing && isAddMoreMode) {
                                if (isArabic) "الكمية المراد إضافتها (${selectedAsset.symbol})" else "Add (${selectedAsset.symbol})"
                            } else {
                                if (isArabic) "الكمية (${selectedAsset.symbol})" else "Quantity (${selectedAsset.symbol})"
                            }
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (effectiveQty != null && unitPrice > 0.0) {
                    Text(
                        text = if (isArabic) {
                            "القيمة التقريبية: ${isolateLtr(luxFormatUsd(effectiveQty * unitPrice))}"
                        } else {
                            "Approx. Value: ${luxFormatUsd(effectiveQty * unitPrice)}"
                        },
                        color = EmeraldNeon,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text(if (isArabic) "ملاحظة / اسم المحفظة" else "Wallet / Note (optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                GlassButton(
                    text = if (isEditing && isAddMoreMode) {
                        if (isArabic) "إضافة للرصيد" else "Add to Holding"
                    } else strings.save,
                    enabled = canSave,
                    containerColor = binanceGold,
                    contentColor = Color(0xFF0B0E14),
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val qty = effectiveQty ?: return@GlassButton
                        onSave(selectedAsset.symbol, qty, noteText.trim())
                        onDismiss()
                    }
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

/**
 * ModalBottomSheet for Converting a Crypto Holding to USDT/USDC at live spot rate.
 */
@Composable
fun LuxConvertCryptoSheet(
    holding: CryptoHoldingEntry,
    prices: Map<String, CryptoMarketPriceEntry>,
    isRefreshingPrices: Boolean,
    secureScreenshots: Boolean,
    onRefreshLivePrice: () -> Unit,
    onDismiss: () -> Unit,
    onConfirmConvert: (convertQuantity: Double, targetSymbol: String) -> Unit
) {
    val strings = AppStrings.current
    val colors = LiquidGlassTheme.colors
    val isArabic = strings is ArabicStrings
    val binanceGold = Color(0xFFF0B90B)

    val asset = remember(holding.symbol) {
        BinanceCryptoCatalog.findBySymbol(holding.symbol)
            ?: BinanceCryptoCatalog.majorAssets.first()
    }
    val availableTargets = remember(asset.symbol) {
        if (asset.symbol == "USDT") listOf("USDC") else listOf("USDT", "USDC")
    }
    var targetSymbol by remember(holding.id, asset.symbol) { mutableStateOf(availableTargets.first()) }
    var convertAmountText by remember(holding.id, holding.quantity) {
        mutableStateOf(luxFormatCryptoQtyInput(holding.quantity))
    }

    val marketEntry = prices[asset.symbol]
    val unitPrice = marketEntry?.priceUsd ?: if (asset.isStablecoin) 1.0 else 0.0
    val targetUnitPrice = (prices[targetSymbol]?.priceUsd ?: 1.0).coerceAtLeast(0.01)

    val parsedQty = convertAmountText.replace(',', '.').trim().toDoubleOrNull()
    val tol = maxOf(1e-8, holding.quantity * 1e-6)
    val isValid = parsedQty != null && parsedQty > 0.0 && parsedQty <= holding.quantity + tol
    val clampedQty = if (isValid) parsedQty!!.coerceAtMost(holding.quantity) else 0.0
    val sliderFraction = if (holding.quantity > 0.0) (clampedQty / holding.quantity).toFloat().coerceIn(0f, 1f) else 0f
    val received = (clampedQty * unitPrice) / targetUnitPrice

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.dialogBackground,
        contentColor = colors.textPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.glassBorder) },
        properties = ModalBottomSheetProperties(
            securePolicy = if (secureScreenshots) SecureFlagPolicy.SecureOn else SecureFlagPolicy.SecureOff
        )
    ) {
        CompositionLocalProvider(
            LocalLayoutDirection provides if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) "تحويل ${asset.nameAr} إلى $targetSymbol" else "Convert ${asset.symbol} to $targetSymbol",
                        color = colors.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onRefreshLivePrice, modifier = Modifier.size(48.dp)) {
                        if (isRefreshingPrices) {
                            CircularProgressIndicator(color = EmeraldNeon, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = EmeraldNeon)
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = strings.cancel, tint = colors.textSecondary)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isArabic) "السعر اللحظي" else "Live Spot",
                        color = colors.textSecondary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = isolateLtr("1 ${asset.symbol} = ${luxFormatUnitPrice(unitPrice)}"),
                        color = binanceGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                OutlinedTextField(
                    value = convertAmountText,
                    onValueChange = { raw ->
                        convertAmountText = raw.filter { it.isDigit() || it == '.' || it == ',' }.take(18)
                    },
                    label = { Text(if (isArabic) "الكمية المراد تحويلها" else "Amount to Convert") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Slider(
                    value = sliderFraction,
                    onValueChange = { frac ->
                        val t = if (frac >= 0.995f) holding.quantity else holding.quantity * frac.toDouble()
                        convertAmountText = if (t <= 0.0) "" else luxFormatCryptoQtyInput(t)
                    },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(thumbColor = EmeraldNeon, activeTrackColor = EmeraldNeon)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0.25, 0.50, 0.75, 1.0).forEach { pct ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(EmeraldNeon.copy(alpha = 0.14f))
                                .clickable {
                                    val q = if (pct >= 1.0) holding.quantity else holding.quantity * pct
                                    convertAmountText = luxFormatCryptoQtyInput(q)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${(pct * 100).toInt()}%",
                                color = EmeraldNeon,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (availableTargets.size > 1) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        availableTargets.forEach { sym ->
                            GlassPill(
                                text = if (isArabic) "إلى $sym" else "To $sym",
                                isSelected = targetSymbol == sym,
                                onClick = { targetSymbol = sym }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(EmeraldNeon.copy(alpha = 0.12f))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) "ستحصل على ($targetSymbol)" else "You Receive ($targetSymbol)",
                        color = colors.textSecondary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = if (unitPrice > 0.0) isolateLtr("+${luxFormatCryptoQty(received)} $targetSymbol") else "---",
                        color = EmeraldNeon,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                GlassButton(
                    text = if (isArabic) "تأكيد التحويل" else "Confirm Convert",
                    enabled = isValid && unitPrice > 0.0,
                    containerColor = EmeraldNeon,
                    contentColor = Color.White,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        onConfirmConvert(clampedQty, targetSymbol)
                        onDismiss()
                    }
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}
