package com.msgs.ndev.app.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.msgs.ndev.app.data.AppSettings
import com.msgs.ndev.app.data.GlassStyle
import com.msgs.ndev.app.data.MessagesRepository
import com.msgs.ndev.app.ui.glass.AvatarView
import com.msgs.ndev.app.ui.glass.liquidPress
import com.msgs.ndev.app.ui.glass.safariGlassSurface
import com.msgs.ndev.app.ui.theme.MessagesTheme
import com.msgs.ndev.app.ui.theme.MessagesType
import dev.liquiddroid.portable.rememberRuneBackdrop
import dev.liquiddroid.portable.runeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun OnboardingScreens(
    settings: AppSettings,
    repository: MessagesRepository,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onPersistProfilePhoto: (Uri) -> String?,
    onRequestPermissions: () -> Unit,
    onFinish: () -> Unit,
) {
    val context = LocalContext.current
    val colors = MessagesTheme.colors
    val scope = rememberCoroutineScope()
    val pager = rememberPagerState(pageCount = { 4 })
    val backdrop = rememberRuneBackdrop()
    var nameDraft by remember(settings.profileName) { mutableStateOf(settings.profileName) }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = withContext(Dispatchers.IO) { onPersistProfilePhoto(uri) }
                if (saved != null) {
                    onUpdateSettings { it.copy(profilePhotoUri = saved) }
                } else {
                    Toast.makeText(context, "Couldn't save profile picture", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .runeSource(backdrop)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(4) { idx ->
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (idx == pager.currentPage) 22.dp else 6.dp)
                                .clip(CircleShape)
                                .background(if (idx == pager.currentPage) colors.accent else colors.tertiaryBackground),
                        )
                    }
                }
                if (pager.currentPage < 3) {
                    Text(
                        text = "Skip",
                        color = colors.secondaryLabel,
                        style = MessagesType.callout,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                scope.launch { pager.animateScrollToPage(3) }
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }

            HorizontalPager(
                state = pager,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) { page ->
                when (page) {
                    0 -> WelcomeHeroPage(
                        icon = Icons.Rounded.ChatBubble,
                        title = "Welcome to Messages",
                        body = "Private SMS & MMS in native Kotlin with Liquid Glass, responsive layouts, and calm Apple-grade motion.",
                    )

                    1 -> WelcomeGlassChoicePage(
                        selected = settings.glassStyle,
                        onSelect = { style -> onUpdateSettings { it.copy(glassStyle = style) } },
                    )

                    2 -> WelcomeProfilePage(
                        name = nameDraft,
                        photoUri = settings.profilePhotoUri,
                        repository = repository,
                        onNameChange = {
                            nameDraft = it
                            onUpdateSettings { s -> s.copy(profileName = it) }
                        },
                        onPickPhoto = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                    )

                    else -> WelcomePermissionsPage(
                        onGrant = {
                            onRequestPermissions()
                            onFinish()
                        },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            val primaryLabel = when (pager.currentPage) {
                3 -> "Continue & grant access"
                2 -> "Next"
                else -> "Continue"
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .liquidPress(reducedMotion = colors.reducedMotion)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.accent)
                    .clickable {
                        if (pager.currentPage < 3) {
                            scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                        } else {
                            onRequestPermissions()
                            onFinish()
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(primaryLabel, color = colors.onAccent, style = MessagesType.headline)
            }
            if (pager.currentPage == 3) {
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .safariGlassSurface(backdrop, RoundedCornerShape(14.dp), colors)
                        .clickable { onFinish() },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Not now", color = colors.label, style = MessagesType.callout)
                }
            }
        }
    }
}

@Composable
private fun WelcomeHeroPage(icon: ImageVector, title: String, body: String) {
    val colors = MessagesTheme.colors
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(144.dp)
                .clip(CircleShape)
                .background(colors.accentContainer.copy(alpha = 0.72f))
                .border(1.dp, colors.separator, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier.size(90.dp).clip(CircleShape).background(colors.accent),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = colors.onAccent, modifier = Modifier.size(40.dp))
            }
        }
        Spacer(Modifier.height(32.dp))
        Text(title, color = colors.label, style = MessagesType.largeTitle, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Text(body, color = colors.secondaryLabel, style = MessagesType.body, textAlign = TextAlign.Center)
        Spacer(Modifier.height(28.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.cardBackground)
                .border(0.5.dp, colors.separator, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FeatureLine(Icons.Rounded.Lock, "100% on-device", "OTP extraction, bank alerts, and scam warnings stay local.")
            FeatureLine(Icons.Rounded.AutoAwesome, "Liquid Glass UI", "Three real Android glass styles with landscape sidebar layouts.")
        }
    }
}

