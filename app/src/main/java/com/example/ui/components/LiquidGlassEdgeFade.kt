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
    blurRadius: Dp = 10.dp,
    useLabOptics: Boolean = false
) {
    val colors = LiquidGlassTheme.colors
    val powerSaving = com.example.ui.theme.LocalPowerSavingMode.current
    val optics = com.example.ui.theme.LocalAppearanceVisualConfig.current.liquidGlassOptics
    val applyTopLabOptics = useLabOptics && optics.enabled
    val mistColor = colors.bgStart
    val isDark = colors.isDark
    val density = LocalDensity.current
    val bottomBlurPx = with(density) { blurRadius.toPx().coerceIn(0f, 48f) }
    val topBlurPx = if (applyTopLabOptics) {
        with(density) { (optics.blurRadiusDp * 1.15f).dp.toPx().coerceIn(0f, 54f) }
    } else {
        bottomBlurPx
    }

    val cachedBottomBlurEffect: RenderEffect? = remember(bottomBlurPx, powerSaving) {
        if (!powerSaving && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && bottomBlurPx > 0.5f) {
            AndroidRenderEffect
                .createBlurEffect(bottomBlurPx, bottomBlurPx, Shader.TileMode.CLAMP)
                .asComposeRenderEffect()
        } else {
            null
        }
    }
    val cachedTopBlurEffect: RenderEffect? = remember(topBlurPx, bottomBlurPx, powerSaving, cachedBottomBlurEffect) {
        if (abs(topBlurPx - bottomBlurPx) < 0.25f) {
            cachedBottomBlurEffect
        } else if (!powerSaving && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && topBlurPx > 0.5f) {
            AndroidRenderEffect
                .createBlurEffect(topBlurPx, topBlurPx, Shader.TileMode.CLAMP)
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
                blurEffect = cachedTopBlurEffect,
                optics = if (applyTopLabOptics) optics else null,
                accentGlowColor = colors.primaryNeon,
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
                blurEffect = cachedBottomBlurEffect,
                accentGlowColor = colors.primaryNeon,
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
    optics: com.example.ui.theme.LiquidGlassOpticsConfig? = null,
    accentGlowColor: Color = Color.Transparent,
    modifier: Modifier = Modifier
) {
    val bandOriginInRoot = remember { mutableStateOf(Offset.Zero) }
    val hasHardwareBlur = backdropState != null && blurEffect != null
    val falloff = optics?.edgeFalloff?.coerceIn(0.15f, 1.0f) ?: 0.54f
    val peakMistAlpha = if (optics != null) {
        val baseTint = if (isDark) {
            (optics.tintAlpha + 0.05f).coerceIn(0.14f, 0.88f)
        } else {
            (optics.tintAlpha + 0.20f).coerceIn(0.28f, 0.90f)
        }
        if (hasHardwareBlur) baseTint else (baseTint + 0.16f).coerceAtMost(0.86f)
    } else {
        when {
            hasHardwareBlur && isDark -> 0.40f
            hasHardwareBlur && !isDark -> 0.46f
            isDark -> 0.60f
            else -> 0.66f
        }
    }
    val accentGlowAlpha = if (optics != null && isTop) {
        (optics.accentGlowAlpha.coerceIn(0f, 1f) * 0.46f).coerceIn(0f, 0.44f)
    } else if (hasHardwareBlur && accentGlowColor != Color.Transparent) {
        if (isTop) {
            if (isDark) 0.09f else 0.07f
        } else {
            if (isDark) 0.06f else 0.045f
        }
    } else {
        0f
    }
    val specularAlpha = if (optics != null && isTop) {
        (optics.specularStrength.coerceIn(0f, 1f) * if (isDark) 0.24f else 0.36f).coerceIn(0f, 0.38f)
    } else if (hasHardwareBlur) {
        if (isTop) {
            if (isDark) 0.11f else 0.20f
        } else {
            if (isDark) 0.07f else 0.13f
        }
    } else {
        0f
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
                            if (optics != null) {
                                val peakMask = (0.84f + (1f - falloff) * 0.12f + optics.tintAlpha * 0.10f)
                                    .coerceIn(0.78f, 0.98f)
                                val midStop = (0.38f + falloff * 0.22f).coerceIn(0.32f, 0.62f)
                                val lowStop = (0.66f + falloff * 0.22f).coerceIn(0.60f, 0.90f)
                                val tailStop = (0.87f + falloff * 0.09f).coerceIn(0.84f, 0.97f)
                                Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.00f to Color.Black.copy(alpha = peakMask),
                                        midStop to Color.Black.copy(alpha = peakMask * 0.84f),
                                        lowStop to Color.Black.copy(alpha = peakMask * 0.45f),
                                        tailStop to Color.Black.copy(alpha = 0.14f),
                                        1.00f to Color.Transparent
                                    )
                                )
                            } else {
                                Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.00f to Color.Black.copy(alpha = 0.95f),
                                        0.48f to Color.Black.copy(alpha = 0.79f),
                                        0.75f to Color.Black.copy(alpha = 0.44f),
                                        0.91f to Color.Black.copy(alpha = 0.14f),
                                        1.00f to Color.Transparent
                                    )
                                )
                            }
                        } else {
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.00f to Color.Transparent,
                                    0.09f to Color.Black.copy(alpha = 0.14f),
                                    0.25f to Color.Black.copy(alpha = 0.44f),
                                    0.52f to Color.Black.copy(alpha = 0.79f),
                                    1.00f to Color.Black.copy(alpha = 0.95f)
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
                    val midMistStop = if (optics != null) (0.38f + falloff * 0.22f).coerceIn(0.34f, 0.64f) else 0.48f
                    val lowMistStop = if (optics != null) (0.70f + falloff * 0.19f).coerceIn(0.64f, 0.90f) else 0.78f
                    val mistBrush = if (isTop) {
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.00f to mistColor.copy(alpha = peakMistAlpha),
                                midMistStop to mistColor.copy(alpha = peakMistAlpha * 0.62f),
                                lowMistStop to mistColor.copy(alpha = peakMistAlpha * 0.25f),
                                1.00f to Color.Transparent
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.00f to Color.Transparent,
                                0.22f to mistColor.copy(alpha = peakMistAlpha * 0.25f),
                                0.52f to mistColor.copy(alpha = peakMistAlpha * 0.62f),
                                1.00f to mistColor.copy(alpha = peakMistAlpha)
                            )
                        )
                    }
                    val glowBrush = if (accentGlowAlpha > 0.004f) {
                        if (isTop) {
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.00f to accentGlowColor.copy(alpha = accentGlowAlpha),
                                    midMistStop to accentGlowColor.copy(alpha = accentGlowAlpha * 0.36f),
                                    1.00f to Color.Transparent
                                )
                            )
                        } else {
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.00f to Color.Transparent,
                                    (1f - midMistStop) to accentGlowColor.copy(alpha = accentGlowAlpha * 0.34f),
                                    1.00f to accentGlowColor.copy(alpha = accentGlowAlpha)
                                )
                            )
                        }
                    } else null
                    val specularBrush = if (specularAlpha > 0.004f) {
                        if (isTop) {
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.00f to Color.White.copy(alpha = specularAlpha),
                                    0.28f to Color.White.copy(alpha = specularAlpha * 0.30f),
                                    0.58f to Color.Transparent
                                )
                            )
                        } else {
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.44f to Color.Transparent,
                                    0.74f to Color.White.copy(alpha = specularAlpha * 0.28f),
                                    1.00f to Color.White.copy(alpha = specularAlpha)
                                )
                            )
                        }
                    } else null
                    onDrawBehind {
                        drawRect(brush = mistBrush)
                        if (glowBrush != null) drawRect(brush = glowBrush)
                        if (specularBrush != null) drawRect(brush = specularBrush)
                    }
                }
        )
    }
}
