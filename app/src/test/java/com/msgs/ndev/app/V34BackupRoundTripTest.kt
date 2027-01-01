package com.msgs.ndev.app

import com.msgs.ndev.app.data.BackupHelper
import com.msgs.ndev.app.data.CryptoBackup
import com.msgs.ndev.app.data.MessageItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class V34BackupRoundTripTest {
    private val sample = listOf(
        MessageItem("1", "+919876543210", "Hello there", 111L, false, true, "t1", -1),
        MessageItem("2", "+919876543210", "General Kenobi", 222L, true, true, "t1", 0),
    )

    @Test
    fun encryptedRoundTripPreservesMessages() {
        val plain = BackupHelper.exportMessages(sample, exportedAtMs = 999L)
        val encrypted = CryptoBackup.encrypt(plain, "correct horse battery")
        assertTrue(CryptoBackup.isEncrypted(encrypted))
        val decrypted = CryptoBackup.decrypt(encrypted, "correct horse battery")
        assertNotNull(decrypted)
        val parsed = BackupHelper.parseBackup(decrypted!!)
        assertNotNull(parsed)
        assertEquals(2, parsed!!.messages.size)
        assertEquals("Hello there", parsed.messages[0].body)
        assertEquals("General Kenobi", parsed.messages[1].body)
        assertTrue(parsed.messages[1].isMe)
        assertEquals("+919876543210", parsed.messages[0].address)
    }

    @Test
    fun wrongPassphraseFailsAndPlainExportIsNotEncrypted() {
        val plain = BackupHelper.exportMessages(sample, exportedAtMs = 999L)
        assertFalse(CryptoBackup.isEncrypted(plain))
        val encrypted = CryptoBackup.encrypt(plain, "right-pass-123")
        assertNull(CryptoBackup.decrypt(encrypted, "wrong-pass-123"))
        assertNotNull(BackupHelper.parseBackup(plain))
    }
}
