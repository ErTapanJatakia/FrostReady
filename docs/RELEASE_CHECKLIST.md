# FrostReady V1 release checklist

**Application:** FrostReady (`com.frostready.app`)  
**Release:** V1 / version 1.0.0 / versionCode 1  
**Current source:** `main` — `600a7aab2c3265f4955ae86e100e0e68f7e0dbb5`  
**Last updated:** 27 December 2026

## 1. Latest main-branch CI

- **Workflow:** Android CI, run #185
- **Commit:** `600a7aab2c3265f4955ae86e100e0e68f7e0dbb5`
- **Run:** https://github.com/ErTapanJatakia/FrostReady/actions/runs/52084154255
- **Result:** SUCCESS — `build` and `instrumentation` jobs both passed.

Verified steps:
- [x] Checkout, JDK 17, Gradle and Android SDK setup.
- [x] Debug APK assembly.
- [x] Instrumentation APK compilation.
- [x] JVM/Robolectric unit-test task.
- [x] Decode production release keystore.
- [x] Assemble production-signed release APK.
- [x] Run `apksigner verify --verbose`.
- [x] Compare the signer SHA-256 against the pinned FrostReady release fingerprint.
- [x] Run API 35 x86_64 emulator SQLite migration instrumentation.
- [x] Upload debug APK, signed release APK and test reports.

The CI's instrumentation job passed on API 35. The migration suite verifies a real V1 SQLite database migrating to V3, record preservation/backfill, required schema/indexes, foreign-key enforcement, SQLite health and persistence after reopen.

## 2. Independent release APK inspection

The `FrostReady-release-signed` artifact from run #185 was downloaded and inspected independently.

- [x] APK archive extracted successfully.
- [x] Compiled binary manifest parsed.
- [x] Package: `com.frostready.app`.
- [x] Version: `1.0.0`; versionCode: `1`.
- [x] minSdk 23; targetSdk 35; compileSdk 35.
- [x] Only `POST_NOTIFICATIONS` and `RECEIVE_BOOT_COMPLETED` are declared.
- [x] No `INTERNET` permission.
- [x] `allowBackup=false`.
- [x] Signer certificate extracted and fingerprint independently matched against the CI-pinned value.
- [x] CI `apksigner` verification passed.

**APK size:** 1,602,368 bytes.  
**APK SHA-256:** `0147c2b7e06301dc8ba11384263c018007d55a55d7230176d98a4c40c59b14b0`  
**Signer SHA-256:** `20D6108C9BA3CAB48A433DCD4B1C907BB25CD6885B6CAAE3CD2697EBAB163A3B`

The signed APK artifact expires from GitHub Actions on **10 January 2027**. Preserve the APK and checksum in the controlled release archive. Never commit the keystore or passwords.

## 3. Automated test evidence and boundaries

- [x] Unit-test task passed in main run #185.
- [x] API 35 emulator migration instrumentation passed in main run #185.
- [x] Debug and signed release APKs built.
- [x] Release APK signature verification and pinned fingerprint check passed.
- [x] CI artifacts uploaded.

The committed `docs/ACCESSIBILITY_TEST_RESULTS.md` reports 64 automated tests passed, 0 failed and 0 skipped. Treat this as the committed owner-provided test report; CI independently confirms the unit-test task succeeded.

**Toolchain:** Gradle wrapper 8.13, Android SDK 35 and Temurin JDK 17 in CI.

Automated tests and emulator success do not establish physical-device acceptance or external WCAG certification. WCAG 2.2 AA is an engineering design target and owner self-assessment only.

## 4. Owner physical acceptance — pending

- [ ] Install and test the exact current signed release APK on a physical Android phone.
- [ ] Verify onboarding, dashboard, system bars, navigation and persistence.
- [ ] Verify task, supply and maintenance create/edit/delete/complete flows.
- [ ] Verify readiness calculations, due/overdue states and summaries.
- [ ] Verify local reminders, notification permission denial, reboot/time/time-zone recovery.
- [ ] Verify export/import and share behaviour with physical file pickers and share targets.
- [ ] Verify English (India) and Russian locales.
- [ ] Verify accessibility settings, 50%–200% text scaling, contrast, readability, focus and reduced motion.
- [ ] Complete TalkBack, hardware Switch Access and external keyboard checks.
- [ ] Verify tablet, landscape, rotation and large-text layouts.

Do not mark owner acceptance complete solely from CI or emulator tests.

## 5. RuStore submission — pending

See [docs/RUSTORE_READINESS.md](RUSTORE_READINESS.md) for the detailed current preflight assessment.

- [x] Signed APK and package/version metadata verified.
- [x] No Internet permission; only notification and boot receiver permissions declared.
- [x] In-app Russian privacy policy exists.
- [ ] Public Russian privacy policy link added to the RuStore app card.
- [ ] Data-safety declaration completed accurately in RuStore Console.
- [ ] Applicable Russian personal-data legal obligations reviewed.
- [ ] 512×512 listing icon validated against RuStore media requirements.
- [ ] Real phone screenshots prepared and validated.
- [ ] Horizontal tablet screenshots prepared and validated.
- [ ] Russian listing name/description/category/age rating/tags/contacts completed.
- [ ] Exact signed APK uploaded and processed successfully by RuStore.
- [ ] Developer-guidelines check passed and moderation submission approved.

## 6. Repository and release hygiene

- [x] PR #1 closed as superseded after reconciliation.
- [x] PR #2 migration instrumentation merged.
- [x] PR #3 release-document synchronization merged.
- [x] PR #4 governance documents and README refresh merged.
- [x] No open PRs were present at the latest repository audit.
- [ ] Consider enabling main-branch protection and required CI checks before wider collaboration.

## 7. Release decision

**Current decision: HOLD — NOT READY FOR STORE SUBMISSION.**

Automated build, tests, API 35 migration instrumentation, production signing, pinned certificate verification and independent static APK inspection are green. Physical-device acceptance, accessibility hardware checks, RuStore media/listing, public privacy-policy link, data-safety declaration and RuStore Console processing remain open.
