# FrostReady — RuStore V1 readiness assessment

**Assessment date:** 1 January 2027  
**Application:** FrostReady (`com.frostready.app`)  
**Release:** 1.0.0 / versionCode 1  
**Current source of truth:** `main`, commit `c94def9b86c75e5c899c67df10d9d9cb3fc30966` (PR #41 merged; see the current-main evidence addendum below). Historical sections retain their original run-specific baselines.

## Executive decision

**Status: NOT READY TO SUBMIT.** The current main commit is `c94def9b86c75e5c899c67df10d9d9cb3fc30966`; Android CI run `53080491370` passed 68 unit tests, 2 API 35 emulator instrumentation tests, release signing verification and artifact upload. The signed APK SHA-256 is recorded in the current-main evidence addendum below. The run #205 artifact remains the last build independently inspected in this historical record for package/version, SDK metadata and signer certificate; CI's later signature checks are not a substitute for a fresh independent manifest inspection. Store submission remains blocked by missing verified store media, RuStore Console entry of the reviewed data-safety declaration, public policy URL verification, publisher human review of the completed AI Russian privacy/legal-risk assessment and targeted policy corrections, together with listing completion. Earlier owner-confirmed physical phone/accessibility testing applies to the tested build and must not be represented as acceptance of every later artifact. No RuStore upload, moderation submission, or publication is evidenced.


## Current main-branch evidence — 1 January 2027

- **Main commit:** `c94def9b86c75e5c899c67df10d9d9cb3fc30966` (PR #41 merged).
- **Android CI run:** [53080491370](https://github.com/ErTapanJatakia/FrostReady/actions/runs/53080491370) — build and instrumentation jobs succeeded.
- **Automated results:** 68 unit tests passed; 2 API 35 instrumentation tests passed; zero failures, errors or skips. Release lint report contains zero issues.
- **Signed artifact:** `FrostReady-release-signed.zip`, artifact ID `18376659251`; extracted APK path in the working session: `/mnt/data/FrostReady-app-release.apk`.
- **Extracted APK size:** 1,659,783 bytes.
- **APK SHA-256:** `33530d7a1d7a8687ecee7d7ddba53ee310a43933d0c7778221801ec67bb2ffc2`.
- **CI verification:** release APK signature verification and package/SDK/permission verification steps passed in the workflow. This addendum does not claim an independent local re-decode of the current APK manifest or signer certificate beyond the recorded CI checks.

PR #41 was a lint, test-dependency, resource-cleanup and launcher-icon maintenance change; it did not intentionally change the app's data model, permission set, package identity, SDK baseline or privacy flows. The current signed artifact remains the candidate to use for any final store submission after the publisher's focused acceptance and console/legal gates are complete. The artifact is not a RuStore approval.


## 1. Artifact identity and integrity

| Check | Result | Evidence |
|---|---|---|
| GitHub Actions main run #205 | PASS | [Workflow run](https://github.com/ErTapanJatakia/FrostReady/actions/runs/52900561767) |
| Build job | PASS | Debug build, unit-test task, instrumentation compilation, release build |
| API 35 emulator instrumentation | PASS | API 35 instrumentation job passed in run #205 |
| Signed release APK artifact | PASS | `FrostReady-release-signed`, artifact ID `18303662177` |
| APK size | PASS | 1,603,488 bytes (about 1.53 MiB) |
| Package ID | PASS | `com.frostready.app` |
| Version | PASS | `1.0.0`, versionCode `1` |
| SDK | PASS | minSdk 23, targetSdk 35, compileSdk 35 |
| Declared permissions | PASS | `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED` only |
| Internet permission | PASS | No `INTERNET` permission in compiled manifest |
| Android backup | PASS | `allowBackup=false`; database, shared preferences and files excluded from backup/device transfer |
| CI APK signature verification | PASS | Run #205 `apksigner verify --verbose` step succeeded |
| Independent signer certificate inspection | PASS (run #205 APK) | Extracted signer fingerprint matches the pinned release certificate |
| Physical phone install/runtime acceptance | PASS | Owner confirmed physical testing passed for the tested build |

**APK SHA-256 (run #205):** `9058121dbecd60f2e948b3f60d8ea79d7c26eaa1c781016aafd3b304864abbc2`

**Release signer SHA-256 fingerprint:** `20D6108C9BA3CAB48A433DCD4B1C907BB25CD6885B6CAAE3CD2697EBAB163A3B`

The signer fingerprint matches the value pinned in `.github/workflows/android.yml`. Keep the release keystore and passwords private and retain secure backups. Every future update must use the same package and signing identity unless a deliberate store key migration is planned.

Artifact retention is temporary: run #205 artifacts expire on **14 January 2027**. Preserve the signed APK and its checksum in the controlled release archive before expiry.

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
- [x] Initial Russian privacy-policy engineering consistency review completed; AI legal-risk findings and targeted policy corrections are documented in [Privacy Policy Review](PRIVACY_POLICY_REVIEW.md) and [Russian Privacy Legal Review](RUSSIAN_PRIVACY_LEGAL_REVIEW.md). Publisher human review and final policy corrections remain pending.
- [ ] Enter and save the reviewed declaration in RuStore Console; explicitly account for user-initiated JSON backup sharing.
- [ ] Publisher to review and decide operator status, Article 6 legal basis, verified address and Article 22 notification position using docs/RUSSIAN_PRIVACY_LEGAL_REVIEW.md. This AI assessment is not a formal legal opinion.

Reviewed Russian policy: [docs/PRIVACY_POLICY_RU.md](PRIVACY_POLICY_RU.md). Proposed stable app-card URL after merge: `https://github.com/ErTapanJatakia/FrostReady/blob/main/docs/PRIVACY_POLICY_RU.md`.

Official references: [RuStore data categories](https://www.rustore.ru/help/en/developers/publishing-and-verifying-apps/app-publication/new-version-app/declare-app-permissions/data-categories), [permission declaration](https://www.rustore.ru/help/en/developers/publishing-and-verifying-apps/app-publication/new-version-app/declare-app-permissions/how-to-declare-permissions), and [moderation rules — privacy](https://www.rustore.ru/help/developers/publishing-and-verifying-apps/requirement-apps).

## 4. Store listing and creative assets

RuStore's current requirements include an app icon of 512×512 px, PNG/JPG, up to 3 MB, with full background fill. Phone screenshots are mandatory; at least 3 are required for each device type for which screenshots are uploaded. Separate tablet screenshots are optional, but if supplied, at least 3 are required. The Console supports vertical or horizontal orientation; it does not impose a tablet-only horizontal orientation. Phone screenshots may be up to 2160×3840 px and 3 MB each; tablet screenshots may be up to 5 MB each. The recommended aspect ratio is 16:9. Screenshots must show actual current app functionality and must not make misleading claims. See [RuStore publishing instructions — media files](https://www.rustore.ru/help/en/developers/publishing-and-verifying-apps/app-publication#media-files-for-the-catalog).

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

- [x] Automated unit tests: 64 passed, 0 failed in the committed accessibility test report; main run #205 unit-test task passed.
- [x] API 35 emulator instrumentation passed in main run #205. The earlier run #189 also passed its two SQLite instrumentation tests (fresh database and v1-to-v3 migration).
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


## 7. Previous main-branch evidence — run #205

**Workflow:** [Android CI run #205](https://github.com/ErTapanJatakia/FrostReady/actions/runs/52900561767)  
**Commit:** `d304e100602be2eb72f2e42c80606a00fb2cb0a8`  
**Result:** PASS — build, unit tests, API 35 emulator instrumentation, signed APK generation, signature verification and artifact upload all passed.

| Run #205 APK field | Verified value |
|---|---|
| Artifact | `FrostReady-release-signed` |
| Artifact ID | `18303662177` |
| APK size | 1,603,488 bytes |
| APK SHA-256 | `9058121dbecd60f2e948b3f60d8ea79d7c26eaa1c781016aafd3b304864abbc2` |
| Package/version | `com.frostready.app`, 1.0.0 / versionCode 1 |
| SDK | minSdk 23; targetSdk 35 |
| Signer SHA-256 fingerprint | `20:D6:10:8C:9B:A3:CA:B4:8A:43:3D:CD:4B:1C:90:7B:B2:5C:D6:88:5B:6C:AA:E3:CD:26:97:EB:AB:16:3A:3B` |

The APK was downloaded and its SHA-256 independently calculated. The package/version and SDK metadata were inspected. CI signature verification passed and the signer matches the pinned release certificate. Artifact expiry: **14 January 2027**.

## 8. Documentation PR instrumentation diagnostics

PR #11's workflow run #207 had a controlled retry (attempt 2). The build job passed, but API 35 instrumentation failed again before any test case executed. The report contained zero tests and the emulator logs showed a fatal abort in the Android Bluetooth system process (`com.android.bluetooth`, `bt_stack_manage`, SIGABRT). This is consistent with the earlier emulator infrastructure failures and does not establish an application test assertion failure. The single controlled retry is exhausted; do not repeat it without a material runner or system-image change.

PR #9 and PR #11 are closed as superseded. Their instrumentation failures occurred before test execution and were not application assertion failures. PR #12 and PR #13 are also closed as superseded; PR #14, #15 and #16 are merged. The corrected KVM/Bluetooth-isolated workflow subsequently passed on main. Run #221 is the current green baseline; run #205 remains the latest independently inspected APK baseline.

**Release decision remains HOLD.** RuStore Console entry, public logged-out policy URL verification, AI legal-risk review, final store media/listing and focused on-device privacy-screen review remain outstanding.


## 9. Latest main-branch CI evidence — run #215

**Workflow:** [Android CI run #215](https://github.com/ErTapanJatakia/FrostReady/actions/runs/52921029687)  
**Commit:** `dabe931589ce796d65e0bc800318076e2dac6d49`  
**Result:** PASS — build, unit tests, instrumentation compilation, signed APK generation, CI signature verification, artifact uploads and API 35 emulator instrumentation passed. KVM hardware acceleration was verified and Bluetooth was isolated before instrumentation.

| Run #215 artifact field | Verified value |
|---|---|
| Artifact | `FrostReady-release-signed` |
| Artifact ID | `18311506895` |
| APK size after extraction | 1,603,486 bytes |
| APK SHA-256 | `db26b6f960be25f2178acc3476df92da0a29907eec3ae30b56e8e3018dbf98a6` |
| Artifact expiry | 14 January 2027 |

The APK was downloaded and its SHA-256 independently calculated. CI's APK signature verification and pinned signer check passed. The run #205 artifact above remains the latest build whose compiled manifest and signer certificate were independently inspected in this working record. Preserve the run #215 APK before artifact expiry. Store submission remains on HOLD pending public privacy URL verification, RuStore Console declaration, publisher human review of the AI legal-risk assessment, final policy corrections, final store media/listing and focused privacy-screen review.


## 10. Latest main-branch CI evidence — run #219 (31 December 2026)

The current main-branch baseline is commit `585d61eb2825f62446c2760756fae85d10faa870`, validated by [Android CI run #219](https://github.com/ErTapanJatakia/FrostReady/actions/runs/52924828471). The run completed successfully: build, 64 unit tests, instrumentation-test compilation, signed release APK generation, signature verification, API 35 emulator instrumentation (2 tests), and artifact uploads all passed. KVM hardware acceleration and Bluetooth isolation were verified in the instrumentation job.

The signed APK artifact is `FrostReady-release-signed` (artifact ID `18312798518`), extracted size 1,603,495 bytes, SHA-256 `e7ae6e57bdd6bd9d7ea17a6c1636b476f235918eedcefd38d88df79498d12bf1`, with GitHub artifact expiry on 14 January 2027. The checksum was independently calculated after download. CI signature verification against the pinned certificate passed. Run #205 remains the latest APK independently inspected for compiled package/version, SDK metadata and signer fingerprint in this working record; do not conflate CI signature verification with that separate manifest inspection.

Run #219 is a historical successful signed build candidate and is superseded by run #221 as the latest main-branch CI evidence. It is not store approval. Older PR instrumentation crashes are historical, resolved CI-environment issues; the corrected KVM/Bluetooth-isolated workflow has passed on main.

**Release decision: HOLD.** The privacy URL still needs logged-out verification and app-card entry; the RuStore data-safety declaration still needs Console entry and save; publisher human review of the AI Russian privacy/legal-risk assessment, listing media/metadata, and focused in-app privacy-screen review remain outstanding. The declaration worksheet remains a worksheet, not a Console submission receipt.


## 11. Latest main-branch CI evidence — run #221 (31 December 2026)

The current main commit `83e41f14eb4a335eb6894d3874f7f06f9c6f8084` passed [Android CI run #221](https://github.com/ErTapanJatakia/FrostReady/actions/runs/52927470317). Build, 64 unit tests, instrumentation-test compilation, signed APK generation, CI signature verification, API 35 emulator instrumentation (2/2 tests), KVM verification and artifact uploads all passed.

| Run #221 signed APK field | Verified value |
|---|---|
| Artifact | `FrostReady-release-signed` |
| Artifact ID | `18313738238` |
| Extracted APK size | 1,603,492 bytes |
| APK SHA-256 | `df10507fa73365548691a36aebbcbdd277d3d039bf7a6482a4b70ad6c824c42d` |
| Artifact expiry | 14 January 2027 |

The APK was downloaded and its SHA-256 independently calculated. CI signature verification against the pinned release certificate passed. Run #205 remains the latest APK independently inspected for compiled package/version, SDK metadata and signer fingerprint in this working record; do not imply those fields were independently re-decoded from run #221. The artifact is the latest CI-green signed candidate, not RuStore approval.

**Release decision remains HOLD.** Public logged-out privacy URL verification, RuStore Console declaration and its backup-file classification, publisher human review of the Russian privacy/legal-risk assessment, store listing/media, focused in-app privacy-screen review, and remaining larger-screen/selected physical edge-case validation are outstanding.
