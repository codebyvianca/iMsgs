package com.msgs.ndev.app

import com.msgs.ndev.app.data.Parsers
import com.msgs.ndev.app.data.RetentionPolicy
import com.msgs.ndev.app.data.ScheduledMessageStore
import com.msgs.ndev.app.data.ScheduledSms
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class V3FeaturesTest {
    @Test
    fun simSelectionPrefersConfiguredSimAndFallsBackToFirst() {
        val sims = listOf(
            SimInfo(subscriptionId = 1, slotIndex = 0, label = "SIM 1", carrierName = "Jio"),
            SimInfo(subscriptionId = 2, slotIndex = 1, label = "SIM 2", carrierName = "Airtel"),
        )
        assertEquals(2, SimManager.resolveSubscriptionId(2, sims))
        assertEquals(1, SimManager.resolveSubscriptionId(99, sims))
        assertEquals(1, SimManager.resolveSubscriptionId(null, sims))
        assertNull(SimManager.resolveSubscriptionId(1, emptyList()))
    }

    @Test
    fun scheduledSmsRoundTripsAndPartitionsDue() {
        val items = listOf(
            ScheduledSms(id = "a", address = "+919876543210", body = "Soon", triggerAtMs = 1_000L, subscriptionId = 2),
            ScheduledSms(id = "b", address = "+919876543210", body = "Later", triggerAtMs = 5_000L, subscriptionId = null),
        )
        val encoded = ScheduledMessageStore.encodeList(items)
        val decoded = ScheduledMessageStore.decodeList(encoded)
        assertEquals(2, decoded.size)
        assertEquals(2, decoded[0].subscriptionId)
        val (due, future) = ScheduledMessageStore.partitionDue(decoded, nowMs = 2_000L)
        assertEquals(listOf("a"), due.map { it.id })
        assertEquals(listOf("b"), future.map { it.id })
        assertTrue(ScheduledMessageStore.decodeList("{broken").isEmpty())
    }

    @Test
    fun blockedKeywordMatchingIsCaseInsensitiveAndIgnoresBlanks() {
        val rules = listOf("rummy", "  ", "Loan Offer")
        assertTrue(Parsers.matchesBlockedKeyword("Claim your FREE RUMMY bonus!", rules))
        assertTrue(Parsers.matchesBlockedKeyword("Instant loan offer approved", rules))
        assertFalse(Parsers.matchesBlockedKeyword("See you at 6pm", rules))
        assertFalse(Parsers.matchesBlockedKeyword("Rummy", emptyList()))
    }

    @Test
    fun retentionPoliciesHaveExpectedDayCounts() {
        assertNull(RetentionPolicy.FOREVER.days)
        assertEquals(30, RetentionPolicy.DAYS_30.days)
        assertEquals(90, RetentionPolicy.DAYS_90.days)
        assertEquals(365, RetentionPolicy.YEAR_1.days)
    }
}
