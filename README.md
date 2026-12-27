# FrostReady

**Prepare your home. Stay warm. Be winter-ready.**

FrostReady (`com.frostready.app`) is an offline-first Android household winter-preparedness companion built for household members aged **10–80**. It organizes household readiness checklists, heating maintenance, insulation work, supplies inventory, recurring reminders, and local backup/restore without accounts, trackers, ads, or internet access.

---

## Key Capabilities (Phase 2 Implemented)

- **12 Household Winter-Readiness Categories & 24 Starter Tasks:** Home preparation, heating, insulation & draughts, windows & doors, plumbing, electrical preparedness, emergency supplies, winter clothing, vehicle preparedness, outdoor property, food & water, and safety planning — full add/edit/delete-with-confirmation CRUD, priorities, subcategories, cross-links to supplies/maintenance, search, and filters.
- **Supplies & Inventory Management:** Numeric quantities (`.` and Russian `,` decimals), 11 units, minimum stock thresholds, expiry dates, automatic derived statuses (`In stock`, `Low stock`, `Out of stock`, `Expiring soon`, `Expired`), and full CRUD.
- **Maintenance & Recurrence:** 8 maintenance categories, due/completion tracking, and automatic atomic scheduling of the next maintenance cycle when recurring records are completed.
- **Weighted Readiness Dashboard & Analytics:** Circular canvas readiness gauge, pillar breakdown (Tasks 60%, Maintenance 20%, Supplies 20%), overdue/due-soon counts, global search, and activity timeline (capped at 200 entries).
- **Offline Local Reminders:** Battery-friendly windowed checks via `AlarmManager.setWindow` (zero exact-alarm permissions), `reminder_state` duplicate suppression, summary notifications (`>3` items), `VISIBILITY_PRIVATE`, explicit internal deep links, and automatic recovery on reboot, date/time/timezone changes, app updates, and task/item edits.
- **20 Winter Themes & 4 Camouflage Palettes:** Russian winter, nature, architecture, and subtle winter-camo themes selectable via native dropdown and live preview swatch gallery across `Follow system`, `Light`, `Dark`, and `High-Contrast` modes.
- **Complete Bilingual Localization (`en-IN` Default & `ru-RU`):** Runtime locale switching (`English (India)`, `Russian`, `System`), localized display dates/numbers/quantities, `<plurals>`, and dynamic translation of untouched starter tasks.
- **Accessibility Target (WCAG 2.2 AA Self-Assessment):** `48dp+` interactive touch targets, heading/button/selected semantics, `labelFor` form labels, polite/assertive live regions, reduced-motion Splash support, verified automated contrast ratios across all 20 themes, and an expanded in-app Accessibility Statement attributing self-assessment to **Er. Tapan Jatakia — WCAG Auditor** (non-certification disclaimer).
- **Privacy Policy & Local Data Management:** 20-section in-app Privacy Policy accurately reflecting actual code (`frostready.db` v3 private unencrypted SQLite, `allowBackup=false`), plus Storage Access Framework plain-text JSON backup export (optional share chooser with warning), validated restore (`Merge` or double-confirmed `Replace`), and double-confirmed **Clear all local data**.

---

## Technical Profile

- **Package:** `com.frostready.app` (`com.frostready.app.debug` for debug builds)
- **Version:** `1.0.0` (`versionCode = 1`)
- **SDK:** `minSdk = 23`, `targetSdk = 35`, `compileSdk = 35`
- **Stack:** Kotlin `2.1.10`, Android SDK Views, SQLite (`frostready.db` v3, WAL, FK enabled), core library desugaring `2.1.5` (zero third-party runtime dependencies)
- **Permissions (`AndroidManifest.xml`):**
  - `android.permission.POST_NOTIFICATIONS` (optional runtime permission on Android 13+)
  - `android.permission.RECEIVE_BOOT_COMPLETED` (reschedules local reminders after reboot)
  - **No `INTERNET`, no storage/media permissions, no exact-alarm permissions, no analytics, no ads, no accounts, and no cloud sync.**

---

## Brand & Assets

- Original master logo (single source): `app/branding/FrostReady_Logo.png` (`4096 × 4096` RGBA PNG)
- Selected WCAG badge: `app/branding/WCAG-2._2-AA-Blue.png` (`368 × 130` RGB PNG; bundled byte-identical as `app/src/main/res/drawable-nodpi/wcag_badge_blue.png` strictly as a self-assessed target indicator)
- Full guidelines: `docs/BRAND_IDENTITY.md`

---

## Verification & Documentation

- **Local automated suite (`./gradlew :app:assembleDebug :app:testDebugUnitTest --no-daemon`):** **64 / 64** unit and Robolectric tests passing (`AppExperienceAndNavigationTest`, `BackupAndPrivacyTest`, `ComprehensiveAccessibilityTest`, `DateValidationTest`, `FrostDatabaseMigrationAndRepositoryTest`, `LaunchOnboardingInsetsTest`, `ReadinessAndValidationTest`, `RegressionAndDstTest`, `ReminderAndSecurityTest`). The separate real-SQLite V1→V3 migration instrumentation suite executed two tests successfully on an API 35 emulator in CI run #175.
- **CI/CD (`.github/workflows/android.yml`):** Debug assembly, instrumentation APK compilation, JVM/Robolectric tests, API 35 x86_64 emulator migration tests, JUnit/report uploads, and production release signing + SHA-256 certificate verification on non-PR pushes via GitHub Secrets (`ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`). API 35 migration instrumentation passed in run #175; the post-merge main run #176 build/signing job passed and its emulator job is tracked separately in the release checklist.
- **Hardware checks (`NOT RUN` in cloud container):** Physical device install, TalkBack, Switch Access, hardware keyboard, 200% font-scale visual review, real notification delivery, and SAF file picker remain tracked in `docs/RELEASE_CHECKLIST.md` and `docs/ACCESSIBILITY_TEST_MATRIX.md`.
- **Phase 3 Handoff:** Production-signed APK verification and RuStore readiness assessment are reserved for Phase 3 (`docs/PHASE3_HANDOFF.md`).

All Rights Reserved.
