package com.schedule.app.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters

data class CalendarDayCell(
    val date: LocalDate,
    val isCurrentMonth: Boolean
)

fun buildMonthGrid(
    yearMonth: YearMonth,
    firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY
): List<CalendarDayCell> {
    val firstOfMonth = yearMonth.atDay(1)
    var cursor = firstOfMonth
    while (cursor.dayOfWeek != firstDayOfWeek) {
        cursor = cursor.minusDays(1)
    }

    return List(42) { index ->
        val date = cursor.plusDays(index.toLong())
        CalendarDayCell(
            date = date,
            isCurrentMonth = YearMonth.from(date) == yearMonth
        )
    }
}
