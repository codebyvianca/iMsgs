package com.msgs.ndev.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.res.Configuration
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.MarkChatRead
import androidx.compose.material.icons.rounded.MarkChatUnread
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Report
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.msgs.ndev.app.R
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.msgs.ndev.app.data.AppSettings
import com.msgs.ndev.app.data.BarLayout
import com.msgs.ndev.app.data.InboxSection
import com.msgs.ndev.app.data.InboxSnapshot
import com.msgs.ndev.app.data.LandscapeLayout
import com.msgs.ndev.app.data.MessagesRepository
import com.msgs.ndev.app.data.OtpItem
import com.msgs.ndev.app.data.Parsers
import com.msgs.ndev.app.data.ThreadItem
import com.msgs.ndev.app.data.TransactionItem
import com.msgs.ndev.app.ui.glass.AvatarView
import com.msgs.ndev.app.ui.glass.GlassIconButton
import com.msgs.ndev.app.ui.glass.GlasmioBackdrop
import com.msgs.ndev.app.ui.glass.LiquidGlassMenu
import com.msgs.ndev.app.ui.glass.LiquidTabBar
import com.msgs.ndev.app.ui.glass.MenuAction
import com.msgs.ndev.app.ui.glass.TabSpec
import com.msgs.ndev.app.ui.glass.glasmioSource
import com.msgs.ndev.app.ui.glass.liquidPress
import com.msgs.ndev.app.ui.glass.rememberGlasmioBackdrop
import com.msgs.ndev.app.ui.glass.safariGlassSurface
import com.msgs.ndev.app.ui.glass.topBlur
import com.msgs.ndev.app.ui.theme.MessagesTheme
import com.msgs.ndev.app.ui.theme.MessagesType
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxShell(
    settings: AppSettings,
    snapshot: InboxSnapshot,
    repository: MessagesRepository,
    section: InboxSection = InboxSection.CHATS,
    canPopSection: Boolean = false,
    onSelectSection: (InboxSection) -> Unit = {},
    onPopSection: () -> Unit = {},
    isDefaultSms: Boolean = true,
    onRequestDefaultSms: () -> Unit = {},
    onOpenThread: (ThreadItem, String?) -> Unit = { t, _ -> },
    onOpenCompose: () -> Unit,
    onOpenSettings: () -> Unit,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
) {
    val context = LocalContext.current
    val colors = MessagesTheme.colors
    val scope = rememberCoroutineScope()
    val backdrop = rememberGlasmioBackdrop()
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    var searchMode by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var menuExpanded by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }
    var sidebarOpen by remember(isLandscape, settings.showSidebarInLandscape) {
        mutableStateOf(isLandscape && settings.showSidebarInLandscape)
    }
    var actionThread by remember { mutableStateOf<ThreadItem?>(null) }
    var pendingSwipe by remember { mutableStateOf<Pair<ThreadItem, Boolean>?>(null) }
    var moneyPeriodDays by remember { mutableStateOf(30) }
    val moneyPeriodTxns = remember(snapshot.transactions, moneyPeriodDays) {
        val cutoffMs = System.currentTimeMillis() - moneyPeriodDays * 86_400_000L
        snapshot.transactions.filter { it.timestampMs >= cutoffMs }
    }
    val moneyReceived = remember(moneyPeriodTxns) {
        moneyPeriodTxns.filter { it.isCredit }.sumOf { Parsers.parseAmountValue(it.amount) }
    }
    val moneySpent = remember(moneyPeriodTxns) {
        moneyPeriodTxns.filterNot { it.isCredit }.sumOf { Parsers.parseAmountValue(it.amount) }
    }
    val listState = rememberLazyListState()

    BackHandler(enabled = actionThread != null || menuExpanded || searchMode || canPopSection || section != InboxSection.CHATS) {
        when {
            actionThread != null -> actionThread = null
            menuExpanded -> menuExpanded = false
            searchMode -> {
                searchQuery = ""
                searchMode = false
            }
            canPopSection -> onPopSection()
            section != InboxSection.CHATS -> onSelectSection(InboxSection.CHATS)
        }
    }

    val isScrolled by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 80 }
    }
    var manuallyExpanded by remember { mutableStateOf(false) }
    val shrunk = (isScrolled && !searchMode && !manuallyExpanded) &&
        (if (isLandscape) settings.landscapeLayout == LandscapeLayout.COMPACT else settings.barLayout == BarLayout.COMPACT || isScrolled)

    val unreadCount = remember(snapshot.threads) { snapshot.threads.count { it.unreadCount > 0 } }
    val tabs = remember(unreadCount) {
        listOf(
            TabSpec("Chats", Icons.Rounded.ChatBubbleOutline, Icons.Rounded.ChatBubble),
            TabSpec("Unread", Icons.Rounded.MarkChatUnread, Icons.Rounded.MarkChatUnread, badge = unreadCount),
            TabSpec("Money", Icons.Rounded.AccountBalanceWallet, Icons.Rounded.AccountBalanceWallet),
            TabSpec("Codes", Icons.Rounded.Key, Icons.Rounded.Key),
        )
    }
    val selectedTabIdx = when (section) {
        InboxSection.CHATS -> 0
        InboxSection.UNREAD -> 1
        InboxSection.MONEY -> 2
        InboxSection.CODES -> 3
        else -> 0
    }

    val effectiveTopBar = if (isLandscape) settings.landscapeLayout == LandscapeLayout.TOP else settings.barLayout == BarLayout.TOP
    val effectiveVertical = isLandscape && settings.landscapeLayout == LandscapeLayout.VERTICAL

    val visibleThreads = remember(snapshot, section, searchQuery) {
        val base = when (section) {
            InboxSection.CHATS -> snapshot.threads
            InboxSection.UNREAD -> snapshot.threads.filter { it.unreadCount > 0 }
            InboxSection.ARCHIVED -> snapshot.archived
            InboxSection.SPAM -> snapshot.spam
            else -> snapshot.threads
        }
        val q = searchQuery.trim()
        if (q.isEmpty()) base
        else (snapshot.threads + snapshot.archived + snapshot.spam)
            .distinctBy { it.normalizedAddress }
            .filter { t ->
            t.senderName.contains(q, ignoreCase = true) ||
                t.address.contains(q, ignoreCase = true) ||
                t.lastMessage.contains(q, ignoreCase = true) ||
                snapshot.messagesByAddress[t.normalizedAddress].orEmpty().any { it.body.contains(q, ignoreCase = true) }
        }
    }
    val pinnedThreads = remember(visibleThreads, section, searchQuery) {
        if (section == InboxSection.CHATS && searchQuery.isBlank()) visibleThreads.filter { it.prefs.pinned } else emptyList()
    }
    val nonPinnedThreads = remember(visibleThreads, pinnedThreads) {
        if (pinnedThreads.isEmpty()) visibleThreads else visibleThreads.filterNot { it.prefs.pinned }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Row(modifier = Modifier.fillMaxSize()) {
            AnimatedVisibility(
                visible = isLandscape && sidebarOpen,
                enter = slideInHorizontally { -it } + fadeIn(),
                exit = slideOutHorizontally { -it } + fadeOut(),
            ) {
                LandscapeSidebar(
                    settings = settings,
                    repository = repository,
                    section = section,
                    unreadCount = unreadCount,
                    archivedCount = snapshot.archived.size,
                    spamCount = snapshot.spam.size,
                    onSelect = onSelectSection,
                    onOpenSettings = onOpenSettings,
                    onCollapse = { sidebarOpen = false },
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                val topContentPad = if (effectiveTopBar) 132.dp else 96.dp
                val bottomContentPad = if (effectiveTopBar || effectiveVertical) 32.dp else 112.dp
                val endContentPad = if (effectiveVertical) 78.dp else 0.dp

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .glasmioSource(backdrop)
                        .background(colors.background)
                        .topBlur(if (effectiveTopBar) 118.dp else 64.dp, colors.barBackdrop, colors.separator, soft = !effectiveTopBar),
                ) {
                    PullToRefreshBox(
                        isRefreshing = isRefreshing,
                        onRefresh = {
                            scope.launch {
                                isRefreshing = true
                                repository.sync()
                                isRefreshing = false
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        if (snapshot.loading) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = colors.accent, strokeWidth = 2.5.dp)
                            }
                        } else {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(top = topContentPad, bottom = bottomContentPad, end = endContentPad),
                            ) {
                                item(key = "header") {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp)
                                            .padding(bottom = 12.dp),
                                    ) {
                                        Text(
                                            text = when (section) {
                                                InboxSection.CHATS -> "Messages"
                                                else -> section.label
                                            },
                                            color = colors.label,
                                            style = MessagesType.largeTitle,
                                        )
                                        Text(
                                            text = when (section) {
                                                InboxSection.CHATS -> if (unreadCount == 0) "All caught up" else "$unreadCount unread"
                                                InboxSection.UNREAD -> if (unreadCount == 0) "Nothing waiting" else "$unreadCount waiting"
                                                InboxSection.MONEY -> "From your bank texts"
                                                InboxSection.CODES -> "Active one-time codes"
                                                InboxSection.ARCHIVED -> "${snapshot.archived.size} archived"
                                                InboxSection.SPAM -> "${snapshot.spam.size} spam"
                                            },
                                            color = colors.secondaryLabel,
                                            style = MessagesType.subheadline,
                                        )
                                    }
                                }

                                if (!isDefaultSms) {
                                    item(key = "default_sms_banner") {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp)
                                                .padding(bottom = 12.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(colors.accentContainer)
                                                .border(0.75.dp, colors.accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                                                .clickable { onRequestDefaultSms() }
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(colors.accent),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    Icons.Rounded.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = colors.onAccent,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Set as default SMS app",
                                                    color = colors.label,
                                                    style = MessagesType.headline,
                                                )
                                                Text(
                                                    text = "Tap to send, receive, and manage texts here.",
                                                    color = colors.secondaryLabel,
                                                    style = MessagesType.footnote,
                                                )
                                            }
                                            Text(
                                                text = "Set",
                                                color = colors.accent,
                                                style = MessagesType.callout.copy(fontWeight = FontWeight.SemiBold),
                                            )
                                        }
                                    }
                                }

                                if (searchMode) {
                                    item(key = "search_bar") {
                                        InlineSearchRow(
                                            query = searchQuery,
                                            onQueryChange = { searchQuery = it },
                                            onClose = {
                                                searchQuery = ""
                                                searchMode = false
                                            },
                                        )
                                    }
                                }

                                if (section == InboxSection.CHATS && snapshot.activeOtps.isNotEmpty() && !searchMode) {
                                    item(key = "otps_strip") {
                                        OtpStrip(snapshot.activeOtps) { otp ->
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText("OTP", otp.code))
                                            Toast.makeText(context, "Copied ${otp.code}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }

                                if (pinnedThreads.isNotEmpty()) {
                                    item(key = "pinned_cards") {
                                        PinnedCardsShelf(
                                            pinned = pinnedThreads,
                                            repository = repository,
                                            onOpen = { t -> onOpenThread(t, null) },
                                            onLongPress = { actionThread = it },
                                        )
                                    }
                                }

                                when (section) {
                                    InboxSection.MONEY -> {
                                        item(key = "money_summary") {
                                            MoneySummaryCard(
                                                selectedDays = moneyPeriodDays,
                                                received = moneyReceived,
                                                spent = moneySpent,
                                                count = moneyPeriodTxns.size,
                                                onSelectDays = { moneyPeriodDays = it },
                                            )
                                        }
                                        if (moneyPeriodTxns.isEmpty()) {
                                            item {
                                                EmptyHint(
                                                    if (snapshot.transactions.isEmpty()) {
                                                        "No bank transactions detected yet."
                                                    } else {
                                                        "No transactions in the selected period."
                                                    },
                                                )
                                            }
                                        } else {
                                            itemsIndexed(moneyPeriodTxns, key = { _, t -> t.id }) { idx, txn ->
                                                TransactionRow(txn, showDivider = idx < moneyPeriodTxns.lastIndex)
                                            }
                                        }
                                    }

                                    InboxSection.CODES -> {
                                        if (snapshot.activeOtps.isEmpty()) {
                                            item { EmptyHint("No active one-time codes.") }
                                        } else {
                                            items(snapshot.activeOtps, key = { "${it.code}_${it.timestampMs}" }) { otp ->
                                                Box(Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
                                                    OtpCardFull(otp) {
                                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                        cm.setPrimaryClip(ClipData.newPlainText("OTP", otp.code))
                                                        Toast.makeText(context, "Copied ${otp.code}", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    else -> {
                                        if (nonPinnedThreads.isEmpty()) {
                                            item {
                                                EmptyHint(
                                                    when {
                                                        searchQuery.isNotBlank() -> "No matches for \"$searchQuery\"."
                                                        section == InboxSection.UNREAD -> "You're all caught up."
                                                        section == InboxSection.ARCHIVED -> "No archived conversations."
                                                        section == InboxSection.SPAM -> "No spam conversations."
                                                        else -> "No conversations yet."
                                                    },
                                                )
                                            }
                                        } else {
                                            itemsIndexed(nonPinnedThreads, key = { _, t -> t.normalizedAddress }) { idx, thread ->
                                                val haptics = LocalHapticFeedback.current
                                                val dismissState = rememberSwipeToDismissBoxState()
                                                LaunchedEffect(dismissState.currentValue) {
                                                    when (dismissState.currentValue) {
                                                        SwipeToDismissBoxValue.StartToEnd -> {
                                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            pendingSwipe = thread to false
                                                            dismissState.snapTo(SwipeToDismissBoxValue.Settled)
                                                        }
                                                        SwipeToDismissBoxValue.EndToStart -> {
                                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            pendingSwipe = thread to true
                                                            dismissState.snapTo(SwipeToDismissBoxValue.Settled)
                                                        }
                                                        SwipeToDismissBoxValue.Settled -> Unit
                                                    }
                                                }
                                                SwipeToDismissBox(
                                                    state = dismissState,
                                                    enableDismissFromStartToEnd = true,
                                                    enableDismissFromEndToStart = true,
                                                    backgroundContent = {
                                                        val value = dismissState.dismissDirection
                                                        val bg = when (value) {
                                                            SwipeToDismissBoxValue.StartToEnd -> colors.accent.copy(alpha = 0.22f)
                                                            SwipeToDismissBoxValue.EndToStart -> colors.destructive.copy(alpha = 0.22f)
                                                            SwipeToDismissBoxValue.Settled -> colors.background
                                                        }
                                                        val icon = if (value == SwipeToDismissBoxValue.EndToStart) Icons.Rounded.DeleteOutline else Icons.Rounded.Archive
                                                        val tint = if (value == SwipeToDismissBoxValue.EndToStart) colors.destructive else colors.accent
                                                        if (value != SwipeToDismissBoxValue.Settled) {
                                                            Box(
                                                                modifier = Modifier.fillMaxSize().background(bg).padding(horizontal = 20.dp),
                                                                contentAlignment = if (value == SwipeToDismissBoxValue.EndToStart) Alignment.CenterEnd else Alignment.CenterStart,
                                                            ) {
                                                                Icon(icon, contentDescription = if (value == SwipeToDismissBoxValue.EndToStart) "Delete" else "Archive", tint = tint, modifier = Modifier.size(22.dp))
                                                            }
                                                        }
                                                    },
                                                ) {
                                                    ThreadListRow(
                                                        thread = thread,
                                                        repository = repository,
                                                        showDivider = idx < nonPinnedThreads.lastIndex,
                                                        onClick = {
                                                            val matchId = if (searchQuery.isNotBlank()) BubbleUtils.findMatchId(snapshot.messagesByAddress[thread.normalizedAddress].orEmpty(), searchQuery) else null
                                                            onOpenThread(thread, matchId)
                                                        },
                                                        onLongPress = { actionThread = thread },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(start = 12.dp, end = if (effectiveVertical) 82.dp else 12.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (isLandscape && !sidebarOpen) {
                        GlassIconButton(Icons.Rounded.Menu, "Sidebar", backdrop, onClick = { sidebarOpen = true })
                    }
                    if (effectiveTopBar) {
                        FloatingToolbarCluster(
                            tabs = tabs,
                            selectedIdx = selectedTabIdx,
                            backdrop = backdrop,
                            shrunk = shrunk,
                            compact = true,
                            onSelectTab = {
                                onSelectSection(
                                    when (it) {
                                        0 -> InboxSection.CHATS
                                        1 -> InboxSection.UNREAD
                                        2 -> InboxSection.MONEY
                                        else -> InboxSection.CODES
                                    },
                                )
                            },
                            onExpand = { manuallyExpanded = true },
                            onMenu = { menuExpanded = true },
                            onCompose = onOpenCompose,
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                        GlassIconButton(
                            Icons.Rounded.Search,
                            "Search",
                            backdrop,
                            onClick = { searchMode = !searchMode },
                        )
                        GlassIconButton(
                            Icons.Rounded.MoreHoriz,
                            "Actions",
                            backdrop,
                            onClick = { menuExpanded = true },
                        )
                        if (!effectiveVertical) {
                            GlassIconButton(Icons.Rounded.Settings, "Settings", backdrop, onClick = onOpenSettings)
                        }
                    }
                }

                if (effectiveVertical) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(end = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        LiquidTabBar(
                            tabs = tabs,
                            selectedIndex = selectedTabIdx,
                            backdrop = backdrop,
                            vertical = true,
                            compact = true,
                            onSelect = {
                                onSelectSection(
                                    when (it) {
                                        0 -> InboxSection.CHATS
                                        1 -> InboxSection.UNREAD
                                        2 -> InboxSection.MONEY
                                        else -> InboxSection.CODES
                                    },
                                )
                            },
                        )
                        GlassIconButton(
                            Icons.Rounded.Add,
                            "New message",
                            backdrop,
                            size = 48.dp,
                            elevated = true,
                            tintOverride = colors.accent,
                            onClick = onOpenCompose,
                        )
                    }
                } else if (!effectiveTopBar) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        FloatingToolbarCluster(
                            tabs = tabs,
                            selectedIdx = selectedTabIdx,
                            backdrop = backdrop,
                            shrunk = shrunk,
                            compact = settings.barLayout == BarLayout.COMPACT,
                            onSelectTab = {
                                manuallyExpanded = false
                                onSelectSection(
                                    when (it) {
                                        0 -> InboxSection.CHATS
                                        1 -> InboxSection.UNREAD
                                        2 -> InboxSection.MONEY
                                        else -> InboxSection.CODES
                                    },
                                )
                            },
                            onExpand = { manuallyExpanded = true },
                            onMenu = { menuExpanded = true },
                            onCompose = onOpenCompose,
                        )
                    }
                }

                LiquidGlassMenu(
                    expanded = menuExpanded,
                    onDismiss = { menuExpanded = false },
                    backdrop = backdrop,
                    alignment = if (effectiveTopBar) Alignment.TopEnd else Alignment.BottomCenter,
                    anchorOrigin = if (effectiveTopBar) TransformOrigin(0.9f, 0f) else TransformOrigin(0.5f, 1f),
                    actions = listOf(
                        MenuAction("Search messages", Icons.Rounded.Search) { searchMode = true },
                        MenuAction("Mark all read", Icons.Rounded.MarkChatRead) { scope.launch { repository.markAllRead() } },
                        MenuAction("Archived", Icons.Rounded.Archive, trailing = "${snapshot.archived.size}") {
                            onSelectSection(InboxSection.ARCHIVED)
                        },
                        MenuAction("Spam", Icons.Rounded.Report, trailing = "${snapshot.spam.size}") {
                            onSelectSection(InboxSection.SPAM)
                        },
                        MenuAction("Settings", Icons.Rounded.Settings, onClick = onOpenSettings),
                    ),
                )

                pendingSwipe?.let { (swipedThread, isDelete) ->
                    AlertDialog(
                        onDismissRequest = { pendingSwipe = null },
                        containerColor = colors.cardBackground,
                        titleContentColor = colors.label,
                        textContentColor = colors.secondaryLabel,
                        title = {
                            Text(if (isDelete) "Delete this chat?" else "Archive this chat?", style = MessagesType.headline)
                        },
                        text = {
                            Text(
                                if (isDelete) {
                                    "\"${swipedThread.senderName}\" will be permanently deleted. This can't be undone."
                                } else {
                                    "\"${swipedThread.senderName}\" will move to Archived. You can unarchive it anytime."
                                },
                                style = MessagesType.callout,
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                pendingSwipe = null
                                scope.launch {
                                    if (isDelete) repository.deleteThread(swipedThread.address, swipedThread.nativeThreadId)
                                    else repository.setArchived(swipedThread.address, true)
                                }
                            }) {
                                Text(
                                    if (isDelete) "Delete" else "Archive",
                                    color = if (isDelete) colors.destructive else colors.accent,
                                )
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { pendingSwipe = null }) {
                                Text("Cancel", color = colors.secondaryLabel)
                            }
                        },
                    )
                }

                val selected = actionThread
                if (selected != null) {
                    LiquidGlassMenu(
                        expanded = true,
                        onDismiss = { actionThread = null },
                        backdrop = backdrop,
                        alignment = Alignment.Center,
                        anchorOrigin = TransformOrigin(0.5f, 0.5f),
                        actions = listOf(
                            MenuAction(
                                if (selected.prefs.pinned) "Unpin" else "Pin to top",
                                Icons.Rounded.PushPin,
                            ) { scope.launch { repository.setPinned(selected.address, !selected.prefs.pinned) } },
                            MenuAction(
                                if (selected.unreadCount > 0) "Mark as read" else "Mark as unread",
                                if (selected.unreadCount > 0) Icons.Rounded.MarkChatRead else Icons.Rounded.MarkChatUnread,
                            ) {
                                scope.launch {
                                    if (selected.unreadCount > 0) repository.markRead(selected.address, selected.nativeThreadId)
                                    else repository.markUnread(selected.address)
                                }
                            },
                            MenuAction(
                                if (selected.prefs.muted) "Unmute" else "Mute",
                                Icons.Rounded.NotificationsOff,
                            ) { scope.launch { repository.setMuted(selected.address, !selected.prefs.muted) } },
                            MenuAction(
                                if (selected.prefs.archived) "Unarchive" else "Archive",
                                Icons.Rounded.Archive,
                            ) { scope.launch { repository.setArchived(selected.address, !selected.prefs.archived) } },
                            MenuAction(
                                "Delete",
                                Icons.Rounded.DeleteOutline,
                                destructive = true,
                            ) { scope.launch { repository.deleteThread(selected.address, selected.nativeThreadId) } },
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingToolbarCluster(
    tabs: List<TabSpec>,
    selectedIdx: Int,
    backdrop: GlasmioBackdrop,
    shrunk: Boolean,
    compact: Boolean,
    onSelectTab: (Int) -> Unit,
    onExpand: () -> Unit,
    onMenu: () -> Unit,
    onCompose: () -> Unit,
) {
    val colors = MessagesTheme.colors
    val height by animateDpAsState(
        targetValue = if (shrunk) 40.dp else if (compact) 48.dp else 56.dp,
        animationSpec = if (colors.reducedMotion) tween(0) else spring(dampingRatio = 0.80f, stiffness = 420f),
        label = "toolbar_height",
    )
    if (shrunk) {
        Row(
            modifier = Modifier
                .height(height)
                .liquidPress(reducedMotion = colors.reducedMotion)
                .safariGlassSurface(backdrop, CircleShape, colors, shadowBlur = 16.dp, cornerRadiusDp = 22f)
                .clickable { onExpand() }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(tabs[selectedIdx].selectedIcon, contentDescription = tabs[selectedIdx].label, tint = colors.accent, modifier = Modifier.size(17.dp))
            Text(tabs[selectedIdx].label, color = colors.label, style = MessagesType.headline.copy(fontSize = 14.sp))
            Icon(
                Icons.Rounded.MoreHoriz,
                contentDescription = "Actions",
                tint = colors.secondaryLabel,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onMenu() }
                    .padding(4.dp)
                    .size(18.dp),
            )
        }
        return
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        LiquidTabBar(
            tabs = tabs,
            selectedIndex = selectedIdx,
            backdrop = backdrop,
            compact = compact,
            onSelect = onSelectTab,
        )
        GlassIconButton(
            Icons.Rounded.Add,
            "New message",
            backdrop,
            size = if (compact) 48.dp else 56.dp,
            elevated = true,
            tintOverride = colors.accent,
            onClick = onCompose,
        )
    }
}

@Composable
private fun LandscapeSidebar(
    settings: AppSettings,
    repository: MessagesRepository,
    section: InboxSection,
    unreadCount: Int,
    archivedCount: Int,
    spamCount: Int,
    onSelect: (InboxSection) -> Unit,
    onOpenSettings: () -> Unit,
    onCollapse: () -> Unit,
) {
    val colors = MessagesTheme.colors
    Row(modifier = Modifier.width(232.dp).fillMaxHeight()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(colors.groupedBackground)
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(14.dp),
        ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AvatarView(
                name = settings.profileName.ifBlank { "Me" },
                photoUri = settings.profilePhotoUri,
                repository = repository,
                size = 38.dp,
                tintBackground = colors.accentContainer,
                tintForeground = colors.accent,
            )
            Text(
                text = settings.profileName.ifBlank { "Messages" },
                color = colors.label,
                style = MessagesType.headline,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(
                Icons.Rounded.Close,
                contentDescription = "Hide sidebar",
                tint = colors.secondaryLabel,
                modifier = Modifier.size(20.dp).clickable { onCollapse() },
            )
        }

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
        ) {
            val items = listOf(
                Triple(InboxSection.CHATS, Icons.Rounded.ChatBubble, 0),
                Triple(InboxSection.UNREAD, Icons.Rounded.MarkChatUnread, unreadCount),
                Triple(InboxSection.CODES, Icons.Rounded.Key, 0),
                Triple(InboxSection.MONEY, Icons.Rounded.AccountBalanceWallet, 0),
                Triple(InboxSection.ARCHIVED, Icons.Rounded.Archive, archivedCount),
                Triple(InboxSection.SPAM, Icons.Rounded.Report, spamCount),
            )
            items.forEach { (sec, icon, count) ->
                val selected = sec == section
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) colors.accentContainer else Color.Transparent)
                        .clickable { onSelect(sec) }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(icon, contentDescription = null, tint = if (selected) colors.accent else colors.secondaryLabel, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        sec.label,
                        color = if (selected) colors.accent else colors.label,
                        style = MessagesType.callout.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal),
                        modifier = Modifier.weight(1f),
                    )
                    if (count > 0) {
                        Text(count.toString(), color = colors.secondaryLabel, style = MessagesType.caption)
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onOpenSettings() }
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Settings, contentDescription = null, tint = colors.secondaryLabel, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Text("Settings", color = colors.label, style = MessagesType.callout)
        }
        }
        Box(modifier = Modifier.width(0.5.dp).fillMaxHeight().background(colors.separator))
    }
}

@Composable
private fun PinnedCardsShelf(
    pinned: List<ThreadItem>,
    repository: MessagesRepository,
    onOpen: (ThreadItem) -> Unit,
    onLongPress: (ThreadItem) -> Unit,
) {
    val colors = MessagesTheme.colors
    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Text(
            "PINNED",
            color = colors.secondaryLabel,
            style = MessagesType.caption.copy(letterSpacing = 0.6.sp),
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(pinned, key = { it.normalizedAddress }) { thread ->
                var lifted by remember { mutableStateOf(false) }
                val scale by animateFloatAsState(
                    targetValue = if (lifted && !colors.reducedMotion) 1.05f else 1f,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 460f),
                    label = "pin_lift",
                )
                val accent = contactAccentColor(thread.senderName)
                Column(
                    modifier = Modifier
                        .width(104.dp)
                        .graphicsLayer { scaleX = scale; scaleY = scale }
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.cardBackground)
                        .border(0.5.dp, colors.separator, RoundedCornerShape(18.dp))
                        .combinedClickable(
                            onClick = { lifted = false; onOpen(thread) },
                            onLongClick = { lifted = true; onLongPress(thread) },
                        )
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AvatarView(
                        name = thread.senderName,
                        photoUri = thread.photoUri,
                        repository = repository,
                        size = 52.dp,
                        tintBackground = accent.copy(alpha = 0.22f),
                        tintForeground = accent,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        thread.senderName,
                        color = colors.label,
                        style = MessagesType.caption,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun OtpStrip(otps: List<OtpItem>, onCopy: (OtpItem) -> Unit) {
    val colors = MessagesTheme.colors
    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Text(
            "CODES",
            color = colors.secondaryLabel,
            style = MessagesType.caption.copy(letterSpacing = 0.6.sp),
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(otps, key = { "${it.code}_${it.timestampMs}" }) { otp ->
                OtpCardFull(otp, compact = true, onCopy = { onCopy(otp) })
            }
        }
    }
}

@Composable
private fun OtpCardFull(otp: OtpItem, compact: Boolean = false, onCopy: () -> Unit) {
    val colors = MessagesTheme.colors
    val leftMin = ((otp.expiresAtMs - System.currentTimeMillis()) / 60_000L).coerceAtLeast(0L)
    Column(
        modifier = Modifier
            .then(if (compact) Modifier.width(174.dp) else Modifier.fillMaxWidth())
            .liquidPress(reducedMotion = colors.reducedMotion)
            .clip(RoundedCornerShape(16.dp))
            .background(colors.cardBackground)
            .border(0.5.dp, colors.separator, RoundedCornerShape(16.dp))
            .clickable { onCopy() }
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Rounded.Key, contentDescription = null, tint = colors.accent, modifier = Modifier.size(14.dp))
            Text(otp.serviceName, color = colors.label, style = MessagesType.caption, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.height(6.dp))
        Text(otp.code, color = colors.accent, style = MessagesType.otpCode, maxLines = 1)
        Spacer(Modifier.height(2.dp))
        Text(
            if (leftMin < 1) "Expires soon · tap to copy" else "$leftMin min left · tap to copy",
            color = colors.secondaryLabel,
            style = MessagesType.caption.copy(fontWeight = FontWeight.Normal),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ThreadListRow(
    thread: ThreadItem,
    repository: MessagesRepository,
    showDivider: Boolean,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
) {
    val colors = MessagesTheme.colors
    val unread = thread.unreadCount > 0
    val accent = contactAccentColor(thread.senderName)
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(onClick = onClick, onLongClick = onLongPress)
                .padding(start = 6.dp, end = 16.dp, top = 11.dp, bottom = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.width(16.dp), contentAlignment = Alignment.Center) {
                if (unread) {
                    Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(colors.accent))
                }
            }
            AvatarView(
                name = thread.senderName,
                photoUri = thread.photoUri,
                repository = repository,
                size = 48.dp,
                tintBackground = accent.copy(alpha = if (colors.isDark) 0.24f else 0.16f),
                tintForeground = accent,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = thread.senderName,
                        color = colors.label,
                        style = MessagesType.headline.copy(fontWeight = if (unread) FontWeight.Bold else FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (thread.prefs.muted) {
                        Icon(Icons.Rounded.NotificationsOff, contentDescription = null, tint = colors.tertiaryLabel, modifier = Modifier.size(14.dp).padding(end = 3.dp))
                    }
                    if (thread.prefs.pinned) {
                        Icon(Icons.Rounded.PushPin, contentDescription = null, tint = colors.accent, modifier = Modifier.size(14.dp).padding(end = 3.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = formatRowTime(thread.timestampMs),
                        color = if (unread) colors.accent else colors.secondaryLabel,
                        style = MessagesType.footnote,
                    )
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.tertiaryLabel, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    val preview = when {
                        thread.prefs.draft.isNotBlank() -> "Draft: ${thread.prefs.draft.replace('\n', ' ')}"
                        thread.lastMessage.isNotBlank() -> thread.lastMessage
                        thread.lastHasMedia -> "Photo"
                        else -> ""
                    }
                    Text(
                        text = preview,
                        color = if (thread.prefs.draft.isNotBlank()) colors.destructive else if (unread) colors.label else colors.secondaryLabel,
                        style = MessagesType.subheadline,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (thread.unreadCount > 0) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .background(colors.accent, CircleShape)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (thread.unreadCount > 99) "99+" else thread.unreadCount.toString(),
                                color = colors.onAccent,
                                style = MessagesType.caption.copy(fontSize = 11.sp),
                            )
                        }
                    }
                }
            }
        }
        if (showDivider) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 82.dp)
                    .height(0.5.dp)
                    .background(colors.separator),
            )
        }
    }
}

@Composable
private fun TransactionRow(txn: TransactionItem, showDivider: Boolean) {
    val colors = MessagesTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (txn.isCredit) colors.green.copy(alpha = 0.16f) else colors.destructive.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (txn.isCredit) Icons.Rounded.SouthWest else Icons.Rounded.NorthEast,
                    contentDescription = null,
                    tint = if (txn.isCredit) colors.green else colors.destructive,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(if (txn.isCredit) "Received" else "Spent", color = colors.label, style = MessagesType.headline)
                Text("${txn.accountLabel} · ${txn.category}", color = colors.secondaryLabel, style = MessagesType.footnote, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(10.dp))
            Text(
                "${if (txn.isCredit) "+" else "−"}₹${txn.amount}",
                color = if (txn.isCredit) colors.green else colors.label,
                style = MessagesType.tabularAmount,
            )
        }
        if (showDivider) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 68.dp)
                    .height(0.5.dp)
                    .background(colors.separator),
            )
        }
    }
}

@Composable
private fun InlineSearchRow(query: String, onQueryChange: (String) -> Unit, onClose: () -> Unit) {
    val colors = MessagesTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(colors.tertiaryBackground)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.secondaryLabel, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) Text("Search names, numbers, messages", color = colors.secondaryLabel, style = MessagesType.callout)
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MessagesType.callout.copy(color = colors.label),
                cursorBrush = SolidColor(colors.accent),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Icon(
            Icons.Rounded.Close,
            contentDescription = "Close search",
            tint = colors.secondaryLabel,
            modifier = Modifier.size(19.dp).clickable { onClose() },
        )
    }
}

@Composable
private fun MoneySummaryCard(
    selectedDays: Int,
    received: Double,
    spent: Double,
    count: Int,
    onSelectDays: (Int) -> Unit,
) {
    val colors = MessagesTheme.colors
    val net = received - spent
    val periods = listOf(
        1 to stringResource(R.string.money_period_day),
        7 to stringResource(R.string.money_period_week),
        30 to stringResource(R.string.money_period_month),
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 12.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(colors.cardBackground)
            .border(0.75.dp, colors.separator, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colors.tertiaryBackground)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            periods.forEach { (days, label) ->
                val selected = selectedDays == days
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (selected) colors.cardBackground else Color.Transparent)
                        .clickable { onSelectDays(days) }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        color = if (selected) colors.label else colors.secondaryLabel,
                        style = MessagesType.footnote.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val amountStyle = MessagesType.tabularAmount.copy(fontSize = 14.5.sp, lineHeight = 18.sp)
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.money_received), color = colors.secondaryLabel, style = MessagesType.caption, maxLines = 1)
                Text(
                    text = "+${Parsers.formatInr(received)}",
                    color = colors.green,
                    style = amountStyle,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.money_spent), color = colors.secondaryLabel, style = MessagesType.caption, maxLines = 1)
                Text(
                    text = "−${Parsers.formatInr(spent)}",
                    color = colors.destructive,
                    style = amountStyle,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text(stringResource(R.string.money_net), color = colors.secondaryLabel, style = MessagesType.caption, maxLines = 1)
                val prefix = if (net >= 0) "+" else "−"
                Text(
                    text = "$prefix${Parsers.formatInr(kotlin.math.abs(net))}",
                    color = colors.label,
                    style = amountStyle,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Text(
            text = if (count == 1) "1 transaction" else "$count transactions",
            color = colors.tertiaryLabel,
            style = MessagesType.caption,
        )
    }
}

@Composable
private fun EmptyHint(text: String) {
    val colors = MessagesTheme.colors
    Box(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 56.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = colors.secondaryLabel, style = MessagesType.body)
    }
}

private fun formatRowTime(ms: Long): String {
    val now = Calendar.getInstance()
    val cal = Calendar.getInstance().apply { timeInMillis = ms }
    val sameDay = now.get(Calendar.YEAR) == cal.get(Calendar.YEAR) &&
        now.get(Calendar.DAY_OF_YEAR) == cal.get(Calendar.DAY_OF_YEAR)
    if (sameDay) return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(ms))
    val yesterday = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
    if (yesterday.get(Calendar.YEAR) == cal.get(Calendar.YEAR) &&
        yesterday.get(Calendar.DAY_OF_YEAR) == cal.get(Calendar.DAY_OF_YEAR)
    ) return "Yesterday"
    return SimpleDateFormat("dd/MM", Locale.getDefault()).format(Date(ms))
}
