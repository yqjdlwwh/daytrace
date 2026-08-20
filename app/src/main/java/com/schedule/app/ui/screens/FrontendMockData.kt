package com.schedule.app.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.schedule.app.domain.model.Task
import com.schedule.app.domain.model.TaskStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

data class FrontendCategory(
    val id: String,
    val name: String,
    val colorHex: String
)

enum class FrontendTaskStatus {
    ACTIVE,
    COMPLETED
}

data class FrontendTask(
    val id: String,
    val title: String,
    val description: String,
    val categoryId: String,
    val dateLabel: String,
    val timeLabel: String?,
    val isAllDay: Boolean,
    val status: FrontendTaskStatus,
    val colorHex: String,
    val isImportant: Boolean,
    val isUrgent: Boolean
)

data class FrontendTaskSection(
    val status: FrontendTaskStatus,
    val tasks: List<FrontendTask>
)

enum class FrontendQuadrantType {
    IMPORTANT_AND_URGENT,
    IMPORTANT_NOT_URGENT,
    NOT_IMPORTANT_BUT_URGENT,
    NOT_IMPORTANT_NOT_URGENT
}

data class FrontendQuadrant(
    val type: FrontendQuadrantType,
    val title: String,
    val colorHex: String,
    val tasks: List<FrontendTask>
)

data class FrontendStatsSnapshot(
    val totalCount: Int,
    val activeCount: Int,
    val completedCount: Int,
    val completionRateLabel: String
)

data class FrontendStatsBarPoint(
    val label: String,
    val createdCount: Int,
    val completedCount: Int
)

data class FrontendTodayTaskScope(
    val todayTasks: List<FrontendTask>,
    val overdueActiveTasks: List<FrontendTask>,
    val futureTasks: List<FrontendTask>
)

sealed interface FrontendStatsRange {
    data object SevenDays : FrontendStatsRange
    data object ThirtyDays : FrontendStatsRange
    data class Custom(val startDate: LocalDate, val endDate: LocalDate) : FrontendStatsRange
}

data class FrontendStatsDateWindow(
    val startDate: LocalDate,
    val endDate: LocalDate,
    val label: String
)

val frontendMockCategories = emptyList<FrontendCategory>()

val frontendMockTasks = emptyList<FrontendTask>()

fun buildFrontendTodoSections(tasks: List<FrontendTask>): List<FrontendTaskSection> =
    listOf(
        FrontendTaskSection(
            status = FrontendTaskStatus.ACTIVE,
            tasks = tasks.filter { it.status == FrontendTaskStatus.ACTIVE }
        ),
        FrontendTaskSection(
            status = FrontendTaskStatus.COMPLETED,
            tasks = tasks.filter { it.status == FrontendTaskStatus.COMPLETED }
        )
    )

fun buildFrontendTodayTaskScope(
    tasks: List<FrontendTask>,
    today: LocalDate = LocalDate.now()
): FrontendTodayTaskScope {
    val visibleTasks = tasks.filter { it.dateLabel.toLocalDateOrNull() != null }
    return FrontendTodayTaskScope(
        todayTasks = visibleTasks.filter { it.dateLabel.toLocalDateOrNull() == today },
        overdueActiveTasks = visibleTasks.filter { task ->
            val taskDate = task.dateLabel.toLocalDateOrNull()
            task.status == FrontendTaskStatus.ACTIVE && taskDate != null && taskDate.isBefore(today)
        },
        futureTasks = visibleTasks.filter { task ->
            val taskDate = task.dateLabel.toLocalDateOrNull()
            taskDate != null && taskDate.isAfter(today)
        }.sortedWith(frontendTaskChronologicalComparator)
    )
}

private val frontendTaskChronologicalComparator =
    compareBy<FrontendTask>(
        { it.dateLabel.toLocalDateOrNull() ?: LocalDate.MAX },
        { if (it.isAllDay) 0 else 1 },
        { it.timeLabel ?: "23:59" },
        { it.title.lowercase() }
    )

