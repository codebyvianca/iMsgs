package com.msgs.ndev.app.ui.glass

import android.graphics.Paint
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.AndroidPath
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.msgs.ndev.app.data.GlassStyle
import com.msgs.ndev.app.ui.theme.MessagesColors
import dev.liquiddroid.portable.RuneBackdrop
import dev.liquiddroid.portable.runeGlass
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign

fun rubberBand(distance: Float, limit: Float): Float =
    if (limit <= 0f) 0f else distance.sign * limit * (1f - 1f / (abs(distance) * 0.55f / limit + 1f))

fun Modifier.glassShadow(shape: Shape, blur: Dp, alpha: Float, drop: Dp = blur / 3): Modifier = drawWithCache {
    val path = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache)) }
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.BLACK
        setShadowLayer(blur.toPx(), 0f, drop.toPx(), Color.Black.copy(alpha = alpha).toArgb())
    }
    onDrawBehind {
        clipPath(path, ClipOp.Difference) {
            drawIntoCanvas { it.nativeCanvas.drawPath((path as AndroidPath).internalPath, paint) }
        }
    }
}

fun Modifier.glassRim(shape: Shape, dark: Boolean): Modifier = drawWithCache {
    val path = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache)) }
    val side = if (dark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.08f)
    val brush = Brush.verticalGradient(
        0f to Color.White.copy(alpha = if (dark) 0.30f else 1f),
        0.3f to side,
        0.7f to side,
        1f to Color.White.copy(alpha = if (dark) 0.16f else 0.90f),
    )
    val width = Stroke(1.4.dp.toPx())
    onDrawWithContent {
        drawContent()
        drawPath(path, brush, style = width)
    }
}

@Composable
fun Modifier.safariGlassSurface(
    backdrop: RuneBackdrop,
    shape: Shape,
    colors: MessagesColors,
    elevated: Boolean = false,
    shadowBlur: Dp = 18.dp,
    cornerRadiusDp: Float = 24f,
): Modifier {
    val tint = if (elevated) colors.glassElevated else colors.glassSurface
    val shadowAlpha = if (colors.isDark) 0.45f else 0.14f
    val withShadow = glassShadow(shape, shadowBlur, shadowAlpha)

    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        return withShadow
            .clip(shape)
            .background(tint.copy(alpha = tint.alpha.coerceAtLeast(0.92f)))
            .glassRim(shape, colors.isDark)
    }

    return when (colors.glassStyle) {
        GlassStyle.GLASMIO -> withShadow
            .clip(shape)
            .glasmioChrome(backdrop, shape, tint, colors.background)
            .glassRim(shape, colors.isDark)

        GlassStyle.FROSTED -> withShadow
            .runeGlass(
                backdrop = backdrop,
                shape = shape,
                tint = tint,
                fallback = colors.cardBackground,
                blur = 22.dp,
                lens = false,
                shine = 0f,
            )
            .glassRim(shape, colors.isDark)

        GlassStyle.LIQUID -> withShadow
            .runeGlass(
                backdrop = backdrop,
                shape = shape,
                tint = tint,
                fallback = colors.cardBackground,
                blur = 18.dp,
                lens = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
                shine = 1f,
            )
            .glassRim(shape, colors.isDark)
    }
}

@Composable
fun Modifier.liquidPress(enabled: Boolean = true, reducedMotion: Boolean = false): Modifier {
    if (!enabled || reducedMotion) return this
    val scope = rememberCoroutineScope()
    val press = remember { Animatable(0f) }
    val pull = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val limit = with(LocalDensity.current) { 12.dp.toPx() }
    val gain = with(LocalDensity.current) { 10.dp.toPx() }
    return pointerInput(limit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            scope.launch { press.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = 500f)) }
            do {
                val change = awaitPointerEvent(PointerEventPass.Initial).changes
                    .firstOrNull { it.id == down.id } ?: break
                val moved = change.position - down.position
                scope.launch { pull.snapTo(Offset(rubberBand(moved.x, limit), rubberBand(moved.y, limit))) }
            } while (change.pressed)
            scope.launch { press.animateTo(0f, spring(dampingRatio = 0.82f, stiffness = 380f)) }
            scope.launch { pull.animateTo(Offset.Zero, spring(dampingRatio = 0.82f, stiffness = 360f)) }
        }
    }.graphicsLayer {
        val w = size.width.coerceAtLeast(1f)
        val h = size.height.coerceAtLeast(1f)
        val swell = 1f + (gain / maxOf(w, h)).coerceAtMost(0.18f) * press.value
        scaleX = swell
        scaleY = swell
        translationX = pull.value.x * 0.35f
        translationY = pull.value.y * 0.35f
    }
}
