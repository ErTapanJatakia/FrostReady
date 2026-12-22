# FrostReady V1 release checklist

## Automated gates — verified on latest source commit
- [x] Debug APK assembles.
- [x] Unit-test task completes.
- [x] Release APK assembles with configured signing secrets.
- [x] APK signature verifies.
- [x] Signer SHA-256 equals the FrostReady release certificate fingerprint.
- [x] Debug and signed release APK artifacts uploaded.
- [x] Task, supply and maintenance form validation compiles and passes the automated build/test workflow.

Latest successful verification on `main` (before the local-reminder feature branch):
- Workflow run: https://github.com/ErTapanJatakia/FrostReady/actions/runs/48347063435
- Source commit: 884074c95316e13927f1fd149483dc85384a7215
- Completed: 2026-12-09
- Workflow result: success

## Owner acceptance — still required
- [ ] Install and launch on a physical Android phone.
- [ ] Verify Russian default and English (India) locale, including preloaded checklist labels.
- [ ] Verify required-field and invalid-date feedback in both locales.
- [ ] Add, complete and reopen checklist items.
- [ ] Add and delete inventory records.
- [ ] Add and delete maintenance records.
- [ ] Verify due-date sorting and overdue indication.\n- [ ] Allow notifications and verify a future task reminder appears at 9:00 AM local time on its due date.\n- [ ] Verify completing a task cancels its pending reminder.\n- [ ] Verify reminders are restored after device restart and time-zone changes.\n- [ ] Verify app remains usable when notification permission is denied.
- [ ] Verify records persist after force-close/relaunch.
- [ ] Check tablet layout and scrolling.
- [ ] Review app listing and upload to RuStore.

## Known V1 scope limitation
- Due dates appear in the dashboard; scheduled local notifications are not implemented.
- Preloaded checklist labels are localized when the local database is first created. Existing seeded records are stored as text; changing the device language later does not automatically rewrite those existing records.

Version remains 1.0.0 / V1 until the owner confirms RuStore upload.
