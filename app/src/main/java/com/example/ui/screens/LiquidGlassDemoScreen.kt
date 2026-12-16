package com.example.ui.screens

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VaultDisplayStateStore
import com.example.ui.components.LiquidGlassBackdropHost
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.edgeFadeVerticalContentPadding
import com.example.ui.components.rememberLiquidGlassBackdropState
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.ArabicStrings
import com.example.ui.i18n.isolateLtr
import com.example.ui.theme.LiquidGlassTheme
import java.util.Locale
import kotlin.math.roundToInt

private data class DemoColorfulTile(
    val titleEn: String,
    val titleAr: String,
    val subtitleEn: String,
    val subtitleAr: String,
    val amount: String,
    val gradientColors: List<Color>
)

private val demoShowcaseTiles = listOf(
    DemoColorfulTile(
        titleEn = "Aurora Reserve Vault",
        titleAr = "خزنة أورورا الاحتياطية",
        subtitleEn = "High-contrast backdrop for optical refraction",
        subtitleAr = "خلفية عالية التباين لاختبار انكسار الزجاج",
        amount = "+245,000 DZD",
        gradientColors = listOf(Color(0xFF0EA5E9), Color(0xFF6366F1), Color(0xFFEC4899))
    ),
    DemoColorfulTile(
        titleEn = "Emerald Savings Pulse",
        titleAr = "نبض الادخار الزمردي",
        subtitleEn = "Scroll beneath the floating glass card above",
        subtitleAr = "مرر هذه البطاقات تحت البطاقة الزجاجية العائمة",
        amount = "+88,500 DZD",
        gradientColors = listOf(Color(0xFF10B981), Color(0xFF06B6D4), Color(0xFF3B82F6))
    ),
    DemoColorfulTile(
        titleEn = "Sunset Gold Bullion",
        titleAr = "سبائك الذهب الفاخرة",
        subtitleEn = "Rich warm gradient for chromatic dispersion",
        subtitleAr = "تدرج دافئ لإظهار تشتت الألوان على الحواف",
        amount = "142.8 g",
        gradientColors = listOf(Color(0xFFF59E0B), Color(0xFFEF4444), Color(0xFFA855F7))
    ),
    DemoColorfulTile(
        titleEn = "Midnight Crypto Square",
        titleAr = "سكوار والعملات الرقمية",
        subtitleEn = "Vibrant dark-mode texture passing under glass",
        subtitleAr = "تدرجات لونية واضحة تمر خلف الزجاج الداكن",
        amount = "$3,420.00",
        gradientColors = listOf(Color(0xFF8B5CF6), Color(0xFFEC4899), Color(0xFFF97316))
    ),
    DemoColorfulTile(
        titleEn = "Oceanic Card Hub",
        titleAr = "مركز البطاقات البحري",
        subtitleEn = "Notice the curved meniscus lens along corners",
        subtitleAr = "لاحظ انحناء العدسة وتألق الإضاءة على الحواف",
        amount = "VISA •••• 4821",
        gradientColors = listOf(Color(0xFF14B8A6), Color(0xFF0284C7), Color(0xFF4F46E5))
    ),
    DemoColorfulTile(
        titleEn = "Royal Coral Transfer",
        titleAr = "تحويل مرجاني سريع",
        subtitleEn = "Smooth 60-90 FPS hardware GraphicsLayer capture",
        subtitleAr = "سلاسة 60 إلى 90 إطار بالثانية عبر عتاد الجهاز",
        amount = "-19,200 DZD",
        gradientColors = listOf(Color(0xFFF43F5E), Color(0xFFFB923C), Color(0xFFFACC15))
    )
)

/**
 * Interactive Liquid Glass showcase & live parameter lab rendered over rich colorful scrolling
 * media and geometric orbs so users can see real-time backdrop blur, AGSL refraction, and
 * directional specular rim highlights in Dark Mode.
 */
