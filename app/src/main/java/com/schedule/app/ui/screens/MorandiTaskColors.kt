package com.schedule.app.ui.screens

object MorandiTaskColors {
    const val lowPriority = "#9CAF9C"
    const val normal = "#A8B4BC"
    const val important = "#8FA3B0"
    const val urgent = "#B5A397"
    const val critical = "#C9ADA7"

    val customPalette = listOf(
        lowPriority,
        normal,
        important,
        urgent,
        critical
    )
}

data class TaskPriority(
    val importanceLevel: Int,
    val urgencyLevel: Int
)

fun recommendTaskColor(
    importanceLevel: Int,
    urgencyLevel: Int
): String =
    when {
        importanceLevel > 0 && urgencyLevel > 0 -> MorandiTaskColors.critical
        importanceLevel > 0 -> MorandiTaskColors.important
        urgencyLevel > 0 -> MorandiTaskColors.urgent
        else -> MorandiTaskColors.lowPriority
    }

fun resolvePriorityFromColor(colorHex: String?): TaskPriority =
    when (colorHex?.uppercase()) {
        MorandiTaskColors.critical -> TaskPriority(1, 1)
        MorandiTaskColors.important -> TaskPriority(1, 0)
        MorandiTaskColors.urgent -> TaskPriority(0, 1)
        MorandiTaskColors.normal,
        MorandiTaskColors.lowPriority,
        null -> TaskPriority(0, 0)
        else -> TaskPriority(0, 0)
    }
