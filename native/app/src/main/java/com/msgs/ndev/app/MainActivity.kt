package com.msgs.ndev.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.graphics.toArgb
import com.msgs.ndev.app.data.MessagesRepository
import com.msgs.ndev.app.data.Parsers
import com.msgs.ndev.app.data.SettingsStore
import com.msgs.ndev.app.data.ThreadItem
import com.msgs.ndev.app.ui.screens.ComposeSheet
import com.msgs.ndev.app.ui.screens.ConversationScreen
import com.msgs.ndev.app.ui.screens.InboxShell
import com.msgs.ndev.app.ui.screens.OnboardingScreens
import com.msgs.ndev.app.ui.screens.SettingsScreen
import com.msgs.ndev.app.ui.screens.contactAccentColor
import com.msgs.ndev.app.ui.theme.MessagesTheme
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

            var activeThreadAddress by remember { mutableStateOf<String?>(null) }
            var showSettings by remember { mutableStateOf(false) }
            var showCompose by remember { mutableStateOf(false) }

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
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        add(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }.filter {
                    ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
                }
                if (wanted.isNotEmpty()) permLauncher.launch(wanted.toTypedArray())
            }

            LaunchedEffect(Unit) {
                repository.sync()
            }

            LaunchedEffect(pendingDeepLinkAddress.value) {
                pendingDeepLinkAddress.value?.let { addr ->
                    activeThreadAddress = addr
                    showSettings = false
                    pendingDeepLinkAddress.value = null
                }
            }

            BackHandler(enabled = showSettings || activeThread != null) {
                when {
                    showSettings -> showSettings = false
                    activeThread != null -> activeThreadAddress = null
                }
            }

            DisposableEffect(Unit) {
                repository.startObserving { scope.launch { repository.sync() } }
                onDispose { repository.stopObserving() }
            }

            val statusTint = activeThread?.let { contactAccentColor(it.senderName) }
            ProvideMessagesTheme(
                themeMode = settings.themeMode,
                glassStyle = settings.glassStyle,
                liquidGlassTint = settings.liquidGlassTint,
                reduceMotionPref = settings.reduceMotion,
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

                when {
                    !settings.onboardingDone -> OnboardingScreens(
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

                    showSettings -> SettingsScreen(
                        settings = settings,
                        repository = repository,
                        onUpdate = settingsStore::update,
                        onPersistProfilePhoto = settingsStore::persistProfilePhoto,
                        onClearProfilePhoto = settingsStore::clearProfilePhoto,
                        onReplayWelcome = {
                            showSettings = false
                            settingsStore.update { it.copy(onboardingDone = false) }
                        },
                        onBack = { showSettings = false },
                    )

                    activeThread != null -> ConversationScreen(
                        thread = activeThread,
                        messages = snapshot.messagesByAddress[activeThread.normalizedAddress].orEmpty(),
                        repository = repository,
                        deliveryReports = settings.deliveryReports,
                        onBack = { activeThreadAddress = null },
                    )

                    else -> InboxShell(
                        settings = settings,
                        snapshot = snapshot,
                        repository = repository,
                        onOpenThread = { activeThreadAddress = it.address },
                        onOpenCompose = { showCompose = true },
                        onOpenSettings = { showSettings = true },
                        onUpdateSettings = settingsStore::update,
                    )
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
