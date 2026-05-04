package com.schedule.app.domain.model

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

enum class TaskStatus {
    ACTIVE,
    COMPLETED,
    ARCHIVED
}

enum class TaskSourceType {
    SINGLE,
    RECURRING_MASTER
}

data class Task(
    val id: String,
    val title: String,
    val description: String = "",
    val categoryId: String? = null,
    val taskDate: LocalDate,
    val taskTime: LocalTime? = null,
    val isAllDay: Boolean = false,
    val status: TaskStatus = TaskStatus.ACTIVE,
    val displayColor: String? = null,
    val importanceLevel: Int = 0,
    val urgencyLevel: Int = 0,
    val sortOrder: Double = 1.0,
    val sourceType: TaskSourceType = TaskSourceType.SINGLE,
    val recurrenceRuleId: String? = null,
    val isDeleted: Boolean = false,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null,
    val version: Int = 1
) {
    val isCompleted: Boolean
        get() = status == TaskStatus.COMPLETED
}
