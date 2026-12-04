package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LiquidGlassTheme
import com.example.ui.theme.LocalAdaptiveDimens
import com.example.ui.theme.LocalAdaptiveTypography
import com.example.ui.theme.LocalAppearanceVisualConfig
import com.example.ui.theme.LocalForceOpaqueSettings
import com.example.ui.theme.LocalFullBlurDialogActive
import com.example.ui.theme.LocalReduceMotionEnabled
import com.example.ui.theme.NeuDarkHighlight
import com.example.ui.theme.ThemeSurfaceEffect
import com.example.ui.theme.breathingGlow
import com.example.ui.theme.contrastInk
import com.example.ui.theme.neumorphicDepth
import com.example.ui.theme.resolveCornerRadiusOverride
import com.example.ui.theme.solidOver

@Composable
fun GlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LiquidGlassTheme.colors
    val visualConfig = LocalAppearanceVisualConfig.current
    val forceOpaqueSettings = LocalForceOpaqueSettings.current
    val reduceMotion = LocalReduceMotionEnabled.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val amoledFactor = if (visualConfig.amoledBlackEnabled && colors.isDark) 0.45f else 1f
    val opticsEnabled = !forceOpaqueSettings && visualConfig.liquidGlassOptics.enabled

    when {
        forceOpaqueSettings -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                colors.bgStart.copy(alpha = 1f),
                                colors.bgCenter.copy(alpha = 1f),
                                colors.bgEnd.copy(alpha = 1f)
                            )
                        )
                    ),
                content = content
            )
        }
        !opticsEnabled && colors.isNeumorphic -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(colors.bgStart),
                content = content
            )
        }
        !opticsEnabled && colors.surfaceEffect == ThemeSurfaceEffect.MINIMAL_FLAT -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(colors.bgStart, colors.bgCenter, colors.bgEnd)
                        )
                    ),
                content = content
            )
        }
        colors.surfaceEffect == ThemeSurfaceEffect.BLUEPRINT_GRID -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(colors.bgStart, colors.bgCenter, colors.bgEnd)
                        )
                    )
                    .drawBehind {
                        val stepPx = 28.dp.toPx()
                        val majorStep = stepPx * 4f
                        val minorCol = colors.primaryNeon.copy(alpha = if (colors.isDark) 0.065f else 0.08f)
                        val majorCol = colors.primaryNeon.copy(alpha = if (colors.isDark) 0.14f else 0.15f)
                        var x = 0f
                        while (x <= size.width) {
                            val isMajor = kotlin.math.abs(x % majorStep) < 1f
                            drawLine(
                                color = if (isMajor) majorCol else minorCol,
                                start = Offset(x, 0f),
                                end = Offset(x, size.height),
                                strokeWidth = if (isMajor) 1.2f else 0.7f
                            )
                            x += stepPx
                        }
                        var y = 0f
                        while (y <= size.height) {
                            val isMajor = kotlin.math.abs(y % majorStep) < 1f
                            drawLine(
                                color = if (isMajor) majorCol else minorCol,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = if (isMajor) 1.2f else 0.7f
                            )
                            y += stepPx
                        }
                    },
                content = content
            )
        }
        !opticsEnabled && colors.surfaceEffect == ThemeSurfaceEffect.BRUTALIST_LUXURY -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(colors.bgStart, colors.bgCenter, colors.bgEnd)
                        )
                    )
                    .drawBehind {
                        drawLine(
                            color = colors.primaryNeon.copy(alpha = 0.22f),
                            start = Offset(0f, size.height * 0.14f),
                            end = Offset(size.width, size.height * 0.14f),
                            strokeWidth = 1.5f
                        )
                        val lineX = if (isRtl) size.width * 0.12f else size.width * 0.88f
                        drawLine(
                            color = colors.secondaryNeon.copy(alpha = 0.14f),
                            start = Offset(lineX, 0f),
                            end = Offset(lineX, size.height),
                            strokeWidth = 1.2f
                        )
                    },
                content = content
            )
        }
        colors.surfaceEffect == ThemeSurfaceEffect.METALLIC_SHEEN -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                colors.bgStart,
                                colors.bgCenter,
                                colors.bgStart,
                                colors.bgEnd
                            ),
                            start = Offset.Zero,
                            end = Offset(1200f, 1800f)
                        )
                    )
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (colors.isDark) 0.07f else 0.28f),
                                    colors.primaryNeon.copy(alpha = if (colors.isDark) 0.08f else 0.06f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * (if (isRtl) 0.75f else 0.25f), size.height * 0.18f),
                                radius = minOf(size.width, size.height) * 0.65f
                            )
                        )
                    },
                content = content
            )
        }
        colors.surfaceEffect == ThemeSurfaceEffect.RETRO_NOIR -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(colors.bgStart, colors.bgCenter, colors.bgEnd)
                        )
                    )
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    colors.primaryNeon.copy(alpha = if (colors.isDark) 0.12f else 0.09f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.5f, size.height * 0.22f),
                                radius = minOf(size.width, size.height) * 0.62f
                            )
                        )
                    },
                content = content
            )
        }
        else -> {
            // AURORA_GLASS & HOLOGRAPHIC_PRISM: Subtle breathing pulse for liquid orbs
            val pulse = if (reduceMotion) {
                1.0f
            } else {
                val transition = rememberInfiniteTransition(label = "liquid_glass_bg")
                val animatedPulse by transition.animateFloat(
                    initialValue = 0.85f,
                    targetValue = 1.15f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(4000, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "pulse"
                )
                animatedPulse
            }
            val isHolo = colors.surfaceEffect == ThemeSurfaceEffect.HOLOGRAPHIC_PRISM

            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(colors.bgStart, colors.bgCenter, colors.bgEnd)
                        )
                    )
                    .drawBehind {
                        val minDim = minOf(size.width, size.height)
                        val orb1Radius = minDim * 0.52f * pulse
                        val orb2Radius = minDim * 0.46f * (2f - pulse)
                        val orb3Radius = minDim * 0.42f * pulse

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    colors.primaryNeon.copy(alpha = (if (colors.isDark) (if (isHolo) 0.25f else 0.20f) else 0.10f) * amoledFactor),
                                    colors.primaryNeon.copy(alpha = (if (colors.isDark) 0.08f else 0.035f) * amoledFactor),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * (if (isRtl) 0.82f else 0.18f), size.height * 0.16f),
                                radius = orb1Radius
                            )
                        )

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    colors.secondaryNeon.copy(alpha = (if (colors.isDark) (if (isHolo) 0.22f else 0.16f) else 0.08f) * amoledFactor),
                                    colors.secondaryNeon.copy(alpha = (if (colors.isDark) 0.06f else 0.025f) * amoledFactor),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * (if (isRtl) 0.16f else 0.84f), size.height * 0.42f),
                                radius = orb2Radius
                            )
                        )

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    colors.successColor.copy(alpha = if (colors.isDark) 0.14f else 0.055f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * (if (isRtl) 0.70f else 0.30f), size.height * 0.82f),
                                radius = orb3Radius
                            )
                        )

                        if (size.width >= 600f) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        colors.primaryNeon.copy(alpha = if (colors.isDark) 0.10f else 0.04f),
                                        Color.Transparent
                                    ),
                                    center = Offset(size.width * (if (isRtl) 0.22f else 0.78f), size.height * 0.88f),
                                    radius = minDim * 0.38f
                                )
                            )
                        }
                    },
                content = content
            )
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    cornerRadius: Dp? = null,
    borderColor: Color = LiquidGlassTheme.colors.glassBorder,
    backgroundColor: Color = LiquidGlassTheme.colors.glassCard,
    borderWidth: Dp = 1.dp,
    breathingGlow: Boolean = true,
    isHero: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LiquidGlassTheme.colors
    val visualConfig = LocalAppearanceVisualConfig.current
    val forceOpaqueSettings = LocalForceOpaqueSettings.current
    val fullBlurDialogActive = LocalFullBlurDialogActive.current
    val isDialogShellInFullBlur = fullBlurDialogActive && backgroundColor == colors.dialogBackground
    val optics = visualConfig.liquidGlassOptics
    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(color = colors.primaryNeon),
            onClick = onClick
        )
    } else Modifier

    val density = LocalDensity.current
    val baseCornerRadius = cornerRadius ?: if (shape is RoundedCornerShape) {
        with(density) {
            val px = shape.topStart.toPx(androidx.compose.ui.geometry.Size(100f, 100f), this)
            if (px.isFinite() && px >= 0f) px.toDp() else 20.dp
        }
    } else {
        20.dp
    }
    val effectiveCornerRadius = resolveCornerRadiusOverride(
        baseRadius = baseCornerRadius,
        cornerStyle = visualConfig.cornerStyle
    )
    val effectiveShape: Shape = if (shape is RoundedCornerShape && visualConfig.cornerStyle != "ROUNDED") {
        RoundedCornerShape(effectiveCornerRadius)
    } else {
        shape
    }

    val glowModifier = Modifier.breathingGlow(
        enabled = breathingGlow,
        cornerRadius = effectiveCornerRadius,
        minAlpha = if (colors.isDark) 0.05f else 0.03f,
        maxAlpha = if (colors.isDark) 0.18f else 0.10f,
        minScale = 0.99f,
        maxScale = 1.03f
    )

    if (!optics.enabled && colors.isNeumorphic) {
        Box(
            modifier = modifier
                .then(glowModifier)
                .neumorphicDepth(
                    cornerRadius = effectiveCornerRadius,
                    elevation = 4.dp,
                    isDark = colors.isDark,
                    backgroundColor = backgroundColor
                )
                .then(clickModifier)
        ) {
            // Inner crisp border matching stroke width and corner curvature
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(effectiveShape)
                    .border(
                        border = BorderStroke(
                            width = borderWidth,
                            color = if (colors.isDark) NeuDarkHighlight.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.60f)
                        ),
                        shape = effectiveShape
                    )
            )
            // Fully clipped content container (uniform smooth clipping on all 4 corners)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(effectiveShape)
            ) {
                content()
            }
        }
    } else if (!optics.enabled && colors.surfaceEffect == ThemeSurfaceEffect.BRUTALIST_LUXURY) {
        val brutalShape = RoundedCornerShape(8.dp)
        Box(
            modifier = modifier
                .clip(brutalShape)
                .border(
                    border = BorderStroke(
                        width = if (borderWidth < 1.5.dp) 1.5.dp else borderWidth,
                        color = borderColor
                    ),
                    shape = brutalShape
                )
                .background(backgroundColor, brutalShape)
                .then(clickModifier),
            content = content
        )
    } else {
        val useLiquidOptics = isDialogShellInFullBlur || (
            !forceOpaqueSettings && (
                optics.enabled ||
                    colors.surfaceEffect == ThemeSurfaceEffect.AURORA_GLASS ||
                    colors.surfaceEffect == ThemeSurfaceEffect.HOLOGRAPHIC_PRISM
                )
            )
        val resolvedCardBg = when {
            isDialogShellInFullBlur -> backgroundColor
            forceOpaqueSettings -> {
                if (backgroundColor.alpha <= 0.01f) colors.glassCard.copy(alpha = 1f)
                else backgroundColor.solidOver(colors.bgCenter)
            }
            optics.enabled -> {
                when {
                    backgroundColor.alpha <= 0.01f -> backgroundColor
                    backgroundColor == colors.dialogBackground -> {
                        val modalAlpha = maxOf(optics.tintAlpha + 0.34f, if (colors.isDark) 0.72f else 0.80f)
                            .coerceAtMost(0.90f)
                        backgroundColor.copy(alpha = modalAlpha)
                    }
                    backgroundColor.alpha >= 0.78f -> {
                        val glassCap = if (colors.isDark) {
                            (optics.tintAlpha + 0.12f).coerceIn(0.28f, 0.64f)
                        } else {
                            (optics.tintAlpha + 0.24f).coerceIn(0.40f, 0.78f)
                        }
                        backgroundColor.copy(alpha = glassCap)
                    }
                    else -> backgroundColor
                }
            }
            else -> backgroundColor
        }
        val resolvedBorderCol = when {
            isDialogShellInFullBlur -> borderColor
            forceOpaqueSettings -> borderColor.solidOver(resolvedCardBg)
            optics.enabled && borderColor.alpha <= 0.05f -> colors.glassBorderSubtle
            else -> borderColor
        }
        Box(
            modifier = modifier
                .then(glowModifier)
                .clip(effectiveShape)
                .then(
                    if (useLiquidOptics && effectiveShape is RoundedCornerShape) {
                        Modifier.drawWithCache {
                            val strokePx = borderWidth.toPx().coerceAtLeast(1f)
                            val innerStrokePx = (strokePx * 0.72f).coerceAtLeast(0.75f)
                            val rPx = effectiveCornerRadius.toPx()
                            val labSpecularRatio = if (optics.enabled) {
                                (optics.specularStrength / 0.85f).coerceIn(0.35f, 1.65f)
                            } else {
                                1f
                            }
                            val labGlowAlpha = if (optics.enabled) optics.accentGlowAlpha else 0f
                            val specularBoost = (if (colors.isDark) 1f else 0.68f) * labSpecularRatio

                            val depthBodyBrush = if (resolvedCardBg.alpha <= 0.01f) {
                                Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                            } else {
                                Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.00f to resolvedCardBg.copy(alpha = (resolvedCardBg.alpha * 0.88f).coerceIn(0.05f, 0.94f)),
                                        0.42f to resolvedCardBg,
                                        1.00f to resolvedCardBg.copy(alpha = (resolvedCardBg.alpha * 1.12f).coerceIn(0.08f, 0.96f))
                                    )
                                )
                            }
                            val topCausticAlpha = if (colors.isDark) {
                                (0.14f * labSpecularRatio).coerceAtMost(0.28f)
                            } else {
                                (0.36f * labSpecularRatio).coerceAtMost(0.52f)
                            }
                            val topCausticBrush = Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.00f to Color.White.copy(alpha = topCausticAlpha),
                                    0.22f to Color.White.copy(alpha = if (colors.isDark) 0.04f * labSpecularRatio else 0.12f),
                                    0.50f to Color.Transparent
                                )
                            )
                            val accentCatchBrush = if (labGlowAlpha > 0.01f) {
                                Brush.radialGradient(
                                    colors = listOf(
                                        colors.primaryNeon.copy(alpha = (labGlowAlpha * 0.38f).coerceAtMost(0.22f)),
                                        colors.secondaryNeon.copy(alpha = (labGlowAlpha * 0.18f).coerceAtMost(0.11f)),
                                        Color.Transparent
                                    ),
                                    center = Offset(size.width * 0.18f, size.height * 0.12f),
                                    radius = maxOf(size.width, size.height).coerceAtLeast(120f) * 0.72f
                                )
                            } else {
                                null
                            }
                            val directionalSpecularBrush = Brush.linearGradient(
                                colorStops = arrayOf(
                                    0.00f to Color.White.copy(alpha = ((if (colors.isDark) 0.52f else 0.86f) * specularBoost).coerceAtMost(0.95f)),
                                    0.20f to resolvedBorderCol.copy(alpha = ((if (colors.isDark) 0.82f else 0.90f) * labSpecularRatio).coerceAtMost(0.95f)),
                                    0.52f to resolvedBorderCol.copy(alpha = if (colors.isDark) (if (optics.enabled) 0.26f else 0.18f) else (if (optics.enabled) 0.52f else 0.44f)),
                                    0.80f to (if (colors.surfaceEffect == ThemeSurfaceEffect.HOLOGRAPHIC_PRISM || optics.enabled) colors.secondaryNeon else resolvedBorderCol)
                                        .copy(alpha = if (colors.isDark) (if (optics.enabled) 0.46f else 0.34f) else (if (optics.enabled) 0.54f else 0.48f)),
                                    1.00f to resolvedBorderCol.copy(alpha = if (colors.isDark) 0.60f else 0.76f)
                                ),
                                start = Offset.Zero,
                                end = Offset(size.width, size.height)
                            )
                            val innerBevelBrush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = ((if (colors.isDark) 0.18f else 0.52f) * labSpecularRatio).coerceAtMost(0.62f)),
                                    Color.Transparent,
                                    Color(0xFF0F172A).copy(alpha = if (colors.isDark) 0.18f else 0.07f)
                                ),
                                start = Offset.Zero,
                                end = Offset(size.width * 0.7f, size.height)
                            )

                            onDrawBehind {
                                val halfStroke = strokePx * 0.5f
                                val inset = strokePx + innerStrokePx * 0.5f
                                drawRect(brush = depthBodyBrush)
                                if (accentCatchBrush != null) {
                                    drawRect(brush = accentCatchBrush)
                                }
                                drawRect(brush = topCausticBrush)
                                if (size.width > inset * 2f && size.height > inset * 2f) {
                                    drawRoundRect(
                                        brush = innerBevelBrush,
                                        topLeft = Offset(inset, inset),
                                        size = Size(size.width - inset * 2f, size.height - inset * 2f),
                                        cornerRadius = CornerRadius((rPx - inset).coerceAtLeast(1f)),
                                        style = Stroke(width = innerStrokePx)
                                    )
                                }
                                drawRoundRect(
                                    brush = directionalSpecularBrush,
                                    topLeft = Offset(halfStroke, halfStroke),
                                    size = Size(
                                        (size.width - strokePx).coerceAtLeast(1f),
                                        (size.height - strokePx).coerceAtLeast(1f)
                                    ),
                                    cornerRadius = CornerRadius((rPx - halfStroke).coerceAtLeast(1f)),
                                    style = Stroke(width = strokePx)
                                )
                            }
                        }
                    } else {
                        Modifier
                            .border(
                                border = BorderStroke(
                                    width = borderWidth,
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            resolvedBorderCol,
                                            resolvedBorderCol.copy(alpha = if (colors.isDark) 0.25f else 0.58f),
                                            if (colors.surfaceEffect == ThemeSurfaceEffect.HOLOGRAPHIC_PRISM || optics.enabled) {
                                                colors.secondaryNeon.copy(alpha = 0.45f)
                                            } else if (colors.isDark) {
                                                Color.Transparent
                                            } else {
                                                resolvedBorderCol.copy(alpha = 0.45f)
                                            },
                                            resolvedBorderCol.copy(alpha = if (colors.isDark) 0.45f else 0.72f)
                                        )
                                    )
                                ),
                                shape = effectiveShape
                            )
                            .background(resolvedCardBg, effectiveShape)
                    }
                )
                .then(clickModifier),
            content = content
        )
    }
}

