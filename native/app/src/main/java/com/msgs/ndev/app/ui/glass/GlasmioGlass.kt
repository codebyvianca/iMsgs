package com.msgs.ndev.app.ui.glass

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.glass.render.backdrops.LayerBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.layerBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.rememberLayerBackdrop
import io.github.neoruaa.glasmio.glass.render.drawBackdrop
import io.github.neoruaa.glasmio.glass.render.effects.blur
import io.github.neoruaa.glasmio.glass.render.effects.lens
import io.github.neoruaa.glasmio.glass.render.effects.vibrancy
import io.github.neoruaa.glasmio.glass.render.highlight.Highlight
import io.github.neoruaa.glasmio.glass.render.shadow.InnerShadow
import io.github.neoruaa.glasmio.glass.render.shadow.Shadow

typealias GlasmioBackdrop = LayerBackdrop

@Composable
fun rememberGlasmioBackdrop(): GlasmioBackdrop = rememberLayerBackdrop()

fun Modifier.glasmioSource(backdrop: GlasmioBackdrop): Modifier =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) layerBackdrop(backdrop) else this

@Composable
fun Modifier.glasmioChrome(
    backdrop: GlasmioBackdrop,
    shape: Shape,
    tint: Color,
    fill: Color,
    tintStrength: Float = 0.44f,
    elevated: Boolean = false,
    shadowBlur: Dp = 16.dp,
    isDark: Boolean = false,
): Modifier {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        return this
            .clip(shape)
            .background(tint.copy(alpha = tint.alpha.coerceAtLeast(0.92f)))
    }
    val t = tintStrength.coerceIn(0f, 1f)
    val blurDp = if (elevated) (18f + t * 14f).dp else (12f + t * 14f).dp
    val maxRefraction = (14f - t * 4f).dp
    val maxDepth = (28f - t * 8f).dp
    val dropAlpha = if (isDark) 0.42f else if (elevated) 0.16f else 0.12f

    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            vibrancy()
            blur(blurDp.toPx())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val side = size.minDimension
                lens(
                    refractionHeight = minOf(side * 0.24f, maxRefraction.toPx()),
                    refractionAmount = minOf(side * 0.34f, maxDepth.toPx()),
                    depthEffect = true,
                    chromaticAberration = true,
                )
            }
        },
        highlight = { Highlight.Default },
        innerShadow = {
            InnerShadow(
                radius = if (elevated) 6.dp else 4.dp,
                offset = DpOffset(0.dp, 1.dp),
                alpha = if (isDark) 0.20f else 0.32f,
            )
        },
        shadow = {
            Shadow(
                radius = shadowBlur,
                offset = DpOffset(0.dp, if (elevated) 8.dp else 4.dp),
                alpha = dropAlpha,
            )
        },
        onDrawSurface = {
            val baseAlpha = if (elevated) {
                (0.76f + t * 0.18f).coerceIn(0.76f, 0.94f)
            } else {
                (0.46f + t * 0.34f).coerceIn(0.46f, 0.80f)
            }
            drawRect(fill.copy(alpha = baseAlpha))
            drawRect(tint.copy(alpha = if (elevated) 0.35f else 0.28f))
        },
    )
}
