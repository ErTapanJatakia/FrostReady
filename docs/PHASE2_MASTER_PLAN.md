# FrostReady — Phase 2 Master Plan

**Application:** FrostReady (`com.frostready.app`)  
**Current Version:** `1.0.0` (versionCode `1`, V1 baseline)  
**Target Locales:** `en-IN`, `ru-RU` (plus safe fallback behavior documented in `KNOWN_ISSUES.md`)  
**WCAG Auditor:** Er. Tapan Jatakia, Chartered Engineer and qualified WCAG Auditor  
**Baseline Inspected:** 2026-12-26 (AI Studio imported workspace)

---

## 1. Non-Negotiable Constraints

1. **Extend, do not replace:** Preserve existing `com.frostready.app` identity, working checklist/inventory/maintenance functionality, existing `frostready.db` user records, and existing tests (`DateValidationTest.kt`).
2. **Offline-first & zero external services:** Do **not** add `INTERNET` permission, cloud backends, accounts, analytics, telemetry, crash reporters, ads, billing, subscriptions, or paid APIs.
3. **Privacy by default:** Keep all user data strictly on-device (`android:allowBackup="false"` remains in place unless owner approves an explicit local-only backup/export workflow). Never log or expose secrets, signing credentials, or personal data.
4. **Release integrity:** Do not alter production signing config, release certificate SHA-256 expectation (`20D6108C9BA3CAB48A433DCD4B1C907BB25CD6885B6CAAE3CD2697EBAB163A3B` in `.github/workflows/android.yml`), or `com.frostready.app` package ID.
5. **No weakened tests or fake data:** Keep all existing unit tests passing, do not suppress errors, and never report unexecuted tests as passed. Do not ship mock/placeholder repositories in production paths.
6. **Synchronized documentation:** Update `docs/` and `README.md` alongside every functional change.

---

## 2. Actual Baseline Summary (Verified 2026-12-26)

| Area | Verified Reality in Repository |
|---|---|
| Source files | Single production file: `app/src/main/java/com/frostready/app/MainActivity.kt` (309 lines). Single test file: `app/src/test/java/com/frostready/app/DateValidationTest.kt` (29 lines, 5 unit tests). |
| Build stack | Root `build.gradle.kts` (AGP `8.9.2`, Kotlin `2.1.10`), `app/build.gradle.kts` (`compileSdk = 35`, `targetSdk = 35`, `minSdk = 23`, Java/Kotlin 17, core library desugaring `2.1.5`, JUnit `4.13.2`). No AndroidX, Compose, or third-party runtime libraries. |
| AI Studio import change | `debugConfig` signing config added in `app/build.gradle.kts` pointing to `${rootDir}/debug.keystore` so AI Studio can assemble/sign debug APKs. Release signing config is untouched. |
| Database | `FrostDatabase` (`SQLiteOpenHelper`, `frostready.db`, version `1`) with 3 tables (`tasks`, `supplies`, `maintenance`), 9 localized seeded tasks on first create, and empty `onUpgrade`. |
| Manifest & Permissions | Zero permissions declared. `android:allowBackup="false"`, `android:supportsRtl="true"`, theme `@android:style/Theme.Material.Light.NoActionBar`. No `android:icon` / `android:roundIcon` or mipmap/drawable resources. |
| Localization | 44 string keys in `values/strings.xml` (Russian), `values-ru/strings.xml` (Russian), `values-en-rIN/strings.xml` (English India). One hardcoded English footer string in `MainActivity.kt`. |
| Branding assets | `app/branding/WCAG-2._2-AA-Blue.png` and `app/branding/WCAG-2._2-AA-Gold.png` (W3C WCAG 2.2 AA badges, not yet wired into app resources). |
| CI & Git state | `.github/workflows/android.yml` builds debug, runs `:app:testDebugUnitTest`, builds signed release on non-PR events, verifies SHA-256 certificate, and uploads APKs. **No emulator/instrumentation job exists in `android.yml`.** Local `.git` directory and live GitHub PR/branch metadata are unavailable inside this AI Studio container. |
| Verified execution | `:app:assembleDebug` succeeded (prior build check). `:app:testDebugUnitTest --no-daemon` passed (2026-12-26). Instrumentation tests: **not executed** (none exist; no emulator/ADB in container). |

