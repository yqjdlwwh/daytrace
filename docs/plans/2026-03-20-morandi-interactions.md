# Morandi UI And Interactions Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Upgrade the Android and Web static frontend shell with a Morandi color system, task color recommendation/override, and draggable quadrant tags.

**Architecture:** Keep the project frontend-first and local-state-driven. Use shared mock task semantics, add local color mode state in task editor and quadrant views, and only propagate visual and interaction changes through existing static screens without introducing real backend writes.

**Tech Stack:** Android Jetpack Compose Material 3, Kotlin, Navigation Compose, Web React + TypeScript + Vite + CSS

---

### Task 1: Introduce Morandi Theme Tokens

**Files:**
- Modify: `app/src/main/java/com/schedule/app/ui/theme/Theme.kt`
- Modify: `web/src/styles.css`

**Step 1: Update Android color scheme**

- Replace the current cute palette with muted Morandi tones for `primary`, `secondary`, `background`, `surface`, `onSurface`, and `onSurfaceVariant`.

**Step 2: Update Web CSS variables**

- Replace the current pastel variables with muted Morandi values.
- Keep semantic token naming instead of hardcoding colors in components.

**Step 3: Verify visual hierarchy**

- Ensure text contrast remains readable and surfaces still separate clearly from the background.

**Step 4: Verification**

- Run: `npm run build`
- Expected: PASS

### Task 2: Add Task Color Recommendation And Manual Override

**Files:**
- Modify: `app/src/main/java/com/schedule/app/ui/screens/TaskEditorScreen.kt`
- Modify: `web/src/App.tsx`

**Step 1: Add local color recommendation model**

- Define a local mapping from importance/urgency to Morandi task colors.
- Add a boolean or mode marker for "manual override" vs "recommended".

**Step 2: Update editor UI**

- Show a Morandi color palette row.
- Show which color is recommended.
- Keep manual selection sticky once the user taps a color.

**Step 3: Keep date-prefill logic intact**

- Do not regress current calendar-to-editor date prefill behavior.

**Step 4: Verification**

- Web: `npm run build`
- Android: open task editor in Android Studio Preview / emulator and verify color chips render and state changes visually.

### Task 3: Propagate Task Colors Through Static Pages

**Files:**
- Modify: `app/src/main/java/com/schedule/app/ui/screens/CommonScreens.kt`
- Modify: `app/src/main/java/com/schedule/app/ui/screens/FrontendMockData.kt`
- Modify: `web/src/App.tsx`

**Step 1: Normalize mock task colors**

- Align task mock colors to the Morandi recommendation set.

**Step 2: Apply color to all task surfaces**

- Todo card accent
- Calendar date markers
- Quadrant labels

**Step 3: Keep labels readable**

- Do not rely on color alone for urgency/importance.

**Step 4: Verification**

- Web: `npm run build`
- Android: visually inspect todo/calendar/quadrant previews.

### Task 4: Add Draggable Quadrant Tags On Web

**Files:**
- Modify: `web/src/App.tsx`
- Modify: `web/src/styles.css`

**Step 1: Add local drag state**

- Track dragged task id and its board position.

**Step 2: Implement pointer drag**

- Allow tags to be dragged within the quadrant board.
- Clamp movement to the board bounds.

**Step 3: Derive quadrant from drop position**

- Update local importance/urgency flags from the final quadrant.
- Recompute color if the task is still in recommended mode.

**Step 4: Verification**

- Run: `npm run build`
- Expected: PASS

### Task 5: Add Draggable Quadrant Tags On Android

**Files:**
- Modify: `app/src/main/java/com/schedule/app/ui/screens/CommonScreens.kt`

**Step 1: Add local draggable point state**

- Convert current static quadrant positions to mutable state for the screen session.

**Step 2: Add drag gesture handling**

- Support dragging each tag and updating its displayed position.

**Step 3: Update local quadrant classification on drop**

- Map final position back to quadrant semantics.

**Step 4: Verification**

- Verify interaction on emulator or device.
- Verify Compose preview still renders without crash.

### Task 6: Clean Up Editor And Category Page Inconsistencies

**Files:**
- Modify: `app/src/main/java/com/schedule/app/ui/screens/TaskEditorScreen.kt`
- Modify: `app/src/main/java/com/schedule/app/ui/screens/CategoryManagementScreen.kt`

**Step 1: Remove remaining broken sample text**

- Replace any garbled preview/mock strings with clean Chinese copy.

**Step 2: Keep mock fallback behavior**

- Ensure pages stay usable without cloud `https` config.

**Step 3: Verification**

- Android Studio: rebuild and reopen task/category pages.

### Task 7: Final Verification

**Files:**
- No new files

**Step 1: Web verification**

- Run: `npm run build`
- Expected: PASS

**Step 2: Android verification**

- In Android Studio:
  - `Build > Clean Project`
  - `Build > Rebuild Project`
  - Run app
- Verify:
  - no localhost cleartext error on editor/category pages
  - Morandi palette is visible
  - task editor color chips work
  - quadrant tags can be dragged

**Step 3: Commit**

```bash
git add app/src/main/java/com/schedule/app/ui/theme/Theme.kt app/src/main/java/com/schedule/app/ui/screens/TaskEditorScreen.kt app/src/main/java/com/schedule/app/ui/screens/CommonScreens.kt app/src/main/java/com/schedule/app/ui/ScheduleApp.kt app/src/main/java/com/schedule/app/ui/screens/CategoryManagementScreen.kt app/src/main/java/com/schedule/app/ui/screens/FrontendMockData.kt app/src/main/java/com/schedule/app/data/SupabaseProvider.kt web/src/App.tsx web/src/styles.css docs/plans/2026-03-20-morandi-interactions-design.md docs/plans/2026-03-20-morandi-interactions.md
git commit -m "feat: add morandi palette and interactive quadrant prototype"
```
