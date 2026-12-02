package com.example.ui.components.lux

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.data.ExpenseCategories
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.sms.SmsSuggestionEntry
import com.example.ui.components.GlassCard
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.ArabicStrings
import com.example.ui.i18n.formatDzd
import com.example.ui.i18n.formatDzdAmount
import com.example.ui.i18n.isolateLtr
import com.example.ui.theme.AmberNeon
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.LiquidGlassTheme
import com.example.ui.theme.LocalReduceMotionEnabled
import com.example.ui.theme.LuxArabicFontFamily
import com.example.ui.theme.LuxDisplayFontFamily
import com.example.ui.theme.LuxMonoFontFamily
import com.example.ui.theme.RoseNeon
import java.util.Calendar
import java.util.Locale

/**
 * Safely evaluates a simple arithmetic expression like "1200 + 350", "2500*2", or "1800.5".
 */
fun evaluateLuxAmountExpression(raw: String): Double? {
    val cleaned = raw.replace(" ", "").replace(",", ".")
    if (cleaned.isBlank()) return null
    cleaned.toDoubleOrNull()?.let { return it.takeIf { d -> d.isFinite() && d >= 0.0 } }

    return try {
        val tokens = mutableListOf<String>()
        var num = StringBuilder()
        for (i in cleaned.indices) {
            val c = cleaned[i]
            if (c.isDigit() || c == '.') {
                num.append(c)
            } else if (c in listOf('+', '-', '*', '/', '×', '÷')) {
                if (num.isNotEmpty()) {
                    tokens.add(num.toString())
                    num = StringBuilder()
                }
                val op = when (c) {
                    '×' -> "*"
                    '÷' -> "/"
                    else -> c.toString()
                }
                tokens.add(op)
            }
        }
        if (num.isNotEmpty()) tokens.add(num.toString())
        if (tokens.isEmpty()) return null

        // First pass: * and /
        val afterMulDiv = mutableListOf<String>()
        var idx = 0
        while (idx < tokens.size) {
            val t = tokens[idx]
            if ((t == "*" || t == "/") && afterMulDiv.isNotEmpty() && idx + 1 < tokens.size) {
                val left = afterMulDiv.removeAt(afterMulDiv.lastIndex).toDoubleOrNull() ?: return null
                val right = tokens[idx + 1].toDoubleOrNull() ?: return null
                val res = if (t == "*") left * right else if (right != 0.0) left / right else return null
                afterMulDiv.add(res.toString())
                idx += 2
            } else {
                afterMulDiv.add(t)
                idx += 1
            }
        }

        // Second pass: + and -
        var acc = afterMulDiv.firstOrNull()?.toDoubleOrNull() ?: return null
        var j = 1
        while (j + 1 < afterMulDiv.size) {
            val op = afterMulDiv[j]
            val rhs = afterMulDiv[j + 1].toDoubleOrNull() ?: return null
            acc = when (op) {
                "+" -> acc + rhs
                "-" -> acc - rhs
                else -> acc
            }
            j += 2
        }
        acc.takeIf { it.isFinite() && it >= 0.0 }
    } catch (_: Exception) {
        null
    }
}

