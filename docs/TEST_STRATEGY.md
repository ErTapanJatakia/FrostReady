# FrostReady — Test Strategy

**Updated:** 2026-12-26  
**Application:** FrostReady (`com.frostready.app`), debug suffix `.debug` (`com.frostready.app.debug`), version `1.0.0`

---

## 1. Verification Layers

| Layer | Runner / Environment | Purpose | Status in Cloud Container |
|---|---|---|---|
| **Pure JVM Unit Tests** | JUnit 4 (`4.13.2`) | Date validation, readiness scoring, form validators, supply status logic, maintenance recurrence/leap years, category round-trips. | **ACTIVE** |
| **Robolectric JVM Integration Tests** | Robolectric `4.14.1` (`@Config(sdk = [35])`) | Real SQLite v1→v2→v3 migrations, CRUD/transactions, corrupt-row isolation, `activity_log` cap, JSON backup round-trip/`MERGE`/`REPLACE`/`clearAllData`, reminder reconciliation, DST/timezone scheduling, receiver allowlists, manifest security, 3-locale XML parity, all 23 rendered screens × 2 locales × populated/empty states with a11y checks, Accessibility Settings (`50%–200%` text scaling, visual/motion toggles, reflow, Enter/Space activation, dialog validation focus & restore), Theme preview Apply/Cancel/Reset, and all 20 themes × 3 modes + WCAG contrast checks. | **ACTIVE** |
| **Build & APK Packaging Validation** | Gradle `:app:assembleDebug` + `aapt2` + `apksigner` | Verifies Kotlin/resource compilation, DEX packaging, debug APK permissions (no `INTERNET`/storage/exact alarms), package ID, and debug signer identity. | **ACTIVE** |
| **Real Android Instrumentation (`androidTest/`)** | Requires Emulator / Physical Device + ADB | Real cold start, runtime `POST_NOTIFICATIONS` prompt, real `AlarmManager` delivery across reboot/Doze, SAF file picker with third-party document providers, TalkBack/Switch Access/hardware keyboard traversal, visual 200% font-scale clipping check. | **NOT RUN (no emulator/ADB in cloud build container)** |
| **Manual Owner Acceptance & RuStore Release** | Physical Android phone/tablet (`Er. Tapan Jatakia`) | Visual inspection, physical TalkBack & Switch Access audit, signed release APK verification on GitHub Actions, RuStore upload. | **PENDING OWNER** |

---

## 2. Why Robolectric Instead of Emulator-Based CI

- No `androidTest/` sources exist in the repository yet, and hosted CI runners / this cloud build environment lack reliable KVM-accelerated Android emulators and ADB.
- Keeping **fast, deterministic JVM + Robolectric tests** as the blocking CI gate prevents flaky `system_server` crashes, `device offline` errors, and unnecessary build cancellations while verifying real SQLite, resource XML, manifest security, DST math, view hierarchies, and theme contrast on every push and pull request.
- Physical-device and real-emulator checks remain **explicitly separated as `NOT RUN`** and are never reported as complete until actually executed on hardware.

---

## 3. Core Regression Areas Covered

1. **Domain & Validation:** ISO date syntax/bounds, Russian `,` and `.` decimal parsing, duplicate checks (including self-edit bypass), 60/20/20 weighted readiness recalculation, overdue/due-soon detection, supply status derivation, leap-year maintenance recurrence.
2. **Database Reliability:** v1→v2 and v2→v3 additive migrations preserving existing rows, `PRAGMA quick_check(1)`, malformed row isolation, foreign-link cleanup on delete, transactional `MERGE` (ID remapping + dedup) and `REPLACE` backup restore, atomic `clearAllData()`, 200-entry `activity_log` cap.
3. **Reminders, Timezone & DST:** Same-day duplicate suppression, stale notification cancellation on done/delete/date shift, permission-denied safety, >3-item summary cap, global disable cancellation, US/Europe spring-forward and fall-back DST transitions, isolated notification-service exception recovery (added after Prompt 9 defect catch), untrusted receiver action rejection.
4. **Security & Privacy:** Manifest verification (`POST_NOTIFICATIONS` + `RECEIVE_BOOT_COMPLETED` only, zero `INTERNET`/storage/exact alarms, `allowBackup="false"`, non-exported `ReminderReceiver`), 20-section Privacy Policy parity in `en-IN`/`ru-RU`, exact publisher contact details confined to Privacy Policy & About, honest non-encrypted SQLite/JSON disclosures.
5. **UI & Accessibility Regression:** All 23 screens rendered in both `en-IN` and `ru-RU` with both populated and empty datasets, checking non-empty view trees, Russian localization presence, non-blank accessible labels on buttons/image buttons/inputs/spinners, and `48dp` minimum heights on interactive controls; `50%–200%` scaling & single-pass `LocaleHelper` guard, dialog label linking/focus jump/anchor restore, keyboard Enter/Space card/chip activation, `200%` phone/tablet reflow, and all 20 themes × `Light`/`Dark`/`High-Contrast` verified for render stability and WCAG 2.2 AA/AAA contrast ratios.
