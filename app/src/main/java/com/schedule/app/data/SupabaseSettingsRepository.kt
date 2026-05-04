package com.schedule.app.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType

class SupabaseSettingsRepository(
    private val httpClient: HttpClient = supabaseHttpClient()
) {
    suspend fun fetchSettings(): Result<RemoteAppSettingsDto> = runCatching {
        val response = httpClient.get {
            applySupabaseHeaders()
            applySupabaseQuery(settingsReadQuerySpec())
        }

        if (response.status != HttpStatusCode.OK) {
            error("加载设置失败：HTTP ${response.status.value}")
        }

        response.body<List<RemoteAppSettingsDto>>().firstOrNull() ?: RemoteAppSettingsDto()
    }

    suspend fun saveSettings(settings: RemoteAppSettingsDto): Result<Unit> = runCatching {
        val response = httpClient.post {
            applySupabaseHeaders()
            applySupabaseQuery(
                SupabaseQuerySpec(
                    table = "app_settings",
                    select = "id"
                )
            )
            contentType(io.ktor.http.ContentType.Application.Json)
            header("Prefer", "resolution=merge-duplicates,return=minimal")
            setBody(settings)
        }

        if (response.status != HttpStatusCode.Created && response.status != HttpStatusCode.NoContent && response.status != HttpStatusCode.OK) {
            error("保存设置失败：HTTP ${response.status.value}")
        }
    }

    suspend fun patchSettings(settings: RemoteAppSettingsDto): Result<Unit> = runCatching {
        val response = httpClient.patch {
            applySupabaseHeaders()
            applySupabaseQuery(
                SupabaseQuerySpec(
                    table = "app_settings",
                    select = "id",
                    filters = listOf("id.eq.${settings.id}")
                )
            )
            contentType(io.ktor.http.ContentType.Application.Json)
            header("Prefer", "return=minimal")
            setBody(settings)
        }

        if (response.status != HttpStatusCode.NoContent && response.status != HttpStatusCode.OK) {
            error("更新设置失败：HTTP ${response.status.value}")
        }
    }
}
