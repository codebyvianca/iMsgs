package com.msgs.ndev.app

import com.msgs.ndev.app.data.CryptoBackup
import com.msgs.ndev.app.updater.SemVer
import com.msgs.ndev.app.updater.UpdateRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class V32FeaturesTest {
    @Test
    fun semVerComparesNumericallyNotLexicographically() {
        assertTrue(SemVer.isNewer("v1.10.0", "1.2.0"))
        assertTrue(SemVer.isNewer("v3.2.0", "3.1.9"))
        assertTrue(SemVer.isNewer("v4.0.0-beta.1", "3.9.9"))
        assertFalse(SemVer.isNewer("v3.1.9", "3.1.9"))
        assertFalse(SemVer.isNewer("v3.1.8", "3.2.0"))
        assertFalse(SemVer.isNewer("invalid", "3.2.0"))
    }

    @Test
    fun parseReleaseInfoSelectsFirstHttpsApkAsset() {
        val raw = """
            {
              "tag_name": "v3.2.0",
              "name": "iMsgs v3.2.0",
              "body": "### What's new\n- Self-updater",
              "html_url": "https://github.com/codebyvianca/iMsgs/releases/tag/v3.2.0",
              "assets": [
                {"name": "checksums.txt", "browser_download_url": "https://example.com/checksums.txt", "size": 120},
                {"name": "iMsgs-3.2.0.apk", "browser_download_url": "https://example.com/iMsgs-3.2.0.apk", "size": 4900000}
              ]
            }
        """.trimIndent()
        val info = UpdateRepository.parseReleaseInfo(raw)
        assertNotNull(info)
        assertEquals("v3.2.0", info!!.tagName)
        assertEquals("iMsgs-3.2.0.apk", info.apkName)
        assertEquals(4900000L, info.apkSizeBytes)
        assertTrue(info.changelog.contains("Self-updater"))
    }

    @Test
    fun cryptoBackupRoundTripsAndRejectsWrongPassphrase() {
        val secret = "{\"messages\":[{\"body\":\"hello\"}]}"
        val encrypted = CryptoBackup.encrypt(secret, "strong-pass-123")
        assertTrue(encrypted.startsWith("IMSG1:"))
        assertFalse(encrypted.contains("hello"))
        assertEquals(secret, CryptoBackup.decrypt(encrypted, "strong-pass-123"))
        assertNull(CryptoBackup.decrypt(encrypted, "wrong-pass"))
        assertNull(CryptoBackup.decrypt("bad-envelope", "strong-pass-123"))
    }
}
