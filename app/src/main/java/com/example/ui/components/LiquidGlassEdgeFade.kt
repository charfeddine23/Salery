package com.example.ui.components

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LiquidGlassTheme
import kotlin.math.abs

val LocalEdgeFadeOuterPadding = compositionLocalOf { PaddingValues(0.dp) }

@Composable
fun edgeFadeVerticalContentPadding(
    extraTop: Dp = 0.dp,
    extraBottom: Dp = 0.dp
): PaddingValues {
    val outer = LocalEdgeFadeOuterPadding.current
    return PaddingValues(
        top = outer.calculateTopPadding() + extraTop,
        bottom = outer.calculateBottomPadding() + extraBottom
    )
}

/**
 * Records full-bleed scrollable screen content into [backdropState] in the Draw phase
 * (zero recomposition during scroll) so floating [LiquidGlassSurface] top/bottom bars
 * render live Liquid Glass Lab refraction, blur, chromatic dispersion, and specular highlights
 * over whatever scrolls underneath.
 */
@Composable
fun LiquidGlassBackdropRecorder(
    backdropState: LiquidGlassBackdropState,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    if (!enabled) {
        Box(
            modifier = modifier.fillMaxSize(),
            content = content
        )
        return
    }

    val scrollTracker = remember(backdropState) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (consumed.y != 0f || consumed.x != 0f) {
                    backdropState.invalidateBackdrop()
                }
                return Offset.Zero
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                backdropState.originInRoot.value = coords.positionInRoot()
            }
            .nestedScroll(scrollTracker)
            .drawWithContent {
                backdropState.revision.intValue
                backdropState.layer.record {
                    this@drawWithContent.drawContent()
                }
                drawLayer(backdropState.layer)
            },
        content = content
    )
}

/**
 * Renders a subtle, zero-recomposition progressive fade-in blur and atmospheric feather mist
 * behind the floating top and bottom bars without polluting [backdropState] itself.
 */
@Composable
fun LiquidGlassEdgeFadeOverlay(
    topHeight: Dp,
    bottomHeight: Dp,
    backdropState: LiquidGlassBackdropState?,
    modifier: Modifier = Modifier,
    blurRadius: Dp = 10.dp
) {
    val colors = LiquidGlassTheme.colors
    val powerSaving = com.example.ui.theme.LocalPowerSavingMode.current
    val mistColor = colors.bgStart
    val isDark = colors.isDark
    val blurPx = with(LocalDensity.current) { blurRadius.toPx().coerceIn(0f, 36f) }

    val cachedBlurEffect: RenderEffect? = remember(blurPx, powerSaving) {
        if (!powerSaving && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx > 0.5f) {
            AndroidRenderEffect
                .createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP)
                .asComposeRenderEffect()
        } else {
            null
        }
    }
    val activeBackdrop = if (powerSaving) null else backdropState

    Box(modifier = modifier.fillMaxSize()) {
        if (topHeight > 1.dp) {
            EdgeFadeBlurBand(
                isTop = true,
                height = topHeight,
                mistColor = mistColor,
                isDark = isDark,
                backdropState = activeBackdrop,
                blurEffect = cachedBlurEffect,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
        if (bottomHeight > 1.dp) {
            EdgeFadeBlurBand(
                isTop = false,
                height = bottomHeight,
                mistColor = mistColor,
                isDark = isDark,
                backdropState = activeBackdrop,
                blurEffect = cachedBlurEffect,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun EdgeFadeBlurBand(
    isTop: Boolean,
    height: Dp,
    mistColor: Color,
    isDark: Boolean,
    backdropState: LiquidGlassBackdropState?,
    blurEffect: RenderEffect?,
    modifier: Modifier = Modifier
) {
    val bandOriginInRoot = remember { mutableStateOf(Offset.Zero) }
    val hasHardwareBlur = backdropState != null && blurEffect != null
    val peakMistAlpha = when {
        hasHardwareBlur && isDark -> 0.34f
        hasHardwareBlur && !isDark -> 0.38f
        isDark -> 0.56f
        else -> 0.62f
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .onGloballyPositioned { coords ->
                val pos = coords.positionInRoot()
                if (abs(bandOriginInRoot.value.x - pos.x) > 0.5f ||
                    abs(bandOriginInRoot.value.y - pos.y) > 0.5f
                ) {
                    bandOriginInRoot.value = pos
                }
            }
    ) {
        if (backdropState != null && blurEffect != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        compositingStrategy = CompositingStrategy.Offscreen
                    }
                    .drawWithCache {
                        val maskBrush = if (isTop) {
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.00f to Color.Black.copy(alpha = 0.90f),
                                    0.44f to Color.Black.copy(alpha = 0.72f),
                                    0.72f to Color.Black.copy(alpha = 0.36f),
                                    0.89f to Color.Black.copy(alpha = 0.11f),
                                    1.00f to Color.Transparent
                                )
                            )
                        } else {
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.00f to Color.Transparent,
                                    0.11f to Color.Black.copy(alpha = 0.11f),
                                    0.28f to Color.Black.copy(alpha = 0.36f),
                                    0.56f to Color.Black.copy(alpha = 0.72f),
                                    1.00f to Color.Black.copy(alpha = 0.90f)
                                )
                            )
                        }
                        onDrawWithContent {
                            drawContent()
                            drawRect(brush = maskBrush, blendMode = BlendMode.DstIn)
                        }
                    }
            ) {
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer {
                            clip = true
                            compositingStrategy = CompositingStrategy.Offscreen
                            renderEffect = blurEffect
                        }
                ) {
                    backdropState.revision.intValue
                    val layer = backdropState.layer
                    if (layer.size.width > 0 && layer.size.height > 0) {
                        val hostOrigin = backdropState.originInRoot.value
                        val myOrigin = bandOriginInRoot.value
                        val dx = myOrigin.x - hostOrigin.x
                        val dy = myOrigin.y - hostOrigin.y
                        translate(left = -dx, top = -dy) {
                            drawLayer(layer)
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .matchParentSize()
                .drawWithCache {
                    val mistBrush = if (isTop) {
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.00f to mistColor.copy(alpha = peakMistAlpha),
                                0.46f to mistColor.copy(alpha = peakMistAlpha * 0.58f),
                                0.76f to mistColor.copy(alpha = peakMistAlpha * 0.22f),
                                1.00f to Color.Transparent
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.00f to Color.Transparent,
                                0.24f to mistColor.copy(alpha = peakMistAlpha * 0.22f),
                                0.54f to mistColor.copy(alpha = peakMistAlpha * 0.58f),
                                1.00f to mistColor.copy(alpha = peakMistAlpha)
                            )
                        )
                    }
                    onDrawBehind {
                        drawRect(brush = mistBrush)
                    }
                }
        )
    }
}
