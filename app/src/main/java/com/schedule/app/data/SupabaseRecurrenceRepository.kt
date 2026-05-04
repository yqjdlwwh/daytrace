package com.schedule.app.data

import com.schedule.app.domain.model.RecurrenceRule
import com.schedule.app.domain.model.TaskOccurrence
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

class SupabaseRecurrenceRepository(
    private val httpClient: HttpClient = supabaseHttpClient()
) {
    suspend fun fetchRecurrenceRules(taskId: String? = null): Result<List<RecurrenceRule>> = runCatching {
        val response = httpClient.get {
            applySupabaseHeaders()
            applySupabaseQuery(recurrenceRuleReadQuerySpec(taskId))
        }

        if (response.status != HttpStatusCode.OK) {
            error("加载重复规则失败：HTTP ${response.status.value}")
        }

        response.body<List<RemoteRecurrenceRuleDto>>().map { it.toDomain() }
    }

    suspend fun saveRecurrenceRule(rule: RecurrenceRule): Result<Unit> = runCatching {
        val response = httpClient.post {
            applySupabaseHeaders()
            applySupabaseQuery(
                SupabaseQuerySpec(
                    table = "recurrence_rules",
                    select = "id"
                )
            )
            contentType(io.ktor.http.ContentType.Application.Json)
            header("Prefer", "resolution=merge-duplicates,return=minimal")
            setBody(rule.toRemotePayload())
        }

        if (response.status != HttpStatusCode.Created && response.status != HttpStatusCode.NoContent && response.status != HttpStatusCode.OK) {
            error("保存重复规则失败：HTTP ${response.status.value}")
        }
    }

    suspend fun fetchTaskOccurrences(
        taskId: String? = null,
        from: LocalDate? = null,
        to: LocalDate? = null
    ): Result<List<TaskOccurrence>> = runCatching {
        val response = httpClient.get {
            applySupabaseHeaders()
            applySupabaseQuery(recurrenceOccurrenceReadQuerySpec(taskId, from, to))
        }

        if (response.status != HttpStatusCode.OK) {
            error("加载重复实例失败：HTTP ${response.status.value}")
        }

        response.body<List<RemoteTaskOccurrenceDto>>().map { it.toDomain() }
    }

    suspend fun saveTaskOccurrence(occurrence: TaskOccurrence): Result<Unit> = runCatching {
        val response = httpClient.post {
            applySupabaseHeaders()
            applySupabaseQuery(
                SupabaseQuerySpec(
                    table = "task_occurrences",
                    select = "id"
                )
            )
            contentType(io.ktor.http.ContentType.Application.Json)
            header("Prefer", "resolution=merge-duplicates,return=minimal")
            setBody(occurrence.toRemotePayload())
        }

        if (response.status != HttpStatusCode.Created && response.status != HttpStatusCode.NoContent && response.status != HttpStatusCode.OK) {
            error("保存重复实例失败：HTTP ${response.status.value}")
        }
    }
}
