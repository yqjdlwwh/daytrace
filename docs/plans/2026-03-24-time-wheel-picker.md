# Task Editor Time Wheel Picker Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Replace the Android task editor time picker dialog with a bottom-sheet 12-hour wheel picker using `上午/下午 + 时 + 分`.

**Architecture:** Keep date selection on the existing date dialog, but move time selection into a Compose `ModalBottomSheet`. Use a small helper model for 12-hour conversion/formatting and embed native `NumberPicker` controls via `AndroidView` for stable vertical wheel interaction.

**Tech Stack:** Kotlin, Jetpack Compose Material 3, Android `NumberPicker`, JUnit

---

### Task 1: Add time conversion helpers and tests

**Files:**
- Create: `app/src/main/java/com/schedule/app/ui/screens/TaskEditorTimePicker.kt`
- Modify: `app/src/test/java/com/schedule/app/ui/screens/MorandiTaskColorsTest.kt`

**Step 1: Write failing tests**
- Add tests for:
  - `LocalTime.of(14, 44)` -> `下午 02:44`
  - `LocalTime.of(0, 5)` -> `上午 12:05`
  - `上午 12:05` -> `00:05`
  - `下午 02:44` -> `14:44`

**Step 2: Implement minimal helper**
- Add a small 12-hour selection model plus:
  - `LocalTime.toChineseTwelveHourSelection()`
  - `ChineseTwelveHourSelection.toLocalTime()`
  - `formatChineseTwelveHourTime(LocalTime?)`

**Step 3: Verify tests**
- Run the unit tests in Android Studio or Gradle.

### Task 2: Replace dialog time picker with bottom sheet wheel picker

**Files:**
- Modify: `app/src/main/java/com/schedule/app/ui/screens/TaskEditorScreen.kt`

**Step 1: Remove `TimePickerDialog` path**
- Replace the current `openTimePicker` behavior with bottom-sheet state.

**Step 2: Add sheet UI**
- Add a `ModalBottomSheet`
- Add confirm/cancel actions
- Add three wheel columns:
  - 上午/下午
  - 01-12
  - 00-59

**Step 3: Bind to task editor**
- Opening the sheet should initialize from existing time or default `上午 09:30`
- Confirm should update `editorState.taskTime`, clear `isAllDay`, and refresh the field text
- `全天任务` should still disable the time field

### Task 3: Clean up and verify

**Files:**
- Modify: `app/src/main/java/com/schedule/app/ui/screens/TaskEditorScreen.kt`

**Step 1: Remove dead dialog-only code**
- Delete now-unused imports and formatting branches tied only to the old dialog.

**Step 2: Smoke-check preview/build**
- Verify the task editor preview still renders.
- Verify the app compiles in Android Studio.
