# FrostReady — RuStore V1 readiness assessment

**Assessment date:** 27 December 2026  
**Application:** FrostReady (`com.frostready.app`)  
**Release:** 1.0.0 / versionCode 1  
**Source of truth for this readiness update:** `main`, commit `77bc858fba0a6720edeb041a49535b0499af42c4` (PR #8 merged; includes the PR #7 privacy-policy and RuStore data-safety documentation updates).

## Executive decision

**Status: NOT READY TO SUBMIT.** The current signed APK from main CI run #189 passes automated build and signature verification. Package/version and APK checksum are recorded below; the exact #189 artifact should be retained from GitHub Actions. Store submission remains blocked by missing verified store media, RuStore Console entry of the reviewed data-safety declaration, public policy URL verification, Russian privacy legal review, and listing completion. The owner has confirmed physical phone testing and physical accessibility checks passed for the tested build. No RuStore upload, moderation submission, or publication is evidenced.

## 1. Artifact identity and integrity

| Check | Result | Evidence |
|---|---|---|
| GitHub Actions main run #189 | PASS | [Workflow run](https://github.com/ErTapanJatakia/FrostReady/actions/runs/52091188785) |
| Build job | PASS | Debug build, unit-test task, instrumentation compilation, release build |
| API 35 emulator instrumentation | PASS | 2 instrumentation tests passed in run #189 |
| Signed release APK artifact | PASS | `FrostReady-release-signed`, artifact ID `17968803026` |
| APK size | PASS | 1,602,368 bytes (about 1.53 MiB) |
| Package ID | PASS | `com.frostready.app` |
| Version | PASS | `1.0.0`, versionCode `1` |
| SDK | PASS | minSdk 23, targetSdk 35, compileSdk 35 |
| Declared permissions | PASS | `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED` only |
| Internet permission | PASS | No `INTERNET` permission in compiled manifest |
| Android backup | PASS | `allowBackup=false`; database, shared preferences and files excluded from backup/device transfer |
| CI APK signature verification | PASS | Run #189 `apksigner verify --verbose` step succeeded |
| Independent signer certificate inspection | PASS (run #185 baseline) | Previously inspected certificate matches the pinned CI fingerprint; run #189 CI signature verification passed |
| Physical phone install/runtime acceptance | PASS | Owner confirmed physical testing passed for the tested build |

**APK SHA-256 (run #189):** `2bd39d5adb1592fc504e914075e1ab1a4111ae653ec9842de14b22dbdbba4916`

**Release signer SHA-256 fingerprint:** `20D6108C9BA3CAB48A433DCD4B1C907BB25CD6885B6CAAE3CD2697EBAB163A3B`

The signer fingerprint matches the value pinned in `.github/workflows/android.yml`. Keep the release keystore and passwords private and retain secure backups. Every future update must use the same package and signing identity unless a deliberate store key migration is planned.

Artifact retention is temporary: run #189 artifacts expire on **10 January 2027**. Preserve the signed APK and its checksum in the controlled release archive before expiry.

## 2. RuStore technical requirements

RuStore currently accepts signed APK or AAB files. For APK submission, the first version must be signed, use a unique package name, and be a configured/tested build. The published file limit is 5 GB. The FrostReady APK is well below that limit and has a verified signature. See [RuStore publication instructions](https://www.rustore.ru/help/en/developers/publishing-and-verifying-apps/app-publication).

- [x] Signed APK generated.
- [x] Package ID and version confirmed from compiled manifest.
- [x] APK size below RuStore maximum.
- [ ] Upload the exact final APK to RuStore Console and wait for file processing/validation.
- [ ] Confirm app card, package identity, signer, supported device type and version metadata in Console.
- [ ] Submit for moderation only after all listing and compliance fields are complete.

Do not upload a debug APK. Use only the `FrostReady-release-signed` artifact.

## 3. Privacy and data-safety declaration

The compiled manifest declares only notification and boot-completed permissions. The app has no Internet permission. The repository's privacy inventory documents local SQLite and preferences, local reminders, no analytics/ads SDKs, disabled Android backup, and user-initiated unencrypted JSON export.

RuStore requires a data-types/categories declaration for each version. Its documentation describes the declaration as user data collected and/or transferred by the app. Review the Console's exact choices carefully: FrostReady stores user-entered task, supply, maintenance and notes content locally, and keeps a capped local activity log, but does not transmit those records off-device. Do not declare data as shared or remotely transmitted when it is not. If the Console asks for locally collected/user-generated content, declare the applicable categories accurately rather than selecting “no data” by assumption.

- [x] In-app privacy policy exists in Russian and English.
- [x] Russian policy source reflects the actual offline architecture and clearly discloses that SQLite and exported JSON are not separately encrypted.
- [x] No account creation or account-deletion flow is required by current product architecture.
- [ ] Add a stable public link to the Russian privacy policy in the RuStore app card.
- [ ] Verify the linked policy is publicly reachable and matches the APK's in-app policy.
- [x] Engineering review completed; recommended RuStore categories and field-by-field answers documented in [RuStore Data Safety Declaration](RUSTORE_DATA_SAFETY_DECLARATION.md).
- [x] Russian privacy policy reviewed and clarified in [Privacy Policy Review](PRIVACY_POLICY_REVIEW.md).
- [ ] Enter and save the reviewed declaration in RuStore Console; explicitly account for user-initiated JSON backup sharing.
- [ ] Obtain Russian privacy counsel sign-off on operator status, lawful basis, notification, localisation and other formalities applicable to the actual deployment. This engineering assessment is not a legal compliance opinion.

Reviewed Russian policy: [docs/PRIVACY_POLICY_RU.md](PRIVACY_POLICY_RU.md). Proposed stable app-card URL after merge: `https://github.com/ErTapanJatakia/FrostReady/blob/main/docs/PRIVACY_POLICY_RU.md`.

Official references: [RuStore data categories](https://www.rustore.ru/help/en/developers/publishing-and-verifying-apps/app-publication/new-version-app/declare-app-permissions/data-categories), [permission declaration](https://www.rustore.ru/help/en/developers/publishing-and-verifying-apps/app-publication/new-version-app/declare-app-permissions/how-to-declare-permissions), and [moderation rules — privacy](https://www.rustore.ru/help/developers/publishing-and-verifying-apps/requirement-apps).

## 4. Store listing and creative assets

RuStore's current requirements include an app icon of 512×512 px, PNG/JPG, up to 3 MB, with full background fill. Phone screenshots may be up to 2160×3840 px and 3 MB each; tablet screenshots must be horizontal and up to 5 MB each. Screenshots must show actual current app functionality, avoid Android/system UI and misleading claims, and use Russian or English text. See [RuStore media requirements](https://www.rustore.ru/help/developers/publishing-and-verifying-apps/requirement-apps).

Repository audit found no committed RuStore screenshot set. The app's branding and launcher icon source assets exist, but the store-ready 512×512 listing icon has not yet been independently measured/approved.

- [ ] Export and inspect the final 512×512 listing icon; compare it with the installed launcher icon.
- [ ] Capture real, current in-app screenshots on supported devices. Do not use mockups or render screens that do not exist in the shipped APK.
- [ ] Prepare vertical phone screenshots and horizontal tablet screenshots consistent with the app's actual supported orientations.
- [ ] Check every image's dimensions, format, file size, readability, localization and feature accuracy.
- [ ] Prepare Russian app description, short description, category, search tags, age rating and “What's new” text.
- [ ] Ensure app name and store metadata accurately describe FrostReady and avoid unsupported claims.
- [ ] Provide the App Developer & Support contact in the store listing: `ertapanjatakia@yandex.com`.
- [ ] Keep Legal / Data Protection / Privacy enquiries directed to `cyber.litigation.advisor@gmail.com` in the privacy policy and relevant legal disclosures.

Listing content should be based on the shipped v1.0.0 build. RuStore's current app card rules cover name, descriptions, category, age rating, icon, screenshots and developer contacts. Do not invent certifications or claim independent WCAG certification: the app's WCAG 2.2 AA status is an engineering design target/self-assessment only.

## 5. Functional and accessibility acceptance

- [x] Automated unit tests: 64 passed, 0 failed in run #189.
- [x] API 35 SQLite instrumentation: 2 passed in run #189 (fresh database and v1-to-v3 migration).
- [x] Owner-confirmed physical phone testing completed for the tested build (do not repeat unless a material build change or defect requires focused retest).
- [ ] Verify core tasks, supplies, maintenance, readiness calculations, reminders, reboot/time-change recovery, data export/import and persistence.
- [ ] Verify notification permission denial and normal operation without notifications.
- [x] Owner-confirmed physical accessibility checks completed on the tested phone build. Additional OEM/tablet coverage remains separate.
- [ ] Complete tablet/landscape layout and readability acceptance.
- [ ] Recheck SAF export/import and third-party share behaviour on physical hardware.

Automated tests and emulator execution do not establish physical-device acceptance or external WCAG conformance.

## 6. Submission gate

FrostReady can be submitted only when all of the following are true:

1. The exact final signed APK is preserved and successfully processed by RuStore Console.
2. Owner physical-device acceptance and accessibility checks are recorded.
3. Store icon and actual UI screenshots pass image and content checks.
4. Russian listing metadata and contact details are complete.
5. Privacy policy is publicly linked in the app card and accessible in-app.
6. Data-safety declarations and any applicable legal formalities are reviewed and completed.
7. RuStore's developer-guidelines check passes.

**Current release decision: HOLD — do not submit for moderation yet.**


## 7. Latest main-branch CI and release artifact update — run #199

**Workflow:** [Android CI run #199](https://github.com/ErTapanJatakia/FrostReady/actions/runs/52123623533)  
**Commit:** `77bc858fba0a6720edeb041a49535b0499af42c4`  
**Assessment:** Build/signing job PASS; API 35 emulator instrumentation job FAIL (environment failure; no test assertions executed).

The build job completed successfully, including debug build and unit-test task, instrumentation-test compilation, release keystore decoding, signed release APK generation, APK signature verification and artifact uploads.

The emulator job did not execute any test cases. Its XML reports `tests="0"`, `failures="0"`, `errors="0"` and reports that the instrumentation process crashed. The captured emulator logs show repeated Android Bluetooth system-process aborts (`com.android.bluetooth`, `bt_stack_manage`, SIGABRT) and system-service instability. UTP confirms that the app and test APKs installed and the instrumentation driver was invoked, but no test result was produced. The additional-test-output directory permission warning is secondary and does not explain the Bluetooth aborts.

This is consistent with the earlier emulator/system-image infrastructure failure in main run #197. PR run #198 passed the API 35 emulator job on the same workflow, so the evidence does not establish a reproducible FrostReady application defect. Do not change app code or make speculative workflow changes based on this failure. Keep the emulator result marked **environment failure / tests not executed**, and investigate the runner/system-image configuration only if a repeatable failure persists.

### Run #199 release artifact identity

| Check | Result |
|---|---|
| Signed APK artifact | `FrostReady-release-signed` |
| GitHub artifact ID | `17982470112` |
| Artifact archive SHA-256 | Not recorded; omitted because the archive digest was not independently verified. |
| APK size | 1,602,375 bytes |
| APK SHA-256 | `933bc946ee43e6e6dc03aa40a13838298769edf9580af48ae89b1fabdb7c1e12` |
| Package/version | `com.frostready.app`, 1.0.0 / versionCode 1 |
| CI signature verification | PASS |
| Release certificate fingerprint | `20:D6:10:8C:9B:A3:CA:B4:8A:43:3D:CD:4B:1C:90:7B:B2:5C:D6:88:5B:6C:AA:E3:CD:26:97:EB:AB:16:3A:3B` |

The run #199 artifact was downloaded and its APK SHA-256 independently calculated. The certificate fingerprint matches the previously pinned FrostReady release signer. The emulator failure does not invalidate the successful build/signing job, but the run as a whole is **not CI-green**. Preserve the APK and checksum in the controlled release archive before the GitHub artifact expires on 10 January 2027.

**Release decision remains HOLD.** The fresh signed APK is a build candidate, not an emulator-fully-validated or store-approved release. Existing owner-confirmed physical phone and accessibility acceptance remains recorded for the tested build; no new physical retest is inferred from this CI run.
