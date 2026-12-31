package com.msgs.ndev.app.ui.glass

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.liquiddroid.portable.RuneBackdrop
import io.github.neoruaa.glasmio.glass.render.Backdrop
import io.github.neoruaa.glasmio.glass.render.drawBackdrop
import io.github.neoruaa.glasmio.glass.render.effects.blur
import io.github.neoruaa.glasmio.glass.render.effects.lens
import io.github.neoruaa.glasmio.glass.render.effects.vibrancy
import io.github.neoruaa.glasmio.glass.render.highlight.Highlight

private class MessagesBackdropBridge(private val page: RuneBackdrop, private val fill: Color) : Backdrop {
    override val isCoordinatesDependent: Boolean = true

    override fun DrawScope.drawBackdrop(
        density: Density,
        coordinates: LayoutCoordinates?,
        layerBlock: (GraphicsLayerScope.() -> Unit)?,
    ) {
        val origin: Offset? = page.origin
        val layer = page.layer
        val here = coordinates?.takeIf { it.isAttached }?.positionInWindow()
        if (origin == null || layer == null || here == null || page.recording) {
            drawRect(fill.copy(alpha = 0.88f))
            return
        }
        drawRect(fill)
        translate(origin.x - here.x, origin.y - here.y) { drawLayer(layer) }
    }
}

@Composable
fun Modifier.glasmioChrome(page: RuneBackdrop, shape: Shape, tint: Color, fill: Color): Modifier {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return this
    val backdrop = remember(page, fill) { MessagesBackdropBridge(page, fill) }
    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            vibrancy()
            blur(6.dp.toPx())
            val side = size.minDimension
            lens(
                minOf(side * 0.25f, 18.dp.toPx()),
                minOf(side * 0.5f, 52.dp.toPx()),
                depthEffect = true,
                chromaticAberration = true,
            )
        },
        highlight = { Highlight.Default },
        shadow = null,
        onDrawSurface = { drawRect(tint) },
    )
}
