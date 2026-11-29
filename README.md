# STUDY ORGANISER — SAROTECH

**By Prashant Latta**  
Package: `com.sarotech.studyorganiser`  
Android minimum: 8.0 (API 26)  
Stack: Kotlin · Jetpack Compose · Material 3 · Room · DataStore dependencies · Coroutines

## Project status

This is an audited and improved **development baseline (v0.2.0)**, not a falsely-labelled production release. It contains a runnable Android project structure and working foundations for dashboard, tasks, routines, exam countdowns, local document import/open/delete, daily reminder scheduling, theme preferences, and dashboard motion preferences. See `AUDIT.md` for the exact implemented and outstanding scope.

## Brand assets

The supplied red pencil logo is included as the launcher icon and in-app brand mark. Visual direction: Frost Gray / Charcoal surfaces, minimal glass-like cards, muted yellow and deep red accents. Light and Dark themes are available.

## Build with Android Studio

1. Open this folder in Android Studio (Hedgehog or newer recommended).
2. Use JDK 17.
3. Install Android SDK Platform 35 and Build Tools through SDK Manager.
4. Sync Gradle, then run `app` on an Android 8.0+ device/emulator.
5. For a debug APK use **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

The repository does not bundle `gradle-wrapper.jar`; GitHub Actions installs Gradle 8.9, generates the wrapper, and runs the build.

## GitHub Actions

Push to `main` or `master`, open a pull request, or run the workflow manually. The workflow builds a debug APK and uploads it as `study-organiser-debug-apk`.

## Data and privacy

- App data is stored locally in the Room database.
- Imported documents are copied into the app's private `files/documents` directory.
- No account, login, analytics SDK, or cloud service is required by this baseline.
- Uninstalling the app removes private app data unless the user exports/backups it.

## Important reminder behavior

The reminder uses the user's chosen local clock time. Android exact-alarm access is used only where the OS permits it; otherwise Android may defer an inexact alarm. Android 13+ notification permission is requested when enabling the chime. Battery restrictions and OEM background policies may still delay delivery.
