package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import androidx.compose.ui.zIndex
import com.example.data.AlgerianBankCardCatalog
import com.example.data.AlgerianBankCardSpec
import com.example.data.AlgerianBankMotif
import com.example.data.CardHubOrder
import com.example.data.CardHubSlot
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.data.UserSettings
import com.example.ui.components.AnimatedHeroBalanceDisplay
import com.example.ui.components.CardHubHeroTopBar
import com.example.ui.components.CardHubQuickActionsRow
import com.example.ui.components.CompactPeekingCardStrip
import com.example.ui.components.EditCardDialog
import com.example.ui.components.EditVisaCardDialog
import com.example.ui.components.EmptyHubTransactionsCard
import com.example.ui.components.GlassCard
import com.example.ui.components.LocalEdgeFadeOuterPadding
import com.example.ui.components.McaChampagneGold
import com.example.ui.components.McaClubCalligraphyMark
import com.example.ui.components.McaShieldCrest
import com.example.ui.components.OfficialAddThirdCardFace
import com.example.ui.components.OfficialClassicCardFace
import com.example.ui.components.OfficialVisaCardFace
import com.example.ui.components.ProvideFullBlurDialogSurface
import com.example.ui.components.StackedAuraHeroCardDeck
import com.example.ui.components.StackedCardDisplayModel
import com.example.ui.components.SwipeableHubTransactionRow
import com.example.ui.components.VaultixLogoContainer
import com.example.ui.components.drawMcaFanCardBackground
import com.example.ui.components.formatCardDigitsDisplay
import com.example.ui.components.hubDisplayFont
import com.example.ui.components.officialClassicBorderAccent
import com.example.ui.components.officialVisaBorderAccent
import com.example.ui.components.rememberCardHubPalette
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.ArabicStrings
import com.example.ui.i18n.LocalStealthMode
import com.example.ui.i18n.formatDzd
import com.example.ui.i18n.isolateLtr
import com.example.ui.theme.LiquidGlassTheme
import com.example.ui.theme.LocalAdaptiveDimens
import com.example.ui.theme.LocalAdaptiveLayoutInfo
import com.example.ui.theme.LocalAdaptiveTypography
import com.example.ui.theme.LocalPowerSavingMode
import com.example.ui.theme.LocalReduceMotionEnabled
import com.example.ui.theme.LocalScreenshotProtection
import com.example.ui.theme.adaptiveContentWidth
import com.example.ui.theme.breathingGlow
import com.example.viewmodel.FinancialSummary
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Cards Hub Screen ("البطاقات").
 * Features the collapsible royal-indigo Hero Header, live animated balance, horizontal swipeable card deck,
 * Deposit / Transfer / Withdraw quick actions, and swipe-to-edit/delete recent transactions.
 */
