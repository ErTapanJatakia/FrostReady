# FrostReady — Phase 2 Changelog

All notable changes during the Phase 2 transformation of FrostReady (`com.frostready.app`) are recorded here. Entries reflect verified repository state only.

---

## [Unreleased — Phase 2]

### Comprehensive Accessibility Implementation (2026-12-26)
- **Accessibility Settings Centre (`ScreenRoute.AccessibilitySettings`, `SettingsAndInfoScreens.renderAccessibilitySettings`):**
  - Added dedicated **Accessibility** route reachable from **all 4 places**: Settings, Onboarding Step 1, global Top Bar action (`A11Y`), and Accessibility Statement.
  - Added **50%–200% app-wide text scaling** in `5%` increments via SeekBar + `48dp+` `-5%` / `+5%` buttons, **Reset to system default**, live typography preview, and **Respect larger system text size** switch (`default ON`). `LocaleHelper.applyLocaleAndFontScale` applies a single-pass `Configuration.fontScale` override without Activity recreation or double-scaling against `systemBaseFontScale`.
  - Added **High-Contrast Mode**, **Increased Text Readability** (wider line spacing & stronger strokes), **Enhanced Focus Indicators** (default `ON`), **Simplified Solid Canvas** (suppresses camouflage texture drawables behind text), **Reduced Motion Mode** (`Follow system`, `Always reduce animations`, `Standard animations`), and **Reset all accessibility settings**.
- **Interactive Theme Preview & Draft Safety (`SettingsAndInfoScreens.renderThemeSettings`, `MainActivity`):**
  - Upgraded **Themes** to edit draft selections (`draftThemeMode`, `draftWinterThemeId`) reflected live in an interactive preview card (sample text, `ReadinessRingView`, `ProgressBar`, status badges, simulated validation error input, enabled & disabled buttons) with explicit **Apply**, **Cancel**, and **Reset to default** (`Russian Winter Classic` + `Follow system`).
- **Semantic, Keyboard & 200% Reflow Hardening (`A11yHelper`, `FrostUi`, `FormDialogs`, `MainActivity`):**
  - Added pane titles (`A11yHelper.setPaneTitle`), semantic headings, `Button` role semantics + Enter/NumpadEnter/Space/DPAD_CENTER activation on chips/cards/nav items, `(Required)` / `(Optional)` cues and persistent format helpers on form fields, first-invalid-field focus jumps, dialog focus capture/restore (`captureDialogAnchor`/`restoreDialogAnchor`), polite task/maintenance toggle announcements, vertical pair stacking (`FrostUi.shouldStackPairs`), and `WrapLayout` multi-line badge wrapping at `200%` text scaling.
- **Automated Verification & Documentation Package (`ComprehensiveAccessibilityTest.kt`, docs):**
  - Expanded `ComprehensiveAccessibilityTest` to **18 tests** covering exhaustive 5% text scaling (50%–200%, all 31 steps), `ReducedMotionMode`, Simplified Solid Canvas & Increased Readability, all 40 winter theme palettes + High-Contrast contrast targets, Theme Settings preview/Apply/Cancel/Reset, all 4 Accessibility entry points + slider/bounds/reset, dialog labels/helpers/validation focus/anchor restoration, `200%` reflow across phone/tablet widths, attached-window keyboard Enter/Space card/chip activation, Compose/Android semantics (roles, headings, required markers, live regions, nav semantics, WCAG badge, alternative gesture actions), and preference persistence without data leaks into backups or notifications.
  - Total verified test suite: **64 / 64 PASS** across all 9 test files (`0` failures, `0` errors, `0` skipped in ~46s).
  - Delivered complete accessibility audit documentation package:
    - `docs/ACCESSIBILITY_WCAG_2_2_AA_MATRIX.md`: Complete 55-criteria matrix with 10 required columns and strictly 6 allowed status categories.
    - `docs/ACCESSIBILITY_MANUAL_TEST_MATRIX.md`: Exhaustive 12-test specification covering all 16 verification areas on reference hardware, transparently designating physical tests as `NOT RUN / PENDING PHYSICAL DEVICE`.
    - `docs/ACCESSIBILITY_IMPLEMENTATION.md`: Complete engineering architecture guide covering all subsystems, typography scaling pipeline, contrast math, and screen-by-screen coverage across all 23 screens.
    - `docs/ACCESSIBILITY_TEST_RESULTS.md`: Detailed test results report documenting 100% automated pass rate across all 64 tests and criteria status breakdown.
    - `docs/ACCESSIBILITY_KNOWN_LIMITATIONS.md`: Comprehensive disclosure of headless container boundaries and physical reference device verification checklist assigned to Er. Tapan Jatakia.

