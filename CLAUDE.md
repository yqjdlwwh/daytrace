# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Personal schedule/task management app named **日迹 (DayTrace)** targeting Android and Web. Local-first MVP, Supabase Cloud integration reserved for future phases. Documentation is primarily in Chinese. Morandi color palette applied across both platforms.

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

### Web (Vanilla JS/CSS + Vite)

The web prototype is **not React** — it is vanilla JavaScript and CSS served by Vite as a multi-page static site. `vite.config.ts` configures 10 HTML entry points. There is no `web/src/` directory.

```bash
cd web

# Install dependencies
npm install

# Start development server (port 4173)
npm run dev

# Build for production
npm run build
```

After building, open `dist/index.html` via a local server (e.g. `npx serve dist`) to view the pages. Directly opening the file in a browser will fail due to module script CORS restrictions.

## Architecture

### Android (`app/`)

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

### Web (`web/`)

Static prototype using vanilla JavaScript and CSS (not React). `vite.config.ts` configures a multi-page app with 10 HTML entry points: `index`, `todo`, `calendar`, `week`, `month`, `quadrant`, `stats`, `profile`, `editor`, `categories`. All pages share `prototype.js` and `prototype.css`.

## Data Model

Core entities in [DATA_MODEL.md](docs/DATA_MODEL.md):
- **Category**: id, name, color, sort_order
- **Task**: title, description, category_id, dates, status, importance/urgency, recurrence
- **RecurrenceRule**: frequency, interval, weekdays, end conditions
- **TaskOccurrence**: individual recurring task instances
- **AppSetting**: user preferences

## Key Development Notes

1. **Component Rules**: Both platforms share semantic rules in [component-rules.md](docs/frontend/component-rules.md) - Task Card, Category Tag, Calendar Cell, Quadrant Panel, etc.
2. **Supabase Integration**: Implemented in Android `data/` layer
3. **Tests**: `app/src/test/java/com/schedule/app/` covers domain logic, DTO mapping, UI state
4. **Mock Data**: Local sample data has been removed from both Android and Web; pages display empty states by default
5. **README note**: `README.md` incorrectly references `web/src/App.tsx` and "Vite + React" — the web prototype has no `src/` directory and does not use React.

## Documentation Order

1. [PRD.md](docs/PRD.md) - Product requirements
2. [FSD.md](docs/FSD.md) - Functional specifications (task CRUD, calendar views, quadrant, recurrence)
3. [IA.md](docs/IA.md) - Information architecture
4. [DATA_MODEL.md](docs/DATA_MODEL.md) - Data model
5. [component-rules.md](docs/frontend/component-rules.md) - Shared component semantics

## MVP Scope

**In scope**: Local storage, task CRUD with categories/colors, calendar views (day/week/month), quadrant (Eisenhower matrix), drag-to-reorder within lists.

**Out of scope**: Login, cloud sync, multi-user collaboration.
