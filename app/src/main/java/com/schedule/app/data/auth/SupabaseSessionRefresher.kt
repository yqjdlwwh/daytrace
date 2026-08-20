package com.schedule.app.data.auth

import com.schedule.app.data.SupabaseProvider
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class SupabaseSessionRefresher(
    private val authTokenStore: AuthTokenStore,
    private val refreshSession: suspend (String) -> AuthResponse = { refreshToken ->
        SupabaseAuthRepository(
            supabaseUrl = SupabaseProvider.url,
            supabaseKey = SupabaseProvider.publishableKey
        ).refreshToken(refreshToken).getOrThrow()
    }
) {
    suspend fun refreshAfterUnauthorized(failedAccessToken: String?): Result<String> =
        runCatching {
            refreshMutex.withLock {
                val currentAccessToken = authTokenStore.getAccessToken()
                if (!currentAccessToken.isNullOrBlank() && currentAccessToken != failedAccessToken) {
                    return@withLock currentAccessToken
                }

                val refreshToken = authTokenStore.getRefreshToken()
                    ?: error("登录状态已过期，请重新登录")
                val refreshedSession = resolveRefreshedSession(
                    response = refreshSession(refreshToken),
                    previousRefreshToken = refreshToken,
                    currentUserId = authTokenStore.getUserId(),
                    currentEmail = authTokenStore.getUserEmail()
                )

                authTokenStore.saveTokens(
                    accessToken = refreshedSession.accessToken,
                    refreshToken = refreshedSession.refreshToken,
                    userId = refreshedSession.userId,
                    email = refreshedSession.email,
                    nickname = refreshedSession.nickname
                )
                refreshedSession.accessToken
            }
        }.onFailure {
            authTokenStore.clearTokens()
        }

    private companion object {
        val refreshMutex = Mutex()
    }
}

internal data class RefreshedSession(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val email: String,
    val nickname: String?
)

internal fun resolveRefreshedSession(
    response: AuthResponse,
    previousRefreshToken: String,
    currentUserId: String?,
    currentEmail: String?
): RefreshedSession {
    response.error?.displayMessage?.takeIf { it.isNotBlank() }?.let(::error)
    return RefreshedSession(
        accessToken = response.accessToken
            ?: error("登录状态已过期，请重新登录"),
        refreshToken = response.refreshToken ?: previousRefreshToken,
        userId = response.user?.id ?: response.id ?: currentUserId
            ?: error("用户信息缺失，请重新登录"),
        email = response.user?.email?.takeIf { it.isNotBlank() }
            ?: response.email?.takeIf { it.isNotBlank() }
            ?: currentEmail.orEmpty(),
        nickname = response.user?.resolvedNickname()
    )
}
