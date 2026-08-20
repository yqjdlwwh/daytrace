package com.schedule.app.data

import com.schedule.app.domain.TaskCategory
import com.schedule.app.domain.TaskListItem
import com.schedule.app.domain.model.Category
import com.schedule.app.domain.model.OccurrenceStatus
import com.schedule.app.domain.model.RecurrenceEndType
import com.schedule.app.domain.model.RecurrenceFrequency
import com.schedule.app.domain.model.RecurrenceRule
import com.schedule.app.domain.model.Task
import com.schedule.app.domain.model.TaskOccurrence
import com.schedule.app.domain.model.TaskSourceType
import com.schedule.app.domain.model.TaskStatus
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Serializable
data class RemoteTaskDto(
    @SerialName("id")
    val id: String,
    @SerialName("title")
    val title: String,
    @SerialName("is_completed")
    val isCompleted: Boolean? = null,
    @SerialName("sort_order")
    val sortOrder: Double,
    @SerialName("category")
    val category: String? = null,
    @SerialName("description")
    val description: String = "",
    @SerialName("category_id")
    val categoryId: String? = null,
    @SerialName("task_date")
    val taskDate: String = "",
    @SerialName("task_time")
    val taskTime: String? = null,
    @SerialName("is_all_day")
    val isAllDay: Boolean = false,
    @SerialName("status")
    val status: String? = null,
    @SerialName("display_color")
    val displayColor: String? = null,
    @SerialName("importance_level")
    val importanceLevel: Int = 0,
    @SerialName("urgency_level")
    val urgencyLevel: Int = 0,
    @SerialName("source_type")
    val sourceType: String = "single",
    @SerialName("recurrence_rule_id")
    val recurrenceRuleId: String? = null,
    @SerialName("user_id")
    val userId: String? = null,
    @SerialName("is_deleted")
    val isDeleted: Boolean = false,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null,
    @SerialName("version")
    val version: Int = 1
)

fun RemoteTaskDto.toDomain(): TaskListItem =
    TaskListItem(
        id = id,
        title = title,
        isCompleted = parseTaskStatus(status, isCompleted) == TaskStatus.COMPLETED,
        sortOrder = sortOrder,
        category = when ((categoryId ?: category ?: "work").lowercase()) {
            "life" -> TaskCategory.LIFE
            else -> TaskCategory.WORK
        }
    )

fun TaskListItem.toRemotePayload(): RemoteTaskDto =
    RemoteTaskDto(
        id = id,
        title = title,
        isCompleted = null,
        sortOrder = sortOrder,
        category = null,
        categoryId = null,
        status = if (isCompleted) "completed" else "active"
    )

fun RemoteTaskDto.toTask(): Task =
    Task(
        id = id,
        title = title,
        description = description,
        categoryId = categoryId ?: category ?: "work",
        taskDate = parseLocalDate(taskDate),
        taskTime = taskTime?.let(::parseLocalTime),
        isAllDay = isAllDay,
        status = parseTaskStatus(status, isCompleted),
        displayColor = displayColor,
        importanceLevel = importanceLevel,
        urgencyLevel = urgencyLevel,
        sortOrder = sortOrder,
        sourceType = parseTaskSourceType(sourceType),
        recurrenceRuleId = recurrenceRuleId,
        isDeleted = isDeleted,
        createdAt = createdAt?.let(::parseInstant),
        updatedAt = updatedAt?.let(::parseInstant),
        version = version
    )

fun Task.toRemotePayload(userId: String? = null): RemoteTaskDto =
    RemoteTaskDto(
        id = id,
        title = title,
        isCompleted = null,
        sortOrder = sortOrder,
        category = null,
        description = description,
        categoryId = categoryId?.takeIf(String::isUuid),
        taskDate = taskDate.toString(),
        taskTime = taskTime?.format(DateTimeFormatter.ofPattern("HH:mm")),
        isAllDay = isAllDay,
        status = status.remoteValue,
        displayColor = displayColor,
        importanceLevel = importanceLevel,
        urgencyLevel = urgencyLevel,
        sourceType = sourceType.remoteValue,
        recurrenceRuleId = recurrenceRuleId,
        userId = userId,
        isDeleted = isDeleted,
        createdAt = createdAt?.toString(),
        updatedAt = updatedAt?.toString(),
        version = version
    )

fun RemoteCategoryDto.toDomain(): Category =
    Category(
        id = id,
        name = name,
        color = color,
        sortOrder = sortOrder,
        isDeleted = isDeleted,
        createdAt = createdAt?.let(::parseInstant),
        updatedAt = updatedAt?.let(::parseInstant)
    )

fun Category.toRemotePayload(userId: String? = null): RemoteCategoryDto =
    RemoteCategoryDto(
        id = id,
        name = name,
        color = color,
        sortOrder = sortOrder,
        userId = userId,
        isDeleted = isDeleted,
        createdAt = createdAt?.toString(),
        updatedAt = updatedAt?.toString()
    )

fun RemoteRecurrenceRuleDto.toDomain(): RecurrenceRule =
    RecurrenceRule(
        id = id,
        taskId = taskId,
        frequency = frequency.toRecurrenceFrequency(),
        intervalValue = intervalValue,
        weekdays = weekdays
            ?.split(",")
            ?.mapNotNull { it.trim().takeIf(String::isNotEmpty)?.toIntOrNull() }
            .orEmpty(),
        monthday = monthday,
        customPayload = customPayload,
        endType = endType.toRecurrenceEndType(),
        endDate = endDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
        occurrenceLimit = occurrenceLimit,
        isDeleted = isDeleted,
        createdAt = createdAt?.let(::parseInstant),
        updatedAt = updatedAt?.let(::parseInstant)
    )

