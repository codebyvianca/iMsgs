package com.msgs.ndev.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.msgs.ndev.app.data.ScheduledMessageStore

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val store = ScheduledMessageStore(context)
        val now = System.currentTimeMillis()
        val (due, future) = ScheduledMessageStore.partitionDue(store.loadAll(), now)
        future.forEach { ScheduledMessageReceiver.armAlarm(context, it) }
        due.forEachIndexed { idx, item ->
            ScheduledMessageReceiver.armAlarm(context, item.copy(triggerAtMs = now + 5_000L + idx * 1_500L))
        }
    }
}
