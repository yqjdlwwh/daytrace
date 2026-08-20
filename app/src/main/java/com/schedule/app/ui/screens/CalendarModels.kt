package com.schedule.app.ui.screens

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters

enum class CalendarViewMode {
    MONTH,
    WEEK,
    DAY,
    AGENDA
}

enum class CalendarZoomDirection {
    IN,
    OUT
}

data class CalendarTaskEntry(
    val task: FrontendTask,
    val date: LocalDate,
    val time: LocalTime?
)

data class TimelineTaskLayout(
    val entry: CalendarTaskEntry,
    val startMinute: Int,
    val durationMinutes: Int,
    val column: Int,
    val columnCount: Int
)

data class MonthCellTaskSummary(
    val visible: List<CalendarTaskEntry>,
    val overflowCount: Int
)

fun monthCellTaskSummary(
    entries: List<CalendarTaskEntry>,
    visibleLimit: Int = 3
): MonthCellTaskSummary =
    MonthCellTaskSummary(
        visible = entries.take(visibleLimit),
        overflowCount = (entries.size - visibleLimit).coerceAtLeast(0)
    )

fun calendarWeekStart(date: LocalDate): LocalDate =
    date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

fun calendarWeekDates(date: LocalDate): List<LocalDate> {
    val start = calendarWeekStart(date)
    return List(7) { start.plusDays(it.toLong()) }
}

fun nextCalendarViewMode(
    current: CalendarViewMode,
    direction: CalendarZoomDirection
): CalendarViewMode = when (current) {
    CalendarViewMode.MONTH ->
        if (direction == CalendarZoomDirection.IN) CalendarViewMode.WEEK else current
    CalendarViewMode.WEEK ->
        if (direction == CalendarZoomDirection.IN) CalendarViewMode.DAY else CalendarViewMode.MONTH
    CalendarViewMode.DAY ->
        if (direction == CalendarZoomDirection.OUT) CalendarViewMode.WEEK else current
    CalendarViewMode.AGENDA -> current
}

fun buildCalendarTaskIndex(tasks: List<FrontendTask>): Map<LocalDate, List<CalendarTaskEntry>> =
    tasks.mapNotNull { task ->
        val date = runCatching { LocalDate.parse(task.dateLabel) }.getOrNull() ?: return@mapNotNull null
        val time = task.timeLabel?.let { runCatching { LocalTime.parse(it) }.getOrNull() }
        CalendarTaskEntry(task = task, date = date, time = time)
    }
        .groupBy(CalendarTaskEntry::date)
        .mapValues { (_, entries) ->
            entries.sortedWith(
                compareBy<CalendarTaskEntry>(
                    { if (it.task.isAllDay || it.time == null) 0 else 1 },
                    { it.time ?: LocalTime.MIN },
                    { it.task.title.lowercase() },
                    { it.task.id }
                )
            )
        }

fun layoutTimelineTasks(entries: List<CalendarTaskEntry>): List<TimelineTaskLayout> {
    val timed = entries
        .filter { it.time != null && !it.task.isAllDay }
        .sortedWith(compareBy({ it.time }, { it.task.title }, { it.task.id }))

    val result = mutableListOf<TimelineTaskLayout>()
    var group = mutableListOf<CalendarTaskEntry>()
    var groupEnd = -1

    fun flushGroup() {
        if (group.isEmpty()) return
        val columnEnds = mutableListOf<Int>()
        val assigned = group.map { entry ->
            val start = entry.time!!.hour * 60 + entry.time.minute
            val end = minOf(24 * 60, start + 60)
            val column = columnEnds.indexOfFirst { it <= start }.let { available ->
                if (available >= 0) {
                    columnEnds[available] = end
                    available
                } else {
                    columnEnds += end
                    columnEnds.lastIndex
                }
            }
            Triple(entry, start, column)
        }
        val columnCount = columnEnds.size.coerceAtLeast(1)
        assigned.forEach { (entry, start, column) ->
            result += TimelineTaskLayout(
                entry = entry,
                startMinute = start,
                durationMinutes = minOf(60, 24 * 60 - start),
                column = column,
                columnCount = columnCount
            )
        }
        group = mutableListOf()
        groupEnd = -1
    }

    timed.forEach { entry ->
        val start = entry.time!!.hour * 60 + entry.time.minute
        val end = minOf(24 * 60, start + 60)
        if (group.isNotEmpty() && start >= groupEnd) flushGroup()
        group += entry
        groupEnd = maxOf(groupEnd, end)
    }
    flushGroup()
    return result
}
