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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.ArabicStrings
import com.example.ui.theme.LiquidGlassTheme
import com.example.ui.theme.LocalScreenshotProtection
import java.util.Calendar

@Composable
fun SalarySchedulerDialog(
    currentAmount: Double,
    currentPayday: Int,
    currentEmployer: String,
    currentAutoCredit: Boolean,
    onDismiss: () -> Unit,
    onSave: (amount: Double, payday: Int, employer: String, autoCredit: Boolean) -> Unit,
    onDepositNow: (amount: Double, payday: Int, employer: String, autoCredit: Boolean) -> Unit
) {
    val strings = AppStrings.current
    val isArabic = strings is ArabicStrings
    val colors = LiquidGlassTheme.colors
    val palette = rememberAuraPalette()
    val font = hubDisplayFont(isArabic)
    val context = LocalContext.current

    var amountText by remember { mutableStateOf(currentAmount.toLong().toString()) }
    var payday by remember { mutableIntStateOf(currentPayday) }
    var employerText by remember { mutableStateOf(currentEmployer) }
    var autoCredit by remember { mutableStateOf(currentAutoCredit) }

    val isScreenshotProtected = LocalScreenshotProtection.current

    fun openCalendarPaydayPicker() {
        val now = Calendar.getInstance()
        val datePicker = DatePickerDialog(
            context,
            { _, _, _, dayOfMonth ->
                payday = dayOfMonth
            },
            now.get(Calendar.YEAR),
            now.get(Calendar.MONTH),
            payday.coerceIn(1, 28)
        )
        datePicker.applyScreenshotProtection(isScreenshotProtected)
        datePicker.show()
    }

    AuraBottomSheetDialog(
        onDismiss = onDismiss,
        title = strings.salarySchedulerTitle
    ) {
        // Salary Amount Input
        AuraPillTextField(
            value = amountText,
            onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
            label = strings.salaryAmount,
            leadingIcon = Icons.Default.Paid,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textDirection = TextDirection.Ltr
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Payday Picker Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.pillNeutralBg)
                .border(1.dp, palette.dividerColor, RoundedCornerShape(16.dp))
                .clickable { openCalendarPaydayPicker() }
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = palette.accentViolet,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = strings.salaryPayday,
                            color = palette.textMuted,
                            fontFamily = font,
                            fontSize = 11.sp
                        )
                        Text(
                            text = if (isArabic) "يوم $payday من كل شهر" else "Day $payday of every month",
                            color = palette.textPrimary,
                            fontFamily = font,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = strings.pickFromCalendar,
                    tint = palette.accentViolet,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Quick Day Shortcuts
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(1, 5, 10, 15, 20, 25, 28).forEach { day ->
                GlassPill(
                    text = "$day",
                    isSelected = payday == day,
                    onClick = { payday = day }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Employer Input
        AuraPillTextField(
            value = employerText,
            onValueChange = { employerText = it },
            label = strings.salaryEmployer,
            leadingIcon = Icons.Default.Business
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Auto Credit Switch
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.pillNeutralBg)
                .border(1.dp, palette.dividerColor, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.salaryAutoCredit,
                    color = palette.textPrimary,
                    fontFamily = font,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
                Text(
                    text = if (isArabic) "إيداع الراتب تلقائياً في المحفظة يوم الصرف" else "Automatic deposit into wallet on payday",
                    color = palette.textSecondary,
                    fontFamily = font,
                    fontSize = 11.sp
                )
            }
            Switch(
                checked = autoCredit,
                onCheckedChange = { autoCredit = it },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = palette.accentViolet,
                    uncheckedThumbColor = palette.textMuted,
                    uncheckedTrackColor = palette.cardBackground
                )
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Manual Deposit Now Button
        val parsedAmount = amountText.toDoubleOrNull()
        val hasValidAmount = parsedAmount != null && parsedAmount.isFinite() && parsedAmount > 0.0
        val resolvedEmployer = employerText.trim().ifBlank {
            currentEmployer.trim().ifBlank { if (isArabic) "الراتب" else "Salary" }
        }
        AuraVioletActionButton(
            text = strings.salaryDepositNow,
            icon = Icons.Default.Paid,
            enabled = hasValidAmount,
            accentOverride = colors.adaptiveEmerald,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val safeAmount = parsedAmount ?: return@AuraVioletActionButton
                onDepositNow(safeAmount, payday, resolvedEmployer, autoCredit)
                onDismiss()
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Save Config Button
        val isValid = hasValidAmount && employerText.isNotBlank()
        AuraVioletActionButton(
            text = strings.save,
            enabled = isValid,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val amount = parsedAmount ?: currentAmount
                onSave(amount, payday, employerText.trim(), autoCredit)
                onDismiss()
            }
        )
    }
}
