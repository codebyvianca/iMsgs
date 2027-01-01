package com.msgs.ndev.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class V312SimBadgeTest {
    @Test
    fun labelShownOnlyForDualSimWithMatchingActiveSubId() {
        val single = listOf(SimInfo(1, 0, "SIM 1", "Jio"))
        val dual = listOf(
            SimInfo(1, 0, "SIM 1", "Jio"),
            SimInfo(2, 1, "SIM 2", "Jio"),
        )
        assertNull(SimManager.labelForSubscriptionId(1, single))
        assertEquals("SIM 1", SimManager.labelForSubscriptionId(1, dual))
        assertEquals("SIM 2", SimManager.labelForSubscriptionId(2, dual))
        assertNull(SimManager.labelForSubscriptionId(99, dual))
        assertNull(SimManager.labelForSubscriptionId(-1, dual))
        assertNull(SimManager.labelForSubscriptionId(null, dual))
    }
}
