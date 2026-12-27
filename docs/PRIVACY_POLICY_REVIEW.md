# FrostReady — Privacy Policy Review & Data Safety Assessment

**Review date:** 27 December 2026  
**App:** FrostReady, com.frostready.app, version 1.0.0 / versionCode 1  
**Scope:** Russian public privacy policy, in-app policy evidence report, privacy data inventory, Android manifest and data-extraction rules, and RuStore's published data-safety guidance.

## 1. Review outcome

**Engineering review: PASS WITH DISCLOSURES.** The policy is materially consistent with the documented offline-first architecture. The Russian policy has been clarified to enumerate local user-generated content, app-interaction history, processing purposes, the user-initiated Android share flow, retention, deletion limitations and the absence of application-level encryption.

**Legal sign-off: NOT PROVIDED.** This review does not determine whether Er Tapan Jatakia is a personal-data operator under every relevant scenario, whether a Roskomnadzor notification is required, what lawful basis applies to personal data users may type into notes, or whether additional Russian-law formalities apply. Those questions require review by qualified Russian privacy counsel before publication/submission.

**RuStore declaration: READY AS A WORKSHEET, NOT YET SUBMITTED.** Recommended categories are Other user-generated content and App interactions. Console answers and the explicit user-initiated share behaviour are documented in docs/RUSTORE_DATA_SAFETY_DECLARATION.md.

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
1. **Other user-generated content** — user-created tasks, inventory/supply records, maintenance entries and free-text notes.
2. **App interactions** — the local capped activity log of add/edit/complete/delete actions.

Do not declare location, contacts, photos, videos, audio, financial, health, messages, calendar, installed apps, device IDs, account identifiers or persistent search history on the evidence reviewed.

The app-generated JSON backup is treated as user-generated content. It is not a reason by itself to declare broad access to user files/documents because the app uses Android's user-mediated document picker and does not scan arbitrary files. If the live RuStore Console defines app-created backup files differently, follow the Console's current definition and preserve this policy disclosure.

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
