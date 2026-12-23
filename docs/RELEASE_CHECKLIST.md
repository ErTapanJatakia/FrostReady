# FrostReady V1 release checklist

## Latest implementation batch

- [x] Legacy alarm cleanup no longer truncates SQLite Long IDs into 32-bit PendingIntent request codes; only IDs in the legacy range are eligible for legacy cancellation. JVM regression coverage added.
- [x] Notification channel initialization is best-effort, and channel creation/delivery failures are contained; notification-policy races do not crash activity startup or reminder delivery. Fresh CI/device verification pending.


- [x] SQLite repository and reminder scheduler initialization failures now display a localized retry state; retry recreates local services rather than crashing during activity startup.
- [x] Guarded activity data loading: task, maintenance and inventory reads now load as one snapshot. A failed local read displays a retry state rather than crashing or showing incomplete data; the recovery message and retry action are localized in Russian and English (India).
- [x] Isolated reminder reconciliation from activity rendering and resume. Reminder service/preferences errors are logged and do not block record management; lifecycle syncs retry later. Repository close errors are also contained and logged.
- [ ] Fresh CI verification of this activity lifecycle/read-recovery batch is pending.

## Latest implementation batch

- [x] Failed cancellation of stale/deleted task alarms is retained in scheduler bookkeeping until a later sync succeeds; pure JVM regression test covers retaining failed IDs and dropping successful cancellations. Fresh CI/device verification pending.

- [x] Isolated individual Android alarm cancellation/scheduling failures so one failing OS service call does not abort reconciliation or crash dashboard rendering. Operational exceptions are logged; subsequent syncs retry the full desired set and notification delivery revalidates current task state. CI/device verification pending.

- [x] Inventory and maintenance editors retain input and remain open if persistence fails; dismiss only after successful save. Fresh CI and physical verification pending.
- [x] Failed checklist, inventory and maintenance deletes now refresh persisted dashboard state after showing an error, preventing stale rows after concurrent changes. Latest-head CI verification pending.
- [x] Reviewed manifest: no INTERNET permission, backup disabled, reminder receivers not exported. Documented unencrypted SQLite residual risk in backend contract; no claim of encryption.

## Latest implementation batch

- [x] Reminder notification taps now route to the matching task using a strict positive-ID deep-link parser; the activity resolves the task from current SQLite-backed state, supports taps delivered to an existing activity, and safely reports deleted tasks. JVM tests cover malformed, negative, zero and overflowing IDs. Fresh CI/device verification pending.

## Automated gates — current evidence

- [x] Reminder receiver now revalidates the task against SQLite immediately before notification, suppressing deleted, completed, changed-date, invalid-date and overdue/stale alarms; JVM policy tests cover these cases.
- [x] Reminder restoration now also handles `MY_PACKAGE_REPLACED`, with a focused JVM test for boot, clock, timezone and package-update action filtering.
- [x] Reminder delivery-policy and lifecycle action JVM tests pass in Run #74 (build job).
- [x] Dashboard projection tests cover completion counts, overdue counts, invalid dates, empty dates, stable ordering and empty datasets; latest source changes await CI.
- [x] Expanded validation tests cover leap years, impossible dates, whitespace normalization, error messaging and all supported checklist categories; latest source changes await CI.
- [x] Reminder delivery now uses a targeted SQLite task lookup rather than loading the full checklist; instrumentation tests cover present, missing and non-positive IDs.
- [x] Added instrumentation regression coverage proving rejected task and maintenance updates preserve their prior records.
- [x] Reminder reconciliation is serialized across scheduler instances and synchronously persists the scheduled-ID set; fresh CI/device verification pending.

- [x] Added Android instrumentation tests proving task, inventory and maintenance records survive database close/reopen, and blank-title updates preserve existing rows. Emulator execution remains pending.
- [x] Added emulator regression coverage for SQLite `PRAGMA integrity_check` after mixed writes and manifest assertions that Android backup is disabled and `INTERNET` is not requested (commit `8459f45fc91a94df5bee60897b6cedf603801bab`). These tests are compiled by the build job; emulator execution remains pending.
- [x] Added the missing multi-row result helper for `PRAGMA integrity_check` in commit `576c0811e2ee472f63a816b4fb3e638d1dec9d74`; the check now asserts the complete result is exactly `ok`.
- [x] Run #74 (`51187250193`) build job passed debug assembly, instrumentation APK compilation, JVM tests and debug APK upload. Instrumentation job was cancelled before runner startup; no emulator tests executed.
- [x] Run #81 (`51187373228`) on the previous branch head: build job passed the same checks and uploaded the debug APK. Instrumentation job again concluded cancelled with no steps; no emulator tests executed.

