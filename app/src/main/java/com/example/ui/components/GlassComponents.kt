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
import com.example.ui.theme.LocalReduceMotionEnabled
import com.example.ui.theme.NeuDarkHighlight
import com.example.ui.theme.ThemeSurfaceEffect
import com.example.ui.theme.breathingGlow
import com.example.ui.theme.neumorphicDepth
import com.example.ui.theme.resolveCornerRadiusOverride

@Composable
fun GlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LiquidGlassTheme.colors
    val visualConfig = LocalAppearanceVisualConfig.current
    val reduceMotion = LocalReduceMotionEnabled.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val amoledFactor = if (visualConfig.amoledBlackEnabled && colors.isDark) 0.45f else 1f

    when {
        colors.isNeumorphic -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(colors.bgStart),
                content = content
            )
        }
        colors.surfaceEffect == ThemeSurfaceEffect.MINIMAL_FLAT -> {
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
        colors.surfaceEffect == ThemeSurfaceEffect.BRUTALIST_LUXURY -> {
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
                                    colors.primaryNeon.copy(alpha = (if (colors.isDark) (if (isHolo) 0.25f else 0.20f) else 0.14f) * amoledFactor),
                                    colors.primaryNeon.copy(alpha = (if (colors.isDark) 0.08f else 0.05f) * amoledFactor),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * (if (isRtl) 0.82f else 0.18f), size.height * 0.16f),
                                radius = orb1Radius
                            )
                        )

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    colors.secondaryNeon.copy(alpha = (if (colors.isDark) (if (isHolo) 0.22f else 0.16f) else 0.11f) * amoledFactor),
                                    colors.secondaryNeon.copy(alpha = (if (colors.isDark) 0.06f else 0.03f) * amoledFactor),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * (if (isRtl) 0.16f else 0.84f), size.height * 0.42f),
                                radius = orb2Radius
                            )
                        )

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    colors.successColor.copy(alpha = if (colors.isDark) 0.14f else 0.08f),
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
                                        colors.primaryNeon.copy(alpha = if (colors.isDark) 0.10f else 0.05f),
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
    val isLux = com.example.ui.theme.LocalLuxDesignEnabled.current
    val effectiveBreathingGlow = breathingGlow && (!isLux || isHero)
    val effectiveBorderWidth = if (isLux && !isHero && borderWidth == 1.dp) 0.75.dp else borderWidth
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
        enabled = effectiveBreathingGlow,
        cornerRadius = effectiveCornerRadius,
        minAlpha = if (colors.isDark) 0.05f else 0.03f,
        maxAlpha = if (colors.isDark) 0.18f else 0.10f,
        minScale = 0.99f,
        maxScale = 1.03f
    )

    if (colors.isNeumorphic) {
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
                            width = effectiveBorderWidth,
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
    } else if (colors.surfaceEffect == ThemeSurfaceEffect.BRUTALIST_LUXURY) {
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
        val optics = visualConfig.liquidGlassOptics
        val useLiquidOptics = optics.enabled ||
            colors.surfaceEffect == ThemeSurfaceEffect.AURORA_GLASS ||
            colors.surfaceEffect == ThemeSurfaceEffect.HOLOGRAPHIC_PRISM
        Box(
            modifier = modifier
                .then(glowModifier)
                .clip(effectiveShape)
                .then(
                    if (useLiquidOptics && effectiveShape is RoundedCornerShape) {
                        Modifier.drawWithCache {
                            val strokePx = effectiveBorderWidth.toPx().coerceAtLeast(1f)
                            val innerStrokePx = (strokePx * 0.72f).coerceAtLeast(0.75f)
                            val rPx = effectiveCornerRadius.toPx()
                            val labSpecularRatio = if (optics.enabled) {
                                (optics.specularStrength / 0.85f).coerceIn(0.35f, 1.65f)
                            } else {
                                1f
                            }
                            val labGlowAlpha = if (optics.enabled) optics.accentGlowAlpha else 0f
                            val specularBoost = (if (colors.isDark) 1f else 0.65f) * labSpecularRatio

                            val depthBodyBrush = Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.00f to backgroundColor.copy(alpha = (backgroundColor.alpha * 0.94f).coerceIn(0.05f, 0.95f)),
                                    0.42f to backgroundColor,
                                    1.00f to backgroundColor.copy(alpha = (backgroundColor.alpha * 1.12f).coerceIn(0.08f, 0.96f))
                                )
                            )
                            val topCausticAlpha = if (colors.isDark) {
                                (0.11f * labSpecularRatio).coerceAtMost(0.24f)
                            } else {
                                (0.34f * labSpecularRatio).coerceAtMost(0.48f)
                            }
                            val topCausticBrush = Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.00f to Color.White.copy(alpha = topCausticAlpha),
                                    0.22f to Color.White.copy(alpha = if (colors.isDark) 0.03f * labSpecularRatio else 0.10f),
                                    0.50f to Color.Transparent
                                )
                            )
                            val accentCatchBrush = if (labGlowAlpha > 0.01f) {
                                Brush.radialGradient(
                                    colors = listOf(
                                        colors.primaryNeon.copy(alpha = (labGlowAlpha * 0.36f).coerceAtMost(0.20f)),
                                        colors.secondaryNeon.copy(alpha = (labGlowAlpha * 0.16f).coerceAtMost(0.10f)),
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
                                    0.00f to Color.White.copy(alpha = (0.48f * specularBoost).coerceAtMost(0.92f)),
                                    0.20f to borderColor.copy(alpha = (0.78f * labSpecularRatio).coerceAtMost(0.95f)),
                                    0.52f to borderColor.copy(alpha = if (optics.enabled) 0.24f else 0.18f),
                                    0.80f to (if (colors.surfaceEffect == ThemeSurfaceEffect.HOLOGRAPHIC_PRISM || optics.enabled) colors.secondaryNeon else borderColor)
                                        .copy(alpha = if (optics.enabled) 0.42f else 0.34f),
                                    1.00f to borderColor.copy(alpha = 0.56f)
                                ),
                                start = Offset.Zero,
                                end = Offset(size.width, size.height)
                            )
                            val innerBevelBrush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = ((if (colors.isDark) 0.16f else 0.42f) * labSpecularRatio).coerceAtMost(0.55f)),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = if (colors.isDark) 0.18f else 0.04f)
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
                                    width = effectiveBorderWidth,
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            borderColor,
                                            borderColor.copy(alpha = 0.25f),
                                            if (colors.surfaceEffect == ThemeSurfaceEffect.HOLOGRAPHIC_PRISM) {
                                                colors.secondaryNeon.copy(alpha = 0.45f)
                                            } else {
                                                Color.Transparent
                                            },
                                            borderColor.copy(alpha = 0.45f)
                                        )
                                    )
                                ),
                                shape = effectiveShape
                            )
                            .background(backgroundColor, effectiveShape)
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
    contentColor: Color = if (containerColor.luminance() > 0.42f) Color(0xFF0A1220) else Color.White,
    shape: Shape = RoundedCornerShape(16.dp),
    enabled: Boolean = true
) {
    val colors = LiquidGlassTheme.colors
    val dimens = LocalAdaptiveDimens.current
    val typo = LocalAdaptiveTypography.current
    val visualConfig = LocalAppearanceVisualConfig.current
    val effectiveShape: Shape = if (shape is RoundedCornerShape && visualConfig.cornerStyle != "ROUNDED") {
        RoundedCornerShape(resolveCornerRadiusOverride(16.dp, visualConfig.cornerStyle))
    } else {
        shape
    }

    if (colors.isNeumorphic) {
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
    } else {
        Box(
            modifier = modifier
                .defaultMinSize(minHeight = dimens.buttonHeight)
                .clip(effectiveShape)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = if (enabled) {
                            listOf(containerColor, containerColor.copy(alpha = 0.8f))
                        } else {
                            listOf(Color.Gray.copy(alpha = 0.4f), Color.Gray.copy(alpha = 0.3f))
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

    if (colors.isNeumorphic) {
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
    val bg = if (isSelected) colors.primaryNeon.copy(alpha = 0.25f) else colors.glassSurface
    val borderCol = if (isSelected) colors.primaryNeon else colors.glassBorderSubtle
    val txtCol = if (isSelected) colors.primaryNeon else colors.textSecondary

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 38.dp)
            .clip(RoundedCornerShape(dimens.cornerRadiusXl))
            .border(BorderStroke(1.dp, borderCol), RoundedCornerShape(dimens.cornerRadiusXl))
            .background(bg)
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
