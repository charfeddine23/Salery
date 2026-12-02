package com.example.ui.theme

import android.content.res.Configuration
import androidx.annotation.DimenRes
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * Window & device form factor classification for adaptive Jetpack Compose layouts.
 */
data class AdaptiveLayoutInfo(
    val screenWidthDp: Int,
    val screenHeightDp: Int,
    val isCompactPhone: Boolean,
    val isTablet: Boolean,
    val isLargeTablet: Boolean,
    val isLandscape: Boolean,
    val columns: Int,
    val gridColumns: Int,
    val useNavRail: Boolean
)

/**
 * Responsive dimension tokens automatically derived from dimens.xml
 * (values, values-sw360dp, values-sw600dp, values-sw720dp, values-sw840dp).
 */
data class AdaptiveDimens(
    val screenPaddingH: Dp,
    val screenPaddingV: Dp,
    val cardPaddingSmall: Dp,
    val cardPadding: Dp,
    val cardPaddingLarge: Dp,
    val spacingXs: Dp,
    val spacingSm: Dp,
    val spacingMd: Dp,
    val spacingLg: Dp,
    val spacingXl: Dp,
    val spacingXxl: Dp,
    val cornerRadiusXs: Dp,
    val cornerRadiusSm: Dp,
    val cornerRadiusMd: Dp,
    val cornerRadiusLg: Dp,
    val cornerRadiusXl: Dp,
    val iconSizeXs: Dp,
    val iconSizeSm: Dp,
    val iconSizeMd: Dp,
    val iconSizeLg: Dp,
    val iconSizeXl: Dp,
    val buttonHeight: Dp,
    val fabSize: Dp,
    val appBarHeight: Dp,
    val bottomBarHeight: Dp,
    val dialogMaxWidth: Dp,
    val contentMaxWidth: Dp
)

/**
 * Scalable typography sizes (sp) backed by responsive Android dimension resources.
 */
data class AdaptiveTypography(
    val caption: TextUnit,
    val bodyXs: TextUnit,
    val bodySm: TextUnit,
    val body: TextUnit,
    val bodyLg: TextUnit,
    val titleSm: TextUnit,
    val title: TextUnit,
    val titleLg: TextUnit,
    val headline: TextUnit,
    val display: TextUnit,
    val hero: TextUnit
) {
    val titleLarge: TextUnit get() = titleLg
}

val LocalAdaptiveLayoutInfo = compositionLocalOf {
    AdaptiveLayoutInfo(
        screenWidthDp = 360,
        screenHeightDp = 640,
        isCompactPhone = false,
        isTablet = false,
        isLargeTablet = false,
        isLandscape = false,
        columns = 1,
        gridColumns = 2,
        useNavRail = false
    )
}

val LocalAdaptiveDimens = compositionLocalOf {
    AdaptiveDimens(
        screenPaddingH = 16.dp,
        screenPaddingV = 12.dp,
        cardPaddingSmall = 12.dp,
        cardPadding = 16.dp,
        cardPaddingLarge = 20.dp,
        spacingXs = 4.dp,
        spacingSm = 8.dp,
        spacingMd = 12.dp,
        spacingLg = 16.dp,
        spacingXl = 20.dp,
        spacingXxl = 28.dp,
        cornerRadiusXs = 6.dp,
        cornerRadiusSm = 10.dp,
        cornerRadiusMd = 14.dp,
        cornerRadiusLg = 20.dp,
        cornerRadiusXl = 24.dp,
        iconSizeXs = 14.dp,
        iconSizeSm = 18.dp,
        iconSizeMd = 22.dp,
        iconSizeLg = 26.dp,
        iconSizeXl = 34.dp,
        buttonHeight = 48.dp,
        fabSize = 56.dp,
        appBarHeight = 64.dp,
        bottomBarHeight = 68.dp,
        dialogMaxWidth = 440.dp,
        contentMaxWidth = 600.dp
    )
}

val LocalAdaptiveTypography = compositionLocalOf {
    AdaptiveTypography(
        caption = 10.sp,
        bodyXs = 11.sp,
        bodySm = 12.sp,
        body = 13.sp,
        bodyLg = 15.sp,
        titleSm = 16.sp,
        title = 18.sp,
        titleLg = 20.sp,
        headline = 24.sp,
        display = 28.sp,
        hero = 32.sp
    )
}

@Composable
fun rememberAdaptiveLayoutInfo(): AdaptiveLayoutInfo {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    val screenHeight = configuration.screenHeightDp
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val isCompactPhone = screenWidth < 360
    val isTablet = configuration.smallestScreenWidthDp >= 600 || screenWidth >= 600
    val isLargeTablet = configuration.smallestScreenWidthDp >= 720 || screenWidth >= 840

    val columns = when {
        isLargeTablet -> 2
        isTablet || (isLandscape && screenWidth >= 560) -> 2
        else -> 1
    }

    val gridColumns = when {
        screenWidth >= 840 -> 3
        columns >= 2 -> 2
        isCompactPhone -> 1
        else -> 2
    }

    val useNavRail = isTablet && (isLandscape || screenWidth >= 720)

    return remember(screenWidth, screenHeight, isCompactPhone, isLandscape, isTablet, isLargeTablet) {
        AdaptiveLayoutInfo(
            screenWidthDp = screenWidth,
            screenHeightDp = screenHeight,
            isCompactPhone = isCompactPhone,
            isTablet = isTablet,
            isLargeTablet = isLargeTablet,
            isLandscape = isLandscape,
            columns = columns,
            gridColumns = gridColumns,
            useNavRail = useNavRail
        )
    }
}

