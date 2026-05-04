package com.schedule.app.ui.screens

import com.schedule.app.domain.model.Category

data class CategoryFormState(
    val name: String = "",
    val color: String = "#8FA3B0"
) {
    fun isReadyToSave(): Boolean = validationMessage().isEmpty()

    fun validationMessage(): String =
        if (name.trim().isEmpty()) {
            "分类名称不能为空"
        } else {
            ""
        }

    fun toCategory(
        id: String,
        sortOrder: Int
    ): Category =
        Category(
            id = id,
            name = name.trim(),
            color = color.trim().takeIf { it.isNotBlank() },
            sortOrder = sortOrder,
            isDeleted = false
        )
}

fun visibleCategories(categories: List<Category>): List<Category> =
    categories.filterNot { it.isDeleted }.sortedBy { it.sortOrder }

fun nextCategorySortOrder(categories: List<Category>): Int =
    (categories.maxOfOrNull { it.sortOrder } ?: 0) + 1
