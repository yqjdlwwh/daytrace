package com.schedule.app.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.schedule.app.domain.model.Task

class TaskReminderScheduler(context: Context) {
    private val appContext = context.applicationContext
    private val alarmManager = appContext.getSystemService(AlarmManager::class.java)
    private val store = TaskReminderStore(appContext)

    fun schedule(task: Task): Boolean {
        cancel(task.id)
        val reminder = task.toTaskReminder() ?: return true
        return runCatching {
            schedule(reminder)
            store.put(reminder)
        }.isSuccess
    }

    fun cancel(taskId: String) {
        alarmManager.cancel(pendingIntent(taskId))
        store.remove(taskId)
    }

    fun cancelAll() {
        store.all().forEach { alarmManager.cancel(pendingIntent(it.taskId)) }
        store.clear()
    }

    fun reconcile(tasks: List<Task>) {
        val taskIds = tasks.mapTo(mutableSetOf()) { it.id }
        store.all()
            .filterNot { it.taskId in taskIds }
            .forEach { cancel(it.taskId) }
        tasks.forEach(::schedule)
    }

    internal fun restoreScheduledReminders(nowMillis: Long = System.currentTimeMillis()) {
        store.all().forEach { stored ->
            if (stored.triggerAtMillis <= nowMillis) {
                store.remove(stored.taskId)
            } else {
                schedule(
                    TaskReminder(
                        taskId = stored.taskId,
                        title = stored.title,
                        description = stored.description,
                        triggerAtMillis = stored.triggerAtMillis
                    )
                )
            }
        }
    }

    private fun schedule(reminder: TaskReminder) {
        val intent = Intent(appContext, TaskReminderReceiver::class.java).apply {
            action = ACTION_REMIND_TASK
            putExtra(EXTRA_TASK_ID, reminder.taskId)
            putExtra(EXTRA_TASK_TITLE, reminder.title)
            putExtra(EXTRA_TASK_DESCRIPTION, reminder.description)
        }
        val populatedOperation = PendingIntent.getBroadcast(
            appContext,
            reminder.taskId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                reminder.triggerAtMillis,
                populatedOperation
            )
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                reminder.triggerAtMillis,
                populatedOperation
            )
        }
    }

    private fun pendingIntent(taskId: String): PendingIntent =
        PendingIntent.getBroadcast(
            appContext,
            taskId.hashCode(),
            Intent(appContext, TaskReminderReceiver::class.java).apply {
                action = ACTION_REMIND_TASK
                putExtra(EXTRA_TASK_ID, taskId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    companion object {
        const val ACTION_REMIND_TASK = "com.schedule.app.action.REMIND_TASK"
        const val EXTRA_TASK_ID = "task_id"
        const val EXTRA_TASK_TITLE = "task_title"
        const val EXTRA_TASK_DESCRIPTION = "task_description"
    }
}
