# Schedule App Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Build the first-phase local-first schedule management app with task lists, calendar views, recurrence, and quadrant management while preserving a data model that can later support Android and Web interoperability.

**Architecture:** Start with a local-first domain model that separates categories, tasks, recurrence rules, and occurrences. Implement the product vertically by core flows first: task CRUD, completion state, ordering, calendar views, and quadrant logic. Keep UI behavior thin and centralize status, recurrence, and sorting rules in shared domain/services code.

**Tech Stack:** Android app stack to be finalized during implementation; recommended baseline is Kotlin, Jetpack Compose, Room, ViewModel, and unit/UI tests.

---

### Task 1: Initialize project structure and document architectural decisions

**Files:**
- Create: `README.md`
- Create: `docs/architecture/adr-001-local-first.md`
- Create: `app/` or equivalent platform root

**Step 1: Write the failing test**

Write a placeholder architecture validation test or checklist that asserts the app has modules for domain, data, and presentation.

**Step 2: Run test to verify it fails**

Run the project test command for the placeholder test.
Expected: fail because the modules or files do not exist yet.

**Step 3: Write minimal implementation**

Create the initial project/module structure and record the local-first decision in an ADR.

**Step 4: Run test to verify it passes**

Run the same test or validation command.
Expected: pass.

**Step 5: Commit**

```bash
git add README.md docs/architecture/adr-001-local-first.md app
git commit -m "chore: initialize local-first schedule app structure"
```

### Task 2: Implement category model and storage

**Files:**
- Create: `src/domain/category/*`
- Create: `src/data/category/*`
- Create: `tests/category/*`

**Step 1: Write the failing test**

Add tests for creating, listing, editing, and deleting categories.

**Step 2: Run test to verify it fails**

Run the category test suite.
Expected: fail because no category model or repository exists.

**Step 3: Write minimal implementation**

Implement the category entity, repository interface, local storage schema, and basic use cases.

**Step 4: Run test to verify it passes**

Run the category test suite.
Expected: pass.

**Step 5: Commit**

```bash
git add src/domain/category src/data/category tests/category
git commit -m "feat: add category management domain and storage"
```

### Task 3: Implement task CRUD with completion state and ordering

**Files:**
- Create: `src/domain/task/*`
- Create: `src/data/task/*`
- Create: `tests/task/*`

**Step 1: Write the failing test**

Add tests for:
- creating a task
- marking a task completed
- restoring a completed task
- ordering active tasks above completed tasks
- persisting manual sort order within each status group

**Step 2: Run test to verify it fails**

Run the task domain tests.
Expected: fail because task logic does not exist yet.

**Step 3: Write minimal implementation**

Implement task entity, repository, completion logic, and grouped ordering rules.

**Step 4: Run test to verify it passes**

Run the task domain tests.
Expected: pass.

**Step 5: Commit**

```bash
git add src/domain/task src/data/task tests/task
git commit -m "feat: add task CRUD completion and ordering rules"
```

### Task 4: Implement recurrence model and occurrence generation

**Files:**
- Create: `src/domain/recurrence/*`
- Create: `src/data/recurrence/*`
- Create: `tests/recurrence/*`

**Step 1: Write the failing test**

Add tests for:
- daily recurrence
- weekly recurrence on selected weekdays
- monthly recurrence
- instance-specific completion state

**Step 2: Run test to verify it fails**

Run the recurrence test suite.
Expected: fail because recurrence generation is missing.

**Step 3: Write minimal implementation**

Implement recurrence rules, occurrence generation, and occurrence-level overrides.

**Step 4: Run test to verify it passes**

Run the recurrence test suite.
Expected: pass.

**Step 5: Commit**

```bash
git add src/domain/recurrence src/data/recurrence tests/recurrence
git commit -m "feat: add recurrence rules and occurrence generation"
```

### Task 5: Build task list UI

**Files:**
- Create: `src/presentation/todo/*`
- Create: `tests/ui/todo/*`

**Step 1: Write the failing test**

Add UI tests for:
- rendering active and completed task sections
- showing strikethrough on completed tasks
- drag-and-drop ordering interaction

**Step 2: Run test to verify it fails**

Run the task list UI tests.
Expected: fail because the screen is not implemented.

**Step 3: Write minimal implementation**

Implement the todo screen, task item component, completion toggle, and drag reorder behavior.

**Step 4: Run test to verify it passes**

Run the task list UI tests.
Expected: pass.

**Step 5: Commit**

```bash
git add src/presentation/todo tests/ui/todo
git commit -m "feat: add todo list screen and reorder interaction"
```

### Task 6: Build calendar views

**Files:**
- Create: `src/presentation/calendar/*`
- Create: `tests/ui/calendar/*`

**Step 1: Write the failing test**

Add UI tests for:
- switching between day, week, and month views
- displaying per-task colors
- opening task detail from calendar entries

**Step 2: Run test to verify it fails**

Run the calendar UI tests.
Expected: fail because calendar views are not implemented.

**Step 3: Write minimal implementation**

Implement day, week, and month calendar screens with color rendering rules.

**Step 4: Run test to verify it passes**

Run the calendar UI tests.
Expected: pass.

**Step 5: Commit**

```bash
git add src/presentation/calendar tests/ui/calendar
git commit -m "feat: add day week and month calendar views"
```

### Task 7: Build quadrant page

**Files:**
- Create: `src/presentation/quadrant/*`
- Create: `tests/ui/quadrant/*`

**Step 1: Write the failing test**

Add UI and domain tests for:
- mapping importance and urgency to a quadrant
- rendering four panels
- sorting tasks within a quadrant

**Step 2: Run test to verify it fails**

Run the quadrant test suite.
Expected: fail because quadrant logic and screen are missing.

**Step 3: Write minimal implementation**

Implement quadrant mapping, quadrant screen, and within-quadrant reorder behavior.

**Step 4: Run test to verify it passes**

Run the quadrant test suite.
Expected: pass.

**Step 5: Commit**

```bash
git add src/presentation/quadrant tests/ui/quadrant
git commit -m "feat: add quadrant management page"
```

### Task 8: Add settings and local export/import hooks

**Files:**
- Create: `src/presentation/settings/*`
- Create: `tests/settings/*`

**Step 1: Write the failing test**

Add tests for:
- storing week start day
- default category preference
- export action availability

**Step 2: Run test to verify it fails**

Run the settings tests.
Expected: fail because settings storage is missing.

**Step 3: Write minimal implementation**

Implement local settings storage and placeholder export/import hooks.

**Step 4: Run test to verify it passes**

Run the settings tests.
Expected: pass.

**Step 5: Commit**

```bash
git add src/presentation/settings tests/settings
git commit -m "feat: add settings and local data hooks"
```

### Task 9: Verification and release preparation

**Files:**
- Modify: `README.md`
- Modify: `docs/*`

**Step 1: Write the failing test**

Create a release checklist covering core flows, regression tests, and manual smoke cases.

**Step 2: Run test to verify it fails**

Execute the full test suite and the manual checklist.
Expected: identify any remaining failures or UX inconsistencies.

**Step 3: Write minimal implementation**

Fix the final blockers, update README and release notes, and align docs with the shipped MVP.

**Step 4: Run test to verify it passes**

Run the full test suite.
Expected: pass.

**Step 5: Commit**

```bash
git add README.md docs
git commit -m "chore: finalize MVP docs and verification"
```
