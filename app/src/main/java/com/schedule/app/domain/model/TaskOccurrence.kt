package com.schedule.app.domain.model

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

enum class OccurrenceStatus {
    ACTIVE,
    COMPLETED,
    SKIPPED
}

data class TaskOccurrence(
    val id: String,
    val taskId: String,
    val recurrenceRuleId: String,
    val occurrenceDate: LocalDate,
    val occurrenceTime: LocalTime? = null,
    val status: OccurrenceStatus = OccurrenceStatus.ACTIVE,
    val overrideTitle: String? = null,
    val overrideDescription: String? = null,
    val overrideColor: String? = null,
    val sortOrder: Double = 1.0,
    val isDeleted: Boolean = false,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null,
    val version: Int = 1
)
