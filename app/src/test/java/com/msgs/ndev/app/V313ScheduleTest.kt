package com.msgs.ndev.app

import com.msgs.ndev.app.data.ScheduledMessageStore
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class V313ScheduleTest {
    @Test
    fun formatScheduledTimeUsesTodayTomorrowAndDate() {
        val now = Calendar.getInstance().apply { set(2027, Calendar.JANUARY, 1, 10, 0, 0) }.timeInMillis
        val laterToday = Calendar.getInstance().apply { set(2027, Calendar.JANUARY, 1, 15, 30, 0) }.timeInMillis
        val tomorrow = Calendar.getInstance().apply { set(2027, Calendar.JANUARY, 2, 9, 0, 0) }.timeInMillis
        val nextWeek = Calendar.getInstance().apply { set(2027, Calendar.JANUARY, 8, 14, 15, 0) }.timeInMillis

        assertTrue(ScheduledMessageStore.formatScheduledTime(laterToday, now).startsWith("Today "))
        assertTrue(ScheduledMessageStore.formatScheduledTime(tomorrow, now).startsWith("Tomorrow "))
        assertTrue(ScheduledMessageStore.formatScheduledTime(nextWeek, now).contains("Jan 8"))
    }
}
