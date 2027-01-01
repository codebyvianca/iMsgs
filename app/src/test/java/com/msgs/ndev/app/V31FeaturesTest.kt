package com.msgs.ndev.app

import com.msgs.ndev.app.data.AppSettings
import org.junit.Assert.assertFalse
import org.junit.Test

class V31FeaturesTest {
    @Test
    fun securityAndAccessibilityDefaultsAreSafeAndOptIn() {
        val defaults = AppSettings()
        assertFalse(defaults.biometricLockEnabled)
        assertFalse(defaults.reduceTransparency)
        assertFalse(defaults.reduceMotion)
    }
}
