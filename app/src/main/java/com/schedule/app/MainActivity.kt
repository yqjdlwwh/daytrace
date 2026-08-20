package com.schedule.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.schedule.app.data.auth.AuthTokenStore
import com.schedule.app.reminder.TaskReminderScheduler
import com.schedule.app.ui.ScheduleApp

class MainActivity : ComponentActivity() {
    private var requestedTaskId by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedTaskId = intent.getStringExtra(TaskReminderScheduler.EXTRA_TASK_ID)
        val authTokenStore = AuthTokenStore(applicationContext)
        setContent {
            ScheduleApp(
                authTokenStore = authTokenStore,
                requestedTaskId = requestedTaskId,
                onRequestedTaskHandled = { requestedTaskId = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        requestedTaskId = intent.getStringExtra(TaskReminderScheduler.EXTRA_TASK_ID)
    }
}
