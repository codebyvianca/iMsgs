package com.msgs.ndev.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.msgs.ndev.app.data.ScheduledMessageStore
import com.msgs.ndev.app.data.ScheduledSms
import kotlin.concurrent.thread

class ScheduledMessageReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra(EXTRA_ID)
        val address = intent.getStringExtra(EXTRA_ADDRESS)?.takeIf { it.isNotBlank() } ?: return
        val body = intent.getStringExtra(EXTRA_BODY)?.takeIf { it.isNotBlank() } ?: return
        val subId = intent.getIntExtra(EXTRA_SUB_ID, -1).takeIf { it >= 0 }
        val pendingResult = goAsync()
        val appContext = context.applicationContext

        thread(name = "scheduled-sms") {
            try {
                if (id != null) {
                    val store = ScheduledMessageStore(appContext)
                    if (store.get(id) == null) return@thread
                    store.remove(id)
                }
                val smsManager = SimManager.smsManagerFor(appContext, subId) ?: return@thread
                val parts = smsManager.divideMessage(body)
                if (parts.size > 1) {
                    smsManager.sendMultipartTextMessage(address, null, parts, null, null)
                } else {
                    smsManager.sendTextMessage(address, null, body, null, null)
                }
                if (DefaultSmsApp.isDefault(appContext)) {
                    runCatching {
                        val values = ContentValues().apply {
                            put(Telephony.Sms.ADDRESS, address)
                            put(Telephony.Sms.BODY, body)
                            put(Telephony.Sms.DATE, System.currentTimeMillis())
                            put(Telephony.Sms.READ, 1)
                            put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_SENT)
                        }
                        appContext.contentResolver.insert(Telephony.Sms.Sent.CONTENT_URI, values)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val EXTRA_ID = "scheduled_id"
        const val EXTRA_ADDRESS = "scheduled_address"
        const val EXTRA_BODY = "scheduled_body"
        const val EXTRA_SUB_ID = "scheduled_sub_id"

        fun schedule(context: Context, address: String, body: String, triggerAtMs: Long, subscriptionId: Int? = null): ScheduledSms {
            val item = ScheduledSms(
                address = address,
                body = body,
                triggerAtMs = triggerAtMs,
                subscriptionId = subscriptionId,
            )
            ScheduledMessageStore(context).add(item)
            armAlarm(context, item)
            return item
        }

        fun armAlarm(context: Context, item: ScheduledSms) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val pi = pendingIntent(context, item)
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, item.triggerAtMs, pi)
        }

        fun cancel(context: Context, id: String) {
            val store = ScheduledMessageStore(context)
            val existing = store.get(id)
            store.remove(id)
            if (existing != null) {
                val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                am.cancel(pendingIntent(context, existing))
            }
        }

        private fun pendingIntent(context: Context, item: ScheduledSms): PendingIntent {
            val requestCode = item.id.hashCode() and 0x7fffffff
            val intent = Intent(context, ScheduledMessageReceiver::class.java).apply {
                putExtra(EXTRA_ID, item.id)
                putExtra(EXTRA_ADDRESS, item.address)
                putExtra(EXTRA_BODY, item.body)
                putExtra(EXTRA_SUB_ID, item.subscriptionId ?: -1)
            }
            return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }
    }
}
