# Supabase Client Connection Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Wire the Android app to Supabase with local environment storage and client-safe runtime configuration.

**Architecture:** Gradle reads a root `.env` file and exposes only client-safe values through `BuildConfig`. The Android app uses a lightweight REST connection check so the current UI can confirm the configuration was loaded successfully without forcing a project-wide SDK upgrade.

**Tech Stack:** Android Gradle Plugin, Ktor Android, Jetpack Compose

---

### Task 1: Add local environment storage

**Files:**
- Create: `.env`
- Create: `.env.example`
- Modify: `.gitignore`

**Step 1:** Add `.env` to git ignore.

**Step 2:** Create `.env` with Supabase URL, publishable key, secret key, and service role.

**Step 3:** Create `.env.example` with placeholders for future setup.

### Task 2: Inject safe config into Android build

**Files:**
- Modify: `build.gradle.kts`
- Modify: `app/build.gradle.kts`
- Modify: `app/src/main/AndroidManifest.xml`

**Step 1:** Load `.env` inside `app/build.gradle.kts`.

**Step 2:** Inject only `SUPABASE_URL` and `SUPABASE_PUBLISHABLE_KEY` via `buildConfigField`.

**Step 3:** Add Ktor Android dependency.

**Step 4:** Add internet permission.

### Task 3: Add runtime client connection

**Files:**
- Create: `app/src/main/java/com/schedule/app/data/SupabaseProvider.kt`
- Create: `app/src/main/java/com/schedule/app/data/SupabaseConnectionChecker.kt`

**Step 1:** Add a singleton config holder based on `BuildConfig`.

**Step 2:** Add a lightweight connection check against `/rest/v1/` using the publishable key.

**Step 3:** Return a small status object for UI consumption.

### Task 4: Expose connection state in Chinese UI

**Files:**
- Modify: `app/src/main/res/values/strings.xml`
- Modify: `app/src/main/java/com/schedule/app/ui/screens/CommonScreens.kt`

**Step 1:** Repair the current Chinese string resources.

**Step 2:** Add a connection card to the “我的”页面.

**Step 3:** Show connection status, URL, masked key tail, and any returned error message.

### Task 5: Verify

**Files:**
- No code changes

**Step 1:** Run Gradle unit tests.

**Step 2:** Run a debug build to confirm dependency resolution and `BuildConfig` generation.
