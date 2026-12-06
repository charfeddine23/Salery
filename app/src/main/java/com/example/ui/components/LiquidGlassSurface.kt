package com.example.ui.components

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/**
 * AGSL shader simulating physical Liquid Glass edge refraction, subtle chromatic dispersion,
 * and directional Fresnel caustic light catch on Android 13+ (API 33+).
 *
 * Expects hardware-blurred backdrop pixels in [contents].
 */
private const val LIQUID_GLASS_REFRACTION_AGSL = """
    uniform shader contents;
    uniform float2 uSize;
    uniform float uCornerRadius;
    uniform float uEdgeFalloff;
    uniform float uLensZoom;
    uniform float uRefraction;
    uniform float uRefractionCurve;
    uniform float uDispersion;
    uniform float uSpecular;

    float sdRoundedBox(float2 p, float2 b, float r) {
        float2 q = abs(p) - b + r;
        return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;
    }

    half4 main(float2 fragCoord) {
        if (uSize.x < 4.0 || uSize.y < 4.0) {
            return contents.eval(fragCoord);
        }

        float2 center = uSize * 0.5;
        float2 halfSize = max(center, float2(1.0));
        float minHalf = min(halfSize.x, halfSize.y);
        float r = clamp(uCornerRadius, 1.0, minHalf);
        float2 p = fragCoord - center;

        // Smooth rounded-rectangle SDF and normalized edge proximity mask driven by uEdgeFalloff
        float dist = sdRoundedBox(p, halfSize, r);
        float edgeDist = max(-dist, 0.0);
        float rimWidth = max(minHalf * clamp(uEdgeFalloff, 0.05, 0.90), 6.0);
        float edgeFactor = 1.0 - smoothstep(0.0, rimWidth, edgeDist);

        // Exponential refraction curve concentrates bending along the bevel while keeping center text sharp
        float safeCurve = clamp(uRefractionCurve, 1.0, 4.0);
        float curvedEdge = (edgeFactor > 0.0001) ? pow(edgeFactor, safeCurve) : 0.0;

        // Analytical rounded-box outward normal (zero branching dead-zones at centerlines)
        float2 q = abs(p) - (halfSize - r);
        float2 signs = float2(p.x >= 0.0 ? 1.0 : -1.0, p.y >= 0.0 ? 1.0 : -1.0);
        float2 gradDir = (max(q.x, q.y) > 0.0)
            ? normalize(max(q, float2(0.0)) + float2(0.0001)) * signs
            : ((q.x > q.y) ? float2(signs.x, 0.0) : float2(0.0, signs.y));

        // Subtle center lens magnification + meniscus edge bending + prismatic RGB dispersion along the normal
        float2 minBound = float2(0.5);
        float2 maxBound = max(uSize - float2(0.5), minBound);

        float safeZoom = clamp(uLensZoom, 0.85, 1.25);
        float2 zoomedCoord = center + p / safeZoom;

        float safeRefraction = min(uRefraction, minHalf * 0.65);
        float bend = curvedEdge * safeRefraction;
        float2 refracted = zoomedCoord - gradDir * bend;

        float maxDispPx = clamp(rimWidth * 0.55, 10.0, 28.0);
        float disp = curvedEdge * clamp(uDispersion, 0.0, 0.5) * maxDispPx;

        half4 colR = contents.eval(clamp(refracted + gradDir * disp, minBound, maxBound));
        half4 colG = contents.eval(clamp(refracted, minBound, maxBound));
        half4 colB = contents.eval(clamp(refracted - gradDir * disp, minBound, maxBound));

        // Preserve premultiplied alpha invariant (0 <= rgb <= a) across mixed dispersion taps
        half rOut = (colR.a > 0.001) ? (colR.r / colR.a) * colG.a : 0.0;
        half bOut = (colB.a > 0.001) ? (colB.b / colB.a) * colG.a : 0.0;
        half4 result = half4(rOut, colG.g, bOut, colG.a);

        // Subtle top-leading directional caustic light catch inside the glass bevel
        float causticMask = mix(edgeFactor, curvedEdge, 0.45);
        float lightDot = dot(normalize(gradDir + float2(0.0001)), normalize(float2(-0.70, -0.71)));
        float caustic = causticMask * max(lightDot, 0.0) * 0.13 * uSpecular;
        float coolBounce = causticMask * max(-lightDot, 0.0) * 0.045 * uSpecular;
        result.rgb = clamp(
            result.rgb + half3(caustic + coolBounce * 0.4, caustic + coolBounce * 0.7, caustic + coolBounce) * colG.a,
            half3(0.0),
            half3(colG.a)
        );

        return result;
    }
"""

