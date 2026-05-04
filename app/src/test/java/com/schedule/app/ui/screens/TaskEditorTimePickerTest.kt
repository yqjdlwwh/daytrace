package com.schedule.app.ui.screens

import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Test

class TaskEditorTimePickerTest {

    @Test
    fun converts_local_time_to_chinese_twelve_hour_selection() {
        val afternoon = LocalTime.of(14, 44).toChineseTwelveHourSelection()
        val midnight = LocalTime.of(0, 5).toChineseTwelveHourSelection()

        assertEquals(DayPeriod.PM, afternoon.dayPeriod)
        assertEquals(2, afternoon.hour)
        assertEquals(44, afternoon.minute)

        assertEquals(DayPeriod.AM, midnight.dayPeriod)
        assertEquals(12, midnight.hour)
        assertEquals(5, midnight.minute)
    }

    @Test
    fun converts_chinese_twelve_hour_selection_back_to_local_time() {
        val midnight = ChineseTwelveHourSelection(DayPeriod.AM, 12, 5).toLocalTime()
        val afternoon = ChineseTwelveHourSelection(DayPeriod.PM, 2, 44).toLocalTime()

        assertEquals(LocalTime.of(0, 5), midnight)
        assertEquals(LocalTime.of(14, 44), afternoon)
    }

    @Test
    fun formats_local_time_for_task_editor_field() {
        assertEquals("下午 02:44", formatChineseTwelveHourTime(LocalTime.of(14, 44)))
        assertEquals("上午 12:05", formatChineseTwelveHourTime(LocalTime.of(0, 5)))
        assertEquals("", formatChineseTwelveHourTime(null))
    }
}
