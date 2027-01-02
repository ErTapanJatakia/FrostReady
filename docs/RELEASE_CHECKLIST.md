# FrostReady V1 release checklist

**Application:** FrostReady (`com.frostready.app`)  
**Release:** V1 / version 1.0.0 / versionCode 1  
**Current source baseline:** `main` — `7b444ca676a24a4be80d4e4018f787ae363c1957` (PR #48 merged; Android CI run `53245497316` passed)  
**Last updated:** 2 January 2027

## 1. Previously inspected main-branch CI evidence — run #205

- **Workflow:** Android CI, run #205
- **Commit:** `d304e100602be2eb72f2e42c80606a00fb2cb0a8`
- **Run:** https://github.com/ErTapanJatakia/FrostReady/actions/runs/52900561767
- **Result:** **PASS** — build, unit tests, instrumentation compilation, signed release APK generation, signature verification, artifact uploads, and API 35 emulator instrumentation all completed successfully.
- **Jobs:** `build` — success; `instrumentation` — success.
- **Signed APK artifact:** `FrostReady-release-signed`, artifact ID `18303662177` (created 31 December 2026; expires 14 January 2027).

Run #205 supersedes the earlier run #199 emulator failure as a successful main-branch CI result; run #221 is the latest green main-branch baseline. The earlier run #199 failure remains documented as historical context, not a current main-branch failure. The run #205 APK was downloaded and independently inspected. Package/version, minSdk/targetSdk, signer fingerprint, file size and APK SHA-256 are recorded below.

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

Automated tests and emulator success do not replace the owner’s final-candidate physical-device acceptance. WCAG 2.2 Level AA conformance has been declared following the completed assessment by Er. Tapan Jatakia, Chartered Engineer and qualified WCAG Auditor.

## 4. Owner physical acceptance

- [x] Owner-confirmed physical phone testing and physical accessibility checks passed for the signed release APK from run #189 (commit `ec3836c142630a0687c8392b5a7cbe07bc1cc1c3`).
- [ ] Focused Privacy Policy screen review on the latest run #221 signed candidate APK containing the PR #10 disclosure corrections.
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
- [ ] Publisher human review of the AI Russian privacy/legal-risk assessment in docs/RUSSIAN_PRIVACY_LEGAL_REVIEW.md; confirm operator status, Article 6 legal basis, address and any Article 22 notification.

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
- [x] PRs #2–#8 merged (migration tests, release/governance documentation, RuStore preflight, contact routing, privacy/data-safety documentation and readiness baseline).
- [x] PR #9 closed as superseded; its run #201 emulator failure was pre-test infrastructure failure and its documentation was replaced by the consolidated reconciliation.
- [x] PR #10 privacy disclosure reconciliation merged; CI run #203 passed.
- [x] PR #11 closed as superseded after its controlled retry failed before tests executed; no further blind retries.
- [x] PR #12 closed as superseded by the reconciled documentation baseline.
- [x] PR #13 closed as superseded by the CI remediation in PR #14.
- [x] PR #14 CI Bluetooth isolation and KVM runner remediation merged; main run #214 passed instrumentation.
- [x] PR #15 documentation reconciliation merged after run #218 passed.
- [x] PR #16 documentation reconciliation merged after run #220 passed.

## 8. Release decision

**Current decision: HOLD — NOT READY FOR STORE SUBMISSION.**

Main CI run #221 on the current main commit passed build, unit tests, instrumentation-test compilation, signed APK generation, CI signature verification and API 35 emulator instrumentation. The run #205 APK remains the last artifact independently inspected for compiled package/version, SDK metadata and signer fingerprint in this working record. Runs #215 and #219 are retained as historical successful candidates; run #221 is the latest CI-green signed candidate.

Remaining gates include focused in-app privacy-screen review on the latest candidate, larger-screen and selected physical edge-case validation, public logged-out privacy URL verification, RuStore Console declaration and classification, publisher human review of the AI Russian privacy/legal-risk assessment, final policy corrections, listing assets/metadata, and RuStore processing/moderation. Historical PR #9/#11 instrumentation failures were pre-test environment failures and the affected PRs are closed as superseded; the corrected KVM/Bluetooth-isolated workflow has since passed.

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


## 10. Latest main-branch CI evidence — run #221 (31 December 2026)

**Workflow:** [Android CI run #221](https://github.com/ErTapanJatakia/FrostReady/actions/runs/52927470317)  
**Commit:** `83e41f14eb4a335eb6894d3874f7f06f9c6f8084`  
**Result:** PASS — build, unit tests, instrumentation-test compilation, signed release APK generation, CI signature verification, API 35 emulator instrumentation and artifact uploads completed successfully. KVM hardware acceleration and Bluetooth isolation were verified in the instrumentation workflow.

| Run #221 artifact field | Verified value |
|---|---|
| Artifact | `FrostReady-release-signed` |
| Artifact ID | `18313738238` |
| APK size after extraction | 1,603,492 bytes |
| APK SHA-256 | `df10507fa73365548691a36aebbcbdd277d3d039bf7a6482a4b70ad6c824c42d` |
| Artifact expiry | 14 January 2027 |

The run #221 APK was downloaded from the GitHub Actions artifact and its SHA-256 independently calculated. The workflow's APK signature verification against the repository's pinned release certificate passed. In this working record, run #205 remains the last APK whose compiled package/version, SDK metadata and signer fingerprint were independently inspected; do not imply those fields were independently re-decoded from run #221. Preserve the run #221 APK and checksum in the controlled release archive before artifact expiry.

The run #221 test reports confirm **64/64 unit tests passed and 2/2 API 35 instrumentation tests passed**, with zero failures, errors or skips. The two emulator tests cover fresh database creation and v1-to-v3 migration. The run #221 signed APK is the latest CI-green candidate, not a RuStore-approved release.

**Release decision remains HOLD.** Public logged-out privacy URL verification, RuStore Console declaration, publisher human review of the AI Russian privacy/legal-risk assessment, store listing/media, focused in-app privacy-screen review and outstanding larger-screen/selected physical edge-case validation remain open.

## 12. Current main-branch evidence — 1 January 2027

- **Current main commit:** `c94def9b86c75e5c899c67df10d9d9cb3fc30966` (PR #41 merged).
- **Android CI:** [run 53080491370](https://github.com/ErTapanJatakia/FrostReady/actions/runs/53080491370) — build and instrumentation jobs succeeded.
- **Tests:** 68 unit tests and 2 API 35 instrumentation tests passed; zero failures, errors or skips.
- **Release lint:** zero warnings and zero errors in the parsed release lint report.
- **Signed artifact:** `FrostReady-release-signed.zip`, artifact ID `18376659251`.
- **Extracted APK size:** 1,659,783 bytes.
- **APK SHA-256:** `33530d7a1d7a8687ecee7d7ddba53ee310a43933d0c7778221801ec67bb2ffc2`.
- **CI checks:** signed release APK verification and package/SDK/permission verification passed.

This section supersedes the older run #221 entry as the current-main CI baseline. The older run-specific sections are retained as historical evidence. PR #41 was a maintenance/lint/test-resource change and did not intentionally alter the app's data model, permissions, package identity, SDK baseline or privacy flows. The current artifact is not RuStore approval. Focused owner acceptance of the current candidate, public policy URL verification, RuStore Console declaration, publisher legal-position decisions and final policy corrections, listing assets/metadata and moderation remain separate gates.



## 13. Current final-candidate build — 2 January 2027

**Workflow:** [Android CI run 53245497316](https://github.com/ErTapanJatakia/FrostReady/actions/runs/53245497316)  
**Source commit:** 7b444ca676a24a4be80d4e4018f787ae363c1957 (PR #48 merged)  
**Result:** PASS — build, unit tests, instrumentation-test compilation, release lint, signed APK build, package/SDK/permission checks, APK signature verification, artifact uploads, and API 35 emulator instrumentation all succeeded. CodeQL run 53245497343, Scorecard run 53245497356, and Dependency Graph run 53245497392 also succeeded.

| Current candidate field | Verified value |
|---|---|
| GitHub artifact | FrostReady-release-signed |
| Artifact ID | 18445016026 |
| Extracted APK filename | app-release.apk |
| APK size | 1,671,163 bytes |
| APK SHA-256 | cd0d3874b9bd6d28ab95d5f77f0f1aab39aa179e76651cf46f0170e2e22adbc2 |
| Artifact ZIP SHA-256 | c8326fd701f35bf91d3ee99e5d3004bae37d7559b80c832ee47e25b622d34193 |
| Package / version | com.frostready.app, 1.0.0 / versionCode 1 |
| SDK | compileSdk 35; targetSdk 35; project minSdk 23 |
| Manifest permissions | POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED only (as asserted by CI) |
| APK signature | CI apksigner verify --verbose passed; one signer; v1 and v2 signatures verified |
| Release lint | Empty XML issue report (0 lint issues) |
| Automated tests | 69/69 unit tests and 2/2 API 35 instrumentation tests passed; 0 failures, errors or skips |

The signed artifact was downloaded from GitHub Actions and its extracted APK SHA-256 was independently calculated in the working environment. The artifact ZIP checksum was also independently calculated. CI verified package/version, target SDK, the two declared permissions and APK signature. The repository's established release configuration retains the pinned release signing identity and backup-disabled configuration; this run's logs confirm the signature-verification step succeeded. Preserve the exact APK in the controlled release archive before GitHub artifact expiry.

**Engineering decision:** the production-signed APK build is ready for owner physical-device acceptance. This does not mean RuStore submission is complete or approved. Owner review of the final candidate, public logged-out privacy URL, RuStore Console data-safety declaration, publisher legal decisions, listing media/metadata, and RuStore moderation remain separate gates. Do not claim legal clearance or store approval.