### Mandatory Launch Screen, 4-Step Onboarding & System-Bar Insets Hardening (2026-12-26)
- **Launch Screen (`EntryScreens.buildSplash`, `MainActivity`):**
  - Placed the undistorted `wcag_badge_blue` (`WCAG 2.2 AA`) asset directly beneath the centered `FrostReady` Warm Hearth Shield logo, wrapped in a vertically centered `ScrollView` (`isFillViewport = true`) with bilingual `splash_tap_to_continue` hint (`48dp+` button semantics) and full-screen tap-anywhere navigation.
  - Upgraded Splash presentation timing with background initialization starting immediately, a `5_000 ms` `SystemClock.elapsedRealtime()` deadline persisted in `savedInstanceState` (no timer reset across configuration changes), immediate entry upon tap once initialization completes, duplicate-navigation prevention (`splashExited`), and `ScreenRoute.Splash` restoration support.
- **4-Step Onboarding WCAG Badge (`EntryScreens.buildOnboarding`):**
  - Added the consistently sized (`120dp` width, `adjustViewBounds = true`, `FIT_CENTER`), undistorted, non-focusable, non-repeating `wcag_badge_blue` asset horizontally centered at the bottom-centre of the scrollable visible content area on **all 4 steps (`0..3`)** above bottom indicator dots and Back/Next controls, staying non-overlapping at `200%` font scaling and on compact `320dp` screens as well as `600dp+` tablets.
- **Edge-to-Edge `WindowInsets` & System-Bar Contrast (`WindowInsetsHelper`, `NavigationChrome`, `FrostTheme`, `MainActivity`, `AndroidManifest`):**
  - Added `WindowInsetsHelper` combining `systemBars()`, `displayCutout()`, and `ime()` insets across API 23–35+ (`LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES` / `ALWAYS`, `adjustResize`, API 23–29 edge-to-edge decor layout flags).
  - Applied idempotent single-layer safe inset padding across Splash, Onboarding top/body/bottom chrome, `topBar`, compact `bottomNavBar`, wide `NavigationRail`, and scrolled content without double-padding or excessive IME gaps.
  - Added `FrostTheme.prefersDarkSystemIcons()` luminance evaluation driving Light/Dark status & navigation bar icon appearance across Splash, Onboarding, compact BottomNav, wide Rail, and all 20 themes (`Light`, `Dark`, `High-Contrast`).
- **Automated Verification (`LaunchOnboardingInsetsTest.kt`):**
  - Added 4 Robolectric SDK 35 tests verifying Launch badge layout/taps, 5s timer/config-change preservation/duplicate guard, all 4 Onboarding screens across 5 phone/tablet sizes and `200%` font scale, and `WindowInsets` across gesture navigation, 3-button navigation, display cutouts, open IME, and Light/Dark bar icons. Total suite now **46 / 46 PASS** (`0` failures, `0` errors, `0` skipped); hardware TalkBack/Switch Access/gesture-nav visual checks remain **`NOT RUN`**.

### Prompt 10 — Final Phase 2 Hardening, Documentation & ChatGPT Handoff (2026-12-26)
- **Full Audit Verified (Zero Redesigns / Zero Production Code Drift):**
  - Confirmed `com.frostready.app` (`minSdk=23`, `targetSdk=35`, `versionCode=1`, `versionName=1.0.0`), zero `INTERNET`/storage/exact-alarm permissions, `4096 × 4096` RGBA master at `app/branding/FrostReady_Logo.png`, byte-identical `wcag_badge_blue.png` (`368 × 130`, SHA-256 `e9ca9c2b3a39228322e0ce8b26570a69ad9179487994199e9045cc542ea77d27`), zero `android.util.Log` calls, 22 screens, 20 winter themes, and bilingual `en-IN`/`ru-RU` parity.
- **Documentation & Handoff Alignment:**
  - Updated `README.md`, `docs/TECHNICAL_ARCHITECTURE.md`, `docs/PHASE2_MASTER_PLAN.md`, `docs/WCAG_2_2_AA_AUDIT.md`, and `docs/ACCESSIBILITY_TEST_MATRIX.md` so all counts (`22` screens, `36` source files, `7` test files / `42` tests, `16` docs under `/docs`) and implemented architectures match 100%.
  - Created `docs/PHASE3_HANDOFF.md` containing the complete structured Phase 2 completion report (Sections A–I) and explicit **Phase 3 boundary** reserving production-signed APK verification and RuStore readiness assessment for ChatGPT.

