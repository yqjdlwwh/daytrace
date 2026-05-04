package com.schedule.app.data

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.http.isSuccess

data class SupabaseConnectionStatus(
    val isConfigured: Boolean,
    val isConnected: Boolean,
    val errorMessage: String? = null
)

object SupabaseConnectionChecker {
    private val httpClient = supabaseHttpClient()

    suspend fun check(): SupabaseConnectionStatus {
        if (!SupabaseProvider.hasClientConfig()) {
            return SupabaseConnectionStatus(
                isConfigured = false,
                isConnected = false
            )
        }

        return runCatching {
            val response = httpClient.get("${SupabaseProvider.url}/rest/v1/") {
                applySupabaseHeaders()
            }

            SupabaseConnectionStatus(
                isConfigured = true,
                isConnected = response.status.isSuccess(),
                errorMessage = if (response.status.isSuccess()) null else "HTTP ${response.status.value}"
            )
        }.getOrElse { throwable ->
            SupabaseConnectionStatus(
                isConfigured = true,
                isConnected = false,
                errorMessage = throwable.message
            )
        }
    }
}
