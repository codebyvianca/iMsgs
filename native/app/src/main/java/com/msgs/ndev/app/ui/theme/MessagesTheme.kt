package com.msgs.ndev.app.ui.theme

import android.content.Context
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import com.msgs.ndev.app.MaterialYouColors
import com.msgs.ndev.app.R
import com.msgs.ndev.app.data.GlassStyle
import com.msgs.ndev.app.data.ThemeModePref
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Immutable
data class MessagesColors(
    val isDark: Boolean,
    val oledBlack: Boolean,
    val background: Color,
    val groupedBackground: Color,
    val cardBackground: Color,
    val tertiaryBackground: Color,
    val label: Color,
    val secondaryLabel: Color,
    val tertiaryLabel: Color,
    val separator: Color,
    val accent: Color,
    val onAccent: Color,
    val accentContainer: Color,
    val destructive: Color,
    val green: Color,
    val orange: Color,
    val glassSurface: Color,
    val glassElevated: Color,
    val glassBorder: Color,
    val barBackdrop: Color,
    val pillBackground: Color,
    val scrim: Color,
    val glassStyle: GlassStyle,
    val liquidGlassTint: Float,
    val reducedMotion: Boolean,
)

private val LightColors = MessagesColors(
    isDark = false,
    oledBlack = false,
    background = Color(0xFFFFFFFF),
    groupedBackground = Color(0xFFF2F2F7),
    cardBackground = Color(0xFFFFFFFF),
    tertiaryBackground = Color(0xFFE5E5EA),
    label = Color(0xFF000000),
    secondaryLabel = Color(0xFF5A5A60),
    tertiaryLabel = Color(0xFF8E8E93),
    separator = Color(0x333C3C43),
    accent = Color(0xFF0062CC),
    onAccent = Color(0xFFFFFFFF),
    accentContainer = Color(0xFFDDEBFD),
    destructive = Color(0xFFC91D16),
    green = Color(0xFF1B7A37),
    orange = Color(0xFFC96A00),
    glassSurface = Color(0x88FFFFFF),
    glassElevated = Color(0xC2FFFFFF),
    glassBorder = Color(0x2E000000),
    barBackdrop = Color(0x99F7F7FA),
    pillBackground = Color(0x1E767680),
    scrim = Color(0x47000000),
    glassStyle = GlassStyle.LIQUID,
    liquidGlassTint = 0.44f,
    reducedMotion = false,
)

private val DarkColors = MessagesColors(
    isDark = true,
    oledBlack = false,
    background = Color(0xFF000000),
    groupedBackground = Color(0xFF000000),
    cardBackground = Color(0xFF1C1C1E),
    tertiaryBackground = Color(0xFF2C2C2E),
    label = Color(0xFFFFFFFF),
    secondaryLabel = Color(0xFFAEAEB2),
    tertiaryLabel = Color(0xFF6E6E73),
    separator = Color(0x47545458),
    accent = Color(0xFF4DA3FF),
    onAccent = Color(0xFF071321),
    accentContainer = Color(0xFF122D4A),
    destructive = Color(0xFFFF6961),
    green = Color(0xFF34C759),
    orange = Color(0xFFFF9F0A),
    glassSurface = Color(0x7A202024),
    glassElevated = Color(0xA828282D),
    glassBorder = Color(0x28FFFFFF),
    barBackdrop = Color(0xA6141416),
    pillBackground = Color(0x38787880),
    scrim = Color(0x80000000),
    glassStyle = GlassStyle.LIQUID,
    liquidGlassTint = 0.44f,
    reducedMotion = false,
)

val LocalMessagesColors = staticCompositionLocalOf { LightColors }

object MessagesTheme {
    val colors: MessagesColors
        @Composable get() = LocalMessagesColors.current
}

object MessagesMotion {
    val liquidMorph = spring<Float>(dampingRatio = 0.78f, stiffness = 400f)
    val snappySpring = spring<Float>(dampingRatio = 0.80f, stiffness = 500f)
    val sheetSpring = spring<IntOffset>(dampingRatio = 0.84f, stiffness = 340f)
    val cardLiftSpring = spring<Float>(dampingRatio = 0.76f, stiffness = 460f)
    val bouncyPress = spring<Float>(dampingRatio = 0.82f, stiffness = Spring.StiffnessMedium)
    val quickFade = tween<Float>(durationMillis = 160)
}