### Prompt 9 — Automated Testing, Accessibility Regression, CI/CD & Debug APK (2026-12-26)
- **Expanded Regression Test Suite (`RegressionAndDstTest.kt`):**
  - Added 6 Robolectric SDK 35 regression tests covering US/Europe spring-forward and fall-back DST scheduling, `ReminderReconciler` exception isolation, `activity_log` 200-entry cap enforcement, untrusted broadcast action rejection, all **22 screens × 2 locales (`en-IN`, `ru-RU`) × populated/empty states** with accessibility checks (`48dp+` interactive heights and non-blank accessible labels), and all **20 themes × 3 modes** rendering checks.
- **Defect Caught & Fixed (`ReminderScheduler.kt`):**
  - Isolated per-item and summary notification exceptions inside `ReminderReconciler.reconcile()` using local `try/catch` blocks so ledger updates and accurate `activeItemCount` are preserved while reporting `errorOccurred = true`.
- **CI/CD Hardening (`.github/workflows/android.yml`):**
  - Scoped `concurrency.cancel-in-progress` to `pull_request` events only (reducing unnecessary cancellations on `main` pushes) and added `Upload unit test reports` (`if: always()`, `retention-days: 14`). Release signing, fingerprint check, Gradle `8.13`, and Java `17` kept intact.
- **Verified Build & Debug APK (`./gradlew :app:assembleDebug :app:testDebugUnitTest --no-daemon`):**
  - **42 / 42 unit & Robolectric tests PASS** (`0` failures, `0` errors, `0` skipped in `19.276s`).
  - Debug APK: `app/build/outputs/apk/debug/app-debug.apk` (`3.0 MB`, `com.frostready.app.debug`, `versionCode=1`, `versionName=1.0.0`, `targetSdk=35`, debug-signed only).
  - Verified permissions via `aapt2 dump badging`: **only** `POST_NOTIFICATIONS` and `RECEIVE_BOOT_COMPLETED` (zero `INTERNET`, storage, or exact-alarm permissions).
- **Documentation:** Added `docs/TEST_STRATEGY.md`, `docs/TEST_RESULTS.md`, and `docs/CI_CD_STATUS.md`; updated `docs/KNOWN_ISSUES.md` and `docs/IMPLEMENTATION_STATUS.md`. Hardware/emulator/TalkBack/SAF checks remain explicitly **`NOT RUN`**.

### Prompt 8 — Complete Privacy Policy, Data Transparency & Data Management (2026-12-26)
- **Complete 20-Section In-App Privacy Policy (`SettingsAndInfoScreens.renderPrivacyPolicy`):**
  - Expanded Privacy Policy in `values/strings.xml`, `values-en-rIN/strings.xml`, and `values-ru/strings.xml` with effective date card (`26 December 2026 • App version 1.0.0`), prominent Q&A hero card (*"How FrostReady stores, processes, and transmits your Data?"*), all **20 required sections** written honestly from actual code (`frostready.db` v3, `frostready_prefs`, `frostready_reminders`, `allowBackup="false"`, `POST_NOTIFICATIONS` + `RECEIVE_BOOT_COMPLETED` only, honest non-encrypted SQLite disclosure, OS vs. app distinction), and clickable publisher contact buttons (`mailto:`, `tel:`, `https://`, strictly allowlisted).
  - Updated **About** screen publisher block and added matching clickable contact actions + **Data management** link (keeping publisher contact details confined to About, Privacy Policy, and contact sections). Updated `a11y_p6` screen count from 21 to 22.
- **User-Initiated Local Data Management (`LocalBackupManager`, `FrostRepository`, `ScreenRoute.DataManagement`, `MainActivity`):**
  - Added `LocalBackupManager.kt` plain-text UTF-8 JSON backup serializer/validator (`format="frostready_backup"`, `schemaVersion=1`, `MAX_IMPORT_BYTES=5 MB`, strict date/length/number/enum re-validation).
  - Added `createBackupSnapshot`, transactional `importBackup` (`MERGE` with ID-remapping and duplicate skipping; `REPLACE` with full reset), and atomic `clearAllData()` to `FrostRepository` / `SqliteFrostRepository`.
  - Implemented zero-permission SAF export (`ACTION_CREATE_DOCUMENT`) with unencrypted plain-text warning and optional post-save `ACTION_SEND` chooser (`FLAG_GRANT_READ_URI_PERMISSION` + third-party warning), streaming size-guarded SAF restore (`ACTION_OPEN_DOCUMENT`) with preview counts and double-confirmed `Replace`, and double-confirmed **Clear all local data** with reminder reconciliation/cancellation (explicitly noting previously exported/shared copies are **NOT** deleted).
