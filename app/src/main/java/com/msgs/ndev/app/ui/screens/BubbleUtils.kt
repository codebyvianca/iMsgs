package com.msgs.ndev.app.ui.screens

import com.msgs.ndev.app.data.MessageItem
import kotlin.math.abs

object BubbleUtils {
    const val GROUP_WINDOW_MS = 5 * 60 * 1000L

    fun canGroup(first: MessageItem?, second: MessageItem?): Boolean {
        if (first == null || second == null) return false
        if (first.isMe != second.isMe) return false
        return abs(first.timestampMs - second.timestampMs) <= GROUP_WINDOW_MS
    }

    fun findMatchId(messages: List<MessageItem>, query: String): String? {
        val q = query.trim()
        if (q.isEmpty()) return null
        return messages.firstOrNull { it.body.contains(q, ignoreCase = true) }?.id
    }

    fun indexOfMessageId(messages: List<MessageItem>, messageId: String?): Int {
        if (messageId.isNullOrBlank()) return -1
        return messages.indexOfFirst { it.id == messageId }
    }
}
