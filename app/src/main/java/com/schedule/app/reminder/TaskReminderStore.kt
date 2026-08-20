package com.schedule.app.reminder

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
internal data class StoredTaskReminder(
    val taskId: String,
    val title: String,
    val description: String,
    val triggerAtMillis: Long
)

internal class TaskReminderStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    fun all(): List<StoredTaskReminder> =
        prefs.getString(KEY_REMINDERS, null)
            ?.let { runCatching { json.decodeFromString<List<StoredTaskReminder>>(it) }.getOrNull() }
            .orEmpty()

    fun put(reminder: TaskReminder) {
        val updated = all()
            .filterNot { it.taskId == reminder.taskId }
            .plus(reminder.toStored())
        save(updated)
    }

    fun remove(taskId: String) {
        save(all().filterNot { it.taskId == taskId })
    }

    fun clear() {
        prefs.edit().remove(KEY_REMINDERS).apply()
    }

    private fun save(reminders: List<StoredTaskReminder>) {
        prefs.edit().putString(KEY_REMINDERS, json.encodeToString(reminders)).apply()
    }

    private fun TaskReminder.toStored() = StoredTaskReminder(
        taskId = taskId,
        title = title,
        description = description,
        triggerAtMillis = triggerAtMillis
    )

    companion object {
        private const val PREFS_NAME = "task_reminders"
        private const val KEY_REMINDERS = "scheduled_reminders"
    }
}