---

## 3. Coherent Phase 2 Execution Roadmap (Prompts 2–10)

Each prompt extends the previous work cleanly without rewriting completed modules or introducing competing services.

| Prompt | Focus | Key Deliverables |
|---|---|---|
| **Prompt 1 (Done)** | Repository discovery, baseline & architecture | Inspect full repo; verify build & unit tests; author `PHASE2_MASTER_PLAN.md`, `IMPLEMENTATION_STATUS.md`, `TECHNICAL_ARCHITECTURE.md`, `KNOWN_ISSUES.md`, `PHASE2_CHANGELOG.md`. |
| **Prompt 2** | Architecture refactor, domain models & SQLite migration | Extract typed models (`WinterTask`, `SupplyItem`, `MaintenanceRecord`, `TaskCategory`, `AppPreferences`), validation helpers (preserving `isValidIsoDate` contract), `FrostDatabase` v1→v2 additive migration (preserving all existing rows; adding optional seed keys, reminder timestamps, `updatedAt`), repository layer, and async executor/coroutines wrapper. Add migration & CRUD unit tests. |
| **Prompt 3** | Launcher icon, Design System, Themes & Edge-to-Edge | Create custom adaptive launcher icon; centralize color/type/spacing tokens (converting raw px to `dp`/`sp`); implement Light, Dark, and High-Contrast themes with system-follow option and API 35 edge-to-edge inset handling. |
| **Prompt 4** | Locale & Preferences Infrastructure | Add persistent local `AppPreferences` store; implement runtime locale switching (`ru-RU`, `en-IN`, system default) and decide/document default fallback (`values/strings.xml`); move hardcoded strings into resources; resolve dynamic display of unmodified seeded tasks without overwriting user edits. |
| **Prompt 5** | Splash, Onboarding & App Shell Navigation | Build polished Splash screen (target max ~5s, immediate early exit when DB/prefs initialization completes) and concise first-run Onboarding (skip/complete persisted). Add clear top-level navigation with consistent Back behavior across Dashboard, Checklist, Maintenance, Supplies, Upcoming/Reminders, and Settings. |
| **Prompt 6** | Full CRUD, Search/Filter, Empty/Error States & Confirmation UX | Upgrade Checklist (add, edit, delete with confirm, toggle complete/reopen, category filter, overdue/due-soon badges), Maintenance (add, edit, delete with confirm, search/sort), and Supplies (add, edit, delete with confirm, quantity/low-stock notes). Eliminate full-tree `setContentView` re-renders on checkbox toggle so scroll and accessibility focus are preserved. |
| **Prompt 7** | Local Reminder Infrastructure & Notification Permissions | Implement offline `AlarmManager` + `BroadcastReceiver` + `NotificationChannel` reminder scheduling (API 23–35 safe, `BOOT_COMPLETED` optional only if strictly scoped, runtime `POST_NOTIFICATIONS` on API 33+ with graceful denied state). Keep exact-alarm avoidance where inexact/windowed scheduling suffices to comply with Play policy. |
| **Prompt 8** | Accessibility (completed WCAG 2.2 Level AA assessment) & Trust Screens | Enforce ≥48dp touch targets, heading semantics, live-region/state announcements, non-color-only overdue/status indicators, large-font scaling, RTL safety, and readable contrast across Light/Dark/High-Contrast. Build Settings, About (integrating the completed WCAG 2.2 Level AA conformance statement), Help, Privacy Policy, and Accessibility Statement screens in both `en-IN` and `ru-RU`. |
| **Prompt 9** | Privacy & Local Data Management | Add user-initiated offline data export/import (JSON via Storage Access Framework — zero broad storage permissions) with validation and preview before import, plus double-confirmed "Reset/Clear local data" option. |
| **Prompt 10** | Verification, Hardening, CI Guidance & Release Readiness | Expand local JVM unit/Robolectric tests (DB migration, CRUD, validation, sorting/overdue, preferences, reminder scheduling logic, locale coverage parity), verify debug APK compilation and lint, update `README.md`, `RELEASE_CHECKLIST.md`, and audit all `docs/` files. Provide clear CI/emulator hardening recommendations without altering release signing. |

