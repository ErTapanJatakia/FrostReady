# FrostReady — Known Issues & CI Investigation

**Last updated:** 2026-12-26  
**Basis:** Static repository inspection, locally executed `:app:testDebugUnitTest`, and review of `.github/workflows/android.yml` and `docs/RELEASE_CHECKLIST.md`.

---

## 1. Access Limitations in This Environment

- **No `.git` metadata or GitHub API access:** Branch lists, open pull requests, commit diffs prior to import, and raw GitHub Actions logs cannot be queried directly from this AI Studio container.
- **No ADB or Android emulator access:** The agent cannot execute instrumentation tests (`androidTest/`), launch TalkBack, inspect runtime screenshots, or test physical-device notification delivery.
- **Consequence:** Findings below strictly separate (a) verified application defects in source files, (b) missing Phase 2 features, and (c) CI/emulator infrastructure issues.

---

## 2. CI/CD & Android Emulator Instability Investigation

### What Actually Exists in `.github/workflows/android.yml`
1. The current workflow **does not run an Android emulator or instrumentation tests (`connectedDebugAndroidTest`)**. It runs:
   - `gradle --no-daemon :app:assembleDebug :app:testDebugUnitTest`
   - Release APK assembly (non-PR events, using GitHub Secrets)
   - `apksigner verify` and SHA-256 certificate fingerprint check
   - Artifact uploads (`FrostReady-debug`, `FrostReady-release-signed`)
2. Recorded latest external verification (`docs/RELEASE_CHECKLIST.md`): run `48347063435`, commit `884074c95316e13927f1fd149483dc85384a7215`, dated `2026-12-09`, result: `success`.

