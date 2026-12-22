# FrostReady

**Prepare your home. Stay warm. Be winter-ready.**

FrostReady is an offline-first Android household winter-preparedness companion. It helps households organise seasonal readiness checklists, heating maintenance, insulation work, winter supplies and due dates.

## V1 capabilities
- Winter-readiness checklist with completion tracking, editing and deletion.
- Heating and home-maintenance records.
- Insulation and draught-proofing tasks.
- Household winter-supplies inventory.
- Due-date tracking and an upcoming-items dashboard.
- Scheduled on-device reminders at 9:00 AM local time for incomplete tasks due today (if 9 AM is still ahead) or on a future date.
- Reminder alarms are reconciled when tasks are edited, completed or deleted, and restored after device restart, clock changes and time-zone changes.
- Local persistence; no account or network requirement.
- Russian and English (India) interface strings, including the preloaded checklist.
- Phone and tablet-compatible adaptive, scrollable layout.

## Technical profile
- Package: `com.frostready.app`
- Version: `1.0.0` (V1)
- Android min SDK 23; target/compile SDK 35
- Kotlin, Android SDK, SQLite local storage
- No network access, accounts, analytics, ads, cloud services or paid APIs.
- Android 13+ notification permission is requested to display optional local due-date reminders; reminders remain entirely on-device.

## Build
Open the repository in Android Studio or run the Android CI workflow. Release signing is configured through GitHub Actions secrets:
`ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, and `ANDROID_KEY_PASSWORD`.

The release workflow verifies the APK signature and checks the signing certificate SHA-256 fingerprint against the FrostReady release certificate.

## Backend architecture
See [docs/BACKEND_CONTRACT.md](docs/BACKEND_CONTRACT.md) for the typed repository interface, domain models, validation rules, SQLite ownership and Google AI Studio integration constraints.

The SQLite database is versioned. Version 2 adds indexes through a non-destructive migration; existing household records are retained.

## Local reminders
Upcoming incomplete checklist tasks with valid due dates are scheduled for a local notification at 9:00 AM in the device's current time zone. A task due today is scheduled only if 9:00 AM has not passed. Completed, overdue, invalid-date and deleted tasks have no pending alarm. Android may defer inexact alarms under battery optimisation. Notification permission is required on Android 13 and later.

## Privacy
Household data is stored locally on the device. Uninstalling the app or clearing its data removes locally stored records. Keep independent backups of information that must be retained.

## Release status
Engineering and CI status are tracked through GitHub Actions. Physical-device testing and RuStore submission remain separate release-owner activities.

All Rights Reserved.