---

## 4. Verification Strategy Across Phases

- **Every prompt touching code:** Run `compile_applet` (`:app:assembleDebug`) and `./gradlew :app:testDebugUnitTest --no-daemon`.
- **No fabricated verification:** Clearly label each check as `Executed & Passed`, `Executed & Failed`, or `Not Executed (reason)`.
- **Device/emulator acceptance:** Tracked in `docs/RELEASE_CHECKLIST.md` for physical-device owner verification (TalkBack, Russian/en-IN, dark/high-contrast, notification delivery, force-close persistence, tablet layout, and RuStore listing).

---

## 5. Actual Prompt Execution Ledger (Completed)

All 10 Phase 2 prompts were executed incrementally on top of the imported V1 codebase without deleting database records, weakening tests, or modifying production signing credentials:

1. **Prompt 1:** Complete repository inspection and baseline docs (`PHASE2_MASTER_PLAN.md`, `IMPLEMENTATION_STATUS.md`, `TECHNICAL_ARCHITECTURE.md`, `KNOWN_ISSUES.md`, `PHASE2_CHANGELOG.md`).
2. **Prompt 2:** Domain models (`12` readiness categories, `8` maintenance categories, `11` supply units), validators, `ReadinessCalculator`, non-destructive `frostready.db` v1→v2 migration, repository CRUD, and async `AppExecutors`.
3. **Prompt 3:** `frostready.db` v2→v3 WAL migration, offline Play-policy-safe reminder scheduler (`AlarmManager.setWindow`), `reminder_state` deduplication ledger, reboot/time/update receivers, and manifest privacy hardening.
4. **Prompt 4:** Complete multi-screen navigation shell, Splash (5s max), 4-step Onboarding, edge-to-edge system bar insets, Settings, Help, About, and custom launcher scaffolding.
5. **Prompt 5:** Original `4096 × 4096` RGBA master logo (`app/branding/FrostReady_Logo.png`), derived mipmap/adaptive launcher icons, Splash/TopBar integration, unmodified `WCAG-2._2-AA-Blue.png` badge integration, and `BRAND_IDENTITY.md`.
6. **Prompt 6:** All 20 distinct Russian winter themes (`Light`, `Dark`, `High-Contrast`, plus 4 camo drawables), `en-IN` default + complete `ru-RU` localization, localized date/number formatting, and `<plurals>` parity.
7. **Prompt 7:** Accessibility engineering (`A11yHelper`, `48dp+` targets, `labelFor`, headings, polite/assertive live regions, reduced-motion Splash, full contrast matrix tests, expanded Accessibility Statement documenting the completed assessment by **Er. Tapan Jatakia — Chartered Engineer and qualified WCAG Auditor**) and `ACCESSIBILITY_*` / `WCAG_2_2_AA_AUDIT.md` docs.
8. **Prompt 8:** Honest 20-section bilingual Privacy Policy, Data Management (`DataManagement` screen: SAF JSON export/restore with unencrypted notice, `Merge` / double-confirmed `Replace`, double-confirmed clear all), clickable publisher contacts confined to About & Privacy Policy, `PRIVACY_DATA_INVENTORY.md`, and `PRIVACY_POLICY_VALIDATION.md`.
9. **Prompt 9:** Regression suite expansion (`42/42` JVM/Robolectric tests passing), `ReminderReconciler` exception-isolation fix, CI concurrency/report upload hardening, `aapt2`/`apksigner` debug APK verification, and `TEST_STRATEGY.md` / `TEST_RESULTS.md` / `CI_CD_STATUS.md`.
10. **Prompt 10:** Final completeness, branding, privacy/accessibility, and documentation audit plus `docs/PHASE3_HANDOFF.md` for ChatGPT (respecting strict Phase 3 boundary: no production-signed APK verification or RuStore readiness assessment performed here).

