package com.schedule.app.ui.theme

enum class ThemeMode(val storageValue: String) {
    System("system"),
    Light("light"),
    Dark("dark");

    fun resolveIsDark(systemIsDark: Boolean): Boolean =
        when (this) {
            System -> systemIsDark
            Light -> false
            Dark -> true
        }

    companion object {
        fun fromStorageValue(value: String?): ThemeMode =
            entries.firstOrNull { it.storageValue == value } ?: System
    }
}