- **Documentation & Tests:**
  - Added `docs/PRIVACY_DATA_INVENTORY.md` and `docs/PRIVACY_POLICY_VALIDATION.md`.
  - Added `app/src/test/java/com/frostready/app/BackupAndPrivacyTest.kt`.

### Prompt 7 — Accessibility Engineering & WCAG 2.2 AA Target (2026-12-26)
- **Centralized Accessibility Utilities (`A11yHelper.kt`):**
  - Added `prefersReducedMotion` (`ANIMATOR_DURATION_SCALE == 0f`), semantic headings (`isAccessibilityHeading` API 28+), polite/assertive live regions, `linkLabelToControl` (`labelFor` + generated ID + `contentDescription`), `applyButtonSemantics` (`Button` className + `isSelected` + API 30+ `stateDescription`), and `announcePolite`.
- **UI & Form Accessibility Across Screens:**
  - Updated `NavigationChrome` (2-line wrap at 200% font scale, heading titles, `selected` semantics, 48dp+ touch targets, no double-announcements, and high-contrast `barInk` focus stroke override on dark `topBar` icons).
  - Added accessible textual summaries to `ReadinessRingView` (`a11y_readiness_chart_desc`) and every `FrostUi.progressBar` (`label` + percentage across Dashboard, Readiness Overview, Categories, Stats, and Theme Preview).
  - Enhanced `FormDialogs` and `ReminderSettings` with persistent `labelFor`-linked labels, 48dp+ inputs/spinners/buttons, assertive top `errorBanner` with polite announcement and focus jump to invalid fields, and `focusableInputDrawable`.
  - Added polite live-region result counts on `Checklist`, `Inventory`, `Maintenance`, and `Search`; `focusableInputDrawable` + `contentDescription` on category `Spinner`s; polite live regions on `saveFeedback` and `theme_high_contrast_note`; rich `contentDescription` on all 20 theme swatch cards.
  - Updated Splash screen (`EntryScreens.buildSplash`) to replace the spinning `ProgressBar` with static polite live-region text when reduced motion is enabled.
- **Expanded Accessibility Statement & Documentation:**
  - Expanded bilingual **Accessibility Statement** (`values/`, `values-en-rIN/`, `values-ru/`) covering commitment, implemented features, supported AT/input, known limitations (`NOT RUN` physical-device checks), WCAG 2.2 AA scope, **Er. Tapan Jatakia — WCAG Auditor** as self-assessor, and explicit non-certification disclaimer for the unmodified blue badge (`wcag_badge_blue`).
  - Added `docs/ACCESSIBILITY_REQUIREMENTS.md`, `docs/WCAG_2_2_AA_AUDIT.md`, and `docs/ACCESSIBILITY_TEST_MATRIX.md` separating automated JVM/Robolectric `PASS` items from physical-device `NOT RUN` items.
- **Verified checks:**
  - `compile_applet` (`:app:assembleDebug`) → **PASS**.
  - `./gradlew :app:testDebugUnitTest --no-daemon` → **PASS** (`BUILD SUCCESSFUL in 24s`; verified all 20 themes × Light/Dark + High-Contrast text `≥ 4.5:1` / camo `≥ 4.5:1` / status containers `≥ 4.5:1` / `topBar` `≥ 4.5:1` / non-text UI & chart `≥ 3.0:1`, `ReadinessRingView`, `labelFor`, 48dp+ nav chrome, attribution/non-certification strings, reduced-motion splash, and 3-locale XML parity).
  - Physical-device TalkBack, hardware keyboard, Switch Access, real-screen contrast, and 200% font-scale visual checks remain **`NOT RUN`** (no emulator/ADB in container).

