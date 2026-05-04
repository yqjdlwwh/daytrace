package com.schedule.app.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteRecurrenceRuleDto(
    @SerialName("id")
    val id: String,
    @SerialName("task_id")
    val taskId: String,
    @SerialName("frequency")
    val frequency: String,
    @SerialName("interval_value")
    val intervalValue: Int = 1,
    @SerialName("weekdays")
    val weekdays: String? = null,
    @SerialName("monthday")
    val monthday: Int? = null,
    @SerialName("custom_payload")
    val customPayload: String? = null,
    @SerialName("end_type")
    val endType: String = "never",
    @SerialName("end_date")
    val endDate: String? = null,
    @SerialName("occurrence_limit")
    val occurrenceLimit: Int? = null,
    @SerialName("is_deleted")
    val isDeleted: Boolean = false,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null
)
