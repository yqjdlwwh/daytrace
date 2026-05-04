package com.schedule.app.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MorandiTaskColorsTest {

    @Test
    fun recommends_color_from_priority_matrix() {
        assertEquals(MorandiTaskColors.lowPriority, recommendTaskColor(0, 0))
        assertEquals(MorandiTaskColors.important, recommendTaskColor(1, 0))
        assertEquals(MorandiTaskColors.urgent, recommendTaskColor(0, 1))
        assertEquals(MorandiTaskColors.critical, recommendTaskColor(1, 1))
    }

    @Test
    fun priority_toggle_updates_recommended_color_only_when_not_manually_overridden() {
        val state = TaskEditorState()
            .withPriority(importanceLevel = 1, urgencyLevel = 0)

        assertEquals(TaskColorMode.RECOMMENDED, state.colorMode)
        assertEquals(MorandiTaskColors.important, state.displayColor)

        val overridden = state.withManualColor(MorandiTaskColors.customPalette.first())
        val changed = overridden.withPriority(importanceLevel = 1, urgencyLevel = 1)

        assertEquals(TaskColorMode.MANUAL, changed.colorMode)
        assertEquals(MorandiTaskColors.customPalette.first(), changed.displayColor)
        assertNotEquals(MorandiTaskColors.critical, changed.displayColor)
    }

    @Test
    fun manual_color_selection_syncs_priority_for_quadrant_classification() {
        val urgentState = TaskEditorState().withManualColor(MorandiTaskColors.urgent)
        val importantState = TaskEditorState().withManualColor(MorandiTaskColors.important)
        val criticalState = TaskEditorState().withManualColor(MorandiTaskColors.critical)

        assertEquals(0, urgentState.importanceLevel)
        assertEquals(1, urgentState.urgencyLevel)
        assertEquals(1, importantState.importanceLevel)
        assertEquals(0, importantState.urgencyLevel)
        assertEquals(1, criticalState.importanceLevel)
        assertEquals(1, criticalState.urgencyLevel)
    }

    @Test
    fun quadrant_builder_falls_back_to_color_for_existing_mock_tasks() {
        val urgentTask = FrontendTask(
            id = "t1",
            title = "urgent",
            description = "",
            categoryId = "work",
            dateLabel = "2026-03-23",
            timeLabel = null,
            isAllDay = false,
            status = FrontendTaskStatus.ACTIVE,
            colorHex = MorandiTaskColors.urgent,
            isImportant = false,
            isUrgent = false
        )

        val quadrants = buildFrontendQuadrants(listOf(urgentTask))
        val urgentQuadrant = quadrants.first { it.type == FrontendQuadrantType.NOT_IMPORTANT_BUT_URGENT }

        assertTrue(urgentQuadrant.tasks.any { it.id == "t1" })
    }
}
