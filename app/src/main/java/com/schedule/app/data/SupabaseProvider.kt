package com.schedule.app.data

import com.schedule.app.BuildConfig

object SupabaseProvider {
    val url: String = BuildConfig.SUPABASE_URL
    val publishableKey: String = BuildConfig.SUPABASE_PUBLISHABLE_KEY

    fun hasClientConfig(): Boolean = url.isNotBlank() && publishableKey.isNotBlank()

    fun hasCloudConfig(): Boolean =
        hasClientConfig() && url.startsWith("https://", ignoreCase = true)

    fun maskedKeyTail(): String {
        if (publishableKey.isBlank()) {
            return ""
        }
        return publishableKey.takeLast(6)
    }
}
