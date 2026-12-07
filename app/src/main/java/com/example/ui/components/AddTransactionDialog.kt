package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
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
import com.example.data.ExpenseCategories
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.ArabicStrings
import com.example.ui.theme.LiquidGlassTheme
import com.example.ui.theme.solidOver

@Composable
fun AddTransactionDialog(
    initialType: TransactionType = TransactionType.EXPENSE,
    existingTransaction: TransactionEntity? = null,
    onDismiss: () -> Unit,
    onSave: (type: TransactionType, amount: Double, category: String, title: String, note: String, dateMillis: Long) -> Unit,
    onUpdate: ((TransactionEntity) -> Unit)? = null
) {
    val strings = AppStrings.current
    val isArabic = strings is ArabicStrings
    val colors = LiquidGlassTheme.colors
    val palette = rememberAuraPalette()
    val font = hubDisplayFont(isArabic)

    val initialResolvedType = existingTransaction?.type ?: initialType
    val initialAmountFormatted = remember(existingTransaction?.id) {
        existingTransaction?.amount?.let { amt ->
            if (amt % 1.0 == 0.0) amt.toLong().toString() else amt.toString()
        } ?: ""
    }

    var selectedType by remember(existingTransaction?.id, initialType) {
        mutableStateOf(initialResolvedType)
    }
    var amountText by remember(existingTransaction?.id) {
        mutableStateOf(initialAmountFormatted)
    }
    var titleText by remember(existingTransaction?.id) {
        mutableStateOf(existingTransaction?.title ?: "")
    }
    var noteText by remember(existingTransaction?.id) {
        mutableStateOf(existingTransaction?.note ?: "")
    }

    val currentCategories = if (selectedType == TransactionType.INCOME) {
        ExpenseCategories.getIncomeCategories()
    } else {
        ExpenseCategories.getExpenseCategories()
    }

    var selectedCategory by remember(existingTransaction?.id, initialType) {
        mutableStateOf(
            existingTransaction?.category
                ?: if (initialResolvedType == TransactionType.INCOME) "salary" else "food"
        )
    }

    val sheetTitle = if (existingTransaction != null) {
        if (isArabic) "تعديل العملية" else "Edit Transaction"
    } else if (selectedType == TransactionType.INCOME) {
        strings.addIncome
    } else {
        strings.addExpense
    }

    AuraBottomSheetDialog(
        onDismiss = onDismiss,
        title = sheetTitle
    ) {
        // Type Toggle (Expense / Income)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(palette.pillNeutralBg)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(
                        if (selectedType == TransactionType.EXPENSE) palette.cardBackground
                        else Color.Transparent
                    )
                    .border(
                        width = if (selectedType == TransactionType.EXPENSE) 1.dp else 0.dp,
                        color = if (selectedType == TransactionType.EXPENSE) {
                            colors.adaptiveRose.copy(alpha = 0.40f)
                        } else Color.Transparent,
                        shape = CircleShape
                    )
                    .clickable {
                        val prevName = strings.categoryName(selectedCategory)
                        selectedType = TransactionType.EXPENSE
                        selectedCategory = "food"
                        if (titleText.isBlank() || titleText == prevName) {
                            titleText = strings.categoryName("food")
                        }
                    }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = strings.navExpenses,
                    color = if (selectedType == TransactionType.EXPENSE) colors.adaptiveRose else palette.textMuted,
                    fontFamily = font,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(
                        if (selectedType == TransactionType.INCOME) palette.cardBackground
                        else Color.Transparent
                    )
                    .border(
                        width = if (selectedType == TransactionType.INCOME) 1.dp else 0.dp,
                        color = if (selectedType == TransactionType.INCOME) {
                            colors.adaptiveEmerald.copy(alpha = 0.42f)
                        } else Color.Transparent,
                        shape = CircleShape
                    )
                    .clickable {
                        val prevName = strings.categoryName(selectedCategory)
                        selectedType = TransactionType.INCOME
                        selectedCategory = "salary"
                        if (titleText.isBlank() || titleText == prevName) {
                            titleText = strings.categoryName("salary")
                        }
                    }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = strings.navIncome,
                    color = if (selectedType == TransactionType.INCOME) colors.adaptiveEmerald else palette.textMuted,
                    fontFamily = font,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Amount Input
        AuraPillTextField(
            value = amountText,
            onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
            label = "${strings.amount} (${strings.currencyCode})",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            textStyle = TextStyle(
                textDirection = TextDirection.Ltr,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Title Input
        AuraPillTextField(
            value = titleText,
            onValueChange = { titleText = it },
            label = if (selectedType == TransactionType.EXPENSE) strings.expenseDescription else strings.incomeSource
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Pre-defined Category Selection Header & Active Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.category,
                color = palette.textPrimary,
                fontFamily = font,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold
            )

            val activeCatItem = ExpenseCategories.findCategory(selectedCategory)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(activeCatItem.color.copy(alpha = 0.14f).solidOver(palette.sheetBackground))
                    .border(
                        1.dp,
                        activeCatItem.color.copy(alpha = 0.36f).solidOver(palette.sheetBackground),
                        CircleShape
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = activeCatItem.icon,
                    contentDescription = null,
                    tint = activeCatItem.color,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = strings.categoryName(selectedCategory),
                    color = activeCatItem.color,
                    fontFamily = font,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Scrollable Pre-defined Category Chips with Icons & Colors
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(currentCategories) { cat ->
                val isSelected = selectedCategory == cat.id
                val chipBg = if (isSelected) {
                    cat.color.copy(alpha = 0.16f).solidOver(palette.sheetBackground)
                } else {
                    palette.pillNeutralBg
                }
                val chipBorder = if (isSelected) {
                    cat.color.copy(alpha = 0.72f).solidOver(palette.sheetBackground)
                } else {
                    palette.dividerColor
                }
                val contentColor = if (isSelected) cat.color else palette.textPrimary

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(chipBg)
                        .border(1.2.dp, chipBorder, RoundedCornerShape(14.dp))
                        .clickable {
                            val previousCatName = strings.categoryName(selectedCategory)
                            selectedCategory = cat.id
                            if (titleText.isBlank() || titleText == previousCatName) {
                                titleText = strings.categoryName(cat.id)
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(
                                if (isSelected) cat.color.copy(alpha = 0.22f).solidOver(chipBg)
                                else palette.cardBackground
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = cat.icon,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = strings.categoryName(cat.id),
                        color = contentColor,
                        fontFamily = font,
                        fontSize = 12.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Note Input
        AuraPillTextField(
            value = noteText,
            onValueChange = { noteText = it },
            label = strings.note,
            singleLine = false,
            maxLines = 2
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Save / Update Button
        val isValid = (amountText.toDoubleOrNull() ?: 0.0) > 0.0 && titleText.isNotBlank()
        val accentOverride = if (selectedType == TransactionType.INCOME) colors.adaptiveEmerald else null
        AuraVioletActionButton(
            text = if (existingTransaction != null) {
                if (isArabic) "تحديث العملية" else "Update Transaction"
            } else strings.save,
            icon = Icons.Default.Check,
            enabled = isValid,
            accentOverride = accentOverride,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val amount = amountText.toDoubleOrNull() ?: 0.0
                if (existingTransaction != null && onUpdate != null) {
                    onUpdate(
                        existingTransaction.copy(
                            type = selectedType,
                            amount = amount,
                            category = selectedCategory,
                            title = titleText.trim(),
                            note = noteText.trim()
                        )
                    )
                } else {
                    onSave(
                        selectedType,
                        amount,
                        selectedCategory,
                        titleText.trim(),
                        noteText.trim(),
                        existingTransaction?.dateMillis ?: System.currentTimeMillis()
                    )
                }
                onDismiss()
            }
        )
    }
}
