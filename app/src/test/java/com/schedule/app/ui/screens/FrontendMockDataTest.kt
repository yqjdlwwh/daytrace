package com.schedule.app.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FrontendMockDataTest {

    private val testTasks = listOf(
        FrontendTask(
            id = "t1",
            title = "A",
            description = "",
            categoryId = "c1",
            dateLabel = "2026-03-19",
            timeLabel = null,
            isAllDay = true,
            status = FrontendTaskStatus.ACTIVE,
            colorHex = "#C4B8A0",
            isImportant = true,
            isUrgent = true
        ),
        FrontendTask(
            id = "t2",
            title = "B",
            description = "",
            categoryId = "c1",
            dateLabel = "2026-03-19",
            timeLabel = null,
            isAllDay = true,
            status = FrontendTaskStatus.ACTIVE,
            colorHex = "#9CAF9C",
            isImportant = true,
            isUrgent = false
        ),
        FrontendTask(
            id = "t3",
            title = "C",
            description = "",
            categoryId = "c1",
            dateLabel = "2026-03-19",
            timeLabel = null,
            isAllDay = true,
            status = FrontendTaskStatus.COMPLETED,
            colorHex = "#A8B4BC",
            isImportant = false,
            isUrgent = false
        )
    )

    @Test
    fun todo_sections_keep_active_tasks_above_completed_tasks() {
        val sections = buildFrontendTodoSections(testTasks)

        assertEquals(2, sections.size)
        assertEquals(FrontendTaskStatus.ACTIVE, sections.first().status)
        assertEquals(FrontendTaskStatus.COMPLETED, sections.last().status)
        assertEquals(2, sections.first().tasks.size)
        assertEquals(1, sections.last().tasks.size)
    }

    @Test
    fun quadrant_buckets_cover_all_four_priority_groups() {
        val tasks = listOf(
            testTasks[0].copy(isImportant = true, isUrgent = true),
            testTasks[1].copy(isImportant = true, isUrgent = false),
            testTasks[1].copy(isImportant = false, isUrgent = true),
            testTasks[1].copy(isImportant = false, isUrgent = false)
        )
        val quadrants = buildFrontendQuadrants(tasks)

        assertEquals(4, quadrants.size)
        assertTrue(quadrants.all { it.tasks.size == 1 })
    }

    @Test
    fun stats_snapshot_is_derived_from_tasks() {
        val snapshot = buildStatsSnapshot(testTasks)

        assertEquals(3, snapshot.totalCount)
        assertEquals(1, snapshot.completedCount)
        assertEquals(2, snapshot.activeCount)
        assertEquals("33%", snapshot.completionRateLabel)
    }
}
