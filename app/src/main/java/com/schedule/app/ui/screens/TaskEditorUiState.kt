package com.schedule.app.ui.screens

import com.schedule.app.domain.model.Task
import com.schedule.app.domain.model.TaskSourceType
import com.schedule.app.domain.model.TaskStatus
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

enum class TaskEditorMode {
    CREATE,
    EDIT
}

enum class TaskColorMode {
    RECOMMENDED,
    MANUAL
}

data class TaskEditorState(
    val mode: TaskEditorMode = TaskEditorMode.CREATE,
    val taskId: String? = null,
    val title: String = "",
    val description: String = "",
    val categoryId: String? = null,
    val taskDate: LocalDate = LocalDate.now(),
    val taskTime: LocalTime? = LocalTime.now(),
    val isAllDay: Boolean = false,
    val importanceLevel: Int = 0,
    val urgencyLevel: Int = 0,
    val displayColor: String? = recommendTaskColor(0, 0),
    val colorMode: TaskColorMode = TaskColorMode.RECOMMENDED,
    val status: TaskStatus = TaskStatus.ACTIVE,
    val sourceType: TaskSourceType = TaskSourceType.SINGLE
) {
    fun isReadyToSave(): Boolean = validationMessage().isEmpty()

    fun validationMessage(): String =
        if (title.trim().isEmpty()) {
            "任务标题不能为空"
        } else {
            ""
        }

    fun toTask(sortOrder: Double = 1.0): Task =
        Task(
            id = taskId ?: generateTaskId(),
            title = title.trim(),
            description = description.trim(),
            categoryId = categoryId?.takeIf { it.isNotBlank() },
            taskDate = taskDate,
            taskTime = if (isAllDay) null else taskTime,
            isAllDay = isAllDay,
            status = status,
            displayColor = displayColor?.takeIf { it.isNotBlank() },
            importanceLevel = importanceLevel.coerceIn(0, 1),
            urgencyLevel = urgencyLevel.coerceIn(0, 1),
            sortOrder = sortOrder,
            sourceType = sourceType,
            isDeleted = false
        )

    fun withPriority(
        importanceLevel: Int = this.importanceLevel,
        urgencyLevel: Int = this.urgencyLevel
    ): TaskEditorState {
        val nextImportance = importanceLevel.coerceIn(0, 1)
        val nextUrgency = urgencyLevel.coerceIn(0, 1)
        val recommendedColor = recommendTaskColor(nextImportance, nextUrgency)

        return copy(
            importanceLevel = nextImportance,
            urgencyLevel = nextUrgency,
            displayColor = if (colorMode == TaskColorMode.RECOMMENDED) recommendedColor else displayColor,
            colorMode = colorMode
        )
    }

    fun withManualColor(colorHex: String): TaskEditorState {
        val priority = resolvePriorityFromColor(colorHex)

        return copy(
            importanceLevel = priority.importanceLevel,
            urgencyLevel = priority.urgencyLevel,
            displayColor = colorHex,
            colorMode = TaskColorMode.MANUAL
        )
    }

    fun selectDisplayColor(colorHex: String): TaskEditorState =
        copy(
            displayColor = colorHex,
            colorMode = TaskColorMode.MANUAL
        )

    fun resetToRecommendedColor(): TaskEditorState =
        copy(
            displayColor = recommendTaskColor(importanceLevel, urgencyLevel),
            colorMode = TaskColorMode.RECOMMENDED
        )

    companion object {
        fun fromTask(task: Task): TaskEditorState =
            with(
                displayColorMode(
                    task.displayColor,
                    task.importanceLevel,
                    task.urgencyLevel
                )
            ) {
            TaskEditorState(
                mode = TaskEditorMode.EDIT,
                taskId = task.id,
                title = task.title,
                description = task.description,
                categoryId = task.categoryId,
                taskDate = task.taskDate,
                taskTime = task.taskTime,
                isAllDay = task.isAllDay,
                importanceLevel = task.importanceLevel,
                urgencyLevel = task.urgencyLevel,
                displayColor = color,
                colorMode = mode,
                status = task.status,
                sourceType = task.sourceType
            )
            }
    }
}

fun TaskEditorState.withTimedDefault(): TaskEditorState =
    copy(
        isAllDay = false,
        taskTime = taskTime ?: LocalTime.of(9, 30)
    )

fun rememberTaskEditorState(): TaskEditorState = TaskEditorState()

fun rememberTaskEditorState(task: Task?): TaskEditorState =
    task?.let(TaskEditorState::fromTask) ?: TaskEditorState()

private fun generateTaskId(): String =
    UUID.randomUUID().toString()

private data class ResolvedTaskColor(
    val color: String,
    val mode: TaskColorMode
)

private fun displayColorMode(
    displayColor: String?,
    importanceLevel: Int,
    urgencyLevel: Int
): ResolvedTaskColor {
    val recommended = recommendTaskColor(importanceLevel, urgencyLevel)
    val resolved = displayColor?.takeIf { it.isNotBlank() } ?: recommended

    return ResolvedTaskColor(
        color = resolved,
        mode = if (resolved.equals(recommended, ignoreCase = true)) {
            TaskColorMode.RECOMMENDED
        } else {
            TaskColorMode.MANUAL
        }
    )
}
