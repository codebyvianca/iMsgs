package com.msgs.ndev.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.msgs.ndev.app.data.MessagesRepository
import com.msgs.ndev.app.data.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DefaultSmsChangedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.ACTION_DEFAULT_SMS_PACKAGE_CHANGED) return
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (DefaultSmsApp.isDefault(appContext)) {
                    MessagesRepository(appContext, SettingsStore(appContext)).sync()
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
