package com.schedule.app.data

import com.schedule.app.data.auth.AuthResponse
import com.schedule.app.data.auth.AuthUser
import com.schedule.app.data.auth.resolveRefreshedSession
import io.ktor.http.HttpStatusCode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SupabaseSessionRefreshTest {

    @Test
    fun unauthorized_response_triggers_session_refresh() {
        assertTrue(shouldRefreshSession(HttpStatusCode.Unauthorized))
        assertFalse(shouldRefreshSession(HttpStatusCode.Forbidden))
        assertFalse(shouldRefreshSession(HttpStatusCode.BadRequest))
    }

    @Test
    fun refreshed_session_reuses_existing_identity_when_response_omits_it() {
        val session = resolveRefreshedSession(
            response = AuthResponse(
                accessToken = "new-access-token",
                refreshToken = "new-refresh-token"
            ),
            previousRefreshToken = "old-refresh-token",
            currentUserId = "user-1",
            currentEmail = "user@example.com"
        )

        assertEquals("new-access-token", session.accessToken)
        assertEquals("new-refresh-token", session.refreshToken)
        assertEquals("user-1", session.userId)
        assertEquals("user@example.com", session.email)
    }

    @Test
    fun refreshed_session_prefers_identity_returned_by_supabase() {
        val session = resolveRefreshedSession(
            response = AuthResponse(
                accessToken = "new-access-token",
                user = AuthUser(id = "user-2", email = "new@example.com")
            ),
            previousRefreshToken = "old-refresh-token",
            currentUserId = "user-1",
            currentEmail = "old@example.com"
        )

        assertEquals("old-refresh-token", session.refreshToken)
        assertEquals("user-2", session.userId)
        assertEquals("new@example.com", session.email)
    }
}
