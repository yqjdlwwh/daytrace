package com.schedule.app.domain.model

import java.time.Instant
import java.time.LocalDate

enum class RecurrenceFrequency {
    DAILY,
    WEEKLY,
    MONTHLY,
    YEARLY,
    CUSTOM
}

enum class RecurrenceEndType {
    NEVER,
    DATE,
    COUNT
}

data class RecurrenceRule(
    val id: String,
    val taskId: String,
    val frequency: RecurrenceFrequency,
    val intervalValue: Int = 1,
    val weekdays: List<Int> = emptyList(),
    val monthday: Int? = null,
    val customPayload: String? = null,
    val endType: RecurrenceEndType = RecurrenceEndType.NEVER,
    val endDate: LocalDate? = null,
    val occurrenceLimit: Int? = null,
    val isDeleted: Boolean = false,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
)
