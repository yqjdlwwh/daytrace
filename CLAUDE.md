# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Personal schedule/task management Android app named **日迹 (DayTrace)**. It uses Kotlin, Jetpack Compose, and Supabase authentication/storage. Documentation is primarily in Chinese, with a Morandi color palette throughout the app.

## Commands

### Android (Kotlin + Jetpack Compose)

```bash
# Run all unit tests
./gradlew.bat :app:testDebugUnitTest

# Run a specific test class
./gradlew.bat :app:testDebugUnitTest --tests "com.schedule.app.domain.TaskListOrderingUseCaseTest"

# Run a specific test method
./gradlew.bat :app:testDebugUnitTest --tests "com.schedule.app.domain.TaskListOrderingUseCaseTest.completedTasksSinkToBottom"

# Build debug APK
./gradlew.bat :app:assembleDebug

# Build release APK
./gradlew.bat :app:assembleRelease
```

**Environment requirement**: Android build reads `.env` at the repo root for `SUPABASE_URL` and `SUPABASE_PUBLISHABLE_KEY`, which are embedded as `BuildConfig` fields. The build succeeds without the file, but the values will be empty strings.

## Architecture

**Clean Architecture** with three layers:

- **Domain** (`app/src/main/java/com/schedule/app/domain/`): Business logic and models
  - `model/` - Domain entities: Task, Category, RecurrenceRule, TaskOccurrence
  - `TaskListOrderingUseCase.kt` - Completed tasks sink to bottom
  - `CalendarMonthGrid.kt` - Calendar date calculations

- **Data** (`app/src/main/java/com/schedule/app/data/`): Repository pattern
  - Supabase client integration (requires `.env` with SUPABASE_URL and SUPABASE_PUBLISHABLE_KEY)
  - Remote DTOs for API communication

- **UI** (`app/src/main/java/com/schedule/app/ui/`): Jetpack Compose screens
  - `screens/` - TodoScreen, CalendarScreen, QuadrantScreen, StatsScreen, ProfileScreen, TaskEditorScreen, CategoryManagementScreen
  - `theme/` - Material3 theming with Morandi color palette

**Navigation** (`ui/ScheduleApp.kt`): Compose Navigation with a custom bottom bar. Top-level destinations are `todo`, `calendar`, `quadrant`, `stats`, and `profile`. Secondary screens (`task-editor`, `categories`) are pushed onto the back stack and hide the bottom bar.

**Mock Data** (`ui/screens/FrontendMockData.kt`): `FrontendMockStore` exposes tasks via `StateFlow<List<FrontendTask>>` for Compose reactivity. All screens consume it with `collectAsState()`. Local mock data is empty by default.

## Data Model

Core entities in [DATA_MODEL.md](docs/DATA_MODEL.md):
- **Category**: id, name, color, sort_order
- **Task**: title, description, category_id, dates, status, importance/urgency, recurrence
- **RecurrenceRule**: frequency, interval, weekdays, end conditions
- **TaskOccurrence**: individual recurring task instances
- **AppSetting**: user preferences

## Key Development Notes

1. **Component Rules**: UI semantics are documented in [component-rules.md](docs/frontend/component-rules.md).
2. **Supabase Integration**: Implemented in Android `data/` layer
3. **Tests**: `app/src/test/java/com/schedule/app/` covers domain logic, DTO mapping, UI state
4. **Mock Data**: Local sample data is empty by default.

## Documentation Order

1. [PRD.md](docs/PRD.md) - Product requirements
2. [FSD.md](docs/FSD.md) - Functional specifications (task CRUD, calendar views, quadrant, recurrence)
3. [IA.md](docs/IA.md) - Information architecture
4. [DATA_MODEL.md](docs/DATA_MODEL.md) - Data model
5. [component-rules.md](docs/frontend/component-rules.md) - Shared component semantics

## MVP Scope

**In scope**: Supabase authentication/storage, task CRUD, calendar views, quadrant, statistics, profile, and theme preferences.

**Out of scope**: Web client and multi-user collaboration.
