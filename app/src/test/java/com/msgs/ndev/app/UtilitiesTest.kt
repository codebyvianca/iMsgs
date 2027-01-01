package com.msgs.ndev.app

import com.msgs.ndev.app.data.BackupHelper
import com.msgs.ndev.app.data.MessageItem
import com.msgs.ndev.app.ui.screens.BubbleUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UtilitiesTest {
    @Test
    fun bubbleUtilsGroupsSameSenderWithinFiveMinutes() {
        val base = MessageItem("1", "123", "hi", 1_000_000L, true, true, "t1", -1)
        val near = base.copy(id = "2", timestampMs = 1_000_000L + 4 * 60_000L)
        val far = base.copy(id = "3", timestampMs = 1_000_000L + 6 * 60_000L)
        val other = base.copy(id = "4", isMe = false, timestampMs = 1_000_000L + 30_000L)
        assertTrue(BubbleUtils.canGroup(base, near))
        assertFalse(BubbleUtils.canGroup(base, far))
        assertFalse(BubbleUtils.canGroup(base, other))
        assertFalse(BubbleUtils.canGroup(base, null))
    }

    @Test
    fun backupHelperRoundTripsMessagesAndRejectsGarbage() {
        val items = listOf(
            MessageItem("1", "+919876543210", "Hello", 123456L, false, true, "t1", -1),
            MessageItem("2", "+919876543210", "World", 123999L, true, true, "t1", 0),
        )
        val json = BackupHelper.exportMessages(items, exportedAtMs = 999999L)
        val parsed = BackupHelper.parseBackup(json)
        assertNotNull(parsed)
        assertEquals(1, parsed!!.version)
        assertEquals(2, parsed.messages.size)
        assertEquals("Hello", parsed.messages[0].body)
        assertTrue(parsed.messages[1].isMe)
        assertNull(BackupHelper.parseBackup("{not valid"))
    }
}
