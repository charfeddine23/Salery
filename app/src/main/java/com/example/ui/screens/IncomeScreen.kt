package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.ui.components.AddTransactionDialog
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPill
import com.example.ui.components.LiquidEmptyStateCard
import com.example.ui.components.edgeFadeVerticalContentPadding
import com.example.ui.components.lux.LuxDateGroupHeader
import com.example.ui.components.lux.LuxSearchBar
import com.example.ui.components.lux.LuxSwipeableTransactionRow
import com.example.ui.components.lux.LuxUndoDeleteBar
import com.example.ui.components.lux.groupTransactionsByTimeBucket
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.ArabicStrings
import com.example.ui.i18n.LocalStealthMode
import com.example.ui.i18n.StringsBundle
import com.example.ui.i18n.formatDzd
import com.example.ui.i18n.isolateLtr
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.LiquidGlassTheme
import com.example.ui.theme.LocalAdaptiveDimens
import com.example.ui.theme.LocalAdaptiveLayoutInfo
import com.example.ui.theme.LocalAdaptiveTypography
import com.example.ui.theme.LocalLuxDesignEnabled

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IncomeScreen(
    transactions: List<TransactionEntity>,
    onAddIncomeClick: () -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    onUpdateTransaction: (TransactionEntity) -> Unit = {},
    onRestoreTransaction: (TransactionEntity) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = AppStrings.current
    val isArabic = strings is ArabicStrings
    val colors = LiquidGlassTheme.colors
    val isStealth = LocalStealthMode.current
    val isLux = LocalLuxDesignEnabled.current
    val layoutInfo = LocalAdaptiveLayoutInfo.current
    val dimens = LocalAdaptiveDimens.current
    val typo = LocalAdaptiveTypography.current

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf<String?>(null) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var recentlyDeletedTx by remember { mutableStateOf<TransactionEntity?>(null) }

    LaunchedEffect(recentlyDeletedTx?.id) {
        if (recentlyDeletedTx != null) {
            kotlinx.coroutines.delay(4500L)
            recentlyDeletedTx = null
        }
    }

    val incomeList = transactions.filter { it.type == TransactionType.INCOME }
    val totalIncome = incomeList.sumOf { it.amount }

    val filteredList = incomeList.filter { item ->
        val matchesSearch = item.title.contains(searchQuery, ignoreCase = true) ||
                item.note.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategoryFilter == null || item.category.equals(selectedCategoryFilter, ignoreCase = true)
        matchesSearch && matchesCategory
    }

    val availableCategories = listOf("salary", "freelance", "investment", "gift", "other")

    Box(modifier = modifier.fillMaxSize()) {
        if (layoutInfo.columns >= 2) {
            // Adaptive 2-column layout for tablets and landscape
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = dimens.screenPaddingH),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingLg)
            ) {
                // Left Column: Total Income Hero Card + Category Filters
                LazyColumn(
                    modifier = Modifier
                        .weight(0.9f)
                        .fillMaxHeight(),
                    contentPadding = edgeFadeVerticalContentPadding(),
                    verticalArrangement = Arrangement.spacedBy(dimens.spacingMd)
                ) {
                    item { Spacer(modifier = Modifier.height(dimens.spacingXs)) }

                    item {
                        TotalIncomeHeroCard(
                            totalIncome = totalIncome,
                            strings = strings,
                            dimens = dimens,
                            typo = typo,
                            onAddIncomeClick = onAddIncomeClick
                        )
                    }

                    item {
                        Text(
                            text = strings.category,
                            color = colors.textPrimary,
                            fontSize = typo.titleSm,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = dimens.spacingSm)
                        )
                    }

                    item {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(dimens.spacingSm),
                            verticalArrangement = Arrangement.spacedBy(dimens.spacingSm),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            GlassPill(
                                text = strings.allFilter,
                                isSelected = selectedCategoryFilter == null,
                                onClick = { selectedCategoryFilter = null }
                            )
                            availableCategories.forEach { cat ->
                                GlassPill(
                                    text = strings.categoryName(cat),
                                    isSelected = selectedCategoryFilter == cat,
                                    onClick = { selectedCategoryFilter = if (selectedCategoryFilter == cat) null else cat }
                                )
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(dimens.spacingXl)) }
                }

                // Right Column: Search & Income Transactions List
                LazyColumn(
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight(),
                    contentPadding = edgeFadeVerticalContentPadding(),
                    verticalArrangement = Arrangement.spacedBy(dimens.spacingMd)
                ) {
                    item { Spacer(modifier = Modifier.height(dimens.spacingXs)) }

                    item {
                        if (isLux) {
                            LuxSearchBar(
                                query = searchQuery,
                                onQueryChange = { searchQuery = it },
                                placeholder = strings.searchPlaceholder,
                                accentColor = EmeraldNeon
                            )
                        } else {
                            IncomeSearchBar(
                                searchQuery = searchQuery,
                                onSearchChange = { searchQuery = it },
                                strings = strings,
                                dimens = dimens,
                                typo = typo
                            )
                        }
                    }

                    if (filteredList.isEmpty()) {
                        item {
                            LiquidEmptyStateCard(
                                title = strings.emptyIncomeTitle,
                                description = strings.emptyIncomeDesc,
                                icon = Icons.Default.TrendingUp,
                                iconColor = EmeraldNeon,
                                actionText = strings.addFirstIncome,
                                onActionClick = onAddIncomeClick
                            )
                        }
                    } else if (isLux) {
                        val groups = groupTransactionsByTimeBucket(filteredList, isArabic)
                        groups.forEach { grp ->
                            item(key = "lux_inc_tab_grp_${grp.key}") {
                                LuxDateGroupHeader(
                                    title = grp.title,
                                    netAmount = grp.netAmount,
                                    currencyCode = strings.currencyCode,
                                    isStealth = isStealth
                                )
                            }
                            items(grp.items, key = { it.id }) { item ->
                                LuxSwipeableTransactionRow(
                                    transaction = item,
                                    onEdit = { editingTransaction = item },
                                    onDelete = {
                                        recentlyDeletedTx = item
                                        onDeleteTransaction(item)
                                    }
                                )
                            }
                        }
                    } else {
                        items(filteredList, key = { it.id }) { item ->
                            TransactionRowItem(
                                transaction = item,
                                currencyCode = strings.currencyCode,
                                onDelete = { onDeleteTransaction(item) }
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(dimens.spacingXl)) }
                }
            }
        } else {
            // Single-column smooth vertical flow for Phones
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = dimens.screenPaddingH),
                contentPadding = edgeFadeVerticalContentPadding(),
                verticalArrangement = Arrangement.spacedBy(dimens.spacingMd)
            ) {
                item { Spacer(modifier = Modifier.height(dimens.spacingXs)) }

                item {
                    TotalIncomeHeroCard(
                        totalIncome = totalIncome,
                        strings = strings,
                        dimens = dimens,
                        typo = typo,
                        onAddIncomeClick = onAddIncomeClick
                    )
                }

                item {
                    if (isLux) {
                        LuxSearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = strings.searchPlaceholder,
                            accentColor = EmeraldNeon
                        )
                    } else {
                        IncomeSearchBar(
                            searchQuery = searchQuery,
                            onSearchChange = { searchQuery = it },
                            strings = strings,
                            dimens = dimens,
                            typo = typo
                        )
                    }
                }

                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingSm),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            GlassPill(
                                text = strings.allFilter,
                                isSelected = selectedCategoryFilter == null,
                                onClick = { selectedCategoryFilter = null }
                            )
                        }
                        items(availableCategories) { cat ->
                            GlassPill(
                                text = strings.categoryName(cat),
                                isSelected = selectedCategoryFilter == cat,
                                onClick = { selectedCategoryFilter = if (selectedCategoryFilter == cat) null else cat }
                            )
                        }
                    }
                }

                if (filteredList.isEmpty()) {
                    item {
                        LiquidEmptyStateCard(
                            title = strings.emptyIncomeTitle,
                            description = strings.emptyIncomeDesc,
                            icon = Icons.Default.TrendingUp,
                            iconColor = EmeraldNeon,
                            actionText = strings.addFirstIncome,
                            onActionClick = onAddIncomeClick
                        )
                    }
                } else if (isLux) {
                    val groups = groupTransactionsByTimeBucket(filteredList, isArabic)
                    groups.forEach { grp ->
                        item(key = "lux_inc_phone_grp_${grp.key}") {
                            LuxDateGroupHeader(
                                title = grp.title,
                                netAmount = grp.netAmount,
                                currencyCode = strings.currencyCode,
                                isStealth = isStealth
                            )
                        }
                        items(grp.items, key = { it.id }) { item ->
                            LuxSwipeableTransactionRow(
                                transaction = item,
                                onEdit = { editingTransaction = item },
                                onDelete = {
                                    recentlyDeletedTx = item
                                    onDeleteTransaction(item)
                                }
                            )
                        }
                    }
                } else {
                    items(filteredList, key = { it.id }) { item ->
                        TransactionRowItem(
                            transaction = item,
                            currencyCode = strings.currencyCode,
                            onDelete = { onDeleteTransaction(item) }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(dimens.spacingXl)) }
            }
        }

        if (isLux) {
            recentlyDeletedTx?.let { deleted ->
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    LuxUndoDeleteBar(
                        deletedTitle = deleted.title,
                        isArabic = isArabic,
                        onUndo = {
                            onRestoreTransaction(deleted)
                            recentlyDeletedTx = null
                        },
                        onDismiss = { recentlyDeletedTx = null }
                    )
                }
            }
        }

        editingTransaction?.let { targetTx ->
            AddTransactionDialog(
                initialType = targetTx.type,
                existingTransaction = targetTx,
                onDismiss = { editingTransaction = null },
                onSave = { _, _, _, _, _, _ -> },
                onUpdate = { updated ->
                    onUpdateTransaction(updated)
                    editingTransaction = null
                }
            )
        }
    }
}

