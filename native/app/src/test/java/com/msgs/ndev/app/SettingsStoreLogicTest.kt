package com.msgs.ndev.app

import com.msgs.ndev.app.data.AppIconChoice
import com.msgs.ndev.app.data.SettingsStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsStoreLogicTest {
    @Test
    fun iconAliasOrderAlwaysEnablesSelectedFirst() {
        AppIconChoice.entries.forEach { selected ->
            val order = SettingsStore.iconAliasOrder(selected)
            assertEquals(AppIconChoice.entries.size, order.size)
            assertEquals(selected to true, order.first())
            assertTrue(order.drop(1).all { !it.second })
        }
    }
}
