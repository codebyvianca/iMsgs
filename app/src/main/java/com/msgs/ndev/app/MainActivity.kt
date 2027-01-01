package com.msgs.ndev.app

import android.Manifest
import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Telephony
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import android.widget.Toast
import com.msgs.ndev.app.data.InboxSection
import com.msgs.ndev.app.data.MessagesRepository
import com.msgs.ndev.app.data.Parsers
import com.msgs.ndev.app.data.SectionBackStack
import com.msgs.ndev.app.data.SettingsStore
import com.msgs.ndev.app.data.ThreadItem
import com.msgs.ndev.app.updater.UpdateController
import com.msgs.ndev.app.updater.UpdateRepository
import com.msgs.ndev.app.updater.UpdateSheet
import com.msgs.ndev.app.ui.glass.glasmioSource
import com.msgs.ndev.app.ui.glass.rememberGlasmioBackdrop
import com.msgs.ndev.app.ui.glass.safariGlassSurface
import com.msgs.ndev.app.ui.screens.ComposeSheet
import com.msgs.ndev.app.ui.screens.ConversationScreen
import com.msgs.ndev.app.ui.screens.InboxShell
import com.msgs.ndev.app.ui.screens.OnboardingScreens
import com.msgs.ndev.app.ui.screens.SettingsScreen
import com.msgs.ndev.app.ui.screens.contactAccentColor
import com.msgs.ndev.app.ui.theme.MessagesTheme
import com.msgs.ndev.app.ui.theme.MessagesType
import com.msgs.ndev.app.ui.theme.ProvideMessagesTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var settingsStore: SettingsStore
    private lateinit var repository: MessagesRepository
    private var pendingDeepLinkAddress = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        settingsStore = SettingsStore(this)
        repository = MessagesRepository(this, settingsStore)
        handleIncomingIntent(intent) { addr -> pendingDeepLinkAddress.value = addr }

        setContent {
            val settings by settingsStore.settings.collectAsState()
            val snapshot by repository.snapshot.collectAsState()
            val scope = rememberCoroutineScope()
            val updateController = remember { UpdateController(this, UpdateRepository(this), scope) }
            val updateState by updateController.state.collectAsState()

            var activeThreadAddress by remember { mutableStateOf<String?>(null) }
            var highlightMessageId by remember { mutableStateOf<String?>(null) }
            var sectionStack by remember { mutableStateOf(listOf(InboxSection.CHATS)) }
            var showSettings by remember { mutableStateOf(false) }
            var showCompose by remember { mutableStateOf(false) }
            var isDefaultSms by remember { mutableStateOf(DefaultSmsApp.isDefault(this)) }
            var dismissedDefaultSmsPrompt by remember { mutableStateOf(false) }
            var appLocked by remember { mutableStateOf(settingsStore.settings.value.biometricLockEnabled) }
            val lifecycleOwner = LocalLifecycleOwner.current

            fun triggerUnlock() {
                if (!settings.biometricLockEnabled || !AppLock.canAuthenticate(this)) {
                    appLocked = false
                    return
                }
                AppLock.authenticate(
                    context = this,
                    title = getString(R.string.app_lock_prompt_title),
                    subtitle = getString(R.string.app_lock_prompt_subtitle),
                    onSuccess = { appLocked = false },
                    onError = {},
                )
            }

            val roleLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.StartActivityForResult(),
            ) {
                isDefaultSms = DefaultSmsApp.isDefault(this)
                if (isDefaultSms) scope.launch { repository.sync() }
            }

            fun promptDefaultSms() {
                val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val rm = getSystemService(RoleManager::class.java)
                    if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_SMS)) {
                        rm.createRequestRoleIntent(RoleManager.ROLE_SMS)
                    } else null
                } else {
                    Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT).apply {
                        putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, packageName)
                    }
                }
                if (intent != null) runCatching { roleLauncher.launch(intent) }
            }

            val activeThread = remember(activeThreadAddress, snapshot) {
                val addr = activeThreadAddress ?: return@remember null
                val norm = Parsers.normalizeAddress(addr)
                (snapshot.threads + snapshot.archived + snapshot.spam).firstOrNull { it.normalizedAddress == norm }
                    ?: ThreadItem(
                        address = addr,
                        normalizedAddress = norm,
                        nativeThreadId = "",
                        senderName = addr,
                        photoUri = null,
                        lastMessage = "",
                        lastHasMedia = false,
                        timestampMs = System.currentTimeMillis(),
                        unreadCount = 0,
                        isKnownContact = false,
                    )
            }

            val permLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions(),
            ) {
                scope.launch { repository.sync() }
            }

            fun requestRuntimePermissions() {
                val wanted = buildList {
                    add(Manifest.permission.READ_SMS)
                    add(Manifest.permission.RECEIVE_SMS)
                    add(Manifest.permission.SEND_SMS)
                    add(Manifest.permission.READ_CONTACTS)
                    add(Manifest.permission.READ_PHONE_STATE)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        add(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }.filter {
                    ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
                }
                if (wanted.isNotEmpty()) permLauncher.launch(wanted.toTypedArray())
            }

            LaunchedEffect(Unit) {
                updateController.cleanupOldApks()
                repository.hydrateFromCache()
                repository.sync()
                repository.pruneOldMessages(settings.retentionPolicy)
                updateController.checkForUpdates(manual = false)
            }

            LaunchedEffect(pendingDeepLinkAddress.value) {
                pendingDeepLinkAddress.value?.let { addr ->
                    activeThreadAddress = addr
                    showSettings = false
                    pendingDeepLinkAddress.value = null
                }
            }

            val showDefaultPrompt = settings.onboardingDone && !isDefaultSms && !dismissedDefaultSmsPrompt
            BackHandler(enabled = showDefaultPrompt || showCompose || showSettings || activeThread != null) {
                when {
                    showDefaultPrompt -> dismissedDefaultSmsPrompt = true
                    showCompose -> showCompose = false
                    showSettings -> showSettings = false
                    activeThread != null -> activeThreadAddress = null
                }
            }

            DisposableEffect(activeThread?.normalizedAddress) {
                ActiveConversationManager.setActive(activeThread?.normalizedAddress)
                onDispose { ActiveConversationManager.setActive(null) }
            }

            DisposableEffect(lifecycleOwner) {
                repository.startObserving { scope.launch { repository.sync() } }
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_RESUME -> {
                            val nowDefault = DefaultSmsApp.isDefault(this@MainActivity)
                            if (nowDefault != isDefaultSms) {
                                isDefaultSms = nowDefault
                                if (nowDefault) scope.launch { repository.sync() }
                            }
                            if (appLocked && settingsStore.settings.value.biometricLockEnabled) {
                                triggerUnlock()
                            }
                            updateController.onResume()
                        }
                        Lifecycle.Event.ON_STOP -> {
                            if (settingsStore.settings.value.biometricLockEnabled) {
                                appLocked = true
                            }
                        }
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                    repository.stopObserving()
                }
            }

            val statusTint = activeThread?.let { contactAccentColor(it.senderName) }
            ProvideMessagesTheme(
                themeMode = settings.themeMode,
                liquidGlassTint = settings.liquidGlassTint,
                reduceMotionPref = settings.reduceMotion,
                reduceTransparency = settings.reduceTransparency,
                statusTintColor = statusTint,
            ) {
                val dark = MessagesTheme.colors.isDark
                val view = LocalView.current
                val orientation = LocalConfiguration.current.orientation
                val barTint = statusTint?.copy(alpha = if (dark) 0.18f else 0.10f)?.toArgb()
                    ?: android.graphics.Color.TRANSPARENT
                SideEffect {
                    val controller = WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = !dark
                    controller.isAppearanceLightNavigationBars = !dark
                }
                LaunchedEffect(dark, barTint, orientation) {
                    enableEdgeToEdge(
                        statusBarStyle = if (dark) SystemBarStyle.dark(barTint) else SystemBarStyle.light(barTint, barTint),
                        navigationBarStyle = if (dark) {
                            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                        },
                    )
                }

                val promptBackdrop = rememberGlasmioBackdrop()
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .glasmioSource(promptBackdrop)
                        .background(MessagesTheme.colors.background),
                ) {
                val screenKey = when {
                    !settings.onboardingDone -> "onboarding"
                    showSettings -> "settings"
                    activeThread != null -> "chat_${activeThread.normalizedAddress}"
                    else -> "inbox"
                }
                val reducedMotion = MessagesTheme.colors.reducedMotion
                AnimatedContent(
                    targetState = screenKey,
                    transitionSpec = {
                        val ms = if (reducedMotion) 0 else 180
                        fadeIn(tween(ms)) togetherWith fadeOut(tween(ms))
                    },
                    label = "root_screen_transition",
                ) { key ->
                when {
                    key == "onboarding" -> OnboardingScreens(
                        settings = settings,
                        repository = repository,
                        onUpdateSettings = settingsStore::update,
                        onPersistProfilePhoto = settingsStore::persistProfilePhoto,
                        onRequestPermissions = { requestRuntimePermissions() },
                        onFinish = {
                            settingsStore.update { it.copy(onboardingDone = true) }
                            scope.launch { repository.sync() }
                        },
                    )

                    key == "settings" -> SettingsScreen(
                        settings = settings,
                        repository = repository,
                        onUpdate = settingsStore::update,
                        onPersistProfilePhoto = settingsStore::persistProfilePhoto,
                        onClearProfilePhoto = settingsStore::clearProfilePhoto,
                        onReplayWelcome = {
                            showSettings = false
                            settingsStore.update { it.copy(onboardingDone = false) }
                        },
                        onCheckForUpdates = {
                            updateController.checkForUpdates(
                                manual = true,
                                onUpToDate = {
                                    Toast.makeText(this@MainActivity, "You're on the latest version (${BuildConfig.VERSION_NAME})", Toast.LENGTH_SHORT).show()
                                },
                                onFailure = { msg ->
                                    Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
                                },
                            )
                        },
                        onBack = { showSettings = false },
                    )

                    key.startsWith("chat_") && activeThread != null -> ConversationScreen(
                        thread = activeThread,
                        messages = snapshot.messagesByAddress[activeThread.normalizedAddress].orEmpty(),
                        repository = repository,
                        deliveryReports = settings.deliveryReports,
                        preferredSimId = settings.preferredSimId,
                        onSelectSim = { subId -> settingsStore.update { it.copy(preferredSimId = subId) } },
                        highlightMessageId = highlightMessageId,
                        onBack = { activeThreadAddress = null; highlightMessageId = null },
                    )

                    else -> InboxShell(
                        settings = settings,
                        snapshot = snapshot,
                        repository = repository,
                        section = SectionBackStack.current(sectionStack),
                        canPopSection = sectionStack.size > 1,
                        onSelectSection = { target -> sectionStack = SectionBackStack.push(sectionStack, target) },
                        onPopSection = { sectionStack = SectionBackStack.pop(sectionStack) },
                        isDefaultSms = isDefaultSms,
                        onRequestDefaultSms = { promptDefaultSms() },
                        onOpenThread = { thread, msgId -> activeThreadAddress = thread.address; highlightMessageId = msgId },
                        onOpenCompose = { showCompose = true },
                        onOpenSettings = { showSettings = true },
                        onUpdateSettings = settingsStore::update,
                    )
                }
                }

                if (showCompose) {
                    ComposeSheet(
                        contacts = snapshot.contacts,
                        repository = repository,
                        onDismiss = { showCompose = false },
                        onPick = { address, _ ->
                            showCompose = false
                            activeThreadAddress = address
                        },
                    )
                }
                }

                if (settings.onboardingDone && !isDefaultSms && !dismissedDefaultSmsPrompt) {
                    val colors = MessagesTheme.colors
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(100f)
                            .background(colors.scrim)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { dismissedDefaultSmsPrompt = true },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(horizontal = 24.dp)
                                .fillMaxWidth()
                                .safariGlassSurface(promptBackdrop, RoundedCornerShape(28.dp), colors, elevated = true, shadowBlur = 28.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {},
                                )
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(colors.accent),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.Sms,
                                    contentDescription = null,
                                    tint = colors.onAccent,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                            Text(
                                text = stringResource(R.string.default_sms_title),
                                color = colors.label,
                                style = MessagesType.title2,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = stringResource(R.string.default_sms_body),
                                color = colors.secondaryLabel,
                                style = MessagesType.callout,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(colors.tertiaryBackground)
                                        .clickable { dismissedDefaultSmsPrompt = true },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = stringResource(R.string.default_sms_later),
                                        color = colors.label,
                                        style = MessagesType.callout.copy(fontWeight = FontWeight.Medium),
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(colors.accent)
                                        .clickable { promptDefaultSms() },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = stringResource(R.string.default_sms_set),
                                        color = colors.onAccent,
                                        style = MessagesType.callout.copy(fontWeight = FontWeight.SemiBold),
                                    )
                                }
                            }
                        }
                    }
                }

                if (appLocked && settings.biometricLockEnabled) {
                    val colors = MessagesTheme.colors
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(200f)
                            .background(colors.background)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { triggerUnlock() },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(horizontal = 32.dp)
                                .fillMaxWidth()
                                .safariGlassSurface(promptBackdrop, RoundedCornerShape(28.dp), colors, elevated = true, shadowBlur = 24.dp)
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(colors.accentContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = colors.accent, modifier = Modifier.size(30.dp))
                            }
                            Text(stringResource(R.string.app_lock_prompt_title), color = colors.label, style = MessagesType.title2)
                            Text(
                                stringResource(R.string.app_lock_prompt_subtitle),
                                color = colors.secondaryLabel,
                                style = MessagesType.callout,
                                textAlign = TextAlign.Center,
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.accent)
                                    .clickable { triggerUnlock() },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    stringResource(R.string.app_lock_unlock),
                                    color = colors.onAccent,
                                    style = MessagesType.callout.copy(fontWeight = FontWeight.SemiBold),
                                )
                            }
                        }
                    }
                }
                if (!appLocked) {
                    UpdateSheet(
                        state = updateState,
                        onUpdate = { release -> updateController.startUpdate(release) },
                        onOpenPermissionSettings = {
                            runCatching { startActivity(updateController.unknownSourcesSettingsIntent()) }
                        },
                        onDismiss = { updateController.dismissForSession() },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent) { addr -> pendingDeepLinkAddress.value = addr }
    }

    private fun handleIncomingIntent(intent: Intent?, onAddress: (String) -> Unit) {
        if (intent == null) return
        val data = intent.data
        if (data != null && data.scheme in setOf("sms", "smsto", "mms", "mmsto")) {
            val addr = data.schemeSpecificPart?.substringBefore("?")?.let { android.net.Uri.decode(it) }
            if (!addr.isNullOrBlank()) {
                onAddress(addr)
                return
            }
        }
        intent.getStringExtra(SmsReceiver.EXTRA_SENDER)?.takeIf { it.isNotBlank() }?.let(onAddress)
    }
}