@Composable
private fun TotalIncomeHeroCard(
    totalIncome: Double,
    strings: StringsBundle,
    dimens: com.example.ui.theme.AdaptiveDimens,
    typo: com.example.ui.theme.AdaptiveTypography,
    onAddIncomeClick: () -> Unit
) {
    val colors = LiquidGlassTheme.colors

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = colors.glassCard,
        shape = RoundedCornerShape(dimens.cornerRadiusLg),
        isHero = true
    ) {
        Column(modifier = Modifier.padding(dimens.cardPadding)) {
            Text(
                text = strings.monthlyIncome,
                color = colors.textSecondary,
                fontSize = typo.body,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(dimens.spacingXs))
            Text(
                text = isolateLtr(formatDzd(totalIncome, strings.currencyCode)),
                color = EmeraldNeon,
                fontSize = typo.display,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(dimens.spacingMd))
            GlassButton(
                text = strings.addIncome,
                icon = Icons.Default.Add,
                containerColor = EmeraldNeon,
                modifier = Modifier.fillMaxWidth(),
                onClick = onAddIncomeClick
            )
        }
    }
}

@Composable
private fun IncomeSearchBar(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    strings: StringsBundle,
    dimens: com.example.ui.theme.AdaptiveDimens,
    typo: com.example.ui.theme.AdaptiveTypography
) {
    val colors = LiquidGlassTheme.colors

    OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchChange,
        placeholder = { Text(strings.searchPlaceholder, color = colors.textMuted, fontSize = typo.body) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(dimens.iconSizeSm)
            )
        },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimens.cornerRadiusMd),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = colors.textPrimary,
            unfocusedTextColor = colors.textPrimary,
            focusedBorderColor = colors.primaryNeon,
            unfocusedBorderColor = colors.glassBorderSubtle
        ),
        singleLine = true
    )
}
