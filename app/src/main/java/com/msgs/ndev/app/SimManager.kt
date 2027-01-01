package com.msgs.ndev.app

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SmsManager
import android.telephony.SubscriptionManager
import androidx.core.content.ContextCompat

data class SimInfo(
    val subscriptionId: Int,
    val slotIndex: Int,
    val label: String,
    val carrierName: String,
)

object SimManager {
    fun hasPhoneStatePermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    fun activeSims(context: Context): List<SimInfo> {
        if (!hasPhoneStatePermission(context)) return emptyList()
        return runCatching {
            val sm = context.getSystemService(SubscriptionManager::class.java) ?: return emptyList()
            sm.activeSubscriptionInfoList.orEmpty()
                .sortedBy { it.simSlotIndex }
                .map { info ->
                    val carrier = info.carrierName?.toString()?.trim().orEmpty()
                    val display = info.displayName?.toString()?.trim().orEmpty()
                    SimInfo(
                        subscriptionId = info.subscriptionId,
                        slotIndex = info.simSlotIndex,
                        label = "SIM ${info.simSlotIndex + 1}",
                        carrierName = display.ifBlank { carrier }.ifBlank { "SIM ${info.simSlotIndex + 1}" },
                    )
                }
        }.getOrDefault(emptyList())
    }

    fun resolveSubscriptionId(preferredSubId: Int?, available: List<SimInfo>): Int? {
        if (available.isEmpty()) return null
        return preferredSubId?.takeIf { id -> available.any { it.subscriptionId == id } }
            ?: available.first().subscriptionId
    }

    fun labelForSubscriptionId(subId: Int?, available: List<SimInfo>): String? {
        if (subId == null || subId < 0 || available.size < 2) return null
        return available.firstOrNull { it.subscriptionId == subId }?.label
    }

    fun smsManagerFor(context: Context, subscriptionId: Int?): SmsManager? {
        val base = context.getSystemService(SmsManager::class.java) ?: return null
        return if (subscriptionId != null && subscriptionId != SubscriptionManager.INVALID_SUBSCRIPTION_ID) {
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    base.createForSubscriptionId(subscriptionId)
                } else {
                    base
                }
            }.getOrDefault(base)
        } else {
            base
        }
    }
}