@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = LiquidGlassTheme.colors.primaryNeon,
    contentColor: Color = containerColor.contrastInk(),
    shape: Shape = RoundedCornerShape(16.dp),
    enabled: Boolean = true
) {
    val colors = LiquidGlassTheme.colors
    val dimens = LocalAdaptiveDimens.current
    val typo = LocalAdaptiveTypography.current
    val visualConfig = LocalAppearanceVisualConfig.current
    val forceOpaqueSettings = LocalForceOpaqueSettings.current
    val optics = visualConfig.liquidGlassOptics
    val effectiveCorner = resolveCornerRadiusOverride(16.dp, visualConfig.cornerStyle)
    val effectiveShape: Shape = if (shape is RoundedCornerShape && visualConfig.cornerStyle != "ROUNDED") {
        RoundedCornerShape(effectiveCorner)
    } else {
        shape
    }

    if (!forceOpaqueSettings && !optics.enabled && colors.isNeumorphic) {
        Box(
            modifier = modifier
                .defaultMinSize(minHeight = dimens.buttonHeight)
                .neumorphicDepth(
                    cornerRadius = dimens.cornerRadiusMd,
                    elevation = 4.dp,
                    isDark = colors.isDark,
                    backgroundColor = if (enabled) containerColor else (if (colors.isDark) Color(0xFF232731) else Color(0xFFD5DDE7))
                )
                .clip(effectiveShape)
                .clickable(
                    enabled = enabled,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = Color.White),
                    onClick = onClick
                )
                .padding(horizontal = dimens.spacingMd, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(dimens.iconSizeSm)
                    )
                    Spacer(modifier = Modifier.width(dimens.spacingSm))
                }
                Text(
                    text = text,
                    color = contentColor,
                    fontSize = typo.bodyLg,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else if (!forceOpaqueSettings && optics.enabled) {
        val specularRatio = (optics.specularStrength / 0.85f).coerceIn(0.45f, 1.55f)
        val darkInkOnBright = contentColor.luminance() < 0.35f
        val startAlpha = when {
            !enabled -> 0.24f
            containerColor.alpha < 0.12f -> containerColor.alpha
            darkInkOnBright -> (0.76f + optics.tintAlpha * 0.18f).coerceIn(0.72f, 0.90f)
            else -> (0.44f + optics.tintAlpha * 0.36f).coerceIn(0.36f, 0.74f)
        }
        val endAlpha = when {
            !enabled -> 0.18f
            containerColor.alpha < 0.12f -> containerColor.alpha
            darkInkOnBright -> (startAlpha - 0.10f).coerceAtLeast(0.68f)
            else -> (startAlpha * 0.74f).coerceIn(0.24f, 0.62f)
        }
        val baseTint = if (enabled) containerColor else Color.Gray
        val rimHighlightColor = if (enabled) {
            Color.White.copy(alpha = (0.72f * specularRatio).coerceAtMost(0.95f))
        } else {
            Color.White.copy(alpha = 0.28f)
        }
        val rimTailColor = if (enabled) {
            if (containerColor.alpha > 0.2f) containerColor.copy(alpha = 0.75f) else colors.primaryNeon.copy(alpha = 0.55f)
        } else {
            Color.Gray.copy(alpha = 0.32f)
        }

        Box(
            modifier = modifier
                .defaultMinSize(minHeight = dimens.buttonHeight)
                .clip(effectiveShape)
                .drawWithCache {
                    val strokePx = 1.15.dp.toPx()
                    val innerStrokePx = 0.8.dp.toPx()
                    val radiusPx = effectiveCorner.toPx()
                    val bodyBrush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.00f to baseTint.copy(alpha = startAlpha),
                            0.48f to baseTint.copy(alpha = (startAlpha * 0.92f).coerceIn(0.18f, 0.90f)),
                            1.00f to baseTint.copy(alpha = endAlpha)
                        )
                    )
                    val topSheenBrush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.00f to Color.White.copy(alpha = ((if (darkInkOnBright) 0.42f else 0.26f) * specularRatio).coerceAtMost(0.55f)),
                            0.42f to Color.White.copy(alpha = 0.04f),
                            0.72f to Color.Transparent
                        )
                    )
                    val glowBrush = if (enabled && optics.accentGlowAlpha > 0.01f) {
                        Brush.radialGradient(
                            colors = listOf(
                                baseTint.copy(alpha = (optics.accentGlowAlpha * 0.42f).coerceAtMost(0.22f)),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.25f, size.height * 0.2f),
                            radius = maxOf(size.width, size.height).coerceAtLeast(80f) * 0.8f
                        )
                    } else null
                    val specularBorderBrush = Brush.linearGradient(
                        colorStops = arrayOf(
                            0.00f to rimHighlightColor,
                            0.35f to Color.White.copy(alpha = (0.28f * specularRatio).coerceAtMost(0.55f)),
                            0.78f to rimTailColor,
                            1.00f to rimHighlightColor.copy(alpha = 0.55f)
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )

                    onDrawBehind {
                        val halfStroke = strokePx * 0.5f
                        val inset = strokePx + innerStrokePx * 0.5f
                        drawRect(brush = bodyBrush)
                        if (glowBrush != null) {
                            drawRect(brush = glowBrush)
                        }
                        drawRect(brush = topSheenBrush)
                        if (size.width > inset * 2f && size.height > inset * 2f) {
                            drawRoundRect(
                                color = Color.White.copy(alpha = (0.16f * specularRatio).coerceAtMost(0.32f)),
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - inset * 2f, size.height - inset * 2f),
                                cornerRadius = CornerRadius((radiusPx - inset).coerceAtLeast(1f)),
                                style = Stroke(width = innerStrokePx)
                            )
                        }
                        drawRoundRect(
                            brush = specularBorderBrush,
                            topLeft = Offset(halfStroke, halfStroke),
                            size = Size(
                                (size.width - strokePx).coerceAtLeast(1f),
                                (size.height - strokePx).coerceAtLeast(1f)
                            ),
                            cornerRadius = CornerRadius((radiusPx - halfStroke).coerceAtLeast(1f)),
                            style = Stroke(width = strokePx)
                        )
                    }
                }
                .clickable(
                    enabled = enabled,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = Color.White),
                    onClick = onClick
                )
                .padding(horizontal = dimens.spacingMd, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(dimens.iconSizeSm)
                    )
                    Spacer(modifier = Modifier.width(dimens.spacingSm))
                }
                Text(
                    text = text,
                    color = contentColor,
                    fontSize = typo.bodyLg,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        val solidContainerStart = if (forceOpaqueSettings) {
            containerColor.solidOver(colors.glassCard)
        } else {
            containerColor
        }
        val solidContainerEnd = if (forceOpaqueSettings) {
            containerColor.copy(alpha = (containerColor.alpha * 0.85f).coerceAtLeast(0.75f)).solidOver(colors.glassCard)
        } else {
            containerColor.copy(alpha = 0.8f)
        }
        val solidDisabledStart = if (forceOpaqueSettings) {
            Color.Gray.copy(alpha = 0.4f).solidOver(colors.glassCard)
        } else {
            Color.Gray.copy(alpha = 0.4f)
        }
        val solidDisabledEnd = if (forceOpaqueSettings) {
            Color.Gray.copy(alpha = 0.3f).solidOver(colors.glassCard)
        } else {
            Color.Gray.copy(alpha = 0.3f)
        }
        Box(
            modifier = modifier
                .defaultMinSize(minHeight = dimens.buttonHeight)
                .clip(effectiveShape)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = if (enabled) {
                            listOf(solidContainerStart, solidContainerEnd)
                        } else {
                            listOf(solidDisabledStart, solidDisabledEnd)
                        }
                    ),
                    shape = effectiveShape
                )
                .clickable(
                    enabled = enabled,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = Color.White),
                    onClick = onClick
                )
                .padding(horizontal = dimens.spacingMd, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(dimens.iconSizeSm)
                    )
                    Spacer(modifier = Modifier.width(dimens.spacingSm))
                }
                Text(
                    text = text,
                    color = contentColor,
                    fontSize = typo.bodyLg,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun QuickActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    brush: Brush,
    borderColor: Color = Color(0x33FFFFFF),
    contentColor: Color = Color.White
) {
    val colors = LiquidGlassTheme.colors
    val dimens = LocalAdaptiveDimens.current
    val typo = LocalAdaptiveTypography.current
    val optics = LocalAppearanceVisualConfig.current.liquidGlassOptics

    if (!optics.enabled && colors.isNeumorphic) {
        Box(
            modifier = modifier
                .defaultMinSize(minHeight = dimens.buttonHeight)
                .neumorphicDepth(
                    cornerRadius = dimens.cornerRadiusMd,
                    elevation = 3.dp,
                    isDark = colors.isDark
                )
                .clip(RoundedCornerShape(dimens.cornerRadiusMd))
                .background(brush)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = Color.White),
                    onClick = onClick
                )
                .padding(horizontal = dimens.spacingSm, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(dimens.iconSizeSm)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = text,
                    color = contentColor,
                    fontSize = typo.bodyXs,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    } else if (optics.enabled) {
        val qaCorner = dimens.cornerRadiusMd
        val qaShape = RoundedCornerShape(qaCorner)
        val specularRatio = (optics.specularStrength / 0.85f).coerceIn(0.45f, 1.55f)
        Box(
            modifier = modifier
                .defaultMinSize(minHeight = dimens.buttonHeight)
                .clip(qaShape)
                .drawWithCache {
                    val strokePx = 1.05.dp.toPx()
                    val innerStrokePx = 0.75.dp.toPx()
                    val radiusPx = qaCorner.toPx()
                    val topSheenBrush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.00f to Color.White.copy(alpha = ((if (colors.isDark) 0.20f else 0.38f) * specularRatio).coerceAtMost(0.48f)),
                            0.38f to Color.White.copy(alpha = 0.04f),
                            0.75f to Color.Transparent
                        )
                    )
                    val rimBrush = Brush.linearGradient(
                        colorStops = arrayOf(
                            0.00f to Color.White.copy(alpha = (0.68f * specularRatio).coerceAtMost(0.92f)),
                            0.38f to borderColor.copy(alpha = 0.65f),
                            0.85f to borderColor.copy(alpha = 0.85f),
                            1.00f to Color.White.copy(alpha = 0.45f)
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )
                    onDrawBehind {
                        val halfStroke = strokePx * 0.5f
                        val inset = strokePx + innerStrokePx * 0.5f
                        drawRect(brush = brush, alpha = 0.80f)
                        drawRect(brush = topSheenBrush)
                        if (size.width > inset * 2f && size.height > inset * 2f) {
                            drawRoundRect(
                                color = Color.White.copy(alpha = (0.14f * specularRatio).coerceAtMost(0.28f)),
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - inset * 2f, size.height - inset * 2f),
                                cornerRadius = CornerRadius((radiusPx - inset).coerceAtLeast(1f)),
                                style = Stroke(width = innerStrokePx)
                            )
                        }
                        drawRoundRect(
                            brush = rimBrush,
                            topLeft = Offset(halfStroke, halfStroke),
                            size = Size(
                                (size.width - strokePx).coerceAtLeast(1f),
                                (size.height - strokePx).coerceAtLeast(1f)
                            ),
                            cornerRadius = CornerRadius((radiusPx - halfStroke).coerceAtLeast(1f)),
                            style = Stroke(width = strokePx)
                        )
                    }
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = Color.White),
                    onClick = onClick
                )
                .padding(horizontal = dimens.spacingSm, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(dimens.iconSizeXs + 2.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = text,
                    color = contentColor,
                    fontSize = typo.bodyXs,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    } else {
        Box(
            modifier = modifier
                .defaultMinSize(minHeight = dimens.buttonHeight)
                .clip(RoundedCornerShape(dimens.cornerRadiusMd))
                .border(BorderStroke(1.dp, borderColor), RoundedCornerShape(dimens.cornerRadiusMd))
                .background(brush, RoundedCornerShape(dimens.cornerRadiusMd))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = Color.White),
                    onClick = onClick
                )
                .padding(horizontal = dimens.spacingSm, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(dimens.iconSizeXs + 2.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = text,
                    color = contentColor,
                    fontSize = typo.bodyXs,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun GlassPill(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val colors = LiquidGlassTheme.colors
    val dimens = LocalAdaptiveDimens.current
    val typo = LocalAdaptiveTypography.current
    val forceOpaqueSettings = LocalForceOpaqueSettings.current
    val optics = LocalAppearanceVisualConfig.current.liquidGlassOptics
    val bg = if (isSelected) {
        val raw = colors.primaryNeon.copy(alpha = if (!forceOpaqueSettings && optics.enabled) 0.28f else 0.25f)
        if (forceOpaqueSettings) raw.solidOver(colors.glassCard) else raw
    } else {
        if (forceOpaqueSettings) colors.glassSurface.solidOver(colors.glassCard) else colors.glassSurface
    }
    val txtCol = if (isSelected) colors.primaryNeon else colors.textSecondary
    val pillShape = RoundedCornerShape(dimens.cornerRadiusXl)
    val specularRatio = (optics.specularStrength / 0.85f).coerceIn(0.45f, 1.55f)
    val borderBrush = if (!forceOpaqueSettings && optics.enabled) {
        Brush.linearGradient(
            colors = if (isSelected) {
                listOf(
                    Color.White.copy(alpha = (0.68f * specularRatio).coerceAtMost(0.92f)),
                    colors.primaryNeon.copy(alpha = 0.78f),
                    colors.secondaryNeon.copy(alpha = 0.58f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = ((if (colors.isDark) 0.42f else 0.78f) * specularRatio).coerceAtMost(0.88f)),
                    colors.glassBorderSubtle,
                    colors.glassBorder.copy(alpha = 0.48f)
                )
            }
        )
    } else {
        val borderCol = if (isSelected) colors.primaryNeon else colors.glassBorderSubtle
        val resolvedBorder = if (forceOpaqueSettings) borderCol.solidOver(bg) else borderCol
        Brush.linearGradient(colors = listOf(resolvedBorder, resolvedBorder))
    }
    val bgBrush = if (!forceOpaqueSettings && optics.enabled) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (colors.isDark) 0.12f else 0.40f),
                bg
            )
        )
    } else {
        Brush.verticalGradient(colors = listOf(bg, bg))
    }

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 38.dp)
            .clip(pillShape)
            .border(BorderStroke(1.dp, borderBrush), pillShape)
            .background(bgBrush)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = colors.primaryNeon),
                onClick = onClick
            )
            .padding(horizontal = dimens.spacingMd + 2.dp, vertical = dimens.spacingSm),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = txtCol,
                    modifier = Modifier.size(dimens.iconSizeSm)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                color = txtCol,
                fontSize = typo.body,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Simple minimalist WhatsApp-inspired speech bubble with handset silhouette.
 */