@Composable
fun LuxSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    accentColor: Color = LiquidGlassTheme.colors.primaryNeon
) {
    val colors = LiquidGlassTheme.colors
    var isFocused by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.glassSurface.copy(alpha = 0.85f))
            .border(
                width = if (isFocused) 1.3.dp else 0.8.dp,
                color = if (isFocused) accentColor.copy(alpha = 0.85f) else colors.glassBorderSubtle,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            tint = if (isFocused) accentColor else colors.textMuted,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    color = colors.textMuted,
                    fontSize = 13.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                textStyle = TextStyle(
                    color = colors.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                ),
                singleLine = true,
                cursorBrush = SolidColor(accentColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { isFocused = it.isFocused }
            )
        }
        if (query.isNotEmpty()) {
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable { onQueryChange("") },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(colors.glassCard),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun LuxAmountCalculatorField(
    rawInput: String,
    onRawInputChange: (String) -> Unit,
    label: String,
    currencyCode: String,
    accentColor: Color,
    isArabic: Boolean,
    modifier: Modifier = Modifier,
    quickChips: List<Long> = listOf(500L, 1000L, 2000L, 5000L, 10000L)
) {
    val colors = LiquidGlassTheme.colors
    var isFocused by remember { mutableStateOf(false) }
    val evaluated = remember(rawInput) { evaluateLuxAmountExpression(rawInput) }
    val hasOperator = remember(rawInput) {
        rawInput.any { it in listOf('+', '-', '*', '/', '×', '÷') }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.glassSurface.copy(alpha = 0.88f))
                .border(
                    width = if (isFocused) 1.5.dp else 1.dp,
                    color = if (isFocused) accentColor else colors.glassBorderSubtle,
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$label ($currencyCode)",
                        color = if (isFocused) accentColor else colors.textSecondary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Calculate,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (isArabic) "يدعم + و - و *" else "Supports + - *",
                            color = colors.textMuted,
                            fontSize = 10.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = rawInput,
                        onValueChange = { input ->
                            onRawInputChange(
                                input.filter { ch ->
                                    ch.isDigit() || ch == '.' || ch in listOf('+', '-', '*', '/', '×', '÷', ' ')
                                }
                            )
                        },
                        textStyle = TextStyle(
                            color = colors.textPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = LuxMonoFontFamily,
                            textDirection = TextDirection.Ltr
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        singleLine = true,
                        cursorBrush = SolidColor(accentColor),
                        modifier = Modifier
                            .weight(1f)
                            .onFocusChanged { isFocused = it.isFocused }
                    )
                    if (hasOperator && evaluated != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(accentColor.copy(alpha = 0.16f))
                                .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .clickable {
                                    val clean = if (evaluated % 1.0 == 0.0) {
                                        evaluated.toLong().toString()
                                    } else {
                                        String.format(Locale.US, "%.2f", evaluated)
                                    }
                                    onRawInputChange(clean)
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = isolateLtr("= ${formatDzdAmount(evaluated, currencyCode, false)}"),
                                color = accentColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = LuxMonoFontFamily
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickChips.forEach { addVal ->
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.12f))
                        .border(1.dp, accentColor.copy(alpha = 0.35f), CircleShape)
                        .clickable {
                            val current = evaluateLuxAmountExpression(rawInput) ?: 0.0
                            val next = current + addVal
                            onRawInputChange(
                                if (next % 1.0 == 0.0) next.toLong().toString()
                                else String.format(Locale.US, "%.2f", next)
                            )
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = isolateLtr("+${formatDzdAmount(addVal.toDouble(), "", false).trim()}"),
                        color = accentColor,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = LuxMonoFontFamily
                    )
                }
            }
            if (rawInput.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(CircleShape)
                        .background(RoseNeon.copy(alpha = 0.12f))
                        .border(1.dp, RoseNeon.copy(alpha = 0.35f), CircleShape)
                        .clickable { onRawInputChange("") }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isArabic) "مسح" else "Clear",
                        color = RoseNeon,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

data class LuxTransactionGroup(
    val key: String,
    val title: String,
    val netAmount: Double,
    val items: List<TransactionEntity>
)

fun groupTransactionsByTimeBucket(
    transactions: List<TransactionEntity>,
    isArabic: Boolean
): List<LuxTransactionGroup> {
    if (transactions.isEmpty()) return emptyList()

    val calNow = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val todayStart = calNow.timeInMillis
    val yesterdayStart = todayStart - 86_400_000L
    val weekStart = todayStart - 6L * 86_400_000L
    val monthStart = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    val buckets = linkedMapOf<String, MutableList<TransactionEntity>>()
    transactions.sortedByDescending { it.dateMillis }.forEach { tx ->
        val key = when {
            tx.dateMillis >= todayStart -> "today"
            tx.dateMillis >= yesterdayStart -> "yesterday"
            tx.dateMillis >= weekStart -> "week"
            tx.dateMillis >= monthStart -> "month"
            else -> "older"
        }
        buckets.getOrPut(key) { mutableListOf() }.add(tx)
    }

    return buckets.map { (key, list) ->
        val title = when (key) {
            "today" -> if (isArabic) "اليوم" else "Today"
            "yesterday" -> if (isArabic) "أمس" else "Yesterday"
            "week" -> if (isArabic) "هذا الأسبوع" else "This Week"
            "month" -> if (isArabic) "هذا الشهر" else "This Month"
            else -> if (isArabic) "أقدم" else "Older"
        }
        val net = list.sumOf { if (it.type == TransactionType.INCOME) it.amount else -it.amount }
        LuxTransactionGroup(
            key = key,
            title = title,
            netAmount = net,
            items = list
        )
    }
}

@Composable
fun LuxDateGroupHeader(
    title: String,
    netAmount: Double,
    currencyCode: String,
    isStealth: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LiquidGlassTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = colors.textSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        val netColor = when {
            netAmount > 0 -> EmeraldNeon
            netAmount < 0 -> RoseNeon
            else -> colors.textMuted
        }
        val sign = if (netAmount > 0) "+" else ""
        Text(
            text = if (isStealth) "••••" else isolateLtr("$sign${formatDzd(netAmount, currencyCode)}"),
            color = netColor,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            style = TextStyle(fontFeatureSettings = "tnum", fontFamily = LuxMonoFontFamily)
        )
    }
}

@Composable
fun LuxUndoDeleteBar(
    deletedTitle: String,
    isArabic: Boolean,
    onUndo: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LiquidGlassTheme.colors
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("lux_undo_delete_bar"),
        backgroundColor = colors.dialogBackground,
        borderColor = AmberNeon.copy(alpha = 0.6f),
        shape = RoundedCornerShape(18.dp),
        breathingGlow = false
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isArabic) "تم حذف المعاملة" else "Transaction deleted",
                    color = colors.textPrimary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = deletedTitle,
                    color = colors.textMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(AmberNeon.copy(alpha = 0.18f))
                    .border(1.dp, AmberNeon.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .clickable(onClick = onUndo)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Undo,
                        contentDescription = null,
                        tint = AmberNeon,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (isArabic) "تراجع" else "UNDO",
                        color = AmberNeon,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = if (isArabic) "إغلاق" else "Dismiss",
                    tint = colors.textMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/**
 * Interactive Analytics & Net Worth Breakdown Card for Lux Design.
 */
@Composable
fun LuxNetWorthAndAnalyticsCard(
    availableWallet: Double,
    savingsBalance: Double,
    ccpBalance: Double,
    goldDzd: Double,
    cryptoDzd: Double,
    totalDebtsOwedByMe: Double,
    transactions: List<TransactionEntity>,
    currencyCode: String,
    isArabic: Boolean,
    isStealth: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LiquidGlassTheme.colors
    val strings = AppStrings.current
    var selectedSliceCat by remember { mutableStateOf<String?>(null) }

    val netWorth = availableWallet + savingsBalance + (if (ccpBalance > 0) ccpBalance else 0.0) +
        goldDzd + cryptoDzd - totalDebtsOwedByMe

    // Top expense categories
    val expenses = remember(transactions) {
        transactions.filter { it.type == TransactionType.EXPENSE && it.amount > 0 }
    }
    val totalExpense = remember(expenses) { expenses.sumOf { it.amount }.coerceAtLeast(1.0) }
    val categorySlices = remember(expenses) {
        val grouped = expenses
            .groupBy { ExpenseCategories.findCategory(it.category).id }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
        val sorted = grouped.entries
            .map { it.key to it.value }
            .sortedByDescending { it.second }
        if (sorted.size <= 5) {
            sorted
        } else {
            val top = sorted.take(4).toMutableList()
            val restSum = sorted.drop(4).sumOf { it.second }
            val otherIdx = top.indexOfFirst { it.first == "other" }
            if (otherIdx >= 0) {
                val prev = top[otherIdx]
                top[otherIdx] = prev.first to (prev.second + restSum)
            } else {
                top.add("other" to restSum)
            }
            top.sortedByDescending { it.second }
        }
    }

    // 7-day cashflow sparkline points
    val dailyBars = remember(transactions) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val todayStart = cal.timeInMillis
        (6 downTo 0).map { daysAgo ->
            val start = todayStart - daysAgo * 86_400_000L
            val end = start + 86_400_000L
            val dayTxs = transactions.filter { it.dateMillis in start until end }
            val inc = dayTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
            val exp = dayTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
            inc to exp
        }
    }

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("lux_analytics_networth_card"),
        backgroundColor = colors.glassCard,
        borderColor = colors.primaryNeon.copy(alpha = 0.35f),
        shape = RoundedCornerShape(24.dp),
        isHero = false
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Net Worth Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PieChart,
                            contentDescription = null,
                            tint = colors.primaryNeon,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "صافي الثروة والتحليلات (Lux)" else "Net Worth & Analytics (Lux)",
                            color = colors.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isStealth) "•••••••• $currencyCode" else isolateLtr(formatDzd(netWorth, currencyCode)),
                        color = if (netWorth >= 0) EmeraldNeon else RoseNeon,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        style = TextStyle(
                            fontFeatureSettings = "tnum",
                            fontFamily = if (isArabic) LuxArabicFontFamily else LuxDisplayFontFamily
                        )
                    )
                }

                // 7-Day Sparkline mini box
                val maxDay = remember(dailyBars) {
                    dailyBars.maxOfOrNull { maxOf(it.first, it.second) }?.coerceAtLeast(1.0) ?: 1.0
                }
                Column(horizontalAlignment = Alignment.End) {
                    Canvas(
                        modifier = Modifier
                            .width(92.dp)
                            .height(34.dp)
                    ) {
                        val barW = size.width / (dailyBars.size * 2f)
                        dailyBars.forEachIndexed { idx, (inc, exp) ->
                            val x = idx * (size.width / dailyBars.size)
                            val incH = ((inc / maxDay).toFloat() * size.height).coerceAtLeast(2f)
                            val expH = ((exp / maxDay).toFloat() * size.height).coerceAtLeast(2f)
                            drawRoundRect(
                                color = EmeraldNeon.copy(alpha = 0.85f),
                                topLeft = Offset(x, size.height - incH),
                                size = Size(barW * 0.78f, incH)
                            )
                            drawRoundRect(
                                color = RoseNeon.copy(alpha = 0.85f),
                                topLeft = Offset(x + barW * 0.9f, size.height - expH),
                                size = Size(barW * 0.78f, expH)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isArabic) "تدفق 7 أيام" else "7D Cashflow",
                        color = colors.textMuted,
                        fontSize = 10.sp
                    )
                }
            }

            // Net Worth Asset Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NetWorthMiniChip(
                    label = if (isArabic) "الرصيد" else "Wallet",
                    amount = availableWallet,
                    color = CyanNeon,
                    currencyCode = currencyCode,
                    isStealth = isStealth
                )
                NetWorthMiniChip(
                    label = if (isArabic) "الادخار" else "Savings",
                    amount = savingsBalance,
                    color = EmeraldNeon,
                    currencyCode = currencyCode,
                    isStealth = isStealth
                )
                if (ccpBalance > 0) {
                    NetWorthMiniChip(
                        label = "CCP",
                        amount = ccpBalance,
                        color = Color(0xFF818CF8),
                        currencyCode = currencyCode,
                        isStealth = isStealth
                    )
                }
                if (goldDzd > 0) {
                    NetWorthMiniChip(
                        label = if (isArabic) "الذهب" else "Gold",
                        amount = goldDzd,
                        color = AmberNeon,
                        currencyCode = currencyCode,
                        isStealth = isStealth
                    )
                }
                if (cryptoDzd > 0) {
                    NetWorthMiniChip(
                        label = if (isArabic) "كريبتو" else "Crypto",
                        amount = cryptoDzd,
                        color = Color(0xFFF0B90B),
                        currencyCode = currencyCode,
                        isStealth = isStealth
                    )
                }
                if (totalDebtsOwedByMe > 0) {
                    NetWorthMiniChip(
                        label = if (isArabic) "الديون" else "Debts",
                        amount = -totalDebtsOwedByMe,
                        color = RoseNeon,
                        currencyCode = currencyCode,
                        isStealth = isStealth
                    )
                }
            }

            // Donut Chart of Expense Breakdown
            if (categorySlices.isNotEmpty()) {
                HorizontalDivider(color = colors.glassBorderSubtle, thickness = 0.6.dp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier.size(104.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val reduceMotion = LocalReduceMotionEnabled.current
                        var donutStarted by remember { mutableStateOf(false) }
                        LaunchedEffect(Unit) { donutStarted = true }
                        val animProgress by animateFloatAsState(
                            targetValue = if (donutStarted || reduceMotion) 1f else 0f,
                            animationSpec = tween(if (reduceMotion) 0 else 750),
                            label = "donut_anim"
                        )
                        Canvas(modifier = Modifier.size(100.dp)) {
                            var startAngle = -90f
                            val strokeW = 16.dp.toPx()
                            val arcSize = Size(size.width - strokeW, size.height - strokeW)
                            val topLeft = Offset(strokeW / 2f, strokeW / 2f)
                            categorySlices.forEach { (catId, amount) ->
                                val spec = ExpenseCategories.findCategory(catId)
                                val sweep = ((amount / totalExpense).toFloat() * 360f * animProgress).coerceAtLeast(4f)
                                val isSel = selectedSliceCat == null || selectedSliceCat == catId
                                drawArc(
                                    color = spec.color.copy(alpha = if (isSel) 0.95f else 0.28f),
                                    startAngle = startAngle,
                                    sweepAngle = (sweep - 3f).coerceAtLeast(2f),
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = if (selectedSliceCat == catId) strokeW * 1.18f else strokeW, cap = StrokeCap.Round)
                                )
                                startAngle += sweep
                            }
                        }
                        val focusAmt = selectedSliceCat?.let { sel ->
                            categorySlices.firstOrNull { it.first == sel }?.second
                        } ?: expenses.sumOf { it.amount }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = selectedSliceCat?.let { strings.categoryName(it) }
                                    ?: if (isArabic) "المصاريف" else "Spent",
                                color = colors.textMuted,
                                fontSize = 9.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isStealth) "•••" else isolateLtr(formatDzdAmount(focusAmt, "", false).trim()),
                                color = colors.textPrimary,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                style = TextStyle(fontFeatureSettings = "tnum", fontFamily = LuxMonoFontFamily)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categorySlices.forEach { (catId, amt) ->
                            val spec = ExpenseCategories.findCategory(catId)
                            val pct = ((amt / totalExpense) * 100.0).toInt().coerceIn(1, 100)
                            val isSelected = selectedSliceCat == catId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) spec.color.copy(alpha = 0.14f) else Color.Transparent)
                                    .clickable {
                                        selectedSliceCat = if (selectedSliceCat == catId) null else catId
                                    }
                                    .padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(spec.color)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.categoryName(catId),
                                    color = colors.textPrimary,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (isArabic) "$pct٪" else "$pct%",
                                    color = spec.color,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    style = TextStyle(fontFeatureSettings = "tnum", fontFamily = LuxMonoFontFamily)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NetWorthMiniChip(
    label: String,
    amount: Double,
    color: Color,
    currencyCode: String,
    isStealth: Boolean
) {
    val colors = LiquidGlassTheme.colors
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.11f))
            .border(0.75.dp, color.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = colors.textMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = if (isStealth) "••••" else isolateLtr(formatDzdAmount(amount, currencyCode, false)),
            color = color,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            style = TextStyle(fontFeatureSettings = "tnum", fontFamily = LuxMonoFontFamily)
        )
    }
}

