<p align="center">
  <img src="app/branding/FrostReady_Logo.png" alt="FrostReady — Warm Hearth Shield logo" width="180" />
</p>

<h1 align="center">FrostReady</h1>

<p align="center"><strong>Prepare your home. Stay warm. Be winter-ready.</strong></p>

<p align="center">
  <em>An offline-first Android companion for household winter readiness, supplies, maintenance, and local reminders.</em>
</p>

<p align="center">
  <img alt="Platform" src="https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white" />
  <img alt="Language" src="https://img.shields.io/badge/language-Kotlin-7F52FF?logo=kotlin&logoColor=white" />
  <img alt="Offline first" src="https://img.shields.io/badge/design-offline--first-0A3558" />
  <img alt="Locales" src="https://img.shields.io/badge/locales-en--IN%20%7C%20ru--RU-4F708F" />
  <img alt="Version" src="https://img.shields.io/badge/version-1.0.0-ECA436" />
</p>

---

## What is FrostReady?

FrostReady is a household winter-preparedness and cold-weather readiness manager for Android. It helps people organise practical preparation work before and during winter: tasks, heating and home maintenance, insulation, supplies, due dates, and reminders.

The product is designed around a simple principle: **your household readiness records stay on your device**. FrostReady does not require an account, cloud synchronisation, advertising, analytics, or an internet connection for its documented core functionality.

> **Project status:** V1 implementation and automated CI verification are in place. The current release line is 1.0.0. Physical-device acceptance, accessibility hardware checks, and final RuStore submission readiness remain separate release gates. See the [Release Checklist](docs/RELEASE_CHECKLIST.md).

## At a glance

| | |
|---|---|
| **Application ID** | `com.frostready.app` |
| **Version** | 1.0.0 · versionCode 1 |
| **Android support** | minSdk 23 · targetSdk 35 · compileSdk 35 |
| **Implementation** | Kotlin · Android SDK Views · SQLite |
| **Languages** | English (India) and Russian |
| **Data model** | Local SQLite database, schema version 3 |
| **Distribution status** | Not yet declared published; RuStore readiness is a Phase 3 gate |

## Features

### Household readiness planning
- **12 winter-readiness categories** covering home preparation, heating, insulation and draughts, windows and doors, plumbing, electrical preparedness, emergency supplies, winter clothing, vehicle preparedness, outdoor property, food and water, and safety planning.
- Starter task catalogue with priorities, due dates, descriptions, notes, subcategories, search, filters, and task-to-supply / task-to-maintenance links.
- Add, edit, complete, and delete workflows with confirmation for destructive actions.

### Supplies and inventory
- Track quantities, units, minimum stock thresholds, categories, notes, and expiry dates.
- Derived states include in stock, low stock, out of stock, expiring soon, and expired.
- Supports decimal quantity parsing for both dot and Russian comma conventions.

### Maintenance and recurring work
- Organise heating and household maintenance records by category.
- Track due dates, completion dates, and recurring schedules.
- Completing recurring maintenance advances the next cycle.

### Readiness overview
- Weighted readiness summary across tasks (60%), maintenance (20%), and supplies (20%).
- Pillar breakdown, overdue and due-soon counts, progress indicators, global search, and a recent activity timeline (capped at 200 entries).

### Local reminders
- On-device reminder planning and Android notifications.
- Battery-conscious inexact/windowed alarm scheduling; FrostReady does not request exact-alarm permissions.
- Duplicate suppression and reconciliation when records change.
- Recovery/reconciliation after reboot, date or time changes, time-zone changes, and app updates.
- Notification delivery remains subject to Android notification permission, OS scheduling, battery management, and device-manufacturer behaviour; exact delivery times are not guaranteed.

### Themes and languages
- **20 winter-inspired themes**, including Russian winter, nature, architecture, and subtle camouflage palettes.
- Light, Dark, Follow system, and High-Contrast presentation modes.
- Runtime language selection for English (India) (`en-IN`), Russian (`ru-RU`), or system language.
- Localized dates, numbers, quantities, and plural forms.

### Accessibility controls
- In-app text scaling from **50% to 200% in 5% increments**.
- Respect-larger-system-text option, preview, and reset.
- High Contrast, Increased Text Readability, Enhanced Focus Indicators, Simplified Solid Canvas, and Reduced Motion controls.
- Accessible labels, headings, control roles/states, focus handling, form validation announcements, and textual alternatives for readiness/progress information.
- Accessibility Settings can be reached from multiple app entry points.

**Accessibility statement:** WCAG 2.2 Level AA is an engineering design target and owner self-assessment, not independent certification or externally verified conformance. Physical TalkBack, Switch Access, keyboard, and real-display checks remain tracked separately in the [Accessibility documentation](ACCESSIBILITY.md).

## Privacy and data handling

FrostReady is built to operate locally:

- No `INTERNET` permission is declared in the app manifest.
- No account, cloud sync, advertising, analytics, or telemetry service is part of the documented app architecture.
- Household records are stored in the app-private SQLite database (`frostready.db`, schema V3) and private preferences.
- Android automatic backup is disabled through the app manifest and data-extraction rules.
- Notification permission is requested only for local notifications on Android versions that require it; boot permission supports local reminder recovery.
- Backup export and restore are user-initiated through Android's Storage Access Framework.

