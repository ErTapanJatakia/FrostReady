# FrostReady — Technical Architecture (Phase 2 Implemented State)

**Package:** `com.frostready.app` (debug builds add `.debug`)  
**Platform:** Android (`minSdk = 23`, `targetSdk = 35`, `compileSdk = 35`)  
**Language & Toolchain:** Kotlin `2.1.10`, AGP `8.9.2`, Java 17 bytecode, core library desugaring `2.1.5` (`java.time.*` on API 23+)  
**Runtime Footprint:** Zero third-party runtime dependencies; strictly offline-first (no `INTERNET` permission, no backend, no analytics, no ads)

---

## 1. Module & Package Architecture (`37` Source Files)

```text
app/src/main/java/com/frostready/app/
├── MainActivity.kt                        // Edge-to-edge host Activity, live font-scale & accessibility context wrapper, SAF backup picker, dialogs & state coordination
├── core/
│   ├── DateValidation.kt                  // Preserves internal fun isValidIsoDate() contract + DateUtils
│   ├── AppExecutors.kt                    // Background single-thread executor + main-thread Handler callbacks
│   ├── AppPreferencesStore.kt             // SharedPreferences (`frostready_prefs`): theme, locale, text scale (50–200%), readability/focus/canvas/motion prefs
│   └── LocaleHelper.kt                    // Runtime en-IN/ru-RU/System wrapping, single-pass fontScale override, dynamic seed_key labels, localized dates/numbers
├── domain/
│   ├── model/Models.kt                    // ReadinessCategory (12), MaintenanceCategory (8), TaskPriority, SupplyUnit (11), WinterTask, SupplyItem, MaintenanceRecord, AppResult, DashboardSnapshot
│   ├── validation/FormValidators.kt       // Pure validation helpers (title/date/numeric/comma-decimal/recurrence/duplicate checks)
│   └── service/ReadinessCalculator.kt     // Weighted pillar scoring (Tasks 60%, Maintenance 20%, Inventory 20%) + recurrence math
├── data/
│   ├── db/FrostDatabase.kt                // SQLiteOpenHelper (`frostready.db` v3): WAL, FK on, PRAGMA quick_check(1), v1->v2->v3 additive migrations
│   ├── db/StarterCatalog.kt               // Idempotent 24 starter winter tasks across 12 categories (`default_task_1..24`)
│   ├── repository/FrostRepository.kt      // Thread-safe `dbLock` CRUD, search/filter, linked-ref cleanup, 200-cap activity_log, backup/clear
│   └── backup/LocalBackupManager.kt       // Schema-versioned plain-text UTF-8 JSON export/import codec (`5 MB` import guard)
├── reminders/
│   ├── ReminderModels.kt                  // ReminderSettings, ReminderItem, ReminderKind, ReconciliationSummary
│   ├── ReminderPreferences.kt             // SharedPreferences (`frostready_reminders`)
│   ├── ReminderPlanner.kt                 // Pure future-only task/maintenance/expiry planner (same-day and overdue items excluded) + multi-timezone / DST next-trigger math
│   ├── ReminderScheduler.kt               // AndroidAlarmScheduler (`AlarmManager.setWindow`, 30m inexact), ReminderLedgerDao, ReminderReconciler
│   ├── NotificationHelper.kt              // API 26+ channels, VISIBILITY_PRIVATE, summary cap (>3), FLAG_IMMUTABLE deep links
│   ├── ReminderReceiver.kt                // Non-exported internal alarm receiver
│   └── ReminderBootAndTimeReceiver.kt     // Allowlisted boot, time, timezone, date & package-replaced reconciliation receiver
└── ui/
    ├── FormDialogs.kt                     // Theme-aware CRUD dialogs with assertive top errorBanner & field focus jumps
    ├── ResourceLabels.kt                  // Localized category/priority/unit/status/plural helpers
    ├── accessibility/A11yHelper.kt        // Reduced motion, headings, polite/assertive live regions, labelFor, button/selected semantics
    ├── navigation/ScreenRoute.kt          // 23 type-safe ScreenRoute destinations + back-stack state serialization
    ├── theme/
    │   ├── FrostTheme.kt                  // ThemeMode + FrostVisualConfig tokens, high-visibility focus drawables
    │   ├── WinterThemeCatalog.kt          // 20 distinct Russian winter themes with verified contrast tokens
    │   └── CamoPatternDrawable.kt         // Subtle geometric camo canvas backgrounds for 4 camo themes
    ├── components/
    │   ├── FrostUi.kt                     // 48dp+ cards, buttons, chips, progress bars, responsive pair stacking & WrapLayout
    │   ├── NavigationChrome.kt            // TopBar (with A11Y shortcut), compact BottomNav (<600dp), tablet NavigationRail (>=600dp)
    │   ├── WindowInsetsHelper.kt          // System bars, display cutouts & IME single-layer edge-to-edge padding
    │   └── ReadinessRingView.kt           // Custom Canvas circular gauge with explicit percentage accessibility description
    └── screens/
        ├── ScreenContext.kt               // AppScreenState, ScreenActions, ScreenRenderContext
        ├── EntryScreens.kt                // Splash (5s max cap, early exit, reduced-motion text) & 4-step Onboarding (bottom badge)
        ├── DashboardAndOverviewScreens.kt // Dashboard, ReadinessOverview, Categories (12), ProgressStats
        ├── ChecklistAndTaskScreens.kt     // Checklist filters/search + TaskDetail
        ├── InventoryAndMaintenanceScreens.kt // Inventory/Detail + Maintenance/Detail
        ├── SearchScreen.kt                // Cross-entity global Search with polite live result count
        └── SettingsAndInfoScreens.kt      // Settings, Accessibility Settings, Reminders, 20-Theme Gallery (live preview), Language, 20-Section Privacy Policy, Data Management, Accessibility Statement, About, Help
```

