package com.schedule.app.ui.screens

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class CalendarModelsTest {
    @Test
    fun week_dates_start_on_monday_and_cross_month() {
        assertEquals(
            listOf("2026-06-29", "2026-06-30", "2026-07-01", "2026-07-02", "2026-07-03", "2026-07-04", "2026-07-05"),
            calendarWeekDates(LocalDate.parse("2026-07-01")).map(LocalDate::toString)
        )
    }

    @Test
    fun zoom_changes_only_one_calendar_level() {
        assertEquals(CalendarViewMode.WEEK, nextCalendarViewMode(CalendarViewMode.MONTH, CalendarZoomDirection.IN))
        assertEquals(CalendarViewMode.DAY, nextCalendarViewMode(CalendarViewMode.WEEK, CalendarZoomDirection.IN))
        assertEquals(CalendarViewMode.WEEK, nextCalendarViewMode(CalendarViewMode.DAY, CalendarZoomDirection.OUT))
        assertEquals(CalendarViewMode.MONTH, nextCalendarViewMode(CalendarViewMode.WEEK, CalendarZoomDirection.OUT))
    }

    @Test
    fun invalid_dates_are_ignored_but_history_is_kept() {
        val index = buildCalendarTaskIndex(
            listOf(
                task("past", "2025-01-02", "08:00"),
                task("invalid", "not-a-date", "09:00")
            )
        )

        assertEquals(listOf(LocalDate.parse("2025-01-02")), index.keys.toList())
        assertFalse(index.values.flatten().any { it.task.id == "invalid" })
    }

    @Test
    fun overlapping_tasks_share_columns() {
        val entries = buildCalendarTaskIndex(
            listOf(
                task("a", "2026-06-16", "09:00"),
                task("b", "2026-06-16", "09:30"),
                task("c", "2026-06-16", "11:00")
            )
        )[LocalDate.parse("2026-06-16")].orEmpty()

        val layouts = layoutTimelineTasks(entries)

        assertEquals(2, layouts.first { it.entry.task.id == "a" }.columnCount)
        assertEquals(1, layouts.first { it.entry.task.id == "c" }.columnCount)
    }

    @Test
    fun task_near_midnight_is_truncated_at_day_end() {
        val entries = buildCalendarTaskIndex(
            listOf(task("late", "2026-06-16", "23:30"))
        )[LocalDate.parse("2026-06-16")].orEmpty()

        assertEquals(30, layoutTimelineTasks(entries).single().durationMinutes)
    }

    @Test
    fun agenda_index_sorts_all_day_then_time_and_keeps_completed_tasks() {
        val date = LocalDate.parse("2026-06-16")
        val completed = task("completed", date.toString(), "08:00")
            .copy(status = FrontendTaskStatus.COMPLETED)
        val allDay = task("all-day", date.toString(), null).copy(isAllDay = true)
        val index = buildCalendarTaskIndex(
            listOf(task("later", date.toString(), "12:00"), completed, allDay)
        )

        assertEquals(listOf("all-day", "completed", "later"), index[date].orEmpty().map { it.task.id })
    }

    @Test
    fun month_cell_summary_shows_three_tasks_and_overflow_count() {
        val entries = buildCalendarTaskIndex(
            (1..5).map { index -> task("task-$index", "2026-06-16", "0$index:00") }
        )[LocalDate.parse("2026-06-16")].orEmpty()

        val summary = monthCellTaskSummary(entries)

        assertEquals(listOf("task-1", "task-2", "task-3"), summary.visible.map { it.task.id })
        assertEquals(2, summary.overflowCount)
    }

    private fun task(id: String, date: String, time: String?) = FrontendTask(
        id = id,
        title = id,
        description = "",
        categoryId = "",
        dateLabel = date,
        timeLabel = time,
        isAllDay = false,
        status = FrontendTaskStatus.ACTIVE,
        colorHex = "#829AA8",
        isImportant = false,
        isUrgent = false
    )
}
