# FrostReady — RuStore User Data Safety Declaration (V1.0.0)

**Application:** FrostReady  
**Package:** com.frostready.app  
**Version:** 1.0.0 / versionCode 1  
**Status:** Prepared for entry into RuStore Console; not yet submitted.

## 1. Executive declaration

FrostReady is an offline-first household winter-readiness application. It stores user-created records and a limited local activity history on the device. It has no account system, remote backend, analytics, advertising, crash-reporting SDK, telemetry, or INTERNET permission.

**Do not declare “no data” without checking the Console's definitions.** The app does create and retain user-generated content and an activity history locally. Recommended conservative categories are listed below.

## 2. Recommended data categories

| RuStore category / data type | Declare? | What FrostReady handles | Purpose | Storage / transfer |
|---|---:|---|---|---|
| **Other user-generated content** | **YES** | User-created task, supply and maintenance records; free-text descriptions and notes; quantities, dates, categories and completion states; backup content derived from these records. | Core app functionality, readiness calculation, local reminders, backup/restore. | App-private SQLite on device. Not sent to publisher servers or SDKs. User may explicitly export/share a JSON backup through Android's system chooser. |
| **App activity → App interactions** | **YES** | Capped local activity log of actions such as adding, editing, completing and deleting records, including action/entity summary and timestamp. | Recent-activity screen and local app functionality. | Stored locally in SQLite; capped at 200 entries. Not sent to publisher servers or SDKs. |
| **App activity → In-app search history** | **NO** | Search is performed locally; no persistent search-history store is documented in the data inventory. | Not applicable. | No persistent search-history collection documented. |
| **Files and docs** | **YES — include for user-controlled backup files** | FrostReady creates a JSON backup file through `ACTION_CREATE_DOCUMENT` and reads a user-selected backup through `ACTION_OPEN_DOCUMENT`. It does not request broad file access or scan unrelated documents. | User-controlled backup, restore and optional share. | The user selects the source/destination through Android's Storage Access Framework. Backup contents are also user-generated content; this file/document access is a distinct data-type consideration. No automatic upload or publisher transfer occurs. |
| **Personal info, location, financial, health, contacts, photos/videos, audio, messages, calendar, installed apps, device IDs** | **NO** | No dedicated fields, permissions, SDKs or documented data flows for these categories. A user could voluntarily type identifying details into free-text notes; this possibility is disclosed in the policy and is not a dedicated collection feature. | Not applicable. | No dedicated collection or transfer. |

The categories **Other user-generated content** and **App interactions** remain applicable to the locally stored records and activity log. In addition, declare **Files and docs** conservatively because the app both creates a user backup document and opens a user-selected backup document through Android's Storage Access Framework. This does not mean the app scans the user's general file collection or has broad storage access. Do not declare personal-info subtypes merely because a user could type a name or other personal detail into an unrestricted note field; disclose that free-text possibility in the policy instead.

## 3. Collection, storage, and sharing answers

Use these answers wherever the Console offers equivalent questions:

| Console question / concept | Recommended answer | Explanation |
|---|---|---|
| Does the app collect or access user data? | **Yes — locally** | User-created records and app-interaction history are written to the app-private SQLite database. |
| Is data transmitted off the device automatically? | **No** | No INTERNET permission, networking stack, remote API, analytics, advertising or telemetry SDK is present in the documented v1.0.0 build. |
| Is data shared with the developer / publisher? | **No** | The publisher has no backend or remote access to local records. |
| Is data shared with third parties? | **Only on explicit user action** | Android's system share chooser can pass an exported backup to a user-selected app/recipient. This is not automatic collection or background sharing. |
| Is data encrypted in transit? | **Not applicable to app-operated network transmission** | FrostReady does not transmit user records over a network. Do not claim transport encryption for the user-selected external share flow. |
| Is data encrypted at rest by the app? | **No** | SQLite is not separately cipher-encrypted. It relies on Android app sandboxing. JSON exports are plain-text UTF-8 and unencrypted. |
| Can the user delete data? | **Yes, locally** | Individual records can be deleted; Clear all local data clears user records; uninstall removes private app data. Previously exported/shared copies are not deleted. |
| Is data required? | **User-generated content is optional** | The user chooses what records to create. The app does not require account/profile data. |
| Retention | **Until user deletion / clear / uninstall** | Activity history is capped at 200 records; reminder-state entries are reconciled/pruned as required. |

**Console nuance:** If RuStore offers a binary “shared / not shared” field with no way to describe user-initiated sharing, do not silently choose “not shared” without checking the current help text. Record the optional Android ACTION_SEND flow for a user-created backup and disclose it in the policy. The user selects the receiving application; FrostReady does not choose recipients or transmit in the background.

## 4. Permission declaration

The source manifest is documented as declaring exactly:

| Android permission | Purpose | Declaration note |
|---|---|---|
| POST_NOTIFICATIONS | Optional local reminders on Android 13+ | Used only for local task/supply/maintenance reminders. |
| RECEIVE_BOOT_COMPLETED | Reconcile local reminder schedules after device restart | Used only to restore local reminder scheduling. |