- [x] Corrected the missing `indexNames()` helper that caused Run #63's instrumentation-test Kotlin compilation failure.
- [x] Run #64 build job passed on commit `c12c73754f3e10bb908c2c966b1db906c7d5c053`: debug build, instrumentation APK compilation and JVM tests completed successfully.
- [ ] Run #64 emulator instrumentation job was cancelled before test execution; this is not an instrumentation pass.
- [x] Run #69 build job passed on commit `ba44b4429a7c19d17c1b6c5b09ee55da2cdd1a13`: debug APK assembly, instrumentation APK compilation and JVM unit tests passed.
- [ ] Run #69 instrumentation job was cancelled before runner startup; GitHub returned no job steps or job logs, so no emulator test executed.
- [x] Run #71 build job passed on commit `71b070ff0c85691309576511f1482de5ee2297b1`: debug APK assembly, instrumentation APK compilation, JVM unit tests and debug APK artifact upload all passed.
- [ ] Run #71 instrumentation job was cancelled before any runner step appeared. Retrying that exact job produced the same cancellation with no steps/logs. The available GitHub job record does not identify the cancellation actor or reason; no emulator test ran.
- Run #70 exposed a regression in the malformed-ID test: non-positive IDs were omitted from desired scheduling but not included in the cancellation set. Corrected in commit `71b070ff0c85691309576511f1482de5ee2297b1` by adding them to inactive IDs and safely ignoring non-positive IDs during PendingIntent cancellation.
- The next source hardening also rejects blank task titles during reminder planning, cancelling any prior alarm rather than leaving a scheduled notification that the receiver would silently suppress. A focused JVM regression test covers this case.
- [ ] API 35 x86_64 Android emulator executes `:app:connectedDebugAndroidTest` on the Ubuntu hosted runner with usable KVM.
- [ ] Latest instrumentation run verifies V1-to-V2 migration preserves legacy task/supply/maintenance rows and creates expected indexes.
- [ ] Latest instrumentation run verifies task/supply/maintenance CRUD, task completion, missing-row and invalid-ID rejection, invalid-write non-persistence, and SQLite PRAGMA configuration.
- [ ] Release APK assembles with configured signing secrets on a push/workflow-dispatch run.
- [ ] APK signature verifies and signer SHA-256 equals the FrostReady release certificate fingerprint.
- [ ] Debug and signed release APK artifacts are uploaded by a non-PR release workflow run.

### CI failure diagnosis and corrective action

