package com.msgs.ndev.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ViewSidebar
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.msgs.ndev.app.data.AppIconChoice
import com.msgs.ndev.app.data.AppSettings
import com.msgs.ndev.app.data.BarLayout
import com.msgs.ndev.app.data.GlassStyle
import com.msgs.ndev.app.data.LandscapeLayout
import com.msgs.ndev.app.data.MessagesRepository
import com.msgs.ndev.app.data.ThemeModePref
import com.msgs.ndev.app.ui.glass.AvatarView
import com.msgs.ndev.app.ui.glass.GlassIconButton
import com.msgs.ndev.app.ui.glass.IosToggleSwitch
import com.msgs.ndev.app.ui.glass.topBlur
import com.msgs.ndev.app.ui.theme.MessagesTheme
import com.msgs.ndev.app.ui.theme.MessagesType
import dev.liquiddroid.portable.rememberRuneBackdrop
import dev.liquiddroid.portable.runeSource
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    settings: AppSettings,
    repository: MessagesRepository,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onReplayWelcome: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val colors = MessagesTheme.colors
    val scope = rememberCoroutineScope()
    val backdrop = rememberRuneBackdrop()
    val isDefault = remember { repository.isDefaultSmsApp() }
    var showBlocked by remember { mutableStateOf(false) }
    var blockedNumbers by remember { mutableStateOf<List<String>>(emptyList()) }
    var canBlock by remember { mutableStateOf(false) }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onUpdate { it.copy(profilePhotoUri = uri.toString()) }
    }

    LaunchedEffect(showBlocked) {
        if (showBlocked) {
            canBlock = repository.canBlock()
            blockedNumbers = if (canBlock) repository.getBlockedNumbers() else emptyList()
        }
    }

    BackHandler(enabled = showBlocked) { showBlocked = false }

    Box(modifier = Modifier.fillMaxSize().background(colors.groupedBackground)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .runeSource(backdrop)
                .topBlur(80.dp, colors.barBackdrop, colors.separator, soft = true),
            contentPadding = PaddingValues(top = 88.dp, bottom = 48.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.cardBackground)
                        .clickable {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AvatarView(
                        name = settings.profileName.ifBlank { "Me" },
                        photoUri = settings.profilePhotoUri,
                        repository = repository,
                        size = 56.dp,
                        tintBackground = colors.accentContainer,
                        tintForeground = colors.accent,
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(settings.profileName.ifBlank { "Your profile" }, color = colors.label, style = MessagesType.headline)
                        Text("Tap to change profile picture", color = colors.secondaryLabel, style = MessagesType.footnote)
                    }
                    Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp))
                }
            }

            item {
                SettingsGroup("GLASS & LOOK") {
                    SegmentRow(
                        icon = Icons.Rounded.AutoAwesome,
                        title = "Glass style",
                        options = GlassStyle.entries,
                        selected = settings.glassStyle,
                        label = { it.label },
                        onSelect = { style -> onUpdate { it.copy(glassStyle = style) } },
                    )
                    HairlineDivider()
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Glass tint (Clear ↔ Tinted)", color = colors.label, style = MessagesType.callout)
                            Text("${(settings.liquidGlassTint * 100).toInt()}%", color = colors.secondaryLabel, style = MessagesType.footnote)
                        }
                        Slider(
                            value = settings.liquidGlassTint,
                            onValueChange = { v -> onUpdate { it.copy(liquidGlassTint = v) } },
                            colors = SliderDefaults.colors(
                                thumbColor = colors.accent,
                                activeTrackColor = colors.accent,
                                inactiveTrackColor = colors.tertiaryBackground,
                            ),
                        )
                    }
                    HairlineDivider()
                    SegmentRow(
                        icon = Icons.Rounded.DarkMode,
                        title = "Sage + Cream mode",
                        options = ThemeModePref.entries,
                        selected = settings.themeMode,
                        label = { it.label },
                        onSelect = { m -> onUpdate { it.copy(themeMode = m) } },
                    )
                    HairlineDivider()
                    ToggleRow(Icons.Rounded.SlowMotionVideo, "Reduce motion", "Crossfades instead of springs & bends", settings.reduceMotion) {
                        onUpdate { s -> s.copy(reduceMotion = it) }
                    }
                }
            }

            item {
                SettingsGroup("LAYOUT") {
                    SegmentRow(
                        icon = Icons.Rounded.ScreenRotation,
                        title = "Portrait toolbar",
                        options = BarLayout.entries,
                        selected = settings.barLayout,
                        label = { it.label },
                        onSelect = { l -> onUpdate { it.copy(barLayout = l) } },
                    )
                    HairlineDivider()
                    SegmentRow(
                        icon = Icons.Rounded.ScreenRotation,
                        title = "Landscape layout",
                        options = LandscapeLayout.entries,
                        selected = settings.landscapeLayout,
                        label = { if (it == LandscapeLayout.VERTICAL) "Vertical" else it.label },
                        onSelect = { l -> onUpdate { it.copy(landscapeLayout = l) } },
                    )
                    HairlineDivider()
                    ToggleRow(Icons.AutoMirrored.Rounded.ViewSidebar, "Landscape sidebar", "Show folders & profile beside chats", settings.showSidebarInLandscape) {
                        onUpdate { s -> s.copy(showSidebarInLandscape = it) }
                    }
                }
            }

            item {
                SettingsGroup("APP ICON") {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        AppIconChoice.entries.forEach { choice ->
                            val selected = choice == settings.appIcon
                            val swatch = when (choice) {
                                AppIconChoice.DEFAULT -> Color(0xFF4B6850)
                                AppIconChoice.DARK -> Color(0xFF1A221A)
                                AppIconChoice.CLEAR -> Color(0xFFEDE8DB)
                                AppIconChoice.MINT -> Color(0xFF6B8F71)
                            }
                            val checkColor = if (choice == AppIconChoice.CLEAR) Color(0xFF1C2430) else Color.White
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable { onUpdate { it.copy(appIcon = choice) } },
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(swatch)
                                        .border(
                                            width = if (selected) 2.5.dp else 0.75.dp,
                                            color = if (selected) colors.accent else colors.separator,
                                            shape = RoundedCornerShape(14.dp),
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (selected) {
                                        Icon(Icons.Rounded.Check, contentDescription = null, tint = checkColor, modifier = Modifier.size(22.dp))
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(choice.label, color = colors.label, style = MessagesType.caption)
                            }
                        }
                    }
                }
            }

            item {
                SettingsGroup("MESSAGES") {
                    ActionRow(
                        icon = Icons.Rounded.Sms,
                        title = "Default SMS app",
                        subtitle = if (isDefault) "Active" else "Needed for background receiving",
                        onClick = { repository.requestDefaultSmsIntent()?.let(context::startActivity) },
                    )
                    HairlineDivider()
                    ToggleRow(Icons.Rounded.DoneAll, "Delivery reports", "Show Delivered under sent texts", settings.deliveryReports) {
                        onUpdate { s -> s.copy(deliveryReports = it) }
                    }
                    HairlineDivider()
                    ActionRow(
                        icon = Icons.Rounded.Block,
                        title = "Blocked numbers",
                        subtitle = "Manage system blocked senders",
                        onClick = { showBlocked = true },
                    )
                    HairlineDivider()
                    ActionRow(
                        icon = Icons.Rounded.Notifications,
                        title = "Notifications",
                        subtitle = "Sounds, quick reply & OTP action",
                        onClick = {
                            context.startActivity(
                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")),
                            )
                        },
                    )
                    HairlineDivider()
                    ActionRow(
                        icon = Icons.Rounded.RestartAlt,
                        title = "Replay welcome screens",
                        subtitle = "Walk through onboarding again",
                        onClick = onReplayWelcome,
                    )
                }
            }

            item {
                Text(
                    "Messages 2.0 Native · Kotlin + Compose\nGlass optics & motion adapted from safari-for-android, LiquidDroid (Apache 2.0), Glasmio (Apache 2.0), and Google Sans Flex (OFL 1.1).",
                    color = colors.secondaryLabel,
                    style = MessagesType.caption,
                    modifier = Modifier.padding(horizontal = 8.dp).windowInsetsPadding(WindowInsets.navigationBars),
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            GlassIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "Back", backdrop, onClick = onBack)
            Text("Settings", color = colors.label, style = MessagesType.title1)
        }

        if (showBlocked) {
            AlertDialog(
                onDismissRequest = { showBlocked = false },
                containerColor = colors.cardBackground,
                title = { Text("Blocked numbers", color = colors.label, style = MessagesType.headline) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        when {
                            !canBlock -> Text(
                                "Set Messages as your default SMS app to manage the shared system block list.",
                                color = colors.secondaryLabel,
                                style = MessagesType.subheadline,
                            )
                            blockedNumbers.isEmpty() -> Text(
                                "No blocked numbers.",
                                color = colors.secondaryLabel,
                                style = MessagesType.subheadline,
                            )
                            else -> blockedNumbers.forEach { number ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(number, color = colors.label, style = MessagesType.callout)
                                    TextButton(onClick = {
                                        scope.launch {
                                            repository.unblockNumber(number)
                                            blockedNumbers = repository.getBlockedNumbers()
                                        }
                                    }) { Text("Unblock", color = colors.accent) }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showBlocked = false }) { Text("Done", color = colors.accent) }
                },
            )
        }
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    val colors = MessagesTheme.colors
    Column {
        Text(
            title,
            color = colors.secondaryLabel,
            style = MessagesType.caption,
            modifier = Modifier.padding(start = 14.dp, bottom = 6.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.cardBackground)
                .border(0.5.dp, colors.separator, RoundedCornerShape(20.dp)),
            content = content,
        )
    }
}