The manifest does **not** declare INTERNET, location, contacts, camera, microphone, media, storage, exact-alarm or account permissions. Re-check the exact uploaded APK's merged manifest before making the final declaration. RuStore may display only permissions it classifies as sensitive/dangerous; do not invent a sensitive-permission entry if the Console does not request one.

## 5. SDKs, advertising, payments, and remote services

- Advertising SDKs: none documented.
- Analytics / attribution SDKs: none documented.
- Crash-reporting / telemetry SDKs: none documented.
- Remote backend / account service / cloud sync: none.
- Payment / billing SDK: none documented.
- Third-party SDK data transmission: none documented.

If dependencies or build variants change before submission, re-run the dependency and merged-manifest audit. This declaration is specific to the reviewed v1.0.0 source/build and must not be copied blindly to a future version.

## 6. Privacy policy URL for the RuStore app card

Proposed public Russian policy URL:

https://github.com/ErTapanJatakia/FrostReady/blob/main/docs/PRIVACY_POLICY_RU.md

Before entering it in Console:
1. Confirm the PR containing the reviewed policy is merged to main.
2. Open the URL in a logged-out/private browser and confirm the full Russian policy loads without authentication.
3. Confirm policy date, version, package, publisher and contact details match the APK and store listing.
4. Ensure the same policy remains reachable from inside the app.

## 7. Evidence and limits

Source evidence:
- app/src/main/AndroidManifest.xml — two declared permissions; no INTERNET; allowBackup=false.
- app/src/main/res/xml/data_extraction_rules.xml — database, shared preferences and files excluded from cloud backup and device transfer.
- docs/PRIVACY_DATA_INVENTORY.md — SQLite tables, preferences, reminder ledger, SAF export/import, SDK/network inventory.
- docs/PRIVACY_POLICY_VALIDATION.md — in-app policy evidence mapping and identified contact/UI distinction.
- docs/PRIVACY_POLICY_RU.md — user-facing Russian policy.

This file is an engineering declaration worksheet, not a completed RuStore Console submission receipt or formal legal opinion. The AI Russian privacy/legal-risk assessment is recorded in [RUSSIAN_PRIVACY_LEGAL_REVIEW.md](RUSSIAN_PRIVACY_LEGAL_REVIEW.md). The publisher must complete the human-review decisions listed there and confirm the live Console's exact category wording before submitting for moderation. A separate external-counsel sign-off is not a project workflow requirement.


## 8. Official RuStore guidance cross-check

RuStore's official User Data Safety instructions confirm that:
- the Console section has **Sensitive permissions** and **Data types and categories**;
- the sensitive-permissions section appears only if the app has permissions RuStore classifies as sensitive/dangerous;
- the data-types section is present for all app versions, regardless of permission type;
- developers must declare user data collected and/or transferred by the app, including data sent via included libraries/SDKs.

Official references:
- How to declare app permissions: https://www.rustore.ru/help/developers/publishing-and-verifying-apps/app-publication/new-version-app/declare-app-permissions/how-to-declare-permissions
- Data types and categories: https://www.rustore.ru/help/developers/publishing-and-verifying-apps/app-publication/new-version-app/declare-app-permissions/data-categories

When opening the version form, inspect the Console's auto-populated data types and compare them with the actual APK. The current source manifest has no location, contacts, camera, microphone or media permission, but the data-type declaration still requires manual review for user-entered content and local activity records.

## 9. Russian-law references — see the AI legal-risk assessment; not a formal legal opinion

- Federal Law No. 152-FZ, Article 3 (operator definition), Article 9 (consent), Article 14 (data-subject rights), Articles 18 and 18.1 (collection, localisation, transparency and safeguards), and Article 22 (notification and exceptions). See RUSSIAN_PRIVACY_LEGAL_REVIEW.md for the analysis and source links.
- Federal Law No. 152-FZ, Article 18(5), current wording as amended by Federal Law No. 459-FZ of 28 December 2026: the localisation restriction remains, with the additional exception for cases established by presidential decrees. The amendment took effect on publication and applies to earlier legal relationships. The publisher must not assume an exemption; the AI legal-risk assessment explains the amendment and the limited relevance to FrostReady. https://www.consultant.ru/document/cons_doc_LAW_61801/cbf4e15b7c330f9372e876cdf2bc928bad7950ef/
- Federal Law No. 459-FZ of 28 December 2026, Articles 4 and 7: https://www.consultant.ru/document/cons_doc_LAW_553087/

The app has no publisher-operated backend in the reviewed architecture. That fact does not, by itself, determine operator status, notification obligations, or the localisation analysis for data users may enter into free-text fields. Article 18(5) was amended on 28 December 2026 by Federal Law No. 459-FZ to add an exception for cases established by presidential decrees; no such decree is assumed or relied upon here. See [RUSSIAN_PRIVACY_LEGAL_REVIEW.md](RUSSIAN_PRIVACY_LEGAL_REVIEW.md) for the detailed assessment, unresolved owner decisions and policy corrections. The publisher is the human reviewer for this workflow; no external-counsel sign-off is represented.