### Prompt 6 — 20 Winter Themes & Complete Language Support (2026-12-26)
- **20 Distinct Winter Themes (`WinterThemeCatalog`, `CamoPatternDrawable`, `FrostTheme`):**
  - Implemented all 20 requested themes with full design tokens (`primary`, `secondary`, `background`, `surface`, `surfaceVariant`, `topBar`, `navBar`, `outline`, `divider`, `disabledText`, `disabledContainer`, `focusStroke`, `chartTrack`, `chartFill`, `chartSecondary`, `dialogBackground`, status tokens) and Light, Dark, and High-Contrast modes: Arctic Blue, Siberian Midnight, Aurora Borealis, Snowfield White, Frosted Silver, Winter Pine, Taiga Forest, Frozen Lake, Polar Dawn, Russian Winter Classic, Birch Forest, Kremlin Winter, Snowstorm, Ice Crystal, Midnight Aurora, Winter Expedition, Snow Camouflage, Arctic Digital Camo, Woodland Winter Camo, and Military Arctic Camo.
  - Added subtle procedural winter camouflage canvas backgrounds (`CamoPatternDrawable`) for the 4 camo themes with zero aggressive military/weapon imagery.
  - Wired `chartTrack`, `chartFill`, and `disabledText` state lists into `ReadinessRingView` and `FrostUi`.
  - Upgraded **Themes** screen with a native dropdown (`Spinner`), live preview card, appearance mode selector (`Follow system`, `Light`, `Dark`, `High contrast`), and visual swatch cards for all 20 themes. Selections persist in `AppPreferencesStore` and apply immediately without restarting the app.
- **Complete `en-IN` Default & `ru-RU` Localization:**
  - Set `en-IN` as the initial default locale in `AppPreferencesStore`, `ScreenContext`, and `res/values/strings.xml` (aligned cleanly with `values-en-rIN/strings.xml`), while `values-ru/strings.xml` holds full Russian translations.
  - Added `LocaleHelper.formatDisplayDate`, `formatNumber`, and `formatQuantity` so displayed dates and numeric quantities respect the active locale while keeping ISO `YYYY-MM-DD` intact inside SQLite and edit forms.
  - Added `<plurals>` (`tasks_count`, `days_count`, `items_count`) with proper Russian `one`/`few`/`many`/`other` plural forms and extended exact XML parity checks to cover both `<string>` and `<plurals>`.
  - Enhanced **Language** screen with a `Default` badge on `English (India)` and a live date/number format preview.
- **Verified checks:**
  - `compile_applet` (`:app:assembleDebug`) → **PASS**.
  - `./gradlew :app:testDebugUnitTest --no-daemon` → **PASS** (`BUILD SUCCESSFUL`; verified all 20 themes are distinct and meet WCAG 2.2 AA `≥ 4.5:1` contrast in both Light & Dark variants, `≥ 7:1` in High-Contrast, 4 camo pattern drawables, `en-IN` default, localized dates/numbers/plurals, and exact XML parity across all 3 `strings.xml` files).
  - Physical-device visual, TalkBack, and font-scale checks remain pending (no emulator/ADB in container).

### Prompt 5 — Original FrostReady Logo, Brand Identity & Application Icons (2026-12-26)
- **Original Master Logo (`app/branding/FrostReady_Logo.png`):**
  - Created the original **“Warm Hearth Shield”** FrostReady emblem (deep glacial navy `#0A3558` protective shield, `#A5D7F2` frost trim and six-point winter crystal, symmetrical white Russian winter house above `#4F708F` snow horizon, and warm amber-gold `#ECA436` glowing hearth window/arched doorway; zero text, watermarks, or outer borders).
  - Exported and verified as **`4096 × 4096` PNG-32 RGBA transparent master** strictly in `app/branding/FrostReady_Logo.png` (~3.5 MB; outer corner alpha `srgba(0,0,0,0)`, interior white house 100% opaque).
- **Derived Launcher Icons & In-App Branding:**
  - Derived `res/drawable-nodpi/ic_frostready_logo.png` (`512 × 512`), `ic_launcher_foreground_img.png` (`432 × 432` safe-zone padded), `#EAF3FA` adaptive launcher background, and all 5 mipmap densities (`mdpi`–`xxxhdpi`) for square `ic_launcher.png` and circular-masked `ic_launcher_round.png`. Removed superseded vector `ic_frostready_logo.xml`.
  - Updated `FrostTheme` and `res/values/colors.xml` to exact sampled logo palette tokens; framed the full-color shield logo inside crisp `#EAF3FA` clear-space tiles on the Splash screen, Top App Bar, and Settings “About” row (preventing monochrome tinting).
- **WCAG 2.2 AA Badge Integration:**
  - Selected `app/branding/WCAG-2._2-AA-Blue.png` for visual harmony and contrast with FrostReady’s glacial navy/ice palette; removed unused duplicate `wcag_badge_gold.png` copy from Android resources and verified `res/drawable-nodpi/wcag_badge_blue.png` is byte-identical to the original supplied badge. Integrated into both the **Splash screen** and **Accessibility Statement**.