@Composable
fun CardsHubScreen(
    summary: FinancialSummary,
    userSettings: UserSettings,
    transactions: List<TransactionEntity> = emptyList(),
    userAvatarUrl: String? = null,
    userDisplayName: String = userSettings.localUsername.ifBlank {
        listOf(userSettings.firstName, userSettings.lastName).filter { it.isNotBlank() }.joinToString(" ")
    },
    hasAppUpdateAvailable: Boolean = false,
    binancePortfolioTotalUsd: Double = 0.0,
    binanceHoldingsCount: Int = 0,
    onOpenDashboard: () -> Unit,
    onOpenVisaDetails: () -> Unit,
    onOpenBinanceWallet: () -> Unit = {},
    onUpdateClassicCard: (holderName: String, cardNumber: String, expiryDate: String, cvc: String, bankStyle: String) -> Unit = { _, _, _, _, _ -> },
    onUpdateVisaCard: (provider: String, holderName: String, cardNumber: String, expiryDate: String, cvc: String, balance: Double) -> Unit = { _, _, _, _, _, _ -> },
    onUpdateThirdCard: (provider: String, holderName: String, cardNumber: String, expiryDate: String, cvc: String, balance: Double) -> Unit = { _, _, _, _, _, _ -> },
    onRemoveThirdCard: () -> Unit = {},
    onUpdateCardOrder: (List<CardHubSlot>) -> Unit = {},
    latestSmsBalance: Double? = null,
    pendingSmsCount: Int = 0,
    onOpenBaridiMobSync: () -> Unit = {},
    onOpenDrawer: () -> Unit = {},
    onOpenUpdateDialog: () -> Unit = {},
    onToggleStealth: () -> Unit = {},
    onToggleScreenshotShield: () -> Unit = {},
    onQuickDeposit: () -> Unit = {},
    onQuickWithdraw: () -> Unit = {},
    onEditTransaction: (TransactionEntity) -> Unit = {},
    onDeleteTransaction: (TransactionEntity) -> Unit = {},
    isCloudSyncPending: Boolean = false,
    outerContentPadding: PaddingValues = PaddingValues(0.dp),
    modifier: Modifier = Modifier
) {
    val strings = AppStrings.current
    val colors = LiquidGlassTheme.colors
    val isArabic = strings is ArabicStrings
    val isDark = colors.isDark
    val dimens = LocalAdaptiveDimens.current
    val palette = rememberCardHubPalette(isDark)
    val font = hubDisplayFont(isArabic)

    val context = LocalContext.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val isScreenshotBlocked = userSettings.screenshotProtectionEnabled

    var showEditClassicCardDialog by remember { mutableStateOf(false) }
    var showEditVisaCardDialog by remember { mutableStateOf(false) }
    var showEditThirdCardDialog by remember { mutableStateOf(false) }
    var showManageCardsDialog by remember { mutableStateOf(false) }
    var openedSwipeTxId by remember { mutableStateOf<Long?>(null) }

    BackHandler(enabled = showManageCardsDialog) {
        showManageCardsDialog = false
    }

    val orderedSlots = remember(userSettings.cardHubOrderJson) {
        CardHubOrder.parse(userSettings.cardHubOrderJson)
    }

    fun openCardEditorWithStepUp(onVerified: () -> Unit) {
        com.example.security.StepUpAuthHelper.verifyIfEnabled(
            context = context,
            requireBiometric = userSettings.biometricEnabled,
            title = if (isArabic) "تأكيد الهوية لعرض بيانات البطاقة" else "Verify Identity for Card Details",
            subtitle = if (isArabic) "تحقق بالبصمة قبل عرض أو تعديل رقم البطاقة ورمز CVC" else "Confirm biometrics before viewing or editing card number & CVC",
            cancelText = strings.cancel,
            onVerified = onVerified,
            onRejected = { err ->
                val msg = err?.takeIf { it.isNotBlank() } ?: if (isArabic) {
                    "تعذر التحقق بالبصمة. تحقق من بصمة الجهاز ثم أعد المحاولة."
                } else {
                    "Biometric verification unavailable. Check device biometrics and try again."
                }
                android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showEditClassicCardDialog) {
        EditCardDialog(
            currentBankStyle = userSettings.classicCardBankStyle,
            currentHolderName = userSettings.classicCardHolderName,
            currentCardNumber = userSettings.classicCardNumber,
            currentExpiry = userSettings.classicCardExpiry,
            currentCvc = userSettings.classicCardCvc,
            secureScreenshots = isScreenshotBlocked,
            onDismiss = { showEditClassicCardDialog = false },
            onSave = { name, number, expiry, cvc, bankStyle ->
                onUpdateClassicCard(name, number, expiry, cvc, bankStyle)
            }
        )
    }

    if (showEditVisaCardDialog) {
        EditVisaCardDialog(
            currentProvider = userSettings.visaCardProvider,
            currentHolderName = userSettings.visaCardHolderName,
            currentCardNumber = userSettings.visaCardNumber,
            currentExpiry = userSettings.visaCardExpiry,
            currentCvc = userSettings.visaCardCvc,
            currentBalance = userSettings.visaCardBalance,
            secureScreenshots = isScreenshotBlocked,
            onDismiss = { showEditVisaCardDialog = false },
            onSave = { provider, name, number, expiry, cvc, balance ->
                onUpdateVisaCard(provider, name, number, expiry, cvc, balance)
                showEditVisaCardDialog = false
            }
        )
    }

    if (showEditThirdCardDialog) {
        EditVisaCardDialog(
            currentProvider = userSettings.thirdCardProvider,
            currentHolderName = userSettings.thirdCardHolderName,
            currentCardNumber = userSettings.thirdCardNumber,
            currentExpiry = userSettings.thirdCardExpiry,
            currentCvc = userSettings.thirdCardCvc,
            currentBalance = userSettings.thirdCardBalance,
            secureScreenshots = isScreenshotBlocked,
            isThirdCard = true,
            onDeleteThirdCard = if (userSettings.thirdCardEnabled) onRemoveThirdCard else null,
            onDismiss = { showEditThirdCardDialog = false },
            onSave = { provider, name, number, expiry, cvc, balance ->
                onUpdateThirdCard(provider, name, number, expiry, cvc, balance)
                showEditThirdCardDialog = false
            }
        )
    }

    if (showManageCardsDialog) {
        ManageAndReorderCardsDialog(
            orderedSlots = orderedSlots,
            userSettings = userSettings,
            isArabic = isArabic,
            isDark = isDark,
            isScreenshotProtected = isScreenshotBlocked,
            onToggleScreenshotShield = onToggleScreenshotShield,
            onUpdateCardOrder = onUpdateCardOrder,
            onEditSlot = { slot ->
                showManageCardsDialog = false
                when (slot) {
                    CardHubSlot.CLASSIC -> openCardEditorWithStepUp { showEditClassicCardDialog = true }
                    CardHubSlot.VISA -> openCardEditorWithStepUp { showEditVisaCardDialog = true }
                    CardHubSlot.THIRD -> {
                        if (userSettings.thirdCardEnabled) {
                            openCardEditorWithStepUp { showEditThirdCardDialog = true }
                        } else {
                            showEditThirdCardDialog = true
                        }
                    }
                }
            },
            onDismiss = { showManageCardsDialog = false }
        )
    }

    // Real monthly net percentage calculation from user transactions (no fake/hardcoded data)
    val monthlyDeltaPercent = remember(transactions, summary.totalBalance) {
        if (transactions.isEmpty()) {
            null
        } else {
            val nowCal = Calendar.getInstance()
            val curYear = nowCal.get(Calendar.YEAR)
            val curMonth = nowCal.get(Calendar.MONTH)
            var monthIncome = 0.0
            var monthExpense = 0.0
            transactions.forEach { tx ->
                val cal = Calendar.getInstance().apply { timeInMillis = tx.dateMillis }
                if (cal.get(Calendar.YEAR) == curYear && cal.get(Calendar.MONTH) == curMonth) {
                    if (tx.type == TransactionType.INCOME) monthIncome += tx.amount else monthExpense += tx.amount
                }
            }
            val monthNet = monthIncome - monthExpense
            if (monthIncome == 0.0 && monthExpense == 0.0) {
                0.0
            } else {
                val priorBalance = summary.totalBalance - monthNet
                when {
                    abs(priorBalance) >= 1.0 -> ((monthNet / abs(priorBalance)) * 100.0).coerceIn(-999.0, 999.0)
                    monthIncome > 0.0 -> ((monthNet / monthIncome) * 100.0).coerceIn(-999.0, 999.0)
                    else -> -100.0
                }
            }
        }
    }

    val recentTransactions = remember(transactions) {
        transactions.sortedByDescending { it.dateMillis }.take(30)
    }

    val pagerState = rememberPagerState(pageCount = { orderedSlots.size })
    val listState = rememberLazyListState()
    val localOuterPadding = LocalEdgeFadeOuterPadding.current
    val hasExplicitOuterPadding = outerContentPadding.calculateTopPadding() > 0.dp ||
        outerContentPadding.calculateBottomPadding() > 0.dp
    val effectiveOuterPadding = if (hasExplicitOuterPadding) outerContentPadding else localOuterPadding

    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        val screenHeightDp = maxHeight

        // Measure top bar + balance block height dynamically so the stacked deck & curved sheet anchor cleanly at mid-screen
        var measuredHeaderTopPx by remember { mutableStateOf(0) }
        val expandedHeaderTopDp = if (measuredHeaderTopPx > 0) {
            with(density) { measuredHeaderTopPx.toDp() }
        } else {
            258.dp
        }
        val reduceMotion = LocalReduceMotionEnabled.current || LocalPowerSavingMode.current
        val cardRevealAnim = remember { Animatable(0f) }
        val revealDistancePx = with(density) { 142.dp.toPx() }
        val revealFraction = cardRevealAnim.value
        val revealClamped = revealFraction.coerceIn(0f, 1f)
        val revealEased = remember { CubicBezierEasing(0.22f, 1.0f, 0.36f, 1f) }.transform(revealClamped)
        val overshootDp = ((revealFraction - 1f).coerceAtLeast(0f) * 18f).dp
        val revealSpringSpec = remember(reduceMotion) {
            if (reduceMotion) tween<Float>(durationMillis = 160, easing = FastOutSlowInEasing)
            else spring<Float>(dampingRatio = 0.86f, stiffness = 250f)
        }
        var crossedRevealThreshold by remember { mutableStateOf(false) }

        fun applyRubberBandReveal(raw: Float): Float {
            return if (raw > 1f) {
                val extra = raw - 1f
                1f + (extra / (1f + extra * 3.4f)) * 0.14f
            } else {
                raw.coerceAtLeast(0f)
            }
        }

        BackHandler(enabled = cardRevealAnim.value > 0.05f && !showManageCardsDialog) {
            crossedRevealThreshold = false
            scope.launch {
                cardRevealAnim.animateTo(
                    targetValue = 0f,
                    animationSpec = revealSpringSpec
                )
            }
        }

        val targetMidSheetTopDp = screenHeightDp * 0.435f
        val baseExpandedSheetTopDp = maxOf(expandedHeaderTopDp + 86.dp, targetMidSheetTopDp)
        val baseDeckTopOffsetDp = baseExpandedSheetTopDp - 78.dp

        val maxAllowedRevealedSheetTop = (screenHeightDp - 148.dp).coerceAtLeast(baseExpandedSheetTopDp + 110.dp)
        val desiredRevealedSheetTop = minOf(baseExpandedSheetTopDp + 194.dp, maxAllowedRevealedSheetTop)
        val revealedDeckTop = minOf(baseDeckTopOffsetDp + 4.dp, desiredRevealedSheetTop - 258.dp)
            .coerceAtLeast(expandedHeaderTopDp - 6.dp)

        val expandedSheetTopDp = androidx.compose.ui.unit.lerp(baseExpandedSheetTopDp, desiredRevealedSheetTop, revealEased) + overshootDp
        val deckTopOffsetDp = androidx.compose.ui.unit.lerp(baseDeckTopOffsetDp, revealedDeckTop, revealEased) + (overshootDp * 0.35f)
        val collapsedSheetTopDp = 152.dp
        val maxCollapsePx = with(density) { (baseExpandedSheetTopDp - collapsedSheetTopDp).coerceAtLeast(120.dp).toPx() }
        val collapseAnim = remember { Animatable(0f) }

    val nestedScrollConnection = remember(maxCollapsePx, revealDistancePx, revealSpringSpec) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val dy = available.y
                if (dy < 0f && cardRevealAnim.value > 0.01f) {
                    val stepFraction = (-dy / revealDistancePx)
                    val consumedFraction = stepFraction.coerceAtMost(cardRevealAnim.value)
                    scope.launch(start = CoroutineStart.UNDISPATCHED) {
                        val nextVal = (cardRevealAnim.value - consumedFraction).coerceAtLeast(0f)
                        if (nextVal < 0.30f) crossedRevealThreshold = false
                        cardRevealAnim.snapTo(nextVal)
                    }
                    return Offset(0f, -consumedFraction * revealDistancePx)
                }
                if (dy < 0f && collapseAnim.value < maxCollapsePx) {
                    val consumed = (-dy).coerceAtMost(maxCollapsePx - collapseAnim.value)
                    scope.launch(start = CoroutineStart.UNDISPATCHED) {
                        collapseAnim.snapTo(collapseAnim.value + consumed)
                    }
                    return Offset(0f, -consumed)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                val dy = available.y
                if (dy > 0f && collapseAnim.value > 0f) {
                    val expand = dy.coerceAtMost(collapseAnim.value)
                    scope.launch(start = CoroutineStart.UNDISPATCHED) {
                        collapseAnim.snapTo(collapseAnim.value - expand)
                    }
                    return Offset(0f, expand)
                }
                if (dy > 0f &&
                    collapseAnim.value <= 0.5f &&
                    consumed.y == 0f &&
                    source == NestedScrollSource.UserInput
                ) {
                    val deltaFraction = dy / (revealDistancePx * 1.15f)
                    scope.launch(start = CoroutineStart.UNDISPATCHED) {
                        val nextVal = applyRubberBandReveal(cardRevealAnim.value + deltaFraction)
                        if (!crossedRevealThreshold && nextVal >= 0.38f) {
                            crossedRevealThreshold = true
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        cardRevealAnim.snapTo(nextVal)
                    }
                    return Offset(0f, dy)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (cardRevealAnim.value > 0.01f) {
                    val projectedReveal = cardRevealAnim.value + (available.y / revealDistancePx) * 0.16f
                    val targetReveal = when {
                        available.y < -360f -> 0f
                        available.y > 780f && cardRevealAnim.value >= 0.08f -> 1f
                        projectedReveal >= 0.38f -> 1f
                        else -> 0f
                    }
                    crossedRevealThreshold = targetReveal > 0.5f
                    cardRevealAnim.animateTo(
                        targetValue = targetReveal,
                        animationSpec = revealSpringSpec,
                        initialVelocity = (available.y / revealDistancePx).coerceIn(-6f, 6f)
                    )
                }
                if (collapseAnim.value in 1f..(maxCollapsePx - 1f)) {
                    val target = if (collapseAnim.value > maxCollapsePx * 0.45f) maxCollapsePx else 0f
                    collapseAnim.animateTo(
                        targetValue = target,
                        animationSpec = spring(dampingRatio = 0.88f, stiffness = 420f)
                    )
                }
                return Velocity.Zero
            }
        }
    }

    val collapseFraction = (collapseAnim.value / maxCollapsePx).coerceIn(0f, 1f)
    val currentSheetTopDp = (expandedSheetTopDp - with(density) { collapseAnim.value.toDp() }).coerceAtLeast(collapsedSheetTopDp)
    val activeSlot = orderedSlots.getOrElse(pagerState.currentPage) { CardHubSlot.CLASSIC }
    val bankSpec = remember(userSettings.classicCardBankStyle) {
        AlgerianBankCardCatalog.findById(userSettings.classicCardBankStyle)
    }

    val activeOfficialAccentTarget = remember(
        activeSlot,
        bankSpec,
        userSettings.visaCardProvider,
        userSettings.thirdCardEnabled,
        userSettings.thirdCardProvider
    ) {
        when (activeSlot) {
            CardHubSlot.CLASSIC -> officialClassicBorderAccent(bankSpec)
            CardHubSlot.VISA -> officialVisaBorderAccent(userSettings.visaCardProvider)
            CardHubSlot.THIRD -> if (userSettings.thirdCardEnabled) {
                officialVisaBorderAccent(userSettings.thirdCardProvider)
            } else {
                Color(0xFFF0B90B)
            }
        }
    }
    val activeOfficialAccent by animateColorAsState(
        targetValue = activeOfficialAccentTarget,
        animationSpec = tween(durationMillis = 320),
        label = "active_card_spotlight_accent"
    )

    val classicBankLabel = remember(bankSpec, isArabic) {
        if (bankSpec.id == "EDAHABIA") {
            if (isArabic) "الذهبية" else "Edahabia"
        } else {
            if (isArabic) bankSpec.shortCodeAr else bankSpec.shortCode
        }
    }

    data class HeroSlotDisplay(
        val balance: Double,
        val currencyCode: String,
        val label: String,
        val deltaPercent: Double?,
        val statusText: String?,
        val statusClick: (() -> Unit)?
    )

    val heroDisplay = remember(
        activeSlot,
        summary.totalBalance,
        strings.currencyCode,
        monthlyDeltaPercent,
        classicBankLabel,
        userSettings,
        binancePortfolioTotalUsd,
        binanceHoldingsCount,
        isArabic
    ) {
        when (activeSlot) {
            CardHubSlot.CLASSIC -> HeroSlotDisplay(
                balance = summary.totalBalance,
                currencyCode = strings.currencyCode,
                label = if (isArabic) "الرصيد • $classicBankLabel" else "Balance • $classicBankLabel",
                deltaPercent = monthlyDeltaPercent,
                statusText = null,
                statusClick = null
            )
            CardHubSlot.VISA -> {
                val providerUpper = userSettings.visaCardProvider.uppercase()
                val providerName = when (providerUpper) {
                    "REDOTPAY" -> "RedotPay"
                    "BYBIT" -> "Bybit"
                    "BINANCE" -> "Binance"
                    else -> "Visa"
                }
                if (providerUpper == "BINANCE") {
                    HeroSlotDisplay(
                        balance = binancePortfolioTotalUsd,
                        currencyCode = "USD",
                        label = if (isArabic) "رصيد $providerName" else "$providerName Balance",
                        deltaPercent = null,
                        statusText = if (isArabic) "$binanceHoldingsCount عملة رقمية • المحفظة" else "$binanceHoldingsCount crypto holdings • Wallet",
                        statusClick = onOpenBinanceWallet
                    )
                } else {
                    HeroSlotDisplay(
                        balance = userSettings.visaCardBalance,
                        currencyCode = "USD",
                        label = if (isArabic) "رصيد $providerName" else "$providerName Balance",
                        deltaPercent = null,
                        statusText = if (isArabic) "تعديل رصيد البطاقة" else "Edit card balance",
                        statusClick = { openCardEditorWithStepUp { showEditVisaCardDialog = true } }
                    )
                }
            }
            CardHubSlot.THIRD -> {
                if (!userSettings.thirdCardEnabled) {
                    HeroSlotDisplay(
                        balance = 0.0,
                        currencyCode = "USD",
                        label = if (isArabic) "بطاقة ثالثة" else "Third Card",
                        deltaPercent = null,
                        statusText = if (isArabic) "+ إعداد البطاقة الآن" else "+ Setup card now",
                        statusClick = { showEditThirdCardDialog = true }
                    )
                } else {
                    val providerUpper = userSettings.thirdCardProvider.uppercase()
                    val providerName = when (providerUpper) {
                        "REDOTPAY" -> "RedotPay"
                        "BYBIT" -> "Bybit"
                        "BINANCE" -> "Binance"
                        else -> "Visa"
                    }
                    if (providerUpper == "BINANCE") {
                        HeroSlotDisplay(
                            balance = binancePortfolioTotalUsd,
                            currencyCode = "USD",
                            label = if (isArabic) "رصيد $providerName" else "$providerName Balance",
                            deltaPercent = null,
                            statusText = if (isArabic) "$binanceHoldingsCount عملة رقمية • المحفظة" else "$binanceHoldingsCount crypto holdings • Wallet",
                            statusClick = onOpenBinanceWallet
                        )
                    } else {
                        HeroSlotDisplay(
                            balance = userSettings.thirdCardBalance,
                            currencyCode = "USD",
                            label = if (isArabic) "رصيد $providerName" else "$providerName Balance",
                            deltaPercent = null,
                            statusText = if (isArabic) "تعديل رصيد البطاقة" else "Edit card balance",
                            statusClick = { openCardEditorWithStepUp { showEditThirdCardDialog = true } }
                        )
                    }
                }
            }
        }
    }

    val localBackdrop = com.example.ui.components.LocalLiquidGlassBackdrop.current
    androidx.compose.runtime.LaunchedEffect(localBackdrop) {
        if (localBackdrop != null) {
            androidx.compose.runtime.snapshotFlow {
                arrayOf(collapseAnim.value, pagerState.currentPage, heroDisplay.balance, cardRevealAnim.value)
            }.collect { localBackdrop.invalidateBackdrop() }
        }
    }

    val activePeekSpec = remember(activeSlot, userSettings, bankSpec, isArabic) {
        when (activeSlot) {
            CardHubSlot.CLASSIC -> Triple(
                if (bankSpec.id == "EDAHABIA") strings.edahabiaCardTitle else if (isArabic) bankSpec.shortCodeAr else bankSpec.nameEn,
                userSettings.classicCardNumber,
                bankSpec.gradientHexes.map { Color(it) }
            )
            CardHubSlot.VISA -> Triple(
                when (userSettings.visaCardProvider.uppercase()) {
                    "REDOTPAY" -> "RedotPay"
                    "BYBIT" -> "Bybit"
                    "BINANCE" -> "Binance"
                    else -> "VISA"
                },
                userSettings.visaCardNumber,
                listOf(Color(0xFF4E22E8), Color(0xFF7D58FF))
            )
            CardHubSlot.THIRD -> Triple(
                if (userSettings.thirdCardEnabled) {
                    when (userSettings.thirdCardProvider.uppercase()) {
                        "REDOTPAY" -> "RedotPay"
                        "BYBIT" -> "Bybit"
                        "BINANCE" -> "Binance"
                        else -> "VISA"
                    }
                } else {
                    if (isArabic) "بطاقة جديدة" else "New Card"
                },
                if (userSettings.thirdCardEnabled) userSettings.thirdCardNumber else "••••",
                listOf(Color(0xFF34169A), Color(0xFF5D34FF))
            )
        }
    }

    val openSlotAction: (CardHubSlot) -> Unit = { slot ->
        when (slot) {
            CardHubSlot.CLASSIC -> onOpenDashboard()
            CardHubSlot.VISA -> {
                if (userSettings.visaCardProvider.equals("BINANCE", ignoreCase = true)) {
                    onOpenBinanceWallet()
                } else {
                    onOpenVisaDetails()
                }
            }
            CardHubSlot.THIRD -> {
                if (!userSettings.thirdCardEnabled) {
                    showEditThirdCardDialog = true
                } else if (userSettings.thirdCardProvider.equals("BINANCE", ignoreCase = true)) {
                    onOpenBinanceWallet()
                } else {
                    onOpenVisaDetails()
                }
            }
        }
    }

    val editSlotAction: (CardHubSlot) -> Unit = { slot ->
        when (slot) {
            CardHubSlot.CLASSIC -> openCardEditorWithStepUp { showEditClassicCardDialog = true }
            CardHubSlot.VISA -> openCardEditorWithStepUp { showEditVisaCardDialog = true }
            CardHubSlot.THIRD -> {
                if (userSettings.thirdCardEnabled) {
                    openCardEditorWithStepUp { showEditThirdCardDialog = true }
                } else {
                    showEditThirdCardDialog = true
                }
            }
        }
    }

    fun stackedModelForSlot(slot: CardHubSlot): StackedCardDisplayModel {
        fun last4(raw: String, fallback: String): String {
            val d = raw.filter { it.isDigit() }
            return if (d.length >= 4) d.takeLast(4) else fallback
        }
        fun fmtExp(raw: String, fallback: String): String {
            val clean = raw.ifBlank { fallback }
            return clean.replace("/", " / ")
        }
        return when (slot) {
            CardHubSlot.CLASSIC -> StackedCardDisplayModel(
                last4Display = last4(userSettings.classicCardNumber, "9842"),
                expiryDisplay = fmtExp(userSettings.classicCardExpiry, "11/29"),
                brandLabel = if (bankSpec.id == "EDAHABIA") "EDAHABIA" else bankSpec.shortCode,
                testTag = "classic_blue_card"
            )
            CardHubSlot.VISA -> {
                val p = userSettings.visaCardProvider.uppercase()
                val label = when (p) {
                    "REDOTPAY" -> "RedotPay"
                    "BYBIT" -> "BYBIT"
                    "BINANCE" -> "BINANCE"
                    else -> "VISA"
                }
                StackedCardDisplayModel(
                    last4Display = last4(userSettings.visaCardNumber, "3120"),
                    expiryDisplay = fmtExp(userSettings.visaCardExpiry, "08/28"),
                    brandLabel = label,
                    testTag = "visa_hub_card"
                )
            }
            CardHubSlot.THIRD -> {
                if (!userSettings.thirdCardEnabled) {
                    StackedCardDisplayModel(
                        last4Display = "0000",
                        expiryDisplay = "00 / 00",
                        brandLabel = "VISA",
                        testTag = "add_third_card_button",
                        isAddSlot = true
                    )
                } else {
                    val p = userSettings.thirdCardProvider.uppercase()
                    val label = when (p) {
                        "REDOTPAY" -> "RedotPay"
                        "BYBIT" -> "BYBIT"
                        "BINANCE" -> "BINANCE"
                        else -> "VISA"
                    }
                    StackedCardDisplayModel(
                        last4Display = last4(userSettings.thirdCardNumber, "8890"),
                        expiryDisplay = fmtExp(userSettings.thirdCardExpiry, "08/28"),
                        brandLabel = label,
                        testTag = "third_hub_card"
                    )
                }
            }
        }
    }

    val cardAlpha = (1f - collapseFraction * 1.9f).coerceIn(0f, 1f)
    val peekAlpha = ((collapseFraction - 0.55f) / 0.45f).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0.0f to palette.heroTop,
                    0.22f to palette.heroMid,
                    0.45f to palette.heroBottom,
                    1.0f to palette.heroBottom
                )
            )
            .nestedScroll(nestedScrollConnection)
    ) {
        // 1. Midnight-to-Royal-Indigo Header (Top Bar + Centered Balance + Delta Pill)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .onSizeChanged { measuredHeaderTopPx = it.height }
                .padding(bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CardHubHeroTopBar(
                avatarUrl = userAvatarUrl,
                displayName = userDisplayName,
                isArabic = isArabic,
                isReorderMode = showManageCardsDialog,
                pendingAlertsCount = pendingSmsCount,
                hasUpdateAvailable = hasAppUpdateAvailable,
                onAvatarClick = onOpenDrawer,
                onCardsManageClick = { showManageCardsDialog = true },
                onNotificationsClick = {
                    if (hasAppUpdateAvailable && pendingSmsCount == 0) {
                        onOpenUpdateDialog()
                    } else {
                        onOpenBaridiMobSync()
                    }
                }
            )

            Spacer(modifier = Modifier.height(((18f - 8f * revealEased) * (1f - collapseFraction)).coerceAtLeast(4f).dp))

            val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
            val balanceSwipeThresholdPx = with(density) { 42.dp.toPx() }
            AnimatedHeroBalanceDisplay(
                balance = heroDisplay.balance,
                currencyCode = heroDisplay.currencyCode,
                monthlyDeltaPercent = heroDisplay.deltaPercent,
                isArabic = isArabic,
                collapseFraction = collapseFraction,
                onToggleStealth = onToggleStealth,
                balanceLabel = heroDisplay.label,
                secondaryStatusText = heroDisplay.statusText,
                onSecondaryStatusClick = heroDisplay.statusClick,
                revealFraction = revealEased,
                modifier = Modifier.pointerInput(orderedSlots.size, isRtl) {
                    var totalDragX = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { totalDragX = 0f },
                        onHorizontalDrag = { _, dragAmount -> totalDragX += dragAmount },
                        onDragEnd = {
                            if (abs(totalDragX) >= balanceSwipeThresholdPx && orderedSlots.size > 1) {
                                val step = if (totalDragX < 0f) {
                                    if (isRtl) -1 else 1
                                } else {
                                    if (isRtl) 1 else -1
                                }
                                val nextPage = (pagerState.currentPage + step).coerceIn(0, orderedSlots.lastIndex)
                                if (nextPage != pagerState.currentPage) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    scope.launch {
                                        pagerState.animateScrollToPage(nextPage)
                                    }
                                }
                            }
                            totalDragX = 0f
                        },
                        onDragCancel = { totalDragX = 0f }
                    )
                }
            )
        }

        // Compact Peeking Card Strip shown only when scrolled/collapsed
        if (peekAlpha > 0.02f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = (currentSheetTopDp - 34.dp).coerceAtLeast(112.dp))
                    .zIndex(1f)
                    .graphicsLayer { alpha = peekAlpha },
                contentAlignment = Alignment.TopCenter
            ) {
                CompactPeekingCardStrip(
                    cardLabel = activePeekSpec.first,
                    maskedDigits = activePeekSpec.second,
                    gradientColors = activePeekSpec.third,
                    isArabic = isArabic,
                    onClick = { openSlotAction(activeSlot) }
                )
            }
        }

        // 2. Curved White / Dark-Obsidian Content Sheet
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = currentSheetTopDp)
                .zIndex(1f),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = palette.sheetBg,
            shadowElevation = androidx.compose.ui.unit.lerp(20.dp, 26.dp, revealEased)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                val baseSheetPaddingDp = (72f - 54f * collapseFraction).coerceAtLeast(18f).dp
                val sheetTopContentPaddingDp = androidx.compose.ui.unit.lerp(baseSheetPaddingDp, 20.dp, revealEased)
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .adaptiveContentWidth(dimens.contentMaxWidth),
                    contentPadding = PaddingValues(
                        start = 18.dp,
                        end = 18.dp,
                        top = sheetTopContentPaddingDp,
                        bottom = effectiveOuterPadding.calculateBottomPadding() + 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item(key = "hub_quick_actions") {
                        CardHubQuickActionsRow(
                            isArabic = isArabic,
                            palette = palette,
                            onDepositClick = onQuickDeposit,
                            onSwitchCardsClick = { showManageCardsDialog = true },
                            onWithdrawClick = onQuickWithdraw
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    item(key = "hub_recent_tx_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isArabic) "أحدث المعاملات" else "Recent Transactions",
                                color = palette.textPrimary,
                                fontFamily = font,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isArabic) "عرض الكل" else "View All",
                                color = palette.viewAllLink,
                                fontFamily = font,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onOpenDashboard)
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                    .testTag("cards_hub_view_all_btn")
                            )
                        }
                    }

                    if (recentTransactions.isEmpty()) {
                        item(key = "hub_empty_tx") {
                            Spacer(modifier = Modifier.height(6.dp))
                            EmptyHubTransactionsCard(
                                isArabic = isArabic,
                                palette = palette,
                                onAddDeposit = onQuickDeposit
                            )
                        }
                    } else {
                        items(
                            items = recentTransactions,
                            key = { tx -> "hub_tx_${tx.id}" }
                        ) { tx ->
                            SwipeableHubTransactionRow(
                                transaction = tx,
                                currencyCode = strings.currencyCode,
                                isArabic = isArabic,
                                palette = palette,
                                isOpened = openedSwipeTxId == tx.id,
                                onRevealChange = { open ->
                                    openedSwipeTxId = if (open) tx.id else if (openedSwipeTxId == tx.id) null else openedSwipeTxId
                                },
                                onEdit = { onEditTransaction(tx) },
                                onDelete = {
                                    if (openedSwipeTxId == tx.id) openedSwipeTxId = null
                                    onDeleteTransaction(tx)
                                }
                            )
                        }
                    }
                }
            }
        }

        // 3. 3-Layer Stacked Frosted Card Deck overlapping cleanly onto the curved sheet border
        if (cardAlpha > 0.02f) {
            val resolvedDeckTopDp = (deckTopOffsetDp - (with(density) { collapseAnim.value.toDp() } * 0.55f)).coerceAtLeast(110.dp)
            if (revealEased > 0.02f && !isCloudSyncPending) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = (resolvedDeckTopDp - 14.dp).coerceAtLeast(88.dp))
                        .height(258.dp)
                        .zIndex(1.5f)
                        .graphicsLayer { alpha = revealEased * 0.42f }
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    activeOfficialAccent.copy(alpha = 0.55f),
                                    activeOfficialAccent.copy(alpha = 0.14f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = resolvedDeckTopDp)
                    .zIndex(2f)
                    .graphicsLayer {
                        alpha = cardAlpha
                        val s = 1f - collapseFraction * 0.08f
                        scaleX = s
                        scaleY = s
                    },
                contentAlignment = Alignment.TopCenter
            ) {
                if (isCloudSyncPending) {
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        CloudCardShimmerPlaceholder(isDark = true, index = 0)
                    }
                } else {
                    StackedAuraHeroCardDeck(
                        pagerState = pagerState,
                        pageCount = orderedSlots.size,
                        isArabic = isArabic,
                        revealFraction = revealFraction,
                        cardModelForPage = { page -> stackedModelForSlot(orderedSlots[page]) },
                        officialCardAccentForPage = { page ->
                            when (orderedSlots[page]) {
                                CardHubSlot.CLASSIC -> officialClassicBorderAccent(bankSpec)
                                CardHubSlot.VISA -> officialVisaBorderAccent(userSettings.visaCardProvider)
                                CardHubSlot.THIRD -> if (userSettings.thirdCardEnabled) {
                                    officialVisaBorderAccent(userSettings.thirdCardProvider)
                                } else {
                                    Color(0xFFF0B90B)
                                }
                            }
                        },
                        officialContentForPage = { page ->
                            when (orderedSlots[page]) {
                                CardHubSlot.CLASSIC -> OfficialClassicCardFace(
                                    summary = summary,
                                    userSettings = userSettings,
                                    bankSpec = bankSpec,
                                    isArabic = isArabic
                                )
                                CardHubSlot.VISA -> OfficialVisaCardFace(
                                    provider = userSettings.visaCardProvider,
                                    holderName = userSettings.visaCardHolderName,
                                    cardNumber = userSettings.visaCardNumber,
                                    expiry = userSettings.visaCardExpiry,
                                    cvc = userSettings.visaCardCvc,
                                    cardBalanceUsd = userSettings.visaCardBalance,
                                    binancePortfolioTotalUsd = binancePortfolioTotalUsd,
                                    binanceHoldingsCount = binanceHoldingsCount,
                                    isArabic = isArabic,
                                    isDark = isDark
                                )
                                CardHubSlot.THIRD -> if (!userSettings.thirdCardEnabled) {
                                    OfficialAddThirdCardFace(isArabic = isArabic)
                                } else {
                                    OfficialVisaCardFace(
                                        provider = userSettings.thirdCardProvider,
                                        holderName = userSettings.thirdCardHolderName,
                                        cardNumber = userSettings.thirdCardNumber,
                                        expiry = userSettings.thirdCardExpiry,
                                        cvc = userSettings.thirdCardCvc,
                                        cardBalanceUsd = userSettings.thirdCardBalance,
                                        binancePortfolioTotalUsd = binancePortfolioTotalUsd,
                                        binanceHoldingsCount = binanceHoldingsCount,
                                        isArabic = isArabic,
                                        isDark = isDark
                                    )
                                }
                            }
                        },
                        onDragDelta = { dy ->
                            val deltaFraction = dy / revealDistancePx
                            scope.launch(start = CoroutineStart.UNDISPATCHED) {
                                val nextVal = applyRubberBandReveal(cardRevealAnim.value + deltaFraction)
                                if (!crossedRevealThreshold && nextVal >= 0.38f) {
                                    crossedRevealThreshold = true
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                } else if (crossedRevealThreshold && nextVal < 0.24f) {
                                    crossedRevealThreshold = false
                                }
                                cardRevealAnim.snapTo(nextVal)
                            }
                        },
                        onDragSettle = { velocityY ->
                            scope.launch {
                                val projected = cardRevealAnim.value + (velocityY / revealDistancePx) * 0.16f
                                val target = when {
                                    velocityY > 360f -> 1f
                                    velocityY < -360f -> 0f
                                    projected >= 0.38f -> 1f
                                    else -> 0f
                                }
                                crossedRevealThreshold = target > 0.5f
                                if ((target == 1f && cardRevealAnim.value < 0.95f) ||
                                    (target == 0f && cardRevealAnim.value > 0.05f)
                                ) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                cardRevealAnim.animateTo(
                                    targetValue = target,
                                    animationSpec = revealSpringSpec,
                                    initialVelocity = (velocityY / revealDistancePx).coerceIn(-6f, 6f)
                                )
                            }
                        },
                        onFoldRequest = {
                            crossedRevealThreshold = false
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            scope.launch {
                                cardRevealAnim.animateTo(
                                    targetValue = 0f,
                                    animationSpec = revealSpringSpec
                                )
                            }
                        },
                        onCardClick = { page -> openSlotAction(orderedSlots[page]) },
                        onCardLongPress = { page -> editSlotAction(orderedSlots[page]) }
                    )
                }
            }
        }
    }
    }
}

