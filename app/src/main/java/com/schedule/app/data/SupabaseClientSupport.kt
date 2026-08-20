package com.schedule.app.data

import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.accept
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.parameters
import io.ktor.http.takeFrom
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

internal data class SupabaseQuerySpec(
    val table: String,
    val select: String,
    val filters: List<String> = emptyList(),
    val orders: List<String> = emptyList()
)

internal fun supabaseHttpClient(): HttpClient =
    HttpClient(Android) {
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    explicitNulls = false
                }
            )
        }
    }

internal fun HttpRequestBuilder.applySupabaseHeaders(accessToken: String? = null) {
    accept(ContentType.Application.Json)
    header("apikey", SupabaseProvider.publishableKey)
    header(HttpHeaders.Authorization, "Bearer ${accessToken ?: SupabaseProvider.publishableKey}")
}

internal fun HttpRequestBuilder.applySupabaseQuery(spec: SupabaseQuerySpec) {
    url {
        takeFrom("${SupabaseProvider.url}/rest/v1/${spec.table}")
        parameters.append("select", spec.select)
        spec.filters.forEach { filter ->
            val parts = filter.split(".", limit = 3)
            if (parts.size == 3) {
                parameters.append(parts[0], "${parts[1]}.${parts[2]}")
            }
        }
        spec.orders.forEach { order ->
            parameters.append("order", order)
        }
    }
}

internal fun taskReadQuerySpec(): SupabaseQuerySpec =
    SupabaseQuerySpec(
        table = "tasks",
        select = "id,title,description,category_id,task_date,task_time,is_all_day,status,display_color,importance_level,urgency_level,sort_order,source_type,recurrence_rule_id,user_id,is_deleted,created_at,updated_at,version",
        filters = listOf("is_deleted.eq.false"),
        orders = listOf("is_all_day.desc", "task_time.asc", "sort_order.asc")
    )

internal fun categoryReadQuerySpec(): SupabaseQuerySpec =
    SupabaseQuerySpec(
        table = "categories",
        select = "id,name,color,sort_order,user_id,is_deleted,created_at,updated_at",
        orders = listOf("sort_order.asc", "updated_at.desc")
    )

internal fun recurrenceRuleReadQuerySpec(taskId: String? = null): SupabaseQuerySpec =
    SupabaseQuerySpec(
        table = "recurrence_rules",
        select = "id,task_id,frequency,interval_value,weekdays,monthday,custom_payload,end_type,end_date,occurrence_limit,is_deleted,created_at,updated_at",
        filters = taskId?.let { listOf("task_id.eq.$it") }.orEmpty(),
        orders = listOf("updated_at.desc")
    )

internal fun recurrenceOccurrenceReadQuerySpec(
    taskId: String? = null,
    from: java.time.LocalDate? = null,
    to: java.time.LocalDate? = null
): SupabaseQuerySpec =
    SupabaseQuerySpec(
        table = "task_occurrences",
        select = "id,task_id,recurrence_rule_id,occurrence_date,occurrence_time,status,override_title,override_description,override_color,sort_order,is_deleted,created_at,updated_at,version",
        filters = buildList {
            if (taskId != null) add("task_id.eq.$taskId")
            if (from != null) add("occurrence_date.gte.$from")
            if (to != null) add("occurrence_date.lte.$to")
        },
        orders = listOf("occurrence_date.asc", "sort_order.asc")
    )

internal fun settingsReadQuerySpec(): SupabaseQuerySpec =
    SupabaseQuerySpec(
        table = "app_settings",
        select = "id,default_view,week_start_day,default_category_id,reminder_enabled,theme_mode,created_at,updated_at",
        filters = listOf("id.eq.default"),
        orders = listOf("id.asc")
    )
