# FrostReady V1 release checklist

## Automated gates — latest Batch 4 validation pending
- [x] Debug APK assembled on earlier successful feature-branch CI.
- [x] Reminder timing tests compiled and passed in CI Run #26.
- [x] Typed repository and validation implementation compiled in CI Run #26.
- [x] Batch 3 database migration, reminder reconciliation and checklist editing changes passed CI Run #47 (commit `705a45be`).
- [ ] Batch 4 pure reminder-plan tests, daylight-saving boundary tests and strict database mutation checks pass CI.
- [ ] Android instrumentation migration test runs on an available emulator/device and confirms V1 row preservation plus index creation.
- [ ] Notification-permission revocation race handling compiles and is regression-checked.
- [ ] Release APK assembles with configured signing secrets.
- [ ] APK signature verifies.
- [ ] Signer SHA-256 equals the FrostReady release certificate fingerprint.
- [ ] Debug and signed release APK artifacts uploaded.

Previous successful verification:
- Workflow run: https://github.com/ErTapanJatakia/FrostReady/actions/runs/51170597404
- Source commit: 173ed3c78df77527a7570ab953839ec43fa50bd2
- Result: success (earlier reminder implementation; not the latest code).

Known CI regression and correction:
- Run #34 exposed stale `DateValidationTest` references to the former top-level date helper after validation was moved into `FrostValidation`.
- Updated that test to call `FrostValidation.isValidIsoDate`; latest CI must confirm the correction.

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
