package com.schedule.app.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteAppSettingsDto(
    @SerialName("id")
    val id: String = "default",
    @SerialName("default_view")
    val defaultView: String = "todo",
    @SerialName("week_start_day")
    val weekStartDay: Int = 1,
    @SerialName("default_category_id")
    val defaultCategoryId: String? = null,
    @SerialName("reminder_enabled")
    val reminderEnabled: Boolean = false,
    @SerialName("theme_mode")
    val themeMode: String = "system",
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null
)
