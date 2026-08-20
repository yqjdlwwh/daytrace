package com.schedule.app.data

import com.schedule.app.data.auth.AuthIdentity
import com.schedule.app.data.auth.AuthResponse
import com.schedule.app.data.auth.AuthSubmitResult
import com.schedule.app.data.auth.AuthUserMetadataPayload
import com.schedule.app.data.auth.AuthUser
import com.schedule.app.data.auth.isEmailConfirmationRequiredMessage
import com.schedule.app.data.auth.interpretAuthResponse
import com.schedule.app.data.auth.shouldThrottleAuthSubmit
import com.schedule.app.data.auth.validateLoginInput
import com.schedule.app.data.auth.validateSignUpInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthFormStateTest {
    @Test
    fun login_validation_rejects_invalid_email_before_network_request() {
        assertEquals("请输入正确的邮箱地址", validateLoginInput("abc", "password123"))
    }

    @Test
    fun signup_validation_rejects_password_mismatch() {
        assertEquals(
            "两次输入的密码不一致",
            validateSignUpInput("user@example.com", "password123", "password321")
        )
    }

    @Test
    fun auth_response_with_tokens_is_signed_in_result() {
        val result = interpretAuthResponse(
            AuthResponse(
                accessToken = "access-token",
                refreshToken = "refresh-token",
                user = AuthUser(
                    id = "user-1",
                    email = "user@example.com",
                    userMetadata = AuthUserMetadataPayload(nickname = "Loyi")
                )
            ),
            fallbackMessage = "failed"
        )

        assertTrue(result is AuthSubmitResult.SignedIn)
        result as AuthSubmitResult.SignedIn
        assertEquals("user-1", result.userId)
        assertEquals("user@example.com", result.email)
        assertEquals("Loyi", result.nickname)
    }

    @Test
    fun signup_response_without_session_is_success_message() {
        val result = interpretAuthResponse(
            AuthResponse(
                user = AuthUser(
                    id = "user-1",
                    email = "user@example.com",
                    identities = listOf(AuthIdentity(id = "identity-1"))
                )
            ),
            fallbackMessage = "failed"
        )

        assertTrue(result is AuthSubmitResult.Message)
        result as AuthSubmitResult.Message
        assertTrue(result.isSuccess)
        assertTrue(result.text.contains("验证邮件"))
    }

    @Test
    fun signup_response_without_identity_guides_existing_user_to_login() {
        val result = interpretAuthResponse(
            AuthResponse(user = AuthUser(id = "user-1", email = "user@example.com")),
            fallbackMessage = "failed"
        )

        assertTrue(result is AuthSubmitResult.Message)
        result as AuthSubmitResult.Message
        assertTrue(result.isSuccess)
        assertTrue(result.text.contains("直接登录"))
    }

    @Test
    fun top_level_signup_user_response_is_treated_as_success_message() {
        val result = interpretAuthResponse(
            AuthResponse(
                id = "user-1",
                email = "user@example.com",
                identities = listOf(AuthIdentity(id = "identity-1"))
            ),
            fallbackMessage = "注册失败，请稍后再试"
        )

        assertTrue(result is AuthSubmitResult.Message)
        result as AuthSubmitResult.Message
        assertTrue(result.isSuccess)
        assertTrue(result.text.contains("验证邮件"))
    }

    @Test
    fun email_confirmation_error_message_is_detected_for_signup_fallback() {
        assertTrue(isEmailConfirmationRequiredMessage("Email not confirmed"))
        assertTrue(isEmailConfirmationRequiredMessage("邮箱尚未验证，请先查看邮箱完成验证"))
        assertFalse(isEmailConfirmationRequiredMessage("密码至少需要 6 位"))
    }

    @Test
    fun throttle_blocks_repeated_submit_inside_short_window() {
        assertTrue(shouldThrottleAuthSubmit(lastSubmitAtMillis = 1_000L, nowMillis = 2_000L))
        assertFalse(shouldThrottleAuthSubmit(lastSubmitAtMillis = 1_000L, nowMillis = 4_000L))
    }
}
