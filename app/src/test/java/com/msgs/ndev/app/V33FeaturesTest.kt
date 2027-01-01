package com.msgs.ndev.app

import com.msgs.ndev.app.data.CryptoBackup
import com.msgs.ndev.app.data.MessageItem
import com.msgs.ndev.app.ui.screens.BubbleUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class V33FeaturesTest {
    @Test
    fun encryptedEnvelopeDetection() {
        assertTrue(CryptoBackup.isEncrypted("IMSG1:abc:def:ghi"))
        assertTrue(CryptoBackup.isEncrypted("  IMSG1:abc:def:ghi"))
        assertFalse(CryptoBackup.isEncrypted("{\"messages\":[]}"))
        assertFalse(CryptoBackup.isEncrypted(""))
    }

    @Test
    fun searchMatchFindsNewestContainingMessage() {
        val msgs = listOf(
            MessageItem("1", "123", "hello world", 3000L, false, true, "t", -1),
            MessageItem("2", "123", "HELLO again", 2000L, false, true, "t", -1),
            MessageItem("3", "123", "other", 1000L, false, true, "t", -1),
        )
        assertEquals("1", BubbleUtils.findMatchId(msgs, "hello"))
        assertEquals("3", BubbleUtils.findMatchId(msgs, "OTHER"))
        assertNull(BubbleUtils.findMatchId(msgs, "missing"))
        assertNull(BubbleUtils.findMatchId(msgs, "  "))
        assertEquals(1, BubbleUtils.indexOfMessageId(msgs, "2"))
        assertEquals(-1, BubbleUtils.indexOfMessageId(msgs, "nope"))
        assertEquals(-1, BubbleUtils.indexOfMessageId(msgs, null))
    }
}
