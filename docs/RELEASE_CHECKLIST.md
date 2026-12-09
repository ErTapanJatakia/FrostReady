# FrostReady V1 release checklist

## Automated gates — verified on latest commit
- [x] Debug APK assembles.
- [x] Unit-test task completes.
- [x] Release APK assembles with configured signing secrets.
- [x] APK signature verifies (v1 and v2 schemes).
- [x] Signer SHA-256 equals the FrostReady release certificate fingerprint.
- [x] Debug and signed release APK artifacts uploaded.

Latest successful verification:
- Workflow run: https://github.com/ErTapanJatakia/FrostReady/actions/runs/48343614327
- Commit: b5eb032f42f482833a7477d294feaeed535cce22
- Completed: 2026-12-09
- Workflow result: success

## Owner acceptance
- [ ] Install and launch on a physical Android phone.
- [ ] Verify Russian default and English locale, including all preloaded checklist labels.
- [ ] Verify invalid task and maintenance dates show localized validation feedback.
- [ ] Add, complete and reopen checklist items.
- [ ] Add and delete inventory records.
- [ ] Add and delete maintenance records.
- [ ] Verify due-date sorting and overdue indication.
- [ ] Verify records persist after force-close/relaunch.
- [ ] Check tablet layout and scrolling.
- [ ] Review app listing and upload to RuStore.

## Known V1 scope limitation
- Due dates appear in the dashboard; scheduled local notifications are not implemented.

Version remains 1.0.0 / V1 until the owner confirms RuStore upload.
