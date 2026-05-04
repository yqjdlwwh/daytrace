package com.schedule.app.ui.screens

import java.time.LocalTime

enum class DayPeriod {
    AM,
    PM
}

data class ChineseTwelveHourSelection(
    val dayPeriod: DayPeriod,
    val hour: Int,
    val minute: Int
) {
    fun toLocalTime(): LocalTime {
        val normalizedHour = hour.coerceIn(1, 12)
        val normalizedMinute = minute.coerceIn(0, 59)

        val hour24 = when (dayPeriod) {
            DayPeriod.AM -> if (normalizedHour == 12) 0 else normalizedHour
            DayPeriod.PM -> if (normalizedHour == 12) 12 else normalizedHour + 12
        }

        return LocalTime.of(hour24, normalizedMinute)
    }
}

fun LocalTime.toChineseTwelveHourSelection(): ChineseTwelveHourSelection {
    val dayPeriod = if (hour >= 12) DayPeriod.PM else DayPeriod.AM
    val hour12 = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }

    return ChineseTwelveHourSelection(
        dayPeriod = dayPeriod,
        hour = hour12,
        minute = minute
    )
}

fun formatChineseTwelveHourTime(time: LocalTime?): String {
    if (time == null) return ""

    val selection = time.toChineseTwelveHourSelection()
    val dayPeriodLabel = if (selection.dayPeriod == DayPeriod.AM) "上午" else "下午"

    return "$dayPeriodLabel %02d:%02d".format(selection.hour, selection.minute)
}
