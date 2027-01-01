package com.msgs.ndev.app

import com.msgs.ndev.app.data.Parsers

object ActiveConversationManager {
    @Volatile
    private var activeNormalizedAddress: String? = null

    fun setActive(address: String?) {
        activeNormalizedAddress = address?.let { Parsers.normalizeAddress(it) }?.takeIf { it.isNotBlank() }
    }

    fun isActive(address: String): Boolean {
        val current = activeNormalizedAddress ?: return false
        return current == Parsers.normalizeAddress(address)
    }
}
