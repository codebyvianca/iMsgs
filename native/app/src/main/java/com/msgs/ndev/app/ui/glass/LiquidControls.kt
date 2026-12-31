package com.msgs.ndev.app.ui.glass

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.msgs.ndev.app.data.MessagesRepository
import com.msgs.ndev.app.ui.theme.MessagesTheme
import com.msgs.ndev.app.ui.theme.MessagesType
import dev.liquiddroid.portable.RuneBackdrop

data class TabSpec(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
    val badge: Int = 0,
)

@Composable
fun AvatarView(
    name: String,
    photoUri: String?,
    repository: MessagesRepository,
    size: Dp = 46.dp,
    tintBackground: Color? = null,
    tintForeground: Color? = null,
    modifier: Modifier = Modifier,
) {
    val colors = MessagesTheme.colors
    var bitmap by remember(photoUri) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(photoUri) {
        bitmap = if (!photoUri.isNullOrBlank()) repository.loadBitmap(photoUri, maxSide = 256) else null
    }
    val initial = name.trim().firstOrNull()?.uppercase() ?: "?"
    val bg = tintBackground ?: colors.tertiaryBackground
    val fg = tintForeground ?: colors.secondaryLabel
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        val loaded = bitmap
        if (loaded != null) {
            Image(
                bitmap = loaded.asImageBitmap(),
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Text(
                text = initial,
                color = fg,
                style = MessagesType.headline.copy(fontSize = (size.value * 0.40f).sp),
                maxLines = 1,
            )
        }
    }
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    backdrop: RuneBackdrop,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    elevated: Boolean = false,
    tintOverride: Color? = null,
) {
    val colors = MessagesTheme.colors
    val iconTint = tintOverride ?: colors.label
    Box(
        modifier = modifier
            .size(48.dp)
            .liquidPress(reducedMotion = colors.reducedMotion)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .safariGlassSurface(backdrop, CircleShape, colors, elevated = elevated, shadowBlur = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(21.dp))
        }
    }
}

@Composable
fun LiquidTabBar(
    tabs: List<TabSpec>,
    selectedIndex: Int,
    backdrop: RuneBackdrop,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    vertical: Boolean = false,
    compact: Boolean = false,
) {
    val colors = MessagesTheme.colors
    val lensSource = rememberLensSource()
    val slotMain = if (vertical) 52.dp else if (compact) 52.dp else 58.dp
    val cross = if (vertical) 56.dp else if (compact) 48.dp else 56.dp
    val shape = RoundedCornerShape(999.dp)
    val lensInset = 5.dp
    val animatedIndex by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = if (colors.reducedMotion) tween(0) else spring(dampingRatio = 0.80f, stiffness = 420f),
        label = "tab_lens_index",
    )

    val containerModifier = if (vertical) {
        modifier
            .width(cross)
            .height(slotMain * tabs.size + lensInset * 2)
    } else {
        modifier
            .height(cross)
            .width(slotMain * tabs.size + lensInset * 2)
    }

    Box(
        modifier = containerModifier
            .safariGlassSurface(backdrop, shape, colors, shadowBlur = 18.dp, cornerRadiusDp = 28f),
    ) {
        val lensFill = if (colors.isDark) Color(0xFFF2EFE6).copy(alpha = 0.14f) else Color(0xFFFAF8F2).copy(alpha = 0.92f)
        val lensBorder = if (colors.isDark) Color(0xFFE8E4D8).copy(alpha = 0.16f) else Color(0xFF3D4738).copy(alpha = 0.08f)
        Box(
            modifier = Modifier
                .offset(
                    x = if (vertical) lensInset else lensInset + slotMain * animatedIndex,
                    y = if (vertical) lensInset + slotMain * animatedIndex else lensInset,
                )
                .size(
                    width = if (vertical) cross - lensInset * 2 else slotMain,
                    height = if (vertical) slotMain else cross - lensInset * 2,
                )
                .clip(CircleShape)
                .lensGlass(lensSource, up = { if (colors.reducedMotion) 0f else 0.72f }, base = colors.background)
                .background(lensFill)
                .border(0.75.dp, lensBorder, CircleShape),
        )

        val content: @Composable () -> Unit = {
            tabs.forEachIndexed { idx, tab ->
                val isSelected = idx == selectedIndex
                val iconColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        if (colors.isDark) Color(0xFFF2EFE6) else colors.accent
                    } else {
                        colors.label.copy(alpha = 0.68f)
                    },
                    animationSpec = tween(160),
                    label = "tab_color",
                )
                Box(
                    modifier = (if (vertical) Modifier.fillMaxWidth().height(slotMain) else Modifier.fillMaxHeight().width(slotMain))
                        .clickable(role = Role.Tab) { onSelect(idx) }
                        .semantics {
                            selected = isSelected
                            contentDescription = if (tab.badge > 0) "${tab.label}, ${tab.badge} unread" else tab.label
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Box {
                        Icon(
                            imageVector = if (isSelected) tab.selectedIcon else tab.icon,
                            contentDescription = null,
                            tint = iconColor,
                            modifier = Modifier.size(if (compact) 21.dp else 23.dp),
                        )
                        if (tab.badge > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 8.dp, y = (-6).dp)
                                    .background(colors.accent, CircleShape)
                                    .border(1.5.dp, if (colors.isDark) Color(0xFF1E261E) else Color(0xFFFAF8F2), CircleShape)
                                    .padding(horizontal = 5.dp, vertical = 1.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = if (tab.badge > 99) "99+" else tab.badge.toString(),
                                    color = colors.onAccent,
                                    style = MessagesType.caption.copy(fontSize = 10.sp),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (vertical) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = lensInset)
                    .lensSource(lensSource),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) { content() }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = lensInset)
                    .lensSource(lensSource),
                verticalAlignment = Alignment.CenterVertically,
            ) { content() }
        }
    }
}