---

## 2. SQLite Persistence & Migrations (`frostready.db`, Version `3`)

- **Strict non-destructive rule:** Tables are never dropped in `onUpgrade`; every upgrade uses `PRAGMA table_info` + `ALTER TABLE ADD COLUMN` inside atomic transactions (`beginTransaction()` / `setTransactionSuccessful()`).
- **Schema evolution:**
  - **v1 → v2:** Preserves original columns (`due`, `quantity`, `date`) and all user rows; adds descriptions, subcategories, priorities, notes, `seed_key`, cross-links (`linked_supply_id`, `linked_maintenance_id`), numeric `quantity_value`/`min_quantity`, `expiry_date`, maintenance categories/`due_date`/`completed_date`/`done`/`recurrence_days`, indexes, `activity_log` (capped at 200 rows), and `meta`.
  - **v2 → v3:** Adds `reminder_enabled` columns and `reminder_state` ledger table + index for duplicate notification suppression and lifecycle reconciliation.
- **Honest security boundary:** `frostready.db` uses standard Android private-sandbox SQLite and is **not separately cipher-encrypted**. Protected by OS sandbox isolation, parameterized queries, `dbLock` synchronization, `android:allowBackup="false"`, and `res/xml/data_extraction_rules.xml`.

---

## 3. Offline Reminders & Play-Policy Alignment

- Uses `AlarmManager.setWindow` (30-minute flexible window) — zero `SCHEDULE_EXACT_ALARM` or `USE_EXACT_ALARM`.
- Only two manifest permissions: `POST_NOTIFICATIONS` (API 33+ runtime flow) and `RECEIVE_BOOT_COMPLETED`.
- Broadcast receivers separate internal `ReminderReceiver` (`exported="false"`) from `ReminderBootAndTimeReceiver` (strictly checks `ALLOWED_ACTIONS`).
- Notification posting errors in `ReminderReconciler` are isolated per item so ledger reconciliation and active counts remain accurate.

---

## 4. UI, Localization & Accessibility Architecture

- **23 screens** rendered declaratively in modular Kotlin View hierarchies with a centered `720dp` tablet reading column (`NavigationRail` at `≥600dp`), API 35 `WindowInsets` padding, and `OnBackInvokedCallback` + `onBackPressed` back handling.
- **20 distinct winter themes** in Light, Dark, and High-Contrast modes (`FrostTheme` + `WinterThemeCatalog`), with live interactive draft preview (**Apply**, **Cancel**, **Reset to default**).
- **`en-IN` default** across `values/strings.xml`, `values-en-rIN/strings.xml`, and `AppPreferencesStore`, with complete **`ru-RU`** translation (`values-ru/strings.xml`) and `<plurals>` parity enforced by automated tests.
- **WCAG 2.2 Level AA conformance architecture** (`ScreenRoute.AccessibilitySettings`, `A11yHelper`, `50%–200%` text scaling, `>=48dp` interactive targets, `labelFor`, `(Required)`/`(Optional)`, headings, pane titles, live regions, explicit contrast checks across all 20 themes) by owner **Er. Tapan Jatakia — WCAG Auditor** (completed assessment attributed to the qualified WCAG Auditor).

---

## 5. Privacy & Local Data Management

- **Zero network transmission:** Zero `INTERNET` permission, zero networking libraries, zero third-party SDKs, zero analytics/ads, zero `android.util.Log` calls on user data.
- **SAF Backup & Restore (`LocalBackupManager`):** Uses `ACTION_CREATE_DOCUMENT` and `ACTION_OPEN_DOCUMENT` (zero storage permissions). Displays unencrypted plain-text notice before export, optional chooser warning on `ACTION_SEND`, validation + record count preview before restore (`Merge` or double-confirmed `Replace`), and double confirmation for **Clear all local data**.
