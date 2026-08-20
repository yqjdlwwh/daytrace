package com.schedule.app.data

import com.schedule.app.data.auth.AuthTokenStore
import com.schedule.app.data.auth.SupabaseSessionRefresher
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
import io.ktor.client.statement.bodyAsText
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import java.time.LocalDate

class SupabaseTaskRepository(
    private val authTokenStore: AuthTokenStore,
    private val httpClient: HttpClient = supabaseHttpClient(),
    private val sessionRefresher: SupabaseSessionRefresher = SupabaseSessionRefresher(authTokenStore)
) {
    private val accessToken: String? get() = authTokenStore.getAccessToken()
    private val userId: String? get() = authTokenStore.getUserId()

    suspend fun fetchTasks(): Result<List<TaskListItem>> = runCatching {
        val response = executeWithFreshSession { token ->
            httpClient.get {
                applySupabaseHeaders(token)
                applySupabaseQuery(taskReadQuerySpec())
            }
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
        val response = executeWithFreshSession { token ->
            httpClient.get {
                applySupabaseHeaders(token)
                applySupabaseQuery(taskReadQuerySpec())
            }
        }

        if (response.status != HttpStatusCode.OK) {
            error("加载任务失败：HTTP ${response.status.value}")
        }

        response.body<List<RemoteTaskDto>>().map { it.toTask() }
    }

    suspend fun createTask(task: Task): Result<Unit> = runCatching {
        val resolvedUserId = userId ?: error("未登录或用户信息缺失，无法保存任务")
        val response = executeWithFreshSession { token ->
            httpClient.post {
                applySupabaseHeaders(token)
                applySupabaseQuery(
                    SupabaseQuerySpec(
                        table = "tasks",
                        select = "id"
                    )
                )
                contentType(ContentType.Application.Json)
                header("Prefer", "resolution=merge-duplicates,return=representation")
                setBody(task.toRemotePayload(resolvedUserId))
            }
        }

        if (response.status != HttpStatusCode.Created &&
            response.status != HttpStatusCode.OK
        ) {
            val detail = response.bodyAsText().ifBlank { "HTTP ${response.status.value}" }
            error("新增任务失败：$detail")
        }

        val body = response.bodyAsText()
        if (body.isBlank() || body == "[]") {
            error("新增任务失败：任务未被服务器接受，请检查登录状态后重试")
        }
    }

    suspend fun updateTask(task: Task): Result<Unit> = runCatching {
        val resolvedUserId = userId ?: error("未登录或用户信息缺失，无法保存任务")
        val response = executeWithFreshSession { token ->
            httpClient.patch {
                applySupabaseHeaders(token)
                applySupabaseQuery(
                    SupabaseQuerySpec(
                        table = "tasks",
                        select = "id",
                        filters = listOf("id.eq.${task.id}")
                    )
                )
                contentType(ContentType.Application.Json)
                header("Prefer", "return=representation")
                setBody(task.toRemotePayload(resolvedUserId))
            }
        }

        if (response.status != HttpStatusCode.OK) {
            val detail = response.bodyAsText().ifBlank { "HTTP ${response.status.value}" }
            error("更新任务失败：$detail")
        }

        val body = response.bodyAsText()
        if (body.isBlank() || body == "[]") {
            error("更新任务失败：任务未被服务器接受，请检查登录状态后重试")
        }
    }

    private suspend fun executeWithFreshSession(
        request: suspend (String?) -> HttpResponse
    ): HttpResponse {
        val failedToken = accessToken
        val firstResponse = request(failedToken)
        if (!shouldRefreshSession(firstResponse.status)) {
            return firstResponse
        }

        val refreshedToken = sessionRefresher.refreshAfterUnauthorized(failedToken)
            .getOrElse { error("登录状态已过期，请重新登录：${it.message.orEmpty()}") }
        return request(refreshedToken)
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

internal fun shouldRefreshSession(status: HttpStatusCode): Boolean =
    status == HttpStatusCode.Unauthorized