@Composable
fun IosToggleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MessagesTheme.colors
    val knobLayer = rememberGraphicsLayer()
    val shader = remember { if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) glassShader() else null }
    val trackColor by animateColorAsState(
        targetValue = if (checked) colors.green else colors.tertiaryBackground,
        animationSpec = tween(180),
        label = "switch_track",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = if (colors.reducedMotion) tween(0) else spring(dampingRatio = 0.78f, stiffness = 480f),
        label = "switch_thumb",
    )
    val trackWidth = 52.dp
    val trackHeight = 30.dp
    val knobSize = 26.dp

    Box(
        modifier = modifier
            .size(width = trackWidth, height = 44.dp)
            .clickable(role = Role.Switch) { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(width = trackWidth, height = trackHeight)
                .clip(RoundedCornerShape(999.dp))
                .background(trackColor)
                .drawBehind {
                    knobLens(
                        layer = knobLayer,
                        shader = shader,
                        topLeft = Offset(thumbOffset.toPx(), 2.dp.toPx()),
                        knob = Size(knobSize.toPx(), knobSize.toPx()),
                        lift = if (colors.reducedMotion) 0f else 0.35f,
                        base = trackColor,
                    ) {
                        drawRect(trackColor)
                    }
                },
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset, y = 2.dp)
                    .size(knobSize)
                    .glassShadow(CircleShape, blur = 4.dp, alpha = 0.22f, drop = 1.dp)
                    .clip(CircleShape)
                    .background(Color.White),
            )
        }
    }
}

data class MenuAction(
    val label: String,
    val icon: ImageVector,
    val destructive: Boolean = false,
    val trailing: String? = null,
    val onClick: () -> Unit,
)

@Composable
fun LiquidGlassMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    backdrop: RuneBackdrop,
    actions: List<MenuAction>,
    anchorOrigin: TransformOrigin = TransformOrigin(0.5f, 1f),
    alignment: Alignment = Alignment.BottomCenter,
) {
    if (!expanded) return
    val colors = MessagesTheme.colors
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.88f,
        animationSpec = if (colors.reducedMotion) tween(0) else spring(dampingRatio = 0.78f, stiffness = 460f),
        label = "menu_scale",
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(150),
        label = "menu_alpha",
    )
    val shape = RoundedCornerShape(22.dp)
    Popup(
        alignment = alignment,
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
    ) {
        Column(
            modifier = Modifier
                .width(248.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    this.alpha = alpha
                    transformOrigin = anchorOrigin
                }
                .glassShadow(shape, blur = 26.dp, alpha = if (colors.isDark) 0.48f else 0.16f, drop = 10.dp)
                .clip(shape)
                .background(colors.cardBackground.copy(alpha = 0.96f))
                .glassRim(shape, colors.isDark)
                .padding(vertical = 6.dp),
        ) {
            actions.forEachIndexed { idx, action ->
                if (idx > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(0.5.dp)
                            .background(colors.separator),
                    )
                }
                val fg = if (action.destructive) colors.destructive else colors.label
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clickable {
                            onDismiss()
                            action.onClick()
                        }
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(action.icon, contentDescription = null, tint = fg, modifier = Modifier.size(19.dp))
                    Text(
                        text = action.label,
                        color = fg,
                        style = MessagesType.callout.copy(fontWeight = FontWeight.Medium),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (action.trailing != null) {
                        Text(
                            text = action.trailing,
                            color = colors.secondaryLabel,
                            style = MessagesType.footnote,
                        )
                    }
                }
            }
        }
    }
}
