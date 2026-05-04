package com.schedule.app.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalendarMonthGridTest {

    @Test
    fun build_month_grid_returns_six_weeks_with_monday_start() {
        val cells = buildMonthGrid(YearMonth.of(2026, 3), DayOfWeek.MONDAY)

        assertEquals(42, cells.size)
        assertEquals(LocalDate.of(2026, 2, 23), cells.first().date)
        assertEquals(LocalDate.of(2026, 4, 5), cells.last().date)
        assertEquals(31, cells.count { it.isCurrentMonth })
    }

    @Test
    fun build_month_grid_marks_out_of_month_cells() {
        val cells = buildMonthGrid(YearMonth.of(2026, 3), DayOfWeek.MONDAY)

        assertFalse(cells.first().isCurrentMonth)
        assertTrue(cells.first { it.date == LocalDate.of(2026, 3, 1) }.isCurrentMonth)
    }
}
