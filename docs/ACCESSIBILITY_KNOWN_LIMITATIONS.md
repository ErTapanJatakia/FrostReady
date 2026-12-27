# FrostReady — Accessibility Known Limitations & Physical Device Boundary

**Application:** FrostReady (`com.frostready.app` — Offline Winter-Readiness & Emergency Preparedness Manager)  
**Target Standard:** W3C Web Content Accessibility Guidelines (WCAG) 2.2 Level AA (Engineering Design Target)  
**Owner & Self-Assessor:** **Er. Tapan Jatakia — WCAG Auditor**  
*Accessibility / WCAG email:* [cyber.litigation.advisor@gmail.com](mailto:cyber.litigation.advisor@gmail.com) | *Phone:* [+91 9664332984](tel:+919664332984) | *Portfolio:* [https://linktr.ee/ertapanjatakia](https://linktr.ee/ertapanjatakia)  
**Document Status:** Official Auditor Disclosure & Physical Verification Protocol  

---

## 1. Purpose & Transparent Auditor Statement

This document details the known technical, architectural, and environmental limitations of the FrostReady accessibility implementation.

> **CRITICAL DISCLOSURE ON NON-CERTIFICATION & HEADLESS TESTING:**  
> FrostReady is designed to align with WCAG 2.2 Level AA standards as an engineering objective. It is **not independently certified or officially endorsed by the W3C, Google, or any external certification authority**.  
>
> While automated unit and Robolectric test suites verify 100% of programmable accessibility semantics, mathematical contrast ratios, typography bounds, and focus management algorithms, **automated tests cannot substitute for real human evaluation with assistive technologies on physical hardware**.  
>
> Therefore, all test items requiring human listening, physical motor gestures, or real optical display inspection are designated as **`NOT RUN / PENDING PHYSICAL DEVICE`**. They are explicitly scheduled for physical execution by Er. Tapan Jatakia.

---

## 2. Headless Container & Simulation Boundaries

The following testing limitations exist within the cloud-based Linux build environment and cannot be verified without physical hardware:

### 2.1 Auditory & Speech Synthesis Verification (TalkBack)
- **Limitation:** The headless execution container does not possess physical audio output hardware or an active Google Speech Synthesis (TTS) runtime.
- **Impact:** Robolectric tests verify that `contentDescription`, `accessibilityPaneTitle`, `isAccessibilityHeading`, and `accessibilityLiveRegion` properties are set correctly on the Android view hierarchy. However, real-time auditory pacing, speech pronunciation of abbreviations (e.g., Russian "г." for year, "кВт" for kilowatt), inflection, and earcon audio cues cannot be heard or evaluated in this environment.
- **Physical Verification Action:** Er. Tapan Jatakia will execute TalkBack audio testing (`A11Y-MAN-01`, `A11Y-MAN-02`, `A11Y-MAN-03`) on a physical Google Pixel 8 Pro running Android 15 and Samsung Galaxy S23 running Android 14.

### 2.2 Hardware Switch Access & External Input Devices
- **Limitation:** Physical Bluetooth/USB accessibility switches, foot pedals, and external keyboards cannot be physically connected to the cloud execution container.
- **Impact:** Automated tests simulate key codes (`KEYCODE_ENTER`, `KEYCODE_SPACE`, `KEYCODE_DPAD_CENTER`) and verify focusability flags. However, real switch debounce characteristics, scanning cadence, and hardware timing cannot be verified without physical hardware.
- **Physical Verification Action:** Switch Access testing (`A11Y-MAN-04`) will be performed on physical Lenovo Tab M8 and Samsung Galaxy S23 devices using a 2-switch step-scanning setup.

### 2.3 Optical Display Panels, Ambient Lighting & OLED Gamma
- **Limitation:** Automated contrast tests evaluate mathematical relative luminance formulas ($L_1/L_2$) based on sRGB color hex codes.
- **Impact:** Real display panels (e.g., Samsung Dynamic AMOLED 2X, budget IPS LCDs) feature varying color gamuts, ambient light reflections, peak nit brightness, and viewing angle shifts that cannot be measured via software mathematics alone.
- **Physical Verification Action:** Er. Tapan Jatakia will inspect all 20 theme palettes in Light and Dark modes (`A11Y-MAN-07`) under direct sunlight ($> 10,000\text{ lux}$) and in a dark room ($< 10\text{ lux}$) on OLED and LCD hardware.

### 2.4 Physical Touch Accuracy & Motor Jitter
- **Limitation:** Headless automated tests verify that layouts assign width and height dimensions $\ge 48\text{dp}$.
- **Impact:** Real human finger contact area, thumb reach zones on large screens (e.g., Pixel 8 Pro in one-handed use), and edge-gesture conflicts cannot be physically experienced in a headless simulator.
- **Physical Verification Action:** Physical ergonomics and edge tap usability (`A11Y-MAN-10`) will be verified on reference handheld devices.

---

## 3. Platform-Level Technical Constraints

### 3.1 Android OS System-Wide Text Spacing Override (WCAG 1.4.12)
- **Constraint:** Unlike desktop web browsers (where users can inject custom CSS for `line-height`, `letter-spacing`, and `word-spacing`), the native Android operating system provides only a global `fontScale` setting and a system "Bold text" toggle. There is no OS-level setting for users to adjust letter-spacing or word-spacing across native apps.
- **Remediation Implemented:** FrostReady includes an internal **Increased Readability** mode in its Accessibility Settings Centre. When enabled, it systematically expands card padding, increases line heights, strengthens dividers to $\ge 2\text{dp}$, and boosts container borders, providing enhanced visual spacing without relying on non-existent Android platform APIs.

### 3.2 External Application Hand-off (Email, Phone, Web Links)
- **Constraint:** When users activate external contact links (e.g., tapping "Email Publisher" or "Call Publisher" in the Accessibility Statement), the operating system delegates handling to the user's configured default email client or phone dialer.
- **Remediation Implemented:** FrostReady ensures that the initiating button clearly indicates the external nature of the action (e.g., "Email Publisher (Opens external email client)"), but accessibility within third-party external applications is outside FrostReady's control.

---

## 4. Physical Reference Device Verification Checklist

The following physical verification checklist is assigned to **Er. Tapan Jatakia — WCAG Auditor** for post-build execution:

| Step # | Verification Item | Target Device | Assistive Technology | Acceptance Criterion | Status |
|---|---|---|---|---|---|
| 1 | Splash 5s launch & tap-to-continue | Pixel 8 Pro | TalkBack 15.1 | Tap anywhere proceeds immediately; TalkBack announces logo and WCAG badge clearly. | Pending Device |
| 2 | Onboarding TalkBack sweep | Galaxy S23 | TalkBack (OneUI) | All 4 steps read in logical order; Accessibility Settings shortcut works from header. | Pending Device |
| 3 | Checklist toggle & focus continuity | Pixel 4a | TalkBack 15.1 | Completing task under "Pending" filter shifts focus predictably to count summary. | Pending Device |
| 4 | Switch Access 2-switch traversal | Lenovo Tab M8 | Switch Access | All dashboard tiles, checklist items, and dialog fields selectable via 2 switches. | Pending Device |
| 5 | Hardware keyboard Tab & Enter | Pixel Tablet | USB-C Keyboard | Tab cycles all controls; focus rings visible; Enter/Space activates; Escape dismisses dialogs. | Pending Device |
| 6 | 200% Text Scaling visual inspection | Pixel 4a (360dp) | System Font Scale 2.0x | Zero text overlap; responsive pairs stack vertically; wrapping badge rows wrap cleanly. | Pending Device |
| 7 | All 20 themes daylight inspection | Pixel 8 Pro (OLED) | Human Visual Inspection | All text legible under direct sunlight; high contrast mode achieves $> 7:1$ contrast. | Pending Device |
| 8 | Russian localization & plural rules | Galaxy S23 | Russian Locale (`ru-RU`) | All headings, badges, and announcements fully translated; zero truncated Russian strings. | Pending Device |

---

## 5. Accessibility Barrier Reporting & Contact Information

If you encounter any accessibility barrier or have feedback regarding the accessibility implementation in FrostReady, please contact the auditor directly:

- **Auditor:** Er. Tapan Jatakia — WCAG Auditor
- **Accessibility / WCAG contact email:** `cyber.litigation.advisor@gmail.com`
- **Phone:** `+91 9664332984`
- **Portfolio & Verification Credentials:** `https://linktr.ee/ertapanjatakia`
- **Remediation Commitment:** All reported accessibility barriers are triaged as priority engineering issues and tracked with remediation verification on physical hardware.
