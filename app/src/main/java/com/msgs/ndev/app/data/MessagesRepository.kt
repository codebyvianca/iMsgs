package com.msgs.ndev.app.data

import android.app.NotificationManager
import android.app.PendingIntent
import android.app.role.RoleManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.ContentObserver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.ContactsContract
import android.provider.Telephony
import android.telephony.SmsManager
import android.util.LruCache
import com.msgs.ndev.app.BlockedNumbers
import com.msgs.ndev.app.DefaultSmsApp
import com.msgs.ndev.app.MmsSender
import com.msgs.ndev.app.SilencedThreads
import com.msgs.ndev.app.SimManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext

data class InboxSnapshot(
    val loading: Boolean = true,
    val error: String? = null,
    val threads: List<ThreadItem> = emptyList(),
    val archived: List<ThreadItem> = emptyList(),
    val spam: List<ThreadItem> = emptyList(),
    val messagesByAddress: Map<String, List<MessageItem>> = emptyMap(),
    val activeOtps: List<OtpItem> = emptyList(),
    val transactions: List<TransactionItem> = emptyList(),
    val contacts: List<ContactItem> = emptyList(),
)

/**
 * Pure native Android SMS/MMS repository with live ContentObserver updates, real contact profile
 * photos (`ContactsContract.PhoneLookup.PHOTO_THUMBNAIL_URI`), and cached bitmap decoding.
 */