/**
 * Shared state holding a hardware [GraphicsLayer] capture of backdrop content so any
 * [LiquidGlassSurface] overlaid above it can perform real-time backdrop blur & refraction
 * at 60-90 FPS without triggering recomposition during scroll.
 */
@Stable
class LiquidGlassBackdropState internal constructor(
    val layer: GraphicsLayer,
    internal val originInRoot: MutableState<Offset>,
    internal val revision: MutableIntState
) {
    /** Call when animated or dynamic backdrop content changes outside nested scroll. */
    fun invalidateBackdrop() {
        revision.intValue++
    }
}

@Composable
fun rememberLiquidGlassBackdropState(): LiquidGlassBackdropState {
    val layer = rememberGraphicsLayer()
    val origin = remember { mutableStateOf(Offset.Zero) }
    val revision = remember { mutableIntStateOf(0) }
    return remember(layer) {
        LiquidGlassBackdropState(
            layer = layer,
            originInRoot = origin,
            revision = revision
        )
    }
}

val LocalLiquidGlassBackdrop = compositionLocalOf<LiquidGlassBackdropState?> { null }

/**
 * Hosts a [backdrop] layer (such as wallpapers, gradients, or scrolling lists) and renders
 * [overlay] above it with [LocalLiquidGlassBackdrop] provided automatically.
 *
 * Separating [backdrop] from [overlay] prevents self-sampling recursion and keeps draw invalidations
 * localized to the GPU layer pass.
 */
@Composable
fun LiquidGlassBackdropHost(
    modifier: Modifier = Modifier,
    state: LiquidGlassBackdropState = rememberLiquidGlassBackdropState(),
    backdrop: @Composable BoxScope.() -> Unit,
    overlay: @Composable BoxScope.() -> Unit
) {
    val scrollTracker = remember(state) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (consumed.x != 0f || consumed.y != 0f) {
                    state.invalidateBackdrop()
                }
                return Offset.Zero
            }
        }
    }

    val powerSaving = com.example.ui.theme.LocalPowerSavingMode.current
    if (powerSaving) {
        Box(modifier = modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxSize(), content = backdrop)
            CompositionLocalProvider(LocalLiquidGlassBackdrop provides null) {
                Box(modifier = Modifier.fillMaxSize(), content = overlay)
            }
        }
        return
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                state.originInRoot.value = coords.positionInRoot()
            }
            .nestedScroll(scrollTracker)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    // Track scroll/dynamic revision in Draw phase only (zero recomposition)
                    state.revision.intValue
                    state.layer.record {
                        this@drawWithContent.drawContent()
                    }
                    drawLayer(state.layer)
                },
            content = backdrop
        )

        CompositionLocalProvider(LocalLiquidGlassBackdrop provides state) {
            Box(
                modifier = Modifier.fillMaxSize(),
                content = overlay
            )
        }
    }
}

/**
 * Styling preset / tuning bundle for [LiquidGlassSurface].
 */
@Immutable
data class LiquidGlassStyle(
    val cornerRadius: Dp = 24.dp,
    val blurRadius: Dp = 22.dp,
    val tintColor: Color = Color(0xFF0C1426),
    val tintAlpha: Float = 0.42f,
    val specularStrength: Float = 0.80f,
    val refractionStrength: Float = 14f,
    val edgeFalloff: Float = 0.28f,
    val lensZoom: Float = 1.04f,
    val refractionCurve: Float = 2.2f,
    val chromaticDispersion: Float = 0.08f,
    val accentGlowColor: Color = Color(0xFF38BDF8),
    val accentGlowAlpha: Float = 0.22f,
    val borderWidth: Dp = 1.dp
)

