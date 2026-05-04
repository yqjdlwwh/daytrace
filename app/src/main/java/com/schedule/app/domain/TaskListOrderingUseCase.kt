package com.schedule.app.domain

enum class TaskSectionType {
    ACTIVE,
    COMPLETED
}

data class TaskSection(
    val type: TaskSectionType,
    val tasks: List<TaskListItem>
)

enum class TaskFilter {
    ALL,
    WORK,
    LIFE
}

fun orderTaskList(tasks: List<TaskListItem>): List<TaskListItem> =
    tasks.sortedWith(
        compareBy<TaskListItem> { it.isCompleted }
            .thenBy { it.sortOrder }
    )

fun toggleTaskCompleted(tasks: List<TaskListItem>, taskId: String): List<TaskListItem> {
    val toggled = tasks.map { task ->
        if (task.id == taskId) {
            task.copy(
                isCompleted = !task.isCompleted,
                sortOrder = if (!task.isCompleted) {
                    tasks.filter { it.isCompleted }.maxOfOrNull { it.sortOrder }?.plus(1.0) ?: 1.0
                } else {
                    tasks.filterNot { it.isCompleted }.maxOfOrNull { it.sortOrder }?.plus(1.0) ?: 1.0
                }
            )
        } else {
            task
        }
    }
    return orderTaskList(toggled)
}

fun addTask(tasks: List<TaskListItem>, title: String, category: TaskCategory = TaskCategory.WORK): List<TaskListItem> {
    val trimmedTitle = title.trim()
    if (trimmedTitle.isEmpty()) {
        return tasks
    }

    val nextId = "task-${tasks.size + 1}"
    val nextSortOrder = tasks.filterNot { it.isCompleted }.maxOfOrNull { it.sortOrder }?.plus(1.0) ?: 1.0
    val newTask = TaskListItem(
        id = nextId,
        title = trimmedTitle,
        isCompleted = false,
        sortOrder = nextSortOrder,
        category = category
    )

    return orderTaskList(tasks + newTask)
}

fun filterTasks(tasks: List<TaskListItem>, filter: TaskFilter): List<TaskListItem> =
    when (filter) {
        TaskFilter.ALL -> tasks
        TaskFilter.WORK -> tasks.filter { it.category == TaskCategory.WORK }
        TaskFilter.LIFE -> tasks.filter { it.category == TaskCategory.LIFE }
    }

fun buildTodoSections(tasks: List<TaskListItem>): List<TaskSection> {
    val orderedTasks = orderTaskList(tasks)
    val activeTasks = orderedTasks.filterNot { it.isCompleted }
    val completedTasks = orderedTasks.filter { it.isCompleted }

    return buildList {
        add(TaskSection(type = TaskSectionType.ACTIVE, tasks = activeTasks))
        add(TaskSection(type = TaskSectionType.COMPLETED, tasks = completedTasks))
    }
}
