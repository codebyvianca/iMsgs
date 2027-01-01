package com.msgs.ndev.app.data

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

@Serializable
data class ScheduledSms(
    val id: String = UUID.randomUUID().toString(),
    val address: String,
    val body: String,
    val triggerAtMs: Long,
    val subscriptionId: Int? = null,
)

class ScheduledMessageStore(context: Context) {
    private val prefs = context.getSharedPreferences("imsgs_scheduled_sms", Context.MODE_PRIVATE)

    fun loadAll(): List<ScheduledSms> = decodeList(prefs.getString(KEY_QUEUE, null))

    fun saveAll(items: List<ScheduledSms>) {
        prefs.edit().putString(KEY_QUEUE, encodeList(items)).apply()
    }

    fun add(item: ScheduledSms): List<ScheduledSms> {
        val next = (loadAll() + item).sortedBy { it.triggerAtMs }
        saveAll(next)
        return next
    }

    fun remove(id: String): List<ScheduledSms> {
        val next = loadAll().filterNot { it.id == id }
        saveAll(next)
        return next
    }

    fun get(id: String): ScheduledSms? = loadAll().firstOrNull { it.id == id }

    fun forAddress(address: String): List<ScheduledSms> {
        val norm = Parsers.normalizeAddress(address)
        return loadAll().filter { Parsers.normalizeAddress(it.address) == norm }
    }

    companion object {
        private const val KEY_QUEUE = "queue"
        private val json = Json { ignoreUnknownKeys = true }

        fun encodeList(items: List<ScheduledSms>): String = json.encodeToString(items)

        fun decodeList(raw: String?): List<ScheduledSms> {
            if (raw.isNullOrBlank()) return emptyList()
            return runCatching { json.decodeFromString<List<ScheduledSms>>(raw) }.getOrDefault(emptyList())
        }

        fun partitionDue(items: List<ScheduledSms>, nowMs: Long): Pair<List<ScheduledSms>, List<ScheduledSms>> =
            items.partition { it.triggerAtMs <= nowMs }

        /** Pure reboot re-arm plan: future items unchanged; due items rescheduled starting now+5s, staggered 1.5s. */
        fun planRearm(items: List<ScheduledSms>, nowMs: Long): List<ScheduledSms> {
            val (due, future) = partitionDue(items, nowMs)
            val rearmedDue = due.mapIndexed { idx, item ->
                item.copy(triggerAtMs = nowMs + 5_000L + idx * 1_500L)
            }
            return (future + rearmedDue).sortedBy { it.triggerAtMs }
        }

        fun formatScheduledTime(triggerAtMs: Long, nowMs: Long = System.currentTimeMillis()): String {
            val target = java.util.Calendar.getInstance().apply { timeInMillis = triggerAtMs }
            val now = java.util.Calendar.getInstance().apply { timeInMillis = nowMs }
            val timeFmt = java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault())
            val timeStr = timeFmt.format(target.time)
            val sameDay = target.get(java.util.Calendar.YEAR) == now.get(java.util.Calendar.YEAR) &&
                target.get(java.util.Calendar.DAY_OF_YEAR) == now.get(java.util.Calendar.DAY_OF_YEAR)
            if (sameDay) return "Today $timeStr"
            val tomorrow = java.util.Calendar.getInstance().apply {
                timeInMillis = nowMs
                add(java.util.Calendar.DAY_OF_YEAR, 1)
            }
            val isTomorrow = target.get(java.util.Calendar.YEAR) == tomorrow.get(java.util.Calendar.YEAR) &&
                target.get(java.util.Calendar.DAY_OF_YEAR) == tomorrow.get(java.util.Calendar.DAY_OF_YEAR)
            if (isTomorrow) return "Tomorrow $timeStr"
            val dateFmt = java.text.SimpleDateFormat("MMM d", java.util.Locale.getDefault())
            return "${dateFmt.format(target.time)}, $timeStr"
        }
    }
}
