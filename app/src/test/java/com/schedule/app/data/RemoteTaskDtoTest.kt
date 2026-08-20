package com.schedule.app.data

import com.schedule.app.domain.TaskCategory
import com.schedule.app.domain.TaskListItem
import org.junit.Assert.assertEquals
import org.junit.Test

class RemoteTaskDtoTest {

    @Test
    fun remote_task_maps_snake_case_fields_to_domain_model() {
        val remoteTask = RemoteTaskDto(
            id = "task-1",
            title = "采购生活用品",
            isCompleted = true,
            sortOrder = 3.5,
            category = "life"
        )

        val domainTask = remoteTask.toDomain()

        assertEquals("task-1", domainTask.id)
        assertEquals("采购生活用品", domainTask.title)
        assertEquals(true, domainTask.isCompleted)
        assertEquals(3.5, domainTask.sortOrder, 0.0)
        assertEquals(TaskCategory.LIFE, domainTask.category)
    }

    @Test
    fun domain_task_maps_to_remote_payload_using_lowercase_category() {
        val domainTask = TaskListItem(
            id = "task-2",
            title = "写项目方案",
            isCompleted = false,
            sortOrder = 2.0,
            category = TaskCategory.WORK
        )

        val payload = domainTask.toRemotePayload()

        assertEquals("task-2", payload.id)
        assertEquals("写项目方案", payload.title)
        assertEquals(null, payload.isCompleted)
        assertEquals(2.0, payload.sortOrder, 0.0)
        assertEquals(null, payload.category)
        assertEquals(null, payload.categoryId)
        assertEquals("active", payload.status)
    }
}
