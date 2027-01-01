# FrostReady — Privacy Policy Validation Report

**Validated on:** 2026-12-31  
**Target:** In-app Privacy Policy (`Settings → Privacy Policy` and `Settings → About → Privacy Policy`) across `values/strings.xml`, `values-en-rIN/strings.xml`, and `values-ru/strings.xml`.

---

## 1. Section-by-Section Evidence Mapping (All 20 Sections)

| # | String Keys | Required Topic | Code / Config Evidence | Honest / Verified? |
|---|---|---|---|---|
| Q&A | `privacy_question_title`, `privacy_question_answer` | *"How FrostReady stores, processes, and transmits your Data?"* | Private local storage, on-device processing, zero network transmission. | YES |
| 1 | `privacy_h1` / `privacy_p1` | Introduction | Package `com.frostready.app`, plain language for household users, reflects actual code. | YES |
| 2 | `privacy_h2` / `privacy_p2` | Application purpose | Offline household winter readiness without accounts or cloud. | YES |
| 3 | `privacy_h3` / `privacy_p3` | Data entered by users | Exact fields in `FrostDatabase.kt` & `FormDialogs.kt`; explains that free-text descriptions/notes may contain personal or sensitive information if voluntarily entered, advises users not to enter it unless essential, and reminds them to protect device access and exported/shared backups. | YES |
| 4 | `privacy_h4` / `privacy_p4` | Data stored locally | `frostready.db` v3 (`tasks`, `supplies`, `maintenance`, `activity_log`, `meta`, `reminder_state`) + `frostready_prefs` + `frostready_reminders`. | YES |
| 5 | `privacy_h5` / `privacy_p5` | How data is processed | `ReadinessCalculator.kt` (60/20/20 weights), search/filter, recurring maintenance, `LocaleHelper.kt`. | YES |
| 6 | `privacy_h6` / `privacy_p6` | Reminders & notifications | `ReminderScheduler.kt` (`AlarmManager.setWindow`, 30-min window, no exact alarm), `NotificationHelper.kt` (`VISIBILITY_PRIVATE`, internal deep links). Distinguishes OS display. | YES |
| 7 | `privacy_h7` / `privacy_p7` | How app settings are stored | `AppPreferencesStore.kt` (`frostready_prefs`) & `ReminderPreferences.kt` (`frostready_reminders`). | YES |
| 8 | `privacy_h8` / `privacy_p8` | Whether data is transmitted | No `INTERNET` permission, zero networking code; distinguishes OS services outside app control. | YES |
| 9 | `privacy_h9` / `privacy_p9` | Third parties | Zero third-party SDKs/servers; third-party apps only receive data on explicit user export/share. | YES |
| 10 | `privacy_h10` / `privacy_p10` | Analytics & advertising | Zero ads, ad IDs, analytics, crash trackers, or telemetry. | YES |
| 11 | `privacy_h11` / `privacy_p11` | Device permissions | `AndroidManifest.xml`: ONLY `POST_NOTIFICATIONS` and `RECEIVE_BOOT_COMPLETED`. | YES |
| 12 | `privacy_h12` / `privacy_p12` | Data export & sharing | `MainActivity.kt` SAF `ACTION_CREATE_DOCUMENT` + unencrypted JSON warning + optional `ACTION_SEND` chooser warning. | YES |
| 13 | `privacy_h13` / `privacy_p13` | Backup & restore behaviour | `allowBackup="false"`, `data_extraction_rules.xml`, SAF `ACTION_OPEN_DOCUMENT`, validation + preview counts, `Merge` or double-confirmed `Replace`. | YES |
| 14 | `privacy_h14` / `privacy_p14` | Data deletion | Individual delete + `DataManagement → Clear all local data` (double confirmation + reminder cancellation); states exported/shared files are **NOT** deleted. | YES |
| 15 | `privacy_h15` / `privacy_p15` | Data retention | Retained until edited/deleted/cleared/uninstalled; `activity_log` capped at 200 entries. | YES |
| 16 | `privacy_h16` / `privacy_p16` | Security safeguards | **Honest disclosure:** `frostready.db` is **NOT** separately cipher-encrypted; lists actual OS sandbox, `allowBackup=false`, non-exported `ReminderReceiver`, action allowlist, `FLAG_IMMUTABLE`, zero logging, parameterized queries. | YES |
| 17 | `privacy_h17` / `privacy_p17` | Children’s privacy | Distinguishes no automatic off-device transmission from user-directed export/share, which may carry user-entered notes to another app. | YES |
| 18 | `privacy_h18` / `privacy_p18` | User rights & control | Direct local inspect/edit/export/restore/toggle/erase controls. | YES |
| 19 | `privacy_h19` / `privacy_p19` | Policy changes | In-app effective date (`27 December 2026 • App version 1.0.0`) updated alongside future releases. | YES |
| 20 | `privacy_h20` / `privacy_p20` | Publisher & contact details | Exact Publisher (`Er. Tapan Jatakia`), Email (`cyber.litigation.advisor@gmail.com`), Telephone (`+91 9664332984`), Website/profile (`https://linktr.ee/ertapanjatakia`) with clickable buttons. | YES |

---

## 2. Consistency & Contradiction Checks

- **Zero fake encryption claims:** Both `privacy_p16` and `data_mgmt_summary_body` / `data_mgmt_export_warning_body` explicitly state that SQLite (`frostready.db`) and exported JSON backups are **NOT** encrypted.
- **Zero invented cloud/account/sync claims:** All 3 locales consistently report 100% offline storage and `allowBackup="false"`.
- **Publisher details placement in shipped v1.0.0:** The current in-app Privacy Policy and About screens use the Gmail publisher address in their contact actions. This is a legacy in-app implementation detail, not the repository's general App Developer & Support routing; the documentation policy reserves Gmail for Legal, Data Protection, Privacy, and Accessibility/WCAG matters.
- **Repository documentation contact routing:** `cyber.litigation.advisor@gmail.com` is reserved for Legal, Data Protection, Privacy, and Accessibility/WCAG matters. `ertapanjatakia@yandex.com` is the App Developer & Support contact. This is a documentation-routing rule; it does not claim that the shipped v1.0.0 in-app About screen has already been updated to show the separate support address.
- **External file deletion honesty:** Both `privacy_p14`, `privacy_storage_note`, and `data_mgmt_clear_*` explicitly state clearing app data or uninstalling does **NOT** delete previously exported/shared backup files.
- **Locale parity:** Verified programmatically via unit tests across `values/strings.xml`, `values-en-rIN/strings.xml`, and `values-ru/strings.xml`.
- **Export/share qualification:** The in-app policy now states that no records are sent automatically, while user-initiated backup export/share may move a file containing user-entered free text outside the app. This is consistent with the external Russian policy and the implemented SAF/share flow.
- **Effective-date alignment:** The in-app English and Russian policies now show 27 December 2026, matching the external Russian policy.
- **Physical-device verification note:** Manual SAF file-picker testing with third-party file managers/share targets on physical Android hardware remains **`NOT RUN`** (no emulator/ADB available in the cloud build container).