@Composable
fun rememberAdaptiveDimens(
    layoutDensity: String = "COMFORTABLE",
    cornerStyle: String = "ROUNDED"
): AdaptiveDimens {
    val densityScale = when (layoutDensity) {
        "COMPACT" -> 0.82f
        "LARGE" -> 1.14f
        else -> 1.0f
    }
    val cornerScale = when (cornerStyle) {
        "SHARP" -> 0.50f
        "MEDIUM" -> 0.72f
        "PILL" -> 1.30f
        else -> 1.0f
    }
    return AdaptiveDimens(
        screenPaddingH = dimensionResource(R.dimen.screen_padding_horizontal) * densityScale,
        screenPaddingV = dimensionResource(R.dimen.screen_padding_vertical) * densityScale,
        cardPaddingSmall = dimensionResource(R.dimen.card_padding_small) * densityScale,
        cardPadding = dimensionResource(R.dimen.card_padding) * densityScale,
        cardPaddingLarge = dimensionResource(R.dimen.card_padding_large) * densityScale,
        spacingXs = dimensionResource(R.dimen.spacing_xs) * densityScale,
        spacingSm = dimensionResource(R.dimen.spacing_sm) * densityScale,
        spacingMd = dimensionResource(R.dimen.spacing_md) * densityScale,
        spacingLg = dimensionResource(R.dimen.spacing_lg) * densityScale,
        spacingXl = dimensionResource(R.dimen.spacing_xl) * densityScale,
        spacingXxl = dimensionResource(R.dimen.spacing_xxl) * densityScale,
        cornerRadiusXs = (dimensionResource(R.dimen.corner_radius_xs) * cornerScale).coerceAtLeast(3.dp),
        cornerRadiusSm = (dimensionResource(R.dimen.corner_radius_sm) * cornerScale).coerceAtLeast(5.dp),
        cornerRadiusMd = (dimensionResource(R.dimen.corner_radius_md) * cornerScale).coerceAtLeast(7.dp),
        cornerRadiusLg = (dimensionResource(R.dimen.corner_radius_lg) * cornerScale).coerceAtLeast(9.dp),
        cornerRadiusXl = (dimensionResource(R.dimen.corner_radius_xl) * cornerScale).coerceAtLeast(11.dp),
        iconSizeXs = dimensionResource(R.dimen.icon_size_xs),
        iconSizeSm = dimensionResource(R.dimen.icon_size_sm),
        iconSizeMd = dimensionResource(R.dimen.icon_size_md),
        iconSizeLg = dimensionResource(R.dimen.icon_size_lg),
        iconSizeXl = dimensionResource(R.dimen.icon_size_xl),
        buttonHeight = dimensionResource(R.dimen.button_height).coerceAtLeast(48.dp),
        fabSize = dimensionResource(R.dimen.fab_size),
        appBarHeight = dimensionResource(R.dimen.app_bar_height),
        bottomBarHeight = dimensionResource(R.dimen.bottom_bar_height),
        dialogMaxWidth = dimensionResource(R.dimen.dialog_max_width),
        contentMaxWidth = dimensionResource(R.dimen.content_max_width)
    )
}

/**
 * Reads an `sp`-backed `<dimen>` without double-multiplying [LocalDensity.current.fontScale].
 * `dimensionResource()` pre-multiplies sp by fontScale, so dividing out fontScale preserves the exact
 * base sp value which Compose then scales once cleanly according to user accessibility settings.
 */
@Composable
private fun scaledSp(@DimenRes id: Int, textFactor: Float = 1.0f): TextUnit {
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(0.5f)
    return ((dimensionResource(id).value / fontScale) * textFactor).sp
}

@Composable
fun rememberAdaptiveTypography(layoutDensity: String = "COMFORTABLE"): AdaptiveTypography {
    val textFactor = when (layoutDensity) {
        "COMPACT" -> 0.93f
        "LARGE" -> 1.10f
        else -> 1.0f
    }
    return AdaptiveTypography(
        caption = scaledSp(R.dimen.text_caption, textFactor),
        bodyXs = scaledSp(R.dimen.text_body_xs, textFactor),
        bodySm = scaledSp(R.dimen.text_body_sm, textFactor),
        body = scaledSp(R.dimen.text_body, textFactor),
        bodyLg = scaledSp(R.dimen.text_body_lg, textFactor),
        titleSm = scaledSp(R.dimen.text_title_sm, textFactor),
        title = scaledSp(R.dimen.text_title, textFactor),
        titleLg = scaledSp(R.dimen.text_title_lg, textFactor),
        headline = scaledSp(R.dimen.text_headline, textFactor),
        display = scaledSp(R.dimen.text_display, textFactor),
        hero = scaledSp(R.dimen.text_hero, textFactor)
    )
}

/**
 * Top-level provider of responsive layout tokens and typography.
 */
@Composable
fun ProvideAdaptiveDesign(
    layoutDensity: String = "COMFORTABLE",
    cornerStyle: String = "ROUNDED",
    content: @Composable () -> Unit
) {
    val layoutInfo = rememberAdaptiveLayoutInfo()
    val dimens = rememberAdaptiveDimens(layoutDensity = layoutDensity, cornerStyle = cornerStyle)
    val typography = rememberAdaptiveTypography(layoutDensity = layoutDensity)

    CompositionLocalProvider(
        LocalAdaptiveLayoutInfo provides layoutInfo,
        LocalAdaptiveDimens provides dimens,
        LocalAdaptiveTypography provides typography,
        content = content
    )
}

/**
 * Centers content and constrains maximum width on large screens to avoid awkward stretching.
 */
fun Modifier.adaptiveContentWidth(maxWidth: Dp = 1200.dp): Modifier = this
    .widthIn(max = maxWidth)
    .wrapContentWidth(Alignment.CenterHorizontally)
