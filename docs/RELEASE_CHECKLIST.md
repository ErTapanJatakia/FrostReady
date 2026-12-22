# FrostReady V1 release checklist

## Automated gates — latest verified CI
- [x] Debug APK assembled.
- [x] JVM unit-test suite passed in the prior verified run, including validation, reminder reconciliation, local-time scheduling and daylight-saving boundary tests.
- [x] Android instrumentation-test APK compilation included in CI.
- [ ] Latest branch changes (emulator runner split, receiver resilience and SQLite CRUD instrumentation) are awaiting CI verification.
- [ ] Android emulator executes `:app:connectedDebugAndroidTest` on the macOS 14 hosted runner.
- [x] CI Run #54 completed successfully for commit `be61cda035f511c57d6584875e321607e9e1f681`, including debug assembly, instrumentation APK compilation and JVM tests.
- [ ] Latest instrumentation run verifies V1-to-V2 migration preserves all legacy rows and creates expected indexes, and exercises task/supply/maintenance create, update and delete operations plus task completion.
- [ ] Release APK assembles with configured signing secrets on a push/workflow-dispatch run.
- [ ] APK signature verifies and signer SHA-256 equals the FrostReady release certificate fingerprint.
- [ ] Debug and signed release APK artifacts uploaded by a non-PR release workflow run.

### CI failure diagnosis and corrective action
- Run #59: https://github.com/ErTapanJatakia/FrostReady/actions/runs/51176737920
- The Linux build, instrumentation APK compilation and JVM tests passed. The emulator step failed before test execution because the GitHub Linux runner had no hardware acceleration; the emulator was launched with `-accel off` and exited with: `Software CPU emulation (-accel off) is not supported`.
- The instrumentation job has therefore been separated from the Linux build and moved to a macOS 14 hosted runner with hardware virtualization. This is an infrastructure correction, not a change to app SDK or runtime requirements.

Latest prior successful pull-request verification:
- Workflow run: https://github.com/ErTapanJatakia/FrostReady/actions/runs/51175654636
- Source commit: `8256e68f6ce2bee9db6fe33c2d524a870537ec64`
- Result: success.
- Scope: debug assembly, JVM tests and debug APK artifact upload. Release-signing steps are skipped for pull-request events.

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

Version remains 1.0.0 / V1 until the owner confirms RuStore upload.
