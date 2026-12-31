package com.msgs.ndev.app

import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class SageThemeContrastTest {
    private fun luminance(hex: Long): Double {
        fun ch(shift: Int): Double {
            val s = ((hex shr shift) and 0xFF) / 255.0
            return if (s <= 0.03928) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * ch(16) + 0.7152 * ch(8) + 0.0722 * ch(0)
    }

    private fun ratio(a: Long, b: Long): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
    }

    @Test
    fun sageCreamLightMeetsWcag() {
        val bg = 0xF6F3EAL
        val card = 0xFAF8F2L
        val label = 0x1E241DL
        val secondary = 0x535D4FL
        val accent = 0x4B6850L
        val onAccent = 0xFAF8F2L
        val destructive = 0xAE3A2BL
        val green = 0x3E6B47L

        assertTrue("label/bg=${ratio(label, bg)}", ratio(label, bg) >= 4.5)
        assertTrue("secondary/bg=${ratio(secondary, bg)}", ratio(secondary, bg) >= 4.5)
        assertTrue("secondary/card=${ratio(secondary, card)}", ratio(secondary, card) >= 4.5)
        assertTrue("onAccent/accent=${ratio(onAccent, accent)}", ratio(onAccent, accent) >= 4.5)
        assertTrue("accent/bg=${ratio(accent, bg)}", ratio(accent, bg) >= 4.5)
        assertTrue("destructive/bg=${ratio(destructive, bg)}", ratio(destructive, bg) >= 4.5)
        assertTrue("green/bg=${ratio(green, bg)}", ratio(green, bg) >= 4.5)
    }

    @Test
    fun sageCreamDarkMeetsWcag() {
        val bg = 0x141914L
        val card = 0x1E251DL
        val label = 0xF2EFE6L
        val secondary = 0xB5BDAEL
        val accent = 0x98B89BL
        val onAccent = 0x111811L
        val destructive = 0xEE897CL
        val green = 0x86C591L

        assertTrue("label/bg=${ratio(label, bg)}", ratio(label, bg) >= 4.5)
        assertTrue("secondary/bg=${ratio(secondary, bg)}", ratio(secondary, bg) >= 4.5)
        assertTrue("secondary/card=${ratio(secondary, card)}", ratio(secondary, card) >= 4.5)
        assertTrue("onAccent/accent=${ratio(onAccent, accent)}", ratio(onAccent, accent) >= 4.5)
        assertTrue("accent/bg=${ratio(accent, bg)}", ratio(accent, bg) >= 4.5)
        assertTrue("destructive/bg=${ratio(destructive, bg)}", ratio(destructive, bg) >= 4.5)
        assertTrue("green/bg=${ratio(green, bg)}", ratio(green, bg) >= 4.5)
    }
}