@Composable
private fun WelcomeGlassChoicePage(selected: GlassStyle, onSelect: (GlassStyle) -> Unit) {
    val colors = MessagesTheme.colors
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Choose your glass", color = colors.label, style = MessagesType.title1, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            "Switch any time in Settings along with Clear-to-Tinted opacity.",
            color = colors.secondaryLabel,
            style = MessagesType.body,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            GlassStyle.entries.forEach { style ->
                val isSelected = style == selected
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (isSelected) colors.accentContainer else colors.cardBackground)
                        .border(
                            width = if (isSelected) 1.5.dp else 0.5.dp,
                            color = if (isSelected) colors.accent else colors.separator,
                            shape = RoundedCornerShape(18.dp),
                        )
                        .clickable { onSelect(style) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) colors.accent else colors.tertiaryBackground),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = if (isSelected) colors.onAccent else colors.secondaryLabel,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(style.label, color = colors.label, style = MessagesType.headline)
                        Text(style.subtitle, color = colors.secondaryLabel, style = MessagesType.footnote)
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeProfilePage(
    name: String,
    photoUri: String?,
    repository: MessagesRepository,
    onNameChange: (String) -> Unit,
    onPickPhoto: () -> Unit,
) {
    val colors = MessagesTheme.colors
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Your profile", color = colors.label, style = MessagesType.title1, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            "Shown locally in the sidebar and Settings. Real contact photos load automatically.",
            color = colors.secondaryLabel,
            style = MessagesType.body,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(28.dp))
        Box(modifier = Modifier.clickable { onPickPhoto() }) {
            AvatarView(
                name = name.ifBlank { "Me" },
                photoUri = photoUri,
                repository = repository,
                size = 104.dp,
                tintBackground = colors.accentContainer,
                tintForeground = colors.accent,
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(colors.accent)
                    .border(2.dp, colors.background, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.PhotoCamera, contentDescription = "Pick photo", tint = colors.onAccent, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.height(24.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(colors.cardBackground)
                .border(0.5.dp, colors.separator, RoundedCornerShape(14.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Person, contentDescription = null, tint = colors.secondaryLabel, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (name.isEmpty()) {
                    Text("Your name (optional)", color = colors.tertiaryLabel, style = MessagesType.body)
                }
                BasicTextField(
                    value = name,
                    onValueChange = onNameChange,
                    singleLine = true,
                    textStyle = MessagesType.body.copy(color = colors.label),
                    cursorBrush = SolidColor(colors.accent),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun WelcomePermissionsPage(onGrant: () -> Unit) {
    val colors = MessagesTheme.colors
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.size(96.dp).clip(CircleShape).background(colors.accentContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Shield, contentDescription = null, tint = colors.accent, modifier = Modifier.size(44.dp))
        }
        Spacer(Modifier.height(24.dp))
        Text("Private by default", color = colors.label, style = MessagesType.title1, textAlign = TextAlign.Center)
        Spacer(Modifier.height(10.dp))
        Text(
            "Grant SMS and Contacts access so Messages can show your conversations and contact photos.",
            color = colors.secondaryLabel,
            style = MessagesType.body,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.cardBackground)
                .border(0.5.dp, colors.separator, RoundedCornerShape(18.dp))
                .clickable { onGrant() }
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FeatureLine(Icons.Rounded.Sms, "SMS & MMS", "Read, receive, and send texts on this phone.")
            FeatureLine(Icons.Rounded.Person, "Contacts & photos", "Show names and profile pictures next to chats.")
        }
    }
}

@Composable
private fun FeatureLine(icon: ImageVector, title: String, subtitle: String) {
    val colors = MessagesTheme.colors
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier.size(34.dp).clip(CircleShape).background(colors.accentContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = colors.label, style = MessagesType.headline)
            Text(subtitle, color = colors.secondaryLabel, style = MessagesType.footnote)
        }
    }
}