@Composable
private fun ManageAndReorderCardsDialog(
    orderedSlots: List<CardHubSlot>,
    userSettings: UserSettings,
    isArabic: Boolean,
    isDark: Boolean,
    isScreenshotProtected: Boolean,
    onToggleScreenshotShield: () -> Unit,
    onUpdateCardOrder: (List<CardHubSlot>) -> Unit,
    onEditSlot: (CardHubSlot) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LiquidGlassTheme.colors
    val font = hubDisplayFont(isArabic)
    val isStealth = LocalStealthMode.current
    val bankSpec = AlgerianBankCardCatalog.findById(userSettings.classicCardBankStyle)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            securePolicy = if (isScreenshotProtected) SecureFlagPolicy.SecureOn else SecureFlagPolicy.SecureOff
        )
    ) {
        ProvideFullBlurDialogSurface {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = colors.dialogBackground,
                    border = BorderStroke(1.dp, colors.glassBorder),
                    shadowElevation = 24.dp,
                    modifier = Modifier
                        .widthIn(max = 460.dp)
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isArabic) "إدارة وترتيب البطاقات" else "Manage & Order Cards",
                                color = colors.textPrimary,
                                fontFamily = font,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = if (isArabic) "إغلاق" else "Close",
                                    tint = colors.textMuted
                                )
                            }
                        }

                        orderedSlots.forEachIndexed { index, slot ->
                            val (title, subtitle) = when (slot) {
                                CardHubSlot.CLASSIC -> {
                                    val titleTxt = if (isArabic) bankSpec.nameAr else bankSpec.nameEn
                                    val subTxt = formatCardDigitsDisplay(userSettings.classicCardNumber, isStealth)
                                    titleTxt to subTxt
                                }
                                CardHubSlot.VISA -> {
                                    val titleTxt = when (userSettings.visaCardProvider.uppercase()) {
                                        "REDOTPAY" -> if (isArabic) "بطاقة RedotPay" else "RedotPay Visa"
                                        "BYBIT" -> if (isArabic) "بطاقة Bybit" else "Bybit Card"
                                        "BINANCE" -> if (isArabic) "بطاقة Binance" else "Binance Card"
                                        else -> if (isArabic) "بطاقة Visa الدولية" else "International Visa"
                                    }
                                    val subTxt = formatCardDigitsDisplay(userSettings.visaCardNumber, isStealth)
                                    titleTxt to subTxt
                                }
                                CardHubSlot.THIRD -> {
                                    if (userSettings.thirdCardEnabled) {
                                        val titleTxt = if (isArabic) "البطاقة الثالثة • ${userSettings.thirdCardProvider}" else "Third Card • ${userSettings.thirdCardProvider}"
                                        titleTxt to formatCardDigitsDisplay(userSettings.thirdCardNumber, isStealth)
                                    } else {
                                        (if (isArabic) "إضافة بطاقة ثالثة" else "Add Third Card") to
                                            (if (isArabic) "اضغط لإعداد بطاقة جديدة" else "Tap edit to add a 3rd card")
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(colors.glassSurface)
                                    .border(1.dp, colors.glassBorderSubtle, RoundedCornerShape(16.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = title,
                                        color = colors.textPrimary,
                                        fontFamily = font,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = subtitle,
                                        color = colors.textMuted,
                                        fontFamily = font,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        val updated = CardHubOrder.moveUp(orderedSlots, slot)
                                        if (updated != orderedSlots) onUpdateCardOrder(updated)
                                    },
                                    enabled = index > 0,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("card_move_up_${slot.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowUp,
                                        contentDescription = if (isArabic) "تقديم" else "Move earlier",
                                        tint = if (index > 0) colors.textPrimary else colors.textMuted.copy(alpha = 0.35f)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val updated = CardHubOrder.moveDown(orderedSlots, slot)
                                        if (updated != orderedSlots) onUpdateCardOrder(updated)
                                    },
                                    enabled = index < orderedSlots.lastIndex,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("card_move_down_${slot.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = if (isArabic) "تأخير" else "Move later",
                                        tint = if (index < orderedSlots.lastIndex) colors.textPrimary else colors.textMuted.copy(alpha = 0.35f)
                                    )
                                }
                                IconButton(
                                    onClick = { onEditSlot(slot) },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = if (isArabic) "تعديل البطاقة" else "Edit card",
                                        tint = colors.primaryNeon,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = colors.glassBorderSubtle)

                        // Quick Shield Protection row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.glassSurface)
                                .clickable(onClick = onToggleScreenshotShield)
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("cards_hub_shield_top_button"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = null,
                                    tint = if (isScreenshotProtected) colors.adaptiveEmerald else colors.textMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (isArabic) "حماية منع تصوير الشاشة" else "Screenshot Shield",
                                    color = colors.textPrimary,
                                    fontFamily = font,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = if (isScreenshotProtected) {
                                    if (isArabic) "مفعّلة" else "ON"
                                } else {
                                    if (isArabic) "معطّلة" else "OFF"
                                },
                                color = if (isScreenshotProtected) colors.adaptiveEmerald else colors.textMuted,
                                fontFamily = font,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun CloudCardShimmerPlaceholder(
    isDark: Boolean,
    index: Int
) {
    val colors = LiquidGlassTheme.colors
    val reduceOrPowerSaving = com.example.ui.theme.LocalReduceMotionEnabled.current ||
        com.example.ui.theme.LocalPowerSavingMode.current
    val shimmerProgress: Float = if (reduceOrPowerSaving) {
        0.5f
    } else {
        val infinite = rememberInfiniteTransition(label = "card_shimmer_$index")
        val animated by infinite.animateFloat(
            initialValue = -0.35f,
            targetValue = 1.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1250, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "card_shimmer_sweep_$index"
        )
        animated
    }
    val baseColor = if (isDark) colors.glassCard.copy(alpha = 0.68f) else Color.White.copy(alpha = 0.85f)
    val highlightColor = if (isDark) colors.adaptiveCyan.copy(alpha = 0.14f) else Color(0xFFE0F2FE).copy(alpha = 0.85f)
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(baseColor, highlightColor, baseColor),
        start = Offset((shimmerProgress - 0.35f) * 900f, 0f),
        end = Offset((shimmerProgress + 0.35f) * 900f, 520f)
    )
    val barBrush = Brush.horizontalGradient(
        colors = listOf(
            colors.textMuted.copy(alpha = 0.14f),
            colors.primaryNeon.copy(alpha = 0.22f),
            colors.textMuted.copy(alpha = 0.14f)
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .width(156.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(barBrush)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(shimmerBrush)
                .border(
                    width = 1.dp,
                    color = colors.glassBorderSubtle.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(22.dp)
                )
                .padding(18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(104.dp)
                            .height(22.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(barBrush)
                    )
                    Box(
                        modifier = Modifier
                            .size(width = 46.dp, height = 28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(barBrush)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(width = 44.dp, height = 30.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(barBrush)
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .height(16.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(barBrush)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .width(118.dp)
                                .height(13.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(barBrush)
                        )
                        Box(
                            modifier = Modifier
                                .width(54.dp)
                                .height(13.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(barBrush)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddThirdCardSlotCard(
    isArabic: Boolean,
    onClick: () -> Unit
) {
    val colors = LiquidGlassTheme.colors
    val dimens = LocalAdaptiveDimens.current
    val typo = LocalAdaptiveTypography.current
    val goldAccent = if (colors.isDark) Color(0xFFF0B90B) else colors.adaptiveAmber

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("add_third_card_button"),
        backgroundColor = colors.glassCard,
        borderColor = goldAccent.copy(alpha = 0.42f),
        shape = RoundedCornerShape(20.dp),
        cornerRadius = 20.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(goldAccent.copy(alpha = 0.25f), colors.adaptiveCyan.copy(alpha = 0.22f))
                            )
                        )
                        .border(1.2.dp, goldAccent.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = if (isArabic) "إضافة بطاقة ثالثة" else "Add Third Card",
                        tint = goldAccent,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isArabic) "إضافة بطاقة ثالثة" else "Add Third Card",
                        color = colors.textPrimary,
                        fontSize = typo.titleSm,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isArabic) {
                            "أضف بينانس أو ريدوت باي أو بايبت أو فيزا"
                        } else {
                            "Add Binance, RedotPay, Bybit or Visa card"
                        },
                        color = colors.textMuted,
                        fontSize = typo.caption,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(goldAccent.copy(alpha = 0.16f))
                    .border(1.dp, goldAccent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (isArabic) "+ إضافة" else "+ Add",
                    color = goldAccent,
                    fontSize = typo.caption,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Ultra-high-definition, realistic and tactile Classic Blue Algérie Poste Card.
 * Supports:
 * - Short Tap: Opens the full financial Dashboard.
 * - 1-Second Press-and-Hold (1000ms): Opens EditCardDialog to customize name, card number, expiry, and CVC.
 */
@Composable
private fun EdahabiaCardRealistic(
    summary: FinancialSummary,
    userSettings: UserSettings,
    bankSpec: AlgerianBankCardSpec,
    isArabic: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    onLongPressEdit: () -> Unit
) {
    val colors = LiquidGlassTheme.colors
    val strings = AppStrings.current
    val isStealth = LocalStealthMode.current
    val haptic = LocalHapticFeedback.current
    val isEdahabia = bankSpec.motif == AlgerianBankMotif.EDAHABIA_ZELLIGE
    val isMcaFan = bankSpec.motif == AlgerianBankMotif.MCA_FAN
    val bankAccent = Color(bankSpec.accentHex)
    val bankSecondary = Color(bankSpec.secondaryTextHex)
    val bankGlowPrimary = Color(bankSpec.glowPrimaryHex)
    val bankGlowSecondary = Color(bankSpec.glowSecondaryHex)

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val holdAnim = remember { Animatable(0f) }
    var didTriggerLongPress by remember { mutableStateOf(false) }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            didTriggerLongPress = false
            holdAnim.snapTo(0f)
            // clickable waits ~100ms TapTimeout before emitting Press inside LazyColumn,
            // so 400ms animation equals 0.5s full hold.
            holdAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 400, easing = LinearEasing)
            )
            didTriggerLongPress = true
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onLongPressEdit()
        } else {
            holdAnim.snapTo(0f)
            if (didTriggerLongPress) {
                delay(150)
                didTriggerLongPress = false
            }
        }
    }

    val cardScale = 1f - (holdAnim.value * 0.025f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scale(cardScale)
            .breathingGlow(
                glowColor = bankGlowPrimary,
                secondaryGlowColor = bankGlowSecondary,
                cornerRadius = 22.dp,
                minAlpha = if (isDark) 0.24f else 0.14f,
                maxAlpha = if (isDark) 0.52f else 0.34f,
                minScale = 0.98f,
                maxScale = 1.045f,
                durationMillis = 2600
            )
            .testTag("classic_blue_card")
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = bankAccent),
                onClick = {
                    if (didTriggerLongPress) {
                        didTriggerLongPress = false
                    } else {
                        onClick()
                    }
                }
            ),
        contentAlignment = Alignment.Center
    ) {

        // The Physical Tactile Classic Algerian Bank / Edahabia Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(222.dp)
                .shadow(
                    elevation = if (isDark) 16.dp else 12.dp,
                    shape = RoundedCornerShape(22.dp),
                    spotColor = if (isDark) Color(0xFF020617) else bankGlowPrimary.copy(alpha = 0.40f),
                    ambientColor = bankGlowPrimary.copy(alpha = 0.32f)
                )
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.linearGradient(
                        colors = bankSpec.gradientHexes.map { Color(it) },
                        start = Offset(0f, 0f),
                        end = Offset(1000f, 650f)
                    )
                )
                .border(
                    width = if (holdAnim.value > 0.05f) 2.2.dp else 1.2.dp,
                    brush = if (holdAnim.value > 0.05f) {
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF22D3EE),
                                Color(0xFF10B981),
                                Color.White
                            )
                        )
                    } else {
                        Brush.linearGradient(
                            colors = listOf(
                                bankSecondary.copy(alpha = 0.85f),
                                bankAccent.copy(alpha = 0.55f),
                                bankGlowPrimary.copy(alpha = 0.65f),
                                bankSecondary.copy(alpha = 0.45f)
                            )
                        )
                    },
                    shape = RoundedCornerShape(22.dp)
                )
        ) {
            // Card Surface Artwork: Classic Edahabia Zellige, MCA FAN Edition, or selected CIB Bank motif
            val isRtlCard = LocalLayoutDirection.current == LayoutDirection.Rtl
            Canvas(modifier = Modifier.fillMaxSize()) {
                val drawArtwork: DrawScope.() -> Unit = {
                    when {
                        isEdahabia -> drawClassicEdahabiaArtwork(holdProgress = holdAnim.value)
                        isMcaFan -> drawMcaFanCardBackground(holdProgress = holdAnim.value)
                        else -> drawAlgerianBankArtwork(bankSpec = bankSpec, holdProgress = holdAnim.value)
                    }
                }
                if (isRtlCard && !isMcaFan) {
                    scale(scaleX = -1f, scaleY = 1f, pivot = center) {
                        drawArtwork()
                    }
                } else {
                    drawArtwork()
                }
            }

            val hasSmsBal = userSettings.latestSmsBalanceUpdatedAt > 0L || userSettings.latestSmsBalanceAmount >= 0.0
            val hubCardBalance = if (hasSmsBal) {
                userSettings.latestSmsBalanceAmount
            } else {
                summary.totalBalance
            }
            val classicDigits = userSettings.classicCardNumber.filter { it.isDigit() }
            val classicDisplayNum = if (classicDigits.isEmpty()) {
                if (isStealth) "••••  ••••  ••••  ••••" else bankSpec.defaultNumberPrefix
            } else {
                formatCardDigitsDisplay(userSettings.classicCardNumber, isStealth)
            }
            val expFormatted = userSettings.classicCardExpiry
                .ifBlank { "11/29" }
                .replace("/", " / ")

            if (isMcaFan) {
                // Physical Mouloudia FAN card layout matches uploaded reference in both Arabic & English
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val cardW = maxWidth

                        // Top-left "FAN" metallic gold title
                        Text(
                            text = "FAN",
                            color = McaChampagneGold,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.4.sp,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 18.dp, top = 14.dp),
                            style = TextStyle(
                                shadow = Shadow(
                                    color = Color(0xFF02341D).copy(alpha = 0.72f),
                                    offset = Offset(0.8f, 1.4f),
                                    blurRadius = 3f
                                )
                            )
                        )

                        // Center-right MCA Shield Crest straddling the curved gold swoosh
                        McaShieldCrest(
                            modifier = Modifier
                                .offset(x = cardW * 0.515f, y = 10.dp)
                                .size(width = 58.dp, height = 74.dp)
                        )

                        // Top-right Algérie Poste white/cream logo inside the crimson zone
                        AlgeriePosteWhiteLogo(
                            isArabic = false,
                            emblemTint = Color(0xFFFFF8E6),
                            subtitleTint = Color(0xFFFFEAB3),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 11.dp, end = 13.dp)
                        )

                        // Mid-left Gold EMV Chip + Calligraphic "العميد / مولودية الجزائر"
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 18.dp, top = 62.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EmvChipRealistic(modifier = Modifier.size(width = 42.dp, height = 31.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            McaClubCalligraphyMark()
                        }

                        // Subtle Balance Glass Pill on right side below Algérie Poste (clear of MCA crest)
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 66.dp, end = 12.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF042214).copy(alpha = 0.62f))
                                .border(0.9.dp, McaChampagneGold.copy(alpha = 0.62f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (isArabic) "الرصيد" else "Balance",
                                    color = McaChampagneGold,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = 9.sp
                                )
                                Text(
                                    text = formatDzd(hubCardBalance),
                                    color = if (hasSmsBal && hubCardBalance < 0.0) Color(0xFFFDA4AF) else Color.White,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.2.sp,
                                    lineHeight = 13.sp
                                )
                            }
                        }

                        // Lower section: Embossed Gold Card Number, Holder Name, EXP DATE & CVC
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(start = 18.dp, end = 18.dp, bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = classicDisplayNum,
                                color = McaChampagneGold,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.1.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(
                                    shadow = Shadow(
                                        color = Color(0xFF02311A).copy(alpha = 0.85f),
                                        offset = Offset(1f, 1.5f),
                                        blurRadius = 2.5f
                                    )
                                )
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Text(
                                    text = userSettings.classicCardHolderName.ifBlank { "CARDHOLDER" }.uppercase(),
                                    color = McaChampagneGold,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.9.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                    style = TextStyle(
                                        shadow = Shadow(
                                            color = Color(0xFF02311A).copy(alpha = 0.78f),
                                            offset = Offset(0.5f, 1f),
                                            blurRadius = 1.8f
                                        )
                                    )
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Row(
                                    modifier = Modifier.padding(end = 40.dp),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "EXP DATE",
                                            color = Color(0xFFE7CE78),
                                            fontSize = 7.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.5.sp
                                        )
                                        Text(
                                            text = expFormatted,
                                            color = McaChampagneGold,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "CVC",
                                            color = Color(0xFFE7CE78),
                                            fontSize = 7.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.5.sp
                                        )
                                        Text(
                                            text = if (isStealth || userSettings.classicCardCvc.isBlank()) "•••" else userSettings.classicCardCvc,
                                            color = McaChampagneGold,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Card Inner Content (Mirrors naturally with LocalLayoutDirection, kept clear of trailing mosaic)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            start = 18.dp,
                            end = if (isEdahabia) 52.dp else 18.dp,
                            top = 14.dp,
                            bottom = 14.dp
                        ),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top Row: Brand Title & Algérie Poste or Algerian CIB Crest
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = if (isEdahabia) "الذهبية" else bankSpec.nameAr,
                                color = bankSecondary,
                                fontSize = if (isEdahabia) 11.sp else 10.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isArabic) bankSpec.cardTypeLabelAr else bankSpec.cardTypeLabel,
                                color = Color.White,
                                fontSize = if (isEdahabia) 20.sp else 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = if (isArabic) 0.sp else 1.4.sp,
                                lineHeight = 21.sp,
                                style = TextStyle(
                                    shadow = Shadow(
                                        color = Color(0xFF0F172A).copy(alpha = 0.45f),
                                        offset = Offset(0f, 1.5f),
                                        blurRadius = 3f
                                    )
                                )
                            )
                        }

                        if (isEdahabia) {
                            AlgeriePosteWhiteLogo(isArabic = isArabic)
                        } else {
                            AlgerianCibBankBadge(bankSpec = bankSpec, isArabic = isArabic)
                        }
                    }

                    // Middle Row: Gold EMV Chip + Contactless Waves & Subtle Live Balance Pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            EmvChipRealistic(modifier = Modifier.size(width = 42.dp, height = 31.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            ContactlessWaves(
                                modifier = Modifier.size(18.dp),
                                tint = bankSecondary.copy(alpha = 0.88f)
                            )
                        }

                        // Live Total Balance Glass Pill
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(11.dp))
                                .background(Color(0xFF090D16).copy(alpha = 0.56f))
                                .border(0.9.dp, bankAccent.copy(alpha = 0.5f), RoundedCornerShape(11.dp))
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (isArabic) "الرصيد" else "Balance",
                                    color = bankSecondary,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = 10.sp
                                )
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Text(
                                        text = formatDzd(hubCardBalance),
                                        color = if (hasSmsBal && hubCardBalance < 0.0) Color(0xFFFDA4AF) else Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.3.sp,
                                        lineHeight = 15.sp
                                    )
                                }
                            }
                        }
                    }

                    // Card Number: Embossed Pure White Monospace Digits (micro-LTR)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = classicDisplayNum,
                                color = Color.White,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.1.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(
                                    shadow = Shadow(
                                        color = Color(0xFF0A1B4D).copy(alpha = 0.85f),
                                        offset = Offset(1f, 1.5f),
                                        blurRadius = 2f
                                    )
                                )
                            )
                        }
                    }

                    // Bottom Row: Cardholder Name + EXP DATE & CVC
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = userSettings.classicCardHolderName.ifBlank { "CARDHOLDER" }.uppercase(),
                                color = Color.White,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.9.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(
                                    shadow = Shadow(
                                        color = Color(0xFF0A1B4D).copy(alpha = 0.7f),
                                        offset = Offset(0.5f, 1f),
                                        blurRadius = 1.5f
                                    )
                                )
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Row(
                            modifier = Modifier.padding(end = 22.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (isArabic) strings.cardExpiryLabel else "EXP DATE",
                                    color = Color(0xFFBAE6FD),
                                    fontSize = if (isArabic) 8.sp else 7.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = if (isArabic) 0.sp else 0.5.sp
                                )
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Text(
                                        text = expFormatted,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (isArabic) strings.cardCvcLabel else "CVC",
                                    color = Color(0xFFBAE6FD),
                                    fontSize = if (isArabic) 8.sp else 7.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = if (isArabic) 0.sp else 0.5.sp
                                )
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Text(
                                        text = if (isStealth || userSettings.classicCardCvc.isBlank()) "•••" else userSettings.classicCardCvc,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Floating Hold-to-Edit Progress Badge while user is holding for 1 second
            if (holdAnim.value > 0.12f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF0F172A).copy(alpha = 0.88f))
                        .border(1.dp, Color(0xFF22D3EE), RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                tint = Color(0xFF22D3EE),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.holdingToEditLabel,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { holdAnim.value },
                            modifier = Modifier
                                .width(130.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = Color(0xFF22D3EE),
                            trackColor = Color.White.copy(alpha = 0.2f)
                        )
                    }
                }
            }
        }
    }

    // Interactive Tap & Hold Guidance Pill
    Spacer(modifier = Modifier.height(6.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = strings.holdToEditCardHint,
            color = colors.primaryNeon,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = colors.primaryNeon,
            modifier = Modifier.size(13.dp)
        )
    }
}

