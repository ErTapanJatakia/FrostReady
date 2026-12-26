# FrostReady — Test Results & Debug APK Validation

**Executed on:** 2026-12-26  
**Command:** `./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon --rerun-tasks`  
**Build result:** **BUILD SUCCESSFUL in 1m 3s** (`42 actionable tasks: 42 executed`)

---

## 1. Automated Unit & Robolectric Test Summary

| Test Suite | Tests | Passed | Failed | Errors | Skipped | Time | Coverage |
|---|---|---|---|---|---|---|---|
| `AppExperienceAndNavigationTest` | 8 | 8 | 0 | 0 | 0 | 9.002s | Preferences, 20 themes distinctness & WCAG contrast (text/camo/status/`topBar`/non-text/HC), `ReadinessRingView`, `labelFor`, 48dp+ nav chrome, attribution/non-certification disclaimer, reduced-motion splash, `en-IN` default, localized dates/numbers/plurals. |
| `BackupAndPrivacyTest` | 5 | 5 | 0 | 0 | 0 | 0.598s | JSON backup round-trip, invalid/empty/wrong-format/version/oversized rejection, `MERGE` restore (dedup + ID link remapping), `REPLACE` restore, atomic `clearAllData()`, 20-section Privacy Policy + exact publisher contacts in `en-IN`/`ru-RU`, `DataManagement` route serialization. |
| `ComprehensiveAccessibilityTest` | 18 | 18 | 0 | 0 | 0 | 18.777s | 50%–200% text scaling (all 31 steps in 5% increments), non-compounding fontScale guard, layout bounds at 200%, `ReducedMotionMode`, Simplified Solid Canvas & Increased Readability, all 40 winter theme palettes + HC contrast, Theme draft preview + Apply/Cancel/Reset, 4 Accessibility entry points + slider/bounds/reset, dialog labels/required cues/validation focus jump & anchor restore, 200% reflow stacking & badge wrap, keyboard Enter/Space activation on chips/cards, Android View accessibility semantics (roles, headings, required markers, live regions, navigation semantics, WCAG badge, alternative gesture actions), corrupted preference recovery, readiness table & heating/insulation guidance, predictable focus restoration after toggle, locale-formatted notifications with explicit actions, and preference persistence without data leaks into backups or notifications. |
| `DateValidationTest` | 5 | 5 | 0 | 0 | 0 | 0.003s | Original V1 ISO date validation tests (preserved untouched). |
| `FrostDatabaseMigrationAndRepositoryTest` | 3 | 3 | 0 | 0 | 0 | 0.235s | Real v1→v2 migration preserving user edits, CRUD/links/filters/recurring maintenance across reopen, exact `<string>` & `<plurals>` parity across `values/`, `values-en-rIN/`, `values-ru/`. |
| `LaunchOnboardingInsetsTest` | 4 | 4 | 0 | 0 | 0 | 3.216s | Launch screen centered logo + direct `wcag_badge_blue` below, 5s auto-exit, tap-anywhere immediate exit, duplicate-nav guard, config-change deadline preservation; all 4 onboarding pages bottom-centered badge across 5 phone/tablet sizes × 200% font scale; gesture/3-button/cutout/IME `WindowInsets`, Light/Dark bar icons & zero double-padding. |
| `ReadinessAndValidationTest` | 9 | 9 | 0 | 0 | 0 | 0.011s | Empty DB = 0%, priority weighting, active pillar renormalization, supply statuses, overdue/due-soon detection, Russian `,`/`.` decimal parsing, duplicate checks, leap-year recurrence, 12 category key round-trips. |
| `RegressionAndDstTest` | 6 | 6 | 0 | 0 | 0 | 9.932s | US/Europe spring-forward & fall-back DST scheduling, notification-exception isolation in `ReminderReconciler`, `activity_log` 200-entry cap, untrusted broadcast action rejection, all **23 screens × 2 locales × populated/empty** with a11y checks, all **20 themes × 3 modes** rendering regression. |
| `ReminderAndSecurityTest` | 6 | 6 | 0 | 0 | 0 | 0.266s | v2→v3 migration, malformed SQLite row isolation, duplicate suppression/cancellation/permission denial, >3-item summary cap, multi-timezone trigger progression, manifest offline & minimal-permission enforcement. |
| **TOTAL** | **64** | **64** | **0** | **0** | **0** | **~46s** | **100% PASS (0 failures, 0 errors, 0 skipped)** |

