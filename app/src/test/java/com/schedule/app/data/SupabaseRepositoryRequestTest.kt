package com.schedule.app.data

import com.schedule.app.domain.model.Task
import com.schedule.app.domain.model.TaskSourceType
import com.schedule.app.domain.model.TaskStatus
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SupabaseRepositoryRequestTest {

    @Test
    fun task_repository_cloud_query_uses_full_task_columns_and_sorting() {
        val spec = taskReadQuerySpec()

        assertEquals("tasks", spec.table)
        assertTrue(
            spec.select.contains(
                "id,title,description,category_id,task_date,task_time,is_all_day,status,display_color,importance_level,urgency_level,sort_order,source_type,recurrence_rule_id,user_id,is_deleted,created_at,updated_at,version"
            )
        )
        assertEquals(listOf("is_deleted.eq.false"), spec.filters)
        assertEquals(listOf("is_all_day.desc", "task_time.asc", "sort_order.asc"), spec.orders)
    }

    @Test
    fun category_repository_query_targets_cloud_categories_ordered_by_sort_order() {
        val spec = categoryReadQuerySpec()

        assertEquals("categories", spec.table)
        assertEquals("id,name,color,sort_order,user_id,is_deleted,created_at,updated_at", spec.select)
        assertEquals(listOf("sort_order.asc", "updated_at.desc"), spec.orders)
    }

    @Test
    fun settings_repository_query_targets_singleton_settings_row() {
        val spec = settingsReadQuerySpec()

        assertEquals("app_settings", spec.table)
        assertEquals("id,default_view,week_start_day,default_category_id,reminder_enabled,theme_mode,created_at,updated_at", spec.select)
        assertEquals(listOf("id.asc"), spec.orders)
    }

    @Test
    fun recurrence_repository_query_can_filter_by_task_id_and_date_range() {
        val spec = recurrenceOccurrenceReadQuerySpec(
            taskId = "task-1",
            from = LocalDate.of(2026, 3, 19),
            to = LocalDate.of(2026, 3, 31)
        )

        assertEquals("task_occurrences", spec.table)
        assertTrue(spec.select.contains("task_id,recurrence_rule_id,occurrence_date,occurrence_time,status"))
        assertEquals(
            listOf(
                "task_id.eq.task-1",
                "occurrence_date.gte.2026-03-19",
                "occurrence_date.lte.2026-03-31"
            ),
            spec.filters
        )
        assertEquals(listOf("occurrence_date.asc", "sort_order.asc"), spec.orders)
    }

    @Test
    fun task_repository_can_build_full_domain_payload_for_upsert() {
        val task = Task(
            id = "task-9",
            title = "整理周报",
            description = "包含本周进展和风险",
            categoryId = "work",
            taskDate = LocalDate.of(2026, 3, 20),
            taskTime = LocalTime.of(18, 30),
            isAllDay = false,
            status = TaskStatus.COMPLETED,
            displayColor = "#5BC0BE",
            importanceLevel = 1,
            urgencyLevel = 1,
            sortOrder = 8.5,
            sourceType = TaskSourceType.RECURRING_MASTER,
            recurrenceRuleId = "rule-9",
            isDeleted = false,
            version = 2
        )

        val payload = task.toRemotePayload()

        assertEquals("task-9", payload.id)
        assertEquals("整理周报", payload.title)
        assertEquals("包含本周进展和风险", payload.description)
        assertEquals(null, payload.category)
        assertEquals(null, payload.categoryId)
        assertEquals("2026-03-20", payload.taskDate)
        assertEquals("18:30", payload.taskTime)
        assertEquals("completed", payload.status)
        assertEquals(null, payload.isCompleted)
        assertEquals("recurring_master", payload.sourceType)
        assertEquals("rule-9", payload.recurrenceRuleId)
        assertEquals(2, payload.version)
    }

    @Test
    fun task_payload_omits_non_uuid_category_id_for_uuid_cloud_schema() {
        val task = Task(
            id = "task-custom-category",
            title = "Custom Category Task",
            categoryId = "fitness",
            taskDate = LocalDate.of(2026, 5, 10),
            status = TaskStatus.ACTIVE
        )

        val payload = task.toRemotePayload()

        assertEquals(null, payload.category)
        assertEquals(null, payload.categoryId)
    }

    @Test
    fun task_payload_keeps_uuid_category_id_for_cloud_schema() {
        val uuid = "550e8400-e29b-41d4-a716-446655440000"
        val task = Task(
            id = "task-uuid-category",
            title = "UUID Category Task",
            categoryId = uuid,
            taskDate = LocalDate.of(2026, 5, 10),
            status = TaskStatus.ACTIVE
        )

        val payload = task.toRemotePayload()

        assertEquals(null, payload.category)
        assertEquals(uuid, payload.categoryId)
    }
}