@Composable
private fun HairlineDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 56.dp)
            .height(0.5.dp)
            .background(MessagesTheme.colors.separator),
    )
}

@Composable
private fun ToggleRow(icon: ImageVector, title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val colors = MessagesTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = colors.label, style = MessagesType.callout)
            Text(subtitle, color = colors.secondaryLabel, style = MessagesType.caption)
        }
        Spacer(Modifier.width(8.dp))
        IosToggleSwitch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun ActionRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    val colors = MessagesTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = colors.label, style = MessagesType.callout)
            Text(subtitle, color = colors.secondaryLabel, style = MessagesType.caption)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.tertiaryLabel)
    }
}

@Composable
private fun <T> SegmentRow(
    icon: ImageVector,
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
) {
    val colors = MessagesTheme.colors
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon)
            Spacer(Modifier.width(12.dp))
            Text(title, color = colors.label, style = MessagesType.callout)
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colors.tertiaryBackground)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            options.forEach { option ->
                val active = option == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (active) colors.cardBackground else Color.Transparent)
                        .clickable { onSelect(option) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        label(option),
                        color = if (active) colors.label else colors.secondaryLabel,
                        style = MessagesType.caption,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun IconBadge(icon: ImageVector) {
    val colors = MessagesTheme.colors
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(colors.accentContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = colors.accent, modifier = Modifier.size(17.dp))
    }
}
