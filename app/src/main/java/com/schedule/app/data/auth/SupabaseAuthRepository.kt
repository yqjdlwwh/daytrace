package com.schedule.app.data.auth

import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.put
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class SupabaseAuthRepository(
    private val supabaseUrl: String,
    private val supabaseKey: String
) {
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val httpClient = HttpClient {
        expectSuccess = false
        install(ContentNegotiation) {
            json(json)
        }
    }

    suspend fun signUp(email: String, password: String): Result<AuthResponse> = runCatching {
        val response = httpClient.post("$supabaseUrl/auth/v1/signup") {
            contentType(ContentType.Application.Json)
            header("apikey", supabaseKey)
            header("Authorization", "Bearer $supabaseKey")
            setBody(SignUpRequest(email = email.trim(), password = password))
        }
        val rawText = response.bodyAsText()
        val body = decodeAuthResponse(rawText)

        if (!response.status.isSuccess()) {
            val errorMsg = parseErrorMessage(rawText)
                ?: body.error?.displayMessage
                ?: "注册失败 (${response.status.value})"
            body.copy(error = AuthError(msg = errorMsg))
        } else {
            body
        }
    }

    suspend fun signIn(email: String, password: String): Result<AuthResponse> = runCatching {
        val response = httpClient.post("$supabaseUrl/auth/v1/token?grant_type=password") {
            contentType(ContentType.Application.Json)
            header("apikey", supabaseKey)
            header("Authorization", "Bearer $supabaseKey")
            setBody(SignInRequest(email = email.trim(), password = password))
        }
        val rawText = response.bodyAsText()
        val body = decodeAuthResponse(rawText)

        if (!response.status.isSuccess()) {
            val errorMsg = parseErrorMessage(rawText)
                ?: body.error?.displayMessage
                ?: "登录失败 (${response.status.value})"
            body.copy(error = AuthError(msg = errorMsg))
        } else {
            body
        }
    }

    suspend fun refreshToken(refreshToken: String): Result<AuthResponse> = runCatching {
        val response = httpClient.post("$supabaseUrl/auth/v1/token?grant_type=refresh_token") {
            contentType(ContentType.Application.Json)
            header("apikey", supabaseKey)
            header("Authorization", "Bearer $supabaseKey")
            setBody(RefreshTokenRequest(refreshToken = refreshToken))
        }
        val rawText = response.bodyAsText()
        val body = decodeAuthResponse(rawText)
        if (!response.status.isSuccess()) {
            error(
                parseErrorMessage(rawText)
                    ?: body.error?.displayMessage
                    ?: "登录状态已过期，请重新登录"
            )
        }
        body
    }

    suspend fun updatePassword(accessToken: String, newPassword: String): Result<Unit> = runCatching {
        val response = httpClient.put("$supabaseUrl/auth/v1/user") {
            contentType(ContentType.Application.Json)
            header("apikey", supabaseKey)
            header("Authorization", "Bearer $accessToken")
            setBody(UpdatePasswordRequest(password = newPassword))
        }
        val rawText = response.bodyAsText()
        if (!response.status.isSuccess()) {
            error(parseErrorMessage(rawText) ?: "修改密码失败 (${response.status.value})")
        }
    }

    suspend fun updateNickname(accessToken: String, nickname: String): Result<AuthUser> = runCatching {
        val cleanedNickname = nickname.trim()
        val response = httpClient.put("$supabaseUrl/auth/v1/user") {
            contentType(ContentType.Application.Json)
            header("apikey", supabaseKey)
            header("Authorization", "Bearer $accessToken")
            setBody(
                UpdateUserMetadataRequest(
                    data = AuthUserMetadataPayload(
                        nickname = cleanedNickname,
                        displayName = cleanedNickname
                    )
                )
            )
        }
        val rawText = response.bodyAsText()
        if (!response.status.isSuccess()) {
            error(parseErrorMessage(rawText) ?: "保存昵称失败 (${response.status.value})")
        }
        decodeAuthUser(rawText)
    }

    suspend fun fetchCurrentUser(accessToken: String): Result<AuthUser> = runCatching {
        val response = httpClient.get("$supabaseUrl/auth/v1/user") {
            contentType(ContentType.Application.Json)
            header("apikey", supabaseKey)
            header("Authorization", "Bearer $accessToken")
        }
        val rawText = response.bodyAsText()
        if (!response.status.isSuccess()) {
            error(parseErrorMessage(rawText) ?: "加载账号信息失败 (${response.status.value})")
        }
        decodeAuthUser(rawText)
    }

    suspend fun deleteCurrentUser(accessToken: String): Result<Unit> = runCatching {
        val response = performDeleteCurrentUser(accessToken)
        if (!response.status.isSuccess()) {
            error(parseErrorMessage(response.rawText) ?: "注销账号失败 (${response.status.value})")
        }
    }

    suspend fun deleteCurrentUser(authTokenStore: AuthTokenStore): Result<Unit> = runCatching {
        val accessToken = authTokenStore.getAccessToken()
            ?: error("登录已过期，请重新登录后再注销")
        var response = performDeleteCurrentUser(accessToken)
        if (response.status.value == 401) {
            val refreshedToken = SupabaseSessionRefresher(authTokenStore)
                .refreshAfterUnauthorized(accessToken)
                .getOrThrow()
            response = performDeleteCurrentUser(refreshedToken)
        }
        if (!response.status.isSuccess()) {
            error(parseErrorMessage(response.rawText) ?: "注销账号失败 (${response.status.value})")
        }
    }

    private suspend fun performDeleteCurrentUser(accessToken: String): DeleteUserHttpResponse {
        val response = httpClient.post("$supabaseUrl/rest/v1/rpc/delete_current_user") {
            contentType(ContentType.Application.Json)
            header("apikey", supabaseKey)
            header("Authorization", "Bearer $accessToken")
            setBody(emptyMap<String, String>())
        }
        return DeleteUserHttpResponse(response.status, response.bodyAsText())
    }

    suspend fun sendPasswordRecoveryCode(email: String): Result<Unit> = runCatching {
        val response = httpClient.post("$supabaseUrl/auth/v1/recover") {
            contentType(ContentType.Application.Json)
            header("apikey", supabaseKey)
            header("Authorization", "Bearer $supabaseKey")
            setBody(RecoverPasswordRequest(email = email.trim()))
        }
        val rawText = response.bodyAsText()
        if (!response.status.isSuccess()) {
            error(parseErrorMessage(rawText) ?: "发送验证码失败 (${response.status.value})")
        }
    }

    suspend fun verifyPasswordRecoveryCode(email: String, code: String): Result<AuthResponse> = runCatching {
        val response = httpClient.post("$supabaseUrl/auth/v1/verify") {
            contentType(ContentType.Application.Json)
            header("apikey", supabaseKey)
            header("Authorization", "Bearer $supabaseKey")
            setBody(
                VerifyRecoveryCodeRequest(
                    email = email.trim(),
                    token = code.trim()
                )
            )
        }
        val rawText = response.bodyAsText()
        val body = decodeAuthResponse(rawText)

        if (!response.status.isSuccess()) {
            val errorMsg = parseErrorMessage(rawText)
                ?: body.error?.displayMessage
                ?: "验证码校验失败 (${response.status.value})"
            body.copy(error = AuthError(msg = errorMsg))
        } else {
            body
        }
    }

    private fun decodeAuthResponse(rawText: String): AuthResponse =
        try {
            json.decodeFromString(AuthResponse.serializer(), rawText)
        } catch (_: SerializationException) {
            AuthResponse(error = AuthError(msg = parseErrorMessage(rawText) ?: "服务响应异常，请稍后再试"))
        } catch (_: IllegalArgumentException) {
            AuthResponse(error = AuthError(msg = parseErrorMessage(rawText) ?: "服务响应异常，请稍后再试"))
        }

    private fun decodeAuthUser(rawText: String): AuthUser =
        try {
            json.decodeFromString(AuthUser.serializer(), rawText)
        } catch (_: SerializationException) {
            error(parseErrorMessage(rawText) ?: "服务响应异常，请稍后再试")
        } catch (_: IllegalArgumentException) {
            error(parseErrorMessage(rawText) ?: "服务响应异常，请稍后再试")
        }

    private fun parseErrorMessage(rawJson: String): String? {
        return try {
            val obj = json.parseToJsonElement(rawJson).jsonObject
            val rawMsg = obj["error_description"]?.jsonPrimitive?.content
                ?: obj["msg"]?.jsonPrimitive?.content
                ?: obj["message"]?.jsonPrimitive?.content
                ?: obj["error"]?.jsonPrimitive?.content
            rawMsg?.let(::translateErrorMessage)
        } catch (_: Exception) {
            rawJson.takeIf { it.isNotBlank() }?.let(::translateErrorMessage)
        }
    }

    private fun translateErrorMessage(raw: String): String {
        val lower = raw.lowercase()
        return when {
            lower.contains("password should be at least") ->
                "密码至少需要 6 位字符"
            lower.contains("signup requires a valid password") ->
                "请输入有效的密码"
            lower.contains("user already registered") ||
                lower.contains("already registered") ||
                lower.contains("already been registered") ->
                "该邮箱已注册，请直接登录"
            lower.contains("invalid login credentials") ->
                "邮箱或密码错误，请重新输入"
            lower.contains("email not confirmed") ->
                "邮箱尚未验证，请先查看邮箱完成验证"
            lower.contains("unable to validate email") ||
                lower.contains("invalid format") ->
                "邮箱格式不正确"
            lower.contains("email_address_invalid") ->
                "邮箱格式不正确，或该邮箱域名暂不可用"
            lower.contains("rate limit") ||
                lower.contains("request rate limit") ||
                lower.contains("too many") ||
                lower.contains("over_email_send_rate_limit") ->
                "操作过于频繁，请等待几分钟后再试。若已注册过，请直接登录"
            else -> raw
        }
    }
}

private data class DeleteUserHttpResponse(
    val status: io.ktor.http.HttpStatusCode,
    val rawText: String
)
