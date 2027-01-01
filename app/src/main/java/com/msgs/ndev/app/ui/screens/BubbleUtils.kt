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
}