private val GoogleSansFlex = FontFamily(
    Font(R.font.google_sans_flex, FontWeight.Normal),
    Font(R.font.google_sans_flex, FontWeight.Medium),
    Font(R.font.google_sans_flex, FontWeight.SemiBold),
    Font(R.font.google_sans_flex, FontWeight.Bold),
)

object MessagesType {
    val largeTitle = TextStyle(
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.6).sp,
    )
    val title1 = TextStyle(
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.4).sp,
    )
    val title2 = TextStyle(
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.3).sp,
    )
    val headline = TextStyle(
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 21.sp,
        letterSpacing = (-0.2).sp,
    )
    val body = TextStyle(
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 21.sp,
        letterSpacing = (-0.1).sp,
    )
    val callout = TextStyle(
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    )
    val subheadline = TextStyle(
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 19.sp,
    )
    val footnote = TextStyle(
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 17.sp,
        fontFeatureSettings = "tnum",
    )
    val caption = TextStyle(
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.5.sp,
        lineHeight = 14.sp,
        fontFeatureSettings = "tnum",
    )
    val tabularAmount = TextStyle(
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 22.sp,
        fontFeatureSettings = "tnum",
    )
    val otpCode = TextStyle(
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 28.sp,
        letterSpacing = 1.6.sp,
        fontFeatureSettings = "tnum",
    )
}

object IosIndication : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode = PressWashNode(interactionSource)
    override fun hashCode(): Int = 17
    override fun equals(other: Any?): Boolean = other === this
}

private class PressWashNode(private val source: InteractionSource) : Modifier.Node(), DrawModifierNode {
    private var pressed = false

    override fun onAttach() {
        coroutineScope.launch {
            source.interactions.collectLatest { interaction ->
                pressed = interaction is PressInteraction.Press
                invalidateDraw()
            }
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        if (pressed) {
            drawRect(Color.Gray.copy(alpha = 0.14f))
        }
    }
}

fun isSystemReducedMotion(context: Context): Boolean {
    return runCatching {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }.getOrDefault(false)
}

@Composable
fun ProvideMessagesTheme(
    themeMode: ThemeModePref,
    oledBlack: Boolean,
    useWallpaperAccent: Boolean,
    glassStyle: GlassStyle,
    liquidGlassTint: Float,
    reduceMotionPref: Boolean,
    statusTintColor: Color? = null,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeModePref.DARK -> true
        ThemeModePref.LIGHT -> false
        ThemeModePref.SYSTEM -> systemDark
    }
    val clampedTint = liquidGlassTint.coerceIn(0f, 1f)
    val base = if (useDark) DarkColors else LightColors
    val wallpaperAccent = remember(context, useDark, useWallpaperAccent) {
        if (!useWallpaperAccent || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) null
        else runCatching {
            val map = MaterialYouColors.read(context) ?: return@runCatching null
            @Suppress("UNCHECKED_CAST")
            val roles = map["roles"] as? Map<String, Map<String, Int>>
            val key = if (useDark) "dark" else "light"
            val primary = roles?.get(key)?.get("primary")
            if (primary != null) Color(primary) else null
        }.getOrNull()
    }

    val surfaceAlpha = (0.24f + clampedTint * 0.48f).coerceIn(0.20f, 0.78f)
    val elevatedAlpha = (0.42f + clampedTint * 0.44f).coerceIn(0.38f, 0.90f)
    val backdropAlpha = (0.30f + clampedTint * 0.46f).coerceIn(0.26f, 0.82f)
    val accent = wallpaperAccent ?: base.accent
    val reduced = reduceMotionPref || remember(context) { isSystemReducedMotion(context) }

    val resolved = base.copy(
        oledBlack = useDark && oledBlack,
        cardBackground = if (useDark && oledBlack) Color(0xFF0E0E10) else base.cardBackground,
        accent = accent,
        onAccent = if (useDark) Color(0xFF071321) else Color.White,
        glassSurface = base.glassSurface.copy(alpha = surfaceAlpha),
        glassElevated = base.glassElevated.copy(alpha = elevatedAlpha),
        barBackdrop = if (statusTintColor != null) {
            lerp(base.barBackdrop, statusTintColor.copy(alpha = backdropAlpha), if (useDark) 0.22f else 0.14f)
        } else {
            base.barBackdrop.copy(alpha = backdropAlpha)
        },
        glassStyle = glassStyle,
        liquidGlassTint = clampedTint,
        reducedMotion = reduced,
    )

    CompositionLocalProvider(
        LocalMessagesColors provides resolved,
        LocalIndication provides IosIndication,
        content = content,
    )
}
