package com.schedule.app.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteTaskOccurrenceDto(
    @SerialName("id")
    val id: String,
    @SerialName("task_id")
    val taskId: String,
    @SerialName("recurrence_rule_id")
    val recurrenceRuleId: String,
    @SerialName("occurrence_date")
    val occurrenceDate: String,
    @SerialName("occurrence_time")
    val occurrenceTime: String? = null,
    @SerialName("status")
    val status: String = "active",
    @SerialName("override_title")
    val overrideTitle: String? = null,
    @SerialName("override_description")
    val overrideDescription: String? = null,
    @SerialName("override_color")
    val overrideColor: String? = null,
    @SerialName("sort_order")
    val sortOrder: Double = 1.0,
    @SerialName("is_deleted")
    val isDeleted: Boolean = false,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null,
    @SerialName("version")
    val version: Int = 1
)