/**
 * Premium Visa / RedotPay / Bybit Bank Card container.
 * Supports:
 * - Short Tap: Opens Visa preview details.
 * - 1-Second Press-and-Hold: Opens EditVisaCardDialog to select RedotPay, Bybit, or default Visa and customize card details.
 */
@Composable
private fun VisaCardRealistic(
    provider: String,
    holderName: String,
    cardNumber: String,
    expiry: String,
    cvc: String,
    cardTestTag: String = "visa_hub_card",
    binancePortfolioTotalUsd: Double = 0.0,
    binanceHoldingsCount: Int = 0,
    isArabic: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    onLongPressEdit: () -> Unit
) {
    val isStealth = LocalStealthMode.current
    val haptic = LocalHapticFeedback.current

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val holdAnim = remember { Animatable(0f) }
    var didTriggerLongPress by remember { mutableStateOf(false) }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            didTriggerLongPress = false
            holdAnim.snapTo(0f)
            // 400ms animation after ~100ms TapTimeout = 0.5s unified hold
            holdAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 400, easing = LinearEasing)
            )
            didTriggerLongPress = true
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onLongPressEdit()
        } else {
            holdAnim.snapTo(0f)
            if (didTriggerLongPress) {
                delay(150)
                didTriggerLongPress = false
            }
        }
    }

    val cardScale = 1f - (holdAnim.value * 0.025f)
    val glowPrimary = when (provider) {
        "REDOTPAY" -> Color(0xFFE11D48)
        "BYBIT" -> Color(0xFFF7A600)
        "BINANCE" -> Color(0xFFF0B90B)
        else -> Color(0xFF0284C7)
    }
    val glowSecondary = when (provider) {
        "REDOTPAY" -> Color(0xFF9F1239)
        "BYBIT" -> Color(0xFFD97706)
        "BINANCE" -> Color(0xFFB45309)
        else -> Color(0xFF0369A1)
    }

    val isDefaultLight = provider == "DEFAULT" && !isDark
    val primaryTextColor = if (isDefaultLight) Color(0xFF0F172A) else Color.White
    val secondaryTextColor = when {
        provider == "REDOTPAY" -> Color(0xFFFECDD3)
        provider == "BYBIT" -> Color(0xFF9CA3AF)
        provider == "BINANCE" -> Color(0xFFFDE68A).copy(alpha = 0.85f)
        isDark -> Color(0xFF94A3B8)
        else -> Color(0xFF64748B)
    }

    val cardBgBrush = when (provider) {
        "REDOTPAY" -> Brush.linearGradient(
            colors = listOf(
                Color(0xFFE11D48), // Iconic RedotPay vibrant crimson
                Color(0xFFBE123C), // Deep ruby red
                Color(0xFF881337), // Rich burgundy
                Color(0xFF2B0613)  // Obsidian crimson corner
            ),
            start = Offset(0f, 0f),
            end = Offset(900f, 600f)
        )
        "BYBIT" -> Brush.linearGradient(
            colors = listOf(
                Color(0xFF0B0E14), // Official Bybit matte obsidian
                Color(0xFF151B26), // Carbon slate
                Color(0xFF1E2533), // Graphite sheen
                Color(0xFF10141D)  // Deep black corner
            ),
            start = Offset(0f, 0f),
            end = Offset(900f, 600f)
        )
        "BINANCE" -> Brush.linearGradient(
            colors = listOf(
                Color(0xFF0B0E11), // Official Binance deep obsidian black
                Color(0xFF181A20), // Rich charcoal matte
                Color(0xFF1E2329), // Metallic graphite
                Color(0xFF0B0E11)  // Satin black edge
            ),
            start = Offset(0f, 0f),
            end = Offset(900f, 600f)
        )
        else -> if (isDark) {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFF0F172A),
                    Color(0xFF1E293B),
                    Color(0xFF0F2B48),
                    Color(0xFF075985)
                ),
                start = Offset(0f, 0f),
                end = Offset(900f, 600f)
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFFFFFF),
                    Color(0xFFF1F5F9),
                    Color(0xFFE2E8F0),
                    Color(0xFFBAE6FD)
                ),
                start = Offset(0f, 0f),
                end = Offset(900f, 600f)
            )
        }
    }

    val cardBorderBrush = when (provider) {
        "REDOTPAY" -> Brush.linearGradient(
            colors = listOf(
                Color(0xFFFDA4AF).copy(alpha = 0.72f),
                Color(0xFF881337).copy(alpha = 0.45f),
                Color(0xFFFB7185).copy(alpha = 0.70f)
            )
        )
        "BYBIT" -> Brush.linearGradient(
            colors = listOf(
                Color(0xFFF7A600).copy(alpha = 0.78f),
                Color(0xFF1E293B).copy(alpha = 0.55f),
                Color(0xFFFBBF24).copy(alpha = 0.65f)
            )
        )
        "BINANCE" -> Brush.linearGradient(
            colors = listOf(
                Color(0xFFF0B90B).copy(alpha = 0.85f),
                Color(0xFF2B3139).copy(alpha = 0.55f),
                Color(0xFFFCD535).copy(alpha = 0.78f)
            )
        )
        else -> Brush.linearGradient(
            colors = if (isDark) {
                listOf(
                    Color(0xFF38BDF8).copy(alpha = 0.65f),
                    Color(0xFF0F172A).copy(alpha = 0.4f),
                    Color(0xFF0284C7).copy(alpha = 0.6f)
                )
            } else {
                listOf(
                    Color.White,
                    Color(0xFF93C5FD).copy(alpha = 0.5f),
                    Color(0xFFCBD5E1)
                )
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scale(cardScale)
            .breathingGlow(
                glowColor = glowPrimary,
                secondaryGlowColor = glowSecondary,
                cornerRadius = 22.dp,
                minAlpha = if (isDark) 0.18f else 0.12f,
                maxAlpha = if (isDark) 0.46f else 0.28f,
                minScale = 0.98f,
                maxScale = 1.04f,
                durationMillis = 2800
            )
            .testTag(cardTestTag)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = glowPrimary),
                onClick = {
                    if (didTriggerLongPress) {
                        didTriggerLongPress = false
                    } else {
                        onClick()
                    }
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .shadow(
                    elevation = if (isDark) 14.dp else 10.dp,
                    shape = RoundedCornerShape(22.dp),
                    spotColor = if (isDark) Color(0xFF020617) else glowPrimary.copy(alpha = 0.35f),
                    ambientColor = glowPrimary.copy(alpha = 0.25f)
                )
                .clip(RoundedCornerShape(22.dp))
                .background(cardBgBrush)
                .border(width = 1.2.dp, brush = cardBorderBrush, shape = RoundedCornerShape(22.dp))
        ) {
            // Official circulating surface artwork for RedotPay / Bybit / Binance / Default Visa
            val isRtlVisaCard = LocalLayoutDirection.current == LayoutDirection.Rtl
            Canvas(modifier = Modifier.fillMaxSize()) {
                val drawVisaBg: DrawScope.() -> Unit = {
                when (provider) {
                    "REDOTPAY" -> {
                        // Concentric RedotPay signature rings & silky diagonal wave on right side
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = size.height * 0.58f,
                            center = Offset(size.width * 0.90f, size.height * 0.44f),
                            style = Stroke(width = 24f)
                        )
                        drawCircle(
                            color = Color(0xFFFDA4AF).copy(alpha = 0.12f),
                            radius = size.height * 0.36f,
                            center = Offset(size.width * 0.90f, size.height * 0.44f),
                            style = Stroke(width = 14f)
                        )
                        val wave = Path().apply {
                            moveTo(0f, size.height * 0.65f)
                            quadraticTo(
                                size.width * 0.40f, size.height * 0.30f,
                                size.width, size.height * 0.18f
                            )
                            lineTo(size.width, 0f)
                            lineTo(0f, 0f)
                            close()
                        }
                        drawPath(
                            path = wave,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.10f),
                                    Color.Transparent
                                )
                            )
                        )
                    }
                    "BYBIT" -> {
                        // Sleek Bybit carbon grid lines & diagonal Amber-Gold light rays
                        val ray1 = Path().apply {
                            moveTo(size.width * 0.56f, 0f)
                            lineTo(size.width * 0.74f, 0f)
                            lineTo(size.width * 0.46f, size.height)
                            lineTo(size.width * 0.28f, size.height)
                            close()
                        }
                        drawPath(
                            path = ray1,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFFF7A600).copy(alpha = 0.15f),
                                    Color(0xFFF7A600).copy(alpha = 0.02f)
                                )
                            )
                        )
                        val ray2 = Path().apply {
                            moveTo(size.width * 0.78f, 0f)
                            lineTo(size.width * 0.85f, 0f)
                            lineTo(size.width * 0.57f, size.height)
                            lineTo(size.width * 0.50f, size.height)
                            close()
                        }
                        drawPath(
                            path = ray2,
                            color = Color(0xFFF7A600).copy(alpha = 0.22f)
                        )
                    }
                    "BINANCE" -> {
                        // Iconic Binance interlocking geometric diamond watermark & gold filigree
                        val cx = size.width * 0.82f
                        val cy = size.height * 0.48f
                        val r = size.height * 0.48f
                        val outer = Path().apply {
                            moveTo(cx, cy - r)
                            lineTo(cx + r, cy)
                            lineTo(cx, cy + r)
                            lineTo(cx - r, cy)
                            close()
                        }
                        drawPath(
                            path = outer,
                            color = Color(0xFFF0B90B).copy(alpha = 0.14f),
                            style = Stroke(width = 8f)
                        )
                        val mid = Path().apply {
                            moveTo(cx, cy - r * 0.64f)
                            lineTo(cx + r * 0.64f, cy)
                            lineTo(cx, cy + r * 0.64f)
                            lineTo(cx - r * 0.64f, cy)
                            close()
                        }
                        drawPath(
                            path = mid,
                            color = Color(0xFFFCD535).copy(alpha = 0.11f),
                            style = Stroke(width = 4f)
                        )
                        val core = Path().apply {
                            moveTo(cx, cy - r * 0.26f)
                            lineTo(cx + r * 0.26f, cy)
                            lineTo(cx, cy + r * 0.26f)
                            lineTo(cx - r * 0.26f, cy)
                            close()
                        }
                        drawPath(
                            path = core,
                            color = Color(0xFFF0B90B).copy(alpha = 0.20f)
                        )
                    }
                    else -> {
                        val path = Path().apply {
                            moveTo(size.width * 0.45f, 0f)
                            lineTo(size.width * 0.85f, 0f)
                            lineTo(size.width * 0.55f, size.height)
                            lineTo(size.width * 0.15f, size.height)
                            close()
                        }
                        drawPath(
                            path = path,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (isDark) 0.05f else 0.15f),
                                    Color.Transparent
                                )
                            )
                        )
                    }
                }

                // 0.5s hold progress rim accent at bottom
                if (holdAnim.value > 0.02f) {
                    drawRoundRect(
                        color = glowPrimary.copy(alpha = 0.95f),
                        topLeft = Offset(0f, size.height - 6f),
                        size = Size(size.width * holdAnim.value, 6f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
                }
                if (isRtlVisaCard) {
                    scale(scaleX = -1f, scaleY = 1f, pivot = center) {
                        drawVisaBg()
                    }
                } else {
                    drawVisaBg()
                }
            }

            // Card Inner Content (Mirrors naturally to RTL in Arabic, LTR in English)
            val stringsVisa = AppStrings.current
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Row: Provider Brand + Network Logo
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when (provider) {
                        "REDOTPAY" -> {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(Color.White),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFE11D48))
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(7.dp))
                                    Text(
                                        text = if (isArabic) "ريدوت باي" else "RedotPay",
                                        color = Color.White,
                                        fontSize = 15.5.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = if (isArabic) 0.sp else 0.3.sp
                                    )
                                }
                                Text(
                                    text = if (isArabic) "بطاقة فيزا للعملات الرقمية" else "CRYPTO VISA CARD",
                                    color = secondaryTextColor,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = if (isArabic) 0.sp else 0.8.sp
                                )
                            }
                        }
                        "BYBIT" -> {
                            Column {
                                if (isArabic) {
                                    Text(
                                        text = "بايبت",
                                        color = Color(0xFFF7A600),
                                        fontSize = 17.5.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                } else {
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(SpanStyle(color = Color.White)) { append("BYB") }
                                            withStyle(SpanStyle(color = Color(0xFFF7A600))) { append("I") }
                                            withStyle(SpanStyle(color = Color.White)) { append("T") }
                                        },
                                        fontSize = 17.5.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.6.sp
                                    )
                                }
                                Text(
                                    text = if (isArabic) "بطاقة بايبت • خصم رقمي" else "BYBIT CARD • CRYPTO DEBIT",
                                    color = Color(0xFFF7A600).copy(alpha = 0.88f),
                                    fontSize = 7.8.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = if (isArabic) 0.sp else 0.7.sp
                                )
                            }
                        }
                        "BINANCE" -> {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Canvas(modifier = Modifier.size(18.dp)) {
                                        val cx = size.width / 2f
                                        val cy = size.height / 2f
                                        val r = size.minDimension * 0.45f
                                        val centerDiamond = Path().apply {
                                            moveTo(cx, cy - r * 0.42f)
                                            lineTo(cx + r * 0.42f, cy)
                                            lineTo(cx, cy + r * 0.42f)
                                            lineTo(cx - r * 0.42f, cy)
                                            close()
                                        }
                                        drawPath(centerDiamond, Color(0xFFF0B90B))
                                        val ringDiamond = Path().apply {
                                            moveTo(cx, cy - r)
                                            lineTo(cx + r, cy)
                                            lineTo(cx, cy + r)
                                            lineTo(cx - r, cy)
                                            close()
                                        }
                                        drawPath(ringDiamond, Color(0xFFFCD535), style = Stroke(width = 3.2f))
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isArabic) "بينانس" else "BINANCE",
                                        color = Color(0xFFF0B90B),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = if (isArabic) 0.sp else 1.6.sp
                                    )
                                }
                                Text(
                                    text = if (isArabic) "بطاقة بينانس • فيزا رقمية" else "BINANCE CARD • CRYPTO VISA",
                                    color = Color(0xFFFCD535).copy(alpha = 0.82f),
                                    fontSize = 7.8.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = if (isArabic) 0.sp else 0.7.sp
                                )
                            }
                        }
                        else -> {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    VaultixLogoContainer(size = 20.dp, cornerRadius = 6.dp, padding = 2.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Vaultix",
                                        color = primaryTextColor,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.4.sp
                                    )
                                }
                                Text(
                                    text = if (isArabic) "بطاقة خصم متميزة" else "PREMIER DEBIT",
                                    color = secondaryTextColor,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = if (isArabic) 0.sp else 0.8.sp
                                )
                            }
                        }
                    }

                    if (provider == "BYBIT") {
                        // Official Bybit Dual-Circle Network Mark
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.width(34.dp).height(20.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFEB001B))
                                )
                                Box(
                                    modifier = Modifier
                                        .padding(start = 13.dp)
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFF79E1B).copy(alpha = 0.90f))
                                )
                            }
                        }
                    } else {
                        Text(
                            text = if (isArabic) "فيزا" else "VISA",
                            color = when {
                                provider == "BINANCE" -> Color(0xFFFCD535)
                                isDefaultLight -> Color(0xFF1E3A8A)
                                else -> Color.White
                            },
                            fontSize = if (isArabic) 20.sp else 24.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = if (isArabic) FontStyle.Normal else FontStyle.Italic,
                            letterSpacing = if (isArabic) 0.sp else 1.sp
                        )
                    }
                }

                // Middle Row: EMV Chip + Contactless waves + Status Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (provider == "BYBIT" || provider == "BINANCE") {
                            EmvChipRealistic(modifier = Modifier.size(width = 40.dp, height = 30.dp))
                        } else {
                            SilverEmvChip(modifier = Modifier.size(width = 40.dp, height = 30.dp), isDark = isDark)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        ContactlessWaves(
                            modifier = Modifier.size(18.dp),
                            tint = when (provider) {
                                "REDOTPAY" -> Color.White.copy(alpha = 0.85f)
                                "BYBIT" -> Color(0xFFF7A600)
                                "BINANCE" -> Color(0xFFF0B90B)
                                else -> if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
                            }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when (provider) {
                                    "REDOTPAY" -> Color.White.copy(alpha = 0.16f)
                                    "BYBIT" -> Color(0xFFF7A600).copy(alpha = 0.16f)
                                    "BINANCE" -> Color(0xFFF0B90B).copy(alpha = 0.16f)
                                    else -> if (isDark) Color(0xFF0284C7).copy(alpha = 0.25f) else Color(0xFF0284C7).copy(alpha = 0.12f)
                                }
                            )
                            .border(
                                1.dp,
                                when (provider) {
                                    "REDOTPAY" -> Color.White.copy(alpha = 0.45f)
                                    "BYBIT" -> Color(0xFFF7A600).copy(alpha = 0.55f)
                                    "BINANCE" -> Color(0xFFF0B90B).copy(alpha = 0.60f)
                                    else -> Color(0xFF38BDF8).copy(alpha = 0.5f)
                                },
                                RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (provider == "DEFAULT") {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7),
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                            }
                            Text(
                                text = when (provider) {
                                    "REDOTPAY" -> if (isArabic) "ريدوت باي • دولار" else "RedotPay • USD Virtual"
                                    "BYBIT" -> if (isArabic) "بايبت • تذر / يورو" else "Bybit • Crypto Debit"
                                    "BINANCE" -> when {
                                        isStealth -> if (isArabic) "بينانس • ••••" else "Binance • $ ••••"
                                        binanceHoldingsCount > 0 -> if (isArabic) {
                                            "${isolateLtr(String.format(Locale.US, "$%,.2f", binancePortfolioTotalUsd))} • $binanceHoldingsCount عملات"
                                        } else {
                                            String.format(
                                                Locale.US,
                                                "$%,.2f • %d Crypto",
                                                binancePortfolioTotalUsd,
                                                binanceHoldingsCount
                                            )
                                        }
                                        else -> if (isArabic) "محفظة العملات الرقمية • اضغط للفتح" else "Crypto Wallet • Tap to Open"
                                    }
                                    else -> if (isArabic) "قريباً • بطاقة دولية" else "Coming Soon • Multi-Currency"
                                },
                                color = when (provider) {
                                    "REDOTPAY" -> Color.White
                                    "BYBIT" -> Color(0xFFF7A600)
                                    "BINANCE" -> Color(0xFFF0B90B)
                                    else -> if (isDark) Color(0xFF38BDF8) else Color(0xFF0369A1)
                                },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Card Number (micro-LTR)
                val displayNumber = formatVisaNumberDisplay(
                    rawDigits = cardNumber,
                    provider = provider,
                    isStealth = isStealth
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = displayNumber,
                        color = primaryTextColor,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 2.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Bottom Row: Cardholder, Valid Thru, CVC
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "صاحب البطاقة" else "CARDHOLDER",
                            color = secondaryTextColor,
                            fontSize = if (isArabic) 8.sp else 7.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = if (isArabic) 0.sp else 0.4.sp
                        )
                        Text(
                            text = holderName.ifBlank { "CARDHOLDER" }.uppercase(),
                            color = primaryTextColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (isArabic) stringsVisa.cardExpiryLabel else "VALID THRU",
                                color = secondaryTextColor,
                                fontSize = if (isArabic) 8.sp else 7.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = if (isStealth) "••/••" else expiry.ifBlank { "08/28" },
                                    color = primaryTextColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (isArabic) stringsVisa.cardCvcLabel else "CVC",
                                color = secondaryTextColor,
                                fontSize = if (isArabic) 8.sp else 7.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = if (isArabic) 0.sp else 0.5.sp
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = if (isStealth || cvc.isBlank()) "•••" else cvc,
                                    color = primaryTextColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }

            // Floating Hold-to-Edit Progress Badge while holding 0.5s
            if (holdAnim.value > 0.10f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF0F172A).copy(alpha = 0.88f))
                        .border(1.dp, glowPrimary, RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                tint = glowPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = AppStrings.current.holdingToEditLabel,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { holdAnim.value },
                            modifier = Modifier
                                .width(130.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = glowPrimary,
                            trackColor = Color.White.copy(alpha = 0.2f)
                        )
                    }
                }
            }
        }
    }

    // Hold-to-customize RedotPay / Bybit / Binance hint below card
    val colors = LiquidGlassTheme.colors
    val hintColor = when (provider) {
        "REDOTPAY" -> if (isDark) Color(0xFFFB7185) else colors.adaptiveRose
        "BYBIT" -> if (isDark) Color(0xFFF7A600) else colors.adaptiveAmber
        "BINANCE" -> if (isDark) Color(0xFFF0B90B) else colors.adaptiveAmber
        else -> colors.adaptiveCyan
    }
    Spacer(modifier = Modifier.height(6.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onLongPressEdit)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (isArabic) "اضغط مطولاً نصف ثانية على البطاقة لاختيار ريدوت باي أو بايبت أو بينانس"
            else "Hold card 0.5s to choose RedotPay, Bybit or Binance",
            color = hintColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = hintColor,
            modifier = Modifier.size(13.dp)
        )
    }
}