fun buildFrontendQuadrants(tasks: List<FrontendTask>): List<FrontendQuadrant> =
    tasks.filter { it.status == FrontendTaskStatus.ACTIVE }.let { activeTasks ->
        listOf(
        FrontendQuadrant(
            type = FrontendQuadrantType.IMPORTANT_AND_URGENT,
            title = "重要且紧急",
            colorHex = "#C4B8A0",
            tasks = activeTasks.filter { task ->
                val priority = task.effectivePriority()
                priority.importanceLevel > 0 && priority.urgencyLevel > 0
            }
        ),
        FrontendQuadrant(
            type = FrontendQuadrantType.IMPORTANT_NOT_URGENT,
            title = "重要不紧急",
            colorHex = "#9CAF9C",
            tasks = activeTasks.filter { task ->
                val priority = task.effectivePriority()
                priority.importanceLevel > 0 && priority.urgencyLevel == 0
            }
        ),
        FrontendQuadrant(
            type = FrontendQuadrantType.NOT_IMPORTANT_BUT_URGENT,
            title = "不重要但紧急",
            colorHex = "#C9ADA7",
            tasks = activeTasks.filter { task ->
                val priority = task.effectivePriority()
                priority.importanceLevel == 0 && priority.urgencyLevel > 0
            }
        ),
        FrontendQuadrant(
            type = FrontendQuadrantType.NOT_IMPORTANT_NOT_URGENT,
            title = "不重要不紧急",
            colorHex = "#B8C0C8",
            tasks = activeTasks.filter { task ->
                val priority = task.effectivePriority()
                priority.importanceLevel == 0 && priority.urgencyLevel == 0
            }
        )
        )
    }

fun buildStatsSnapshot(tasks: List<FrontendTask>): FrontendStatsSnapshot {
    val completedCount = tasks.count { it.status == FrontendTaskStatus.COMPLETED }
    val activeCount = tasks.count { it.status == FrontendTaskStatus.ACTIVE }
    val totalCount = tasks.size
    val completionRate = if (totalCount == 0) 0 else (completedCount * 100) / totalCount

    return FrontendStatsSnapshot(
        totalCount = totalCount,
        activeCount = activeCount,
        completedCount = completedCount,
        completionRateLabel = "${completionRate}%"
    )
}

fun buildStatsDateWindow(
    tasks: List<FrontendTask>,
    range: FrontendStatsRange,
    today: LocalDate = LocalDate.now()
): FrontendStatsDateWindow {
    val latestTaskDate = tasks.mapNotNull { it.dateLabel.toLocalDateOrNull() }.maxOrNull()
    val anchorDate = latestTaskDate?.coerceAtLeast(today) ?: today
    val formatter = DateTimeFormatter.ofPattern("MM/dd")

    return when (range) {
        FrontendStatsRange.SevenDays -> {
            val start = anchorDate.minusDays(6)
            FrontendStatsDateWindow(
                startDate = start,
                endDate = anchorDate,
                label = "\u6700\u8fd1 7 \u5929"
            )
        }

        FrontendStatsRange.ThirtyDays -> {
            val start = anchorDate.minusDays(29)
            FrontendStatsDateWindow(
                startDate = start,
                endDate = anchorDate,
                label = "\u6700\u8fd1 30 \u5929"
            )
        }

        is FrontendStatsRange.Custom -> {
            val start = minOf(range.startDate, range.endDate)
            val end = maxOf(range.startDate, range.endDate)
            FrontendStatsDateWindow(
                startDate = start,
                endDate = end,
                label = "${start.format(formatter)} - ${end.format(formatter)}"
            )
        }
    }
}

