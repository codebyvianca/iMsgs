package com.msgs.ndev.app

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Telephony
import kotlin.concurrent.thread

class MarkReadReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val sender = intent.getStringExtra(SmsReceiver.EXTRA_SENDER) ?: return
        val notificationId = intent.getIntExtra(SmsReceiver.EXTRA_THREAD_ID, -1)
        val pendingResult = goAsync()
        val appContext = context.applicationContext

        thread(name = "mark-read") {
            try {
                runCatching {
                    val values = ContentValues().apply {
                        put(Telephony.Sms.READ, 1)
                        put(Telephony.Sms.SEEN, 1)
                    }
                    appContext.contentResolver.update(
                        Telephony.Sms.Inbox.CONTENT_URI,
                        values,
                        "${Telephony.Sms.ADDRESS} = ? AND ${Telephony.Sms.READ} = 0",
                        arrayOf(sender),
                    )
                }

                val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                if (notificationId != -1) {
                    nm.cancel(notificationId)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    val remaining = nm.activeNotifications.filter {
                        it.notification.group == SmsReceiver.GROUP_KEY_SMS &&
                            it.id != SmsReceiver.SUMMARY_NOTIFICATION_ID
                    }
                    if (remaining.isEmpty()) {
                        nm.cancel(SmsReceiver.SUMMARY_NOTIFICATION_ID)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
