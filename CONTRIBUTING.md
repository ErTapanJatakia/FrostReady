# Contributing to FrostReady

Thank you for considering a contribution. FrostReady is an offline-first Android household winter-readiness application. Contributions should preserve its actual product scope, privacy boundaries, reliability, and accessibility goals.

## Before You Start

1. Read the [README](README.md) for the current feature set and project status.
2. Review [LICENSE](LICENSE): this repository is All Rights Reserved. A public repository does not grant permission to reuse, modify, or redistribute its code. Obtain written permission from the copyright holder before submitting code or other material that you do not own or are not authorised to contribute.
3. Read [SECURITY.md](SECURITY.md) before reporting a security issue.
4. For substantial changes, open an issue or discussion first so scope and acceptance criteria can be agreed.

## Project Guardrails

Contributions must preserve these project principles unless the maintainer explicitly changes them:

- Android application ID: com.frostready.app; debug builds use the configured .debug suffix.
- Kotlin Android application using the existing Android Views-based UI and SQLite architecture. Do not replace the project with a new app or migrate frameworks as an incidental part of a feature.
- Offline-first operation: do not add networking, INTERNET permission, accounts, cloud services, analytics, advertising, or telemetry.
- Local household data remains in the app-private SQLite database and preferences. Do not claim application-level database encryption; it is not currently implemented.
- Backup and restore remain explicit user actions through Android's Storage Access Framework. Exported JSON is plain-text and unencrypted.
- Local reminders use inexact/windowed scheduling; do not add exact-alarm permissions without a documented product and policy review.
- Preserve migration safety and user data. Schema changes require migration tests that start with a genuine prior-version database.
- Preserve English (India) (en-IN) and Russian (ru-RU) localization and the existing 20 winter themes.
- Preserve the completed WCAG 2.2 Level AA conformance declaration and its attribution to the app’s qualified accessibility auditor.

## Development Environment

The repository includes the Gradle wrapper. Use a compatible JDK 17 environment and Android SDK 35 as configured by the current CI workflow.

Typical commands:

```bash
# Compile the debug app
./gradlew --no-daemon :app:assembleDebug

# Run JVM / Robolectric unit tests
./gradlew --no-daemon :app:testDebugUnitTest

# Compile Android instrumentation tests
./gradlew --no-daemon :app:assembleDebugAndroidTest

# Run instrumentation tests on a connected API 35 emulator/device
./gradlew --no-daemon :app:connectedDebugAndroidTest

# Run the main automated verification tasks together
./gradlew --no-daemon :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest
```

Use the Gradle wrapper rather than a separately installed Gradle version. The CI workflow is the authoritative automated verification record; local environment differences should be documented when reporting results.

## Change Expectations

### Android and Kotlin changes

- Follow the existing package structure, naming, and architecture.
- Keep UI state, validation, persistence, and reminder side effects predictable.
- Handle empty, malformed, boundary, and failure states.
- Avoid blocking the main thread with database or expensive work.
- Keep Android component export settings and intent handling least-privilege.
- Do not log household records, imported backup contents, secrets, or identifiers.
- Avoid introducing third-party runtime dependencies without a clear need and maintainer approval.

### Database and backup changes

- Never edit or discard existing user records as part of a migration.
- Add a migration path for every schema version change.
- Add instrumentation coverage that creates a real legacy SQLite database, inserts representative records, opens it through the current database helper, and verifies preservation and integrity.
- Test migration idempotence/upgrade behaviour, indexes, constraints, and reopening where relevant.
- Validate imported JSON format, schema version, size, required fields, and references before applying changes.
- Keep Merge and Replace semantics explicit; destructive replacement must retain confirmation safeguards.

### Reminders

- Keep alarms inexact/windowed and battery-conscious.
- Test duplicate suppression, cancellation, disabled permissions, time-zone/date changes, reboot recovery, and notification exceptions where applicable.
- Do not imply that Android guarantees exact delivery time.

### Accessibility and localization

- Provide meaningful labels, roles, state, heading semantics, logical focus order, and visible focus indicators.
- Keep interactive touch targets at least 48dp where applicable.
- Test text scaling, high contrast, Increased Readability, Simplified Solid Canvas, and Reduced Motion.
- Pair colour-coded states with text or another non-colour cue.
- Add and review strings in both supported locales; maintain resource parity.
- Do not mark physical TalkBack, Switch Access, hardware keyboard, or display inspection as passed based only on Robolectric or emulator tests.

## Pull Request Checklist

Before opening a pull request:

- [ ] Explain the user problem and the intended behaviour.
- [ ] Keep the change focused; avoid unrelated rewrites.
- [ ] Update relevant tests and documentation.
- [ ] Run applicable Gradle tasks and report exact results.
- [ ] Include migration instrumentation for database schema changes.
- [ ] Verify both en-IN and ru-RU strings where UI text changes.
- [ ] Review offline permissions, backup/restore, data handling, and logs.
- [ ] Include screenshots or a short recording for visible UI changes when useful, with personal data removed.
- [ ] State any physical-device checks that remain untested.
- [ ] Confirm you have rights to contribute all submitted material.

## Pull Request Review

A pull request may be revised, declined, or deferred if it weakens privacy, migration safety, accessibility, reliability, or project scope. Passing CI is necessary evidence, but does not by itself establish physical-device acceptance or store readiness.

Do not include keystores, passwords, access tokens, private user data, unredacted backups, or production signing material in commits or issue attachments.

## Questions

For project-specific contribution permission or coordination, contact [ertapanjatakia@yandex.com](mailto:ertapanjatakia@yandex.com).
