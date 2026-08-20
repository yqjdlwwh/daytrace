package com.schedule.app.data

import com.schedule.app.domain.model.Category
import com.schedule.app.domain.model.OccurrenceStatus
import com.schedule.app.domain.model.RecurrenceEndType
import com.schedule.app.domain.model.RecurrenceFrequency
import com.schedule.app.domain.model.RecurrenceRule
import com.schedule.app.domain.model.Task
import com.schedule.app.domain.model.TaskOccurrence
import com.schedule.app.domain.model.TaskSourceType
import com.schedule.app.domain.model.TaskStatus
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteCloudModelMappingTest {

    @Test
    fun remote_task_maps_full_cloud_fields_to_domain_task() {
        val remoteTask = RemoteTaskDto(
            id = "task-1",
            title = "写项目方案",
            isCompleted = true,
            sortOrder = 7.5,
            category = "work",
            description = "先写大纲",
            categoryId = "work",
            taskDate = "2026-03-19",
            taskTime = "09:30",
            isAllDay = false,
            status = "completed",
            displayColor = "#5BC0BE",
            importanceLevel = 1,
            urgencyLevel = 0,
            sourceType = "recurring_master",
            recurrenceRuleId = "rule-1",
            isDeleted = false,
            createdAt = "2026-03-19T01:23:45Z",
            updatedAt = "2026-03-19T02:34:56Z",
            version = 3
        )

        val domainTask = remoteTask.toTask()

        assertEquals("task-1", domainTask.id)
        assertEquals("写项目方案", domainTask.title)
        assertEquals("先写大纲", domainTask.description)
        assertEquals("work", domainTask.categoryId)
        assertEquals(LocalDate.of(2026, 3, 19), domainTask.taskDate)
        assertEquals(LocalTime.of(9, 30), domainTask.taskTime)
        assertFalse(domainTask.isAllDay)
        assertEquals(TaskStatus.COMPLETED, domainTask.status)
        assertTrue(domainTask.isCompleted)
        assertEquals("#5BC0BE", domainTask.displayColor)
        assertEquals(1, domainTask.importanceLevel)
        assertEquals(0, domainTask.urgencyLevel)
        assertEquals(7.5, domainTask.sortOrder, 0.0)
        assertEquals(TaskSourceType.RECURRING_MASTER, domainTask.sourceType)
        assertEquals("rule-1", domainTask.recurrenceRuleId)
        assertFalse(domainTask.isDeleted)
        assertEquals(Instant.parse("2026-03-19T01:23:45Z"), domainTask.createdAt)
        assertEquals(Instant.parse("2026-03-19T02:34:56Z"), domainTask.updatedAt)
        assertEquals(3, domainTask.version)
    }

    @Test
    fun domain_task_maps_to_remote_payload_using_cloud_field_names() {
        val domainTask = Task(
            id = "task-2",
            title = "晨会签到",
            description = "和团队同步昨天进展",
            categoryId = "work",
            taskDate = LocalDate.of(2026, 3, 20),
            taskTime = LocalTime.of(8, 45),
            isAllDay = false,
            status = TaskStatus.ACTIVE,
            displayColor = "#F4A261",
            importanceLevel = 0,
            urgencyLevel = 1,
            sortOrder = 2.0,
            sourceType = TaskSourceType.SINGLE,
            recurrenceRuleId = null,
            isDeleted = false,
            createdAt = Instant.parse("2026-03-19T02:00:00Z"),
            updatedAt = Instant.parse("2026-03-19T02:30:00Z"),
            version = 4
        )

        val payload = domainTask.toRemotePayload()

        assertEquals("task-2", payload.id)
        assertEquals("晨会签到", payload.title)
        assertEquals("和团队同步昨天进展", payload.description)
        assertEquals(null, payload.category)
        assertEquals(null, payload.categoryId)
        assertEquals("2026-03-20", payload.taskDate)
        assertEquals("08:45", payload.taskTime)
        assertFalse(payload.isAllDay)
        assertEquals("active", payload.status)
        assertEquals(null, payload.isCompleted)
        assertEquals("#F4A261", payload.displayColor)
        assertEquals(0, payload.importanceLevel)
        assertEquals(1, payload.urgencyLevel)
        assertEquals(2.0, payload.sortOrder, 0.0)
        assertEquals("single", payload.sourceType)
        assertEquals(null, payload.recurrenceRuleId)
        assertFalse(payload.isDeleted)
        assertEquals("2026-03-19T02:00:00Z", payload.createdAt)
        assertEquals("2026-03-19T02:30:00Z", payload.updatedAt)
        assertEquals(4, payload.version)
    }

    @Test
    fun remote_category_maps_to_domain_category() {
        val remoteCategory = RemoteCategoryDto(
            id = "work",
            name = "工作",
            color = "#5BC0BE",
            sortOrder = 1,
            isDeleted = false,
            createdAt = "2026-03-19T01:00:00Z",
            updatedAt = "2026-03-19T02:00:00Z"
        )

        val domainCategory = remoteCategory.toDomain()

        assertEquals("work", domainCategory.id)
        assertEquals("工作", domainCategory.name)
        assertEquals("#5BC0BE", domainCategory.color)
        assertEquals(1, domainCategory.sortOrder)
        assertFalse(domainCategory.isDeleted)
        assertEquals(Instant.parse("2026-03-19T01:00:00Z"), domainCategory.createdAt)
        assertEquals(Instant.parse("2026-03-19T02:00:00Z"), domainCategory.updatedAt)
    }

    @Test
    fun remote_recurrence_rule_maps_to_domain_rule() {
        val remoteRule = RemoteRecurrenceRuleDto(
            id = "rule-1",
            taskId = "task-1",
            frequency = "weekly",
            intervalValue = 2,
            weekdays = "1,3,5",
            monthday = 18,
            customPayload = """{"window":"morning"}""",
            endType = "count",
            endDate = "2026-04-01",
            occurrenceLimit = 12,
            isDeleted = false,
            createdAt = "2026-03-19T01:10:00Z",
            updatedAt = "2026-03-19T02:10:00Z"
        )

        val domainRule = remoteRule.toDomain()

        assertEquals("rule-1", domainRule.id)
        assertEquals("task-1", domainRule.taskId)
        assertEquals(RecurrenceFrequency.WEEKLY, domainRule.frequency)
        assertEquals(2, domainRule.intervalValue)
        assertEquals(listOf(1, 3, 5), domainRule.weekdays)
        assertEquals(18, domainRule.monthday)
        assertEquals("""{"window":"morning"}""", domainRule.customPayload)
        assertEquals(RecurrenceEndType.COUNT, domainRule.endType)
        assertEquals(LocalDate.of(2026, 4, 1), domainRule.endDate)
        assertEquals(12, domainRule.occurrenceLimit)
        assertFalse(domainRule.isDeleted)
        assertEquals(Instant.parse("2026-03-19T01:10:00Z"), domainRule.createdAt)
        assertEquals(Instant.parse("2026-03-19T02:10:00Z"), domainRule.updatedAt)
    }

    @Test
    fun remote_task_occurrence_maps_to_domain_occurrence() {
        val remoteOccurrence = RemoteTaskOccurrenceDto(
            id = "occ-1",
            taskId = "task-1",
            recurrenceRuleId = "rule-1",
            occurrenceDate = "2026-03-21",
            occurrenceTime = "09:30",
            status = "skipped",
            overrideTitle = "晨会签到",
            overrideDescription = "本次跳过",
            overrideColor = "#8E9AAF",
            sortOrder = 6.0,
            isDeleted = false,
            createdAt = "2026-03-19T03:00:00Z",
            updatedAt = "2026-03-19T04:00:00Z",
            version = 2
        )

        val domainOccurrence = remoteOccurrence.toDomain()

        assertEquals("occ-1", domainOccurrence.id)
        assertEquals("task-1", domainOccurrence.taskId)
        assertEquals("rule-1", domainOccurrence.recurrenceRuleId)
        assertEquals(LocalDate.of(2026, 3, 21), domainOccurrence.occurrenceDate)
        assertEquals(LocalTime.of(9, 30), domainOccurrence.occurrenceTime)
        assertEquals(OccurrenceStatus.SKIPPED, domainOccurrence.status)
        assertEquals("晨会签到", domainOccurrence.overrideTitle)
        assertEquals("本次跳过", domainOccurrence.overrideDescription)
        assertEquals("#8E9AAF", domainOccurrence.overrideColor)
        assertEquals(6.0, domainOccurrence.sortOrder, 0.0)
        assertFalse(domainOccurrence.isDeleted)
        assertEquals(Instant.parse("2026-03-19T03:00:00Z"), domainOccurrence.createdAt)
        assertEquals(Instant.parse("2026-03-19T04:00:00Z"), domainOccurrence.updatedAt)
        assertEquals(2, domainOccurrence.version)
    }

    @Test
    fun domain_category_maps_back_to_remote_payload() {
        val domainCategory = Category(
            id = "life",
            name = "生活",
            color = "#F4A261",
            sortOrder = 2,
            isDeleted = true,
            createdAt = Instant.parse("2026-03-19T01:00:00Z"),
            updatedAt = Instant.parse("2026-03-19T02:00:00Z")
        )

        val payload = domainCategory.toRemotePayload()

        assertEquals("life", payload.id)
        assertEquals("生活", payload.name)
        assertEquals("#F4A261", payload.color)
        assertEquals(2, payload.sortOrder)
        assertTrue(payload.isDeleted)
        assertEquals("2026-03-19T01:00:00Z", payload.createdAt)
        assertEquals("2026-03-19T02:00:00Z", payload.updatedAt)
    }
}
