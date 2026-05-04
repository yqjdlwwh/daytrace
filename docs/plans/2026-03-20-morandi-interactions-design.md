# Morandi UI And Interactions Design

**Date:** 2026-03-20

**Scope:** Android + Web static frontend shell

**Goal:** Upgrade the current cute sticker UI into a softer Morandi visual system, add priority-aware task color selection, and make quadrant tags draggable for richer interaction.

---

## Background

The current project already has:

- Android and Web static high-fidelity pages
- shared task/category mock structures
- a soft cute visual language
- calendar click-to-create behavior started on both ends

However, three product-level gaps remain:

1. The current palette is still closer to sweet pastel than a more durable Morandi system.
2. Task color is not yet a first-class interaction tied to priority semantics.
3. The quadrant view is visually stronger than before, but interaction is still passive.

This iteration keeps the project frontend-first and avoids coupling the new interactions to real Supabase writes.

---

## Design Direction

The visual direction shifts from "soft candy sticker" to "Morandi planner":

- lower saturation
- warmer neutrals
- muted rose / fog blue / sage / clay accents
- softer contrast with stronger hierarchy through spacing and shape

The product should still feel cute, but less sugary and more calm, mature, and long-lived.

---

## Color System

### App-wide Morandi palette

- background: warm rice white
- surface: dusty blush white
- primary: muted rose
- secondary: fog blue gray
- success/completed: sage green
- warning/urgent: clay orange
- high-priority emphasis: plum gray red

### Task priority palette

Default recommendation rules:

- low priority: muted sage
- normal: fog blue
- important: dusty rose
- urgent: clay orange
- important and urgent: plum gray red

The chosen task color continues to flow into:

- todo card accent
- calendar date markers
- quadrant tags
- task editor palette selection

---

## Task Color Interaction

Task color now has two modes:

1. Recommended mode
   - derived automatically from important/urgent flags
2. Manual override mode
   - user taps a color chip and keeps that color even if priority changes later

Behavior rules:

- if the user has never manually selected a color, toggling important/urgent updates the recommended color
- if the user manually selects a color, that manual color wins
- the editor UI should make this understandable with a small hint such as "recommended" vs "manual"

For this static-first stage, the logic is local UI state. Later it can map directly to `display_color`.

---

## Calendar Interaction

The calendar keeps the existing direct-create behavior:

- tapping a date opens task editor
- selected date is prefilled into the form

No extra confirmation layer is added. This keeps the interaction fast and consistent across Android and Web.

---

## Quadrant Interaction

The quadrant page becomes an interactive canvas instead of a static board.

### Axis semantics

- X axis: urgency, left low -> right high
- Y axis: importance, bottom low -> top high

### Drag behavior

- task tags can be dragged on the board
- on drag end, the task updates its local quadrant state
- importance and urgency derive from the final drop zone
- if the task is still in recommended color mode, its color updates automatically
- if the task is in manual color mode, keep the user-selected color

### Scope boundary

This iteration is frontend-only:

- Web: real pointer drag interaction
- Android: drag gesture driven local state update
- no Supabase write yet

---

## Platform Implementation Notes

### Android

- update theme tokens in `app/src/main/java/com/schedule/app/ui/theme/Theme.kt`
- update task editor logic and palette UI in `app/src/main/java/com/schedule/app/ui/screens/TaskEditorScreen.kt`
- update shared card/calendar/quadrant rendering in `app/src/main/java/com/schedule/app/ui/screens/CommonScreens.kt`
- keep bottom navigation shape language aligned in `app/src/main/java/com/schedule/app/ui/ScheduleApp.kt`

### Web

- update global Morandi tokens and component styles in `web/src/styles.css`
- update local page state, task color logic, and drag behavior in `web/src/App.tsx`

---

## Error Handling And Fallbacks

- if no valid cloud `https` config is available, Android task/category pages stay in mock mode
- drag interaction remains local and should never block rendering
- if drag state becomes invalid, snap tag back into the nearest quadrant
- color should never be the only indicator of priority; text labels still remain visible

---

## Testing Strategy

### Android

- verify task editor still opens with prefilled date
- verify color selection follows recommendation until user override
- verify quadrant drag updates local label placement and quadrant state
- verify mock mode still prevents localhost networking errors

### Web

- run `npm run build`
- verify drag interaction does not break layout
- verify color chips and rendered task accents stay consistent

---

## Recommended Delivery Order

1. Introduce Morandi theme tokens on both platforms
2. Add task color recommendation + manual override in editor
3. Propagate chosen color to todo/calendar/quadrant rendering
4. Add draggable quadrant tags
5. Clean up remaining text/style inconsistencies in editor and category pages
