package com.schedule.app.data.auth

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * 认证 Token 存储
 * 管理用户认证状态和 Token
 */
class AuthTokenStore(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    private val _authState = MutableStateFlow(loadAuthState())
    val authState: StateFlow<AuthState> = _authState

    fun isLoggedIn(): Boolean = _authState.value.isLoggedIn

    fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    fun getUserId(): String? = prefs.getString(KEY_USER_ID, null)

    fun getUserEmail(): String? = prefs.getString(KEY_USER_EMAIL, null)

    fun getNickname(): String? = getNicknameForEmail(getUserEmail())

    fun saveNickname(nickname: String) {
        val cleanedNickname = nickname.trim()
        prefs.edit()
            .putString(nicknameKey(_authState.value.email), cleanedNickname)
            .remove(KEY_NICKNAME)
            .apply()
        _authState.value = _authState.value.copy(nickname = cleanedNickname)
    }

    fun saveTokens(
        accessToken: String,
        refreshToken: String,
        userId: String,
        email: String,
        nickname: String? = null
    ) {
        val cleanedNickname = nickname?.trim()?.takeIf { it.isNotBlank() }
            ?: getNicknameForEmail(email)
            ?: email
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putString(KEY_USER_ID, userId)
            .putString(KEY_USER_EMAIL, email)
            .putString(nicknameKey(email), cleanedNickname)
            .remove(KEY_NICKNAME)
            .apply()
        _authState.value = AuthState(isLoggedIn = true, userId = userId, email = email, nickname = cleanedNickname)
    }

    fun clearTokens() {
        prefs.edit()
            .remove(KEY_ACCESS_TOKEN)
            .remove(KEY_REFRESH_TOKEN)
            .remove(KEY_USER_ID)
            .remove(KEY_USER_EMAIL)
            .apply()
        _authState.value = AuthState(isLoggedIn = false, userId = null, email = null, nickname = null)
    }

    fun clearDeletedAccount() {
        val email = getUserEmail()
        prefs.edit()
            .remove(KEY_ACCESS_TOKEN)
            .remove(KEY_REFRESH_TOKEN)
            .remove(KEY_USER_ID)
            .remove(KEY_USER_EMAIL)
            .remove(nicknameKey(email))
            .remove(KEY_NICKNAME)
            .apply()
        _authState.value = AuthState(isLoggedIn = false, userId = null, email = null, nickname = null)
    }

    private fun loadAuthState(): AuthState {
        val accessToken = prefs.getString(KEY_ACCESS_TOKEN, null)
        val userId = prefs.getString(KEY_USER_ID, null)
        val email = prefs.getString(KEY_USER_EMAIL, null)
        return AuthState(
            isLoggedIn = accessToken != null && userId != null,
            userId = userId,
            email = email,
            nickname = getNicknameForEmail(email) ?: email
        )
    }

    private fun getNicknameForEmail(email: String?): String? {
        val normalizedEmail = email?.trim()?.takeIf { it.isNotBlank() }
        return prefs.getString(nicknameKey(normalizedEmail), null)?.takeIf { it.isNotBlank() }
    }

    private fun nicknameKey(email: String?): String =
        email?.trim()?.lowercase()?.takeIf { it.isNotBlank() }?.let { "$KEY_NICKNAME:$it" } ?: KEY_NICKNAME

    companion object {
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_NICKNAME = "nickname"
    }
}

/**
 * 认证状态
 */
data class AuthState(
    val isLoggedIn: Boolean,
    val userId: String?,
    val email: String?,
    val nickname: String? = email
)
