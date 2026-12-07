package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DebtEntity
import com.example.data.DebtType
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.ArabicStrings
import com.example.ui.i18n.formatDzd
import com.example.ui.i18n.isolateLtr
import com.example.ui.theme.DebtColors
import com.example.ui.theme.LiquidGlassTheme
import com.example.ui.theme.solidOver

@Composable
fun PartialPaymentDialog(
    debt: DebtEntity,
    currencyCode: String,
    onDismiss: () -> Unit,
    onConfirmPayment: (amount: Double, recordTransaction: Boolean) -> Unit
) {
    val strings = AppStrings.current
    val isArabic = strings is ArabicStrings
    val colors = LiquidGlassTheme.colors
    val isDark = colors.isDark
    val palette = rememberAuraPalette()
    val font = hubDisplayFont(isArabic)

    val totalAmount = debt.amount
    val currentRemaining = debt.remainingAmount
    val currentPaid = (totalAmount - currentRemaining).coerceAtLeast(0.0)

    var payAmountText by remember {
        val defaultSuggest = if (debt.isRecurringMonthlyInstallment && debt.monthlyInstallmentAmount > 0) {
            minOf(debt.monthlyInstallmentAmount, currentRemaining).toLong().toString()
        } else {
            (currentRemaining / 2.0).coerceAtLeast(1.0).toLong().toString()
        }
        mutableStateOf(defaultSuggest)
    }

    var recordInWallet by remember { mutableStateOf(true) }

    val enteredAmount = payAmountText.toDoubleOrNull() ?: 0.0
    val actualPay = enteredAmount.coerceIn(0.0, currentRemaining)
    val projectedRemaining = (currentRemaining - actualPay).coerceAtLeast(0.0)
    val projectedPaid = totalAmount - projectedRemaining
    val projectedProgress = if (totalAmount > 0) (projectedPaid / totalAmount).toFloat().coerceIn(0f, 1f) else 1f
    val currentProgress = if (totalAmount > 0) (currentPaid / totalAmount).toFloat().coerceIn(0f, 1f) else 1f

    val accentColor = if (debt.type == DebtType.OWED_BY_ME) DebtColors.payable(isDark) else DebtColors.receivable(isDark)

    AuraBottomSheetDialog(
        onDismiss = onDismiss,
        title = strings.makePartialPayment,
        subtitle = debt.personName
    ) {
        // Current Progress Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(palette.pillNeutralBg)
                .border(1.dp, palette.dividerColor, RoundedCornerShape(18.dp))
                .padding(14.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${strings.paidAmount}: ${isolateLtr(formatDzd(currentPaid, currencyCode))}",
                        color = DebtColors.settled(isDark),
                        fontFamily = font,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${strings.remainingBalance}: ${isolateLtr(formatDzd(currentRemaining, currencyCode))}",
                        color = accentColor,
                        fontFamily = font,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { currentProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = accentColor,
                    trackColor = palette.dividerColor
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val progPct = if (isArabic) "${(currentProgress * 100).toInt()}٪" else "${(currentProgress * 100).toInt()}%"
                    Text(
                        text = "$progPct ${strings.paidOutOf} ${isolateLtr(formatDzd(totalAmount, currencyCode))}",
                        color = palette.textMuted,
                        fontFamily = font,
                        fontSize = 11.sp
                    )
                    Text(
                        text = if (debt.type == DebtType.OWED_BY_ME) strings.debtsOwedByMe else strings.debtsOwedToMe,
                        color = palette.textMuted,
                        fontFamily = font,
                        fontSize = 10.5.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Payment Amount Input
        val maxLabel = if (isArabic) "الأقصى" else "Max"
        AuraPillTextField(
            value = payAmountText,
            onValueChange = { payAmountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
            label = "${strings.partialPaymentAmount} ($maxLabel: ${isolateLtr(formatDzd(currentRemaining, currencyCode))})",
            leadingIcon = Icons.Default.Payments,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            textStyle = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textDirection = TextDirection.Ltr
            )
        )

        // Quick Amount Shortcuts
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val quarter = (currentRemaining * 0.25).toLong().coerceAtLeast(1)
            GlassPill(
                text = if (isArabic) "25٪" else "25%",
                isSelected = actualPay.toLong() == quarter,
                onClick = { payAmountText = quarter.toString() }
            )

            val half = (currentRemaining * 0.5).toLong().coerceAtLeast(1)
            GlassPill(
                text = if (isArabic) "50٪" else "50%",
                isSelected = actualPay.toLong() == half,
                onClick = { payAmountText = half.toString() }
            )

            if (debt.isRecurringMonthlyInstallment && debt.monthlyInstallmentAmount > 0) {
                val inst = minOf(debt.monthlyInstallmentAmount, currentRemaining).toLong()
                GlassPill(
                    text = if (isArabic) "شهر ($inst)" else "1 Mo ($inst)",
                    isSelected = actualPay.toLong() == inst,
                    onClick = { payAmountText = inst.toString() }
                )
            }

            val full = currentRemaining.toLong()
            GlassPill(
                text = if (isArabic) "الكل (100٪)" else "Full (100%)",
                isSelected = actualPay.toLong() == full,
                onClick = { payAmountText = full.toString() }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Real-Time Projected Outcome Banner
        if (actualPay > 0) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(accentColor.copy(alpha = 0.12f).solidOver(palette.sheetBackground))
                    .border(1.dp, accentColor.copy(alpha = 0.34f).solidOver(palette.sheetBackground), RoundedCornerShape(16.dp))
                    .padding(13.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (projectedRemaining <= 0.001) strings.fullySettled else if (isArabic) "بعد السداد:" else "After payment:",
                            color = accentColor,
                            fontFamily = font,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (projectedRemaining <= 0.001) {
                                if (isArabic) "سيتم سداد الدين بالكامل!" else "Debt will be fully settled!"
                            } else {
                                val projPct = if (isArabic) "${(projectedProgress * 100).toInt()}٪" else "${(projectedProgress * 100).toInt()}%"
                                if (isArabic) {
                                    "المتبقي: ${isolateLtr(formatDzd(projectedRemaining, currencyCode))} (مسدد $projPct)"
                                } else {
                                    "Remaining: ${formatDzd(projectedRemaining, currencyCode)} ($projPct paid)"
                                }
                            },
                            color = palette.textPrimary,
                            fontFamily = font,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Switch: Record in Wallet
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.pillNeutralBg)
                .border(1.dp, palette.dividerColor, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.recordInWallet,
                    color = palette.textPrimary,
                    fontFamily = font,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp
                )
                Text(
                    text = if (isArabic) {
                        if (debt.type == DebtType.OWED_BY_ME) "خصم المبلغ من رصيد المحفظة كمصروف"
                        else "إضافة المبلغ إلى رصيد المحفظة كدخل"
                    } else {
                        if (debt.type == DebtType.OWED_BY_ME) "Deduct expense from wallet balance"
                        else "Credit income to wallet balance"
                    },
                    color = palette.textSecondary,
                    fontFamily = font,
                    fontSize = 10.5.sp
                )
            }
            Switch(
                checked = recordInWallet,
                onCheckedChange = { recordInWallet = it },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = accentColor,
                    uncheckedThumbColor = palette.textMuted,
                    uncheckedTrackColor = palette.cardBackground
                )
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Confirm Button
        val isValid = actualPay > 0.0 && actualPay <= currentRemaining
        AuraVioletActionButton(
            text = if (actualPay >= currentRemaining) strings.markAsPaid
            else if (isArabic) "تسجيل ${isolateLtr(formatDzd(actualPay, currencyCode))}"
            else "Record ${formatDzd(actualPay, currencyCode)}",
            icon = Icons.Default.Payments,
            enabled = isValid,
            accentOverride = accentColor,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                onConfirmPayment(actualPay, recordInWallet)
                onDismiss()
            }
        )
    }
}
