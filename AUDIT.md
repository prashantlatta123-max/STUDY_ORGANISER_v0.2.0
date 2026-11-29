# Deep Re-audit — STUDY ORGANISER v0.2.0

Audit date: 2026-11-29  
Package: `com.sarotech.studyorganiser`

## Changes made in this re-audit

- [x] Added the user-supplied red pencil logo as app launcher icon in mdpi–xxxhdpi sizes and in-app logo asset.
- [x] Added Frost Light and Charcoal Dark color schemes with muted yellow / deep red accents.
- [x] Added persistent Light/Dark theme switch in Settings.
- [x] Added persistent Premium Animations preference and wired `animateContentSize` into dashboard cards. When disabled, those dashboard card size transitions are removed.
- [x] Fixed selected-date task observation: changing the task date now switches the Room Flow being observed, rather than continuing to display today's tasks.
- [x] Made missed-task rollover atomic in a Room `@Transaction`: original overdue task is marked MISSED and linked pending copy is inserted in one transaction, avoiding the previous crash window that could create duplicate carry-forward rows.
- [x] Improved document display-name extraction using `OpenableColumns.DISPLAY_NAME`.
- [x] Added private-file `FileProvider` and open/delete actions for imported documents.
- [x] Improved daily chime scheduling: use exact one-shot alarm when exact-alarm access is available; otherwise fall back to inexact repeating alarm.
- [x] Exact one-shot alarms reschedule the next local-day occurrence after the receiver runs.
- [x] Added Android 13+ runtime notification permission request when the user enables daily chime.
- [x] Notification is skipped if notifications are disabled, while the next reminder is still scheduled.
- [x] Updated README and CI workflow documentation.

## Existing working foundations retained

- [x] Native Kotlin + Jetpack Compose app structure.
- [x] Room entities/DAOs for exams, tasks, routines and documents.
- [x] Multiple exam countdown list.
- [x] Add routines and tasks.
- [x] Task status changes: COMPLETED, IN_PROGRESS, PENDING, SKIPPED; overdue records become MISSED.
- [x] Fixed-time daily chime preference and boot receiver rescheduling.
- [x] Import PDF, DOCX, DOC, TXT and image files into app-private storage.
- [x] Debug APK GitHub Actions workflow.

## Remaining work — do not describe these as complete

### Core product modules
- [ ] Full subject / chapter / topic / syllabus CRUD and progress tracking.
- [ ] Syllabus PDF/DOCX text extraction and import review flow.
- [ ] Goal manager (daily / weekly / monthly) and goal progress.
- [ ] Focus timer / Pomodoro with foreground-safe timer state, pause/resume and session history.
- [ ] Revision scheduler with due dates and completion history.
- [ ] Notes editor, search, tags and subject linking.
- [ ] MCQ bank, mock tests, scoring and answer review.
- [ ] Calendar views and event editing.
- [ ] Analytics with historical study-time aggregation.
- [ ] Home-screen widgets.
- [ ] PDF report generation.

### Quality / platform work
- [ ] Full Hindi, English and Vagdi translations and in-app language selector.
- [ ] Onboarding must become a real data-entry wizard; current onboarding is informational.
- [ ] PIN + BiometricPrompt app lock.
- [ ] Validated backup/restore with versioning, checksums and conflict handling.
- [ ] Document rename, favourites, search, recycle bin and SAF export.
- [ ] Routine edit/delete and weekday recurrence rules.
- [ ] Task edit/delete, priority, subject linking, history screen and robust date validation.
- [ ] Exact-alarm settings deep link and reschedule handling after timezone/date changes.
- [ ] Add custom bundled chime audio and user-configurable vibration/sound.
- [ ] Add unit tests, Room migration tests and Compose UI tests.
- [ ] Run Gradle build and install/test on a real Android 8–15 device matrix.
- [ ] Verify accessibility, TalkBack, large fonts, RTL, process death, low storage and battery restrictions.

## Build verification status

**Not verified in this execution environment.** No Android SDK or Gradle installation was available here, so no claim is made that the APK compiles or that GitHub Actions has passed. The included workflow is intended to perform the first real CI build. Any build errors must be fixed from the actual CI log before calling the app release-ready.

## Known limitations of current baseline

- The animation toggle currently affects dashboard card size transitions; it is not yet a global animation engine for every screen.
- The reminder time is a target local time, not a guarantee on devices where Android/OEM battery policy defers inexact alarms.
- Document preview depends on an installed compatible viewer.
- The current reports screen is a basic daily task summary, not a full analytics/reporting engine.
- Current onboarding is a simple guided introduction, not the complete setup wizard described in the product specification.
