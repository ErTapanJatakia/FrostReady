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
- **Keyboard and switch semantics:** focusable controls and activation semantics are implemented; actual hardware operation still requires physical testing.
- **Forms and errors:** required/optional cues, format guidance, announced validation messages, focus movement to invalid fields, and focus restoration after dialogs.
- **Charts and status:** readiness/progress information has textual alternatives; status is not intended to rely on colour alone.
- **Consistent navigation:** shared navigation patterns adapt between bottom navigation on compact layouts and a navigation rail on larger layouts.
- **Themes:** 20 winter themes, including subtle camouflage options, with Light, Dark, and High-Contrast modes.
- **Localization:** accessibility-related labels and interface text are provided in the supported English (India) and Russian locales.

The Accessibility Settings Centre is reachable from multiple app entry points, including Settings, onboarding, the global top-bar accessibility action, and the Accessibility Statement.

## Known Limitations and Verification Status

Automated JVM/Robolectric tests cover implemented semantics, contrast calculations, text-scaling logic, focus behaviour, layouts, and regression cases. CI also builds and runs Android instrumentation tests on an API 35 emulator.

Automated and emulator tests do **not** establish that the app is fully usable with real assistive technology or on every device. The following require human physical-device verification and must not be represented as passed until performed and recorded:

- TalkBack spoken output, pronunciation, announcements, and navigation order.
- Hardware Switch Access scanning and activation.
- External keyboard traversal and visible focus on physical devices.
- Real-screen clipping, glare, brightness, display contrast, and touch ergonomics.
- 200% text scaling and tablet/landscape/split-screen behaviour on representative hardware.
- OEM-specific navigation, notifications, and system settings.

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

Accessibility findings are reviewed alongside functional defects and privacy/security issues. Fixes should include regression tests where practical, and physical-only checks should remain clearly marked as pending until someone has actually completed them.

**Accessibility / WCAG contact:** Er. Tapan Jatakia · [cyber.litigation.advisor@gmail.com](mailto:cyber.litigation.advisor@gmail.com)
