# FrostReady — Privacy Policy Review & Data Safety Assessment

**Review date:** 1 January 2027  
**App:** FrostReady, com.frostready.app, version 1.0.0 / versionCode 1  
**Scope:** Russian public privacy policy, in-app policy evidence report, privacy data inventory, Android manifest and data-extraction rules, and RuStore's published data-safety guidance.

## 1. Review outcome

**Engineering review: PASS WITH DISCLOSURES.** The policy is materially consistent with the documented offline-first architecture. The Russian policy has been clarified to enumerate local user-generated content, app-interaction history, processing purposes, the user-initiated Android share flow, retention, deletion limitations and the absence of application-level encryption.

**Legal sign-off: NOT PROVIDED.** This review does not determine whether Er Tapan Jatakia is a personal-data operator under every relevant scenario, whether a Roskomnadzor notification is required, what lawful basis applies to personal data users may type into notes, or whether additional Russian-law formalities apply. Those questions require review by qualified Russian privacy counsel before publication/submission.

**RuStore declaration: READY AS A WORKSHEET, NOT YET SUBMITTED.** Recommended categories are Other user-generated content, App interactions, and Files and docs. The Files and docs classification is included because FrostReady both creates a user-selected JSON backup document and opens a user-selected backup document through Android's Storage Access Framework (SAF). Console answers and the explicit user-initiated share behaviour are documented in docs/RUSTORE_DATA_SAFETY_DECLARATION.md.

## 2. Verified implementation facts

| Topic | Finding | Evidence |
|---|---|---|
| Network access | No INTERNET permission in source manifest | app/src/main/AndroidManifest.xml |
| Declared permissions | POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED only | app/src/main/AndroidManifest.xml |
| Local database | SQLite frostready.db, app-private | docs/PRIVACY_DATA_INVENTORY.md |
| User-generated content | Tasks, supplies, maintenance and free-text notes | Inventory tables and in-app policy validation |
| App interactions | Local activity log, latest 200 actions | activity_log table / repository inventory |
| Preferences | Private SharedPreferences for themes, locale and reminder settings | docs/PRIVACY_DATA_INVENTORY.md |
| Reminders | Local, inexact AlarmManager scheduling; no exact-alarm permission | ReminderScheduler.kt and manifest |
| Automatic backup | Disabled; database, preferences and files excluded | Manifest and data_extraction_rules.xml |
| User export | JSON through Android SAF; plain-text and unencrypted | docs/PRIVACY_DATA_INVENTORY.md |
| Manual share | Android share chooser can pass exported backup to a user-selected app | docs/PRIVACY_DATA_INVENTORY.md |
| Third-party SDKs | No ads, analytics, crash reporting or telemetry SDKs documented | docs/PRIVACY_DATA_INVENTORY.md |
| Encryption | SQLite and JSON export are not separately encrypted by FrostReady | Inventory, README and in-app policy validation |

## 3. Policy corrections completed in this review

The Russian policy now:
- identifies the exact data fields and local activity history handled by the app;
- explains the purposes for each processing activity;
- distinguishes local app processing from automatic off-device transmission;
- expressly describes user-initiated export and optional share to a selected Android app;
- states that exported backups may contain the same user-generated records and are plain-text, unencrypted JSON;
- clarifies retention, local deletion and the fact that exported copies are not remotely deleted;
- separates privacy/legal contact from general developer support contact.

The policy does not claim that SQLite is encrypted, that backups are encrypted, that the publisher remotely controls user records, or that FrostReady has a backend.

## 4. RuStore category recommendation

Declare:
1. **Other user-generated content** — user-created tasks, inventory/supply records, maintenance entries and free-text notes. The JSON backup contains copies of this user-generated content.
2. **App interactions** — the local capped activity log of add/edit/complete/delete actions.
3. **Files and docs** — the app creates a JSON backup document at a location chosen by the user and opens a backup document selected by the user through Android's Storage Access Framework. This category covers the user-selected document/file interaction; it does not mean FrostReady scans directories, enumerates unrelated files, or requests broad storage access.

Do not declare location, contacts, photos, videos, audio, financial, health, messages, calendar, installed apps, device IDs, account identifiers or persistent search history on the evidence reviewed.

Classify both **Other user-generated content** and **Files and docs**. These describe different aspects of the same user-controlled backup flow: the JSON payload contains the user's records (user-generated content), while the backup is a document that FrostReady creates or opens only after the user selects a destination or source through SAF (Files and docs). This is a narrow, user-mediated document interaction, not broad file-system access: FrostReady does not scan directories, enumerate unrelated documents, or request broad storage permissions. The live Console's exact wording must still be checked when entering the declaration.

For data sharing, disclose the optional Android system share flow: the user may explicitly select a target application to receive the exported backup. FrostReady does not send records automatically, does not choose recipients and has no remote server. If the Console's sharing field is ambiguous, resolve it against the live RuStore instructions rather than asserting “never shared”.

## 5. Important legal review questions — owner/counsel action required

Before RuStore moderation, obtain a documented answer to each:

- Who is the legally responsible personal-data operator/controller for each scenario: the app publisher, the device user, or both in different roles?
- Does the app publisher's role and distribution to Russian users trigger a Roskomnadzor operator-notification requirement or an applicable exemption?
- What lawful basis and user-facing notice are required if users voluntarily enter identifiable personal data about themselves or others in notes?
- Do Russian data-localisation requirements apply to any publisher-controlled processing? The reviewed app architecture stores records locally and has no publisher backend, but this alone is not a legal determination.
- Are any additional notices, consent wording, retention terms, or records of processing required for the publisher's actual business/legal status?
- Does the current Russian policy need a separate named postal address or other operator particulars for the publisher's specific status?

Do not invent a legal basis, assert an exemption, or claim that no filing is required without counsel's confirmation.

## 6. Public policy publication gate

Proposed URL after merge:

https://github.com/ErTapanJatakia/FrostReady/blob/main/docs/PRIVACY_POLICY_RU.md

The publisher must test the exact URL while logged out and paste it into the RuStore app card. The app already has an in-app privacy policy; its current v1.0.0 contact action uses the privacy Gmail address, which is appropriate for privacy enquiries. The repository documentation's Yandex address is for app support. No app UI contact change is part of this documentation review.

## 7. Final gate status

| Gate | Status |
|---|---|
| Technical data inventory reviewed | PASS |
| Russian privacy policy consistency review | PASS WITH DISCLOSURES |
| Honest encryption / backup disclosures | PASS |
| Recommended RuStore data categories prepared | PASS |
| User-initiated share flow disclosed | PASS |
| RuStore Console declaration entered and saved | PENDING — publisher account action |
| Public URL tested logged-out and entered in app card | PENDING — publisher action |
| Russian privacy counsel sign-off | PENDING — legal review |
| RuStore moderation | NOT SUBMITTED |

**Decision:** Engineering documents are prepared for owner/counsel review and Console entry. Do not represent this as legal approval or completed RuStore submission.


## 8. RuStore's actual User Data Safety taxonomy — official cross-check

RuStore's own developer documentation confirms that the Console has a **User Data Safety** section with two parts: sensitive permissions (shown when applicable) and data types/categories. The data-type declaration is required for every app version, regardless of whether sensitive permissions are present. RuStore asks developers to declare all user-data types collected and/or transferred by the app, including data sent by SDKs and data passed from a developer server to another app. The official taxonomy explicitly includes:
- **Other user-generated content** — content created by the user, including notes and open-ended responses.
- **App activity → App interactions** — information about how the user interacts with the app.
- **App activity → Other actions** — other in-app actions not covered by the listed interaction types.

For FrostReady, the recommended mapping remains **Other user-generated content** for task/supply/maintenance records and notes, plus **App interactions** for the local activity history. The app does not maintain a search-history feature. Do not add a category merely because a category exists; declare only what the implementation actually handles. Review the Console's automatically populated data-type list and correct it against the exact uploaded APK.

Official RuStore references:
- User Data Safety / permission declaration: https://www.rustore.ru/help/developers/publishing-and-verifying-apps/app-publication/new-version-app/declare-app-permissions/how-to-declare-permissions
- Data categories and types: https://www.rustore.ru/help/developers/publishing-and-verifying-apps/app-publication/new-version-app/declare-app-permissions/data-categories
- App requirements / privacy policy: https://www.rustore.ru/help/developers/publishing-and-verifying-apps/requirement-apps

## 9. Russian-law reference points for counsel (not a legal conclusion)

The current consolidated text of Federal Law No. 152-FZ should be checked as of the date the publisher actually submits the app. The following provisions are particularly relevant:
- **Article 22(1)** establishes advance notification to the authorised personal-data protection body as the general rule for a personal-data operator, subject to the exceptions in Article 22(2). Article 22(2)'s exceptions must be tested against the publisher's actual status and processing; an app's offline design alone does not establish an exemption.
- **Article 18(5)** restricts use of databases located outside the Russian Federation for specified operations when collecting personal data of Russian citizens, subject to statutory exceptions. The reviewed FrostReady build has no publisher-operated backend, but counsel should determine the implications for any user-device storage, the publisher's role and actual user flows; the app's offline architecture is not itself a blanket legal conclusion.
- **Article 18.1 and Article 19** concern operator obligations and security measures; counsel should assess what applies to the actual operator and processing model.

Reference texts:
- Federal Law No. 152-FZ, Article 22 (current consolidated text): https://www.consultant.ru/document/cons_doc_LAW_61801/d996966e22e1320c9de1ab82d9f6be12c3d9d765/
- Federal Law No. 152-FZ, Article 18: https://www.consultant.ru/document/cons_doc_LAW_61801/cbf4e15b7c330f9372e876cdf2bc928bad7950ef/
- Minцифры explanation on Article 18(5) amendments effective 1 July 2025: https://base.garant.ru/412474630/

These references do not replace a written opinion from Russian privacy counsel. In particular, this engineering review does not determine whether the publisher is the operator for data entered and stored solely on a user's device, whether the publisher must file a notification, or whether any localisation requirement applies to the actual arrangement.