**Important security and privacy limitation:** the SQLite database is **not separately encrypted by FrostReady**. It relies on Android's app-private sandbox. Exported JSON backups are plain-text, unencrypted UTF-8 files; users choose where to save or share them. Do not store or share an exported backup without considering its contents and destination.

See [Privacy Data Inventory](docs/PRIVACY_DATA_INVENTORY.md), [Privacy Policy Validation](docs/PRIVACY_POLICY_VALIDATION.md), and [Security Policy](SECURITY.md).

## Visual identity

The FrostReady identity is built around the “Warm Hearth Shield”: a winter home protected by a shield, with an amber hearth representing warmth and household resilience.

- Master logo: [`app/branding/FrostReady_Logo.png`](app/branding/FrostReady_Logo.png)
- Selected WCAG target badge asset: [`app/branding/WCAG-2._2-AA-Blue.png`](app/branding/WCAG-2._2-AA-Blue.png)
- Visual specifications: [Brand Identity Guidelines](docs/BRAND_IDENTITY.md)

## Build and test

### Requirements
- JDK 17
- Android SDK 35 and Android Build Tools 35
- Git and the repository's Gradle wrapper

### Build the debug APK

```bash
git clone https://github.com/ErTapanJatakia/FrostReady.git
cd FrostReady
./gradlew --no-daemon :app:assembleDebug
```

The debug application uses the configured debug application ID suffix: `com.frostready.app.debug`.

### Run automated tests

```bash
# JVM / Robolectric unit tests
./gradlew --no-daemon :app:testDebugUnitTest

# Compile Android instrumentation tests
./gradlew --no-daemon :app:assembleDebugAndroidTest

# Execute instrumentation tests on a connected API 35 emulator/device
./gradlew --no-daemon :app:connectedDebugAndroidTest

# Main verification tasks
./gradlew --no-daemon :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest
```

Use the Gradle wrapper rather than a separately installed Gradle version. Production signing is configured through protected CI secrets; never commit keystores, passwords, aliases, or private signing material.

## Verification snapshot

The latest documented main-branch verification is:

- **Main CI run #176:** [successful workflow](https://github.com/ErTapanJatakia/FrostReady/actions/runs/52012889499) on commit `8456fe24f15e13b1e6e0cd3a8f46ee370951ea4c`.
- Debug assembly, instrumentation APK compilation, JVM/Robolectric unit-test task, production-signed APK assembly, APK signature verification, pinned SHA-256 signer fingerprint comparison, and artifact uploads passed.
- API 35 x86_64 emulator migration instrumentation passed on the merged main commit. The V1-to-V3 SQLite migration tests verify preservation of task, supply, and maintenance records, schema/backfill behaviour, indexes, foreign-key enforcement, database health, and persistence after reopening.
- The committed test report records 64 unit/Robolectric tests passed, 0 failed, and 0 skipped. CI independently confirms the test task completed successfully; consult the test report for the detailed suite breakdown.
- Physical-device acceptance and assistive-technology hardware verification are **not implied** by CI success.

Evidence and detailed status:
- [Test Results](docs/TEST_RESULTS.md)
- [CI/CD Status](docs/CI_CD_STATUS.md)
- [Release Checklist](docs/RELEASE_CHECKLIST.md)
- [Accessibility Test Results](docs/ACCESSIBILITY_TEST_RESULTS.md)

## Repository guide

| File | Purpose |
|---|---|
| [LICENSE](LICENSE) | All Rights Reserved notice and permitted-use boundary |
| [SECURITY.md](SECURITY.md) | Vulnerability reporting and security scope |
| [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) | Community behaviour and enforcement |
| [CONTRIBUTING.md](CONTRIBUTING.md) | Project guardrails, build, test, and contribution workflow |
| [ACCESSIBILITY.md](ACCESSIBILITY.md) | Accessibility statement, implemented features, and known verification limits |
| [docs/](docs/) | Architecture, privacy, accessibility, brand, testing, CI, and release documentation |

## Roadmap and release gates

The project roadmap separates implementation from release acceptance:

1. **Baseline and handoff:** repository inventory, architecture, and engineering baseline.
2. **Complete implementation:** application features, local persistence, reminders, UI, localization, accessibility, automated tests, and CI.
3. **Final release gates:** production artifact integrity and RuStore readiness assessment.

The current automated engineering baseline is green. Remaining release work is deliberately not hidden: owner physical-device acceptance, notification behaviour on hardware, physical accessibility checks, and final RuStore listing/policy/upload review remain open. The app must not be described as published or store-ready until those gates are completed and documented.

## Contact and project ownership

Use the contact channel that matches the subject of your enquiry:

**Project:** FrostReady  
**Publisher / maintainer:** Er. Tapan Jatakia  
**App Developer & Support:** [ertapanjatakia@yandex.com](mailto:ertapanjatakia@yandex.com)  
**Legal, Data Protection & Privacy:** [cyber.litigation.advisor@gmail.com](mailto:cyber.litigation.advisor@gmail.com)  
**Accessibility / WCAG:** [cyber.litigation.advisor@gmail.com](mailto:cyber.litigation.advisor@gmail.com)  
**Portfolio:** [linktr.ee/ertapanjatakia](https://linktr.ee/ertapanjatakia)  
**Repository:** [github.com/ErTapanJatakia/FrostReady](https://github.com/ErTapanJatakia/FrostReady)

---

<p align="center"><strong>FrostReady — Prepare your home. Stay warm. Be winter-ready.</strong></p>

<p align="center">All Rights Reserved.</p>
