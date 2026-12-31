# FrostReady V1 release checklist

**Application:** FrostReady (`com.frostready.app`)  
**Release:** V1 / version 1.0.0 / versionCode 1  
**Current source baseline:** `main` — `d304e100602be2eb72f2e42c80606a00fb2cb0a8` (PR #10 merged)  
**Last updated:** 31 December 2026

## 1. Latest main-branch CI evidence

- **Workflow:** Android CI, run #205
- **Commit:** `d304e100602be2eb72f2e42c80606a00fb2cb0a8`
- **Run:** https://github.com/ErTapanJatakia/FrostReady/actions/runs/52900561767
- **Result:** **PASS** — build, unit tests, instrumentation compilation, signed release APK generation, signature verification, artifact uploads, and API 35 emulator instrumentation all completed successfully.
- **Jobs:** `build` — success; `instrumentation` — success.
- **Signed APK artifact:** `FrostReady-release-signed`, artifact ID `18303662177` (created 31 December 2026; expires 14 January 2027).

Run #205 supersedes the earlier run #199 emulator failure as the latest main-branch CI evidence. The earlier run #199 failure remains documented as historical context, not a current main-branch failure. The run #205 artifact has been generated and CI signature verification passed; independent extraction and recording of the APK's exact package/version, signer fingerprint and SHA-256 remain a separate release-evidence step.

## 2. Signed release APK evidence — run #199

- [x] Signed release APK generated.
- [x] CI signature verification passed.
- [x] Signer matched the pinned FrostReady release certificate.
- [x] Package/version verified: `com.frostready.app`, 1.0.0 / versionCode 1.
- [x] APK SHA-256 independently recorded.

| Check | Result |
|---|---|
| GitHub artifact | `FrostReady-release-signed` |
| Artifact ID | `17982470112` |
| APK size | 1,602,375 bytes |
| APK SHA-256 | `933bc946ee43e6e6dc03aa40a13838298769edf9580af48ae89b1fabdb7c1e12` |
| Signer SHA-256 | `20:D6:10:8C:9B:A3:CA:B4:8A:43:3D:CD:4B:1C:90:7B:B2:5C:D6:88:5B:6C:AA:E3:CD:26:97:EB:AB:16:3A:3B` |

The run #199 artifact expires from GitHub Actions on **10 January 2027**. It is historical evidence and is superseded by the run #205 signed APK artifact (ID `18303662177`, expiry **14 January 2027**). Preserve the final APK and checksum in the controlled release archive after independently extracting and verifying the run #205 artifact. Never commit the keystore or passwords. Run #199 as a whole was not CI-green because emulator instrumentation failed before test execution; run #205 is CI-green.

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
- [ ] Focused Privacy Policy screen review on a candidate APK containing the PR #10 disclosure corrections.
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
- [ ] Focused Privacy Policy screen review on a candidate APK containing the PR #10 disclosure corrections.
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
- [ ] PR #9 run #201 — build passed; API 35 emulator instrumentation failed before tests executed (environment failure); keep unmerged pending required checks/policy.
- [x] PR #10 privacy disclosure reconciliation — merged; CI run #203 passed both required jobs.
- [ ] PR #11 release/accessibility documentation synchronization — update now records the PR #10 merge and successful main run #205; rerun required CI after this checklist update, then merge only if all required checks pass.

## 8. Release decision

**Current decision: HOLD — NOT READY FOR STORE SUBMISSION.**

Main CI run #205 is green, including API 35 emulator instrumentation and signed APK generation. The PR #10 privacy reconciliation is merged. Remaining gates include independent verification and archiving of the run #205 APK identity/checksum, focused in-app privacy-screen review, larger-screen and selected physical edge-case validation, public privacy URL verification, RuStore Console declaration, Russian legal review, listing assets/metadata, and RuStore processing/moderation.