@Stable
private class CachedRenderEffectHolder {
    var shader: RuntimeShader? = null
    var shaderInitAttempted: Boolean = false
    var lastWidth: Float = -1f
    var lastHeight: Float = -1f
    var lastBlurPx: Float = -1f
    var lastCornerPx: Float = -1f
    var lastEdgeFalloff: Float = -1f
    var lastLensZoom: Float = -1f
    var lastRefraction: Float = -1f
    var lastRefractionCurve: Float = -1f
    var lastDispersion: Float = -1f
    var lastSpecular: Float = -1f
    var lastEnableShader: Boolean = true
    var cachedEffect: RenderEffect? = null

    fun resolve(
        widthPx: Float,
        heightPx: Float,
        blurPx: Float,
        cornerPx: Float,
        edgeFalloff: Float,
        lensZoom: Float,
        refractionPx: Float,
        refractionCurve: Float,
        dispersion: Float,
        specular: Float,
        enableShader: Boolean
    ): RenderEffect? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || widthPx < 4f || heightPx < 4f) {
            return null
        }

        val unchanged = abs(lastWidth - widthPx) < 0.5f &&
            abs(lastHeight - heightPx) < 0.5f &&
            abs(lastBlurPx - blurPx) < 0.25f &&
            abs(lastCornerPx - cornerPx) < 0.25f &&
            abs(lastEdgeFalloff - edgeFalloff) < 0.002f &&
            abs(lastLensZoom - lensZoom) < 0.002f &&
            abs(lastRefraction - refractionPx) < 0.25f &&
            abs(lastRefractionCurve - refractionCurve) < 0.01f &&
            abs(lastDispersion - dispersion) < 0.002f &&
            abs(lastSpecular - specular) < 0.02f &&
            lastEnableShader == enableShader

        if (unchanged && cachedEffect != null) {
            return cachedEffect
        }

        lastWidth = widthPx
        lastHeight = heightPx
        lastBlurPx = blurPx
        lastCornerPx = cornerPx
        lastEdgeFalloff = edgeFalloff
        lastLensZoom = lensZoom
        lastRefraction = refractionPx
        lastRefractionCurve = refractionCurve
        lastDispersion = dispersion
        lastSpecular = specular
        lastEnableShader = enableShader

        val blurEffect: AndroidRenderEffect? = if (blurPx > 0.5f) {
            createApi31BlurEffect(blurPx)
        } else {
            null
        }

        val finalNativeEffect: AndroidRenderEffect? = if (
            enableShader && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        ) {
            resolveApi33LiquidGlassEffect(
                widthPx = widthPx,
                heightPx = heightPx,
                cornerPx = cornerPx,
                edgeFalloff = edgeFalloff,
                lensZoom = lensZoom,
                refractionPx = refractionPx,
                refractionCurve = refractionCurve,
                dispersion = dispersion,
                specular = specular,
                blurEffect = blurEffect
            )
        } else {
            blurEffect
        }

        cachedEffect = finalNativeEffect?.asComposeRenderEffect()
        return cachedEffect
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private fun createApi31BlurEffect(blurPx: Float): AndroidRenderEffect {
        return AndroidRenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP)
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun resolveApi33LiquidGlassEffect(
        widthPx: Float,
        heightPx: Float,
        cornerPx: Float,
        edgeFalloff: Float,
        lensZoom: Float,
        refractionPx: Float,
        refractionCurve: Float,
        dispersion: Float,
        specular: Float,
        blurEffect: AndroidRenderEffect?
    ): AndroidRenderEffect? {
        if (!shaderInitAttempted) {
            shaderInitAttempted = true
            shader = runCatching { RuntimeShader(LIQUID_GLASS_REFRACTION_AGSL) }.getOrNull()
        }
        val activeShader = shader ?: return blurEffect

        activeShader.setFloatUniform("uSize", widthPx, heightPx)
        activeShader.setFloatUniform("uCornerRadius", cornerPx)
        activeShader.setFloatUniform("uEdgeFalloff", edgeFalloff)
        activeShader.setFloatUniform("uLensZoom", lensZoom)
        activeShader.setFloatUniform("uRefraction", refractionPx)
        activeShader.setFloatUniform("uRefractionCurve", refractionCurve)
        activeShader.setFloatUniform("uDispersion", dispersion)
        activeShader.setFloatUniform("uSpecular", specular)

        val shaderEffect = AndroidRenderEffect.createRuntimeShaderEffect(activeShader, "contents")
        return if (blurEffect != null) {
            AndroidRenderEffect.createChainEffect(shaderEffect, blurEffect)
        } else {
            shaderEffect
        }
    }
}

