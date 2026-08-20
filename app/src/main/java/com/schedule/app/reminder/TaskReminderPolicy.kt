package com.schedule.app.reminder

import com.schedule.app.domain.model.Task
import com.schedule.app.domain.model.TaskStatus
import java.time.Clock
import java.time.ZoneId

data class TaskReminder(
    val taskId: String,
    val title: String,
    val description: String,
    val triggerAtMillis: Long
)

fun Task.toTaskReminder(
    clock: Clock = Clock.systemDefaultZone(),
    zoneId: ZoneId = ZoneId.systemDefault()
): TaskReminder? {
    val time = taskTime ?: return null
    if (isAllDay || isDeleted || status != TaskStatus.ACTIVE) return null

    val triggerAtMillis = taskDate
        .atTime(time)
        .atZone(zoneId)
        .toInstant()
        .toEpochMilli()
    if (triggerAtMillis <= clock.millis()) return null

    return TaskReminder(
        taskId = id,
        title = title,
        description = description.take(160),
        triggerAtMillis = triggerAtMillis
    )
}
