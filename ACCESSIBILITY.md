# FrostReady Accessibility

**Application:** FrostReady (com.frostready.app)  
**Platforms:** Android phones and larger-screen Android devices  
**Languages:** English (India) (en-IN) and Russian (ru-RU)  
**Accessibility target:** WCAG 2.2 Level AA engineering design target, adapted to native Android accessibility practices  
**Self-assessment owner:** Er. Tapan Jatakia

## Commitment and Scope

FrostReady is designed to help household members organise winter-readiness tasks, supplies, maintenance, and local reminders. Accessibility is treated as an ongoing engineering and testing requirement across its Android screens, navigation, forms, status indicators, charts, themes, and settings.

The WCAG 2.2 AA designation in this repository is an **engineering target and owner self-assessment only**. FrostReady is not independently certified, audited, accredited, endorsed, or externally verified by the W3C, Google, or another certification authority. A badge or reference to WCAG in the app must not be interpreted as a certification mark.

## Implemented Accessibility Features

The current implementation and project test documentation describe the following features:

- **In-app text scaling:** 50%–200% in 5% increments, with a live preview, reset control, and an option to respect larger Android system text settings.
- **High-Contrast mode:** a dedicated high-contrast presentation option.
- **Increased Text Readability:** expanded spacing and stronger visual separation.
- **Enhanced Focus Indicators:** visible focus outlines for interactive controls.
- **Simplified Solid Canvas:** suppresses camouflage textures behind text for a less visually busy presentation.
- **Reduced Motion:** follows system preference or allows the user to choose reduced or standard animations.
- **Touch and control accessibility:** interactive targets are designed for at least 48dp where applicable; labels, button roles, selected states, headings, and live-region announcements are supplied for supported controls.
- **Keyboard and switch semantics:** focusable controls and activation semantics are implemented.
- **Forms and errors:** required/optional cues, format guidance, announced validation messages, focus movement to invalid fields, and focus restoration after dialogs.
- **Charts and status:** readiness/progress information has textual alternatives; status is not intended to rely on colour alone.
- **Consistent navigation:** shared navigation patterns adapt between bottom navigation on compact layouts and a navigation rail on larger layouts.
- **Themes:** 20 winter themes, including subtle camouflage options, with Light, Dark, and High-Contrast modes.
- **Localization:** accessibility-related labels and interface text are provided in the supported English (India) and Russian locales.

The Accessibility Settings Centre is reachable from multiple app entry points, including Settings, onboarding, the global top-bar accessibility action, and the Accessibility Statement.

## Verification Status and Boundaries

**Owner-confirmed physical phone acceptance:** The owner reports that physical-device testing and physical accessibility checks passed on the signed release APK from main CI run #189 (commit `ec3836c142630a0687c8392b5a7cbe07bc1cc1c3`). This is an owner-reported result for that exact tested build; it is not a claim that every device, Android/OEM version, assistive-technology combination, or later APK has been independently retested.

**Automated evidence:** The committed `docs/ACCESSIBILITY_TEST_RESULTS.md` reports 64 automated tests passed, 0 failed and 0 skipped. CI run #189 also passed its API 35 emulator instrumentation job. Automated and emulator tests do not replace physical acceptance.

**Still outstanding:** The following broader configurations have not been confirmed as passed and remain release-validation items:

- 200% text scaling on representative larger-screen hardware.
- Tablet, landscape, rotation, and split-screen layouts.
- OEM-specific navigation, notifications, and system settings.
- Physical export/import and share-target behaviour.
- Any additional device/assistive-technology combinations beyond the owner-confirmed run #189 phone assessment.

Main-branch CI run #205 passed API 35 emulator instrumentation, build and signed-APK verification. The subsequent main-branch run #215 on commit `dabe931589ce796d65e0bc800318076e2dac6d49` also passed build, unit tests, signing, signature verification and API 35 emulator instrumentation after the CI Bluetooth/KVM remediation. An earlier main-branch run (#199) built and signed an APK successfully, but its API 35 emulator instrumentation process crashed before any test case executed. That earlier event is recorded as an environment failure, not a passed test and not evidence of an application assertion failure. PR #9 records the diagnostic context.

Refer to:
- [Accessibility Requirements](docs/ACCESSIBILITY_REQUIREMENTS.md)
- [WCAG 2.2 AA self-assessment matrix](docs/ACCESSIBILITY_WCAG_2_2_AA_MATRIX.md)
- [Accessibility manual test matrix](docs/ACCESSIBILITY_MANUAL_TEST_MATRIX.md)
- [Accessibility known limitations](docs/ACCESSIBILITY_KNOWN_LIMITATIONS.md)
- [Accessibility test results](docs/ACCESSIBILITY_TEST_RESULTS.md)
- [Release checklist](docs/RELEASE_CHECKLIST.md)

## Reporting an Accessibility Barrier

Please report an accessibility or WCAG issue through a GitHub issue or email [cyber.litigation.advisor@gmail.com](mailto:cyber.litigation.advisor@gmail.com).

If possible, include:
- FrostReady version and screen/feature affected.
- Android version, device model, and display/font scale.
- Assistive technology and relevant settings (for example TalkBack, Switch Access, or external keyboard).
- Steps to reproduce and what you expected versus what happened.
- A screenshot or recording only if it contains no personal or household information.

Do not include private household records, unredacted backups, passwords, or device/account identifiers.

## Continuous Improvement

Accessibility findings are reviewed alongside functional defects and privacy/security issues. Fixes should include regression tests where practical. Physical-only checks must be recorded against the exact tested build and configuration; a passed phone assessment must not be generalized to untested tablet or larger-screen configurations.

**Accessibility / WCAG contact:** Er. Tapan Jatakia · [cyber.litigation.advisor@gmail.com](mailto:cyber.litigation.advisor@gmail.com)


## Latest main-branch verification update — run #219 (31 December 2026)

The current main commit `83e41f14eb4a335eb6894d3874f7f06f9c6f8084` passed [Android CI run #221](https://github.com/ErTapanJatakia/FrostReady/actions/runs/52927470317). The workflow passed build, 64 unit tests, instrumentation compilation, signed APK generation and signature verification, and API 35 emulator instrumentation (2/2 tests). The run used verified KVM hardware acceleration and Bluetooth isolation. This supersedes run #219 as the latest main-branch CI evidence; earlier Bluetooth/emulator crashes remain historical environment diagnostics and are not current failing checks.

Run #221's signed APK is the latest CI-green candidate (artifact ID `18313738238`, extracted size 1,603,492 bytes, SHA-256 `df10507fa73365548691a36aebbcbdd277d3d039bf7a6482a4b70ad6c824c42d`; artifact expires 14 January 2027). CI signature verification passed. The CI evidence does not extend the scope of owner-confirmed physical testing on run #189. Tablet, landscape, split-screen, 200% text scaling, OEM/assistive-technology combinations, and physical SAF export/import/share-target checks remain unverified unless separately recorded. WCAG 2.2 AA remains an engineering target and owner self-assessment, not independent certification.
