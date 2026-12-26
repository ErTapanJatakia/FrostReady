# FrostReady — CI/CD Status

**Updated:** 2026-12-26  
**Workflow file:** `.github/workflows/android.yml`

---

## 1. Recorded External GitHub Actions Verification

- **Latest recorded run on GitHub (`docs/RELEASE_CHECKLIST.md`):**
  - **Workflow run:** https://github.com/ErTapanJatakia/FrostReady/actions/runs/48347063435
  - **Source commit:** `884074c95316e13927f1fd149483dc85384a7215`
  - **Completed:** `2026-12-09`
  - **Result:** `success`
- **Container limitation:** Live GitHub API access and `.git` history are unavailable inside this AI Studio environment, so no post-import remote workflow runs have been executed or observed from here.

---

## 2. Workflow Inspection & Targeted Improvements Applied

- **Verified healthy baseline (preserved untouched):**
  - Pins `temurin` Java `17`, Gradle `8.13`, Android SDK `platforms;android-35` & `build-tools;35.0.0`.
  - Runs `gradle --no-daemon :app:assembleDebug :app:testDebugUnitTest` (fast, zero emulator flakiness).
  - Pull requests skip release keystore decoding, release APK build, and release artifact upload.
  - Non-PR pushes/manual runs verify release APK signature via `apksigner verify` and compare SHA-256 fingerprint against `20D6108C9BA3CAB48A433DCD4B1C907BB25CD6885B6CAAE3CD2697EBAB163A3B`.
  - `debugConfig` in `app/build.gradle.kts` is guarded with `if (debugKeystore.exists())` so GitHub Actions builds cleanly when `.gitignore`d `debug.keystore` is absent.
- **Minimal targeted changes made in Prompt 9 (`.github/workflows/android.yml`):**
  1. Changed `concurrency.cancel-in-progress` from `true` to `${{ github.event_name == 'pull_request' }}` — stops rapid pushes to `main` from unnecessarily cancelling active release builds/signature verification while still cancelling stale PR runs.
  2. Added `Upload unit test reports` step (`if: always()`, `path: app/build/test-results/testDebugUnitTest/`, `retention-days: 14`) — preserves JUnit XML evidence even when a test fails, with zero speculative workflow churn.

---

## 3. Infrastructure Limitations vs. Application Causes

| Item | Category | Impact | Owner | Next Action |
|---|---|---|---|---|
| Gradle `8.13` (CI) vs. `9.3.1` (AI Studio container) | Build environment skew | Potential version mismatch if Gradle-9-only syntax is added later. | Repo owner / AI Studio | Re-run GitHub Actions after pushing Phase 2 branch to confirm Gradle `8.13` + AGP `8.9.2` + Kotlin `2.1.10` build cleanly. |
| No emulator / `connectedDebugAndroidTest` in CI | Infrastructure | Instrumentation/TalkBack/SAF UI flows cannot run automatically in GitHub Actions free Linux runners reliably without KVM/slow boot failures. | Repo owner | Keep fast JVM + Robolectric tests as blocking gate; run physical-device checklist in `RELEASE_CHECKLIST.md` before release. |
| Production signing secrets only in GitHub Secrets | Security design (intended) | AI Studio container builds **debug-signed** APK only (`com.frostready.app.debug`). | Repo owner (`Er. Tapan Jatakia`) | Trigger `main` push or `workflow_dispatch` on GitHub Actions to generate & verify the production-signed release APK (`com.frostready.app`). |
| Live workflow run logs inaccessible from container | Environment limitation | Cannot inspect runs after `48347063435` from here. | Repo owner | Review the GitHub Actions run link generated upon pushing Phase 2 changes. |
