@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.ui.components.lux

import android.app.DatePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.SecureFlagPolicy
import com.example.data.DebtEntity
import com.example.data.DebtType
import com.example.data.ExpenseCategories
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPill
import com.example.ui.components.ModernDebtCard
import com.example.ui.components.applyScreenshotProtection
import com.example.ui.components.rememberContactPickerFlow
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.ArabicStrings
import com.example.ui.i18n.LocalStealthMode
import com.example.ui.i18n.formatDate
import com.example.ui.i18n.formatDzd
import com.example.ui.i18n.isolateLtr
import com.example.ui.theme.AmberNeon
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.DebtColors
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.LiquidGlassTheme
import com.example.ui.theme.LocalAdaptiveDimens
import com.example.ui.theme.LocalAdaptiveTypography
import com.example.ui.theme.LocalScreenshotProtection
import com.example.ui.theme.RoseNeon
import java.util.Calendar
import kotlin.math.abs

/**
 * Clean Lux transaction row with Swipe-Right-to-Edit, Swipe-Left-to-Delete (with Undo),
 * and Tap-to-Edit. Removes permanent trailing trash icon clutter.
 */
@Composable
fun LuxSwipeableTransactionRow(
    transaction: TransactionEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LiquidGlassTheme.colors
    val strings = AppStrings.current
    val isArabic = strings is ArabicStrings
    val isStealth = LocalStealthMode.current
    val haptic = LocalHapticFeedback.current
    val dimens = LocalAdaptiveDimens.current
    val category = remember(transaction.category) { ExpenseCategories.findCategory(transaction.category) }
    val isIncome = transaction.type == TransactionType.INCOME
    val amountColor = if (isIncome) EmeraldNeon else RoseNeon
    val tnumStyle = remember { TextStyle(fontFeatureSettings = "tnum") }

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.EndToStart -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onDelete()
                    true
                }
                SwipeToDismissBoxValue.StartToEnd -> {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onEdit()
                    false
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier.fillMaxWidth(),
        enableDismissFromStartToEnd = true,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val bgColor by animateColorAsState(
                targetValue = when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> CyanNeon.copy(alpha = 0.22f)
                    SwipeToDismissBoxValue.EndToStart -> RoseNeon.copy(alpha = 0.24f)
                    SwipeToDismissBoxValue.Settled -> Color.Transparent
                },
                label = "tx_swipe_bg"
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(18.dp))
                    .background(bgColor)
                    .padding(horizontal = 18.dp),
                contentAlignment = when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                    else -> Alignment.CenterEnd
                }
            ) {
                when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = if (isArabic) "تعديل" else "Edit",
                                tint = CyanNeon,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isArabic) "تعديل" else "Edit",
                                color = CyanNeon,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    SwipeToDismissBoxValue.EndToStart -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isArabic) "حذف" else "Delete",
                                color = RoseNeon,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = if (isArabic) "حذف" else "Delete",
                                tint = RoseNeon,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    else -> Unit
                }
            }
        }
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("lux_tx_row_${transaction.id}"),
            shape = RoundedCornerShape(18.dp),
            cornerRadius = 18.dp,
            backgroundColor = colors.glassCard,
            borderColor = colors.glassBorderSubtle.copy(alpha = 0.72f),
            borderWidth = 0.75.dp,
            breathingGlow = false,
            onClick = onEdit
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 62.dp)
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(category.color.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = strings.categoryName(transaction.category),
                        tint = category.color,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = transaction.title.ifBlank { strings.categoryName(transaction.category) },
                        color = colors.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = strings.categoryName(transaction.category),
                            color = category.color.copy(alpha = 0.9f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                        if (transaction.note.isNotBlank()) {
                            Text(
                                text = " • ${transaction.note}",
                                color = colors.textMuted,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(dimens.spacingSm))

                Column(horizontalAlignment = Alignment.End) {
                    val sign = if (isIncome) "+" else "-"
                    Text(
                        text = if (isStealth) "••••••" else isolateLtr("$sign${formatDzd(transaction.amount, strings.currencyCode)}"),
                        color = amountColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        style = tnumStyle,
                        maxLines = 1
                    )
                    if (transaction.isPaidFromSavings) {
                        Text(
                            text = if (isArabic) "من المدخرات" else "Savings",
                            color = AmberNeon,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            text = isolateLtr(formatDate(transaction.dateMillis, isArabic)),
                            color = colors.textMuted,
                            fontSize = 10.5.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/**
 * Lux Bottom Sheet for adding OR editing an income/expense transaction with inline math keypad,
 * category strip, date picker, and screenshot security.
 */
@Composable
fun LuxTransactionBottomSheet(
    initialType: TransactionType = TransactionType.EXPENSE,
    existingTransaction: TransactionEntity? = null,
    onDismiss: () -> Unit,
    onSave: (type: TransactionType, amount: Double, category: String, title: String, note: String, dateMillis: Long) -> Unit,
    onUpdate: ((TransactionEntity) -> Unit)? = null
) {
    val strings = AppStrings.current
    val isArabic = strings is ArabicStrings
    val colors = LiquidGlassTheme.colors
    val context = LocalContext.current
    val isScreenshotProtected = LocalScreenshotProtection.current

    var selectedType by remember(existingTransaction) {
        mutableStateOf(existingTransaction?.type ?: initialType)
    }
    var amountExpression by remember(existingTransaction) {
        val init = existingTransaction?.amount?.let { amt ->
            if (amt % 1.0 == 0.0) amt.toLong().toString() else amt.toString()
        } ?: ""
        mutableStateOf(init)
    }
    val initialCat = existingTransaction?.category
        ?: if (selectedType == TransactionType.INCOME) "salary" else "food"
    var selectedCategory by remember(existingTransaction) { mutableStateOf(initialCat) }
    var titleText by remember(existingTransaction) { mutableStateOf(existingTransaction?.title ?: "") }
    var noteText by remember(existingTransaction) { mutableStateOf(existingTransaction?.note ?: "") }
    var dateMillis by remember(existingTransaction) {
        mutableLongStateOf(existingTransaction?.dateMillis ?: System.currentTimeMillis())
    }

    val currentCategories = remember(selectedType) {
        if (selectedType == TransactionType.INCOME) {
            ExpenseCategories.getIncomeCategories()
        } else {
            ExpenseCategories.getExpenseCategories()
        }
    }

    val parsedAmount = remember(amountExpression) { evaluateLuxAmountExpression(amountExpression) }
    val canSave = parsedAmount != null && parsedAmount > 0.0

    fun openDatePicker() {
        val cal = Calendar.getInstance().apply { timeInMillis = dateMillis }
        val picker = DatePickerDialog(
            context,
            { _, y, m, d ->
                val chosen = Calendar.getInstance().apply {
                    set(Calendar.YEAR, y)
                    set(Calendar.MONTH, m)
                    set(Calendar.DAY_OF_MONTH, d)
                    set(Calendar.HOUR_OF_DAY, 12)
                    set(Calendar.MINUTE, 0)
                }
                dateMillis = chosen.timeInMillis
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
        picker.applyScreenshotProtection(isScreenshotProtected)
        picker.show()
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.dialogBackground,
        contentColor = colors.textPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.glassBorder) },
        properties = ModalBottomSheetProperties(
            securePolicy = if (isScreenshotProtected) SecureFlagPolicy.SecureOn else SecureFlagPolicy.SecureOff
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
                        text = if (existingTransaction != null) {
                            if (isArabic) "تعديل العملية" else "Edit Transaction"
                        } else if (selectedType == TransactionType.INCOME) {
                            strings.addIncome
                        } else {
                            strings.addExpense
                        },
                        color = colors.textPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("lux_tx_sheet_close")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = strings.cancel,
                            tint = colors.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Expense / Income Segmented Pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.glassSurface)
                        .border(0.75.dp, colors.glassBorderSubtle, RoundedCornerShape(16.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Triple(TransactionType.EXPENSE, strings.navExpenses, RoseNeon),
                        Triple(TransactionType.INCOME, strings.navIncome, EmeraldNeon)
                    ).forEach { (type, label, accent) ->
                        val selected = selectedType == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) accent.copy(alpha = 0.22f) else Color.Transparent)
                                .border(
                                    width = if (selected) 1.dp else 0.dp,
                                    color = if (selected) accent.copy(alpha = 0.55f) else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    selectedType = type
                                    selectedCategory = if (type == TransactionType.INCOME) "salary" else "food"
                                }
                                .testTag("lux_tx_type_${type.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (selected) accent else colors.textSecondary,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LuxAmountCalculatorField(
                    rawInput = amountExpression,
                    onRawInputChange = { amountExpression = it },
                    label = strings.amount,
                    currencyCode = strings.currencyCode,
                    accentColor = if (selectedType == TransactionType.INCOME) EmeraldNeon else RoseNeon,
                    isArabic = isArabic,
                    modifier = Modifier.testTag("lux_tx_amount_input")
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = strings.category,
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 8.dp)
                ) {
                    items(currentCategories, key = { it.id }) { cat ->
                        val isSel = selectedCategory == cat.id
                        Row(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isSel) cat.color.copy(alpha = 0.22f) else colors.glassCard
                                )
                                .border(
                                    width = if (isSel) 1.25.dp else 0.75.dp,
                                    color = if (isSel) cat.color else colors.glassBorderSubtle,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    val prevCatName = strings.categoryName(selectedCategory)
                                    selectedCategory = cat.id
                                    if (titleText.isBlank() || titleText == prevCatName) {
                                        titleText = if (isArabic) cat.nameAr else cat.nameEn
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = cat.icon,
                                contentDescription = null,
                                tint = if (isSel) cat.color else colors.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isArabic) cat.nameAr else cat.nameEn,
                                color = if (isSel) colors.textPrimary else colors.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = titleText,
                    onValueChange = { titleText = it },
                    label = { Text(if (isArabic) "العنوان أو الوصف" else "Title") },
                    placeholder = { Text(strings.categoryName(selectedCategory)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.primaryNeon,
                        unfocusedBorderColor = colors.glassBorderSubtle,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lux_tx_title_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.glassCard)
                        .border(0.75.dp, colors.glassBorderSubtle, RoundedCornerShape(14.dp))
                        .clickable { openDatePicker() }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("lux_tx_date_picker"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = colors.primaryNeon,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = isolateLtr(formatDate(dateMillis, isArabic)),
                            color = colors.textPrimary,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = if (isArabic) "تغيير التاريخ" else "Change Date",
                        color = colors.primaryNeon,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text(if (isArabic) "ملاحظة (اختياري)" else "Note (optional)") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Notes,
                            contentDescription = null,
                            tint = colors.textMuted
                        )
                    },
                    maxLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.primaryNeon,
                        unfocusedBorderColor = colors.glassBorderSubtle,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))

                GlassButton(
                    text = if (existingTransaction != null) {
                        if (isArabic) "تحديث العملية" else "Update Transaction"
                    } else strings.save,
                    enabled = canSave,
                    containerColor = if (selectedType == TransactionType.INCOME) EmeraldNeon else RoseNeon,
                    contentColor = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lux_tx_save_button"),
                    onClick = {
                        val finalAmount = parsedAmount ?: return@GlassButton
                        val finalTitle = titleText.trim().ifBlank { strings.categoryName(selectedCategory) }
                        if (existingTransaction != null && onUpdate != null) {
                            onUpdate(
                                existingTransaction.copy(
                                    type = selectedType,
                                    amount = finalAmount,
                                    category = selectedCategory,
                                    title = finalTitle,
                                    note = noteText.trim(),
                                    dateMillis = dateMillis
                                )
                            )
                        } else {
                            onSave(
                                selectedType,
                                finalAmount,
                                selectedCategory,
                                finalTitle,
                                noteText.trim(),
                                dateMillis
                            )
                        }
                        onDismiss()
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

/**
 * Streamlined Lux Bottom Sheet for creating or editing a Debt with collapsible optional scheduling.
 */
@Composable
fun LuxDebtBottomSheet(
    initialType: DebtType = DebtType.OWED_BY_ME,
    existingDebt: DebtEntity? = null,
    existingDebts: List<DebtEntity> = emptyList(),
    onAddToExistingDebt: ((targetDebt: DebtEntity, addedAmount: Double, extraNote: String, updatedDueDateMillis: Long?) -> Unit)? = null,
    onDismiss: () -> Unit,
    onSave: (
        type: DebtType,
        personName: String,
        amount: Double,
        note: String,
        dueDateMillis: Long,
        autoPay: Boolean,
        isRecurring: Boolean,
        monthlyInstallment: Double,
        installmentDay: Int,
        paidAmount: Double
    ) -> Unit
) {
    val strings = AppStrings.current
    val isArabic = strings is ArabicStrings
    val colors = LiquidGlassTheme.colors
    val isDark = colors.isDark
    val context = LocalContext.current
    val isScreenshotProtected = LocalScreenshotProtection.current

    var selectedType by remember(existingDebt) { mutableStateOf(existingDebt?.type ?: initialType) }
    var personNameText by remember(existingDebt) { mutableStateOf(existingDebt?.personName ?: "") }
    var addOnExistingMode by remember { mutableStateOf(false) }

    val matchingExistingDebts = remember(existingDebts, selectedType) {
        existingDebts.filter { it.type == selectedType }
            .sortedWith(compareBy<DebtEntity> { it.isPaid }.thenByDescending { it.createdDateMillis })
    }
    var selectedExistingDebtId by remember(matchingExistingDebts) {
        mutableLongStateOf(matchingExistingDebts.firstOrNull()?.id ?: -1L)
    }
    val selectedExistingDebt = remember(matchingExistingDebts, selectedExistingDebtId) {
        matchingExistingDebts.firstOrNull { it.id == selectedExistingDebtId }
            ?: matchingExistingDebts.firstOrNull()
    }
    val isStacking = existingDebt == null && onAddToExistingDebt != null && addOnExistingMode && selectedExistingDebt != null

    var amountExpression by remember(existingDebt) {
        val init = existingDebt?.amount?.let { a ->
            if (a % 1.0 == 0.0) a.toLong().toString() else a.toString()
        } ?: ""
        mutableStateOf(init)
    }
    var paidExpression by remember(existingDebt) {
        val init = existingDebt?.let { d ->
            val p = (d.amount - d.remainingAmount).coerceAtLeast(0.0)
            if (p > 0.0) {
                if (p % 1.0 == 0.0) p.toLong().toString() else p.toString()
            } else ""
        } ?: ""
        mutableStateOf(init)
    }
    var noteText by remember(existingDebt) { mutableStateOf(existingDebt?.note ?: "") }
    var dueDateMillis by remember(existingDebt) {
        mutableLongStateOf(existingDebt?.dueDateMillis ?: (System.currentTimeMillis() + 30L * 86400000L))
    }
    var autoPayOnDueDate by remember(existingDebt) { mutableStateOf(existingDebt?.autoPayOnDueDate ?: true) }
    var isRecurringInstallment by remember(existingDebt) {
        mutableStateOf(existingDebt?.isRecurringMonthlyInstallment ?: false)
    }
    var installmentAmountText by remember(existingDebt) {
        val init = existingDebt?.monthlyInstallmentAmount?.takeIf { it > 0 }?.let {
            if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
        } ?: ""
        mutableStateOf(init)
    }
    var installmentDay by remember(existingDebt) { mutableIntStateOf(existingDebt?.installmentDayOfMonth ?: 15) }
    var showOptionalSection by remember(existingDebt) {
        mutableStateOf(
            existingDebt != null && (
                (existingDebt.amount - existingDebt.remainingAmount) > 0.01 ||
                    existingDebt.isRecurringMonthlyInstallment ||
                    existingDebt.note.isNotBlank()
                )
        )
    }

    val contactPicker = rememberContactPickerFlow(secureScreenshots = isScreenshotProtected) { name, _, _ ->
        if (name.isNotBlank()) personNameText = name
    }

    fun openCalendarPicker() {
        val cal = Calendar.getInstance().apply { timeInMillis = dueDateMillis }
        val picker = DatePickerDialog(
            context,
            { _, y, m, d ->
                val chosen = Calendar.getInstance().apply {
                    set(Calendar.YEAR, y)
                    set(Calendar.MONTH, m)
                    set(Calendar.DAY_OF_MONTH, d)
                    set(Calendar.HOUR_OF_DAY, 12)
                    set(Calendar.MINUTE, 0)
                }
                dueDateMillis = chosen.timeInMillis
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
        picker.datePicker.minDate = System.currentTimeMillis()
        picker.applyScreenshotProtection(isScreenshotProtected)
        picker.show()
    }

    val parsedAmount = remember(amountExpression) { evaluateLuxAmountExpression(amountExpression) }
    val parsedPaid = remember(paidExpression) { evaluateLuxAmountExpression(paidExpression) ?: 0.0 }
    val parsedInstallment = remember(installmentAmountText) { evaluateLuxAmountExpression(installmentAmountText) ?: 0.0 }
    val canSave = (parsedAmount != null && parsedAmount > 0.0) &&
        (isStacking || personNameText.trim().isNotEmpty()) &&
        (!isRecurringInstallment || parsedInstallment > 0.0)

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.dialogBackground,
        contentColor = colors.textPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.glassBorder) },
        properties = ModalBottomSheetProperties(
            securePolicy = if (isScreenshotProtected) SecureFlagPolicy.SecureOn else SecureFlagPolicy.SecureOff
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
                        text = if (existingDebt != null) strings.editDebt else strings.addDebt,
                        color = colors.textPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = strings.cancel,
                            tint = colors.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Type toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.glassSurface)
                        .border(0.75.dp, colors.glassBorderSubtle, RoundedCornerShape(16.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val payableAccent = DebtColors.payable(isDark)
                    val receivableAccent = DebtColors.receivable(isDark)
                    listOf(
                        DebtType.OWED_BY_ME to (strings.debtsOwedByMe to payableAccent),
                        DebtType.OWED_TO_ME to (strings.debtsOwedToMe to receivableAccent)
                    ).forEach { (dType, meta) ->
                        val (lbl, col) = meta
                        val sel = selectedType == dType
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (sel) col.copy(alpha = 0.22f) else Color.Transparent)
                                .clickable { selectedType = dType }
                                .testTag("lux_debt_type_${dType.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = lbl,
                                color = if (sel) col else colors.textSecondary,
                                fontSize = 13.sp,
                                fontWeight = if (sel) FontWeight.ExtraBold else FontWeight.Medium
                            )
                        }
                    }
                }

                // New vs Add-to-existing toggle
                if (existingDebt == null && onAddToExistingDebt != null && matchingExistingDebts.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlassPill(
                            text = if (isArabic) "دين جديد" else "New Debt",
                            isSelected = !addOnExistingMode,
                            onClick = { addOnExistingMode = false }
                        )
                        GlassPill(
                            text = if (isArabic) "إضافة لدين حالي" else "Add to Existing",
                            isSelected = addOnExistingMode,
                            onClick = { addOnExistingMode = true }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (isStacking) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(matchingExistingDebts, key = { it.id }) { debt ->
                            val isSel = debt.id == selectedExistingDebt?.id
                            GlassPill(
                                text = "${debt.personName} (${formatDzd(debt.remainingAmount, strings.currencyCode)})",
                                isSelected = isSel,
                                onClick = { selectedExistingDebtId = debt.id }
                            )
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = personNameText,
                        onValueChange = { personNameText = it },
                        label = { Text(strings.titleOrPerson) },
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = null, tint = colors.primaryNeon)
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { contactPicker.openPicker() },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContactPhone,
                                    contentDescription = if (isArabic) "اختيار جهة اتصال" else "Pick Contact",
                                    tint = EmeraldNeon
                                )
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.primaryNeon,
                            unfocusedBorderColor = colors.glassBorderSubtle,
                            focusedTextColor = colors.textPrimary,
                            unfocusedTextColor = colors.textPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lux_debt_person_input")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                LuxAmountCalculatorField(
                    rawInput = amountExpression,
                    onRawInputChange = { amountExpression = it },
                    label = if (isStacking) {
                        if (isArabic) "المبلغ المضاف" else "Amount to Add"
                    } else strings.amount,
                    currencyCode = strings.currencyCode,
                    accentColor = if (selectedType == DebtType.OWED_BY_ME) DebtColors.payable(isDark) else DebtColors.receivable(isDark),
                    isArabic = isArabic,
                    modifier = Modifier.testTag("lux_debt_amount_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Quick Due Date strip (always visible cleanly)
                if (!isRecurringInstallment) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.glassCard)
                                .border(0.75.dp, colors.glassBorderSubtle, RoundedCornerShape(14.dp))
                                .clickable { openCalendarPicker() }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = colors.primaryNeon,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = isolateLtr(formatDate(dueDateMillis, isArabic)),
                                color = colors.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        listOf(7, 30).forEach { days ->
                            val target = System.currentTimeMillis() + days * 86400000L
                            GlassPill(
                                text = if (isArabic) "+$days ي" else "+${days}d",
                                isSelected = abs(dueDateMillis - target) < 86400000L,
                                onClick = { dueDateMillis = target }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // Collapsible Optional / Schedule Section
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.glassSurface.copy(alpha = 0.6f))
                        .clickable { showOptionalSection = !showOptionalSection }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("lux_debt_optional_toggle"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) "خيارات متقدمة (دفعة أولية، أقساط شهرية، ملاحظة)"
                        else "Advanced options (initial paid, monthly installments, note)",
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = if (showOptionalSection) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = colors.primaryNeon
                    )
                }

                AnimatedVisibility(
                    visible = showOptionalSection,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!isStacking) {
                            OutlinedTextField(
                                value = paidExpression,
                                onValueChange = { paidExpression = it },
                                label = { Text(if (isArabic) "المدفوع مسبقاً (اختياري)" else "Initial Paid (optional)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = EmeraldNeon,
                                    unfocusedBorderColor = colors.glassBorderSubtle,
                                    focusedTextColor = colors.textPrimary,
                                    unfocusedTextColor = colors.textPrimary
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GlassPill(
                                    text = strings.debtPayInFull,
                                    isSelected = !isRecurringInstallment,
                                    onClick = { isRecurringInstallment = false }
                                )
                                GlassPill(
                                    text = strings.debtMonthlyInstallments,
                                    isSelected = isRecurringInstallment,
                                    onClick = { isRecurringInstallment = true }
                                )
                            }

                            if (isRecurringInstallment) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = installmentAmountText,
                                        onValueChange = { installmentAmountText = it },
                                        label = { Text(if (isArabic) "القسط الشهري" else "Monthly Amount") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1.4f)
                                    )
                                    OutlinedTextField(
                                        value = installmentDay.toString(),
                                        onValueChange = { txt ->
                                            installmentDay = (txt.filter { it.isDigit() }.toIntOrNull() ?: 15).coerceIn(1, 28)
                                        },
                                        label = { Text(if (isArabic) "يوم الدفع" else "Day") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(0.7f)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.glassCard)
                                    .clickable { autoPayOnDueDate = !autoPayOnDueDate }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.debtAutoPay,
                                    color = colors.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = autoPayOnDueDate,
                                    onCheckedChange = { autoPayOnDueDate = it }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = noteText,
                            onValueChange = { noteText = it },
                            label = { Text(if (isArabic) "ملاحظة (اختياري)" else "Note (optional)") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                GlassButton(
                    text = strings.save,
                    enabled = canSave,
                    containerColor = if (selectedType == DebtType.OWED_BY_ME) DebtColors.payable(isDark) else DebtColors.receivable(isDark),
                    contentColor = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lux_debt_save_button"),
                    onClick = {
                        val finalAmt = parsedAmount ?: return@GlassButton
                        if (isStacking && selectedExistingDebt != null) {
                            onAddToExistingDebt?.invoke(
                                selectedExistingDebt,
                                finalAmt,
                                noteText.trim(),
                                dueDateMillis
                            )
                        } else {
                            onSave(
                                selectedType,
                                personNameText.trim(),
                                finalAmt,
                                noteText.trim(),
                                dueDateMillis,
                                autoPayOnDueDate,
                                isRecurringInstallment,
                                parsedInstallment,
                                installmentDay,
                                parsedPaid.coerceIn(0.0, finalAmt)
                            )
                        }
                        onDismiss()
                    }
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

/**
 * Lux Bottom Sheet for making a partial payment toward a debt (25% / 50% / 75% / 100% presets + wallet sync toggle).
 */
@Composable
fun LuxPartialPaymentSheet(
    debt: DebtEntity,
    onDismiss: () -> Unit,
    onConfirmPayment: (amount: Double, recordInWallet: Boolean) -> Unit
) {
    val strings = AppStrings.current
    val isArabic = strings is ArabicStrings
    val colors = LiquidGlassTheme.colors
    val isScreenshotProtected = LocalScreenshotProtection.current

    var paymentExpression by remember(debt.id) { mutableStateOf("") }
    var recordInWallet by remember { mutableStateOf(true) }
    val parsedAmt = remember(paymentExpression) { evaluateLuxAmountExpression(paymentExpression) }
    val canConfirm = parsedAmt != null && parsedAmt > 0.0 && parsedAmt <= debt.remainingAmount + 0.01

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.dialogBackground,
        contentColor = colors.textPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.glassBorder) },
        properties = ModalBottomSheetProperties(
            securePolicy = if (isScreenshotProtected) SecureFlagPolicy.SecureOn else SecureFlagPolicy.SecureOff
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "دفعة جزئية • ${debt.personName}" else "Partial Payment • ${debt.personName}",
                            color = colors.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (isArabic) {
                                "المتبقي: ${isolateLtr(formatDzd(debt.remainingAmount, strings.currencyCode))}"
                            } else {
                                "Remaining: ${formatDzd(debt.remainingAmount, strings.currencyCode)}"
                            },
                            color = EmeraldNeon,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = strings.cancel, tint = colors.textSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0.25, 0.50, 0.75, 1.0).forEach { pct ->
                        val valAmt = (debt.remainingAmount * pct)
                        val label = if (pct >= 1.0) (if (isArabic) "الكل" else "Full") else "${(pct * 100).toInt()}%"
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(EmeraldNeon.copy(alpha = 0.14f))
                                .border(0.8.dp, EmeraldNeon.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .clickable {
                                    paymentExpression = if (valAmt % 1.0 == 0.0) {
                                        valAmt.toLong().toString()
                                    } else {
                                        String.format(java.util.Locale.US, "%.2f", valAmt)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = EmeraldNeon,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LuxAmountCalculatorField(
                    rawInput = paymentExpression,
                    onRawInputChange = { paymentExpression = it },
                    label = strings.amount,
                    currencyCode = strings.currencyCode,
                    accentColor = EmeraldNeon,
                    isArabic = isArabic,
                    modifier = Modifier.testTag("lux_partial_pay_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.glassCard)
                        .clickable { recordInWallet = !recordInWallet }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) "تسجيل الحركة في الرصيد تلقائياً" else "Record payment in wallet balance",
                        color = colors.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(checked = recordInWallet, onCheckedChange = { recordInWallet = it })
                }

                Spacer(modifier = Modifier.height(16.dp))

                GlassButton(
                    text = if (isArabic) "تأكيد الدفعة" else "Confirm Payment",
                    enabled = canConfirm,
                    containerColor = EmeraldNeon,
                    contentColor = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lux_partial_pay_confirm"),
                    onClick = {
                        val amt = parsedAmt ?: return@GlassButton
                        onConfirmPayment(amt.coerceAtMost(debt.remainingAmount), recordInWallet)
                        onDismiss()
                    }
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

/**
 * Lux Bottom Sheet for configuring Monthly Salary Scheduler.
 */
@Composable
fun LuxSalarySchedulerSheet(
    currentAmount: Double,
    currentPayday: Int,
    currentEmployer: String,
    currentAutoCredit: Boolean,
    onDismiss: () -> Unit,
    onSave: (amount: Double, payday: Int, employer: String, autoCredit: Boolean) -> Unit,
    onDepositNow: () -> Unit
) {
    val strings = AppStrings.current
    val isArabic = strings is ArabicStrings
    val colors = LiquidGlassTheme.colors
    val isScreenshotProtected = LocalScreenshotProtection.current

    var amountExpression by remember {
        mutableStateOf(
            if (currentAmount > 0.0) {
                if (currentAmount % 1.0 == 0.0) currentAmount.toLong().toString() else currentAmount.toString()
            } else ""
        )
    }
    var payday by remember { mutableIntStateOf(currentPayday.coerceIn(1, 28)) }
    var employer by remember { mutableStateOf(currentEmployer) }
    var autoCredit by remember { mutableStateOf(currentAutoCredit) }

    val parsedAmount = remember(amountExpression) { evaluateLuxAmountExpression(amountExpression) ?: 0.0 }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.dialogBackground,
        contentColor = colors.textPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.glassBorder) },
        properties = ModalBottomSheetProperties(
            securePolicy = if (isScreenshotProtected) SecureFlagPolicy.SecureOn else SecureFlagPolicy.SecureOff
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
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Work, contentDescription = null, tint = EmeraldNeon, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.salarySchedulerTitle,
                            color = colors.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = strings.cancel, tint = colors.textSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LuxAmountCalculatorField(
                    rawInput = amountExpression,
                    onRawInputChange = { amountExpression = it },
                    label = if (isArabic) "مبلغ الراتب الشهري" else "Monthly Salary",
                    currencyCode = strings.currencyCode,
                    accentColor = EmeraldNeon,
                    isArabic = isArabic,
                    modifier = Modifier.testTag("lux_salary_amount_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isArabic) "يوم الصرف الشهري: $payday" else "Payday of Month: $payday",
                    color = colors.textSecondary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Slider(
                    value = payday.toFloat(),
                    onValueChange = { payday = it.toInt().coerceIn(1, 28) },
                    valueRange = 1f..28f,
                    colors = SliderDefaults.colors(
                        thumbColor = EmeraldNeon,
                        activeTrackColor = EmeraldNeon
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = employer,
                    onValueChange = { employer = it },
                    label = { Text(if (isArabic) "جهة العمل / المصدر" else "Employer / Source") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.glassCard)
                        .clickable { autoCredit = !autoCredit }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) "إيداع تلقائي كل شهر في يوم $payday" else "Auto-credit on day $payday",
                        color = colors.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(checked = autoCredit, onCheckedChange = { autoCredit = it })
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (parsedAmount > 0.0) {
                        GlassButton(
                            text = if (isArabic) "إيداع الآن" else "Deposit Now",
                            containerColor = CyanNeon.copy(alpha = 0.2f),
                            contentColor = CyanNeon,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onSave(parsedAmount, payday, employer.trim(), autoCredit)
                                onDepositNow()
                                onDismiss()
                            }
                        )
                    }
                    GlassButton(
                        text = strings.save,
                        enabled = parsedAmount > 0.0,
                        containerColor = EmeraldNeon,
                        contentColor = Color.White,
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("lux_salary_save_button"),
                        onClick = {
                            onSave(parsedAmount, payday, employer.trim(), autoCredit)
                            onDismiss()
                        }
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

/**
 * Lux Bottom Sheet for editing the Vault Savings Goal with quick target presets.
 */
@Composable
fun LuxSavingsGoalSheet(
    currentGoalAmount: Double,
    isArabic: Boolean,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    val strings = AppStrings.current
    val colors = LiquidGlassTheme.colors
    val isScreenshotProtected = LocalScreenshotProtection.current
    var goalExpression by remember {
        mutableStateOf(
            if (currentGoalAmount > 0.0) {
                if (currentGoalAmount % 1.0 == 0.0) currentGoalAmount.toLong().toString() else currentGoalAmount.toString()
            } else ""
        )
    }
    val parsedGoal = remember(goalExpression) { evaluateLuxAmountExpression(goalExpression) ?: 0.0 }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.dialogBackground,
        contentColor = colors.textPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.glassBorder) },
        properties = ModalBottomSheetProperties(
            securePolicy = if (isScreenshotProtected) SecureFlagPolicy.SecureOn else SecureFlagPolicy.SecureOff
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Flag, contentDescription = null, tint = AmberNeon, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isArabic) "تحديد هدف الادخار" else "Set Savings Goal",
                            color = colors.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = strings.cancel, tint = colors.textSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LuxAmountCalculatorField(
                    rawInput = goalExpression,
                    onRawInputChange = { goalExpression = it },
                    label = if (isArabic) "مبلغ الهدف" else "Goal Target",
                    currencyCode = strings.currencyCode,
                    accentColor = AmberNeon,
                    isArabic = isArabic,
                    modifier = Modifier.testTag("lux_savings_goal_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf(50_000L, 100_000L, 250_000L, 500_000L, 1_000_000L)) { preset ->
                        GlassPill(
                            text = isolateLtr(formatDzd(preset.toDouble(), strings.currencyCode)),
                            isSelected = parsedGoal.toLong() == preset,
                            onClick = { goalExpression = preset.toString() }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (currentGoalAmount > 0.0) {
                        GlassButton(
                            text = if (isArabic) "إزالة الهدف" else "Clear",
                            containerColor = RoseNeon.copy(alpha = 0.2f),
                            contentColor = RoseNeon,
                            modifier = Modifier.weight(0.9f),
                            onClick = {
                                onSave(0.0)
                                onDismiss()
                            }
                        )
                    }
                    GlassButton(
                        text = strings.save,
                        enabled = parsedGoal > 0.0,
                        containerColor = AmberNeon,
                        contentColor = Color(0xFF1A1200),
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("lux_savings_goal_save"),
                        onClick = {
                            onSave(parsedGoal)
                            onDismiss()
                        }
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

/**
 * Person Ledger View for DebtScreen: groups all debts by normalized personName,
 * displaying net balance per person and expandable individual ModernDebtCards.
 */
@Composable
fun LuxPersonDebtLedgerSection(
    debts: List<DebtEntity>,
    currencyCode: String,
    expandedDebtIds: Set<Long>,
    onToggleExpandDebt: (Long) -> Unit,
    onPartialPayClick: (DebtEntity) -> Unit,
    onAddMoreClick: (DebtEntity) -> Unit,
    onPayNow: (DebtEntity) -> Unit,
    onEdit: (DebtEntity) -> Unit,
    onDelete: (DebtEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LiquidGlassTheme.colors
    val strings = AppStrings.current
    val isArabic = strings is ArabicStrings
    val isDark = colors.isDark
    val tnumStyle = remember { TextStyle(fontFeatureSettings = "tnum") }

    val grouped = remember(debts) {
        debts.groupBy { it.personName.trim().lowercase() }
            .values
            .map { list ->
                list.sortedWith(compareBy<DebtEntity> { it.isPaid }.thenByDescending { it.createdDateMillis })
            }
            .sortedByDescending { list -> list.filter { !it.isPaid }.sumOf { it.remainingAmount } }
    }

    val expandedPeople = remember { mutableStateMapOf<String, Boolean>() }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        grouped.forEach { personDebts ->
            val first = personDebts.first()
            val key = first.personName.trim().lowercase()
            val isExpanded = expandedPeople[key] ?: false
            val payableRemaining = personDebts.filter { it.type == DebtType.OWED_BY_ME && !it.isPaid }.sumOf { it.remainingAmount }
            val receivableRemaining = personDebts.filter { it.type == DebtType.OWED_TO_ME && !it.isPaid }.sumOf { it.remainingAmount }
            val netPerson = receivableRemaining - payableRemaining
            val totalOrig = personDebts.sumOf { it.amount }.coerceAtLeast(1.0)
            val totalPaid = personDebts.sumOf { (it.amount - it.remainingAmount).coerceAtLeast(0.0) }
            val progress = (totalPaid / totalOrig).toFloat().coerceIn(0f, 1f)
            val allSettled = personDebts.all { it.isPaid }
            val accent = when {
                allSettled -> DebtColors.settled(isDark)
                netPerson >= 0.0 -> DebtColors.receivable(isDark)
                else -> DebtColors.payable(isDark)
            }

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lux_person_ledger_$key"),
                shape = RoundedCornerShape(20.dp),
                cornerRadius = 20.dp,
                backgroundColor = colors.glassCard,
                borderColor = accent.copy(alpha = 0.35f),
                borderWidth = 0.75.dp,
                breathingGlow = false,
                onClick = { expandedPeople[key] = !isExpanded }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = first.personName.trim().take(1).uppercase(),
                                color = accent,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = first.personName,
                                color = colors.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val activeCount = personDebts.count { !it.isPaid }
                            Text(
                                text = if (isArabic) {
                                    "${personDebts.size} سجلات • $activeCount نشط"
                                } else {
                                    "${personDebts.size} records • $activeCount active"
                                },
                                color = colors.textMuted,
                                fontSize = 11.5.sp
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            val isStealth = LocalStealthMode.current
                            val netText = when {
                                allSettled -> if (isArabic) "خالص" else "Settled"
                                isStealth -> "••••••"
                                else -> {
                                    val sign = if (netPerson >= 0.0) "+" else "-"
                                    isolateLtr("$sign${formatDzd(abs(netPerson), currencyCode)}")
                                }
                            }
                            Text(
                                text = netText,
                                color = accent,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                style = tnumStyle
                            )
                            Icon(
                                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = colors.textMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(50)),
                        color = accent,
                        trackColor = colors.glassSurface
                    )

                    AnimatedVisibility(
                        visible = isExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HorizontalDivider(color = colors.glassBorderSubtle.copy(alpha = 0.5f))
                            personDebts.forEach { d ->
                                ModernDebtCard(
                                    debt = d,
                                    currencyCode = currencyCode,
                                    isExpanded = d.id in expandedDebtIds,
                                    onToggleExpand = { onToggleExpandDebt(d.id) },
                                    onPartialPayClick = { onPartialPayClick(d) },
                                    onAddMoreClick = { onAddMoreClick(d) },
                                    onPayNow = { onPayNow(d) },
                                    onEdit = { onEdit(d) },
                                    onDelete = { onDelete(d) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
