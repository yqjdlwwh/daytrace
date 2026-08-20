# Task Editor Simplification and Upcoming Tasks

## Scope

- Keep title, description, date, time, task color, and the save action in the task editor.
- Remove category, all-day, important, urgent, and recommended-color status controls.
- Show the next three future tasks on the todo screen with title, date, time, and completion state.

## Behavior

- New tasks use no category, are timed tasks, and default to importance/urgency level `0`.
- Choosing a task color changes only the display color.
- Existing future tasks are sorted by date, all-day/timed position, time, then title.
- Completed future tasks remain visible in the future section.
- When more than three future tasks exist, the screen shows the remaining count and directs users to the calendar.

## Verification

- Unit tests cover chronological ordering, three-item limiting, and completed future-task visibility.
- Run Android unit tests and build the debug APK.
