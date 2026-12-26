# FrostReady V1 release checklist

**Application:** FrostReady (`com.frostready.app`)  
**Release line:** V1 / version 1.0.0  
**Status:** API 35 migration instrumentation has passed on the merged source tree. Post-merge main CI is running; owner physical acceptance, accessibility hardware checks, PR #1 reconciliation and RuStore submission remain open.

## 1. Latest automated CI verification

### Latest main-branch commit

- **Commit:** `8456fe24f15e13b1e6e0cd3a8f46ee370951ea4c`
- **Branch:** `main`
- **Workflow:** Android CI, run #176
- **Run:** https://github.com/ErTapanJatakia/FrostReady/actions/runs/52012889499
- **Status at checklist update:** `in_progress`
- **Scope:** debug build, instrumentation APK compilation, JVM unit tests, production-signed release APK build and signer fingerprint verification, plus API 35 emulator instrumentation.

Do not treat the post-merge build/signing gate as passed until run #176 completes successfully.

### Last completed main-branch build and signing verification

- **Workflow:** Android CI, run #169
- **Run:** https://github.com/ErTapanJatakia/FrostReady/actions/runs/52001110775
- **Source commit:** `86495c4247ab4a649ce0f707fd9765920548da90` (`86495c4`)
- **Result:** `success`
- **Job:** `build` — completed successfully

Verified successful workflow steps:
- [x] Checkout and Java/Gradle setup.
- [x] Android SDK installation.
- [x] `:app:assembleDebug` and `:app:testDebugUnitTest`.
- [x] Decode configured production release keystore.
- [x] Assemble signed release APK.
- [x] Verify APK signature with `apksigner`.
- [x] Compare APK signer SHA-256 against the pinned FrostReady release certificate fingerprint in the workflow.
- [x] Upload debug APK, signed release APK and unit-test reports.

Artifacts from run #169 (retention expiry: **9 January 2027**):
- `FrostReady-debug`
- `FrostReady-release-signed`
- `FrostReady-unit-test-reports`

The committed `docs/ACCESSIBILITY_TEST_RESULTS.md` reports **64 automated tests passed, 0 failed and 0 skipped**. Treat that count as the committed owner-provided test report's claim; CI independently confirms completion of the unit-test task, but the checklist does not claim that the assistant independently reran those tests.

**Toolchain alignment:** the repository Gradle wrapper is now aligned to Gradle 8.13, matching the previously successful CI toolchain and AGP 8.9.2 build. The accessibility report's Gradle 9.3.1 / JDK 21 header remains an owner-reported test environment, distinct from CI's Android SDK 35 / Temurin JDK 17 / Gradle 8.13 environment.

## 2. Test coverage and verification boundaries

- [x] Unit-test task completed successfully in the previous main-branch build run #169; post-merge rerun is tracked in run #176.
- [x] Debug and signed release APKs built and uploaded in run #169; post-merge rebuild/signature verification is tracked in run #176.
- [x] Release APK signature and expected certificate fingerprint verified in run #169; post-merge verification is tracked in run #176.
- [x] Real Android SQLite migration instrumentation passed on an API 35 x86_64 emulator in PR workflow run #175: https://github.com/ErTapanJatakia/FrostReady/actions/runs/52008438205
  - Both instrumentation tests were started and the `:app:connectedDebugAndroidTest` task completed with `BUILD SUCCESSFUL`.
  - The suite creates a genuine V1 database and verifies migration to V3, preservation of original task/supply/maintenance records, backfilled fields, reminder schema, indexes, foreign-key enforcement, SQLite health and persistence after reopen.
  - PR #2 was squash-merged as `8456fe24f15e13b1e6e0cd3a8f46ee370951ea4c`; the merged tree is the tree validated by the PR workflow.
  - Instrumentation report artifact: `FrostReady-instrumentation-reports`, retained until **9 January 2027**.
- [ ] Physical-device acceptance remains outstanding unless separately recorded by the owner. Emulator/JVM success is not a substitute for hardware validation.
- [ ] Accessibility physical checks remain outstanding: TalkBack spoken-output review, hardware Switch Access, external keyboard traversal, real-screen clipping/contrast/glare and device rotation/split-screen checks.

The accessibility target is a **WCAG 2.2 AA engineering design target / owner self-assessment**, not independent certification or a claim of externally verified conformance. Refer to `docs/ACCESSIBILITY_WCAG_2_2_AA_MATRIX.md` for criterion-level statuses.

## 3. Owner physical acceptance — pending

- [ ] Install and launch the current signed APK on a physical Android phone.
- [ ] Verify Russian (`ru-RU`) and English (India) (`en-IN`) locale presentation.
- [ ] Verify onboarding, splash behaviour, system bars, cutouts and gesture/three-button navigation.
- [ ] Verify checklist creation, editing/completion, reopening and persistence after force-close/relaunch.
- [ ] Verify inventory and maintenance CRUD, validation and persistence.
- [ ] Verify readiness calculations, due/overdue states and dashboard summaries against representative data.
- [ ] Verify local reminder scheduling, delivery, cancellation and restoration after reboot/time/time-zone changes; record Android notification permission behaviour.
- [ ] Verify accessibility settings, 50%–200% text scaling, 5% increments, high contrast, increased readability and Reduced Motion.
- [ ] Complete TalkBack and Switch Access review; test external keyboard navigation.
- [ ] Verify tablet layout, landscape, scrolling and 200% text scale on physical hardware.
- [ ] Review app listing assets and RuStore submission package.

Do not mark any owner acceptance item complete solely because a unit test or CI build passed.

## 4. Repository and release hygiene

- [x] Add and execute API 35 emulator-backed migration instrumentation. PR #2 (`engineering/migration-instrumentation`) is merged.
- [ ] Reconcile or retire PR #1 (`backend/local-reminders`) only after its unique changes are compared with current `main`. Do not merge the branch blindly: its history remains divergent (210 commits ahead and 5 behind in the last recorded comparison), and GitHub currently reports it as non-mergeable/dirty.
- [ ] Reconfirm production signing identity and artifact integrity immediately before store submission.
- [ ] Complete RuStore listing, policy and upload checks in the release phase.

## 5. Release decision

**Current decision: NOT READY FOR STORE SUBMISSION.**

Reason: API 35 migration instrumentation is now green, but post-merge main CI run #176 must finish successfully; owner physical acceptance, accessibility hardware checks, PR #1 reconciliation and RuStore submission checks are still open.

Version remains **1.0.0 / V1** until the owner confirms publication.