fun RecurrenceRule.toRemotePayload(): RemoteRecurrenceRuleDto =
    RemoteRecurrenceRuleDto(
        id = id,
        taskId = taskId,
        frequency = frequency.remoteValue,
        intervalValue = intervalValue,
        weekdays = weekdays.takeIf { it.isNotEmpty() }?.joinToString(","),
        monthday = monthday,
        customPayload = customPayload,
        endType = endType.remoteValue,
        endDate = endDate?.toString(),
        occurrenceLimit = occurrenceLimit,
        isDeleted = isDeleted,
        createdAt = createdAt?.toString(),
        updatedAt = updatedAt?.toString()
    )

fun RemoteTaskOccurrenceDto.toDomain(): TaskOccurrence =
    TaskOccurrence(
        id = id,
        taskId = taskId,
        recurrenceRuleId = recurrenceRuleId,
        occurrenceDate = runCatching { LocalDate.parse(occurrenceDate) }.getOrDefault(LocalDate.now()),
        occurrenceTime = occurrenceTime?.let { runCatching { LocalTime.parse(it) }.getOrNull() },
        status = status.toOccurrenceStatus(),
        overrideTitle = overrideTitle,
        overrideDescription = overrideDescription,
        overrideColor = overrideColor,
        sortOrder = sortOrder,
        isDeleted = isDeleted,
        createdAt = createdAt?.let(::parseInstant),
        updatedAt = updatedAt?.let(::parseInstant),
        version = version
    )

fun TaskOccurrence.toRemotePayload(): RemoteTaskOccurrenceDto =
    RemoteTaskOccurrenceDto(
        id = id,
        taskId = taskId,
        recurrenceRuleId = recurrenceRuleId,
        occurrenceDate = occurrenceDate.toString(),
        occurrenceTime = occurrenceTime?.toString(),
        status = status.remoteValue,
        overrideTitle = overrideTitle,
        overrideDescription = overrideDescription,
        overrideColor = overrideColor,
        sortOrder = sortOrder,
        isDeleted = isDeleted,
        createdAt = createdAt?.toString(),
        updatedAt = updatedAt?.toString(),
        version = version
    )

private fun parseTaskStatus(value: String?, isCompleted: Boolean?): TaskStatus =
    when (value?.lowercase()) {
        "completed" -> TaskStatus.COMPLETED
        "archived" -> TaskStatus.ARCHIVED
        "active" -> TaskStatus.ACTIVE
        else -> if (isCompleted == true) TaskStatus.COMPLETED else TaskStatus.ACTIVE
    }

private fun parseTaskSourceType(value: String): TaskSourceType =
    when (value.lowercase()) {
        "recurring_master" -> TaskSourceType.RECURRING_MASTER
        else -> TaskSourceType.SINGLE
    }

private fun parseLocalDate(value: String): LocalDate =
    runCatching { LocalDate.parse(value) }.getOrDefault(LocalDate.now())

private fun parseLocalTime(value: String): LocalTime =
    runCatching { LocalTime.parse(value) }.getOrDefault(LocalTime.MIDNIGHT)

private fun parseInstant(value: String): Instant =
    runCatching { Instant.parse(value) }.getOrDefault(Instant.EPOCH)

private fun String.isUuid(): Boolean =
    matches(UuidPattern)

private val UuidPattern =
    Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")

private val TaskStatus.remoteValue: String
    get() = when (this) {
        TaskStatus.ACTIVE -> "active"
        TaskStatus.COMPLETED -> "completed"
        TaskStatus.ARCHIVED -> "archived"
    }

private val TaskSourceType.remoteValue: String
    get() = when (this) {
        TaskSourceType.SINGLE -> "single"
        TaskSourceType.RECURRING_MASTER -> "recurring_master"
    }

private fun String.toRecurrenceFrequency(): RecurrenceFrequency =
    when (lowercase()) {
        "daily" -> RecurrenceFrequency.DAILY
        "weekly" -> RecurrenceFrequency.WEEKLY
        "monthly" -> RecurrenceFrequency.MONTHLY
        "yearly" -> RecurrenceFrequency.YEARLY
        else -> RecurrenceFrequency.CUSTOM
    }

private fun String.toRecurrenceEndType(): RecurrenceEndType =
    when (lowercase()) {
        "date" -> RecurrenceEndType.DATE
        "count" -> RecurrenceEndType.COUNT
        else -> RecurrenceEndType.NEVER
    }

private val RecurrenceFrequency.remoteValue: String
    get() = when (this) {
        RecurrenceFrequency.DAILY -> "daily"
        RecurrenceFrequency.WEEKLY -> "weekly"
        RecurrenceFrequency.MONTHLY -> "monthly"
        RecurrenceFrequency.YEARLY -> "yearly"
        RecurrenceFrequency.CUSTOM -> "custom"
    }

private val RecurrenceEndType.remoteValue: String
    get() = when (this) {
        RecurrenceEndType.NEVER -> "never"
        RecurrenceEndType.DATE -> "date"
        RecurrenceEndType.COUNT -> "count"
    }

private fun String.toOccurrenceStatus(): OccurrenceStatus =
    when (lowercase()) {
        "completed" -> OccurrenceStatus.COMPLETED
        "skipped" -> OccurrenceStatus.SKIPPED
        else -> OccurrenceStatus.ACTIVE
    }

private val OccurrenceStatus.remoteValue: String
    get() = when (this) {
        OccurrenceStatus.ACTIVE -> "active"
        OccurrenceStatus.COMPLETED -> "completed"
        OccurrenceStatus.SKIPPED -> "skipped"
    }
