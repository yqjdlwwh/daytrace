package com.schedule.app.ui.screens

import com.schedule.app.domain.model.Task
import com.schedule.app.domain.model.TaskSourceType
import com.schedule.app.domain.model.TaskStatus
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskEditorStateTest {

    @Test
    fun default_state_uses_today_and_active_priority_values() {
        val state = rememberTaskEditorState()

        assertTrue(state.title.isBlank())
        assertEquals(LocalDate.now(), state.taskDate)
        assertFalse(state.isAllDay)
        assertEquals(0, state.importanceLevel)
        assertEquals(0, state.urgencyLevel)
        assertEquals(TaskEditorMode.CREATE, state.mode)
    }

    @Test
    fun state_can_map_to_a_full_task_payload() {
        val state = TaskEditorState(
            mode = TaskEditorMode.EDIT,
            taskId = "task-1",
            title = "写项目方案",
            description = "先写大纲",
            categoryId = "work",
            taskDate = LocalDate.of(2026, 3, 20),
            taskTime = LocalTime.of(9, 30),
            isAllDay = false,
            importanceLevel = 1,
            urgencyLevel = 0
        )

        val task = state.toTask(sortOrder = 7.5)

        assertEquals("task-1", task.id)
        assertEquals("写项目方案", task.title)
        assertEquals("先写大纲", task.description)
        assertEquals("work", task.categoryId)
        assertEquals(LocalDate.of(2026, 3, 20), task.taskDate)
        assertEquals(LocalTime.of(9, 30), task.taskTime)
        assertEquals(TaskStatus.ACTIVE, task.status)
        assertEquals(1, task.importanceLevel)
        assertEquals(0, task.urgencyLevel)
        assertEquals(TaskSourceType.SINGLE, task.sourceType)
    }

    @Test
    fun create_state_generates_uuid_task_id_for_cloud_schema() {
        val state = TaskEditorState(
            title = "New Task",
            taskDate = LocalDate.of(2026, 5, 10)
        )

        val task = state.toTask()

        UUID.fromString(task.id)
    }

    @Test
    fun blank_title_is_invalid() {
        val state = TaskEditorState(
            title = "   ",
            taskDate = LocalDate.of(2026, 3, 20)
        )

        assertFalse(state.isReadyToSave())
        assertEquals("任务标题不能为空", state.validationMessage())
    }

    @Test
    fun selecting_color_does_not_change_priority() {
        val state = TaskEditorState(
            importanceLevel = 0,
            urgencyLevel = 0
        ).selectDisplayColor(MorandiTaskColors.critical)

        assertEquals(MorandiTaskColors.critical, state.displayColor)
        assertEquals(0, state.importanceLevel)
        assertEquals(0, state.urgencyLevel)
    }
}
