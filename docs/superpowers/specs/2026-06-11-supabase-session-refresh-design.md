# Supabase Session Refresh

## Problem

Android keeps using the access token received at login. When it expires, Supabase returns
`401 PGRST303` with `JWT expired`, causing task reads, creates, and updates to fail.

## Design

- Execute task requests with the current access token.
- On `401 Unauthorized`, refresh the session with the stored refresh token.
- Save the rotated access and refresh tokens while preserving the current user identity.
- Retry the original request exactly once.
- Share one refresh mutex across repositories so simultaneous expired requests do not rotate
  the refresh token more than once.
- Clear the invalid local session when refreshing fails so the UI returns to signed-out state.

## Verification

- Unit tests cover refresh-trigger status handling and refreshed identity resolution.
- Run all Android unit tests and build the debug APK.
