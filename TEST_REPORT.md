# Test Report — Dayline Android Application

**Date:** 2026-12-18
**Environment:** macOS (Apple Silicon `arm64`), OpenJDK 17, Android SDK 35, Pixel 6 API 35 Emulator (`dayline_pixel_api35`)

## Executed Gradle Verification Tasks

| Task | Result | Details |
|---|---|---|
| `gradle assembleDebug` | **PASSED** | Generated `app/build/outputs/apk/debug/app-debug.apk` with zero Kotlin warnings or errors. |
| `gradle testDebugUnitTest` | **PASSED** | 7 / 7 unit tests in `DaylineRepositoryTest` passed. |
| `gradle lintDebug` | **PASSED** | Static analysis completed cleanly; report at `app/build/reports/lint-results-debug.html`. |
| `gradle connectedDebugAndroidTest` | **PASSED** | 1 / 1 Compose UI instrumentation test in `DaylineUiTest` passed on `dayline_pixel_api35(AVD) - 15`. |

## Unit Test Coverage (`DaylineRepositoryTest`)

1. `createEditCompleteUndoAndDeleteTask_persistsAcrossRestart`: Verified task creation, reminder scheduling, editing, completion, reminder cancellation, undo completion, persistence across fresh repository reload (app restart), deletion, and undo deletion.
2. `subtasksLifecycle_addToggleUpdateReorderDelete`: Verified subtask creation, completion toggle, title editing, reordering, and deletion.
3. `listDeletion_keepTasksVsDeleteTasks`: Verified both list-deletion strategies (`Keep tasks` unassigns `listId`, `Delete tasks` removes associated tasks).
4. `recurringTask_spawnsNextOccurrenceWithoutDuplicates`: Verified `WEEKDAYS` recurrence skips Saturday/Sunday (`2026-12-18` → `2026-12-21`), spawns next occurrence without duplicates, and cleans up spawned task on Undo.
5. `customRecurrence_calculatesDaysOfWeekAndEndDate`: Verified custom interval (`Every 2 weeks` on `M/W/F`) and end-date cutoff.
6. `backupExportImportAndMalformedJsonHandling`: Verified JSON backup export, schema validation, duplicate detection, malformed JSON rejection without data loss, and `REPLACE` import restoring tasks and settings.
7. `corruptedPrimaryFile_preservesCorruptedCopyAndRecoversFromBackup`: Verified corrupted `dayline_state.json` is preserved as `dayline_state.corrupted.<ts>.json` (never silently deleted) and data recovers cleanly from `dayline_state.backup.json`.

## Compose UI Instrumentation Test (`DaylineUiTest`)

- Verified initial empty state (`Room to breathe.`, `+  Add a task`).
- Verified navigating to Create Task (`New task.`), typing `"Review homepage"` via accessibility-tagged input, and saving.
- Verified real-time Home progress update (`Make today count.`, `0 of 1`, `"Review homepage"`).
- Verified navigation across all 4 bottom navigation tabs (`Tasks`, `Lists`, `Calendar`, `Today`) and Settings (`Your space.`).

## Runtime & Offline Verification on Android 15 Emulator

- **Force-Stop & Reopen Persistence**: Created `"Review homepage"`, enabled airplane mode (`adb shell cmd connectivity airplane-mode enable`), force-stopped `com.dayline.app`, relaunched `MainActivity`, and confirmed `"Review homepage"` and Daily Rhythm progress persisted intact (`screenshots/07_reopened_airplane_mode.png`).
- **Offline / Airplane Mode**: Verified full functionality with airplane mode enabled and zero `INTERNET` permission in `AndroidManifest.xml`.
- **Logcat Crash Check**: Zero `AndroidRuntime:E` fatal exceptions across installation, navigation, UI tests, and relaunch.