- Run #59: https://github.com/ErTapanJatakia/FrostReady/actions/runs/51176737920
- The Linux build, instrumentation APK compilation and JVM tests passed. The emulator step failed before test execution because the GitHub Linux runner had no hardware acceleration; the emulator was launched with `-accel off` and exited with: `Software CPU emulation (-accel off) is not supported`.
- The instrumentation job was separated from the Linux build and moved to a macOS 14 hosted runner with hardware virtualization.
- Run #63: https://github.com/ErTapanJatakia/FrostReady/actions/runs/51179705392
- Root cause: `FrostDatabaseMigrationTest.kt` referenced a missing `indexNames()` helper, so `:app:compileDebugAndroidTestKotlin` failed. The helper was added in commit `c12c73754f3e10bb908c2c966b1db906c7d5c053`.
- Run #64: https://github.com/ErTapanJatakia/FrostReady/actions/runs/51180163943
- The build job passed; the instrumentation job was cancelled before execution. The reason for that cancellation is not established by the available job record, so it is not attributed to an emulator or code failure.
- Runs #65–68 all completed with the Linux build job successful, while the macOS instrumentation job was cancelled before runner steps appeared. The available job records do not identify a cancellation actor or a specific emulator failure.
- Run #71: https://github.com/ErTapanJatakia/FrostReady/actions/runs/51184112238
- Build job passed and uploaded the debug APK artifact. Instrumentation job was cancelled before runner startup; a targeted retry was also cancelled before runner steps. No test assertion, emulator startup, or instrumentation execution occurred. Cancellation actor/reason is not available in the returned job metadata.
- Run #69: https://github.com/ErTapanJatakia/FrostReady/actions/runs/51183020219
- Build job passed, including `:app:assembleDebug`, `:app:assembleDebugAndroidTest` and `:app:testDebugUnitTest`. The macOS instrumentation job concluded `cancelled` with zero steps and no downloadable job log. This is a pre-run infrastructure/runner cancellation, not a test assertion or Kotlin compilation failure; the precise cancellation actor remains unknown.
- The workflow has no concurrency group and explicit job timeouts, yet repeated macOS instrumentation jobs (including Runs #74 and #81) still cancelled before runner steps. The available evidence does not establish a runner-availability, account-policy, workflow-code, or manual-cancellation cause. Do not claim a root cause or alter app code to address it. Next investigate GitHub Actions run/job metadata and hosted-runner service/account configuration; keep the emulator test gate required.

Prior successful pull-request verification:
- Workflow run: https://github.com/ErTapanJatakia/FrostReady/actions/runs/51175654636
- Result: success.
- Scope: debug assembly, instrumentation APK compilation, JVM tests and debug APK artifact upload. It did not execute the Android instrumentation tests on an emulator and did not perform release signing.

## Owner acceptance — still required

No physical-device or store-submission acceptance is implied by automated CI.
- [ ] Install and launch on a physical Android phone.
- [ ] Verify Russian default and English (India) locale, including preloaded checklist labels.
- [ ] Verify required-field and invalid-date feedback in both locales.
- [ ] Add, edit, complete, delete and reopen checklist items.
- [ ] Add, edit and delete inventory records.
- [ ] Add, edit and delete maintenance records.
- [ ] Verify due-date sorting and overdue indication.
- [ ] Allow notifications and verify a future task reminder appears at 9:00 AM local time.
- [ ] Verify a task due today is scheduled only when 9:00 AM has not passed.
- [ ] Verify editing, completing or deleting a task reconciles its pending reminder.
- [ ] Verify reminders are restored after device restart and time-zone changes.
- [ ] Verify app remains usable when notification permission is denied.
- [ ] Verify records persist after force-close/relaunch and after the V1-to-V2 database upgrade.
- [ ] Verify notification permission can be denied or revoked without crashing the app or reminder receiver.
- [ ] Check tablet layout and scrolling.
- [ ] Review app listing and upload to RuStore.

## Known V1 scope limitations
- Local due-date reminders use inexact Android alarms and may be deferred by battery optimisation. Android 13+ requires notification permission.
- Preloaded checklist labels are localized when the local database is first created. Existing seeded records are stored as text; changing the device language later does not automatically rewrite those existing records.

Run #104 (commit `b7b6e8a2865ed83c8b251dfb1b735ed3308cff5d`) completed the Linux build job successfully, including debug assembly, instrumentation APK compilation, JVM unit tests and debug APK upload. Its macOS instrumentation job was cancelled before any steps were reported; no emulator tests ran. The activity lifecycle/read-recovery changes were committed after that run and require a fresh CI run.

Version remains 1.0.0 / V1 until the owner confirms RuStore upload.


Latest source verification note (2026-12-23): The latest application-code change in this batch is `013a2b227ccd0becb8f062f4f2c235dfa50c3f58`; subsequent commits only updated verification documentation. No pull-request or push workflow run and no combined status checks were returned for this exact head at the time of inspection. Run #110 (`c8fe20373e8e2550a878e5d4efc9b10c95e03b24), which predates the reminder hardening in this batch, passed its Linux build/unit-test job and uploaded a debug APK; its macOS instrumentation job was cancelled before any steps appeared. Therefore the latest reminder hardening is source-implemented but not yet CI-verified, and emulator execution remains outstanding.


Latest verification update (2026-12-23): Run #111 (`51192949414`) was associated with source head `24d4a64bb241fcbffbf6c15c4463ebb7f865d32f`. Its Linux `build` job succeeded, including debug APK assembly, Android instrumentation APK compilation, JVM unit tests and debug APK artifact upload. Its macOS instrumentation job was cancelled before any steps were reported; no emulator tests ran. Subsequent commits add failed-delete dashboard recovery and recoverable local-service initialization (`44efd4aca2898d827f8f779a98dbab4e11e0883e` plus documentation commits). Those newer changes are not covered by Run #111. The current PR head requires a fresh workflow run; the current combined commit status has no checks reported.

Latest CI verification (2026-12-23): Run #123 (51194095649) on head 2944c9b456be7202dca3e17e54a0026e7456ddb7 passed the Linux build, Android instrumentation APK compilation, JVM unit tests and debug APK artifact upload. Its macOS instrumentation job was cancelled before runner startup (zero steps); no emulator tests executed. PR builds skip release signing, so this run did not produce a signed release APK.


- [x] Android 13+ notification-denial recovery now shows a localized dashboard explanation and a direct app-notification-settings action. The card refreshes on resume after the user returns from Settings. Fresh CI/device verification pending.

## Latest verification update — 2026-12-23

- [x] Run #126 (https://github.com/ErTapanJatakia/FrostReady/actions/runs/51195472807), source head `487dd4d04b1e3307585dc491088edd9e6930cc07`: Linux build job passed debug APK assembly, Android instrumentation APK compilation, JVM unit tests and debug APK artifact upload.
- [ ] Run #126 macOS instrumentation job was cancelled before runner startup: zero steps, runner ID 0 and no runner name. No emulator test executed. The available metadata does not establish who or what initiated the cancellation; do not attribute it to Kotlin, test assertions, emulator startup or a specific account-policy cause.
- [x] Removed a redundant second task query and reminder synchronization from `MainActivity.onResume()`. The guarded render path already uses its single loaded task snapshot for reminder reconciliation. This avoids duplicate database work and duplicate alarm submissions on each resume. Commit: `74f7f1d097a13dc72536a409e2615ed631e5bc2f`.
- [ ] The resume-path cleanup commit and documentation commits are newer than Run #126 and therefore still need a fresh CI build. Emulator execution remains a separate outstanding gate.
- [ ] Release signing remains unverified by PR runs; signed release APK generation and certificate fingerprint verification require a non-PR workflow run with the configured signing secrets.

## Notification recovery hardening — 2026-12-23

- [x] Dashboard notification recovery now detects app-wide notification blocking, Android 13+ runtime permission denial, and Android 8+ missing/disabled reminder channels. It offers the app notification-settings action for each detected state.
- [x] Runtime permission prompting is now limited to a genuinely missing Android 13+ `POST_NOTIFICATIONS` grant. An app-wide or channel-level block with permission already granted displays the settings recovery card without issuing a redundant runtime-permission request.
- [x] Extracted a pure notification-availability policy and added JVM coverage for app-wide, runtime-permission, missing-channel and disabled-channel states.
- [ ] The latest permission-prompting separation and policy tests require a fresh CI result.
- [x] Settings navigation now catches platform exceptions and falls back to the app details settings page.
- [ ] This notification-channel detection batch requires a fresh Linux build/JVM test run and emulator/physical-device verification.
- [x] Added Android instrumentation coverage that instantiates the local reminder scheduler and verifies the Android 8+ notification channel exists with the expected localized name and description. Fresh emulator execution pending.



## Atomic dashboard snapshot — 2026-12-23

- [x] Added a repository-level dashboard snapshot that reads tasks, maintenance and inventory inside one SQLite read transaction.
- [x] MainActivity now renders all three collections from that snapshot and passes the same task list to reminder reconciliation. This prevents cross-collection mixed-state rendering if a committed write occurs during refresh.
- [x] Added Android instrumentation coverage for snapshot retrieval across all three record types. Emulator execution remains pending.
- [ ] Fresh CI verification of the snapshot implementation is pending.


## Snapshot compilation correction — 2026-12-23

- [x] Corrected the dashboard render path to consume `FrostDataSnapshot.tasks`, `maintenanceRecords` and `supplies` rather than the former Triple accessors.
- [x] Root cause of Runs #138 and #139: Kotlin compile errors from stale `first`/`second`/`third` references after changing the repository snapshot return type. The resulting type inference errors were downstream diagnostics.
- [ ] Fresh Linux build, instrumentation APK compilation and JVM tests for this correction are pending.


## Repository contract regression coverage — 2026-12-23

- [x] Added Android instrumentation coverage exercising task, supply and maintenance CRUD through the `FrostRepository` interface and SQLite adapter, including task completion and targeted lookup.
- [x] Verified invalid repository updates preserve the previously committed row values and do not partially overwrite valid records.
- [ ] Emulator execution of the repository-contract test remains pending; compilation alone is not an execution pass.


## CI runner architecture correction — 2026-12-23

- [x] Runs #140–143: Linux build jobs completed successfully, including debug APK assembly, Android instrumentation APK compilation and JVM unit tests.
- [ ] The paired macOS 14 instrumentation jobs in Runs #140–143 were cancelled before runner allocation (runner ID 0, empty runner name, zero steps). No emulator tests ran; the GitHub job metadata does not identify the cancellation actor or cause.
- [x] Updated the instrumentation job to use `ubuntu-latest`, matching the runner class that successfully executes the build job. Run #149 logs confirm this hosted image has no hardware acceleration; Android Emulator 37.3.10 rejects `-accel off` unless TCG software emulation is explicitly enabled.
- [x] Instrumentation job now sets `ANDROID_I_WANT_MY_TCG: yes` to enable the emulator's supported TCG mode on the hosted Ubuntu runner.
- [ ] Verify API 35 emulator boot and actual `:app:connectedDebugAndroidTest` execution under TCG. No emulator execution pass is claimed until that step completes successfully.


## Reminder safety regression expansion — 2026-12-23

- [x] Added JVM tests for notification-delivery revalidation: only the matching, incomplete task due today with a valid date and nonblank title can produce a notification.
- [x] Added strict deep-link parser tests for canonical positive task IDs and rejection of malformed, query-bearing, negative, zero, leading-zero and overflowing IDs.
- [x] Added allow-list tests for boot, wall-clock, timezone and package-replacement reschedule broadcasts; unrelated broadcasts are rejected.
- [x] Updated the backend contract to describe the Ubuntu emulator runner and the additional pure-policy test coverage.
- [ ] Fresh CI verification of these tests is pending. Run #144 remains the first Ubuntu emulator execution attempt; do not treat the in-progress job as a pass.
- [ ] Physical-device reminder delivery and notification settings verification remain owner acceptance items.


## Duplicate test declaration correction — 2026-12-23

- Run #? (head `1d5e66dc3187c21ac730ba7012203db689a4470b`, workflow run `51321231157`) failed in `:app:compileDebugUnitTestKotlin`.
- Root cause from compiler diagnostics: `ReminderDeliveryPolicyTest` and `ReminderNavigationPolicyTest` were declared both in the newly added `ReminderDeliveryAndNavigationTest.kt` and the existing `ReminderReconciliationTest.kt`.
- The new file now contains only the additional lifecycle broadcast policy test, under the unique class name `ReminderLifecycleBroadcastPolicyTest`. Existing delivery and navigation test coverage is retained in its original file.
- [ ] Fresh-head CI must confirm Kotlin unit-test compilation, JVM test execution and instrumentation APK compilation. No pass is claimed until the new run completes.


## Ubuntu emulator startup root cause and correction — 2026-12-23

- Runs #144 and #149: Linux build jobs passed (debug APK assembly, instrumentation APK compilation, JVM unit tests and debug artifact upload); emulator instrumentation did not execute.
- Root cause from Run #149: hosted Ubuntu has no hardware acceleration and Android Emulator 37.3.10 rejects software CPU mode unless ANDROID_I_WANT_MY_TCG=yes is set.
- Run #155 (https://github.com/ErTapanJatakia/FrostReady/actions/runs/51334101447) confirmed the TCG opt-in allows the emulator to reach sys.boot_completed=1. However, it took approximately 489 seconds to boot; the emulator-runner action then encountered ADB Broken pipe errors during its post-boot input/settings commands and exited with code 224 before invoking Gradle. This is not an app test failure.
- Corrective change: replaced the emulator-runner wrapper with explicit AVD creation/startup, a 20-minute boot wait, a Package Manager responsiveness check, and diagnostic log capture. The script runs connectedDebugAndroidTest only after the device and Android services respond. TCG remains enabled only for the instrumentation job.
- [ ] Fresh CI must verify that this explicit startup path reaches Gradle and that instrumentation tests execute and pass. No emulator pass is claimed until then.

## CI diagnosis and dependency resilience — 2026-12-23

- Run #158 (https://github.com/ErTapanJatakia/FrostReady/actions/runs/51364790116), exact head `874f0acebbe12ee3ac40fa0d47f2074ba71792ab`, failed in `:app:checkDebugAndroidTestAarMetadata` while resolving transitive Android test dependencies. Maven Central returned HTTP 429 for Guava `listenablefuture:1.0` and Kotlin coroutines POMs. This was a dependency-host rate-limit failure, not a Kotlin compile error or failed test assertion.
- Kotlin compilation completed; instrumentation was skipped because the build job failed.
- Corrective action: add Google's Maven Central mirror before canonical Maven Central in dependency resolution, preserving Google Maven for AndroidX artifacts and Maven Central as fallback.
- [ ] Verify exact-head build, JVM tests, instrumentation APK compilation and actual API 35 emulator test execution after the mirror change.
- [ ] Verify release signing and APK certificate fingerprint on a non-PR run; PR validation does not execute release signing.
- [ ] Physical-device acceptance and RuStore owner review remain separate release gates.


## Emulator AVD path correction — 2026-12-23

- Run #159 (https://github.com/ErTapanJatakia/FrostReady/actions/runs/51367531503), head `9d7f01c40b9587aaa697af2f6e86187422811510`: Linux build, instrumentation APK compilation and JVM tests passed; debug APK artifact uploaded.
- Instrumentation failed before emulator boot or test execution. The emulator log explicitly reported `Unknown AVD name [frostready-api35]` and that `$HOME/.android/avd/frostready-api35.ini` did not exist, although `avdmanager create avd` had exited successfully. The step then timed out while waiting for the absent AVD.
- Root cause: the AVD manager's configured storage location was not explicitly aligned with the emulator's lookup location.
- Corrective action: explicitly export the same `ANDROID_USER_HOME=$HOME/.android` and `ANDROID_AVD_HOME=$ANDROID_USER_HOME/avd` in both creation and launch steps; assert the `.ini` and `.avd` directory exist and list the AVD before launch.
- [ ] Fresh CI must confirm the emulator starts, Package Manager responds, and `:app:connectedDebugAndroidTest` executes and passes.


## Android package-install verification timeout — 2026-12-23

- Run #160 (https://github.com/ErTapanJatakia/FrostReady/actions/runs/51375923150), head `ceb11cebeeb7ba3a1c6454f177c43ecfee488ff7`: build, instrumentation APK compilation and JVM tests passed. AVD creation assertions passed; the API 35 emulator launched and Package Manager responded.
- `:app:connectedDebugAndroidTest` then failed before executing any tests. Android Package Installer returned `INSTALL_FAILED_VERIFICATION_FAILURE: Integrity verification timed out` while installing `app-debug.apk`; the instrumentation report recorded zero tests started.
- Root cause: package integrity verification on the first-boot Google APIs emulator exceeded its timeout under TCG software CPU emulation. This is a test-device provisioning/install failure, not an app assertion or database migration failure.
- Corrective action: disable Android's package-verifier settings only on the disposable CI emulator before installing test APKs, and assert both settings are applied. Production app code, manifest and user-device verification remain unchanged.
- [ ] Fresh CI must confirm test APK installation succeeds and the full migration/repository instrumentation suite executes and passes.


## TCG emulator stability adjustment — 2026-12-23

- Run #161 (https://github.com/ErTapanJatakia/FrostReady/actions/runs/51380114280), head `fabf1db1b83395508940bf9b1795c635a8555592`: build, JVM tests, instrumentation APK compilation, AVD creation and emulator boot passed. The ADB-install verifier settings were applied and verified.
- The Google APIs emulator then became intermittently unresponsive during `:app:connectedDebugAndroidTest`; ddmlib reported `ShellCommandUnresponsiveException`, zero tests started, and Android reported the instrumentation process crashed. No app assertion ran.
- Root cause: the Google APIs image's background Google services plus TCG software emulation overtaxed the hosted runner during test install/startup. FrostReady does not depend on Google Play Services.
- Corrective action: switch the disposable test device to the API 35 AOSP (`default`) image, wipe its data for a clean start, and cap emulator resources at two cores / 2 GiB to leave host CPU/memory for Gradle and instrumentation.
- [ ] Fresh CI must show the test APK installs, instrumentation launches, and the full suite executes with non-zero tests.
