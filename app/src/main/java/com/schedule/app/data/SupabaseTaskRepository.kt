package com.schedule.app.data

import com.schedule.app.domain.TaskListItem
import com.schedule.app.domain.model.Task
import com.schedule.app.domain.model.TaskSourceType
import com.schedule.app.domain.model.TaskStatus
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import java.time.LocalDate

class SupabaseTaskRepository(
    private val httpClient: HttpClient = supabaseHttpClient()
) {
    suspend fun fetchTasks(): Result<List<TaskListItem>> = runCatching {
        val response = httpClient.get {
            applySupabaseHeaders()
            applySupabaseQuery(taskReadQuerySpec())
        }

        if (response.status != HttpStatusCode.OK) {
            error("加载任务失败：HTTP ${response.status.value}")
        }

        response.body<List<RemoteTaskDto>>().map { it.toDomain() }
    }

    suspend fun createTask(task: TaskListItem): Result<Unit> = runCatching {
        createTask(task.toCloudTask()).getOrThrow()
    }

    suspend fun updateTask(task: TaskListItem): Result<Unit> = runCatching {
        updateTask(task.toCloudTask()).getOrThrow()
    }

    suspend fun fetchTaskModels(): Result<List<Task>> = runCatching {
        val response = httpClient.get {
            applySupabaseHeaders()
            applySupabaseQuery(taskReadQuerySpec())
        }

        if (response.status != HttpStatusCode.OK) {
            error("加载任务失败：HTTP ${response.status.value}")
        }

        response.body<List<RemoteTaskDto>>().map { it.toTask() }
    }

    suspend fun createTask(task: Task): Result<Unit> = runCatching {
        val response = httpClient.post {
            applySupabaseHeaders()
            applySupabaseQuery(
                SupabaseQuerySpec(
                    table = "tasks",
                    select = "id"
                )
            )
            contentType(io.ktor.http.ContentType.Application.Json)
            header("Prefer", "resolution=merge-duplicates,return=minimal")
            setBody(task.toRemotePayload())
        }

        if (response.status != HttpStatusCode.Created && response.status != HttpStatusCode.NoContent && response.status != HttpStatusCode.OK) {
            error("新增任务失败：HTTP ${response.status.value}")
        }
    }

    suspend fun updateTask(task: Task): Result<Unit> = runCatching {
        val response = httpClient.patch {
            applySupabaseHeaders()
            applySupabaseQuery(
                SupabaseQuerySpec(
                    table = "tasks",
                    select = "id",
                    filters = listOf("id.eq.${task.id}")
                )
            )
            contentType(io.ktor.http.ContentType.Application.Json)
            header("Prefer", "return=minimal")
            setBody(task.toRemotePayload())
        }

        if (response.status != HttpStatusCode.NoContent && response.status != HttpStatusCode.OK) {
            error("更新任务失败：HTTP ${response.status.value}")
        }
    }

    private fun TaskListItem.toCloudTask(): Task =
        Task(
            id = id,
            title = title,
            categoryId = when (category) {
                com.schedule.app.domain.TaskCategory.WORK -> "work"
                com.schedule.app.domain.TaskCategory.LIFE -> "life"
            },
            taskDate = LocalDate.now(),
            status = if (isCompleted) TaskStatus.COMPLETED else TaskStatus.ACTIVE,
            sortOrder = sortOrder,
            sourceType = TaskSourceType.SINGLE
        )
}
