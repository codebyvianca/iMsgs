package com.msgs.ndev.app.ui.theme

import android.content.Context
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
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import com.msgs.ndev.app.R
import com.msgs.ndev.app.data.ThemeModePref
import io.github.neoruaa.glasmio.core.GlassAppearance
import io.github.neoruaa.glasmio.core.GlassColors
import io.github.neoruaa.glasmio.core.GlasmioTheme
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Immutable
data class MessagesColors(
    val isDark: Boolean,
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
    val liquidGlassTint: Float,
    val reducedMotion: Boolean,
    val reduceTransparency: Boolean = false,
)

private val SageCreamLight = MessagesColors(
    isDark = false,
    background = Color(0xFFF6F3EA),
    groupedBackground = Color(0xFFEEEADF),
    cardBackground = Color(0xFFFAF8F2),
    tertiaryBackground = Color(0xFFE3DFD2),
    label = Color(0xFF1E241D),
    secondaryLabel = Color(0xFF535D4F),
    tertiaryLabel = Color(0xFF727C6C),
    separator = Color(0x2E3D4738),
    accent = Color(0xFF4B6850),
    onAccent = Color(0xFFFAF8F2),
    accentContainer = Color(0xFFDCE5D8),
    destructive = Color(0xFFAE3A2B),
    green = Color(0xFF3E6B47),
    orange = Color(0xFFA66318),
    glassSurface = Color(0x8AF7F4EB),
    glassElevated = Color(0xC6FAF8F2),
    glassBorder = Color(0x283D4738),
    barBackdrop = Color(0xB3F3EFE4),
    pillBackground = Color(0x1E4B6850),
    scrim = Color(0x471B2219),
    liquidGlassTint = 0.44f,
    reducedMotion = false,
)

private val SageCreamDark = MessagesColors(
    isDark = true,
    background = Color(0xFF141914),
    groupedBackground = Color(0xFF111611),
    cardBackground = Color(0xFF1E251D),
    tertiaryBackground = Color(0xFF2B342A),
    label = Color(0xFFF2EFE6),
    secondaryLabel = Color(0xFFB5BDAE),
    tertiaryLabel = Color(0xFF818C7A),
    separator = Color(0x4562705B),
    accent = Color(0xFF98B89B),
    onAccent = Color(0xFF111811),
    accentContainer = Color(0xFF2A392B),
    destructive = Color(0xFFEE897C),
    green = Color(0xFF86C591),
    orange = Color(0xFFE0B46F),
    glassSurface = Color(0x7D1E261E),
    glassElevated = Color(0xAD263025),
    glassBorder = Color(0x28E8E4D8),
    barBackdrop = Color(0xB8161C16),
    pillBackground = Color(0x3898B89B),
    scrim = Color(0x800B0F0B),
    liquidGlassTint = 0.44f,
    reducedMotion = false,
)

val LocalMessagesColors = staticCompositionLocalOf { SageCreamLight }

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
            drawRect(Color(0xFF4B6850).copy(alpha = 0.11f))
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
    liquidGlassTint: Float,
    reduceMotionPref: Boolean,
    reduceTransparency: Boolean = false,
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
    val base = if (useDark) SageCreamDark else SageCreamLight
    val surfaceAlpha = (0.28f + clampedTint * 0.46f).coerceIn(0.24f, 0.80f)
    val elevatedAlpha = (0.48f + clampedTint * 0.40f).coerceIn(0.44f, 0.92f)
    val backdropAlpha = (0.34f + clampedTint * 0.44f).coerceIn(0.30f, 0.84f)
    val reduced = reduceMotionPref || remember(context) { isSystemReducedMotion(context) }

    val resolved = base.copy(
        glassSurface = base.glassSurface.copy(alpha = surfaceAlpha),
        glassElevated = base.glassElevated.copy(alpha = elevatedAlpha),
        barBackdrop = if (statusTintColor != null) {
            lerp(base.barBackdrop, statusTintColor.copy(alpha = backdropAlpha), if (useDark) 0.18f else 0.10f)
        } else {
            base.barBackdrop.copy(alpha = backdropAlpha)
        },
        liquidGlassTint = clampedTint,
        reducedMotion = reduced,
        reduceTransparency = reduceTransparency,
    )

    val m3Scheme = if (useDark) {
        darkColorScheme(
            primary = resolved.accent,
            onPrimary = resolved.onAccent,
            primaryContainer = resolved.accentContainer,
            background = resolved.background,
            surface = resolved.cardBackground,
            surfaceVariant = resolved.tertiaryBackground,
            onBackground = resolved.label,
            onSurface = resolved.label,
            onSurfaceVariant = resolved.secondaryLabel,
            error = resolved.destructive,
            outline = resolved.separator,
        )
    } else {
        lightColorScheme(
            primary = resolved.accent,
            onPrimary = resolved.onAccent,
            primaryContainer = resolved.accentContainer,
            background = resolved.background,
            surface = resolved.cardBackground,
            surfaceVariant = resolved.tertiaryBackground,
            onBackground = resolved.label,
            onSurface = resolved.label,
            onSurfaceVariant = resolved.secondaryLabel,
            error = resolved.destructive,
            outline = resolved.separator,
        )
    }

    val glassColors = GlassColors(
        isDark = useDark,
        accent = resolved.accent,
        content = resolved.label,
        secondaryContent = resolved.secondaryLabel,
        container = resolved.glassSurface,
        prominentContainer = resolved.glassElevated,
        subtleStroke = resolved.glassBorder,
        groupedBackground = resolved.groupedBackground,
        elevatedBackground = resolved.cardBackground,
        separator = resolved.separator,
        tertiaryContent = resolved.tertiaryLabel,
        destructive = resolved.destructive,
    )

    val appearance = GlassAppearance(
        liquidGlassEnabled = !reduceTransparency,
        reduceTransparency = reduceTransparency,
        adaptiveColorScheme = false,
        glassDiffusion = clampedTint,
    )

    GlasmioTheme(
        useDark,
        m3Scheme,
        colors = glassColors,
        appearance = appearance,
    ) {
        CompositionLocalProvider(
            LocalMessagesColors provides resolved,
            LocalIndication provides IosIndication,
            content = content,
        )
    }
}
