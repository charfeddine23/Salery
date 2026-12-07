package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserSettings
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalStealthMode
import com.example.ui.i18n.formatDzd
import com.example.ui.i18n.isolateLtr
import com.example.ui.theme.LiquidGlassTheme
import com.example.ui.theme.LocalAdaptiveDimens
import com.example.ui.theme.LocalAdaptiveTypography
import com.example.viewmodel.FinancialSummary
import kotlinx.coroutines.delay

/**
 * Clean & Harmonized Total Balance Card for Dashboard.
 * Incorporates:
 * 1. Neumorphic Dual-Shadow & Surface Contrast matching Smart Salary Scheduler.
 * 2. Dynamic Cash Flow Ambient Glow shifting with recent spending/income ratio.
 * 3. Monthly Income vs Monthly Expense summary pillars.
 * 4. Standardized 0.5s hold feedback with visual progress indicator for Smart Salary Scheduler.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TotalBalanceVaultCard(
    summary: FinancialSummary,
    userSettings: UserSettings,
    onLockToVault: (Double) -> Unit = {},
    onUnlockFromVault: (Double) -> Unit = {},
    onOpenSalaryScheduler: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LiquidGlassTheme.colors
    val dimens = LocalAdaptiveDimens.current
    val typo = LocalAdaptiveTypography.current
    val strings = AppStrings.current
    val isArabic = userSettings.language == "ar"
    val isStealth = LocalStealthMode.current
    val haptic = LocalHapticFeedback.current

    val lockedAmount = summary.savingsBalance
    val spendableBalance = summary.totalBalance

    val isSurplus = summary.monthlyIncome > summary.monthlyExpenses * 1.20
    val isDeficit = summary.monthlyExpenses > summary.monthlyIncome && summary.monthlyExpenses > 0

    val glowColor1 = when {
        isSurplus -> colors.adaptiveEmerald
        isDeficit -> colors.adaptiveRose
        else -> colors.adaptiveCyan
    }
    val glowColor2 = when {
        isSurplus -> colors.adaptiveCyan
        isDeficit -> colors.adaptiveAmber
        else -> colors.adaptiveIndigo
    }

    val reduceOrPowerSaving = com.example.ui.theme.LocalReduceMotionEnabled.current ||
        com.example.ui.theme.LocalPowerSavingMode.current
    val glowPulse: Float = if (reduceOrPowerSaving) {
        0.52f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "cashflow_glow")
        val animPulse by infiniteTransition.animateFloat(
            initialValue = 0.35f,
            targetValue = 0.70f,
            animationSpec = infiniteRepeatable(
                animation = tween(2800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "glow_pulse"
        )
        animPulse
    }

    // Unified 0.5s hold interaction (~100ms TapTimeout + 400ms progress animation)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val holdAnim = remember { Animatable(0f) }
    var didTriggerHold by remember { mutableStateOf(false) }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            didTriggerHold = false
            holdAnim.snapTo(0f)
            holdAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 400, easing = LinearEasing)
            )
            didTriggerHold = true
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onOpenSalaryScheduler()
        } else {
            holdAnim.snapTo(0f)
            if (didTriggerHold) {
                delay(140)
                didTriggerHold = false
            }
        }
    }

    val auraPalette = rememberAuraPalette()
    val font = hubDisplayFont(isArabic)
    val cardShape = RoundedCornerShape(dimens.cornerRadiusLg)
    val cardScale = 1f - (holdAnim.value * 0.025f)
    val schedulerSemanticLabel = if (isArabic) "تعديل مجدول الراتب الذكي" else "Edit Smart Salary Scheduler"

    AuraHeroSurfaceCard(
        modifier = modifier
            .fillMaxWidth()
            .scale(cardScale)
            .clip(cardShape)
            .semantics {
                onLongClick(label = schedulerSemanticLabel) {
                    onOpenSalaryScheduler()
                    true
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = Color.White),
                onClick = {
                    if (didTriggerHold) {
                        didTriggerHold = false
                    }
                }
            )
            .then(
                if (holdAnim.value > 0.05f) {
                    Modifier.border(1.5.dp, Color.White.copy(alpha = 0.8f), cardShape)
                } else {
                    Modifier
                }
            )
            .testTag("total_balance_vault_card"),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
    ) {
        if (!reduceOrPowerSaving) {
            Canvas(
                modifier = Modifier.matchParentSize()
            ) {
                val centerOffset = Offset(size.width * 0.78f, size.height * 0.20f)
                val glowRadius = size.maxDimension * 0.55f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.14f * glowPulse),
                            glowColor1.copy(alpha = 0.16f * glowPulse),
                            Color.Transparent
                        ),
                        center = centerOffset,
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = centerOffset
                )
            }
        }

        Column(
            modifier = Modifier.padding(dimens.cardPadding)
        ) {
            // Top Header Row with clear 0.5s salary scheduler hold cue
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.totalBalance,
                        color = Color.White.copy(alpha = 0.88f),
                        fontFamily = font,
                        fontSize = typo.body,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (lockedAmount > 0) {
                            if (isArabic) "الرصيد المتاح (بعد الادخار)" else "Available (After Savings)"
                        } else {
                            if (isArabic) "الفرق بين الدخل والمصاريف" else "Income − Expense"
                        },
                        color = Color.White.copy(alpha = 0.66f),
                        fontFamily = font,
                        fontSize = typo.caption,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .border(0.8.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = schedulerSemanticLabel,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isArabic) "اضغط 0.5ث للراتب" else "Hold 0.5s • Salary",
                        color = Color.White,
                        fontFamily = font,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimens.spacingSm))

            // Prominent Active Balance (Spendable Amount) with tabular numerals
            Text(
                text = isolateLtr(formatDzd(spendableBalance, strings.currencyCode, isStealth)),
                color = Color.White,
                fontFamily = font,
                fontSize = typo.hero,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp,
                style = TextStyle(fontFeatureSettings = "tnum"),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (lockedAmount > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(0.7.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Savings,
                            contentDescription = null,
                            tint = Color(0xFFFDE68A),
                            modifier = Modifier.size(dimens.iconSizeXs)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = (if (isArabic) "محفظة الادخار: " else "Savings Wallet: ") +
                                isolateLtr(formatDzd(lockedAmount, strings.currencyCode, isStealth)),
                            color = Color.White,
                            fontFamily = font,
                            fontSize = typo.bodyXs,
                            fontWeight = FontWeight.SemiBold,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(dimens.spacingMd))

            // Monthly Income vs Expense Mini Stats (frosted translucent glass on Royal Indigo)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingSm + 2.dp)
            ) {
                // Income
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.13f))
                        .border(0.8.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
                        .padding(dimens.cardPaddingSmall)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(dimens.iconSizeXl)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981).copy(alpha = 0.24f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = null,
                                tint = Color(0xFF6EE7B7),
                                modifier = Modifier.size(dimens.iconSizeSm)
                            )
                        }
                        Spacer(modifier = Modifier.width(dimens.spacingSm))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.monthlyIncome,
                                color = Color.White.copy(alpha = 0.72f),
                                fontFamily = font,
                                fontSize = typo.caption,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = isolateLtr(formatDzd(summary.monthlyIncome, strings.currencyCode, isStealth)),
                                color = Color(0xFFA7F3D0),
                                fontFamily = font,
                                fontSize = typo.body,
                                fontWeight = FontWeight.Bold,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Expense
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.13f))
                        .border(0.8.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
                        .padding(dimens.cardPaddingSmall)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(dimens.iconSizeXl)
                                .clip(CircleShape)
                                .background(Color(0xFFF43F5E).copy(alpha = 0.24f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingDown,
                                contentDescription = null,
                                tint = Color(0xFFFCA5A5),
                                modifier = Modifier.size(dimens.iconSizeSm)
                            )
                        }
                        Spacer(modifier = Modifier.width(dimens.spacingSm))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.monthlyExpense,
                                color = Color.White.copy(alpha = 0.72f),
                                fontFamily = font,
                                fontSize = typo.caption,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = isolateLtr(formatDzd(summary.monthlyExpenses, strings.currencyCode, isStealth)),
                                color = Color(0xFFFECACA),
                                fontFamily = font,
                                fontSize = typo.body,
                                fontWeight = FontWeight.Bold,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Top hold progress feedback bar during 0.5s press
        if (holdAnim.value > 0.04f) {
            LinearProgressIndicator(
                progress = { holdAnim.value },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .align(Alignment.TopCenter),
                color = Color.White,
                trackColor = auraPalette.accentViolet.copy(alpha = 0.4f)
            )
        }
    }
}
