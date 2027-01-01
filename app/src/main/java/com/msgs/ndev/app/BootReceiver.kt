package com.msgs.ndev.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.msgs.ndev.app.data.ScheduledMessageStore

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val store = ScheduledMessageStore(context)
        ScheduledMessageStore.planRearm(store.loadAll(), System.currentTimeMillis())
            .forEach { ScheduledMessageReceiver.armAlarm(context, it) }
    }
}
