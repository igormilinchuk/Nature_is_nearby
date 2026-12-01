package com.example.nature.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeModeTest {

    @Test
    fun fromStorage_readsSavedNames() {
        assertEquals(ThemeMode.DARK, ThemeMode.fromStorage("DARK"))
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromStorage("LIGHT"))
    }

    @Test
    fun fromStorage_fallsBackToSystem() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorage(null))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorage("purple"))
    }

    @Test
    fun isDark_followsSystemOnlyInSystemMode() {
        assertTrue(ThemeMode.SYSTEM.isDark(systemInDark = true))
        assertFalse(ThemeMode.SYSTEM.isDark(systemInDark = false))
        assertTrue(ThemeMode.DARK.isDark(systemInDark = false))
        assertFalse(ThemeMode.LIGHT.isDark(systemInDark = true))
    }
}
