# FrostReady V1 release checklist

**Application:** FrostReady (`com.frostready.app`)  
**Release line:** V1 / version 1.0.0  
**Status:** Automated build and signing gates pass on the latest recorded source commit. Owner acceptance, instrumentation execution and store submission remain separate gates.

## 1. Latest automated CI verification

- **Workflow:** Android CI, run #169
- **Run:** https://github.com/ErTapanJatakia/FrostReady/actions/runs/52001110775
- **Source commit:** `86495c4247ab4a649ce0f707fd9765920548da90` (`86495c4`)
- **Branch:** `main`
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

Artifacts from this run (retention expiry: **9 January 2027**):
- `FrostReady-debug`
- `FrostReady-release-signed`
- `FrostReady-unit-test-reports`

The committed `docs/ACCESSIBILITY_TEST_RESULTS.md` reports **64 automated tests passed, 0 failed and 0 skipped**. Treat that count as the committed test report's claim; the CI job record independently confirms that the unit-test task completed successfully, but this checklist does not claim that the assistant independently reran those tests.

**Environment metadata discrepancy to reconcile:** `ACCESSIBILITY_TEST_RESULTS.md` names Gradle 9.3.1, while the workflow used for run #169 explicitly configures Gradle 8.13. The CI result is green, but the report's environment label must be corrected or supported by a separate matching test execution before it is used as precise reproducibility evidence.

## 2. Test coverage and verification boundaries

- [x] Main-branch unit-test task completed successfully in the latest CI run.
- [x] Debug and signed release APKs built and uploaded.
- [x] Release APK signature and expected certificate fingerprint verified.
- [ ] The current `main` branch does not contain the migration instrumentation source. A 437-line `FrostDatabaseMigrationTest.kt` exists only on the divergent `backend/local-reminders` PR branch; it is not part of the successful `main` build. The current workflow runs `:app:testDebugUnitTest` and does **not** run `:app:connectedDebugAndroidTest` or start an emulator. Migration instrumentation coverage therefore remains an outstanding gate and must be ported/re-authored against the current `main` architecture before it can be run.
- [ ] Physical-device acceptance remains outstanding unless separately recorded by the owner. Robolectric/JVM success is not a substitute for hardware validation.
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

- [ ] Reconcile or retire PR #1 (`backend/local-reminders`) only after its unique changes are compared with current `main`. Do not merge the branch blindly: the current comparison reports a diverged history (210 commits ahead and 5 behind).
- [ ] Add an emulator-backed instrumentation job or explicitly document the decision to defer it, including impact and next trigger.
- [ ] Reconfirm production signing identity and artifact integrity immediately before store submission.
- [ ] Complete RuStore listing, policy and upload checks in the release phase.

## 5. Release decision

**Current decision: NOT READY FOR STORE SUBMISSION.**

Reason: automated main-branch build and signing are green, but instrumentation execution, owner physical acceptance/accessibility checks, PR history reconciliation and RuStore submission checks are not yet closed.

Version remains **1.0.0 / V1** until the owner confirms publication.