private fun formatVisaNumberDisplay(
    rawDigits: String,
    provider: String,
    isStealth: Boolean
): String {
    val digits = rawDigits.filter { it.isDigit() }
    if (digits.isEmpty()) {
        return when {
            isStealth -> "••••  ••••  ••••  ••••"
            provider == "BYBIT" -> "5316  ••••  ••••  8890"
            provider == "BINANCE" -> "4895  ••••  ••••  2026"
            else -> "4152  ••••  ••••  3120"
        }
    }
    if (isStealth) {
        val last4 = if (digits.length >= 4) digits.takeLast(4) else digits.padStart(4, '•')
        return "••••  ••••  ••••  $last4"
    }
    return digits.chunked(4).joinToString("  ")
}

/**
 * Realistic tactile EMV Gold Microchip graphic.
 */
@Composable
private fun EmvChipRealistic(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFEF08A),
                        Color(0xFFEAB308),
                        Color(0xFFCA8A04)
                    )
                )
            )
            .border(0.8.dp, Color(0xFF713F12).copy(alpha = 0.6f), RoundedCornerShape(6.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(width = 1f)
            val strokeColor = Color(0xFF713F12).copy(alpha = 0.5f)

            // Horizontal microchip separation line
            drawLine(
                color = strokeColor,
                start = Offset(0f, size.height * 0.5f),
                end = Offset(size.width, size.height * 0.5f),
                strokeWidth = 1f
            )

            // Vertical pad lines
            drawLine(
                color = strokeColor,
                start = Offset(size.width * 0.35f, 0f),
                end = Offset(size.width * 0.35f, size.height),
                strokeWidth = 1f
            )
            drawLine(
                color = strokeColor,
                start = Offset(size.width * 0.65f, 0f),
                end = Offset(size.width * 0.65f, size.height),
                strokeWidth = 1f
            )
        }
    }
}