class MessagesRepository(
    private val context: Context,
    private val settingsStore: SettingsStore,
) {
    private val _snapshot = MutableStateFlow(InboxSnapshot())
    val snapshot: StateFlow<InboxSnapshot> = _snapshot.asStateFlow()

    private val bitmapCache = object : LruCache<String, Bitmap>(64) {}
    private val cacheDb = LocalCacheDb(context)
    private var lastCacheSignature: Int = 0
    private val syncMutex = Mutex()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var pendingChangeRunnable: Runnable? = null
    private var observer: ContentObserver? = null

    fun startObserving(onChange: () -> Unit) {
        if (observer != null) return
        val o = object : ContentObserver(mainHandler) {
            override fun onChange(selfChange: Boolean) {
                pendingChangeRunnable?.let { mainHandler.removeCallbacks(it) }
                val r = Runnable { onChange() }
                pendingChangeRunnable = r
                mainHandler.postDelayed(r, 180L)
            }
        }
        observer = o
        runCatching {
            context.contentResolver.registerContentObserver(Uri.parse("content://sms"), true, o)
            context.contentResolver.registerContentObserver(Uri.parse("content://mms"), true, o)
        }
    }

    fun stopObserving() {
        pendingChangeRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingChangeRunnable = null
        observer?.let {
            runCatching { context.contentResolver.unregisterContentObserver(it) }
            observer = null
        }
    }

    suspend fun hydrateFromCache() = withContext(Dispatchers.IO) {
        if (!_snapshot.value.loading) return@withContext
        val cached = cacheDb.loadMessages()
        if (cached.isEmpty()) return@withContext
        val prefsMap = settingsStore.loadAllThreadPrefs()
        val contactMap = cacheDb.loadContactCache()
        val grouped = cached.groupBy { Parsers.normalizeAddress(it.address) }
        val threads = grouped.map { (norm, list) ->
            val sorted = list.sortedByDescending { it.timestampMs }
            val latest = sorted.first()
            val lookup = contactMap[norm]
            val prefs = prefsMap[norm] ?: ThreadPrefs()
            ThreadItem(
                address = latest.address,
                normalizedAddress = norm,
                nativeThreadId = latest.threadId,
                senderName = lookup?.first?.takeIf { it.isNotBlank() } ?: latest.address,
                photoUri = lookup?.second,
                lastMessage = latest.body,
                lastHasMedia = false,
                timestampMs = latest.timestampMs,
                unreadCount = sorted.count { !it.isMe && !isEffectivelyRead(it, prefs) },
                isKnownContact = lookup?.first != null,
                prefs = prefs,
            )
        }.sortedWith(compareByDescending<ThreadItem> { it.prefs.pinned }.thenByDescending { it.timestampMs })
        _snapshot.value = _snapshot.value.copy(
            loading = false,
            threads = threads.filter { !it.prefs.archived && !it.prefs.spam },
            archived = threads.filter { it.prefs.archived && !it.prefs.spam },
            spam = threads.filter { it.prefs.spam },
            messagesByAddress = grouped.mapValues { (_, l) -> l.sortedByDescending { it.timestampMs } },
        )
    }

    suspend fun sync() = withContext(Dispatchers.IO) {
        if (!syncMutex.tryLock()) return@withContext
        try {
            val prefsMap = settingsStore.loadAllThreadPrefs()
            val messages = readAllMessages()
            val cachedContacts = cacheDb.loadContactCache()
            val contactMap = cachedContacts.toMutableMap()
            val newlyResolved = mutableMapOf<String, Pair<String?, String?>>()
            val grouped = messages.groupBy { Parsers.normalizeAddress(it.address) }
            val nowMs = System.currentTimeMillis()
            val canBlock = BlockedNumbers.canBlock(context)

            val allThreads = mutableListOf<ThreadItem>()
            val otps = mutableListOf<OtpItem>()
            val txns = mutableListOf<TransactionItem>()

            for ((norm, list) in grouped) {
                if (canBlock && runCatching { BlockedNumbers.isBlocked(context, list.first().address) }.getOrDefault(false)) {
                    continue
                }
                val sorted = list.sortedByDescending { it.timestampMs }
                val latest = sorted.first()
                val lookup = contactMap.getOrPut(norm) {
                    val resolved = lookupContact(latest.address)
                    newlyResolved[norm] = resolved
                    resolved
                }
                val displayName = lookup.first?.takeIf { it.isNotBlank() } ?: latest.address
                val prefs = prefsMap[norm] ?: ThreadPrefs()
                val unread = sorted.count { msg ->
                    !msg.isMe && !isEffectivelyRead(msg, prefs)
                }

                // Smart inbox extraction (only non-spam, non-archived active items).
                if (!prefs.spam && !prefs.archived) {
                    sorted.take(8).forEach { msg ->
                        if (!msg.isMe) {
                            Parsers.extractOtp(msg.body, msg.address, msg.timestampMs)?.let { otp ->
                                if (otp.expiresAtMs > nowMs && otps.none { it.code == otp.code }) otps += otp
                            }
                            Parsers.extractTransaction(msg.id, msg.body, displayName, msg.address, msg.timestampMs)
                                ?.let { txns += it }
                        }
                    }
                }

                allThreads += ThreadItem(
                    address = latest.address,
                    normalizedAddress = norm,
                    nativeThreadId = latest.threadId,
                    senderName = displayName,
                    photoUri = lookup.second,
                    lastMessage = latest.body,
                    lastHasMedia = latest.media.isNotEmpty(),
                    timestampMs = latest.timestampMs,
                    unreadCount = unread,
                    isKnownContact = lookup.first != null,
                    prefs = prefs,
                )
            }

            val comparator = compareByDescending<ThreadItem> { it.prefs.pinned }.thenByDescending { it.timestampMs }
            val inbox = allThreads.filter { !it.prefs.archived && !it.prefs.spam }.sortedWith(comparator)
            val archived = allThreads.filter { it.prefs.archived && !it.prefs.spam }.sortedWith(comparator)
            val spam = allThreads.filter { it.prefs.spam }.sortedWith(comparator)

            // Sync silenced addresses for notification suppression.
            SilencedThreads.set(
                context,
                allThreads.filter { it.prefs.muted || it.prefs.spam }.map { it.address },
            )

            val cacheSig = messages.hashCode()
            if (cacheSig != lastCacheSignature) {
                cacheDb.replaceMessages(messages)
                lastCacheSignature = cacheSig
            }
            cacheDb.upsertContacts(newlyResolved)

            _snapshot.value = InboxSnapshot(
                loading = false,
                threads = inbox,
                archived = archived,
                spam = spam,
                messagesByAddress = grouped.mapValues { (_, l) -> l.sortedByDescending { it.timestampMs } },
                activeOtps = otps.sortedByDescending { it.timestampMs }.take(8),
                transactions = txns.sortedByDescending { it.timestampMs }.take(80),
                contacts = loadContacts(),
            )
        } catch (e: SecurityException) {
            _snapshot.value = _snapshot.value.copy(loading = false, error = "SMS permission is required.")
        } catch (e: Exception) {
            _snapshot.value = _snapshot.value.copy(loading = false, error = e.message ?: "Failed to load messages.")
        } finally {
            syncMutex.unlock()
        }
    }

    private fun isEffectivelyRead(msg: MessageItem, prefs: ThreadPrefs): Boolean {
        val unreadFrom = prefs.unreadFromMs
        if (unreadFrom != null && msg.timestampMs >= unreadFrom) return false
        val readUpTo = prefs.readUpToMs
        if (readUpTo != null && msg.timestampMs <= readUpTo) return true
        return msg.isRead
    }

    private fun readAllMessages(): List<MessageItem> {
        val out = mutableListOf<MessageItem>()
        val cr = context.contentResolver
        runCatching {
            val cols = arrayOf(
                Telephony.Sms._ID,
                Telephony.Sms.ADDRESS,
                Telephony.Sms.BODY,
                Telephony.Sms.DATE,
                Telephony.Sms.TYPE,
                Telephony.Sms.READ,
                Telephony.Sms.THREAD_ID,
                Telephony.Sms.STATUS,
                Telephony.Sms.SUBSCRIPTION_ID,
            )
            cr.query(Telephony.Sms.CONTENT_URI, cols, null, null, "${Telephony.Sms.DATE} DESC LIMIT 1200")?.use { c ->
                while (c.moveToNext()) {
                    val address = c.getString(1) ?: "Unknown"
                    val subId = if (c.isNull(8)) null else c.getInt(8).takeIf { it >= 0 }
                    out += MessageItem(
                        id = "sms_${c.getString(0)}",
                        address = address,
                        body = c.getString(2) ?: "",
                        timestampMs = c.getLong(3),
                        isMe = c.getInt(4) != Telephony.Sms.MESSAGE_TYPE_INBOX,
                        isRead = c.getInt(5) == 1,
                        threadId = c.getString(6) ?: "",
                        status = c.getInt(7),
                        subscriptionId = subId,
                    )
                }
            }
        }
        return out
    }

    private fun lookupContact(phoneNumber: String): Pair<String?, String?> {
        if (phoneNumber.isBlank() || phoneNumber.contains("insert-address")) return null to null
        return runCatching {
            val uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(phoneNumber))
            val proj = arrayOf(
                ContactsContract.PhoneLookup.DISPLAY_NAME,
                ContactsContract.PhoneLookup.PHOTO_THUMBNAIL_URI,
            )
            context.contentResolver.query(uri, proj, null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) to c.getString(1) else null to null
            } ?: (null to null)
        }.getOrDefault(null to null)
    }

    suspend fun loadContacts(): List<ContactItem> = withContext(Dispatchers.IO) {
        val seen = mutableSetOf<String>()
        val list = mutableListOf<ContactItem>()
        runCatching {
            val proj = arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI,
            )
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                proj,
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC",
            )?.use { c ->
                while (c.moveToNext()) {
                    val name = c.getString(0).orEmpty()
                    val num = c.getString(1).orEmpty()
                    val photo = c.getString(2)
                    val key = "${name.lowercase()}|${Parsers.normalizeAddress(num)}"
                    if (num.isNotBlank() && seen.add(key)) {
                        list += ContactItem(name.ifBlank { num }, num, photo)
                    }
                }
            }
        }
        list
    }

    suspend fun loadBitmap(uriString: String, maxSide: Int = 256): Bitmap? = withContext(Dispatchers.IO) {
        val cacheKey = "$uriString@$maxSide"
        bitmapCache.get(cacheKey)?.let { return@withContext it }
        val bmp = runCatching {
            val uri = Uri.parse(uriString)
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            var sample = 1
            while (bounds.outWidth / sample > maxSide * 2 || bounds.outHeight / sample > maxSide * 2) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
        }.getOrNull()
        if (bmp != null) bitmapCache.put(cacheKey, bmp)
        bmp
    }

    suspend fun sendSms(
        address: String,
        body: String,
        deliveryReports: Boolean,
        subscriptionId: Int? = null,
    ) = withContext(Dispatchers.IO) {
        val manager = SimManager.smsManagerFor(context, subscriptionId) ?: return@withContext
        val parts = manager.divideMessage(body)
        val sentIntents = ArrayList<PendingIntent>()
        val deliveredIntents = if (deliveryReports) ArrayList<PendingIntent>() else null
        parts.forEachIndexed { idx, _ ->
            sentIntents += PendingIntent.getBroadcast(
                context,
                (address.hashCode() + idx),
                Intent("${context.packageName}.SMS_SENT").setPackage(context.packageName),
                PendingIntent.FLAG_IMMUTABLE,
            )
            if (deliveredIntents != null) {
                deliveredIntents += PendingIntent.getBroadcast(
                    context,
                    (address.hashCode() + 1000 + idx),
                    Intent("${context.packageName}.SMS_DELIVERED").setPackage(context.packageName),
                    PendingIntent.FLAG_IMMUTABLE,
                )
            }
        }
        if (parts.size == 1) {
            manager.sendTextMessage(address, null, body, sentIntents.first(), deliveredIntents?.first())
        } else {
            manager.sendMultipartTextMessage(address, null, parts, sentIntents, deliveredIntents)
        }
        if (DefaultSmsApp.isDefault(context)) {
            runCatching {
                val values = ContentValues().apply {
                    put(Telephony.Sms.ADDRESS, address)
                    put(Telephony.Sms.BODY, body)
                    put(Telephony.Sms.DATE, System.currentTimeMillis())
                    put(Telephony.Sms.READ, 1)
                    put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_SENT)
                    if (subscriptionId != null && subscriptionId >= 0) {
                        put(Telephony.Sms.SUBSCRIPTION_ID, subscriptionId)
                    }
                }
                context.contentResolver.insert(Telephony.Sms.Sent.CONTENT_URI, values)
            }
        }
    }

    suspend fun sendMms(address: String, body: String?, attachments: List<Uri>) = withContext(Dispatchers.IO) {
        MmsSender.send(context, address, body, attachments)
    }

    suspend fun markRead(address: String, nativeThreadId: String) {
        val norm = Parsers.normalizeAddress(address)
        settingsStore.updateThreadPrefs(norm) {
            it.copy(readUpToMs = System.currentTimeMillis(), unreadFromMs = null)
        }
        runCatching {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.cancel(norm.hashCode())
        }
        withContext(Dispatchers.IO) {
            if (DefaultSmsApp.isDefault(context) && nativeThreadId.isNotBlank()) {
                runCatching {
                    val values = ContentValues().apply { put(Telephony.Sms.READ, 1) }
                    context.contentResolver.update(
                        Telephony.Sms.CONTENT_URI,
                        values,
                        "${Telephony.Sms.THREAD_ID} = ? AND ${Telephony.Sms.READ} = 0",
                        arrayOf(nativeThreadId),
                    )
                }
            }
        }
        sync()
    }

    suspend fun markUnread(address: String) {
        val norm = Parsers.normalizeAddress(address)
        val latest = _snapshot.value.messagesByAddress[norm]?.firstOrNull { !it.isMe }?.timestampMs
            ?: System.currentTimeMillis()
        settingsStore.updateThreadPrefs(norm) {
            it.copy(unreadFromMs = latest, readUpToMs = null)
        }
        sync()
    }

    suspend fun markAllRead() {
        val now = System.currentTimeMillis()
        _snapshot.value.threads.filter { it.unreadCount > 0 }.forEach { thread ->
            settingsStore.updateThreadPrefs(thread.normalizedAddress) {
                it.copy(readUpToMs = now, unreadFromMs = null)
            }
        }
        sync()
    }

    suspend fun setPinned(address: String, pinned: Boolean) {
        settingsStore.updateThreadPrefs(Parsers.normalizeAddress(address)) { it.copy(pinned = pinned) }
        sync()
    }

    suspend fun setArchived(address: String, archived: Boolean) {
        settingsStore.updateThreadPrefs(Parsers.normalizeAddress(address)) { it.copy(archived = archived) }
        sync()
    }

    suspend fun setMuted(address: String, muted: Boolean) {
        settingsStore.updateThreadPrefs(Parsers.normalizeAddress(address)) { it.copy(muted = muted) }
        sync()
    }

    suspend fun setSpam(address: String, spam: Boolean) {
        settingsStore.updateThreadPrefs(Parsers.normalizeAddress(address)) { it.copy(spam = spam) }
        sync()
    }

    fun saveDraft(address: String, text: String) {
        settingsStore.updateThreadPrefs(Parsers.normalizeAddress(address)) { it.copy(draft = text) }
    }

    suspend fun deleteThread(address: String, nativeThreadId: String) = withContext(Dispatchers.IO) {
        if (DefaultSmsApp.isDefault(context) && nativeThreadId.isNotBlank()) {
            runCatching {
                context.contentResolver.delete(
                    Telephony.Sms.CONTENT_URI,
                    "${Telephony.Sms.THREAD_ID} = ?",
                    arrayOf(nativeThreadId),
                )
            }
        }
        sync()
    }

    suspend fun deleteMessage(messageId: String) = withContext(Dispatchers.IO) {
        if (DefaultSmsApp.isDefault(context) && messageId.isNotBlank()) {
            runCatching {
                context.contentResolver.delete(
                    Telephony.Sms.CONTENT_URI,
                    "${Telephony.Sms._ID} = ?",
                    arrayOf(messageId),
                )
            }
        }
        sync()
    }

    fun exportAllMessagesJson(): String {
        val all = _snapshot.value.messagesByAddress.values.flatten().sortedBy { it.timestampMs }
        return BackupHelper.exportMessages(all)
    }

    suspend fun importBackupJson(rawJson: String): Pair<Int, Int>? = withContext(Dispatchers.IO) {
        val payload = BackupHelper.parseBackup(rawJson) ?: return@withContext null
        if (!DefaultSmsApp.isDefault(context)) {
            return@withContext 0 to payload.messages.size
        }
        val existingKeys = _snapshot.value.messagesByAddress.values
            .flatten()
            .map { Triple(Parsers.normalizeAddress(it.address), it.timestampMs, it.body) }
            .toHashSet()
        var imported = 0
        var skipped = 0
        for (msg in payload.messages) {
            val key = Triple(Parsers.normalizeAddress(msg.address), msg.timestampMs, msg.body)
            if (!existingKeys.add(key)) {
                skipped++
                continue
            }
            val values = ContentValues().apply {
                put(Telephony.Sms.ADDRESS, msg.address)
                put(Telephony.Sms.BODY, msg.body)
                put(Telephony.Sms.DATE, msg.timestampMs)
                put(Telephony.Sms.READ, if (msg.isRead) 1 else 0)
                put(
                    Telephony.Sms.TYPE,
                    if (msg.isMe) Telephony.Sms.MESSAGE_TYPE_SENT else Telephony.Sms.MESSAGE_TYPE_INBOX,
                )
            }
            val uri = runCatching { context.contentResolver.insert(Telephony.Sms.CONTENT_URI, values) }.getOrNull()
            if (uri != null) imported++ else skipped++
        }
        if (imported > 0) sync()
        imported to skipped
    }

    suspend fun pruneOldMessages(policy: RetentionPolicy): Int = withContext(Dispatchers.IO) {
        val days = policy.days ?: return@withContext 0
        if (!DefaultSmsApp.isDefault(context)) return@withContext 0
        val cutoffMs = System.currentTimeMillis() - days * 86_400_000L
        val prefsMap = settingsStore.loadAllThreadPrefs()
        val pinnedThreadIds = _snapshot.value.threads
            .filter { prefsMap[it.normalizedAddress]?.pinned == true && it.nativeThreadId.isNotBlank() }
            .map { it.nativeThreadId }
            .toSet()
        val deleted = runCatching {
            val where = if (pinnedThreadIds.isEmpty()) {
                "${Telephony.Sms.DATE} < ?"
            } else {
                val placeholders = pinnedThreadIds.joinToString(",") { "?" }
                "${Telephony.Sms.DATE} < ? AND ${Telephony.Sms.THREAD_ID} NOT IN ($placeholders)"
            }
            val args = arrayOf(cutoffMs.toString()) + pinnedThreadIds.toTypedArray()
            context.contentResolver.delete(Telephony.Sms.CONTENT_URI, where, args)
        }.getOrDefault(0)
        if (deleted > 0) sync()
        deleted
    }

    fun isDefaultSmsApp(): Boolean = DefaultSmsApp.isDefault(context)

    fun requestDefaultSmsIntent(): Intent? {
        if (DefaultSmsApp.isDefault(context)) return null
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = context.getSystemService(Context.ROLE_SERVICE) as RoleManager
            if (rm.isRoleAvailable(RoleManager.ROLE_SMS)) rm.createRequestRoleIntent(RoleManager.ROLE_SMS) else null
        } else {
            Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT).putExtra(
                Telephony.Sms.Intents.EXTRA_PACKAGE_NAME,
                context.packageName,
            )
        }
    }

    suspend fun canBlock(): Boolean = BlockedNumbers.canBlock(context)
    suspend fun getBlockedNumbers(): List<String> = withContext(Dispatchers.IO) { BlockedNumbers.list(context) }
    suspend fun isBlocked(address: String): Boolean = withContext(Dispatchers.IO) {
        runCatching { BlockedNumbers.isBlocked(context, address) }.getOrDefault(false)
    }
    suspend fun blockNumber(address: String) = withContext(Dispatchers.IO) {
        BlockedNumbers.block(context, address)
        sync()
    }
    suspend fun unblockNumber(address: String) = withContext(Dispatchers.IO) {
        BlockedNumbers.unblock(context, address)
        sync()
    }
}
