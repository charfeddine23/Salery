package com.example.ui.components

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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
import com.example.ui.i18n.formatDate
import com.example.ui.i18n.formatDzd
import com.example.ui.i18n.isolateLtr
import com.example.ui.theme.DebtColors
import com.example.ui.theme.LiquidGlassTheme
import com.example.ui.theme.LocalScreenshotProtection
import com.example.ui.theme.solidOver
import java.util.Calendar

@Composable
fun AddMoreDebtDialog(
    debt: DebtEntity,
    currencyCode: String,
    onDismiss: () -> Unit,
    onConfirmAdd: (addedAmount: Double, extraNote: String, updatedDueDateMillis: Long?) -> Unit
) {
    val strings = AppStrings.current
    val isArabic = strings is ArabicStrings
    val colors = LiquidGlassTheme.colors
    val isDark = colors.isDark
    val palette = rememberAuraPalette()
    val font = hubDisplayFont(isArabic)
    val context = LocalContext.current

    val currentTotal = debt.amount
    val currentRemaining = debt.remainingAmount.coerceAtLeast(0.0)
    val currentPaid = (currentTotal - currentRemaining).coerceAtLeast(0.0)
    val currentProgress = if (currentTotal > 0) (currentPaid / currentTotal).toFloat().coerceIn(0f, 1f) else 1f

    var addAmountText by remember { mutableStateOf("") }
    var extraNoteText by remember { mutableStateOf("") }

    val defaultDueMillis = remember(debt.id) {
        val now = System.currentTimeMillis()
        if (debt.isPaid && debt.dueDateMillis < now) {
            now + 30 * 86400000L
        } else {
            debt.dueDateMillis
        }
    }
    var dueDateMillis by remember(debt.id) { mutableLongStateOf(defaultDueMillis) }
    var didChangeDueDate by remember(debt.id) { mutableStateOf(debt.isPaid && debt.dueDateMillis < System.currentTimeMillis()) }

    val addedAmount = addAmountText.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 } ?: 0.0
    val projectedTotal = currentTotal + addedAmount
    val projectedRemaining = currentRemaining + addedAmount
    val projectedProgress = if (projectedTotal > 0) (currentPaid / projectedTotal).toFloat().coerceIn(0f, 1f) else 0f

    val accentColor = if (debt.type == DebtType.OWED_BY_ME) {
        DebtColors.payable(isDark)
    } else {
        DebtColors.receivable(isDark)
    }

    val isScreenshotProtected = LocalScreenshotProtection.current

    fun openCalendarPicker() {
        val cal = Calendar.getInstance().apply { timeInMillis = dueDateMillis }
        val datePicker = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val chosen = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                    set(Calendar.HOUR_OF_DAY, 12)
                    set(Calendar.MINUTE, 0)
                }
                dueDateMillis = chosen.timeInMillis
                didChangeDueDate = true
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
        datePicker.datePicker.minDate = System.currentTimeMillis()
        datePicker.applyScreenshotProtection(isScreenshotProtected)
        datePicker.show()
    }

    AuraBottomSheetDialog(
        onDismiss = onDismiss,
        title = if (isArabic) "إضافة دين على دين قديم" else "Add to Existing Debt",
        subtitle = debt.personName
    ) {
        // Current Debt Summary Card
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
                        .height(7.dp)
                        .clip(CircleShape),
                    color = accentColor,
                    trackColor = palette.dividerColor
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${strings.totalAmount}: ${isolateLtr(formatDzd(currentTotal, currencyCode))}",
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

        // New Added Amount Input
        AuraPillTextField(
            value = addAmountText,
            onValueChange = { addAmountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
            label = if (isArabic) "مبلغ الدين الجديد المضاف (${strings.currencyCode})"
            else "New Added Amount (${strings.currencyCode})",
            leadingIcon = Icons.Default.Add,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            textStyle = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textDirection = TextDirection.Ltr
            ),
            modifier = Modifier.testTag("add_more_debt_amount_input")
        )

        // Quick Increment Shortcuts
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(500L, 1000L, 2000L, 5000L, 10000L).forEach { step ->
                GlassPill(
                    text = "+$step",
                    isSelected = false,
                    onClick = {
                        val nextVal = (addAmountText.toDoubleOrNull() ?: 0.0) + step
                        addAmountText = if (nextVal % 1.0 == 0.0) {
                            nextVal.toLong().toString()
                        } else {
                            nextVal.toString()
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Optional Note for this addition
        AuraPillTextField(
            value = extraNoteText,
            onValueChange = { extraNoteText = it },
            label = if (isArabic) "ملاحظة الإضافة (اختياري)" else "Addition note (optional)",
            singleLine = false,
            maxLines = 2
        )

        if (!debt.isRecurringMonthlyInstallment) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.pillNeutralBg)
                    .border(1.dp, palette.dividerColor, RoundedCornerShape(16.dp))
                    .clickable { openCalendarPicker() }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = strings.debtDueDate,
                        tint = accentColor,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = strings.debtDueDate,
                            color = palette.textMuted,
                            fontFamily = font,
                            fontSize = 10.5.sp
                        )
                        Text(
                            text = isolateLtr(formatDate(dueDateMillis, isArabic)),
                            color = palette.textPrimary,
                            fontFamily = font,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = if (isArabic) "تغيير" else "Change",
                    color = accentColor,
                    fontFamily = font,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Live Projected Totals Banner
        if (addedAmount > 0.0) {
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(accentColor.copy(alpha = 0.12f).solidOver(palette.sheetBackground))
                    .border(1.dp, accentColor.copy(alpha = 0.35f).solidOver(palette.sheetBackground), RoundedCornerShape(16.dp))
                    .padding(13.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "بعد الإضافة:" else "After adding:",
                            color = accentColor,
                            fontFamily = font,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isArabic) {
                                "المتبقي الجديد: ${isolateLtr(formatDzd(projectedRemaining, currencyCode))}"
                            } else {
                                "New Remaining: ${formatDzd(projectedRemaining, currencyCode)}"
                            },
                            color = palette.textPrimary,
                            fontFamily = font,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        val projPct = (projectedProgress * 100).toInt()
                        val pctStr = if (isArabic) "$projPct٪" else "$projPct%"
                        Text(
                            text = if (isArabic) {
                                "الإجمالي الجديد: ${isolateLtr(formatDzd(projectedTotal, currencyCode))} (مسدد $pctStr)"
                            } else {
                                "New Total: ${formatDzd(projectedTotal, currencyCode)} ($pctStr paid)"
                            },
                            color = palette.textSecondary,
                            fontFamily = font,
                            fontSize = 11.sp
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        AuraVioletActionButton(
            text = if (addedAmount > 0.0) {
                if (isArabic) "إضافة ${isolateLtr(formatDzd(addedAmount, currencyCode))}"
                else "Add ${formatDzd(addedAmount, currencyCode)}"
            } else {
                if (isArabic) "تأكيد الإضافة" else "Confirm Addition"
            },
            icon = Icons.Default.Add,
            enabled = addedAmount > 0.0,
            accentOverride = accentColor,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("confirm_add_more_debt_button"),
            onClick = {
                onConfirmAdd(
                    addedAmount,
                    extraNoteText.trim(),
                    if (didChangeDueDate) dueDateMillis else null
                )
                onDismiss()
            }
        )
    }
}
