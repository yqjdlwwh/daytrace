# Supabase Client Connection Design

**Goal:** Add local Supabase configuration to the Android app and initialize a safe client-side connection path for future task syncing.

## Chosen Approach

Store all environment values in a local `.env` file for developer convenience, but only inject `SUPABASE_URL` and `SUPABASE_PUBLISHABLE_KEY` into the Android client. Keep `SUPABASE_SECRET_KEY` and `SUPABASE_SERVICE_ROLE` local-only for future server/admin work and never expose them through `BuildConfig`.

## Scope

- Add `.env` and `.env.example`
- Ignore `.env` in git
- Read `.env` from Gradle
- Expose client-safe values via `BuildConfig`
- Add Android HTTP client and a lightweight REST connection path
- Add a small connection provider and visible connection status UI

## Safety Rule

`secret` and `service_role` are not used by the Android app. They remain stored locally only because the project owner requested unified local storage.

## Compatibility Note

The first connection step uses direct REST requests instead of `supabase-kt`. During verification, the current `supabase-kt` dependency chain pulled in `androidx.browser:1.9.0`, which requires `compileSdk 36` and a newer Android Gradle Plugin than this project currently uses.