@Composable
fun WhatsAppLogoIcon(
    modifier: Modifier = Modifier,
    tint: Color = LiquidGlassTheme.colors.successColor
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = (minOf(w, h) * 0.11f).coerceAtLeast(1.6f)
        val radius = minOf(w, h) * 0.40f
        val cx = w * 0.52f
        val cy = h * 0.48f

        // Speech bubble ring with subtle opening toward bottom-left tail
        drawArc(
            color = tint,
            startAngle = 148f,
            sweepAngle = 326f,
            useCenter = false,
            topLeft = Offset(cx - radius, cy - radius),
            size = Size(radius * 2f, radius * 2f),
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Bottom-left speech tail
        val tailPath = Path().apply {
            moveTo(cx - radius * 0.85f, cy + radius * 0.53f)
            lineTo(w * 0.10f, h * 0.88f)
            lineTo(cx - radius * 0.45f, cy + radius * 0.89f)
        }
        drawPath(
            path = tailPath,
            color = tint,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Minimalist phone handset curve inside the bubble
        val phonePath = Path().apply {
            moveTo(cx - radius * 0.34f, cy - radius * 0.36f)
            cubicTo(
                cx - radius * 0.42f, cy + radius * 0.04f,
                cx - radius * 0.06f, cy + radius * 0.40f,
                cx + radius * 0.36f, cy + radius * 0.34f
            )
        }
        drawPath(
            path = phonePath,
            color = tint,
            style = Stroke(width = stroke * 1.15f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
