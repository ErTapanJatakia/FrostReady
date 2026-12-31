# FrostReady V1 release checklist

**Application:** FrostReady (`com.frostready.app`)  
**Release:** V1 / version 1.0.0 / versionCode 1  
**Current source baseline:** `main` — `dabe931589ce796d65e0bc800318076e2dac6d49` (PR #14 CI remediation merged)  
**Last updated:** 31 December 2026

## 1. Previously inspected main-branch CI evidence — run #205

- **Workflow:** Android CI, run #205
- **Commit:** `d304e100602be2eb72f2e42c80606a00fb2cb0a8`
- **Run:** https://github.com/ErTapanJatakia/FrostReady/actions/runs/52900561767
- **Result:** **PASS** — build, unit tests, instrumentation compilation, signed release APK generation, signature verification, artifact uploads, and API 35 emulator instrumentation all completed successfully.
- **Jobs:** `build` — success; `instrumentation` — success.
- **Signed APK artifact:** `FrostReady-release-signed`, artifact ID `18303662177` (created 31 December 2026; expires 14 January 2027).

Run #205 supersedes the earlier run #199 emulator failure as a successful main-branch CI result; run #215 is the newer green main-branch baseline. The earlier run #199 failure remains documented as historical context, not a current main-branch failure. The run #205 APK was downloaded and independently inspected. Package/version, minSdk/targetSdk, signer fingerprint, file size and APK SHA-256 are recorded below.

## 2. Independently inspected signed APK evidence — run #205

- [x] Signed release APK generated.
- [x] CI signature verification passed.
- [x] Signer matched the pinned FrostReady release certificate.
- [x] Package/version verified: `com.frostready.app`, 1.0.0 / versionCode 1.
- [x] APK SHA-256 independently recorded.

| Check | Result |
|---|---|
| GitHub artifact | `FrostReady-release-signed` |
| Artifact ID | `18303662177` |
| APK size | 1,603,488 bytes |
| APK SHA-256 | `9058121dbecd60f2e948b3f60d8ea79d7c26eaa1c781016aafd3b304864abbc2` |
| Package/version | `com.frostready.app`, 1.0.0 / versionCode 1 |
| SDK | minSdk 23; targetSdk 35 |
| Signer SHA-256 | `20:D6:10:8C:9B:A3:CA:B4:8A:43:3D:CD:4B:1C:90:7B:B2:5C:D6:88:5B:6C:AA:E3:CD:26:97:EB:AB:16:3A:3B` |

The run #205 artifact expires from GitHub Actions on **14 January 2027**. The APK was downloaded to the working environment and its SHA-256 independently calculated. The compiled package/version and SDK metadata were inspected, and CI signature verification passed against the pinned release signer. Preserve this exact APK and checksum in the controlled release archive before expiry. Never commit the keystore or passwords. Run #205 is CI-green; run #199 remains historical infrastructure-failure evidence.

## 3. Automated test evidence and boundaries

- [x] Main run #205 build and unit-test task passed.
- [x] Instrumentation tests compiled.
- [x] Signed release APK generated and CI signature verification passed.
- [x] CI artifact uploads passed.
- [x] API 35 emulator instrumentation in run #205 passed.
- [x] Main run #189 previously passed API 35 emulator instrumentation as well.
- [x] Historical run #199 API 35 emulator instrumentation failed before tests executed; superseded by the successful run #205.
- [x] The committed `docs/ACCESSIBILITY_TEST_RESULTS.md` reports 64 automated tests passed, 0 failed and 0 skipped.

Main run #189 (commit `ec3836c142630a0687c8392b5a7cbe07bc1cc1c3`) previously passed both build and API 35 emulator instrumentation. Its APK checksum was `2bd39d5adb1592fc504e914075e1ab1a4111ae653ec9842de14b22dbdbba4916`. Do not conflate run #189's green instrumentation with run #199's later environment failure.

Automated tests and emulator success do not establish physical-device acceptance or external WCAG certification. WCAG 2.2 AA is an engineering design target and owner self-assessment only.

## 4. Owner physical acceptance

- [x] Owner-confirmed physical phone testing and physical accessibility checks passed for the signed release APK from run #189 (commit `ec3836c142630a0687c8392b5a7cbe07bc1cc1c3`).
- [ ] Focused Privacy Policy screen review on the run #205 candidate APK containing the PR #10 disclosure corrections.
- [ ] Tablet, landscape, rotation, split-screen and 200% text scaling on representative larger-screen hardware.
- [ ] Physical SAF export/import and third-party share-target validation.
- [ ] Notification-permission-denial and reminder lifecycle/recovery edge-case validation, if not covered by the recorded phone acceptance evidence.

The owner-confirmed run #189 phone assessment must not be generalized to a later build or untested tablet/larger-screen configurations. Do not request a broad repeat of the already-passed phone acceptance without a material app change or identified defect.

## 5. Privacy and RuStore data-safety readiness

- [x] Russian external privacy policy exists: `docs/PRIVACY_POLICY_RU.md`.
- [x] RuStore data-safety declaration worksheet exists: `docs/RUSTORE_DATA_SAFETY_DECLARATION.md`.
- [x] Privacy review records that SQLite and JSON exports are not application-encrypted.
- [x] User-directed backup export/share and free-text notes are disclosed in the external policy.
- [x] PR #10 in-app English/Russian privacy disclosure reconciliation merged at `d304e100602be2eb72f2e42c80606a00fb2cb0a8`; CI run #203 passed build and API 35 instrumentation.
- [ ] Public Russian privacy policy URL verified in a logged-out browser and entered in RuStore Console.
- [ ] RuStore Data Safety categories and answers compared with the exact final APK and submitted in Console.
- [ ] Russian privacy counsel review of applicable 152-FZ obligations and filing/notice requirements.

The declaration worksheet is not a submitted RuStore Console declaration. Engineering review is not legal sign-off. Do not claim public URL verification, legal clearance or Console submission until evidenced.

## 6. RuStore submission — pending

See [docs/RUSTORE_READINESS.md](RUSTORE_READINESS.md) for the detailed preflight assessment.

- [x] Signed APK and package/version metadata verified.
- [x] No INTERNET permission; only notification and boot receiver permissions declared.
- [x] In-app Russian privacy policy exists.
- [ ] Public Russian privacy policy link added to the RuStore app card.
- [ ] Data-safety declaration completed accurately in RuStore Console.
- [ ] Applicable Russian personal-data legal obligations reviewed.
- [ ] 512×512 listing icon validated against RuStore media requirements.
- [ ] Real phone screenshots prepared and validated.
- [ ] Horizontal tablet screenshots prepared and validated.
- [ ] Russian listing name/description/category/age rating/tags/contacts completed.
- [ ] Exact final signed APK uploaded and processed successfully by RuStore.
- [ ] Developer-guidelines check passed and moderation submission approved.

## 7. Repository and PR status at this update

- [x] PR #1 closed as superseded.
- [x] PR #2 migration instrumentation tests merged.
- [x] PR #3 release documentation synchronization merged.
- [x] PR #4 governance documents and README refresh merged.
- [x] PR #5 RuStore release preflight documentation merged.
- [x] PR #6 contact-routing documentation merged.
- [x] PR #7 privacy policy and RuStore data-safety documentation merged.
- [x] PR #8 readiness baseline correction merged.
- [ ] PR #9 run #201 — build passed; API 35 emulator instrumentation failed before tests executed (environment failure). PR remains held; its readiness baseline must be reconciled with run #205 before any merge.
- [x] PR #10 privacy disclosure reconciliation — merged; CI run #203 passed both required jobs.
- [ ] PR #11 documentation synchronization — controlled retry attempt 2 (workflow run #207) again failed API 35 instrumentation before tests executed; build passed. Diagnostics show Android Bluetooth system process SIGABRT and zero test cases executed. Treat as emulator infrastructure failure, not an app assertion. Do not retry again without a material runner/system-image change.

## 8. Release decision

**Current decision: HOLD — NOT READY FOR STORE SUBMISSION.**

Main CI run #215 is green, including API 35 emulator instrumentation and signed APK generation. Run #205 remains the latest APK with full independent package, SDK and signer inspection recorded in this checklist. The PR #10 privacy reconciliation is merged. PR #11's separate run #207 retry failed before tests executed, and PR #9 remains held. Remaining gates include preserving the already-verified run #205 APK in the controlled release archive, focused in-app privacy-screen review, larger-screen and selected physical edge-case validation, public privacy URL verification, RuStore Console declaration, Russian legal review, listing assets/metadata, and RuStore processing/moderation.


## 9. Latest main-branch CI evidence — run #215

**Workflow:** [Android CI run #215](https://github.com/ErTapanJatakia/FrostReady/actions/runs/52921029687)  
**Commit:** `dabe931589ce796d65e0bc800318076e2dac6d49`  
**Result:** PASS — build, unit tests, instrumentation compilation, signed release APK generation, CI signature verification, artifact uploads and API 35 emulator instrumentation all passed. The instrumentation runner used verified KVM hardware acceleration and the configured Bluetooth isolation.

| Run #215 artifact field | Verified value |
|---|---|
| Artifact | `FrostReady-release-signed` |
| Artifact ID | `18311506895` |
| APK size after extraction | 1,603,486 bytes |
| APK SHA-256 | `db26b6f960be25f2178acc3476df92da0a29907eec3ae30b56e8e3018dbf98a6` |
| Artifact expiry | 14 January 2027 |

The run #215 APK was downloaded from the workflow artifact and its SHA-256 was independently calculated. GitHub Actions reports successful `apksigner verify --verbose` and pinned-certificate verification for this build. The package/version and SDK configuration are unchanged in the workflow source; the run #205 APK remains the last build whose compiled manifest and signer certificate were independently inspected in this working record. Preserve the run #215 APK and checksum before artifact expiry. Release remains **HOLD** pending the privacy, legal, RuStore Console and listing gates below.


## 10. Latest main-branch CI evidence — run #219 (31 December 2026)

**Workflow:** [Android CI run #219](https://github.com/ErTapanJatakia/FrostReady/actions/runs/52924828471)  
**Commit:** `585d61eb2825f62446c2760756fae85d10faa870`  
**Result:** PASS — build, unit tests, instrumentation-test compilation, signed release APK generation, APK signature verification, API 35 emulator instrumentation and artifact uploads completed successfully. KVM hardware acceleration and Bluetooth isolation were part of the passing instrumentation workflow.

| Run #219 artifact field | Verified value |
|---|---|
| Artifact | `FrostReady-release-signed` |
| Artifact ID | `18312798518` |
| APK size after extraction | 1,603,495 bytes |
| APK SHA-256 | `e7ae6e57bdd6bd9d7ea17a6c1636b476f235918eedcefd38d88df79498d12bf1` |
| Artifact expiry | 14 January 2027 |

The APK was downloaded from the workflow artifact and its SHA-256 independently calculated. CI signature verification against the repository's pinned release certificate passed. In the current working record, run #205 remains the last APK whose compiled package/version, SDK metadata and signer fingerprint were independently inspected; do not imply those fields were independently re-decoded from run #219. The run #219 APK is the latest CI-green signed candidate, not a RuStore-approved release. Preserve the artifact and checksum before expiry.

The run #219 test report records **64/64 unit tests passed and 2/2 API 35 instrumentation tests passed**, with zero failures, errors or skips. The two emulator tests cover fresh database creation and v1-to-v3 migration. This current result supersedes older run #215 references as the latest main-branch CI baseline; earlier failures remain historical diagnostics only.

**Release decision remains HOLD.** Public logged-out privacy URL verification, RuStore Console declaration, Russian privacy counsel review, store listing/media, focused in-app privacy-screen review and remaining larger-screen/selected physical edge-case validation are still outstanding.
