package com.schedule.app.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeModeTest {

    @Test
    fun parses_supported_storage_values() {
        assertEquals(ThemeMode.System, ThemeMode.fromStorageValue("system"))
        assertEquals(ThemeMode.Light, ThemeMode.fromStorageValue("light"))
        assertEquals(ThemeMode.Dark, ThemeMode.fromStorageValue("dark"))
    }

    @Test
    fun falls_back_to_system_for_unknown_storage_value() {
        assertEquals(ThemeMode.System, ThemeMode.fromStorageValue("unknown"))
    }

    @Test
    fun resolves_dark_mode_from_selected_theme_mode() {
        assertFalse(ThemeMode.Light.resolveIsDark(systemIsDark = true))
        assertTrue(ThemeMode.Dark.resolveIsDark(systemIsDark = false))
        assertTrue(ThemeMode.System.resolveIsDark(systemIsDark = true))
        assertFalse(ThemeMode.System.resolveIsDark(systemIsDark = false))
    }
}