/**
 * Realistic tactile Silver/Platinum EMV Microchip graphic.
 */
@Composable
private fun SilverEmvChip(modifier: Modifier = Modifier, isDark: Boolean) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFF8FAFC),
                        Color(0xFFCBD5E1),
                        Color(0xFF94A3B8)
                    )
                )
            )
            .border(0.8.dp, Color(0xFF475569).copy(alpha = 0.6f), RoundedCornerShape(6.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeColor = Color(0xFF334155).copy(alpha = 0.5f)
            drawLine(
                color = strokeColor,
                start = Offset(0f, size.height * 0.5f),
                end = Offset(size.width, size.height * 0.5f),
                strokeWidth = 1f
            )
            drawLine(
                color = strokeColor,
                start = Offset(size.width * 0.35f, 0f),
                end = Offset(size.width * 0.35f, size.height),
                strokeWidth = 1f
            )
            drawLine(
                color = strokeColor,
                start = Offset(size.width * 0.65f, 0f),
                end = Offset(size.width * 0.65f, size.height),
                strokeWidth = 1f
            )
        }
    }
}

/**
 * Contactless Radio Wave curves representation.
 */
@Composable
private fun ContactlessWaves(modifier: Modifier = Modifier, tint: Color = Color.White) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(modifier = modifier) {
        val drawWaves: DrawScope.() -> Unit = {
            val stroke = Stroke(width = 1.8f)
            val cy = size.height / 2f
            drawArc(
                color = tint,
                startAngle = -45f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(-size.width * 0.2f, cy - size.height * 0.25f),
                size = Size(size.width * 0.5f, size.height * 0.5f),
                style = stroke
            )
            drawArc(
                color = tint,
                startAngle = -45f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(-size.width * 0.2f, cy - size.height * 0.45f),
                size = Size(size.width * 0.9f, size.height * 0.9f),
                style = stroke
            )
        }
        if (isRtl) {
            scale(scaleX = -1f, scaleY = 1f, pivot = center) {
                drawWaves()
            }
        } else {
            drawWaves()
        }
    }
}

