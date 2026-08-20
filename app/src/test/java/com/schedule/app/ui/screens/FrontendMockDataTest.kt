package com.schedule.app.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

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
    fun today_scope_separates_today_overdue_and_future_tasks() {
        val today = LocalDate.parse("2026-03-19")
        val scope = buildFrontendTodayTaskScope(
            listOf(
                testTasks[0].copy(id = "today", dateLabel = "2026-03-19"),
                testTasks[1].copy(id = "overdue", dateLabel = "2026-03-18"),
                testTasks[2].copy(id = "completed-overdue", dateLabel = "2026-03-18"),
                testTasks[1].copy(id = "future", dateLabel = "2026-03-20")
            ),
            today = today
        )

        assertEquals(listOf("today"), scope.todayTasks.map { it.id })
        assertEquals(listOf("overdue"), scope.overdueActiveTasks.map { it.id })
        assertEquals(listOf("future"), scope.futureTasks.map { it.id })
    }

    @Test
    fun future_tasks_are_sorted_and_completed_items_remain_visible() {
        val today = LocalDate.parse("2026-06-11")
        val scope = buildFrontendTodayTaskScope(
            listOf(
                testTasks[0].copy(id = "later", dateLabel = "2026-06-13", timeLabel = "09:00"),
                testTasks[2].copy(id = "completed", dateLabel = "2026-06-12", timeLabel = "18:00"),
                testTasks[1].copy(id = "earlier", dateLabel = "2026-06-12", timeLabel = "08:00")
            ),
            today = today
        )

        assertEquals(listOf("earlier", "completed", "later"), scope.futureTasks.map { it.id })
        assertEquals(FrontendTaskStatus.COMPLETED, scope.futureTasks[1].status)
    }

    @Test
    fun future_scope_keeps_all_tasks_without_preview_limit() {
        val tasks = (1..5).map { index ->
            testTasks[0].copy(
                id = "future-$index",
                dateLabel = "2026-06-${11 + index}"
            )
        }.reversed()
        val scope = buildFrontendTodayTaskScope(
            tasks = tasks,
            today = LocalDate.parse("2026-06-11")
        )

        assertEquals(
            listOf("future-1", "future-2", "future-3", "future-4", "future-5"),
            scope.futureTasks.map { it.id }
        )
    }

    @Test
    fun quadrants_only_show_active_tasks() {
        val quadrants = buildFrontendQuadrants(testTasks)

        assertEquals(2, quadrants.sumOf { it.tasks.size })
        assertTrue(quadrants.flatMap { it.tasks }.none { it.status == FrontendTaskStatus.COMPLETED })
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