@Composable
fun LiquidGlassDemoScreen(
    isLabActive: Boolean = false,
    onToggleLabActive: ((Boolean) -> Unit)? = null,
    initialCornerRadiusDp: Float = 26f,
    initialBlurRadiusDp: Float = 22f,
    initialRefractionStrength: Float = 16f,
    initialEdgeFalloff: Float = 0.28f,
    initialLensZoom: Float = 1.04f,
    initialRefractionCurve: Float = 2.2f,
    initialChromaticDispersion: Float = 0.08f,
    initialSpecularStrength: Float = 0.85f,
    initialTintAlpha: Float = 0.40f,
    initialAccentGlowAlpha: Float = 0.24f,
    onOpticsChanged: (
        cornerRadiusDp: Float,
        blurRadiusDp: Float,
        refractionStrength: Float,
        edgeFalloff: Float,
        lensZoom: Float,
        refractionCurve: Float,
        chromaticDispersion: Float,
        specularStrength: Float,
        tintAlpha: Float,
        accentGlowAlpha: Float
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _ -> },
    onCommitOptics: (
        cornerRadiusDp: Float,
        blurRadiusDp: Float,
        refractionStrength: Float,
        edgeFalloff: Float,
        lensZoom: Float,
        refractionCurve: Float,
        chromaticDispersion: Float,
        specularStrength: Float,
        tintAlpha: Float,
        accentGlowAlpha: Float
    ) -> Unit = onOpticsChanged,
    onResetOptics: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isArabic = AppStrings.current is ArabicStrings
    val colors = LiquidGlassTheme.colors
    val powerSaving = com.example.ui.theme.LocalPowerSavingMode.current
    val backdropState = rememberLiquidGlassBackdropState()

    var cornerRadiusDp by remember { mutableFloatStateOf(initialCornerRadiusDp) }
    var blurRadiusDp by remember { mutableFloatStateOf(initialBlurRadiusDp) }
    var specularStrength by remember { mutableFloatStateOf(initialSpecularStrength) }
    var tintAlpha by remember { mutableFloatStateOf(initialTintAlpha) }
    var refractionStrength by remember { mutableFloatStateOf(initialRefractionStrength) }
    var edgeFalloff by remember { mutableFloatStateOf(initialEdgeFalloff) }
    var lensZoom by remember { mutableFloatStateOf(initialLensZoom) }
    var refractionCurve by remember { mutableFloatStateOf(initialRefractionCurve) }
    var chromaticDispersion by remember { mutableFloatStateOf(initialChromaticDispersion) }
    var accentGlowAlpha by remember { mutableFloatStateOf(initialAccentGlowAlpha) }
    val context = LocalContext.current
    val realmKey = LocalVaultRealmKey.current
    var isDraggingOptics by remember { mutableStateOf(false) }
    var hasDirtyDragToCommit by remember { mutableStateOf(false) }
    var showControlsSheet by remember(realmKey) {
        mutableStateOf(VaultDisplayStateStore.getLiquidGlassControlsVisible(context, realmKey))
    }
    LaunchedEffect(realmKey, showControlsSheet) {
        if (realmKey.isNotEmpty()) VaultDisplayStateStore.setLiquidGlassControlsVisible(context, realmKey, showControlsSheet)
    }

    LaunchedEffect(
        isDraggingOptics,
        initialCornerRadiusDp,
        initialBlurRadiusDp,
        initialRefractionStrength,
        initialEdgeFalloff,
        initialLensZoom,
        initialRefractionCurve,
        initialChromaticDispersion,
        initialSpecularStrength,
        initialTintAlpha,
        initialAccentGlowAlpha
    ) {
        if (isDraggingOptics) return@LaunchedEffect
        if (kotlin.math.abs(cornerRadiusDp - initialCornerRadiusDp) > 0.01f) cornerRadiusDp = initialCornerRadiusDp
        if (kotlin.math.abs(blurRadiusDp - initialBlurRadiusDp) > 0.01f) blurRadiusDp = initialBlurRadiusDp
        if (kotlin.math.abs(refractionStrength - initialRefractionStrength) > 0.01f) refractionStrength = initialRefractionStrength
        if (kotlin.math.abs(edgeFalloff - initialEdgeFalloff) > 0.002f) edgeFalloff = initialEdgeFalloff
        if (kotlin.math.abs(lensZoom - initialLensZoom) > 0.002f) lensZoom = initialLensZoom
        if (kotlin.math.abs(refractionCurve - initialRefractionCurve) > 0.01f) refractionCurve = initialRefractionCurve
        if (kotlin.math.abs(chromaticDispersion - initialChromaticDispersion) > 0.002f) chromaticDispersion = initialChromaticDispersion
        if (kotlin.math.abs(specularStrength - initialSpecularStrength) > 0.01f) specularStrength = initialSpecularStrength
        if (kotlin.math.abs(tintAlpha - initialTintAlpha) > 0.002f) tintAlpha = initialTintAlpha
        if (kotlin.math.abs(accentGlowAlpha - initialAccentGlowAlpha) > 0.002f) accentGlowAlpha = initialAccentGlowAlpha
    }

    val emitOpticsUpdate = { commit: Boolean ->
        val callback = if (commit) onCommitOptics else onOpticsChanged
        callback(
            cornerRadiusDp,
            blurRadiusDp,
            refractionStrength,
            edgeFalloff,
            lensZoom,
            refractionCurve,
            chromaticDispersion,
            specularStrength,
            tintAlpha,
            accentGlowAlpha
        )
    }

    val currentEmitCommit by rememberUpdatedState {
        if (hasDirtyDragToCommit) {
            hasDirtyDragToCommit = false
            onCommitOptics(
                cornerRadiusDp,
                blurRadiusDp,
                refractionStrength,
                edgeFalloff,
                lensZoom,
                refractionCurve,
                chromaticDispersion,
                specularStrength,
                tintAlpha,
                accentGlowAlpha
            )
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            currentEmitCommit()
        }
    }

    val runtimeStatus = remember(isArabic, powerSaving) {
        when {
            powerSaving ->
                if (isArabic) "وضع توفير الطاقة — التعتيم والتأثيرات متوقفة"
                else "Power Saving active — Blur & shaders paused"
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                if (isArabic) "Android 13+ AGSL مفعّل" else "Android 13+ AGSL Active"
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
                if (isArabic) "Android 12 Blur مفعّل" else "Android 12 RenderEffect Blur"
            else ->
                if (isArabic) "وضع التوافق البصري" else "Compatibility Fallback"
        }
    }

    val isDark = colors.isDark
    val glassSurfaceTint = if (isDark) Color(0xFF0A1120) else Color(0xFFFCFDFF)
    val dockSurfaceTint = if (isDark) Color(0xFF080E1B) else Color(0xFFF8FAFF)
    val heroTintAlpha = if (isDark) tintAlpha else (tintAlpha + 0.24f).coerceAtMost(0.86f)
    val dockTintAlpha = if (isDark) (tintAlpha + 0.14f).coerceAtMost(0.86f) else (tintAlpha + 0.30f).coerceAtMost(0.92f)
    val surfacePrimaryText = if (isDark) Color.White else colors.textPrimary
    val surfaceSecondaryText = if (isDark) Color.White.copy(alpha = 0.72f) else colors.textSecondary

    LiquidGlassBackdropHost(
        state = backdropState,
        modifier = modifier
            .fillMaxSize()
            .testTag("liquid_glass_demo_screen"),
        backdrop = {
            // Vibrant Dark or Daylight backdrop with vivid mesh orbs + scrolling colorful textured cards
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (isDark) Color(0xFF050811) else colors.bgStart)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF0EA5E9).copy(alpha = if (isDark) 0.52f else 0.24f),
                                Color(0xFF6366F1).copy(alpha = if (isDark) 0.24f else 0.12f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.18f, size.height * 0.22f),
                            radius = size.minDimension * 0.65f
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFEC4899).copy(alpha = if (isDark) 0.45f else 0.20f),
                                Color(0xFFF59E0B).copy(alpha = if (isDark) 0.18f else 0.10f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.85f, size.height * 0.48f),
                            radius = size.minDimension * 0.60f
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF10B981).copy(alpha = if (isDark) 0.42f else 0.18f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.35f, size.height * 0.82f),
                            radius = size.minDimension * 0.55f
                        )
                    )
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = edgeFadeVerticalContentPadding(
                        extraTop = 176.dp,
                        extraBottom = if (showControlsSheet) 290.dp else 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "scroll_hint") {
                        Text(
                            text = if (isArabic) {
                                "مرر البطاقات الملونة للأعلى والأسفل لتشاهد انكسار وضبابية الزجاج السائل فوقها"
                            } else {
                                "Scroll vibrant cards beneath the floating Liquid Glass surfaces above"
                            },
                            color = if (isDark) Color.White.copy(alpha = 0.78f) else colors.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }
                    itemsIndexed(
                        items = demoShowcaseTiles + demoShowcaseTiles,
                        key = { idx, item -> "${idx}_${item.titleEn}" }
                    ) { _, tile ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(Brush.linearGradient(colors = tile.gradientColors))
                                .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(22.dp))
                                .padding(horizontal = 18.dp, vertical = 18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isArabic) tile.titleAr else tile.titleEn,
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (isArabic) tile.subtitleAr else tile.subtitleEn,
                                        color = Color.White.copy(alpha = 0.88f),
                                        fontSize = 12.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.30f))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = isolateLtr(tile.amount),
                                        color = Color.White,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        overlay = {
            val outerPadding = edgeFadeVerticalContentPadding(extraTop = 8.dp, extraBottom = 14.dp)

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val availableHeight = (maxHeight - outerPadding.calculateTopPadding() - outerPadding.calculateBottomPadding())
                    .coerceAtLeast(0.dp)
                val maxHeroHeight = (availableHeight * 0.46f).coerceAtLeast(120.dp)
                val maxControlsHeight = (availableHeight * 0.46f).coerceAtMost(360.dp)

                // 1. Floating Liquid Glass Hero Card near top (scrolls vibrant tiles right beneath it!)
                LiquidGlassSurface(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(
                            top = outerPadding.calculateTopPadding(),
                            start = 16.dp,
                            end = 16.dp
                        )
                        .fillMaxWidth()
                        .heightIn(max = maxHeroHeight)
                        .testTag("liquid_glass_demo_hero"),
                    cornerRadius = cornerRadiusDp.dp,
                    blurRadius = blurRadiusDp.dp,
                    tintColor = glassSurfaceTint,
                    tintAlpha = heroTintAlpha,
                    specularStrength = specularStrength,
                    refractionStrength = refractionStrength,
                    edgeFalloff = edgeFalloff,
                    lensZoom = lensZoom,
                    refractionCurve = refractionCurve,
                    chromaticDispersion = chromaticDispersion,
                    accentGlowColor = colors.adaptiveCyan,
                    accentGlowAlpha = accentGlowAlpha
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(colors.adaptiveCyan.copy(alpha = if (isDark) 0.20f else 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = colors.adaptiveCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = if (isArabic) "الزجاج السائل الحقيقي" else "Liquid Glass Surface",
                                        color = surfacePrimaryText,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = runtimeStatus,
                                        color = if (powerSaving) {
                                            colors.adaptiveAmber
                                        } else {
                                            colors.adaptiveCyan.copy(alpha = 0.92f)
                                        },
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            IconButton(
                                onClick = { showControlsSheet = !showControlsSheet },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("toggle_glass_controls_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = if (isArabic) "تعديل الخصائص" else "Toggle tuning controls",
                                    tint = surfacePrimaryText
                                )
                            }
                        }

                        if (powerSaving) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.adaptiveAmber.copy(alpha = if (isDark) 0.16f else 0.14f))
                                    .border(
                                        1.dp,
                                        colors.adaptiveAmber.copy(alpha = 0.42f),
                                        RoundedCornerShape(10.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("liquid_glass_power_saving_notice"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BatterySaver,
                                    contentDescription = null,
                                    tint = colors.adaptiveAmber,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isArabic) {
                                        "وضع توفير الطاقة مفعّل — أوقفه مؤقتاً لمعاينة التغبيش والانكسار المباشر"
                                    } else {
                                        "Power Saving is active — turn it off in Settings to preview live blur & refraction"
                                    },
                                    color = surfacePrimaryText,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = if (isArabic) "الرصيد المعروض عبر الزجاج" else "Refracted Vault Balance",
                                    color = surfaceSecondaryText,
                                    fontSize = 11.5.sp
                                )
                                Text(
                                    text = isolateLtr("333,500.00 DZD"),
                                    color = surfacePrimaryText,
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(colors.adaptiveEmerald.copy(alpha = if (isDark) 0.18f else 0.14f))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                    contentDescription = null,
                                    tint = colors.adaptiveEmerald,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "+18.6%",
                                    color = colors.adaptiveEmerald,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // 2. Floating Bottom Tuning Dock (bounded height + internal scroll so center cards stay visible)
                if (showControlsSheet) {
                    LiquidGlassSurface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(
                                bottom = outerPadding.calculateBottomPadding(),
                                start = 14.dp,
                                end = 14.dp
                            )
                            .fillMaxWidth()
                            .heightIn(max = maxControlsHeight),
                        cornerRadius = cornerRadiusDp.dp,
                        blurRadius = blurRadiusDp.dp,
                        tintColor = dockSurfaceTint,
                        tintAlpha = dockTintAlpha,
                        specularStrength = specularStrength,
                        refractionStrength = refractionStrength,
                        edgeFalloff = edgeFalloff,
                        lensZoom = lensZoom,
                        refractionCurve = refractionCurve,
                        chromaticDispersion = chromaticDispersion,
                        accentGlowColor = colors.secondaryNeon,
                        accentGlowAlpha = accentGlowAlpha
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isArabic) "معايرة طبقات الزجاج السائل" else "Optics & Shader Controls",
                                    color = surfacePrimaryText,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                if (onToggleLabActive != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = if (isArabic) {
                                                if (isLabActive) "مفعّل" else "تفعيل"
                                            } else {
                                                if (isLabActive) "ACTIVE" else "APPLY"
                                            },
                                            color = if (isLabActive) colors.adaptiveEmerald else surfaceSecondaryText,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Switch(
                                            checked = isLabActive,
                                            onCheckedChange = onToggleLabActive,
                                            modifier = Modifier.testTag("liquid_glass_demo_enable_switch"),
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = if (isDark) colors.adaptiveEmerald else Color.White,
                                                checkedTrackColor = if (isDark) colors.adaptiveEmerald.copy(alpha = 0.35f) else colors.adaptiveEmerald,
                                                uncheckedThumbColor = if (isDark) Color.White.copy(alpha = 0.72f) else colors.textMuted,
                                                uncheckedTrackColor = if (isDark) Color.White.copy(alpha = 0.18f) else colors.glassSurface
                                            )
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        isDraggingOptics = false
                                        hasDirtyDragToCommit = false
                                        cornerRadiusDp = 26f
                                        blurRadiusDp = 22f
                                        specularStrength = 0.85f
                                        tintAlpha = 0.40f
                                        refractionStrength = 16f
                                        edgeFalloff = 0.28f
                                        lensZoom = 1.04f
                                        refractionCurve = 2.2f
                                        chromaticDispersion = 0.08f
                                        accentGlowAlpha = 0.24f
                                        if (onResetOptics != null) {
                                            onResetOptics()
                                        } else {
                                            emitOpticsUpdate(true)
                                        }
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("reset_glass_controls_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.RestartAlt,
                                        contentDescription = if (isArabic) "إعادة الضبط" else "Reset",
                                        tint = colors.adaptiveCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            val finishSliderDrag = {
                                isDraggingOptics = false
                                hasDirtyDragToCommit = false
                                emitOpticsUpdate(true)
                            }
                            GlassParamSlider(
                                label = if (isArabic) "نصف قطر الزوايا" else "Corner Radius",
                                valueText = "${cornerRadiusDp.roundToInt()} dp",
                                value = cornerRadiusDp,
                                range = 8f..36f,
                                onValueChange = {
                                    isDraggingOptics = true
                                    hasDirtyDragToCommit = true
                                    cornerRadiusDp = it
                                    emitOpticsUpdate(false)
                                },
                                onValueChangeFinished = finishSliderDrag,
                                testTag = "slider_corner_radius"
                            )
                            GlassParamSlider(
                                label = if (isArabic) "قوة الضبابية (Blur)" else "Blur Intensity",
                                valueText = "${blurRadiusDp.roundToInt()} dp",
                                value = blurRadiusDp,
                                range = 0f..34f,
                                onValueChange = {
                                    isDraggingOptics = true
                                    hasDirtyDragToCommit = true
                                    blurRadiusDp = it
                                    emitOpticsUpdate(false)
                                },
                                onValueChangeFinished = finishSliderDrag,
                                testTag = "slider_blur_intensity"
                            )
                            GlassParamSlider(
                                label = if (isArabic) "انكسار العدسة (AGSL)" else "AGSL Refraction",
                                valueText = "${refractionStrength.roundToInt()} dp",
                                value = refractionStrength,
                                range = 0f..28f,
                                onValueChange = {
                                    isDraggingOptics = true
                                    hasDirtyDragToCommit = true
                                    refractionStrength = it
                                    emitOpticsUpdate(false)
                                },
                                onValueChangeFinished = finishSliderDrag,
                                testTag = "slider_agsl_refraction"
                            )
                            GlassParamSlider(
                                label = if (isArabic) "عرض منطقة الانكسار (Falloff)" else "Edge Falloff",
                                valueText = "${(edgeFalloff * 100).roundToInt()}%",
                                value = edgeFalloff,
                                range = 0.10f..0.60f,
                                onValueChange = {
                                    isDraggingOptics = true
                                    hasDirtyDragToCommit = true
                                    edgeFalloff = it
                                    emitOpticsUpdate(false)
                                },
                                onValueChangeFinished = finishSliderDrag,
                                testTag = "slider_edge_falloff"
                            )
                            GlassParamSlider(
                                label = if (isArabic) "تكبير العدسة (Lens Zoom)" else "Lens Magnification",
                                valueText = String.format(Locale.US, "%.2fx", lensZoom),
                                value = lensZoom,
                                range = 0.90f..1.15f,
                                onValueChange = {
                                    isDraggingOptics = true
                                    hasDirtyDragToCommit = true
                                    lensZoom = it
                                    emitOpticsUpdate(false)
                                },
                                onValueChangeFinished = finishSliderDrag,
                                testTag = "slider_lens_magnification"
                            )
                            GlassParamSlider(
                                label = if (isArabic) "منحنى الانكسار (Curve)" else "Refraction Curve",
                                valueText = String.format(Locale.US, "%.1f", refractionCurve),
                                value = refractionCurve,
                                range = 1.0f..4.0f,
                                onValueChange = {
                                    isDraggingOptics = true
                                    hasDirtyDragToCommit = true
                                    refractionCurve = it
                                    emitOpticsUpdate(false)
                                },
                                onValueChangeFinished = finishSliderDrag,
                                testTag = "slider_refraction_curve"
                            )
                            GlassParamSlider(
                                label = if (isArabic) "التشتت اللوني (Dispersion)" else "Chromatic Dispersion",
                                valueText = "${(chromaticDispersion * 100).roundToInt()}%",
                                value = chromaticDispersion,
                                range = 0.00f..0.30f,
                                onValueChange = {
                                    isDraggingOptics = true
                                    hasDirtyDragToCommit = true
                                    chromaticDispersion = it
                                    emitOpticsUpdate(false)
                                },
                                onValueChangeFinished = finishSliderDrag,
                                testTag = "slider_chromatic_dispersion"
                            )
                            GlassParamSlider(
                                label = if (isArabic) "لمعان الحواف (Specular)" else "Specular Rim",
                                valueText = "${(specularStrength * 100).roundToInt()}%",
                                value = specularStrength,
                                range = 0f..1.4f,
                                onValueChange = {
                                    isDraggingOptics = true
                                    hasDirtyDragToCommit = true
                                    specularStrength = it
                                    emitOpticsUpdate(false)
                                },
                                onValueChangeFinished = finishSliderDrag,
                                testTag = "slider_specular_rim"
                            )
                            GlassParamSlider(
                                label = if (isArabic) "تعتيم الزجاج (Tint)" else "Tint Scrim",
                                valueText = "${(tintAlpha * 100).roundToInt()}%",
                                value = tintAlpha,
                                range = 0.12f..0.78f,
                                onValueChange = {
                                    isDraggingOptics = true
                                    hasDirtyDragToCommit = true
                                    tintAlpha = it
                                    emitOpticsUpdate(false)
                                },
                                onValueChangeFinished = finishSliderDrag,
                                testTag = "slider_tint_scrim"
                            )
                            GlassParamSlider(
                                label = if (isArabic) "توهج الإضاءة المحيطة (Glow)" else "Accent Glow",
                                valueText = "${(accentGlowAlpha * 100).roundToInt()}%",
                                value = accentGlowAlpha,
                                range = 0f..0.50f,
                                onValueChange = {
                                    isDraggingOptics = true
                                    hasDirtyDragToCommit = true
                                    accentGlowAlpha = it
                                    emitOpticsUpdate(false)
                                },
                                onValueChangeFinished = finishSliderDrag,
                                testTag = "slider_accent_glow"
                            )
                        }
                    }
                } else {
                    // Compact floating mini dock pill when sliders are collapsed
                    LiquidGlassSurface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = outerPadding.calculateBottomPadding() + 6.dp)
                            .padding(horizontal = 24.dp),
                        cornerRadius = 28.dp,
                        blurRadius = blurRadiusDp.dp,
                        tintColor = glassSurfaceTint,
                        tintAlpha = heroTintAlpha,
                        specularStrength = specularStrength,
                        refractionStrength = refractionStrength,
                        edgeFalloff = edgeFalloff,
                        lensZoom = lensZoom,
                        refractionCurve = refractionCurve,
                        chromaticDispersion = chromaticDispersion,
                        accentGlowColor = colors.adaptiveCyan,
                        accentGlowAlpha = accentGlowAlpha,
                        onClick = { showControlsSheet = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(22.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CreditCard, contentDescription = null, tint = colors.adaptiveCyan, modifier = Modifier.size(22.dp))
                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = colors.adaptiveEmerald, modifier = Modifier.size(22.dp))
                            Icon(Icons.Default.BlurOn, contentDescription = null, tint = colors.adaptiveAmber, modifier = Modifier.size(22.dp))
                            Icon(Icons.Default.Lock, contentDescription = null, tint = colors.adaptiveRose, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun GlassParamSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    testTag: String
) {
    val colors = LiquidGlassTheme.colors
    val isDark = colors.isDark
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                color = if (isDark) Color.White.copy(alpha = 0.85f) else colors.textPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = valueText,
                color = colors.adaptiveCyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = range,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
            colors = SliderDefaults.colors(
                thumbColor = if (isDark) Color.White else colors.adaptiveCyan,
                activeTrackColor = colors.adaptiveCyan,
                inactiveTrackColor = if (isDark) Color.White.copy(alpha = 0.18f) else colors.textMuted.copy(alpha = 0.25f)
            )
        )
    }
}
