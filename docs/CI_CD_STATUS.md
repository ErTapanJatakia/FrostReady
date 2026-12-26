# FrostReady — CI/CD Status

**Updated:** 2026-12-27  
**Workflow file:** `.github/workflows/android.yml`  
**Toolchain:** Temurin JDK 17, Gradle wrapper 8.13, Android SDK 35 / Build Tools 35.0.0.

## 1. Latest verified GitHub Actions runs

### API 35 migration instrumentation

- **Run #175:** https://github.com/ErTapanJatakia/FrostReady/actions/runs/52008438205
- **PR:** #2, merged as `8456fe24f15e13b1e6e0cd3a8f46ee370951ea4c`.
- **Result:** both jobs passed.
- **Instrumentation:** API 35 x86_64 emulator booted; `:app:connectedDebugAndroidTest` executed both tests and completed with `BUILD SUCCESSFUL`.
- **Coverage:** genuine V1 SQLite database upgraded to V3; task, supply and maintenance rows preserved; migration backfills, reminder schema, indexes, foreign-key enforcement, SQLite health and reopen persistence verified.
- **Artifact:** `FrostReady-instrumentation-reports`, retained until 9 January 2027.

### Post-merge main verification

- **Run #176:** https://github.com/ErTapanJatakia/FrostReady/actions/runs/52012889499
- **Commit:** `8456fe24f15e13b1e6e0cd3a8f46ee370951ea4c`.
- **Result:** complete workflow `success`; build and instrumentation jobs both passed.
- **Build job:** debug assembly, instrumentation APK compilation, JVM unit tests, production keystore decode, signed release APK assembly, `apksigner` verification, pinned SHA-256 fingerprint comparison and artifact uploads all passed.
- **API 35 emulator job:** passed; `:app:connectedDebugAndroidTest` and instrumentation report upload succeeded.
- **Artifacts:** `FrostReady-debug`, `FrostReady-build-test-reports`, and `FrostReady-release-signed`, retained until 9 January 2027.

### Previous signed-build baseline

- **Run #169:** https://github.com/ErTapanJatakia/FrostReady/actions/runs/52001110775
- **Result:** successful debug build, unit-test task, signed release APK build, signer verification and artifact uploads.

## 2. Current workflow design

- Pull requests run debug assembly, compile Android instrumentation tests, run JVM/Robolectric unit tests, then execute the API 35 emulator instrumentation job.
- Non-PR pushes additionally decode the production keystore from GitHub Secrets, assemble the signed release APK, verify its signature and compare the signer SHA-256 against the pinned FrostReady certificate fingerprint.
- The emulator job uses API 35, x86_64, Pixel 2, software GPU, and `ANDROID_I_WANT_MY_TCG=yes` because GitHub-hosted Linux runners do not expose hardware CPU acceleration.
- The emulator job has a 60-minute timeout and a 900-second boot timeout. The test assertions are not weakened for software emulation.
- Artifacts include debug APK, signed release APK (non-PR only), build/test reports and emulator instrumentation reports.

## 3. Known verification boundaries

| Item | Status | Impact / next action |
|---|---|---|
| JVM/Robolectric tests | 64/64 recorded in the committed test report; CI unit-test task passes in runs #175 and #176. | Continue to keep the test task blocking. |
| V1→V3 SQLite instrumentation | Passed on API 35 emulator in PR run #175 and post-merge main run #176. | Automated migration gate closed for the merged commit. |
| Production release signing | Signed APK and pinned signer fingerprint verified in runs #169 and #176. | Reconfirm artifact integrity immediately before store submission. |
| Physical device acceptance | Not run. | Owner must complete install, notification delivery, reboot/time-change, locale, tablet and data persistence checks. |
| Accessibility hardware checks | Not run. | Owner must complete TalkBack, Switch Access, keyboard and real-screen 200% text/contrast checks. |
| RuStore submission | Not started. | Reserved for Phase 3 after owner acceptance and release gates. |

Production signing secrets remain exclusively in GitHub Actions Secrets. Never copy them into source, AI Studio prompts, logs or repository files.
