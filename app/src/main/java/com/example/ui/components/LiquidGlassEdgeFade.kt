package com.example.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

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
    content: @Composable BoxScope.() -> Unit
) {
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
