package com.msgs.ndev.app

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import kotlin.concurrent.thread

class DeleteMessageReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val sender = intent.getStringExtra(SmsReceiver.EXTRA_SENDER) ?: return
        val notificationId = intent.getIntExtra(SmsReceiver.EXTRA_THREAD_ID, -1)
        val pendingResult = goAsync()
        val appContext = context.applicationContext

        thread(name = "notif-delete") {
            try {
                if (DefaultSmsApp.isDefault(appContext)) {
                    runCatching {
                        val latestId = appContext.contentResolver.query(
                            Telephony.Sms.Inbox.CONTENT_URI,
                            arrayOf(Telephony.Sms._ID),
                            "${Telephony.Sms.ADDRESS} = ?",
                            arrayOf(sender),
                            "${Telephony.Sms.DATE} DESC LIMIT 1",
                        )?.use { c -> if (c.moveToFirst()) c.getString(0) else null }
                        if (latestId != null) {
                            appContext.contentResolver.delete(
                                Telephony.Sms.CONTENT_URI,
                                "${Telephony.Sms._ID} = ?",
                                arrayOf(latestId),
                            )
                        }
                    }
                }
                val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                if (notificationId != -1) nm.cancel(notificationId)
                val remaining = nm.activeNotifications.filter {
                    it.notification.group == SmsReceiver.GROUP_KEY_SMS &&
                        it.id != SmsReceiver.SUMMARY_NOTIFICATION_ID
                }
                if (remaining.isEmpty()) nm.cancel(SmsReceiver.SUMMARY_NOTIFICATION_ID)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
