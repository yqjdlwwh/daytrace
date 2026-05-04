package com.schedule.app.domain

enum class TaskCategory {
    WORK,
    LIFE
}

data class TaskListItem(
    val id: String,
    val title: String,
    val isCompleted: Boolean,
    val sortOrder: Double,
    val category: TaskCategory = TaskCategory.WORK
)