/**
 * Stylized white Algérie Poste crescent-wing emblem matching the Classic Blue card.
 */
@Composable
private fun AlgeriePosteWhiteLogo(
    isArabic: Boolean = false,
    emblemTint: Color = Color.White,
    subtitleTint: Color = Color(0xFFBAE6FD),
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(modifier = Modifier.size(width = 40.dp, height = 26.dp)) {
            val w = size.width
            val h = size.height

            // Outer sweeping crescent / wing arc
            val crescentPath = Path().apply {
                moveTo(w * 0.08f, h * 0.30f)
                cubicTo(
                    w * 0.36f, h * 0.02f,
                    w * 0.92f, h * 0.06f,
                    w * 0.90f, h * 0.46f
                )
                cubicTo(
                    w * 0.88f, h * 0.84f,
                    w * 0.40f, h * 0.92f,
                    w * 0.16f, h * 0.68f
                )
                cubicTo(
                    w * 0.34f, h * 0.66f,
                    w * 0.64f, h * 0.56f,
                    w * 0.64f, h * 0.36f
                )
                cubicTo(
                    w * 0.64f, h * 0.22f,
                    w * 0.36f, h * 0.24f,
                    w * 0.08f, h * 0.30f
                )
                close()
            }
            drawPath(path = crescentPath, color = emblemTint)

            // Slanted postal bar beneath crest
            drawLine(
                color = emblemTint,
                start = Offset(w * 0.18f, h * 0.88f),
                end = Offset(w * 0.82f, h * 0.72f),
                strokeWidth = 3.2f,
                cap = StrokeCap.Round
            )
        }
        Spacer(modifier = Modifier.height(1.dp))
        Text(
            text = "بريد الجزائر",
            color = emblemTint,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.ExtraBold,
            lineHeight = 9.sp
        )
        if (!isArabic) {
            Text(
                text = "ALGÉRIE POSTE",
                color = subtitleTint,
                fontSize = 5.8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.4.sp,
                lineHeight = 7.sp
            )
        }
    }
}

/**
 * Draws the Algerian Classic Blue Edahabia surface artwork:
 * 1) Subtle satin surface lines + upper-left diagonal sapphire sheen
 * 2) Faint landmark line-art silhouettes (Maqam Echahid, Djamaa el Djazaïr minaret, curved dome)
 * 3) Iconic right-hand curved Islamic geometric zellige mosaic strip in Gold, White, Sky Blue & Navy
 * 4) 1-second press-and-hold bottom progress accent
 */