fun buildStatsBarPoints(
    tasks: List<FrontendTask>,
    range: FrontendStatsRange,
    today: LocalDate = LocalDate.now()
): List<FrontendStatsBarPoint> {
    val window = buildStatsDateWindow(tasks, range, today)
    val formatter = DateTimeFormatter.ofPattern("MM/dd")

    return generateSequence(window.startDate) { current ->
        current.plusDays(1).takeIf { !it.isAfter(window.endDate) }
    }.map { date ->
        val dayTasks = tasks.filter { it.dateLabel.toLocalDateOrNull() == date }
        FrontendStatsBarPoint(
            label = date.format(formatter),
            createdCount = dayTasks.size,
            completedCount = dayTasks.count { it.status == FrontendTaskStatus.COMPLETED }
        )
    }.toList()
}

object FrontendMockStore {
    private val _tasks = MutableStateFlow<List<FrontendTask>>(emptyList())
    val tasks: StateFlow<List<FrontendTask>> = _tasks.asStateFlow()

    fun setTasks(tasks: List<FrontendTask>) {
        _tasks.value = tasks
    }

    fun upsertTask(task: FrontendTask) {
        val current = _tasks.value.toMutableList()
        val index = current.indexOfFirst { it.id == task.id }
        if (index >= 0) {
            current[index] = task
        } else {
            current.add(0, task)
        }
        _tasks.value = current
    }

    fun findTask(taskId: String?): FrontendTask? =
        _tasks.value.firstOrNull { it.id == taskId }

    fun toggleCompleted(taskId: String) {
        updateTaskStatus(taskId) { current ->
            if (current == FrontendTaskStatus.COMPLETED) FrontendTaskStatus.ACTIVE else FrontendTaskStatus.COMPLETED
        }
    }

    fun updateTaskStatus(taskId: String, status: FrontendTaskStatus) {
        updateTaskStatus(taskId) { status }
    }

    private fun updateTaskStatus(taskId: String, resolveStatus: (FrontendTaskStatus) -> FrontendTaskStatus) {
        val current = _tasks.value.toMutableList()
        val index = current.indexOfFirst { it.id == taskId }
        if (index >= 0) {
            val task = current[index]
            current[index] = task.copy(status = resolveStatus(task.status))
            _tasks.value = current
        }
    }
}

private fun FrontendTask.effectivePriority(): TaskPriority =
    if (isImportant || isUrgent) {
        TaskPriority(
            importanceLevel = if (isImportant) 1 else 0,
            urgencyLevel = if (isUrgent) 1 else 0
        )
    } else {
        resolvePriorityFromColor(colorHex)
    }

fun FrontendTask.toDomainTask(): Task =
    Task(
        id = id,
        title = title,
        description = description,
        categoryId = categoryId,
        taskDate = LocalDate.parse(dateLabel),
        taskTime = timeLabel?.let(LocalTime::parse),
        isAllDay = isAllDay,
        status = if (status == FrontendTaskStatus.COMPLETED) TaskStatus.COMPLETED else TaskStatus.ACTIVE,
        displayColor = colorHex,
        importanceLevel = if (isImportant) 1 else 0,
        urgencyLevel = if (isUrgent) 1 else 0,
        sortOrder = 1.0
    )

fun Task.toFrontendTask(
    categoryColor: String? = null
): FrontendTask =
    FrontendTask(
        id = id,
        title = title,
        description = description,
        categoryId = categoryId ?: "",
        dateLabel = taskDate.toString(),
        timeLabel = taskTime?.toString(),
        isAllDay = isAllDay,
        status = if (status == TaskStatus.COMPLETED) FrontendTaskStatus.COMPLETED else FrontendTaskStatus.ACTIVE,
        colorHex = displayColor ?: categoryColor ?: MorandiTaskColors.normal,
        isImportant = importanceLevel > 0,
        isUrgent = urgencyLevel > 0
    )

private fun String.toLocalDateOrNull(): LocalDate? =
    runCatching { LocalDate.parse(this) }.getOrNull()
