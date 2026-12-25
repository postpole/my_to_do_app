# Dayline — Native Android To-Do Application

**Dayline** is a complete, offline-first, standalone personal productivity Android application built in **Kotlin** and **Jetpack Compose**, faithfully implementing all 35 screens from the [Dayline Figma Design System](https://www.figma.com/design/MDvLQ54EBQHrLnUSU6IUTN/Android-To-Do-App?node-id=0-1).

## Key Features

- **100% Offline & Private**: No `INTERNET` permission, no accounts, no backend, no analytics, and `android:allowBackup="false"` with cloud backup rules excluded.
- **Zero Database**: Uses versioned atomic JSON internal file storage (`dayline_state.json` + recovery snapshot `dayline_state.backup.json`) powered by `kotlinx.serialization`, serialized with coroutine `Mutex` on `Dispatchers.IO`, plus Jetpack Preferences DataStore for persistent settings.
- **Complete 35-Screen Figma Implementation**: Every screen (`00`–`34`) from the Figma file is implemented natively in Jetpack Compose with bundled offline `Inter` variable typography and the exact `#151815` / `#292E28` / `#DDF0A7` / `#D94B2B` / `#F6D8C5` / `#DCE8F0` / `#F4E6B7` editorial palette.
- **Full Task & List Management**: Create, edit, duplicate, archive, restore, bulk-select, search, filter, sort, subtasks with reordering, custom lists with color swatches, and safe list deletion (`Keep tasks` vs `Delete tasks`).
- **Dynamic Calendar & Custom Recurrence**: Interactive week and month views with live task indicator dots, Daily/Weekly/Monthly/Yearly/Weekdays/Custom recurrence rules with day-of-week pills and end dates.
- **Local Reminders & Notifications**: Native `AlarmManager` scheduling (with graceful fallback when exact alarms are unavailable), `Mark as Done` and `Snooze 15m` notification actions, tap-to-open Task Details, and `BootReceiver` + `WorkManager` reminder restoration after device restart.
- **Local JSON Backup & Restore**: Android Storage Access Framework (`CreateDocument` / `OpenDocument`) export and validated import (`Merge` or `Replace` with confirmation).

## Project Structure

```text
app/src/main/java/com/dayline/app/
├── DaylineApplication.kt
├── MainActivity.kt
├── data/
│   ├── local/
│   │   ├── LocalJsonStorage.kt
│   │   └── SettingsDataStore.kt
│   ├── model/
│   │   └── Models.kt
│   └── repository/
│       └── DaylineRepository.kt
├── notifications/
│   ├── BootReceiver.kt
│   ├── NotificationActionReceiver.kt
│   ├── ReminderReceiver.kt
│   └── ReminderScheduler.kt
├── ui/
│   ├── components/
│   │   └── DaylineComponents.kt
│   ├── navigation/
│   │   └── DaylineNavHost.kt
│   ├── screens/
│   │   ├── HomeAndTasksScreens.kt
│   │   ├── ListsAndCalendarScreens.kt
│   │   ├── SchedulingAndSettingsScreens.kt
│   │   ├── SearchAndFilterScreens.kt
│   │   ├── SplashAndOnboardingScreens.kt
│   │   └── TaskDetailAndEditorScreens.kt
│   ├── theme/
│   │   ├── Theme.kt
│   │   └── Type.kt
│   └── viewmodel/
│       └── DaylineViewModel.kt
└── utils/
    └── DateTimeUtils.kt
```

## Build & Run

- **Requirements**: JDK 17 and Android SDK Platform 36. Use the included Gradle wrapper.
- **Build Debug APK**:
  ```bash
  ./gradlew :app:assembleDebug
  ```
  Output APK: `app/build/outputs/apk/debug/app-debug.apk`
- **Run Unit Tests**:
  ```bash
  ./gradlew :app:testDebugUnitTest
  ```
- **Run Android Lint**:
  ```bash
  ./gradlew :app:lintDebug
  ```
- **Run Compose UI Instrumentation Tests** (with emulator/device connected):
  ```bash
  ./gradlew :app:connectedDebugAndroidTest
  ```

### Google Play release

For this copy, the ignored `keystore.properties` file points to `pocketledger_upload.jks` and uses the `pocketledger` alias. Fill in `storePassword` and `keyPassword` locally. If the file is missing, recreate it from `keystore.properties.example` and set the keystore path and alias.

```bash
./gradlew :app:bundleRelease
jarsigner -verify app/build/outputs/bundle/release/app-release.aab
```

If your shell does not find Java on this Mac, activate the installed Homebrew JDK first with `export JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home` and `export PATH="$JAVA_HOME/bin:$PATH"`.

Upload `app/build/outputs/bundle/release/app-release.aab` to the Play Console listing for `com.dayline.postpole`.

## Documentation

- [FIGMA_SCREEN_MAPPING.md](FIGMA_SCREEN_MAPPING.md) — Complete 35-screen traceability matrix from Figma nodes to Compose routes.
- [IMPLEMENTATION_STATUS.md](IMPLEMENTATION_STATUS.md) — Phase-by-phase completion status and architectural checklist.
- [VISUAL_QA_REPORT.md](VISUAL_QA_REPORT.md) — Emulator screenshot visual comparison against Figma.
- [TEST_REPORT.md](TEST_REPORT.md) — Executed unit, instrumentation, lint, persistence, and airplane-mode verification results.
