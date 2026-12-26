# FrostReady — Privacy Data Inventory

**Effective date:** 2026-12-26  
**Application:** FrostReady (`com.frostready.app`), version `1.0.0`  
**Publisher:** Er. Tapan Jatakia  
**Scope:** Exact factual inventory of every persistent store, column, preference key, manifest permission, receiver, intent, and user-initiated export/import schema in FrostReady source code.

---

## 1. Local SQLite Database (`frostready.db`, schema version `3`)

- **Storage location:** Private Android app database sandbox (`Context.getDatabasePath("frostready.db")`).
- **Encryption status:** **NOT separately cipher-encrypted** by the application. Protected by the Android OS per-app sandbox and `android:allowBackup="false"`.
- **Reliability settings (`FrostDatabase.kt`):** Foreign keys enabled (`setForeignKeyConstraintsEnabled(true)`), WAL enabled with graceful rollback fallback, `PRAGMA quick_check(1)` startup health check, `dbLock` repository synchronization.

| Table | Columns | Retention / Limits |
|---|---|---|
| `tasks` | `id`, `title`, `category`, `due`, `done`, `description`, `subcategory`, `priority`, `notes`, `seed_key`, `linked_supply_id`, `linked_maintenance_id`, `created_at`, `updated_at`, `reminder_enabled` | Retained until user edits, deletes, clears local data, or uninstalls. |
| `supplies` | `id`, `title`, `quantity`, `quantity_value`, `unit`, `min_quantity`, `category`, `expiry_date`, `notes`, `created_at`, `updated_at`, `reminder_enabled` | Retained until user edits, deletes, clears local data, or uninstalls. |
| `maintenance` | `id`, `title`, `date`, `notes`, `category`, `due_date`, `completed_date`, `done`, `recurrence_days`, `seed_key`, `created_at`, `updated_at`, `reminder_enabled` | Retained until user edits, deletes, clears local data, or uninstalls. |
| `activity_log` | `id`, `entity_type`, `entity_id`, `action`, `summary`, `timestamp` | Automatically capped at the most recent **200 entries** inside `SqliteFrostRepository`. |
| `meta` | `key` (PRIMARY KEY), `value` | Internal migration/seed flag table (not cleared by user record reset). |
| `reminder_state` | `reminder_key`, `entity_type`, `entity_id`, `scheduled_trigger_ms`, `last_notified_date`, `last_notified_at`, `cancelled` | Deduplication/reconciliation ledger; stale keys pruned automatically and cleared by **Clear all local data**. |

---

## 2. Private SharedPreferences (`Context.MODE_PRIVATE`)

| File name | Keys | Purpose |
|---|---|---|
| `frostready_prefs` | `theme_mode`, `winter_theme_id`, `locale_mode`, `onboarding_completed` | Stores appearance mode, selected winter theme (20 options), locale (`en-IN`, `ru-RU`, or `system`), and onboarding completion flag. |
| `frostready_reminders` | `reminders_enabled`, `upcoming_days_before`, `expiry_days_before`, `daily_check_hour`, `daily_check_minute`, `permission_prompted` | Stores local reminder toggle, lead-time thresholds, daily check window, and API 33+ permission prompt history. |

*Note:* **Clear all local data** deletes all user records (`tasks`, `supplies`, `maintenance`, `activity_log`, `reminder_state`) and cancels active alarms/notifications, while keeping display preferences (`theme_mode`, `winter_theme_id`, `locale_mode`) intact so the UI does not reset unexpectedly. Uninstalling the app removes both the SQLite database and both SharedPreferences files.

---

## 3. Android Permissions & Backup Rules

- **`AndroidManifest.xml` permissions (2 total):**
  1. `android.permission.POST_NOTIFICATIONS` — Optional runtime permission (Android 13+) for displaying local reminder notifications.
  2. `android.permission.RECEIVE_BOOT_COMPLETED` — Install-time permission used to reschedule local reminders after device restart.
- **Explicitly absent permissions:** `INTERNET`, `ACCESS_NETWORK_STATE`, `READ_EXTERNAL_STORAGE`, `WRITE_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`, `SCHEDULE_EXACT_ALARM`, `USE_EXACT_ALARM`, `ACCESS_FINE_LOCATION`, `CAMERA`, `RECORD_AUDIO`, `READ_CONTACTS`.
- **Automatic backup exclusion:**
  - `android:allowBackup="false"` in `AndroidManifest.xml`.
  - `res/xml/data_extraction_rules.xml` explicitly excludes `database`, `sharedpref`, and `file` domains under both `<cloud-backup>` and `<device-transfer>`.

---

## 4. Broadcast Receivers & External Intents

| Component / Action | Exported / Direction | Purpose |
|---|---|---|
| `ReminderReceiver` | `exported="false"` (internal) | Triggered by `AlarmManager.setWindow` (30-minute inexact window) with `FLAG_IMMUTABLE` intent to reconcile local reminders. |
| `ReminderBootAndTimeReceiver` | `exported="true"` (allowlisted actions only) | Listens strictly to `BOOT_COMPLETED`, `TIME_SET`, `TIMEZONE_CHANGED`, `DATE_CHANGED`, and `MY_PACKAGE_REPLACED` to reschedule local reminders. |
| `NotificationHelper` channels | OS notification system | Channels `frostready_due_reminders` & `frostready_overdue_alerts`, `VISIBILITY_PRIVATE`, summary cap >3 items, explicit internal deep-link intents stripped on read. |
| `ACTION_CREATE_DOCUMENT` (SAF) | User-initiated | Lets the user pick where to save a plain-text, unencrypted UTF-8 JSON backup (`frostready-backup-YYYY-MM-DD.json`). Zero storage permissions required. |
| `ACTION_OPEN_DOCUMENT` (SAF) | User-initiated | Lets the user pick a previously exported JSON backup to validate, preview counts, and **Merge** or double-confirmed **Replace**. |
| `ACTION_SEND` (optional post-export) | User-initiated chooser | Offered only after saving a backup; passes the saved document URI with `FLAG_GRANT_READ_URI_PERMISSION` and warns the user that the receiving app is outside FrostReady’s control. |
| `ACTION_VIEW` (`mailto:`, `tel:`, `https://`) | User-initiated publisher links | Strictly allowlisted to `mailto:`, `tel:`, and `https://` schemes in Privacy Policy & About screens; wrapped in safe `try/catch`. |

---

## 5. Manual JSON Backup Format (`LocalBackupManager.kt`)

- **Format identifier:** `"frostready_backup"`, `schemaVersion: 1`.
- **Encoding & security:** Plain-text **unencrypted** UTF-8 JSON (`MAX_IMPORT_BYTES = 5 MB` import cap).
- **Top-level fields:** `format`, `schemaVersion`, `appVersion`, `dbVersion`, `exportedAtEpochMs`, `exportedAtIso`, `tasks[]`, `supplies[]`, `maintenance[]`, `activityLog[]` (up to 200 entries), `preferences`, `reminderSettings`.
- **Never transmitted automatically:** FrostReady never reads, uploads, or deletes previously exported files outside the app’s private sandbox.

---

## 6. Third-Party SDKs, Networking & Diagnostics

- **Runtime networking libraries:** **None.** Zero `http://`/`https://` API calls (only XML namespace URIs and user-tapped publisher link URI), zero `HttpURLConnection`, zero `OkHttp`, zero `Retrofit`, zero `Socket`.
- **Analytics / ads / crash SDKs:** **None.** Zero Firebase, zero AdMob, zero trackers, zero advertising IDs.
- **Diagnostic logging:** Zero `android.util.Log.*` statements writing user record contents.