private fun DrawScope.drawClassicEdahabiaArtwork(holdProgress: Float) {
    // 1. Subtle diagonal sheen across upper-left (just above the EMV chip area)
    val glossPath = Path().apply {
        moveTo(0f, size.height * 0.56f)
        quadraticTo(
            size.width * 0.30f, size.height * 0.32f,
            size.width * 0.78f, size.height * 0.24f
        )
        lineTo(size.width * 0.84f, 0f)
        lineTo(0f, 0f)
        close()
    }
    drawPath(
        path = glossPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF60A5FA).copy(alpha = 0.20f),
                Color(0xFF93C5FD).copy(alpha = 0.04f)
            )
        )
    )

    // Subtle brushed diagonal lines
    val step = 16f
    var diagX = -size.height
    while (diagX < size.width + size.height) {
        drawLine(
            color = Color.White.copy(alpha = 0.025f),
            start = Offset(diagX, 0f),
            end = Offset(diagX + size.height, size.height),
            strokeWidth = 1f
        )
        diagX += step
    }

    // 2. Faint Algerian Landmarks Wireframe Silhouettes along bottom
    val watermarkStroke = Stroke(
        width = 1.6f,
        cap = StrokeCap.Round,
        join = StrokeJoin.Round
    )
    val landmarkTint = Color(0xFF93C5FD).copy(alpha = 0.22f)
    val landmarkFaint = Color(0xFFBAE6FD).copy(alpha = 0.14f)

    // Maqam Echahid (Martyrs' Memorial) bottom-left
    val maqamBaseY = size.height * 0.97f
    val maqamCenterX = size.width * 0.13f
    val maqamTopY = size.height * 0.56f
    // Left curved palm-rib
    drawPath(
        path = Path().apply {
            moveTo(maqamCenterX - size.width * 0.055f, maqamBaseY)
            quadraticTo(
                maqamCenterX - size.width * 0.015f, size.height * 0.72f,
                maqamCenterX - size.width * 0.008f, maqamTopY
            )
            lineTo(maqamCenterX + size.width * 0.008f, maqamTopY)
            quadraticTo(
                maqamCenterX + size.width * 0.015f, size.height * 0.72f,
                maqamCenterX + size.width * 0.055f, maqamBaseY
            )
        },
        color = landmarkTint,
        style = watermarkStroke
    )
    // Inner spire line
    drawLine(
        color = landmarkFaint,
        start = Offset(maqamCenterX, maqamTopY + 4f),
        end = Offset(maqamCenterX, maqamBaseY),
        strokeWidth = 1.4f
    )

    // Arched Colonnade & Djamaa el Djazaïr Minaret in center
    val minaretX = size.width * 0.42f
    val minaretW = size.width * 0.042f
    val minaretTopY = size.height * 0.28f
    drawRect(
        color = landmarkTint,
        topLeft = Offset(minaretX, minaretTopY),
        size = Size(minaretW, size.height - minaretTopY),
        style = watermarkStroke
    )
    // Minaret spire cap & inner geometric ribs
    drawPath(
        path = Path().apply {
            moveTo(minaretX, minaretTopY)
            lineTo(minaretX + minaretW / 2f, minaretTopY - size.height * 0.06f)
            lineTo(minaretX + minaretW, minaretTopY)
        },
        color = landmarkTint,
        style = watermarkStroke
    )
    for (tier in 1..4) {
        val ty = minaretTopY + (size.height - minaretTopY) * (tier * 0.2f)
        drawLine(
            color = landmarkFaint,
            start = Offset(minaretX, ty),
            end = Offset(minaretX + minaretW, ty),
            strokeWidth = 1.2f
        )
    }

    // Colonnade arches between Maqam and Minaret
    val archStartX = size.width * 0.22f
    val archWidth = size.width * 0.032f
    for (i in 0..4) {
        val ax = archStartX + i * (archWidth + 4f)
        val ay = size.height * 0.78f
        drawPath(
            path = Path().apply {
                moveTo(ax, size.height)
                lineTo(ax, ay + 10f)
                quadraticTo(ax + archWidth / 2f, ay, ax + archWidth, ay + 10f)
                lineTo(ax + archWidth, size.height)
            },
            color = landmarkFaint,
            style = watermarkStroke
        )
    }

    // Wide Mosque Dome silhouette on bottom-right (before mosaic)
    val domeLeftX = size.width * 0.56f
    val domeRightX = size.width * 0.80f
    drawPath(
        path = Path().apply {
            moveTo(domeLeftX, size.height * 0.94f)
            quadraticTo(
                (domeLeftX + domeRightX) / 2f, size.height * 0.70f,
                domeRightX, size.height * 0.94f
            )
        },
        color = landmarkTint,
        style = watermarkStroke
    )
    drawPath(
        path = Path().apply {
            moveTo(domeLeftX + 18f, size.height * 0.94f)
            quadraticTo(
                (domeLeftX + domeRightX) / 2f, size.height * 0.76f,
                domeRightX - 18f, size.height * 0.94f
            )
        },
        color = landmarkFaint,
        style = watermarkStroke
    )

    // 3. Curved Right-Edge Islamic Geometric Zellige Mosaic Strip
    val mosaicBoundaryPath = Path().apply {
        moveTo(size.width * 0.835f, 0f)
        quadraticTo(
            size.width * 0.895f, size.height * 0.45f,
            size.width * 0.845f, size.height
        )
    }
    val mosaicClipPath = Path().apply {
        addPath(mosaicBoundaryPath)
        lineTo(size.width, size.height)
        lineTo(size.width, 0f)
        close()
    }

    // Soft curve shadow behind the mosaic seam
    drawPath(
        path = mosaicBoundaryPath,
        color = Color(0xFF09163A).copy(alpha = 0.55f),
        style = Stroke(width = 7f)
    )

    clipPath(mosaicClipPath) {
        // Deep royal navy grout background
        drawRect(
            color = Color(0xFF1E3A8A),
            topLeft = Offset(size.width * 0.81f, 0f),
            size = Size(size.width * 0.22f, size.height)
        )

        val tilePalette = listOf(
            Color(0xFFFACC15), // Classic Algerian Gold Yellow
            Color(0xFFFFFFFF), // Pure Ceramic White
            Color(0xFF38BDF8), // Vibrant Sky Blue
            Color(0xFF1D4ED8), // Cobalt Blue
            Color(0xFFFDE047), // Warm Bright Gold
            Color(0xFFE0F2FE), // Ice White-Blue
            Color(0xFF0284C7), // Azure Blue
            Color(0xFF1E3A8A)  // Deep Zellige Navy
        )

        val cellW = size.width * 0.068f
        val cellH = size.height / 5.4f
        val startX = size.width * 0.81f
        val cols = 4
        val rows = 7

        for (r in -1..rows) {
            for (c in 0..cols) {
                val cx = startX + c * cellW + (if (r % 2 == 0) 0f else cellW * 0.5f)
                val cy = r * cellH
                val baseIdx = (r * 3 + c * 5 + 10).let { if (it < 0) -it else it }

                // Primary diamond/kite zellige tile
                val diamond = Path().apply {
                    moveTo(cx, cy - cellH * 0.5f)
                    lineTo(cx + cellW * 0.5f, cy)
                    lineTo(cx, cy + cellH * 0.5f)
                    lineTo(cx - cellW * 0.5f, cy)
                    close()
                }
                val diamondColor = tilePalette[baseIdx % tilePalette.size]
                drawPath(path = diamond, color = diamondColor)
                drawPath(
                    path = diamond,
                    color = Color(0xFF0F2566).copy(alpha = 0.45f),
                    style = Stroke(width = 1.2f)
                )

                // Interlocking 8-pointed star / rosette accents on selected intersections
                if ((r + c) % 2 == 0) {
                    val starColor = when ((r + c * 2) % 3) {
                        0 -> Color(0xFFFACC15) // Gold star
                        1 -> Color.White       // White star
                        else -> Color(0xFF38BDF8) // Sky star
                    }
                    val outerR = cellW * 0.36f
                    val innerR = cellW * 0.18f
                    val starPath = Path()
                    val points = 16
                    for (p in 0 until points) {
                        val angle = (p * PI / 8.0).toFloat()
                        val rad = if (p % 2 == 0) outerR else innerR
                        val sx = cx + cos(angle) * rad
                        val sy = cy + sin(angle) * rad
                        if (p == 0) starPath.moveTo(sx, sy) else starPath.lineTo(sx, sy)
                    }
                    starPath.close()
                    drawPath(path = starPath, color = starColor)
                    drawPath(
                        path = starPath,
                        color = Color(0xFF1E3A8A).copy(alpha = 0.55f),
                        style = Stroke(width = 1.0f)
                    )
                }
            }
        }
    }

    // Crisp luminous border highlight along the left edge of the mosaic band
    drawPath(
        path = mosaicBoundaryPath,
        color = Color(0xFF93C5FD).copy(alpha = 0.45f),
        style = Stroke(width = 1.4f)
    )

    // 4. 1-second Hold Progress Rim Accent at bottom of card
    if (holdProgress > 0.02f) {
        drawRoundRect(
            color = Color(0xFF22D3EE).copy(alpha = 0.9f),
            topLeft = Offset(0f, size.height - 6f),
            size = Size(size.width * holdProgress, 6f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }
}

@Composable
private fun AlgerianCibBankBadge(bankSpec: AlgerianBankCardSpec, isArabic: Boolean = false) {
    val accent = Color(bankSpec.accentHex)
    Column(horizontalAlignment = Alignment.End) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White.copy(alpha = 0.14f))
                .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                .padding(horizontal = 9.dp, vertical = 4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (isArabic) bankSpec.shortCodeAr else bankSpec.shortCode,
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = if (isArabic) 0.sp else 0.6.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = if (isArabic) "الشبكة البنكية المشتركة" else "CIB INTERBANK",
            color = accent.copy(alpha = 0.90f),
            fontSize = 7.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = if (isArabic) 0.sp else 0.7.sp
        )
    }
}

private fun DrawScope.drawAlgerianBankArtwork(
    bankSpec: AlgerianBankCardSpec,
    holdProgress: Float
) {
    val accent = Color(bankSpec.accentHex)
    val secondary = Color(bankSpec.secondaryTextHex)

    when (bankSpec.motif) {
        AlgerianBankMotif.MCA_FAN -> {
            drawMcaFanCardBackground(holdProgress = holdProgress)
        }
        AlgerianBankMotif.EMERALD_ARCS,
        AlgerianBankMotif.EDAHABIA_ZELLIGE -> {
            drawCircle(
                color = accent.copy(alpha = 0.12f),
                radius = size.height * 0.62f,
                center = Offset(size.width * 0.88f, size.height * 0.42f),
                style = Stroke(width = 24f)
            )
            drawCircle(
                color = secondary.copy(alpha = 0.10f),
                radius = size.height * 0.40f,
                center = Offset(size.width * 0.88f, size.height * 0.42f),
                style = Stroke(width = 12f)
            )
        }
        AlgerianBankMotif.SOVEREIGN_RINGS -> {
            for (ring in 1..3) {
                drawCircle(
                    color = accent.copy(alpha = 0.15f - ring * 0.03f),
                    radius = size.height * (0.28f + ring * 0.18f),
                    center = Offset(size.width * 0.84f, size.height * 0.48f),
                    style = Stroke(width = 6f)
                )
            }
        }
        AlgerianBankMotif.DIAGONAL_RIBBONS -> {
            val ray1 = Path().apply {
                moveTo(size.width * 0.54f, 0f)
                lineTo(size.width * 0.74f, 0f)
                lineTo(size.width * 0.46f, size.height)
                lineTo(size.width * 0.26f, size.height)
                close()
            }
            drawPath(ray1, accent.copy(alpha = 0.11f))
            val ray2 = Path().apply {
                moveTo(size.width * 0.78f, 0f)
                lineTo(size.width * 0.88f, 0f)
                lineTo(size.width * 0.60f, size.height)
                lineTo(size.width * 0.50f, size.height)
                close()
            }
            drawPath(ray2, Color.White.copy(alpha = 0.08f))
        }
        AlgerianBankMotif.ISLAMIC_STAR_LATTICE -> {
            val cx = size.width * 0.84f
            val cy = size.height * 0.48f
            val r = size.height * 0.38f
            val star = Path()
            for (p in 0 until 16) {
                val angle = (p * PI / 8.0).toFloat()
                val rad = if (p % 2 == 0) r else r * 0.52f
                val px = cx + cos(angle) * rad
                val py = cy + sin(angle) * rad
                if (p == 0) star.moveTo(px, py) else star.lineTo(px, py)
            }
            star.close()
            drawPath(star, accent.copy(alpha = 0.16f), style = Stroke(width = 4.5f))
            drawCircle(
                color = accent.copy(alpha = 0.12f),
                radius = r * 0.34f,
                center = Offset(cx, cy),
                style = Stroke(width = 3f)
            )
        }
        AlgerianBankMotif.SPLIT_DYNAMIC -> {
            val split = Path().apply {
                moveTo(size.width * 0.58f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width, size.height)
                lineTo(size.width * 0.36f, size.height)
                close()
            }
            drawPath(split, Color.Black.copy(alpha = 0.22f))
            drawLine(
                color = accent.copy(alpha = 0.38f),
                start = Offset(size.width * 0.58f, 0f),
                end = Offset(size.width * 0.36f, size.height),
                strokeWidth = 3f
            )
        }
    }

    if (holdProgress > 0.02f) {
        drawRoundRect(
            color = accent.copy(alpha = 0.92f),
            topLeft = Offset(0f, size.height - 6f),
            size = Size(size.width * holdProgress, 6f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }
}
