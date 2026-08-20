package com.schedule.app.reminder

import com.schedule.app.domain.model.Task
import com.schedule.app.domain.model.TaskStatus
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test

class TaskReminderPolicyTest {
    private val zone = ZoneId.of("Asia/Shanghai")
    private val clock = Clock.fixed(Instant.parse("2026-06-11T04:00:00Z"), zone)

    @Test
    fun active_timed_future_task_creates_reminder() {
        val reminder = task(
            date = LocalDate.of(2026, 6, 12),
            time = LocalTime.of(8, 30)
        ).toTaskReminder(clock, zone)

        assertNotNull(reminder)
        assertEquals(
            Instant.parse("2026-06-12T00:30:00Z").toEpochMilli(),
            reminder?.triggerAtMillis
        )
    }

    @Test
    fun completed_task_does_not_create_reminder() {
        val reminder = task(
            date = LocalDate.of(2026, 6, 12),
            time = LocalTime.of(8, 30),
            status = TaskStatus.COMPLETED
        ).toTaskReminder(clock, zone)

        assertNull(reminder)
    }

    @Test
    fun task_without_time_does_not_create_reminder() {
        assertNull(task(date = LocalDate.of(2026, 6, 12), time = null).toTaskReminder(clock, zone))
    }

    @Test
    fun past_task_does_not_create_reminder() {
        assertNull(
            task(
                date = LocalDate.of(2026, 6, 11),
                time = LocalTime.of(11, 59)
            ).toTaskReminder(clock, zone)
        )
    }

    private fun task(
        date: LocalDate,
        time: LocalTime?,
        status: TaskStatus = TaskStatus.ACTIVE
    ) = Task(
        id = "task-1",
        title = "开会",
        description = "项目同步",
        taskDate = date,
        taskTime = time,
        status = status
    )
}
