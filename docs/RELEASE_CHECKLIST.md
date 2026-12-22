# FrostReady V1 release checklist

## Automated gates — latest verified CI
- [x] Debug APK assembled.
- [x] JVM unit-test suite passed, including validation, reminder reconciliation, local-time scheduling and daylight-saving boundary tests.
- [x] Android instrumentation-test APK compilation included in CI.
- [ ] Android emulator execution of `:app:connectedDebugAndroidTest` is now part of CI; awaiting first result.
- [x] CI Run #53 completed successfully for PR head commit `8256e68f6ce2bee9db6fe33c2d524a870537ec64` (before instrumentation compilation was added).
- CI Run #54 completed successfully for commit `be61cda035f511c57d6584875e321607e9e1f681`, including debug assembly, instrumentation APK compilation and JVM tests. Emulator execution is being added in this batch.
- [ ] Latest emulator-backed CI run completes `:app:connectedDebugAndroidTest`; verify V1-to-V2 migration preserves all legacy rows and creates expected indexes.
- [ ] Release APK assembles with configured signing secrets on a push/workflow-dispatch run.
- [ ] APK signature verifies and signer SHA-256 equals the FrostReady release certificate fingerprint.
- [ ] Debug and signed release APK artifacts uploaded by a non-PR release workflow run.

Latest successful pull-request verification:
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
