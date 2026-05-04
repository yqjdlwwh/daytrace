package com.schedule.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class TaskListOrderingUseCaseTest {

    @Test
    fun incomplete_tasks_stay_above_completed_tasks_and_keep_group_sort_order() {
        val tasks = listOf(
            TaskListItem(id = "done-1", title = "Done 1", isCompleted = true, sortOrder = 1.0),
            TaskListItem(id = "todo-2", title = "Todo 2", isCompleted = false, sortOrder = 2.0),
            TaskListItem(id = "todo-1", title = "Todo 1", isCompleted = false, sortOrder = 1.0),
            TaskListItem(id = "done-2", title = "Done 2", isCompleted = true, sortOrder = 2.0)
        )

        val orderedIds = orderTaskList(tasks).map { it.id }

        assertEquals(listOf("todo-1", "todo-2", "done-1", "done-2"), orderedIds)
    }

    @Test
    fun toggling_to_completed_moves_task_to_bottom_completed_group() {
        val tasks = listOf(
            TaskListItem(id = "todo-1", title = "Todo 1", isCompleted = false, sortOrder = 1.0),
            TaskListItem(id = "todo-2", title = "Todo 2", isCompleted = false, sortOrder = 2.0),
            TaskListItem(id = "done-1", title = "Done 1", isCompleted = true, sortOrder = 1.0)
        )

        val reordered = toggleTaskCompleted(tasks, taskId = "todo-1").map { it.id }

        assertEquals(listOf("todo-2", "done-1", "todo-1"), reordered)
    }

    @Test
    fun todo_screen_sections_group_active_and_completed_tasks_with_counts() {
        val tasks = listOf(
            TaskListItem(id = "done-1", title = "Done 1", isCompleted = true, sortOrder = 1.0),
            TaskListItem(id = "todo-1", title = "Todo 1", isCompleted = false, sortOrder = 1.0),
            TaskListItem(id = "todo-2", title = "Todo 2", isCompleted = false, sortOrder = 2.0)
        )

        val sections = buildTodoSections(tasks)

        assertEquals(2, sections.size)
        assertEquals(TaskSectionType.ACTIVE, sections[0].type)
        assertEquals(2, sections[0].tasks.size)
        assertEquals(listOf("todo-1", "todo-2"), sections[0].tasks.map { it.id })
        assertEquals(TaskSectionType.COMPLETED, sections[1].type)
        assertEquals(1, sections[1].tasks.size)
        assertEquals(listOf("done-1"), sections[1].tasks.map { it.id })
    }

    @Test
    fun add_task_creates_new_active_task_at_bottom_of_active_group() {
        val tasks = listOf(
            TaskListItem(id = "todo-1", title = "Todo 1", isCompleted = false, sortOrder = 1.0),
            TaskListItem(id = "done-1", title = "Done 1", isCompleted = true, sortOrder = 1.0)
        )

        val updated = addTask(tasks, "  New Task  ", TaskCategory.LIFE)

        assertEquals(3, updated.size)
        assertEquals(listOf("Todo 1", "New Task", "Done 1"), updated.map { it.title })
        assertEquals("New Task", updated[1].title)
        assertEquals(false, updated[1].isCompleted)
        assertEquals(TaskCategory.LIFE, updated[1].category)
    }

    @Test
    fun add_task_ignores_blank_title() {
        val tasks = listOf(
            TaskListItem(id = "todo-1", title = "Todo 1", isCompleted = false, sortOrder = 1.0)
        )

        val updated = addTask(tasks, "   ")

        assertEquals(tasks, updated)
    }

    @Test
    fun filter_tasks_returns_only_selected_category() {
        val tasks = listOf(
            TaskListItem(id = "todo-1", title = "Work 1", isCompleted = false, sortOrder = 1.0, category = TaskCategory.WORK),
            TaskListItem(id = "todo-2", title = "Life 1", isCompleted = false, sortOrder = 2.0, category = TaskCategory.LIFE),
            TaskListItem(id = "done-1", title = "Work 2", isCompleted = true, sortOrder = 1.0, category = TaskCategory.WORK)
        )

        assertEquals(listOf("todo-1", "done-1"), filterTasks(tasks, TaskFilter.WORK).map { it.id })
        assertEquals(listOf("todo-2"), filterTasks(tasks, TaskFilter.LIFE).map { it.id })
        assertEquals(3, filterTasks(tasks, TaskFilter.ALL).size)
    }
}
