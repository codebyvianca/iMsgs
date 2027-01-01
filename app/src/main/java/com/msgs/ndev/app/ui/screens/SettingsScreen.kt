package com.msgs.ndev.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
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
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ViewSidebar
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.LayersClear
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.msgs.ndev.app.BuildConfig
import com.msgs.ndev.app.data.AppIconChoice
import com.msgs.ndev.app.AppLock
import com.msgs.ndev.app.R
import com.msgs.ndev.app.data.CryptoBackup
import com.msgs.ndev.app.ScheduledMessageReceiver
import com.msgs.ndev.app.data.AppSettings
import com.msgs.ndev.app.data.BarLayout
import com.msgs.ndev.app.data.LandscapeLayout
import com.msgs.ndev.app.data.MessagesRepository
import com.msgs.ndev.app.data.RetentionPolicy
import com.msgs.ndev.app.data.ScheduledMessageStore
import com.msgs.ndev.app.data.ThemeModePref
import com.msgs.ndev.app.ui.glass.AvatarView
import com.msgs.ndev.app.ui.glass.GlassIconButton
import com.msgs.ndev.app.ui.glass.IosToggleSwitch
import com.msgs.ndev.app.ui.glass.glasmioSource
import com.msgs.ndev.app.ui.glass.glassShadow
import com.msgs.ndev.app.ui.glass.rememberGlasmioBackdrop
import com.msgs.ndev.app.ui.glass.topBlur
import com.msgs.ndev.app.ui.theme.MessagesTheme
import com.msgs.ndev.app.ui.theme.MessagesType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    repository: MessagesRepository,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onPersistProfilePhoto: (Uri) -> String?,
    onClearProfilePhoto: () -> Unit,
    onReplayWelcome: () -> Unit,
    onCheckForUpdates: () -> Unit = {},
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val appLockUnavailableMsg = stringResource(R.string.settings_app_lock_unavailable)
    val lifecycleOwner = LocalLifecycleOwner.current
    val colors = MessagesTheme.colors
    val scope = rememberCoroutineScope()
    val backdrop = rememberGlasmioBackdrop()

    var isDefault by remember { mutableStateOf(repository.isDefaultSmsApp()) }
    var canBlock by remember { mutableStateOf(false) }
    var showBlocked by remember { mutableStateOf(false) }
    var showKeywords by remember { mutableStateOf(false) }
    var newKeywordInput by remember { mutableStateOf("") }
    var showScheduled by remember { mutableStateOf(false) }
    var showExportPassphrase by remember { mutableStateOf(false) }
    var exportPassphrase by remember { mutableStateOf("") }
    var showImportPassphrase by remember { mutableStateOf(false) }
    var importPassphrase by remember { mutableStateOf("") }
    var pendingEncryptedRaw by remember { mutableStateOf<String?>(null) }
    var scheduledList by remember { mutableStateOf<List<com.msgs.ndev.app.data.ScheduledSms>>(emptyList()) }
    var blockedNumbers by remember { mutableStateOf<List<String>>(emptyList()) }
    LaunchedEffect(Unit) {
        scheduledList = withContext(Dispatchers.IO) { ScheduledMessageStore(context).loadAll() }
    }
    var newBlockInput by remember { mutableStateOf("") }
    var showEditName by remember { mutableStateOf(false) }
    var nameDraft by remember(settings.profileName) { mutableStateOf(settings.profileName) }
    var tintDraft by remember(settings.liquidGlassTint) { mutableFloatStateOf(settings.liquidGlassTint) }

    val roleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        isDefault = repository.isDefaultSmsApp()
        scope.launch { canBlock = repository.canBlock() }
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        val json = repository.exportAllMessagesJson()
                        context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) } != null
                    }.getOrDefault(false)
                }
                Toast.makeText(
                    context,
                    if (ok) "Backup exported" else "Couldn't export backup",
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    val exportEncryptedLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val pass = exportPassphrase
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        val json = repository.exportAllMessagesJson()
                        val enc = CryptoBackup.encrypt(json, pass)
                        context.contentResolver.openOutputStream(uri)?.use { it.write(enc.toByteArray()) } != null
                    }.getOrDefault(false)
                }
                Toast.makeText(context, if (ok) "Encrypted backup exported" else "Couldn't export encrypted backup", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val raw = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    }.getOrNull()
                }
                if (raw == null) {
                    Toast.makeText(context, "Couldn't read backup file", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                if (CryptoBackup.isEncrypted(raw)) {
                    pendingEncryptedRaw = raw
                    showImportPassphrase = true
                    return@launch
                }
                val result = repository.importBackupJson(raw)
                when {
                    result == null -> Toast.makeText(context, "Invalid backup file", Toast.LENGTH_SHORT).show()
                    !repository.isDefaultSmsApp() -> Toast.makeText(
                        context,
                        "Set iMsgs as default SMS app to restore (${result.second} found)",
                        Toast.LENGTH_LONG,
                    ).show()
                    else -> Toast.makeText(
                        context,
                        "Imported ${result.first}, skipped ${result.second}",
                        Toast.LENGTH_LONG,
                    ).show()
                }
            }
        }
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = withContext(Dispatchers.IO) { onPersistProfilePhoto(uri) }
                if (saved != null) {
                    onUpdate { it.copy(profilePhotoUri = saved) }
                } else {
                    Toast.makeText(context, "Couldn't save profile picture", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isDefault = repository.isDefaultSmsApp()
                scope.launch {
                    canBlock = repository.canBlock()
                    if (showBlocked && canBlock) blockedNumbers = repository.getBlockedNumbers()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(showBlocked) {
        if (showBlocked) {
            canBlock = repository.canBlock()
            blockedNumbers = if (canBlock) {
                runCatching { repository.getBlockedNumbers() }.getOrDefault(emptyList())
            } else {
                emptyList()
            }
        }
    }

    BackHandler(enabled = showExportPassphrase || showImportPassphrase || showBlocked || showEditName || showKeywords || showScheduled) {
        when {
            showExportPassphrase -> showExportPassphrase = false
            showImportPassphrase -> showImportPassphrase = false
            showEditName -> showEditName = false
            showKeywords -> showKeywords = false
            showScheduled -> showScheduled = false
            showBlocked -> showBlocked = false
        }
    }

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val headerClearance = statusTop + 66.dp

    Box(modifier = Modifier.fillMaxSize().background(colors.groupedBackground)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .glasmioSource(backdrop)
                .background(colors.groupedBackground)
                .topBlur(headerClearance + 8.dp, colors.barBackdrop, colors.separator, soft = true),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal)),
                contentPadding = PaddingValues(top = headerClearance, bottom = navBottom + 36.dp, start = 16.dp, end = 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(colors.cardBackground)
                            .border(0.5.dp, colors.separator, RoundedCornerShape(20.dp)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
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
                                Text(settings.profileName.ifBlank { "Your profile" }, color = colors.label, style = MessagesType.headline, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("Tap avatar to change photo", color = colors.secondaryLabel, style = MessagesType.footnote)
                            }
                            Icon(Icons.Rounded.PhotoCamera, contentDescription = "Change photo", tint = colors.accent, modifier = Modifier.size(20.dp))
                        }
                        HairlineDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            TextButton(onClick = {
                                nameDraft = settings.profileName
                                showEditName = true
                            }) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, tint = colors.accent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (settings.profileName.isBlank()) "Set name" else "Edit name", color = colors.accent, style = MessagesType.caption)
                            }
                            if (settings.profilePhotoUri != null) {
                                TextButton(onClick = {
                                    onClearProfilePhoto()
                                    Toast.makeText(context, "Profile photo removed", Toast.LENGTH_SHORT).show()
                                }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = colors.destructive, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Remove photo", color = colors.destructive, style = MessagesType.caption)
                                }
                            }
                        }
                    }
                }

                item {
                    SettingsGroup("GLASS & LOOK") {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Glass tint (Clear ↔ Tinted)", color = colors.label, style = MessagesType.callout)
                                Text("${(tintDraft * 100).toInt()}%", color = colors.secondaryLabel, style = MessagesType.footnote)
                            }
                            Spacer(Modifier.height(6.dp))
                            Slider(
                                value = tintDraft,
                                onValueChange = { tintDraft = it },
                                onValueChangeFinished = {
                                    val clamped = tintDraft.coerceIn(0f, 1f)
                                    onUpdate { it.copy(liquidGlassTint = clamped) }
                                },
                                thumb = {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .glassShadow(CircleShape, blur = 5.dp, alpha = 0.22f, drop = 1.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                            .border(0.5.dp, colors.separator, CircleShape),
                                    )
                                },
                                track = { sliderState ->
                                    SliderDefaults.Track(
                                        sliderState = sliderState,
                                        drawStopIndicator = null,
                                        thumbTrackGapSize = 0.dp,
                                        modifier = Modifier.height(6.dp),
                                        colors = SliderDefaults.colors(
                                            activeTrackColor = colors.accent,
                                            inactiveTrackColor = colors.tertiaryBackground,
                                        ),
                                    )
                                },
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
                        HairlineDivider()
                        ToggleRow(
                            Icons.Rounded.LayersClear,
                            stringResource(R.string.settings_reduce_transparency),
                            stringResource(R.string.settings_reduce_transparency_sub),
                            settings.reduceTransparency,
                        ) {
                            onUpdate { s -> s.copy(reduceTransparency = it) }
                        }
                    }
                }

                item {
                    SettingsGroup("LAYOUT") {
                        SegmentRow(
                            icon = Icons.Rounded.PhoneAndroid,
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
                                    modifier = Modifier
                                        .clickable(role = Role.RadioButton) {
                                            if (!selected) {
                                                onUpdate { it.copy(appIcon = choice) }
                                                Toast.makeText(context, "Icon set to ${choice.label}", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        .semantics { this.selected = selected },
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(58.dp)
                                            .clip(RoundedCornerShape(17.dp))
                                            .border(
                                                width = if (selected) 2.dp else 0.dp,
                                                color = if (selected) colors.label else Color.Transparent,
                                                shape = RoundedCornerShape(17.dp),
                                            )
                                            .padding(4.dp)
                                            .clip(RoundedCornerShape(13.dp))
                                            .background(swatch)
                                            .border(0.75.dp, colors.separator, RoundedCornerShape(13.dp)),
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
                            onClick = {
                                val intent = repository.requestDefaultSmsIntent()
                                if (intent != null) {
                                    runCatching { roleLauncher.launch(intent) }
                                        .onFailure {
                                            Toast.makeText(context, "Couldn't open default SMS settings", Toast.LENGTH_SHORT).show()
                                        }
                                } else if (isDefault) {
                                    Toast.makeText(context, "iMsgs is already your default SMS app", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Default SMS selection isn't available here", Toast.LENGTH_SHORT).show()
                                }
                            },
                        )
                        HairlineDivider()
                        ToggleRow(Icons.Rounded.DoneAll, "Delivery reports", "Show Delivered under sent texts", settings.deliveryReports) {
                            onUpdate { s -> s.copy(deliveryReports = it) }
                        }
                        HairlineDivider()
                        ToggleRow(
                            Icons.Rounded.Lock,
                            stringResource(R.string.settings_app_lock),
                            stringResource(R.string.settings_app_lock_sub),
                            settings.biometricLockEnabled,
                        ) { enable ->
                            if (enable && !AppLock.canAuthenticate(context)) {
                                Toast.makeText(context, appLockUnavailableMsg, Toast.LENGTH_LONG).show()
                            } else {
                                onUpdate { s -> s.copy(biometricLockEnabled = enable) }
                            }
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
                            icon = Icons.Rounded.FilterAlt,
                            title = "Blocked keywords",
                            subtitle = if (settings.blockedKeywords.isEmpty()) "Silence spam words on-device"
                            else "${settings.blockedKeywords.size} active filters",
                            onClick = { showKeywords = true },
                        )
                        HairlineDivider()
                        ActionRow(
                            icon = Icons.Rounded.Schedule,
                            title = "Scheduled messages",
                            subtitle = if (scheduledList.isEmpty()) "None queued"
                            else "${scheduledList.size} pending",
                            onClick = {
                                scheduledList = ScheduledMessageStore(context).loadAll()
                                showScheduled = true
                            },
                        )
                        HairlineDivider()
                        ActionRow(
                            icon = Icons.Rounded.Notifications,
                            title = "Notifications",
                            subtitle = "Sounds, quick reply & OTP action",
                            onClick = {
                                val notifIntent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                val fallbackIntent = Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.parse("package:${context.packageName}"),
                                )
                                runCatching { context.startActivity(notifIntent) }
                                    .onFailure { runCatching { context.startActivity(fallbackIntent) } }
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
                    SettingsGroup("DATA & BACKUP") {
                        SegmentRow(
                            icon = Icons.Rounded.DeleteOutline,
                            title = "Auto-delete old messages",
                            subtitle = settings.retentionPolicy.label,
                            options = RetentionPolicy.entries,
                            selected = settings.retentionPolicy,
                            label = {
                                when (it) {
                                    RetentionPolicy.FOREVER -> "Off"
                                    RetentionPolicy.DAYS_30 -> "30d"
                                    RetentionPolicy.DAYS_90 -> "90d"
                                    RetentionPolicy.YEAR_1 -> "1y"
                                }
                            },
                            onSelect = { policy ->
                                onUpdate { it.copy(retentionPolicy = policy) }
                                if (policy != RetentionPolicy.FOREVER) {
                                    scope.launch {
                                        val removed = repository.pruneOldMessages(policy)
                                        if (removed > 0) {
                                            Toast.makeText(context, "Pruned $removed old messages", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            },
                        )
                        HairlineDivider()
                        ActionRow(
                            icon = Icons.Rounded.Upload,
                            title = "Export backup (JSON)",
                            subtitle = "Save messages locally to a file",
                            onClick = { exportBackupLauncher.launch("imsgs-backup.json") },
                        )
                        HairlineDivider()
                        ActionRow(
                            icon = Icons.Rounded.Lock,
                            title = "Export encrypted backup",
                            subtitle = "AES-256-GCM · passphrase protected (.imsgs)",
                            onClick = { exportPassphrase = ""; showExportPassphrase = true },
                        )
                        HairlineDivider()
                        ActionRow(
                            icon = Icons.Rounded.Download,
                            title = "Import backup (JSON)",
                            subtitle = "Restore missing SMS (skips duplicates)",
                            onClick = { importBackupLauncher.launch(arrayOf("application/json", "text/*")) },
                        )
                        HairlineDivider()
                        ActionRow(
                            icon = Icons.Rounded.SystemUpdate,
                            title = "Check for updates",
                            subtitle = "Current version ${BuildConfig.VERSION_NAME}",
                            onClick = onCheckForUpdates,
                        )
                    }
                }

                item {
                    Text(
                        "iMsgs ${BuildConfig.VERSION_NAME} · Kotlin + Compose\nGlasmio Liquid Glass (Apache 2.0) and Google Sans Flex (OFL 1.1).",
                        color = colors.secondaryLabel,
                        style = MessagesType.caption,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                }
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
            Text(stringResource(R.string.action_settings), color = colors.label, style = MessagesType.title1)
        }

        if (showKeywords) {
            AlertDialog(
                onDismissRequest = { showKeywords = false },
                containerColor = colors.cardBackground,
                titleContentColor = colors.label,
                textContentColor = colors.secondaryLabel,
                title = { Text("Blocked keywords", style = MessagesType.headline) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Incoming SMS containing these words stay silent.",
                            style = MessagesType.footnote,
                            color = colors.secondaryLabel,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.tertiaryBackground)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                            ) {
                                if (newKeywordInput.isEmpty()) {
                                    Text("e.g. casino, rummy", color = colors.tertiaryLabel, style = MessagesType.callout)
                                }
                                BasicTextField(
                                    value = newKeywordInput,
                                    onValueChange = { newKeywordInput = it },
                                    singleLine = true,
                                    textStyle = MessagesType.callout.copy(color = colors.label),
                                    cursorBrush = SolidColor(colors.accent),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            TextButton(onClick = {
                                val kw = newKeywordInput.trim()
                                if (kw.isNotEmpty()) {
                                    onUpdate { s ->
                                        if (s.blockedKeywords.any { it.equals(kw, ignoreCase = true) }) s
                                        else s.copy(blockedKeywords = s.blockedKeywords + kw)
                                    }
                                    newKeywordInput = ""
                                }
                            }) {
                                Text("Add", color = colors.accent)
                            }
                        }
                        if (settings.blockedKeywords.isEmpty()) {
                            Text("No keywords added yet.", style = MessagesType.footnote, color = colors.tertiaryLabel)
                        } else {
                            settings.blockedKeywords.forEach { kw ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(kw, color = colors.label, style = MessagesType.callout)
                                    TextButton(onClick = {
                                        onUpdate { s -> s.copy(blockedKeywords = s.blockedKeywords.filterNot { it == kw }) }
                                    }) {
                                        Text("Remove", color = colors.destructive)
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showKeywords = false }) { Text("Done", color = colors.accent) }
                },
            )
        }

        if (showScheduled) {
            AlertDialog(
                onDismissRequest = { showScheduled = false },
                containerColor = colors.cardBackground,
                titleContentColor = colors.label,
                textContentColor = colors.secondaryLabel,
                title = { Text("Scheduled messages", style = MessagesType.headline) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (scheduledList.isEmpty()) {
                            Text("No scheduled messages.", style = MessagesType.footnote, color = colors.secondaryLabel)
                        } else {
                            scheduledList.forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(colors.tertiaryBackground)
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "${item.address} · ${ScheduledMessageStore.formatScheduledTime(item.triggerAtMs)}",
                                            color = colors.label,
                                            style = MessagesType.caption,
                                            maxLines = 1,
                                        )
                                        Text(item.body, color = colors.secondaryLabel, style = MessagesType.footnote, maxLines = 1)
                                    }
                                    TextButton(onClick = {
                                        ScheduledMessageReceiver.cancel(context, item.id)
                                        ScheduledMessageReceiver.schedule(
                                            context,
                                            item.address,
                                            item.body,
                                            maxOf(item.triggerAtMs, System.currentTimeMillis()) + 60 * 60_000L,
                                            item.subscriptionId,
                                        )
                                        scheduledList = ScheduledMessageStore(context).loadAll()
                                    }) {
                                        Text("+1h", color = colors.accent)
                                    }
                                    TextButton(onClick = {
                                        ScheduledMessageReceiver.cancel(context, item.id)
                                        scheduledList = ScheduledMessageStore(context).loadAll()
                                    }) {
                                        Text("Cancel", color = colors.destructive)
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showScheduled = false }) { Text("Done", color = colors.accent) }
                },
            )
        }

        if (showExportPassphrase) {
            AlertDialog(
                onDismissRequest = { showExportPassphrase = false },
                containerColor = colors.cardBackground,
                titleContentColor = colors.label,
                textContentColor = colors.secondaryLabel,
                title = { Text("Encrypted backup", style = MessagesType.headline) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Enter a passphrase (8+ characters). You'll need it to restore this backup.", style = MessagesType.footnote, color = colors.secondaryLabel)
                        Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(colors.tertiaryBackground).padding(horizontal = 14.dp, vertical = 12.dp)) {
                            if (exportPassphrase.isEmpty()) Text("Passphrase", color = colors.tertiaryLabel, style = MessagesType.body)
                            BasicTextField(value = exportPassphrase, onValueChange = { exportPassphrase = it }, singleLine = true, visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(), textStyle = MessagesType.body.copy(color = colors.label), cursorBrush = SolidColor(colors.accent), modifier = Modifier.fillMaxWidth())
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (exportPassphrase.length < 8) {
                            Toast.makeText(context, "Use at least 8 characters", Toast.LENGTH_SHORT).show()
                        } else {
                            showExportPassphrase = false
                            exportEncryptedLauncher.launch("imsgs-backup.imsgs")
                        }
                    }) { Text("Export", color = colors.accent) }
                },
                dismissButton = { TextButton(onClick = { showExportPassphrase = false }) { Text("Cancel", color = colors.secondaryLabel) } },
            )
        }

        if (showImportPassphrase) {
            AlertDialog(
                onDismissRequest = { showImportPassphrase = false; pendingEncryptedRaw = null },
                containerColor = colors.cardBackground,
                titleContentColor = colors.label,
                textContentColor = colors.secondaryLabel,
                title = { Text("Encrypted backup", style = MessagesType.headline) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("This backup is encrypted. Enter its passphrase to restore.", style = MessagesType.footnote, color = colors.secondaryLabel)
                        Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(colors.tertiaryBackground).padding(horizontal = 14.dp, vertical = 12.dp)) {
                            if (importPassphrase.isEmpty()) Text("Passphrase", color = colors.tertiaryLabel, style = MessagesType.body)
                            BasicTextField(value = importPassphrase, onValueChange = { importPassphrase = it }, singleLine = true, visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(), textStyle = MessagesType.body.copy(color = colors.label), cursorBrush = SolidColor(colors.accent), modifier = Modifier.fillMaxWidth())
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val raw = pendingEncryptedRaw
                        if (raw == null) { showImportPassphrase = false; return@TextButton }
                        scope.launch {
                            val decrypted = withContext(Dispatchers.IO) { CryptoBackup.decrypt(raw, importPassphrase) }
                            if (decrypted == null) {
                                Toast.makeText(context, "Wrong passphrase", Toast.LENGTH_SHORT).show()
                                return@launch
                            }
                            showImportPassphrase = false
                            pendingEncryptedRaw = null
                            importPassphrase = ""
                            val result = repository.importBackupJson(decrypted)
                            when {
                                result == null -> Toast.makeText(context, "Invalid backup file", Toast.LENGTH_SHORT).show()
                                !repository.isDefaultSmsApp() -> Toast.makeText(context, "Set iMsgs as default SMS app to restore (${result.second} found)", Toast.LENGTH_LONG).show()
                                else -> Toast.makeText(context, "Imported ${result.first}, skipped ${result.second}", Toast.LENGTH_LONG).show()
                            }
                        }
                    }) { Text("Restore", color = colors.accent) }
                },
                dismissButton = { TextButton(onClick = { showImportPassphrase = false; pendingEncryptedRaw = null }) { Text("Cancel", color = colors.secondaryLabel) } },
            )
        }

        if (showEditName) {
            AlertDialog(
                onDismissRequest = { showEditName = false },
                containerColor = colors.cardBackground,
                title = { Text("Profile name", color = colors.label, style = MessagesType.headline) },
                text = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.tertiaryBackground)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        if (nameDraft.isEmpty()) {
                            Text("Your name", color = colors.secondaryLabel, style = MessagesType.body)
                        }
                        BasicTextField(
                            value = nameDraft,
                            onValueChange = { nameDraft = it },
                            singleLine = true,
                            textStyle = MessagesType.body.copy(color = colors.label),
                            cursorBrush = SolidColor(colors.accent),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditName = false }) { Text("Cancel", color = colors.secondaryLabel) }
                },
                confirmButton = {
                    TextButton(onClick = {
                        onUpdate { it.copy(profileName = nameDraft.trim()) }
                        showEditName = false
                    }) { Text("Save", color = colors.accent) }
                },
            )
        }

        if (showBlocked) {
            AlertDialog(
                onDismissRequest = { showBlocked = false },
                containerColor = colors.cardBackground,
                title = { Text("Blocked numbers", color = colors.label, style = MessagesType.headline) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (!canBlock) {
                            Text(
                                "Set Messages as your default SMS app to manage the shared system block list.",
                                color = colors.secondaryLabel,
                                style = MessagesType.subheadline,
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(colors.tertiaryBackground)
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                ) {
                                    if (newBlockInput.isEmpty()) {
                                        Text("Add number", color = colors.secondaryLabel, style = MessagesType.subheadline)
                                    }
                                    BasicTextField(
                                        value = newBlockInput,
                                        onValueChange = { newBlockInput = it },
                                        singleLine = true,
                                        textStyle = MessagesType.subheadline.copy(color = colors.label),
                                        cursorBrush = SolidColor(colors.accent),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                TextButton(
                                    enabled = newBlockInput.isNotBlank(),
                                    onClick = {
                                        val candidate = newBlockInput.trim()
                                        scope.launch {
                                            runCatching {
                                                repository.blockNumber(candidate)
                                                blockedNumbers = repository.getBlockedNumbers()
                                                newBlockInput = ""
                                            }.onFailure {
                                                Toast.makeText(context, "Couldn't block number", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                ) { Text("Block", color = if (newBlockInput.isNotBlank()) colors.accent else colors.tertiaryLabel) }
                            }
                            if (blockedNumbers.isEmpty()) {
                                Text("No blocked numbers.", color = colors.secondaryLabel, style = MessagesType.subheadline)
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 260.dp)
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    blockedNumbers.forEach { number ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                number,
                                                color = colors.label,
                                                style = MessagesType.callout,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f),
                                            )
                                            TextButton(onClick = {
                                                scope.launch {
                                                    runCatching {
                                                        repository.unblockNumber(number)
                                                        blockedNumbers = repository.getBlockedNumbers()
                                                    }.onFailure {
                                                        Toast.makeText(context, "Couldn't unblock number", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            }) { Text("Unblock", color = colors.accent) }
                                        }
                                    }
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
        modifier = Modifier.fillMaxWidth().clickable(role = Role.Switch) { onChange(!checked) }.padding(horizontal = 16.dp, vertical = 10.dp),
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
        modifier = Modifier.fillMaxWidth().clickable(role = Role.Button) { onClick() }.padding(horizontal = 16.dp, vertical = 12.dp),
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
    subtitle: String? = null,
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
                        .clickable(role = Role.Tab) { onSelect(option) }
                        .semantics { this.selected = active }
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        label(option),
                        color = if (active) colors.label else colors.secondaryLabel,
                        style = MessagesType.caption,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        if (subtitle != null) {
            Spacer(Modifier.height(6.dp))
            Text(subtitle, color = colors.secondaryLabel, style = MessagesType.caption)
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
