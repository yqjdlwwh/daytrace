# Theme Mode Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Add an in-app theme mode switcher for the Android Compose app with `system`, `light`, and `dark` modes.

**Architecture:** Introduce a small theme mode model in the UI theme layer, hoist the selected mode to `ScheduleApp`, and let `ScheduleTheme` compute the effective dark/light palette from that mode. Expose the selector from the profile screen so the whole app re-composes from a single source of truth.

**Tech Stack:** Kotlin, Jetpack Compose, Material 3, Android unit tests, Gradle

---

### Task 1: Add failing tests for theme mode behavior

**Files:**
- Create: `app/src/test/java/com/schedule/app/ui/theme/ThemeModeTest.kt`
- Modify: `app/build.gradle.kts` only if test dependencies are missing

**Step 1: Write the failing test**

```kotlin
class ThemeModeTest {
    @Test
    fun `parses system mode string`() {
        assertEquals(ThemeMode.System, ThemeMode.fromStorageValue("system"))
    }

    @Test
    fun `falls back to system for unknown value`() {
        assertEquals(ThemeMode.System, ThemeMode.fromStorageValue("unknown"))
    }

    @Test
    fun `forces dark when dark mode selected`() {
        assertTrue(ThemeMode.Dark.resolveIsDark(systemIsDark = false))
    }
}
```

**Step 2: Run test to verify it fails**

Run: `.\gradlew.bat :app:testDebugUnitTest --tests "com.schedule.app.ui.theme.ThemeModeTest"`

Expected: FAIL because `ThemeMode` does not exist yet.

**Step 3: Write minimal implementation**

Add a `ThemeMode` model with storage parsing and dark-mode resolution helpers.

**Step 4: Run test to verify it passes**

Run: `.\gradlew.bat :app:testDebugUnitTest --tests "com.schedule.app.ui.theme.ThemeModeTest"`

Expected: PASS

### Task 2: Wire theme mode into the app theme

**Files:**
- Modify: `app/src/main/java/com/schedule/app/ui/theme/Theme.kt`
- Modify: `app/src/main/java/com/schedule/app/MainActivity.kt`

**Step 1: Write the failing test**

Extend `ThemeModeTest` to cover light and system resolution.

**Step 2: Run test to verify it fails**

Run: `.\gradlew.bat :app:testDebugUnitTest --tests "com.schedule.app.ui.theme.ThemeModeTest"`

Expected: FAIL for the new assertions.

**Step 3: Write minimal implementation**

Update `ScheduleTheme` to accept a `ThemeMode` parameter and choose the correct `colorScheme`.

**Step 4: Run test to verify it passes**

Run: `.\gradlew.bat :app:testDebugUnitTest --tests "com.schedule.app.ui.theme.ThemeModeTest"`

Expected: PASS

### Task 3: Add app-level state and profile screen controls

**Files:**
- Modify: `app/src/main/java/com/schedule/app/ui/ScheduleApp.kt`
- Modify: `app/src/main/java/com/schedule/app/ui/screens/CommonScreens.kt`
- Modify: `app/src/main/res/values/strings.xml`

**Step 1: Write the failing test**

Add assertions for labels and selection helpers in a new focused UI-state test if needed.

**Step 2: Run test to verify it fails**

Run: `.\gradlew.bat :app:testDebugUnitTest`

Expected: FAIL because the new helper or state contract does not exist yet.

**Step 3: Write minimal implementation**

Hoist `ThemeMode` state into `ScheduleApp`, pass it into `ProfileScreen`, and build a small selectable card group for the three theme options.

**Step 4: Run test to verify it passes**

Run: `.\gradlew.bat :app:testDebugUnitTest`

Expected: PASS

### Task 4: Polish hard-coded colors for dark mode

**Files:**
- Modify: `app/src/main/java/com/schedule/app/ui/ScheduleApp.kt`
- Modify: `app/src/main/java/com/schedule/app/ui/screens/CommonScreens.kt`

**Step 1: Write the failing test**

Add a targeted assertion only if helper logic is extracted. Otherwise use compile/test verification after UI polish.

**Step 2: Run test to verify it fails**

Run: `.\gradlew.bat :app:testDebugUnitTest`

Expected: If helper test exists, FAIL; otherwise skip to implementation and verify with full test run.

**Step 3: Write minimal implementation**

Replace obviously light-only hard-coded containers with theme-aware colors or simple dark/light branches.

**Step 4: Run test to verify it passes**

Run: `.\gradlew.bat :app:testDebugUnitTest`

Expected: PASS

### Task 5: Final verification

**Files:**
- Review only

**Step 1: Run the focused test suite**

Run: `.\gradlew.bat :app:testDebugUnitTest --tests "com.schedule.app.ui.theme.ThemeModeTest"`

Expected: PASS

**Step 2: Run the full Android unit test suite**

Run: `.\gradlew.bat :app:testDebugUnitTest`

Expected: PASS

**Step 3: Summarize follow-up**

Document that `theme_mode` can later be persisted through the existing settings repository.
