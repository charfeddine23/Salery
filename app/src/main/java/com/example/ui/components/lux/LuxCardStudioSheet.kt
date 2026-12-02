@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.ui.components.lux

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.SecureFlagPolicy
import com.example.data.AlgerianBankCardCatalog
import com.example.security.ClipboardSecurityHelper
import com.example.ui.components.CardNumberVisualTransformation
import com.example.ui.components.ExpiryDateVisualTransformation
import com.example.ui.components.GlassButton
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.ArabicStrings
import com.example.ui.i18n.formatDzd
import com.example.ui.i18n.isolateLtr
import com.example.ui.theme.AmberNeon
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.EmeraldNeon
import com.example.ui.i18n.LocalStealthMode
import com.example.ui.theme.LiquidGlassTheme
import com.example.ui.theme.LocalScreenshotProtection
import com.example.ui.theme.RoseNeon

private fun formatPanGrouped(digits: String, fallback: String): String {
    val clean = digits.filter { it.isDigit() }
    if (clean.isEmpty()) return fallback
    return clean.chunked(4).joinToString(" ")
}

private fun formatExpiryText(digits: String, fallback: String): String {
    val clean = digits.filter { it.isDigit() }.take(4)
    return when {
        clean.length == 4 -> "${clean.substring(0, 2)}/${clean.substring(2, 4)}"
        clean.isNotEmpty() -> clean
        else -> fallback.ifBlank { "MM/YY" }
    }
}

/**
 * Interactive 3D Flippable Card Wrapper for CardsHubScreen in Lux mode:
 * - Renders `frontContent` on 0°..90°
 * - Flips smoothly (rotationY = 180°) to a realistic Card Back Face with magnetic stripe,
 *   signature box, CVC & Expiry (biometric/stealth gated), and 1-tap Copy chips.
 * - Includes an explicit 3-button Action Dock (Open • Flip 3D • Edit) + optional BaridiMob SMS pill.
 */