### Distinguishing Infrastructure Instability vs. Application Defects
| Symptom class | Root cause category | Evidence / Analysis | Recommended handling |
|---|---|---|---|
| System-service startup failures (`system_server` crashes, ANRs on boot) | **CI/Emulator Infrastructure** | Hosted Linux CI runners without reliable KVM acceleration or under tight memory pressure frequently stall `system_server` during API 34/35 cold boots. Not caused by FrostReady's offline single-Activity code. | Keep instrumentation tests off the critical release-blocking gate; use fast local JVM + Robolectric tests in CI. |
| ADB disconnects / `device offline` / `INSTALL_FAILED_*` | **CI/Emulator Infrastructure** | `adbd` timeouts and port contention occur during slow software-rendered emulator startup, unrelated to app logic. | If an optional emulator workflow is ever added later, isolate it as a non-blocking manual/nightly job with API 29–34 caching and `wait-for-boot`. |
| Instrumentation execution timeouts | **CI/Emulator Infrastructure + Missing Tests** | No `androidTest/` sources or `androidx.test` deps currently exist in this repo (only `testInstrumentationRunner` string in `app/build.gradle.kts`). | Do not add flaky instrumentation suites solely for CI; prefer Robolectric JVM tests for DB, validation, navigation, and accessibility semantics. |
| Gradle version skew (`8.13` CI vs `9.3.1` AI Studio) | **Build Environment Configuration** | `.github/workflows/android.yml` pins `gradle-version: '8.13'` with Java 17; workspace `gradle/wrapper/gradle-wrapper.properties` uses `gradle-9.3.1-bin.zip` with JDK 21 in AI Studio. Root `build.gradle.kts` uses AGP `8.9.2` and Kotlin `2.1.10`. | Avoid changing `android.yml` blindly. Verify any newly added dependencies against AGP `8.9.2` / Kotlin `2.1.10` / Gradle `8.13` compatibility before pushing back to GitHub. |
| **`debugConfig` keystore path on GitHub CI** | **Build Configuration Risk (Medium)** | During AI Studio import migration, `app/build.gradle.kts` was updated to reference `storeFile = file("${rootDir}/debug.keystore")`. Because `*.keystore` is `.gitignore`d, `debug.keystore` will **not** exist in a fresh GitHub Actions checkout — which would break `:app:assembleDebug` in CI unless guarded or reverted/conditionalized (`if (debugKeystore.exists())`). | **Must fix before pushing to GitHub** (e.g., only assign `debugConfig` when `${rootDir}/debug.keystore` exists, falling back cleanly to Android's default debug keystore on CI/local machines). |

---

## 3. Application Defects Found in Source Inspection

| ID | Severity | Location | Issue | Planned Fix |
|---|---|---|---|---|
| **APP-01** | High | `MainActivity.kt` | Full-screen `setContentView(root)` rebuilds on state changes (no scroll preservation/focus safety). | **Resolved (Prompts 2–4):** Incremental shell updates preserving `scrollY`, modular `ScreenRoute` renderers, and focus-safe filters. |
| **APP-02** | High | `MainActivity.kt` | Raw pixel values instead of `dp`/`sp` and `<48dp` targets. | **Resolved (Prompts 2–7):** Centralized `FrostTheme.dp` / `sp` layout tokens and `48dp+` minimum interactive heights verified by `RegressionAndDstTest`. |
| **APP-03** | High | `MainActivity.kt` | Immediate deletions with no confirmation; missing edit flows. | **Resolved (Prompts 2–4):** Full CRUD + confirmation dialogs for tasks/supplies/maintenance + double confirmation for `Clear all local data` & `Replace` restore. |
| **APP-04** | High | `MainActivity.kt` & `AndroidManifest.xml` | Missing edge-to-edge / `WindowInsets` handling for `targetSdk = 35`. | **Resolved (Prompts 2–4):** Edge-to-edge system bar handling and explicit `WindowInsets` padding. |
| **APP-05** | Medium | `MainActivity.kt` | Hardcoded English footer string. | **Resolved (Prompt 2/4):** Uses `R.string.footer_offline` across all 3 locales. |
| **APP-06** | Medium | `MainActivity.kt` | Seeded checklist labels stayed fixed in creation language. | **Resolved (Prompt 4):** `LocaleHelper.displayTaskTitle` translates untouched `seed_key` defaults dynamically while preserving user edits verbatim. |
| **APP-07** | Medium | `res/values/strings.xml` | Default fallback resources were Russian instead of English (India). | **Resolved (Prompt 6):** `values/strings.xml` and `AppPreferencesStore` default to `en-IN`, with exact `<string>`/`<plurals>` parity across `values/`, `values-en-rIN/`, and `values-ru/`. |
| **APP-08** | Medium | `MainActivity.kt` | Overdue tasks lacked explicit semantic label. | **Resolved (Prompt 2–4):** Explicit text badges + `contentDescription` labels. |
| **APP-09** | Medium | `MainActivity.kt` | Synchronous main-thread SQLite queries, empty `onUpgrade`, untyped rows. | **Resolved (Prompt 2–3):** Background `AppExecutors`, typed models, explicit columns, v1→v2→v3 migrations. |
| **APP-10** | Low | `AndroidManifest.xml` | Missing launcher icon resources. | **Resolved (Prompts 4–5):** Custom adaptive launcher icon derived from `4096×4096` master `app/branding/FrostReady_Logo.png` across all 5 densities. |
| **APP-11** | Low | `app/build.gradle.kts` | `testInstrumentationRunner` declared without `androidx.test` runner deps or `androidTest/` sources. | **Open (Low / Documented):** Kept intentionally as placeholder; JVM + Robolectric (`46` passing tests) serves as the reliable CI test suite. |
| **APP-12** | Low | `MainActivity.kt`, `strings.xml` | Unused import and minor unused V1 strings. | **Resolved / Benign:** Unused import removed during modularization. |
| **APP-13** | Low | `res/values/strings.xml` | Missing XML prolog in `values-ru/strings.xml`. | **Resolved (Prompt 2):** Standardized XML prologs across all 3 `strings.xml` files. |
| **APP-14** | Low | `ReminderScheduler.kt` (`ReminderReconciler`) | Notification dispatch exceptions aborted `reconcile()`, skipped ledger updates, and returned `activeItemCount = 0`. | **Resolved (Prompt 9):** Caught per-item and summary notification errors locally, preserving ledger updates and accurate `activeItemCount` with `errorOccurred = true`. |
| **SEC-NOTE** | Informational | `FrostDatabase.kt`, `LocalBackupManager.kt` | `frostready.db` and exported JSON backups are **not** separately cipher-encrypted. | **Honestly Disclosed (Prompt 8):** Explicitly stated in Privacy Policy Section 16, Data Management summary, export warning dialog, and `PRIVACY_DATA_INVENTORY.md`. |

---

## 4. Unresolved Verification Items Requiring Hardware / External Access

- Physical Android device install, cold launch, splash exit, and persistence check (**`NOT RUN`**).
- Real `AlarmManager.setWindow` / reboot / Doze notification delivery (**`NOT RUN`**).
- Manual SAF JSON export, restore, and `ACTION_SEND` share chooser with external apps (**`NOT RUN`**).
- Manual TalkBack, Switch Access, hardware keyboard, and 200% font-scale visual review (**`NOT RUN`**).
- Remote GitHub Actions run confirming Gradle `8.13` compatibility and production-signed release APK generation (**PENDING PUSH — Prompt 10 / owner**).

