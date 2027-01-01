package com.msgs.ndev.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PersonAddAlt1
import androidx.compose.material.icons.rounded.Report
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.msgs.ndev.app.R
import androidx.compose.ui.unit.sp
import com.msgs.ndev.app.ScheduledMessageReceiver
import com.msgs.ndev.app.SimManager
import com.msgs.ndev.app.data.MessageItem
import com.msgs.ndev.app.data.ScheduledMessageStore
import com.msgs.ndev.app.data.ScheduledSms
import com.msgs.ndev.app.data.MessagesRepository
import com.msgs.ndev.app.data.Parsers
import com.msgs.ndev.app.data.ThreadItem
import com.msgs.ndev.app.ui.glass.AvatarView
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.ime
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import com.msgs.ndev.app.ui.glass.GlassIconButton
import com.msgs.ndev.app.ui.glass.LiquidGlassMenu
import com.msgs.ndev.app.ui.glass.MenuAction
import com.msgs.ndev.app.ui.glass.glasmioSource
import com.msgs.ndev.app.ui.glass.liquidPress
import com.msgs.ndev.app.ui.glass.rememberGlasmioBackdrop
import com.msgs.ndev.app.ui.glass.safariGlassSurface
import com.msgs.ndev.app.ui.glass.topBlur
import com.msgs.ndev.app.ui.theme.MessagesTheme
import com.msgs.ndev.app.ui.theme.MessagesType
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val avatarPalette = listOf(
    Color(0xFF4B6850),
    Color(0xFF6B8068),
    Color(0xFF8C6B4E),
    Color(0xFF5C6B73),
    Color(0xFF7D6268),
    Color(0xFF9A7B4F),
)

fun contactAccentColor(name: String): Color = avatarPalette[kotlin.math.abs(name.hashCode()) % avatarPalette.size]

