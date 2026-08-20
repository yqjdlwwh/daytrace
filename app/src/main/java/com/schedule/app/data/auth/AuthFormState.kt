package com.schedule.app.data.auth

private val emailPattern = Regex("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$", RegexOption.IGNORE_CASE)

sealed interface AuthSubmitResult {
    data class SignedIn(
        val accessToken: String,
        val refreshToken: String,
        val userId: String,
        val email: String,
        val nickname: String? = null
    ) : AuthSubmitResult

    data class Message(val text: String, val isSuccess: Boolean = false) : AuthSubmitResult
}

fun validateLoginInput(email: String, password: String): String? =
    when {
        email.trim().isBlank() -> "请输入邮箱"
        !emailPattern.matches(email.trim()) -> "请输入正确的邮箱地址"
        password.isBlank() -> "请输入密码"
        else -> null
    }

fun validateSignUpInput(email: String, password: String, confirmPassword: String): String? =
    when {
        email.trim().isBlank() -> "请输入邮箱"
        !emailPattern.matches(email.trim()) -> "请输入正确的邮箱地址"
        password.isBlank() -> "请输入密码"
        password.length < 6 -> "密码至少需要 6 位字符"
        password != confirmPassword -> "两次输入的密码不一致"
        else -> null
    }

fun interpretAuthResponse(
    response: AuthResponse,
    fallbackMessage: String
): AuthSubmitResult {
    response.error?.displayMessage?.takeIf { it.isNotBlank() }?.let {
        return AuthSubmitResult.Message(it)
    }

    val resolvedUser = response.user ?: response.id?.let {
        AuthUser(
            id = it,
            email = response.email.orEmpty(),
            userMetadata = response.userMetadata,
            identities = response.identities
        )
    }

    if (response.accessToken != null && response.refreshToken != null && resolvedUser != null) {
        return AuthSubmitResult.SignedIn(
            accessToken = response.accessToken,
            refreshToken = response.refreshToken,
            userId = resolvedUser.id,
            email = resolvedUser.email,
            nickname = resolvedUser.resolvedNickname()
        )
    }

    if (resolvedUser != null) {
        val email = resolvedUser.email.takeIf { it.isNotBlank() } ?: "你的邮箱"
        if (resolvedUser.identities.isEmpty()) {
            return AuthSubmitResult.Message(
                text = "$email 可能已注册或正在等待邮箱验证。请先检查邮箱；如果已有账号，请直接登录。",
                isSuccess = true
            )
        }
        return AuthSubmitResult.Message(
            text = "注册已提交，请查看 $email 的验证邮件。验证完成后再返回登录。",
            isSuccess = true
        )
    }

    return AuthSubmitResult.Message(fallbackMessage)
}

fun isEmailConfirmationRequiredMessage(message: String?): Boolean {
    val normalized = message.orEmpty().trim().lowercase()
    if (normalized.isBlank()) return false
    return normalized.contains("email not confirmed")
        || normalized.contains("confirm email")
        || normalized.contains("邮箱尚未验证")
        || normalized.contains("查看邮箱完成验证")
}

fun shouldThrottleAuthSubmit(lastSubmitAtMillis: Long, nowMillis: Long): Boolean =
    lastSubmitAtMillis > 0 && nowMillis - lastSubmitAtMillis < 2500L