- **Brand Documentation:**
  - Added `/docs/BRAND_IDENTITY.md` detailing logo concept, colour palette, typography, clear space, minimum sizes, approved backgrounds, badge selection rationale, and derived asset map.

### Prompt 4 — Complete Application Structure, Navigation & Core UX (2026-12-26)
- **Adaptive Launcher Icon & Branding Assets:**
  - Created custom glacial-navy house-and-snowflake adaptive launcher icon (`mipmap-anydpi-v26/ic_launcher.xml`, `ic_launcher_round.xml`, `res/drawable-nodpi/ic_launcher_foreground_img.png`, all 5 density `ic_launcher.png` and circular-masked `ic_launcher_round.png`, plus `#0D4A76` background color in `res/values/colors.xml`), scalable vector mark (`res/drawable/ic_frostready_logo.xml`), crisp monochrome navigation/action vector icons, and cold-start window themes (`values/themes.xml`, `values-night/themes.xml`). Wired `android:icon`, `android:roundIcon`, and `@style/Theme.FrostReady` in `AndroidManifest.xml`.
  - Bundled existing `app/branding/WCAG-2._2-AA-Blue.png` and `WCAG-2._2-AA-Gold.png` into `res/drawable-nodpi/` for the Accessibility Statement screen.
- **Persistent Preferences, Theme Engine & Runtime Locale Engine:**
  - Added `AppPreferencesStore` (`frostready_prefs`) for `ThemeMode` (`SYSTEM`, `LIGHT`, `DARK`, `HIGH_CONTRAST`), `LocaleMode` (`SYSTEM`, `EN_IN`, `RU_RU`), and `onboardingCompleted`.
  - Added `FrostTheme` WCAG-checked color tokens (Light, Dark, High-Contrast with thick 2dp borders and pure black/white/yellow contrast), theme-aware `FormDialogs`, and `LocaleHelper` for runtime locale switching plus dynamic translation of untouched `seedKey` tasks without overwriting user-edited titles.
- **Modular Responsive Multi-Screen Architecture (Zero New Runtime Deps):**
  - Preserved zero-runtime-dependency Gradle compatibility (safe for AGP `8.9.2` / Kotlin `2.1.10` / Gradle `8.13` CI) using modular Kotlin Material-3-inspired Views under `ui/theme/`, `ui/navigation/`, `ui/components/`, and `ui/screens/` (keeping files well under 500 lines where practical).
  - Implemented all 21 required screens wired to live SQLite data: **Splash** (5s max cap, early exit on init ready), **4-step Onboarding** (no account, replay-able), **Dashboard** (circular readiness ring, pillar breakdown, metrics, quick actions, reminders & stats shortcuts), **Winter-readiness overview**, **Category browser** (all 12 categories), **Checklist** (focus-safe live search & filters), **Task detail & editing**, **Inventory overview**, **Inventory detail & editing**, **Maintenance overview**, **Maintenance detail & editing**, **Reminder settings** (global toggle, lead days, daily check hour/minute, permission/system settings link, reconcile now), **Progress & statistics**, **Global Search**, **Settings**, **Theme selection**, **Language selection**, **Privacy Policy** (honest about standard private-sandbox SQLite without separate cipher), **Accessibility Statement** (WCAG 2.2 AA self-assessment by Er. Tapan Jatakia), **About** (version, attribution, offline guarantee, open-source notices), and **Help & troubleshooting**.
  - Responsive navigation shell switches between compact phone Bottom Navigation Bar and wide-screen (≥600dp) NavigationRail with centered 720dp reading column, API 35 edge-to-edge inset padding, safe deep-link handling, and full Back navigation (`OnBackInvokedCallback` + `onBackPressed`).
- **Bilingual Resources & Tests:**
  - Expanded `values/strings.xml`, `values-ru/strings.xml`, and `values-en-rIN/strings.xml` with exact key parity verified by test.
  - Added `AppExperienceAndNavigationTest` (4 Robolectric SDK 35 tests covering `AppPreferencesStore`, `LocaleHelper` untouched vs. user-edited tasks, `NavigationState` back-stack/serialization across all routes, and `FrostTheme` palettes).
- **Verified checks:**
  - `compile_applet` (`:app:assembleDebug`) → **PASS**.
  - `./gradlew :app:testDebugUnitTest --no-daemon` → **PASS** (`BUILD SUCCESSFUL`).
  - Physical-device visual, TalkBack, font-scale, and notification checks remain pending (no emulator/ADB in container).

