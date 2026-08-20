package com.schedule.app.data.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 注册请求
 */
@Serializable
data class SignUpRequest(
    @SerialName("email")
    val email: String,
    @SerialName("password")
    val password: String
)

/**
 * 登录请求
 */
@Serializable
data class SignInRequest(
    @SerialName("email")
    val email: String,
    @SerialName("password")
    val password: String
)

/**
 * 刷新 Token 请求
 */
@Serializable
data class RefreshTokenRequest(
    @SerialName("refresh_token")
    val refreshToken: String
)

@Serializable
data class RecoverPasswordRequest(
    @SerialName("email")
    val email: String
)

@Serializable
data class VerifyRecoveryCodeRequest(
    @SerialName("email")
    val email: String,
    @SerialName("token")
    val token: String,
    @SerialName("type")
    val type: String = "recovery"
)

@Serializable
data class UpdatePasswordRequest(
    @SerialName("password")
    val password: String
)

@Serializable
data class UpdateUserMetadataRequest(
    @SerialName("data")
    val data: AuthUserMetadataPayload
)

@Serializable
data class AuthUserMetadataPayload(
    @SerialName("nickname")
    val nickname: String? = null,
    @SerialName("display_name")
    val displayName: String? = nickname
)

/**
 * 认证响应
 */
@Serializable
data class AuthResponse(
    @SerialName("access_token")
    val accessToken: String? = null,
    @SerialName("refresh_token")
    val refreshToken: String? = null,
    @SerialName("user")
    val user: AuthUser? = null,
    @SerialName("id")
    val id: String? = null,
    @SerialName("email")
    val email: String? = null,
    @SerialName("user_metadata")
    val userMetadata: AuthUserMetadataPayload? = null,
    @SerialName("identities")
    val identities: List<AuthIdentity> = emptyList(),
    @SerialName("error")
    val error: AuthError? = null
)

/**
 * 用户信息
 */
@Serializable
data class AuthUser(
    @SerialName("id")
    val id: String,
    @SerialName("email")
    val email: String = "",
    @SerialName("user_metadata")
    val userMetadata: AuthUserMetadataPayload? = null,
    @SerialName("identities")
    val identities: List<AuthIdentity> = emptyList()
)

fun AuthUser.resolvedNickname(): String? =
    userMetadata?.displayName?.trim()?.takeIf { it.isNotBlank() }
        ?: userMetadata?.nickname?.trim()?.takeIf { it.isNotBlank() }

/**
 * Supabase identity payload. Only presence is needed by the app.
 */
@Serializable
data class AuthIdentity(
    @SerialName("id")
    val id: String? = null
)

/**
 * 错误信息
 */
@Serializable
data class AuthError(
    @SerialName("message")
    val message: String? = null,
    @SerialName("error_description")
    val errorDescription: String? = null,
    @SerialName("msg")
    val msg: String? = null,
    @SerialName("error")
    val errorCode: String? = null,
    @SerialName("code")
    val code: Int? = null
) {
    val displayMessage: String
        get() = errorDescription ?: msg ?: message ?: errorCode ?: "操作失败"
}