/**
 * Multi-layer Apple-inspired Liquid Glass surface for Jetpack Compose (Dark Mode optimized).
 *
 * Combines:
 * 1. Soft outer ambient glow + elevation shadow (cached in [drawWithCache]).
 * 2. Real-time hardware backdrop blur ([RenderEffect] API 31+) + AGSL lens refraction & chromatic
 *    edge dispersion ([RuntimeShader] API 33+) when [backdropState] is provided, with clean fallback
 *    on API < 33 and API < 31.
 * 3. Refractive multi-stop tinted scrim & internal depth caustics.
 * 4. Directional 45-degree specular rim highlight + subtle inner bevel highlight.
 * 5. Sharp foreground [content] rendered cleanly above optical layers.
 *
 * @param cornerRadius Outer and inner optical rounding radius.
 * @param blurRadius Hardware backdrop blur radius (clamped safely; no-op fallback on API < 31).
 * @param tintColor Primary dark glass absorption tint color.
 * @param tintAlpha Base scrim opacity (`0.25f..0.60f` ideal for dark glass over colorful media).
 * @param specularStrength Intensity of directional rim catchlights and inner top meniscus (`0f..1.5f`).
 * @param refractionStrength Edge lens displacement in dp-equivalent pixels (`0f..28f`) on Android 13+.
 * @param edgeFalloff Fraction (`0.10f..0.60f`) controlling the curved refraction zone width from the rounded perimeter.
 * @param lensZoom Optical center magnification (`0.90f..1.15f`) simulating thick curved glass depth.
 * @param refractionCurve Exponential curve (`1.0f..4.0f`) concentrating distortion smoothly along edges.
 * @param chromaticDispersion RGB edge dispersion ratio (`0f..0.30f`) along refracted edges on Android 13+.
 * @param accentGlowColor Optional subtle colored rim/ambient glow color; [Color.Unspecified] disables hue glow.
 * @param accentGlowAlpha Opacity multiplier for the subtle accent glow (`0f..0.5f`).
 * @param borderWidth Primary specular rim stroke thickness.
 * @param backdropState Optional live [LiquidGlassBackdropState] from [LocalLiquidGlassBackdrop].
 * @param enableRuntimeShader Toggle AGSL shader (automatically falls back when unsupported).
 * @param onClick Optional click handler with material ripple clipped cleanly to [cornerRadius].
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    blurRadius: Dp = 22.dp,
    tintColor: Color = Color(0xFF0C1426),
    tintAlpha: Float = 0.42f,
    specularStrength: Float = 0.80f,
    refractionStrength: Float = 14f,
    edgeFalloff: Float = 0.28f,
    lensZoom: Float = 1.04f,
    refractionCurve: Float = 2.2f,
    chromaticDispersion: Float = 0.08f,
    accentGlowColor: Color = Color(0xFF38BDF8),
    accentGlowAlpha: Float = 0.22f,
    borderWidth: Dp = 1.dp,
    backdropState: LiquidGlassBackdropState? = LocalLiquidGlassBackdrop.current,
    enableRuntimeShader: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val powerSaving = com.example.ui.theme.LocalPowerSavingMode.current
    val activeBackdropState = if (powerSaving) null else backdropState
    val activeShaderEnabled = enableRuntimeShader && !powerSaving
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val surfaceOriginInRoot = remember { mutableStateOf(Offset.Zero) }
    val effectHolder = remember { CachedRenderEffectHolder() }

    val safeTintAlpha = tintAlpha.coerceIn(0.08f, 0.92f)
    val safeSpecular = specularStrength.coerceIn(0f, 1.5f)
    val safeEdgeFalloff = edgeFalloff.coerceIn(0.10f, 0.60f)
    val safeLensZoom = lensZoom.coerceIn(0.90f, 1.15f)
    val safeRefractionCurve = refractionCurve.coerceIn(1.0f, 4.0f)
    val safeDispersion = chromaticDispersion.coerceIn(0f, 0.30f)
    val safeGlowAlpha = accentGlowAlpha.coerceIn(0f, 0.55f)
    val hasAccentGlow = accentGlowColor != Color.Unspecified && safeGlowAlpha > 0.005f
    val isDarkTint = tintColor.luminance() < 0.45f

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(color = if (hasAccentGlow) accentGlowColor else Color.White),
            onClick = onClick
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .onGloballyPositioned { coords ->
                val pos = coords.positionInRoot()
                if (abs(surfaceOriginInRoot.value.x - pos.x) > 0.25f ||
                    abs(surfaceOriginInRoot.value.y - pos.y) > 0.25f
                ) {
                    surfaceOriginInRoot.value = pos
                }
            }
            // Layer 1: Cached ambient drop-shadow + optional directional accent glow outside the glass
            .drawWithCache {
                val radiusPx = cornerRadius.toPx()
                val shadowExpand = 10.dp.toPx()
                val shadowBrush = Brush.radialGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = if (isDarkTint) 0.36f else 0.16f),
                        Color.Black.copy(alpha = if (isDarkTint) 0.14f else 0.05f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.56f),
                    radius = (maxOf(size.width, size.height) * 0.68f).coerceAtLeast(1f)
                )
                val accentBrush = if (hasAccentGlow) {
                    Brush.radialGradient(
                        colors = listOf(
                            accentGlowColor.copy(alpha = safeGlowAlpha * 0.45f),
                            accentGlowColor.copy(alpha = safeGlowAlpha * 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.22f, size.height * 0.18f),
                        radius = (maxOf(size.width, size.height) * 0.72f).coerceAtLeast(1f)
                    )
                } else {
                    null
                }
                onDrawBehind {
                    drawRoundRect(
                        brush = shadowBrush,
                        topLeft = Offset(-shadowExpand * 0.35f, -shadowExpand * 0.15f),
                        size = Size(size.width + shadowExpand * 0.7f, size.height + shadowExpand * 0.9f),
                        cornerRadius = CornerRadius(radiusPx + shadowExpand * 0.4f)
                    )
                    if (accentBrush != null) {
                        drawRoundRect(
                            brush = accentBrush,
                            topLeft = Offset(-shadowExpand * 0.4f, -shadowExpand * 0.4f),
                            size = Size(size.width + shadowExpand * 0.8f, size.height + shadowExpand * 0.8f),
                            cornerRadius = CornerRadius(radiusPx + shadowExpand * 0.4f)
                        )
                    }
                }
            }
            .clip(shape)
            .then(clickModifier)
    ) {
        // Layer 2: Hardware Backdrop Blur + Android 13+ AGSL Refraction (or graceful fallback)
        if (activeBackdropState != null) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        clip = true
                        compositingStrategy = CompositingStrategy.Offscreen
                        renderEffect = effectHolder.resolve(
                            widthPx = size.width,
                            heightPx = size.height,
                            blurPx = blurRadius.toPx(),
                            cornerPx = cornerRadius.toPx(),
                            edgeFalloff = safeEdgeFalloff,
                            lensZoom = safeLensZoom,
                            refractionPx = refractionStrength.dp.toPx(),
                            refractionCurve = safeRefractionCurve,
                            dispersion = safeDispersion,
                            specular = safeSpecular,
                            enableShader = activeShaderEnabled
                        )
                    }
            ) {
                // Read Snapshot offsets & scroll revision inside Draw phase only
                activeBackdropState.revision.intValue
                val layer = activeBackdropState.layer
                if (layer.size.width > 0 && layer.size.height > 0) {
                    val hostOrigin = activeBackdropState.originInRoot.value
                    val myOrigin = surfaceOriginInRoot.value
                    val dx = myOrigin.x - hostOrigin.x
                    val dy = myOrigin.y - hostOrigin.y
                    translate(left = -dx, top = -dy) {
                        drawLayer(layer)
                    }
                }
            }
        }

        // Layer 3 & 4: Cached Refractive Tinted Scrim, Internal Depth & Directional Specular Rim
        Box(
            modifier = Modifier
                .matchParentSize()
                .drawWithCache {
                    val radiusPx = cornerRadius.toPx()
                    val strokePx = borderWidth.toPx().coerceAtLeast(1f)
                    val innerStrokePx = (strokePx * 0.72f).coerceAtLeast(0.8f)

                    // On API < 31 without hardware RenderEffect blur (or Power Saving), boost scrim cleanly for readability
                    val effectiveTintAlpha = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || activeBackdropState == null) {
                        (safeTintAlpha + 0.24f).coerceAtMost(0.86f)
                    } else {
                        safeTintAlpha
                    }

                    // Multi-stop translucent depth wash (top meniscus -> clear core -> deep bottom)
                    val bodyScrimBrush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.00f to tintColor.copy(alpha = (effectiveTintAlpha * 0.86f).coerceIn(0.05f, 0.92f)),
                            0.35f to tintColor.copy(alpha = (effectiveTintAlpha * 0.74f).coerceIn(0.05f, 0.90f)),
                            0.75f to tintColor.copy(alpha = (effectiveTintAlpha * 0.92f).coerceIn(0.08f, 0.94f)),
                            1.00f to tintColor.copy(alpha = (effectiveTintAlpha * 1.08f).coerceIn(0.10f, 0.96f))
                        )
                    )

                    // Subtle diagonal internal caustic wash (gives liquid-lens depth over dark & light backgrounds)
                    val internalCausticBrush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = (if (isDarkTint) 0.14f else 0.30f) * safeSpecular),
                            if (hasAccentGlow) accentGlowColor.copy(alpha = safeGlowAlpha * 0.24f) else Color.White.copy(alpha = 0.04f),
                            Color.Transparent,
                            Color.Black.copy(alpha = if (isDarkTint) 0.18f else 0.04f)
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )

                    // Top inner soft specular sheen band
                    val topSheenBrush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.00f to Color.White.copy(alpha = (if (isDarkTint) 0.16f else 0.34f) * safeSpecular),
                            0.18f to Color.White.copy(alpha = (if (isDarkTint) 0.04f else 0.12f) * safeSpecular),
                            0.42f to Color.Transparent
                        )
                    )

                    // Directional specular outer rim (strong top-leading catchlight -> soft mid -> accent tail)
                    val trailingRimBase = when {
                        hasAccentGlow -> accentGlowColor
                        isDarkTint -> Color.White
                        else -> Color(0xFF64748B)
                    }
                    val rimBorderBrush = Brush.linearGradient(
                        colorStops = arrayOf(
                            0.00f to Color.White.copy(alpha = ((if (isDarkTint) 0.64f else 0.90f) * safeSpecular).coerceIn(0f, 0.94f)),
                            0.22f to Color.White.copy(alpha = ((if (isDarkTint) 0.28f else 0.55f) * safeSpecular).coerceIn(0f, 0.68f)),
                            0.55f to trailingRimBase.copy(alpha = ((if (isDarkTint) 0.10f else 0.26f) * safeSpecular).coerceIn(0f, 0.42f)),
                            0.82f to trailingRimBase.copy(alpha = ((if (isDarkTint) 0.18f else 0.36f) * safeSpecular).coerceIn(0f, 0.52f)),
                            1.00f to trailingRimBase.copy(alpha = ((if (isDarkTint) 0.34f else 0.50f) * safeSpecular).coerceIn(0f, 0.68f))
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )

                    // Inner recessed refractive highlight ring
                    val innerBevelBrush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = ((if (isDarkTint) 0.22f else 0.46f) * safeSpecular).coerceIn(0f, 0.58f)),
                            Color.Transparent,
                            Color(0xFF0F172A).copy(alpha = if (isDarkTint) 0.22f else 0.08f)
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width * 0.65f, size.height)
                    )

                    onDrawBehind {
                        val halfStroke = strokePx * 0.5f
                        val inset = strokePx + innerStrokePx * 0.5f

                        drawRect(brush = bodyScrimBrush)
                        drawRect(brush = internalCausticBrush)
                        drawRect(brush = topSheenBrush)

                        // Inner bevel contour
                        if (size.width > inset * 2f && size.height > inset * 2f) {
                            drawRoundRect(
                                brush = innerBevelBrush,
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - inset * 2f, size.height - inset * 2f),
                                cornerRadius = CornerRadius((radiusPx - inset).coerceAtLeast(1f)),
                                style = Stroke(width = innerStrokePx)
                            )
                        }

                        // Primary directional specular rim
                        drawRoundRect(
                            brush = rimBorderBrush,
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
        )

        // Layer 5: Razor-sharp Foreground Content
        content()
    }
}