### Prompt 3 — Database Reliability, Reminders, Notifications & Security (2026-12-26)
- **SQLite v3 & Concurrency Hardening (`FrostDatabase`, `FrostRepository`):**
  - Additive non-destructive v2→v3 migration (`frostready.db`, version `3`) adding `reminder_enabled` flags on `tasks`, `maintenance`, `supplies`, and `reminder_state` deduplication ledger + index. Preserves all v1 and v2 rows intact.
  - Enabled Write-Ahead Logging (WAL) safely with fallback; added `PRAGMA quick_check(1)` health verification (`quickCheckOk()`).
  - Serialized all repository reads/writes with `dbLock`, moved row-readback strictly inside transactions, isolated corrupt individual rows with try/catch, and clamped invalid stored dates/numbers/recurrences safely.
  - **Encryption honesty:** Explicitly documented that `frostready.db` uses standard private-app-sandbox SQLite (not a separate database cipher) to avoid risky incompatible migrations on existing user data.
- **Offline Local Reminders & Lifecycle Reconciliation (`com.frostready.app.reminders`):**
  - Implemented `ReminderPlanner`, `ReminderPreferences`, `ReminderLedgerDao`, `NotificationHelper`, `AndroidAlarmScheduler` (battery-friendly windowed/inexact alarms — **no `SCHEDULE_EXACT_ALARM` / `USE_EXACT_ALARM`**), `ReminderReconciler`, non-exported `ReminderReceiver`, and `ReminderBootAndTimeReceiver` (allowlisted `BOOT_COMPLETED`, `TIME_SET`, `TIMEZONE_CHANGED`, `DATE_CHANGED`, `MY_PACKAGE_REPLACED`).
  - Added monochrome notification icon (`res/drawable/ic_notification_frost.xml`), API 26+ channels (`frostready_due_reminders`, `frostready_overdue_alerts`), `VISIBILITY_PRIVATE`, explicit `FLAG_IMMUTABLE` deep-link intents (validated against tab allowlist and stripped after consumption), summary notification cap (>3 items), duplicate same-day suppression, and immediate cancellation on completion/deletion/date shift.
  - Added Dashboard **Local reminders** card with real active count, enable/disable toggle, API 33+ `POST_NOTIFICATIONS` runtime request, and settings deep-link when denied/blocked.
- **Security & Privacy:**
  - Zero `INTERNET`, zero storage, zero exact-alarm permissions. Added `res/xml/data_extraction_rules.xml` excluding database, prefs, and files from cloud backup and automatic device transfer alongside `android:allowBackup="false"`. Zero sensitive logging.
- **Verified checks:**
  - `compile_applet` (`:app:assembleDebug`) → **PASS**.
  - `./gradlew :app:testDebugUnitTest --no-daemon` → **PASS** (`DateValidationTest`, `ReadinessAndValidationTest`, `FrostDatabaseMigrationAndRepositoryTest`, `ReminderAndSecurityTest`).

### Prompt 2 — Complete Backend, Business Logic & Application Functionality (2026-12-26)
- **Domain & Business Logic (`com.frostready.app.core`, `domain`):**
  - Extracted `DateValidation.kt` (preserving `internal fun isValidIsoDate` in `com.frostready.app`) plus timezone-safe `DateUtils`.
  - Added `AppExecutors` for non-blocking background SQLite I/O with main-thread callbacks.
  - Added strongly typed models covering **all 12 readiness categories**, **8 maintenance categories**, task priorities (`HIGH`/`MEDIUM`/`LOW`), 11 supply units, derived supply statuses (`IN_STOCK`/`LOW_STOCK`/`OUT_OF_STOCK`/`EXPIRING_SOON`/`EXPIRED`), `ActivityEntry`, `CategoryProgress`, `InventorySummary`, and `DashboardSnapshot`.
  - Implemented `FormValidators` with length bounds, ISO date validation, non-negative finite quantity checks (supporting both `.` and Russian `,` decimals), recurrence validation, and duplicate prevention.
  - Implemented `ReadinessCalculator` with transparent, real-data weighted readiness scoring (Tasks 60% weighted by priority, Maintenance 20%, Inventory 20%; dynamically re-normalized across active pillars; empty DB = 0%).