/**
 * Compact Collapsible BaridiMob SMS Banner for Lux Design so the main balance hero stays anchored at top.
 */
@Composable
fun LuxCompactSmsBanner(
    suggestions: List<SmsSuggestionEntry>,
    isStealth: Boolean,
    isArabic: Boolean,
    currencyCode: String,
    onQuickAccept: (SmsSuggestionEntry) -> Unit,
    onDismiss: (String) -> Unit,
    onOpenSyncCenter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val latest = suggestions.firstOrNull() ?: return
    val colors = LiquidGlassTheme.colors
    var expanded by remember { mutableStateOf(false) }
    val accent = if (latest.isExpense) RoseNeon else EmeraldNeon

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("lux_compact_sms_banner"),
        backgroundColor = colors.glassCard,
        borderColor = AmberNeon.copy(alpha = 0.45f),
        shape = RoundedCornerShape(18.dp),
        isHero = false,
        onClick = { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(AmberNeon.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Sms,
                        contentDescription = null,
                        tint = AmberNeon,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isArabic) {
                            "${suggestions.size} عملية بريدي موب بانتظار التأكيد"
                        } else {
                            "${suggestions.size} BaridiMob SMS pending"
                        },
                        color = colors.textPrimary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isStealth) "••••••" else {
                            val sign = if (latest.isExpense) "-" else "+"
                            val title = if (isArabic) latest.suggestedTitleAr else latest.suggestedTitleEn
                            "$title • ${isolateLtr("$sign${formatDzd(latest.amount, currencyCode)}")}"
                        },
                        color = accent,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(EmeraldNeon.copy(alpha = 0.18f))
                                .border(1.dp, EmeraldNeon.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .clickable { onQuickAccept(latest) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Check, null, tint = EmeraldNeon, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isArabic) "اعتماد" else "Accept",
                                    color = EmeraldNeon,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.glassSurface)
                                .border(1.dp, colors.glassBorderSubtle, RoundedCornerShape(12.dp))
                                .clickable { onOpenSyncCenter() }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isArabic) "مراجعة الكل" else "Review All",
                                color = colors.primaryNeon,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(RoseNeon.copy(alpha = 0.12f))
                                .clickable { onDismiss(latest.id) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Close, null, tint = RoseNeon, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }
        }
    }
}
