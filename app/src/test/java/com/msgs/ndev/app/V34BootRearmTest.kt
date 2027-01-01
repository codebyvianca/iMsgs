package com.msgs.ndev.app

import com.msgs.ndev.app.data.ScheduledMessageStore
import com.msgs.ndev.app.data.ScheduledSms
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class V34BootRearmTest {
    private fun sms(id: String, at: Long) = ScheduledSms(id = id, address = "+919876543210", body = "hi $id", triggerAtMs = at)

    @Test
    fun emptyStaysEmpty() {
        assertTrue(ScheduledMessageStore.planRearm(emptyList(), 100_000L).isEmpty())
    }

    @Test
    fun futureItemsUnchanged() {
        val items = listOf(sms("a", 200_000L), sms("b", 300_000L))
        assertEquals(items, ScheduledMessageStore.planRearm(items, 100_000L))
    }

    @Test
    fun dueItemsStaggeredFromNowPlusFiveSeconds() {
        val items = listOf(sms("a", 10L), sms("b", 20L), sms("c", 30L))
        val planned = ScheduledMessageStore.planRearm(items, 100_000L)
        assertEquals(listOf(105_000L, 106_500L, 108_000L), planned.map { it.triggerAtMs })
        assertEquals(listOf("a", "b", "c"), planned.map { it.id })
    }

    @Test
    fun mixedDueAndFutureSortedByPlannedTime() {
        val items = listOf(sms("future", 500_000L), sms("due", 10L))
        val planned = ScheduledMessageStore.planRearm(items, 100_000L)
        assertEquals(listOf("due", "future"), planned.map { it.id })
        assertEquals(105_000L, planned[0].triggerAtMs)
        assertEquals(500_000L, planned[1].triggerAtMs)
    }
}