- **SQLite Persistence & Repository (`com.frostready.app.data`):**
  - Upgraded `frostready.db` from v1 to v2 using **strictly additive, transactional, non-destructive migration** (`PRAGMA table_info` + `ALTER TABLE ADD COLUMN`). Preserves all existing rows and original columns (`quantity`, `date`); backfills `seed_key` strictly on untouched V1 default titles, parses legacy supply quantities safely, and maps historical V1 maintenance dates to `completed_date`.
  - Added indexes, `activity_log` (bounded to latest 200 entries), `meta` flag table, and idempotent 24-task starter checklist spanning all 12 categories (`StarterCatalog.kt`, preserving `default_task_1..9`).
  - Added `FrostRepository` / `SqliteFrostRepository` with full transactional CRUD, search/filter queries, atomic linked-reference cleanup on delete, and automatic next-cycle scheduling on recurring maintenance completion.
- **Working UI Wiring (`MainActivity`, `FormDialogs`, `ResourceLabels`):**
  - Upgraded `MainActivity` to 4 working tabs (**Dashboard**, **Checklist**, **Supplies**, **Maintenance**) with consistent Back navigation, API 35 system-bar inset handling, `dp`/`sp` layout spacing, `48dp` minimum interactive heights, scroll-position preservation, focus-safe search filtering, Add/Edit validated dialogs, and destructive delete confirmations.
  - Expanded `values/strings.xml`, `values-ru/strings.xml`, and `values-en-rIN/strings.xml` with exact key parity and XML prolog standardization; eliminated hardcoded English footer.
- **Build & CI safety:**
  - Guarded `debugConfig` in `app/build.gradle.kts` with `debugKeystore.exists()` so GitHub Actions builds remain safe when `.gitignore`d `debug.keystore` is absent. Release signing untouched.
  - Added test-only `androidx.test:core:1.6.1` and `org.robolectric:robolectric:4.14.1` for real JVM SQLite migration tests (zero new runtime dependencies, zero `INTERNET` permission).
- **Verified checks:**
  - `compile_applet` (`:app:assembleDebug`) → **PASS**.
  - `./gradlew :app:testDebugUnitTest --no-daemon` → **PASS** (`DateValidationTest`, `ReadinessAndValidationTest`, `FrostDatabaseMigrationAndRepositoryTest`).

### Prompt 1 — Repository Import, Discovery & Master Instructions (2026-12-26)
- **Inspected** the complete workspace: `build.gradle.kts`, `app/build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, `gradle/wrapper/gradle-wrapper.properties`, `AndroidManifest.xml`, `MainActivity.kt` (309 lines), `DateValidationTest.kt` (29 lines), `values/strings.xml`, `values-ru/strings.xml`, `values-en-rIN/strings.xml`, `app/branding/WCAG-2._2-AA-Blue.png`, `app/branding/WCAG-2._2-AA-Gold.png`, `.github/workflows/android.yml`, `README.md`, `docs/RELEASE_CHECKLIST.md`, and `.gitignore`.
- **Verified baseline execution:**
  - `./gradlew :app:testDebugUnitTest --no-daemon` → **PASS** (`DateValidationTest`, 5 tests).
  - `:app:assembleDebug` (AI Studio `compile_applet` from import migration) → **PASS**.
  - Instrumentation tests (`androidTest/`) → **Not Executed** (none exist; no emulator/ADB in container).
- **Added documentation deliverables:**
  - `docs/PHASE2_MASTER_PLAN.md`
  - `docs/IMPLEMENTATION_STATUS.md`
  - `docs/TECHNICAL_ARCHITECTURE.md`
  - `docs/KNOWN_ISSUES.md`
  - `docs/PHASE2_CHANGELOG.md`
- **No production source code, database schema, tests, CI workflow, or release signing configuration changed in this step.**
- **Flagged for follow-up:** Conditionalize `debugConfig` in `app/build.gradle.kts` (added during AI Studio import migration) before pushing to GitHub Actions, where `.gitignore`d `debug.keystore` is absent.

---

## Prior Baseline — Import Migration (2026-12-26)
- Added `debugConfig` signing block in `app/build.gradle.kts` pointing to `${rootDir}/debug.keystore` for AI Studio debug preview builds. Release signing configuration remained untouched.

## V1 Baseline (Prior to Phase 2)
- Version `1.0.0` (versionCode `1`), package `com.frostready.app`, offline SQLite checklist, supplies, maintenance records, ISO date validation (`DateValidationTest.kt`), Russian default and English (India) strings. See `docs/RELEASE_CHECKLIST.md` for V1 release gate history.