### Defect Found & Fixed During Prompt 9 Testing
- **`ReminderReconciler.reconcile()` (`ReminderScheduler.kt`):** Previously, an exception thrown by `NotificationHelper.notifyItem()` or `notifySummary()` aborted `reconcile()`, skipped updating `reminder_state`, and returned `activeItemCount = 0`. Caught by the new `reconciler_survivesNotificationExceptionAndReportsError` test.
- **Fix applied:** Wrapped individual item notification, `cancelSummary()`, and summary dispatch calls in local `try/catch` blocks setting `notifyFailed = true`, preserving ledger updates, continuing remaining items, and accurately returning `activeItemCount = plan.activeItems.size` with `errorOccurred = true`. Verified passing on re-run.

---

## 2. Debug APK Artifact Validation

- **Artifact path:** `app/build/outputs/apk/debug/app-debug.apk`
- **File size:** `2,973,608` bytes (`~2.84 MB`; `output-metadata.json` generated alongside)
- **Instrumentation APK:** Built via `:app:assembleDebugAndroidTest`; the two real-SQLite migration instrumentation tests executed successfully on an API 35 x86_64 emulator in CI run #175. `:app:connectedDebugAndroidTest` completed with `BUILD SUCCESSFUL`; report artifact `FrostReady-instrumentation-reports` is retained until 9 January 2027.
- **Package ID (`aapt2 dump badging`):** `com.frostready.app.debug` (base `defaultConfig.applicationId` remains `com.frostready.app`; debug build applies `applicationIdSuffix = ".debug"`).
- **Version & SDK:** `versionCode='1'`, `versionName='1.0.0'`, `compileSdkVersion='35'`, `targetSdkVersion='35'` (`minSdk = 23` in `app/build.gradle.kts`).
- **App labels:** `FrostReady` (default, `en-IN`, `ru`).
- **Permissions inside compiled APK (EXACT):**
  - `android.permission.POST_NOTIFICATIONS`
  - `android.permission.RECEIVE_BOOT_COMPLETED`
  - **Confirmed absent:** `INTERNET`, `ACCESS_NETWORK_STATE`, `READ_EXTERNAL_STORAGE`, `WRITE_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES`, `SCHEDULE_EXACT_ALARM`, `USE_EXACT_ALARM`.
- **Signing identity (`apksigner verify --print-certs`):**
  - `CN=Android Debug, O=Android, C=US`
  - `SHA-256: f3062411cc165359d79ea87a872ff518ea6989b7677d903166bc0b8343968e05`
  - **Disclaimer:** This is a **debug-signed APK for testing only**, NOT production-signed. Production release signing credentials in `app/build.gradle.kts` and GitHub Actions Secrets were NOT modified.
- **Note from `apksigner`:** Informational warning about `META-INF/com/android/build/gradle/app-metadata.properties` not being protected by JAR signature (standard AGP debug packaging metadata).

---

## 3. Manual and physical-device checks explicitly marked `NOT RUN`

| Check | Status | Reason |
|---|---|---|
| Android instrumentation tests (`connectedDebugAndroidTest`) | **PASS in CI** | API 35 x86_64 emulator run #175 executed both V1→V3 migration tests successfully. Post-merge main run #176 repeats this gate; see `RELEASE_CHECKLIST.md` for its current status. |
| Physical APK install, cold launch, splash exit & force-close persistence | **NOT RUN** | Requires physical Android device or emulator. |
| Real `AlarmManager.setWindow` / reboot / Doze notification delivery | **NOT RUN** | Requires physical Android device. |
| Manual SAF JSON export, restore, and `ACTION_SEND` share chooser | **NOT RUN** | Requires Android OS document picker UI & third-party apps. |
| Manual TalkBack screen reader, Switch Access, hardware keyboard tab traversal | **NOT RUN** | Requires physical Android device and assistive services. |
| Visual screenshot inspection for clipping/overlap at 200% font scale & tablets | **NOT RUN** | Requires rendered screen capture on device/emulator. |
| Production-signed release APK build and certificate verification | **PASS in CI** | Run #169 and post-merge main run #176 built the signed APK and verified the pinned SHA-256 signer fingerprint. RuStore upload/submission has not been performed. |