@Composable
fun LuxFlippableCardWrapper(
    cardId: String,
    cardNumber: String,
    expiryDate: String,
    cvcCode: String,
    holderName: String,
    accentColor: Color,
    gradientColors: List<Color>,
    openActionLabel: String,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onRequestBiometricReveal: (onGranted: () -> Unit) -> Unit,
    latestSmsBalance: Double? = null,
    pendingSmsCount: Int = 0,
    onOpenBaridiMobSync: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    frontContent: @Composable () -> Unit
) {
    val colors = LiquidGlassTheme.colors
    val strings = AppStrings.current
    val isArabic = strings is ArabicStrings
    val isStealth = LocalStealthMode.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current.density

    var isFlipped by remember(cardId) { mutableStateOf(false) }
    var isBackCvcRevealed by remember(cardId) { mutableStateOf(false) }
    var copiedBadge by remember { mutableStateOf<String?>(null) }

    val rotationY by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "lux_card_flip_$cardId"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    this.rotationY = rotationY
                    cameraDistance = 12f * density
                }
        ) {
            if (rotationY <= 90f) {
                frontContent()
            } else {
                // Card Back Face
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(214.dp)
                        .graphicsLayer { this.rotationY = 180f }
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                if (gradientColors.size >= 2) gradientColors else listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                            )
                        )
                        .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Spacer(modifier = Modifier.height(14.dp))
                            // Magnetic Stripe
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(38.dp)
                                    .background(Color(0xFF080A0F))
                            )

                            // Signature Strip + CVC Box
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(34.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFE2E8F0).copy(alpha = 0.88f))
                                        .padding(horizontal = 10.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = holderName.ifBlank { "CARDHOLDER" },
                                        color = Color(0xFF1E293B),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.94f))
                                        .clickable {
                                            if (!isBackCvcRevealed) {
                                                onRequestBiometricReveal { isBackCvcRevealed = true }
                                            } else {
                                                isBackCvcRevealed = false
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = when {
                                            isStealth || !isBackCvcRevealed -> "•••"
                                            cvcCode.isBlank() -> "---"
                                            else -> cvcCode
                                        },
                                        color = Color(0xFF0F172A),
                                        fontSize = 13.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = if (isBackCvcRevealed) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (isArabic) "إظهار/إخفاء CVC" else "Reveal CVC",
                                        tint = Color(0xFF334155),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }

                            // Bottom 1-Tap Copy Row (PAN, EXP, CVC)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val panDigits = cardNumber.filter { it.isDigit() }
                                LuxCardCopyChip(
                                    label = if (copiedBadge == "PAN") "✓ PAN" else if (isArabic) "نسخ الرقم" else "Copy PAN",
                                    enabled = panDigits.isNotEmpty(),
                                    accent = accentColor,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        onRequestBiometricReveal {
                                            ClipboardSecurityHelper.copySensitiveText(
                                                context = context,
                                                label = "card_pan",
                                                text = panDigits
                                            )
                                            copiedBadge = "PAN"
                                            Toast.makeText(
                                                context,
                                                if (isArabic) "تم نسخ رقم البطاقة بأمان" else "Card number copied securely",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                )
                                LuxCardCopyChip(
                                    label = if (copiedBadge == "EXP") "✓ EXP" else formatExpiryText(expiryDate, "EXP"),
                                    enabled = expiryDate.isNotBlank(),
                                    accent = accentColor,
                                    modifier = Modifier.weight(0.85f),
                                    onClick = {
                                        ClipboardSecurityHelper.copySensitiveText(
                                            context = context,
                                            label = "card_expiry",
                                            text = expiryDate
                                        )
                                        copiedBadge = "EXP"
                                        Toast.makeText(
                                            context,
                                            if (isArabic) "تم نسخ الصلاحية" else "Expiry copied",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                )
                                LuxCardCopyChip(
                                    label = if (copiedBadge == "CVC") "✓ CVC" else "CVC",
                                    enabled = cvcCode.isNotBlank(),
                                    accent = accentColor,
                                    modifier = Modifier.weight(0.75f),
                                    onClick = {
                                        onRequestBiometricReveal {
                                            ClipboardSecurityHelper.copySensitiveText(
                                                context = context,
                                                label = "card_cvc",
                                                text = cvcCode
                                            )
                                            copiedBadge = "CVC"
                                            Toast.makeText(
                                                context,
                                                if (isArabic) "تم نسخ CVC بأمان" else "CVC copied securely",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Optional BaridiMob Live Telemetry Strip
        if (latestSmsBalance != null || pendingSmsCount > 0) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(AmberNeon.copy(alpha = 0.12f))
                    .border(0.75.dp, AmberNeon.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .then(
                        if (onOpenBaridiMobSync != null) Modifier.clickable(onClick = onOpenBaridiMobSync) else Modifier
                    )
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Sms, contentDescription = null, tint = AmberNeon, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = buildString {
                            if (latestSmsBalance != null) {
                                append(if (isArabic) "آخر رصيد SMS: " else "Last SMS: ")
                                append(if (isStealth) "••••" else isolateLtr(formatDzd(latestSmsBalance, strings.currencyCode)))
                            }
                            if (pendingSmsCount > 0) {
                                if (isNotEmpty()) append(" • ")
                                append(if (isArabic) "$pendingSmsCount بانتظار التأكيد" else "$pendingSmsCount pending")
                            }
                        },
                        color = colors.textPrimary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Explicit Quick Action Dock below Card (replaces hidden long-press discovery)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LuxDockActionChip(
                icon = Icons.AutoMirrored.Filled.OpenInNew,
                label = openActionLabel,
                accent = accentColor,
                modifier = Modifier
                    .weight(1.2f)
                    .testTag("lux_card_open_$cardId"),
                onClick = onOpen
            )
            LuxDockActionChip(
                icon = Icons.Default.FlipCameraAndroid,
                label = if (isFlipped) (if (isArabic) "الوجه" else "Front") else (if (isArabic) "قلب 3D" else "Flip 3D"),
                accent = CyanNeon,
                modifier = Modifier
                    .weight(1f)
                    .testTag("lux_card_flip_$cardId"),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    isFlipped = !isFlipped
                    if (!isFlipped) isBackCvcRevealed = false
                }
            )
            LuxDockActionChip(
                icon = Icons.Default.Edit,
                label = if (isArabic) "تعديل" else "Edit",
                accent = EmeraldNeon,
                modifier = Modifier
                    .weight(0.95f)
                    .testTag("lux_card_edit_$cardId"),
                onClick = onEdit
            )
        }
    }
}

@Composable
private fun LuxCardCopyChip(
    label: String,
    enabled: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black.copy(alpha = 0.42f))
            .border(0.75.dp, accent.copy(alpha = if (enabled) 0.55f else 0.2f), RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.ContentCopy,
            contentDescription = label,
            tint = if (enabled) Color.White else Color.White.copy(alpha = 0.35f),
            modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            color = if (enabled) Color.White else Color.White.copy(alpha = 0.4f),
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun LuxDockActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = LiquidGlassTheme.colors
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(colors.glassCard)
            .border(0.75.dp, accent.copy(alpha = 0.32f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = accent,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            color = colors.textPrimary,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Interactive Card Studio ModalBottomSheet for Edahabia & Algerian Bank Cards.
 * Auto-flips preview card to the Back Face when editing Expiry/CVC and supports Smart Clipboard Paste.
 */
@Composable
fun LuxClassicCardStudioSheet(
    currentBankStyle: String = "EDAHABIA",
    currentHolderName: String,
    currentCardNumber: String,
    currentExpiry: String,
    currentCvc: String,
    secureScreenshots: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (holderName: String, cardNumber: String, expiryDate: String, cvc: String, bankStyle: String) -> Unit
) {
    val strings = AppStrings.current
    val colors = LiquidGlassTheme.colors
    val isArabic = strings is ArabicStrings
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    var selectedBankStyle by remember { mutableStateOf(AlgerianBankCardCatalog.findById(currentBankStyle).id) }
    val bankSpec = remember(selectedBankStyle) { AlgerianBankCardCatalog.findById(selectedBankStyle) }
    var holderName by remember { mutableStateOf(currentHolderName) }
    var cardNumberDigits by remember { mutableStateOf(currentCardNumber.filter { it.isDigit() }.take(16)) }
    var expiryDigits by remember { mutableStateOf(currentExpiry.filter { it.isDigit() }.take(4)) }
    var cvcDigits by remember { mutableStateOf(currentCvc.filter { it.isDigit() }.take(4)) }
    var activeTab by remember { mutableIntStateOf(0) } // 0: Design, 1: Number & Holder, 2: CVC & Expiry
    var previewBack by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            holderName = ""
            cardNumberDigits = ""
            expiryDigits = ""
            cvcDigits = ""
        }
    }

    val isNameValid = holderName.trim().isNotEmpty()
    val isCardNumberValid = cardNumberDigits.isEmpty() || cardNumberDigits.length == 16
    val expiryMonth = expiryDigits.take(2).toIntOrNull() ?: 0
    val isExpiryValid = expiryDigits.length == 4 && expiryMonth in 1..12
    val isCvcValid = cvcDigits.isEmpty() || cvcDigits.length in 3..4
    val canSave = isNameValid && isCardNumberValid && isExpiryValid && isCvcValid

    val effectiveSecure = secureScreenshots || LocalScreenshotProtection.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun smartPasteFromClipboard() {
        val raw = clipboard.getText()?.text ?: return
        val match16 = Regex("""(?:\d[\s-]?){16}""").find(raw)
        if (match16 != null) {
            cardNumberDigits = match16.value.filter { it.isDigit() }.take(16)
        }
        val expMatch = Regex("""\b(0[1-9]|1[0-2])\s*[/\-]\s*(\d{2})\b""").find(raw)
        if (expMatch != null) {
            expiryDigits = expMatch.groupValues[1] + expMatch.groupValues[2]
        }
        val cvcMatch = Regex("""(?:cvc|cvv)\D*(\d{3,4})""", RegexOption.IGNORE_CASE).find(raw)
        if (cvcMatch != null) {
            cvcDigits = cvcMatch.groupValues[1]
        }
        Toast.makeText(
            context,
            if (isArabic) "تم تحليل النص الملصوق" else "Clipboard scanned",
            Toast.LENGTH_SHORT
        ).show()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.dialogBackground,
        contentColor = colors.textPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.glassBorder) },
        properties = ModalBottomSheetProperties(
            securePolicy = if (effectiveSecure) SecureFlagPolicy.SecureOn else SecureFlagPolicy.SecureOff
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
                    .padding(horizontal = 20.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.editCardTitle,
                        color = colors.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { smartPasteFromClipboard() }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Default.ContentPaste, contentDescription = if (isArabic) "لصق ذكي" else "Smart Paste", tint = CyanNeon)
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Default.Close, contentDescription = strings.cancel, tint = colors.textSecondary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Pinned Live 3D Studio Preview
                LuxStudioCardPreview(
                    title = if (isArabic) bankSpec.nameAr else bankSpec.nameEn,
                    badge = bankSpec.shortCode,
                    holderName = holderName,
                    cardNumberDigits = cardNumberDigits,
                    expiryDigits = expiryDigits,
                    cvcDigits = cvcDigits,
                    accent = Color(bankSpec.accentHex),
                    gradientColors = bankSpec.gradientHexes.map { Color(it) },
                    showBackFace = previewBack || activeTab == 2,
                    onToggleFlip = { previewBack = !previewBack }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Stepped Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        0 to (if (isArabic) "التصميم" else "Design"),
                        1 to (if (isArabic) "البيانات" else "Details"),
                        2 to (if (isArabic) "الأمان CVC" else "CVC")
                    ).forEach { (idx, label) ->
                        val sel = activeTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (sel) Color(bankSpec.accentHex).copy(alpha = 0.22f) else colors.glassCard)
                                .border(
                                    0.8.dp,
                                    if (sel) Color(bankSpec.accentHex) else colors.glassBorderSubtle,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    activeTab = idx
                                    previewBack = idx == 2
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (sel) colors.textPrimary else colors.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (sel) FontWeight.ExtraBold else FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                when (activeTab) {
                    0 -> {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(AlgerianBankCardCatalog.all, key = { it.id }) { bank ->
                                val sel = bank.id == bankSpec.id
                                val accent = Color(bank.accentHex)
                                Row(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (sel) Color(bank.gradientHexes.first()).copy(alpha = 0.28f) else colors.glassCard)
                                        .border(if (sel) 1.4.dp else 0.75.dp, if (sel) accent else colors.glassBorderSubtle, RoundedCornerShape(12.dp))
                                        .clickable { selectedBankStyle = bank.id }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(accent))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isArabic) bank.nameAr else bank.shortCode,
                                        color = colors.textPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                    1 -> {
                        OutlinedTextField(
                            value = holderName,
                            onValueChange = { if (it.length <= 32) holderName = it },
                            label = { Text(strings.cardHolderNameLabel) },
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                            singleLine = true,
                            isError = !isNameValid,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().onFocusChanged { if (it.isFocused) previewBack = false }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = cardNumberDigits,
                            onValueChange = { cardNumberDigits = it.filter { ch -> ch.isDigit() }.take(16) },
                            label = { Text("${strings.cardNumberLabel} (${cardNumberDigits.length}/16)") },
                            visualTransformation = CardNumberVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            isError = !isCardNumberValid,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().onFocusChanged { if (it.isFocused) previewBack = false }
                        )
                    }
                    else -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = expiryDigits,
                                onValueChange = { expiryDigits = it.filter { ch -> ch.isDigit() }.take(4) },
                                label = { Text(strings.cardExpiryLabel) },
                                placeholder = { Text("11/29") },
                                visualTransformation = ExpiryDateVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                isError = !isExpiryValid,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).onFocusChanged { if (it.isFocused) previewBack = true }
                            )
                            OutlinedTextField(
                                value = cvcDigits,
                                onValueChange = { cvcDigits = it.filter { ch -> ch.isDigit() }.take(4) },
                                label = { Text(strings.cardCvcLabel) },
                                placeholder = { Text("842") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                isError = !isCvcValid,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).onFocusChanged { if (it.isFocused) previewBack = true }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                GlassButton(
                    text = strings.save,
                    enabled = canSave,
                    containerColor = colors.primaryNeon,
                    contentColor = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lux_classic_card_save"),
                    onClick = {
                        val formattedExp = "${expiryDigits.substring(0, 2)}/${expiryDigits.substring(2, 4)}"
                        onSave(holderName.trim(), cardNumberDigits, formattedExp, cvcDigits, bankSpec.id)
                        onDismiss()
                    }
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

/**
 * Interactive Card Studio ModalBottomSheet for International Visa/Virtual Cards (RedotPay/Bybit/Binance/Default).
 */
@Composable
fun LuxVisaCardStudioSheet(
    currentProvider: String,
    currentHolderName: String,
    currentCardNumber: String,
    currentExpiry: String,
    currentCvc: String,
    secureScreenshots: Boolean = true,
    isThirdCard: Boolean = false,
    onDeleteThirdCard: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    onSave: (provider: String, holderName: String, cardNumber: String, expiryDate: String, cvc: String) -> Unit
) {
    val strings = AppStrings.current
    val colors = LiquidGlassTheme.colors
    val isArabic = strings is ArabicStrings
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    var selectedProvider by remember {
        mutableStateOf(
            when (currentProvider.uppercase()) {
                "REDOTPAY", "BYBIT", "BINANCE" -> currentProvider.uppercase()
                else -> "DEFAULT"
            }
        )
    }
    var holderName by remember { mutableStateOf(currentHolderName) }
    var cardNumberDigits by remember { mutableStateOf(currentCardNumber.filter { it.isDigit() }.take(16)) }
    var expiryDigits by remember { mutableStateOf(currentExpiry.filter { it.isDigit() }.take(4)) }
    var cvcDigits by remember { mutableStateOf(currentCvc.filter { it.isDigit() }.take(4)) }
    var activeTab by remember { mutableIntStateOf(0) }
    var previewBack by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            holderName = ""
            cardNumberDigits = ""
            expiryDigits = ""
            cvcDigits = ""
        }
    }

    val isNameValid = holderName.trim().isNotEmpty()
    val isCardNumberValid = cardNumberDigits.isEmpty() || cardNumberDigits.length == 16
    val expiryMonth = expiryDigits.take(2).toIntOrNull() ?: 0
    val isExpiryValid = expiryDigits.isEmpty() || (expiryDigits.length == 4 && expiryMonth in 1..12)
    val isCvcValid = cvcDigits.isEmpty() || cvcDigits.length in 3..4
    val canSave = isNameValid && isCardNumberValid && isExpiryValid && isCvcValid

    val accent = when (selectedProvider) {
        "REDOTPAY" -> Color(0xFFE11D48)
        "BYBIT" -> Color(0xFFF7A600)
        "BINANCE" -> Color(0xFFF0B90B)
        else -> CyanNeon
    }
    val gradientColors = when (selectedProvider) {
        "REDOTPAY" -> listOf(Color(0xFFE11D48), Color(0xFF881337), Color(0xFF2B0613))
        "BYBIT" -> listOf(Color(0xFF0B0E14), Color(0xFF1F2735))
        "BINANCE" -> listOf(Color(0xFF0B0E11), Color(0xFF1E2329))
        else -> listOf(Color(0xFF0F172A), Color(0xFF1D4ED8))
    }

    fun smartPaste() {
        val raw = clipboard.getText()?.text ?: return
        Regex("""(?:\d[\s-]?){16}""").find(raw)?.let {
            cardNumberDigits = it.value.filter { ch -> ch.isDigit() }.take(16)
        }
        Regex("""\b(0[1-9]|1[0-2])\s*[/\-]\s*(\d{2})\b""").find(raw)?.let {
            expiryDigits = it.groupValues[1] + it.groupValues[2]
        }
        Regex("""(?:cvc|cvv)\D*(\d{3,4})""", RegexOption.IGNORE_CASE).find(raw)?.let {
            cvcDigits = it.groupValues[1]
        }
        Toast.makeText(context, if (isArabic) "تم تحليل النص" else "Clipboard scanned", Toast.LENGTH_SHORT).show()
    }

    val effectiveSecure = secureScreenshots || LocalScreenshotProtection.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.dialogBackground,
        contentColor = colors.textPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.glassBorder) },
        properties = ModalBottomSheetProperties(
            securePolicy = if (effectiveSecure) SecureFlagPolicy.SecureOn else SecureFlagPolicy.SecureOff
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
                    .padding(horizontal = 20.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isThirdCard) {
                            if (isArabic) "إعداد البطاقة الثالثة" else "Configure Third Card"
                        } else {
                            if (isArabic) "إعداد البطاقة الدولية" else "Configure Visa Card"
                        },
                        color = colors.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { smartPaste() }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.ContentPaste, contentDescription = if (isArabic) "لصق ذكي" else "Smart Paste", tint = CyanNeon)
                    }
                    if (isThirdCard && onDeleteThirdCard != null) {
                        IconButton(
                            onClick = {
                                onDeleteThirdCard()
                                onDismiss()
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = if (isArabic) "حذف" else "Delete", tint = RoseNeon)
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = strings.cancel, tint = colors.textSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LuxStudioCardPreview(
                    title = selectedProvider,
                    badge = "VISA",
                    holderName = holderName,
                    cardNumberDigits = cardNumberDigits,
                    expiryDigits = expiryDigits,
                    cvcDigits = cvcDigits,
                    accent = accent,
                    gradientColors = gradientColors,
                    showBackFace = previewBack || activeTab == 2,
                    onToggleFlip = { previewBack = !previewBack }
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        0 to (if (isArabic) "المزود" else "Provider"),
                        1 to (if (isArabic) "البيانات" else "Details"),
                        2 to (if (isArabic) "الأمان CVC" else "CVC")
                    ).forEach { (idx, label) ->
                        val sel = activeTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (sel) accent.copy(alpha = 0.22f) else colors.glassCard)
                                .border(0.8.dp, if (sel) accent else colors.glassBorderSubtle, RoundedCornerShape(12.dp))
                                .clickable {
                                    activeTab = idx
                                    previewBack = idx == 2
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (sel) colors.textPrimary else colors.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (sel) FontWeight.ExtraBold else FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                when (activeTab) {
                    0 -> {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(
                                listOf(
                                    "REDOTPAY" to Color(0xFFE11D48),
                                    "BYBIT" to Color(0xFFF7A600),
                                    "BINANCE" to Color(0xFFF0B90B),
                                    "DEFAULT" to CyanNeon
                                )
                            ) { (prov, col) ->
                                val sel = selectedProvider == prov
                                Row(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (sel) col.copy(alpha = 0.22f) else colors.glassCard)
                                        .border(if (sel) 1.4.dp else 0.75.dp, if (sel) col else colors.glassBorderSubtle, RoundedCornerShape(12.dp))
                                        .clickable { selectedProvider = prov }
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(col))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = prov, color = colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    1 -> {
                        OutlinedTextField(
                            value = holderName,
                            onValueChange = { holderName = it.take(32) },
                            label = { Text(strings.cardHolderNameLabel) },
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                            singleLine = true,
                            isError = !isNameValid,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().onFocusChanged { if (it.isFocused) previewBack = false }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = cardNumberDigits,
                            onValueChange = { cardNumberDigits = it.filter { ch -> ch.isDigit() }.take(16) },
                            label = { Text("${strings.cardNumberLabel} (${cardNumberDigits.length}/16)") },
                            visualTransformation = CardNumberVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            isError = !isCardNumberValid,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().onFocusChanged { if (it.isFocused) previewBack = false }
                        )
                    }
                    else -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = expiryDigits,
                                onValueChange = { expiryDigits = it.filter { ch -> ch.isDigit() }.take(4) },
                                label = { Text(strings.cardExpiryLabel) },
                                placeholder = { Text("08/28") },
                                visualTransformation = ExpiryDateVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                isError = !isExpiryValid,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).onFocusChanged { if (it.isFocused) previewBack = true }
                            )
                            OutlinedTextField(
                                value = cvcDigits,
                                onValueChange = { cvcDigits = it.filter { ch -> ch.isDigit() }.take(4) },
                                label = { Text(strings.cardCvcLabel) },
                                placeholder = { Text("•••") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                isError = !isCvcValid,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).onFocusChanged { if (it.isFocused) previewBack = true }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                GlassButton(
                    text = strings.save,
                    enabled = canSave,
                    containerColor = accent,
                    contentColor = if (selectedProvider == "REDOTPAY") Color.White else Color(0xFF0B0E14),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lux_visa_card_save"),
                    onClick = {
                        val formattedExpiry = if (expiryDigits.length == 4) {
                            "${expiryDigits.substring(0, 2)}/${expiryDigits.substring(2, 4)}"
                        } else {
                            currentExpiry.ifBlank { "08/28" }
                        }
                        onSave(
                            selectedProvider,
                            holderName.trim().ifBlank { "CARDHOLDER" }.uppercase(),
                            cardNumberDigits,
                            formattedExpiry,
                            cvcDigits
                        )
                        onDismiss()
                    }
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun LuxStudioCardPreview(
    title: String,
    badge: String,
    holderName: String,
    cardNumberDigits: String,
    expiryDigits: String,
    cvcDigits: String,
    accent: Color,
    gradientColors: List<Color>,
    showBackFace: Boolean,
    onToggleFlip: () -> Unit
) {
    val density = LocalDensity.current.density
    val rot by animateFloatAsState(
        targetValue = if (showBackFace) 180f else 0f,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "studio_preview_flip"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(144.dp)
            .graphicsLayer {
                rotationY = rot
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(gradientColors))
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
            .clickable(onClick = onToggleFlip)
            .padding(16.dp)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            if (rot <= 90f) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                        Text(badge, color = accent, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    }
                    Text(
                        text = formatPanGrouped(cardNumberDigits, "•••• •••• •••• ••••"),
                        color = Color.White,
                        fontSize = 15.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = holderName.trim().ifBlank { "CARDHOLDER" }.uppercase(),
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 180f },
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .background(Color.Black.copy(alpha = 0.8f))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "EXP ${formatExpiryText(expiryDigits, "MM/YY")}",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.White)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "CVC ${cvcDigits.ifBlank { "•••" }}",
                                color = Color(0xFF0F172A),
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}