@Composable
fun ConversationScreen(
    thread: ThreadItem,
    messages: List<MessageItem>,
    repository: MessagesRepository,
    deliveryReports: Boolean,
    preferredSimId: Int? = null,
    onSelectSim: (Int) -> Unit = {},
    highlightMessageId: String? = null,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val colors = MessagesTheme.colors
    val scope = rememberCoroutineScope()
    val backdrop = rememberGlasmioBackdrop()
    val activeSims = remember { mutableStateOf<List<com.msgs.ndev.app.SimInfo>>(emptyList()) }
    var selectedSimId by remember(preferredSimId) {
        mutableStateOf(preferredSimId)
    }
    var scheduledItems by remember(thread.normalizedAddress) {
        mutableStateOf<List<ScheduledSms>>(emptyList())
    }
    LaunchedEffect(thread.normalizedAddress) {
        val loadedSims = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            SimManager.activeSims(context)
        }
        activeSims.value = loadedSims
        selectedSimId = SimManager.resolveSubscriptionId(preferredSimId, loadedSims)
        scheduledItems = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            ScheduledMessageStore(context).forAddress(thread.address)
        }
    }
    val listState = rememberLazyListState()
    var highlightedId by remember(thread.normalizedAddress, highlightMessageId) { mutableStateOf(highlightMessageId) }
    LaunchedEffect(messages, highlightMessageId) {
        val target = highlightMessageId ?: return@LaunchedEffect
        val idx = BubbleUtils.indexOfMessageId(messages, target)
        if (idx >= 0) {
            runCatching { listState.animateScrollToItem(idx) }
            kotlinx.coroutines.delay(2600L)
            highlightedId = null
        }
    }
    var draft by remember(thread.normalizedAddress) { mutableStateOf(thread.prefs.draft) }
    var attachments by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var showMenu by remember { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }
    var selectedMessage by remember { mutableStateOf<MessageItem?>(null) }
    var isBlocked by remember(thread.address) { mutableStateOf(false) }
    var replyTo by remember(thread.normalizedAddress) { mutableStateOf<MessageItem?>(null) }

    fun withReply(raw: String): String {
        val quoted = replyTo?.body?.trim()?.take(120)?.takeIf { it.isNotEmpty() } ?: return raw
        return if (raw.isBlank()) "\"$quoted\"" else "\"$quoted\" —\n$raw"
    }
    var pendingSendText by remember { mutableStateOf<String?>(null) }
    var pendingSendMedia by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var pendingSendJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    val density = LocalDensity.current
    var composerHeightDp by remember { mutableStateOf(96.dp) }

    fun dispatchSend(text: String, media: List<Uri>) {
        scope.launch {
            runCatching {
                if (media.isNotEmpty()) repository.sendMms(thread.address, text.ifBlank { null }, media)
                else repository.sendSms(thread.address, text, deliveryReports, selectedSimId)
                repository.sync()
            }.onFailure {
                Toast.makeText(context, "Couldn't send message", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val contactPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickContact()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                    if (c.moveToFirst()) {
                        val name = c.getString(c.getColumnIndexOrThrow(android.provider.ContactsContract.Contacts.DISPLAY_NAME))
                        val id = c.getString(c.getColumnIndexOrThrow(android.provider.ContactsContract.Contacts._ID))
                        val hasPhone = c.getInt(c.getColumnIndexOrThrow(android.provider.ContactsContract.Contacts.HAS_PHONE_NUMBER)) > 0
                        val number = if (hasPhone) {
                            context.contentResolver.query(
                                android.provider.ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                                arrayOf(android.provider.ContactsContract.CommonDataKinds.Phone.NUMBER),
                                "${android.provider.ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                                arrayOf(id),
                                null,
                            )?.use { pc -> if (pc.moveToFirst()) pc.getString(0) else null }
                        } else null
                        if (!name.isNullOrBlank()) {
                            val snippet = if (!number.isNullOrBlank()) "$name ($number)" else name
                            draft = if (draft.isBlank()) snippet else "$draft $snippet"
                        }
                    }
                }
            }
        }
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(3)) { uris ->
        attachments = uris.take(3)
    }

    LaunchedEffect(thread.normalizedAddress) {
        repository.markRead(thread.address, thread.nativeThreadId)
        isBlocked = repository.isBlocked(thread.address)
    }

    BackHandler(enabled = showScheduleDialog || selectedMessage != null || showMenu) {
        when {
            showScheduleDialog -> showScheduleDialog = false
            selectedMessage != null -> selectedMessage = null
            else -> showMenu = false
        }
    }

    DisposableEffect(thread.normalizedAddress) {
        onDispose {
            val unsent = pendingSendText?.takeIf { it.isNotBlank() }
            pendingSendJob?.cancel()
            repository.saveDraft(thread.address, unsent ?: draft)
        }
    }

    val isPhone = remember(thread.address) { Regex("""^\+?[\d\s\-()]{7,}$""").matches(thread.address) }
    val lastSentId = remember(messages) { messages.firstOrNull { it.isMe }?.id }
    val tintColor = contactAccentColor(thread.senderName)

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .glasmioSource(backdrop)
                .background(colors.background)
                .topBlur(88.dp, colors.barBackdrop, colors.separator, soft = true),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                reverseLayout = true,
                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = 112.dp,
                    bottom = composerHeightDp + 12.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                itemsIndexed(messages, key = { _, m -> m.id }) { idx, msg ->
                    val newer = messages.getOrNull(idx - 1)
                    val older = messages.getOrNull(idx + 1)
                    val isLastInGroup = !BubbleUtils.canGroup(msg, newer)
                    val isFirstInGroup = !BubbleUtils.canGroup(older, msg)
                    val scam = !msg.isMe && Parsers.isSuspicious(msg.body, msg.address, thread.isKnownContact)

                    MessageRow(
                        msg = msg,
                        isFirst = isFirstInGroup,
                        isLast = isLastInGroup,
                        highlighted = msg.id == highlightedId,
                        showDelivered = msg.delivered && msg.id == lastSentId,
                        simLabel = if (isLastInGroup) SimManager.labelForSubscriptionId(msg.subscriptionId, activeSims.value) else null,
                        scamWarning = scam,
                        onLongPress = { selectedMessage = msg },
                        onSwipeReply = { replyTo = msg },
                        onRetry = if (msg.failed) {
                            {
                                scope.launch {
                                    repository.deleteMessage(msg.id)
                                    dispatchSend(msg.body, emptyList())
                                }
                            }
                        } else null,
                    )
                    val showDate = older == null || !sameDay(msg.timestampMs, older.timestampMs)
                    if (showDate) {
                        DateSeparator(msg.timestampMs)
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GlassIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "Back", backdrop, onClick = onBack)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .safariGlassSurface(backdrop, CircleShape, colors, shadowBlur = 12.dp, cornerRadiusDp = 24f)
                    .padding(start = 6.dp, end = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AvatarView(
                    name = thread.senderName,
                    photoUri = thread.photoUri,
                    repository = repository,
                    size = 36.dp,
                    tintBackground = tintColor.copy(alpha = 0.22f),
                    tintForeground = tintColor,
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(thread.senderName, color = colors.label, style = MessagesType.headline, maxLines = 1)
                    if (thread.senderName != thread.address) {
                        Text(thread.address, color = colors.secondaryLabel, style = MessagesType.caption, maxLines = 1)
                    }
                }
            }
            if (isPhone) {
                GlassIconButton(
                    icon = Icons.Rounded.Call,
                    contentDescription = "Call",
                    backdrop = backdrop,
                    onClick = {
                        runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${thread.address}"))) }
                    },
                )
            }
            Box {
                GlassIconButton(Icons.Rounded.MoreHoriz, "More options", backdrop, onClick = { showMenu = true })
                LiquidGlassMenu(
                    expanded = showMenu,
                    onDismiss = { showMenu = false },
                    backdrop = backdrop,
                    anchorOrigin = TransformOrigin(1f, 0f),
                    alignment = Alignment.TopEnd,
                    actions = listOf(
                        MenuAction(
                            label = if (thread.prefs.muted) "Unmute" else "Mute",
                            icon = if (thread.prefs.muted) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                            onClick = { scope.launch { repository.setMuted(thread.address, !thread.prefs.muted) } },
                        ),
                        MenuAction(
                            label = if (thread.prefs.spam) "Not spam" else "Report spam",
                            icon = Icons.Rounded.Report,
                            onClick = {
                                scope.launch {
                                    repository.setSpam(thread.address, !thread.prefs.spam)
                                    if (!thread.prefs.spam) onBack()
                                }
                            },
                        ),
                        MenuAction(
                            label = if (isBlocked) "Unblock" else "Block",
                            icon = Icons.Rounded.Block,
                            destructive = !isBlocked,
                            onClick = {
                                scope.launch {
                                    if (!repository.canBlock()) {
                                        Toast.makeText(context, "Set iMsgs as default SMS app to block", Toast.LENGTH_SHORT).show()
                                        return@launch
                                    }
                                    if (isBlocked) repository.unblockNumber(thread.address)
                                    else {
                                        repository.blockNumber(thread.address)
                                        onBack()
                                    }
                                }
                            },
                        ),
                        MenuAction(
                            label = "Share contact",
                            icon = Icons.Rounded.PersonAddAlt1,
                            onClick = { contactPicker.launch(null) },
                        ),
                        MenuAction(
                            label = "Schedule draft",
                            icon = Icons.Rounded.Schedule,
                            onClick = {
                                if (draft.isBlank()) {
                                    Toast.makeText(context, "Type a message first to schedule it", Toast.LENGTH_SHORT).show()
                                } else {
                                    showScheduleDialog = true
                                }
                            },
                        ),
                        MenuAction(
                            label = "Copy number",
                            icon = Icons.Rounded.ContentCopy,
                            onClick = { copyText(context, thread.address) },
                        ),
                        MenuAction(
                            label = "Delete conversation",
                            icon = Icons.Rounded.DeleteOutline,
                            destructive = true,
                            onClick = {
                                scope.launch {
                                    repository.deleteThread(thread.address, thread.nativeThreadId)
                                    onBack()
                                }
                            },
                        ),
                    ),
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .onSizeChanged { composerHeightDp = with(density) { it.height.toDp() } }
                .windowInsetsPadding(WindowInsets.navigationBars)
                .imePadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            if (attachments.isNotEmpty()) {
                Text(
                    text = "${attachments.size} photo${if (attachments.size == 1) "" else "s"} attached — tap to clear",
                    color = colors.accent,
                    style = MessagesType.footnote,
                    modifier = Modifier
                        .padding(start = 12.dp, bottom = 6.dp)
                        .clickable { attachments = emptyList() },
                )
            }
            replyTo?.let { quoted ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.cardBackground)
                        .border(0.5.dp, colors.separator, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Reply, contentDescription = null, tint = colors.accent, modifier = Modifier.size(16.dp))
                    Text(quoted.body, color = colors.secondaryLabel, style = MessagesType.caption, modifier = Modifier.weight(1f), maxLines = 1)
                    Text(
                        "✕",
                        color = colors.secondaryLabel,
                        style = MessagesType.callout,
                        modifier = Modifier.clip(CircleShape).clickable { replyTo = null }.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
            if (scheduledItems.isNotEmpty()) {
                val first = scheduledItems.first()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.cardBackground)
                        .border(0.5.dp, colors.separator, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = colors.accent, modifier = Modifier.size(16.dp))
                    Text(
                        text = if (scheduledItems.size == 1) {
                            "${ScheduledMessageStore.formatScheduledTime(first.triggerAtMs)} · ${first.body}"
                        } else {
                            "${scheduledItems.size} scheduled · next ${ScheduledMessageStore.formatScheduledTime(first.triggerAtMs)}"
                        },
                        color = colors.label,
                        style = MessagesType.caption,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                    )
                    Text(
                        text = "Cancel",
                        color = colors.destructive,
                        style = MessagesType.caption,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                ScheduledMessageReceiver.cancel(context, first.id)
                                scheduledItems = ScheduledMessageStore(context).forAddress(thread.address)
                            }
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
            if (activeSims.value.size >= 2) {
                Row(
                    modifier = Modifier.padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    activeSims.value.forEach { sim ->
                        val active = sim.subscriptionId == selectedSimId
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (active) colors.accentContainer else colors.cardBackground)
                                .border(0.5.dp, if (active) colors.accent else colors.separator, CircleShape)
                                .clickable {
                                    selectedSimId = sim.subscriptionId
                                    onSelectSim(sim.subscriptionId)
                                }
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                Icons.Rounded.SimCard,
                                contentDescription = null,
                                tint = if (active) colors.accent else colors.secondaryLabel,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = sim.label,
                                color = if (active) colors.label else colors.secondaryLabel,
                                style = MessagesType.caption,
                            )
                        }
                    }
                }
            }
            val queuedText = pendingSendText
            if (queuedText != null || pendingSendMedia.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.accentContainer)
                        .border(0.75.dp, colors.accent.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.sending_in_3s),
                        color = colors.label,
                        style = MessagesType.footnote.copy(fontWeight = FontWeight.Medium),
                    )
                    Text(
                        text = stringResource(R.string.action_undo),
                        color = colors.accent,
                        style = MessagesType.callout.copy(fontWeight = FontWeight.SemiBold),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                pendingSendJob?.cancel()
                                pendingSendJob = null
                                draft = pendingSendText.orEmpty()
                                attachments = pendingSendMedia
                                pendingSendText = null
                                pendingSendMedia = emptyList()
                            }
                            .padding(horizontal = 10.dp, vertical = 2.dp),
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GlassIconButton(
                    icon = Icons.Rounded.Add,
                    contentDescription = "Attach photos",
                    backdrop = backdrop,
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .safariGlassSurface(backdrop, RoundedCornerShape(24.dp), colors, shadowBlur = 14.dp, cornerRadiusDp = 24f)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        if (draft.isEmpty()) {
                            Text(stringResource(R.string.composer_placeholder), color = colors.secondaryLabel, style = MessagesType.body)
                        }
                        BasicTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            maxLines = 5,
                            textStyle = MessagesType.body.copy(color = colors.label),
                            cursorBrush = SolidColor(colors.accent),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (draft.length > 120 && attachments.isEmpty()) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${160 - draft.length}",
                            color = if (draft.length > 160) colors.destructive else colors.secondaryLabel,
                            style = MessagesType.caption,
                        )
                    }
                }
                val canSend = draft.isNotBlank() || attachments.isNotEmpty()
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .liquidPress(enabled = canSend, reducedMotion = colors.reducedMotion)
                        .clip(CircleShape)
                        .background(if (canSend) colors.accent else colors.tertiaryBackground)
                        .combinedClickable(
                            enabled = canSend,
                            onClickLabel = "Send message",
                            onLongClickLabel = "Schedule message",
                            onLongClick = {
                                if (draft.isNotBlank()) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    showScheduleDialog = true
                                }
                            },
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val prevText = pendingSendText
                                val prevMedia = pendingSendMedia
                                if (prevText != null || prevMedia.isNotEmpty()) {
                                    pendingSendJob?.cancel()
                                    dispatchSend(prevText.orEmpty(), prevMedia)
                                }
                                val text = withReply(draft.trim())
                                replyTo = null
                                val media = attachments
                                draft = ""
                                attachments = emptyList()
                                repository.saveDraft(thread.address, "")
                                pendingSendText = text
                                pendingSendMedia = media
                                pendingSendJob = scope.launch {
                                    kotlinx.coroutines.delay(3000L)
                                    pendingSendText = null
                                    pendingSendMedia = emptyList()
                                    pendingSendJob = null
                                    dispatchSend(text, media)
                                }
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.ArrowUpward,
                        contentDescription = "Send",
                        tint = if (canSend) colors.onAccent else colors.tertiaryLabel,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        val activeMsg = selectedMessage
        if (activeMsg != null) {
            LiquidGlassMenu(
                expanded = true,
                onDismiss = { selectedMessage = null },
                backdrop = backdrop,
                alignment = Alignment.Center,
                anchorOrigin = TransformOrigin(0.5f, 0.5f),
                actions = listOf(
                    MenuAction("Reply", Icons.AutoMirrored.Rounded.Reply) { replyTo = activeMsg },
                    MenuAction("Copy", Icons.Rounded.ContentCopy) { copyText(context, activeMsg.body) },
                    MenuAction("Share", Icons.Rounded.Share) {
                        context.startActivity(
                            Intent.createChooser(
                                Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, activeMsg.body),
                                "Share message",
                            ),
                        )
                    },
                ),
            )
        }
    }
    if (showScheduleDialog) {
        val textToSchedule = withReply(draft.trim())
        AlertDialog(
            onDismissRequest = { showScheduleDialog = false },
            containerColor = colors.cardBackground,
            titleContentColor = colors.label,
            textContentColor = colors.secondaryLabel,
            title = { Text("Schedule message", style = MessagesType.headline) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "\"$textToSchedule\"",
                        style = MessagesType.footnote,
                        color = colors.secondaryLabel,
                    )
                    val presets = remember {
                        val cal = java.util.Calendar.getInstance().apply {
                            add(java.util.Calendar.DAY_OF_YEAR, 1)
                            set(java.util.Calendar.HOUR_OF_DAY, 9)
                            set(java.util.Calendar.MINUTE, 0)
                            set(java.util.Calendar.SECOND, 0)
                        }
                        listOf(
                            "In 15 minutes" to (System.currentTimeMillis() + 15 * 60_000L),
                            "In 1 hour" to (System.currentTimeMillis() + 60 * 60_000L),
                            "Tomorrow 9:00 AM" to cal.timeInMillis,
                        )
                    }
                    presets.forEach { (label, triggerMs) ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.tertiaryBackground)
                                .clickable {
                                    ScheduledMessageReceiver.schedule(
                                        context,
                                        thread.address,
                                        textToSchedule,
                                        triggerMs,
                                        selectedSimId,
                                    )
                                    scheduledItems = ScheduledMessageStore(context).forAddress(thread.address)
                                    draft = ""
                                    replyTo = null
                                    repository.saveDraft(thread.address, "")
                                    showScheduleDialog = false
                                    Toast.makeText(context, "Scheduled ($label)", Toast.LENGTH_SHORT).show()
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                        ) {
                            Text(label, color = colors.label, style = MessagesType.callout)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.accentContainer)
                            .border(0.5.dp, colors.accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .clickable {
                                showScheduleDialog = false
                                val now = java.util.Calendar.getInstance()
                                android.app.DatePickerDialog(
                                    context,
                                    { _, year, month, day ->
                                        android.app.TimePickerDialog(
                                            context,
                                            { _, hour, minute ->
                                                val chosen = java.util.Calendar.getInstance().apply {
                                                    set(year, month, day, hour, minute, 0)
                                                    set(java.util.Calendar.MILLISECOND, 0)
                                                }.timeInMillis
                                                if (chosen <= System.currentTimeMillis() + 30_000L) {
                                                    Toast.makeText(context, "Pick a future time", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    ScheduledMessageReceiver.schedule(
                                                        context,
                                                        thread.address,
                                                        textToSchedule,
                                                        chosen,
                                                        selectedSimId,
                                                    )
                                                    scheduledItems = ScheduledMessageStore(context).forAddress(thread.address)
                                                    draft = ""
                                                    replyTo = null
                                                    repository.saveDraft(thread.address, "")
                                                    val label = ScheduledMessageStore.formatScheduledTime(chosen)
                                                    Toast.makeText(context, "Scheduled ($label)", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            now.get(java.util.Calendar.HOUR_OF_DAY),
                                            now.get(java.util.Calendar.MINUTE),
                                            false,
                                        ).show()
                                    },
                                    now.get(java.util.Calendar.YEAR),
                                    now.get(java.util.Calendar.MONTH),
                                    now.get(java.util.Calendar.DAY_OF_MONTH),
                                ).apply {
                                    datePicker.minDate = System.currentTimeMillis() - 1000L
                                }.show()
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Text("Pick date & time…", color = colors.accent, style = MessagesType.callout)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showScheduleDialog = false }) {
                    Text("Cancel", color = colors.accent)
                }
            },
        )
    }
}

@Composable
private fun MessageRow(
    msg: MessageItem,
    isFirst: Boolean,
    isLast: Boolean,
    showDelivered: Boolean,
    highlighted: Boolean = false,
    simLabel: String? = null,
    scamWarning: Boolean,
    onLongPress: () -> Unit,
    onRetry: (() -> Unit)? = null,
    onSwipeReply: (() -> Unit)? = null,
) {
    val colors = MessagesTheme.colors
    val big = 20.dp
    val small = 6.dp
    val shape = RoundedCornerShape(
        topStart = if (msg.isMe) big else if (isFirst) big else small,
        bottomStart = if (msg.isMe) big else if (isLast) small else small,
        topEnd = if (msg.isMe) if (isFirst) big else small else big,
        bottomEnd = if (msg.isMe) if (isLast) small else small else big,
    )
    val bubbleBg = when {
        msg.failed -> colors.destructive.copy(alpha = 0.16f)
        msg.isMe -> colors.accent
        else -> colors.cardBackground
    }
    val bubbleFg = when {
        msg.failed -> colors.destructive
        msg.isMe -> colors.onAccent
        else -> colors.label
    }
    Column(
        modifier = Modifier.fillMaxWidth().padding(bottom = if (isLast) 8.dp else 1.dp),
        horizontalAlignment = if (msg.isMe) Alignment.End else Alignment.Start,
    ) {
        if (msg.body.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .widthIn(max = 290.dp)
                    .clip(shape)
                    .background(bubbleBg)
                    .then(
                        when {
                            highlighted -> Modifier.border(2.dp, if (msg.isMe) colors.label else colors.accent, shape)
                            !msg.isMe && !msg.failed -> Modifier.border(0.5.dp, colors.separator, shape)
                            else -> Modifier
                        },
                    )
                    .then(
                        if (onSwipeReply != null) {
                            Modifier.pointerInput(msg.id) {
                                var total = 0f
                                detectHorizontalDragGestures(
                                    onDragStart = { total = 0f },
                                    onDragEnd = { if (total > 90f) onSwipeReply.invoke() },
                                    onHorizontalDrag = { change, amount ->
                                        total += amount
                                        change.consume()
                                    },
                                )
                            }
                        } else Modifier,
                    )
                    .combinedClickable(
                        onClick = { onRetry?.invoke() },
                        onLongClick = onLongPress,
                        onLongClickLabel = "Message options",
                    )
                    .padding(horizontal = 14.dp, vertical = 9.dp),
            ) {
                Text(msg.body, color = bubbleFg, style = MessagesType.body)
            }
        }
        if (scamWarning) {
            Row(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.destructive.copy(alpha = 0.14f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = colors.destructive, modifier = Modifier.size(14.dp))
                Text("Possible scam link — be careful", color = colors.destructive, style = MessagesType.caption)
            }
        }
        if (showDelivered || msg.failed || simLabel != null) {
            Row(
                modifier = Modifier.padding(top = 3.dp, start = if (msg.isMe) 0.dp else 6.dp, end = if (msg.isMe) 6.dp else 0.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                if (simLabel != null) {
                    Text(
                        simLabel,
                        color = colors.tertiaryLabel,
                        style = MessagesType.caption,
                    )
                }
                if (showDelivered || msg.failed) {
                    Icon(
                        if (msg.failed) Icons.Rounded.ErrorOutline else Icons.Rounded.DoneAll,
                        contentDescription = null,
                        tint = if (msg.failed) colors.destructive else colors.secondaryLabel,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        stringResource(if (msg.failed) R.string.not_sent_retry else R.string.delivered),
                        color = if (msg.failed) colors.destructive else colors.secondaryLabel,
                        style = MessagesType.caption,
                    )
                }
            }
        }
    }
}

@Composable
private fun DateSeparator(timestampMs: Long) {
    val colors = MessagesTheme.colors
    val label = remember(timestampMs) {
        val now = System.currentTimeMillis()
        when {
            sameDay(timestampMs, now) -> "Today"
            sameDay(timestampMs, now - 86_400_000L) -> "Yesterday"
            else -> SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(timestampMs))
        }
    }
    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
        Text(
            text = label,
            color = colors.secondaryLabel,
            style = MessagesType.caption,
            modifier = Modifier
                .clip(CircleShape)
                .background(colors.cardBackground.copy(alpha = 0.8f))
                .border(0.5.dp, colors.separator, CircleShape)
                .padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

private fun sameDay(a: Long, b: Long): Boolean {
    val f = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
    return f.format(Date(a)) == f.format(Date(b))
}

private fun copyText(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("Messages", text))
    Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
}
