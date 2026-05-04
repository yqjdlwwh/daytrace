package com.schedule.app.ui.screens

import com.schedule.app.domain.model.Category
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryManagementStateTest {

    @Test
    fun deleted_categories_are_hidden_from_active_list() {
        val active = Category(
            id = "work",
            name = "工作",
            color = "#5BC0BE",
            sortOrder = 1
        )
        val deleted = Category(
            id = "life",
            name = "生活",
            color = "#F4A261",
            sortOrder = 2,
            isDeleted = true
        )

        val visible = visibleCategories(listOf(active, deleted))

        assertEquals(listOf(active), visible)
    }

    @Test
    fun next_category_sort_order_is_after_the_current_max() {
        val nextSortOrder = nextCategorySortOrder(
            listOf(
                Category(id = "work", name = "工作", sortOrder = 1),
                Category(id = "life", name = "生活", sortOrder = 3)
            )
        )

        assertEquals(4, nextSortOrder)
    }

    @Test
    fun category_form_requires_a_name() {
        val form = CategoryFormState(name = "  ", color = "#5BC0BE")

        assertTrue(form.validationMessage().isNotBlank())
        assertFalse(form.isReadyToSave())
    }
}
