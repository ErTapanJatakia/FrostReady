# FrostReady — Manual Accessibility Verification Matrix

**Application:** FrostReady (`com.frostready.app` — Offline Winter-Readiness & Emergency Preparedness Manager)  
**Target Standard:** W3C WCAG 2.2 Level AA (Engineering Design Target)  
**Self-Assessor & WCAG Auditor:** **Er. Tapan Jatakia — WCAG Auditor**  
*Accessibility / WCAG email:* [cyber.litigation.advisor@gmail.com](mailto:cyber.litigation.advisor@gmail.com) | *Phone:* [+91 9664332984](tel:+919664332984) | *Portfolio:* [https://linktr.ee/ertapanjatakia](https://linktr.ee/ertapanjatakia)  
**Audit Phase:** Phase 2 Accessibility Hardening & Engineering Verification  
**Document Status:** Complete Manual Test Specifications & Device Execution Plan  

---

## 1. Important Auditor Disclosure & Execution Boundary

> **MANDATORY NON-CERTIFICATION AND PHYSICAL-DEVICE BOUNDARY NOTICE:**  
> This test matrix represents an engineering verification protocol designed to evaluate FrostReady against the W3C Web Content Accessibility Guidelines (WCAG) 2.2 Level AA criteria.  
> 
> FrostReady is **not independently certified or officially endorsed by the W3C, Google, or any third-party certification authority**. All conformance claims in this repository represent transparent internal engineering evaluations.  
>
> In accordance with rigorous accessibility auditing standards, **tests requiring physical Android hardware, spoken TalkBack auditory output, hardware Switch Access pedals, USB/Bluetooth keyboard interaction, physical ambient display luminance checks, or live OEM gesture navigation cannot be marked as passed in this automated cloud container environment**.  
>
> All physical device verification items below are strictly designated as **`NOT RUN / PENDING PHYSICAL DEVICE`**. They define the exact, non-negotiable test procedures reserved for Er. Tapan Jatakia upon deployment to physical reference devices.

---

## 2. Reference Device Inventory & Test Environments

The following reference hardware devices and operating system profiles are designated for physical verification:

| Profile ID | Device Model | Form Factor | Android OS | Resolution & Screen Size | Display Scaling | Font Scaling Range | Navigation Mode | Primary Assistive Technology |
|---|---|---|---|---|---|---|---|---|
| **DEV-REF-01** | Google Pixel 8 Pro | Large Phone | Android 15 (API 35) | 1344 × 2992 (6.7") | Default (412 dp) | 100%, 130%, 150%, 175%, 200% | Gesture Navigation | TalkBack 15.1, Voice Access |
| **DEV-REF-02** | Samsung Galaxy S23 | Standard Phone | Android 14 (OneUI 6.1) | 1080 × 2340 (6.1") | Large (360 dp) | 100%, 150%, 200% | 3-Button Navigation | TalkBack (OneUI), Switch Access |
| **DEV-REF-03** | Google Pixel 4a | Compact Phone | Android 13 (API 33) | 1080 × 2340 (5.8") | Default (360 dp) | 100%, 200% | Gesture Navigation | TalkBack, High Contrast Text |
| **DEV-REF-04** | Google Pixel Tablet | Tablet (Large Screen) | Android 15 (API 35) | 2560 × 1600 (10.95") | Default (800 dp) | 100%, 150%, 200% | 3-Button Navigation | Hardware USB/BT Keyboard, Mouse |
| **DEV-REF-05** | Lenovo Tab M8 | Budget Compact Tablet | Android 12 (API 31) | 800 × 1280 (8.0") | Large (533 dp) | 100%, 175% | 3-Button Navigation | Switch Access (2-Switch Step) |

---

## 3. Comprehensive Manual Test Case Specifications

Each manual test specification below details the verification scope, target WCAG criteria, execution steps, expected accessibility behavior, and current audit status.

### Area 1: TalkBack Screen Reader Verification

#### `A11Y-MAN-01`: TalkBack Navigation & Screen Transition Announcements
- **Scope:** All 23 application screens, TopBar chrome, Bottom Navigation bar, and Navigation Rail.
- **Target WCAG Criteria:** 1.1.1 Non-text Content, 1.3.1 Info and Relationships, 2.4.2 Page Titled, 4.1.2 Name, Role, Value.
- **Reference Environment:** `DEV-REF-01` (Pixel 8 Pro, Android 15, TalkBack 15.1, `en-IN` & `ru-RU`).
- **Test Procedure:**
  1. Enable TalkBack via Volume Key shortcut or System Accessibility settings.
  2. Launch FrostReady from the launcher icon.
  3. Perform a linear right-swipe gesture through all items on the Splash screen, Onboarding pages, and main Dashboard.
  4. Navigate between tabs: Dashboard, Categories, Checklist, Supplies, Maintenance.
  5. Open secondary screens: Search, Settings, Theme Settings, Reminder Settings, Accessibility Settings, About, Help, Privacy Policy, Accessibility Statement.
  6. Verify spoken announcements on every transition.
- **Expected Behavior:**
  - Screen transitions immediately announce the window title (`accessibilityPaneTitle` / TopBar title), e.g., "Dashboard, FrostReady" or "Accessibility Settings".
  - Navigation tabs announce their name, position ("Tab 1 of 5"), and selection state ("Selected" or "Not selected").
  - Icons and action buttons have meaningful spoken labels ("Search", "Accessibility", "Settings", "Back"). Decorative icons inside buttons are silent (`IMPORTANT_FOR_ACCESSIBILITY_NO`).
- **Actual Result:** `NOT RUN / PENDING PHYSICAL DEVICE`
- **Evidence / Observations:** Robolectric tests verify `accessibilityPaneTitle`, `contentDescription`, `isSelected`, and `Button` class role attributes. Physical auditory speech synthesis verification pending device execution.
- **Defect & Remediation Reference:** `A11Y-TRK-01` (Assessor: Er. Tapan Jatakia).

#### `A11Y-MAN-02`: TalkBack Checklist, Maintenance & Toggle Focus Continuity
- **Scope:** Checklist screen, Task cards, Maintenance records, Checkboxes, Category filters.
- **Target WCAG Criteria:** 1.3.1 Info and Relationships, 2.4.3 Focus Order, 4.1.2 Name, Role, Value.
- **Reference Environment:** `DEV-REF-02` (Galaxy S23, Android 14, TalkBack, Russian locale `ru-RU`).
- **Test Procedure:**
  1. Open Checklist screen with "Pending" filter active.
  2. Swipe to the first pending task checkbox and double-tap to toggle it to completed.
  3. Observe TalkBack focus landing and speech announcement.
  4. Switch filter to "All" tasks; locate a completed task and double-tap to toggle it back to pending.
  5. Repeat on Maintenance screen with "Pending" filter active.
- **Expected Behavior:**
  - Checkbox state is announced before and after activation ("Checked", "Not checked" or "Отмечено", "Не отмечено").
  - When the toggled item leaves the list (under "Pending" filter), focus shifts predictably to the polite summary count label ("5 remaining") without jumping to the top of the window or losing focus entirely.
  - When the item remains in the list (under "All" filter), focus stays on the newly updated checkbox.
- **Actual Result:** `NOT RUN / PENDING PHYSICAL DEVICE`
- **Evidence / Observations:** Logic verified in `ComprehensiveAccessibilityTest.checklistAndMaintenance_preservePredictableFocusAfterCompletionToggle`. Auditory TalkBack earcon/speech verification pending physical device.
- **Defect & Remediation Reference:** `A11Y-TRK-02` (Assessor: Er. Tapan Jatakia).

#### `A11Y-MAN-03`: TalkBack Form Dialogs & Error Announcements
- **Scope:** Add/Edit Task Dialog, Add/Edit Supply Dialog, Add/Edit Maintenance Dialog.
- **Target WCAG Criteria:** 1.3.1 Info and Relationships, 2.4.3 Focus Order, 3.3.1 Error Identification, 3.3.2 Labels or Instructions, 4.1.3 Status Messages.
- **Reference Environment:** `DEV-REF-01` (Pixel 8 Pro, Android 15, TalkBack).
- **Test Procedure:**
  1. Open Add Task dialog.
  2. Swipe through all input fields: Title, Category, Priority, Due Date, Notes.
  3. Leave Title empty and activate "Save" button.
  4. Observe error handling and focus displacement.
  5. Enter a title, activate Save, and verify focus return to the originating FAB or list.
- **Expected Behavior:**
  - Every field announces its visible label followed by "(Required)" or "(Optional)" via `labelFor`.
  - Date input announces the expected format helper ("YYYY-MM-DD" or localized).
  - Activating Save with errors immediately announces the error summary via `ACCESSIBILITY_LIVE_REGION_ASSERTIVE` and moves focus to the first invalid field.
  - Dismissing or completing the dialog returns focus to the calling button on the background screen.
- **Actual Result:** `NOT RUN / PENDING PHYSICAL DEVICE`
- **Evidence / Observations:** Robolectric tests verify `labelFor`, `ACCESSIBILITY_LIVE_REGION_ASSERTIVE`, and focus displacement. Real screen reader earcon and focus-trap resistance pending physical device.
- **Defect & Remediation Reference:** `A11Y-TRK-03` (Assessor: Er. Tapan Jatakia).

---

### Area 2: Switch Access & Motor Accessibility

#### `A11Y-MAN-04`: Switch Access Sequential Navigation & Item Activation
- **Scope:** Entire application; 2-switch step scanning and 1-switch auto scanning.
- **Target WCAG Criteria:** 2.1.1 Keyboard, 2.1.2 No Keyboard Trap, 2.4.3 Focus Order, 2.4.7 Focus Visible.
- **Reference Environment:** `DEV-REF-05` (Lenovo Tab M8, Android 12) & `DEV-REF-02` (Galaxy S23, Android 14).
- **Test Procedure:**
  1. Configure Android Switch Access with two switches (Switch 1: Next, Switch 2: Select).
  2. Navigate through the Onboarding wizard to completion.
  3. Step through the Dashboard, navigate to Checklist, toggle a task, and open a dialog.
  4. Step into the dialog, fill fields using the on-screen keyboard, and save.
- **Expected Behavior:**
  - The scanning highlight encompasses all interactive controls with high-contrast outlines (`focusStroke`).
  - Scanning traversal follows a logical top-to-bottom, left-to-right hierarchy.
  - Dialogs cleanly trap scan focus inside the modal until dismissed, then restore focus to the calling view.
  - No infinite scanning loops or non-interactive element traps.
- **Actual Result:** `NOT RUN / PENDING PHYSICAL DEVICE`
- **Evidence / Observations:** Keyboard activation handlers (`KEYCODE_DPAD_CENTER`, `KEYCODE_ENTER`, `KEYCODE_SPACE`) and focusable flags verified in unit tests. Hardware switch pedal verification pending.
- **Defect & Remediation Reference:** `A11Y-TRK-04` (Assessor: Er. Tapan Jatakia).

---

### Area 3: Hardware Keyboard Navigation

#### `A11Y-MAN-05`: Hardware Keyboard Traversal, Visible Focus & Activation
- **Scope:** USB/Bluetooth physical keyboard connected to phone or tablet.
- **Target WCAG Criteria:** 2.1.1 Keyboard, 2.1.2 No Keyboard Trap, 2.4.3 Focus Order, 2.4.7 Focus Visible.
- **Reference Environment:** `DEV-REF-04` (Pixel Tablet, Android 15, USB-C Keyboard).
- **Test Procedure:**
  1. Connect a physical USB-C/Bluetooth keyboard.
  2. Press `Tab` repeatedly to cycle through top-bar actions, navigation rail items, content cards, and action buttons.
  3. Use `Shift + Tab` to cycle backward.
  4. Press `Enter` and `Space` on custom chips, cards, buttons, and switches.
  5. Press `Escape` inside dialogs, dropdown menus, and the Search screen.
- **Expected Behavior:**
  - Every focusable control displays a crisp, high-contrast focus indicator (`focusStroke` >= 2dp, >= 3dp in Enhanced Focus mode).
  - `Enter` and `Space` reliably activate all custom controls (chips, cards, buttons).
  - `Escape` dismisses open dialogs and returns focus to the calling view.
  - Navigation rail items receive focus in natural top-to-bottom order.
- **Actual Result:** `NOT RUN / PENDING PHYSICAL DEVICE`
- **Evidence / Observations:** Verified synthetic key event dispatch (`KeyEvent.KEYCODE_ENTER`, `KeyEvent.KEYCODE_SPACE`) in `ComprehensiveAccessibilityTest.keyboardActivationAndSemantics_setPaneTitlesHeadingsAndEnterSpaceClick`. Physical keyboard traversal pending device test.
- **Defect & Remediation Reference:** `A11Y-TRK-05` (Assessor: Er. Tapan Jatakia).

---

### Area 4: Text Scaling & Layout Reflow (50% to 200%)

#### `A11Y-MAN-06`: Text Scaling at 100%, 130%, 150%, 175%, and 200%
- **Scope:** All 23 screens, dialogs, cards, badges, and navigation bars.
- **Target WCAG Criteria:** 1.4.4 Resize Text, 1.4.10 Reflow.
- **Reference Environment:** `DEV-REF-01` (Pixel 8 Pro) and `DEV-REF-03` (Pixel 4a, 360dp compact phone).
- **Test Procedure:**
  1. Open Accessibility Settings.
  2. Test text scale across discrete points: 100%, 130%, 150%, 175%, and 200%.
  3. Inspect every screen in both English (India) and Russian.
  4. Specifically inspect:
     - Onboarding screens (all 4 steps).
     - Dashboard Quick Metric tiles and Readiness Ring.
     - Checklist task items with multi-line titles and badges.
     - Responsive button pairs ("Apply" / "Cancel", "Save" / "Dismiss").
     - Bottom navigation labels and TopBar action icons.
- **Expected Behavior:**
  - Text scales cleanly across all 31 discrete 5% steps without compounding against system font scale.
  - At 200% on compact phones (<= 360dp), responsive button pairs stack vertically to maintain full text visibility.
  - Wrapping badge rows wrap to multiple lines without horizontal clipping or truncation.
  - Touch target sizes for interactive controls remain >= 48dp x 48dp.
  - Zero overlapping text elements or truncated critical instructions.
- **Actual Result:** `NOT RUN / PENDING PHYSICAL DEVICE`
- **Evidence / Observations:** Mathematical scaling, context wrapping, 5% increment steps, and layout bounds measured and verified in `ComprehensiveAccessibilityTest.textScaling_exhaustiveFivePercentIncrementsAndLayoutBounds`. Physical rendering verification across OEM screens pending.
- **Defect & Remediation Reference:** `A11Y-TRK-06` (Assessor: Er. Tapan Jatakia).

---

### Area 5: Themes & Contrast Verification

#### `A11Y-MAN-07`: All 20 Winter Themes in Light, Dark & High Contrast Modes
- **Scope:** 20 winter themes × Light & Dark (40 palettes) + High Contrast mode (41 total visual modes).
- **Target WCAG Criteria:** 1.4.1 Use of Color, 1.4.3 Contrast (Minimum), 1.4.11 Non-text Contrast.
- **Reference Environment:** `DEV-REF-01` (Pixel 8 Pro, OLED) and `DEV-REF-05` (Lenovo Tab M8, LCD).
- **Test Procedure:**
  1. Open Theme Settings.
  2. Select and preview each of the 20 winter themes:
     - Russian Winter Classic, Nordic Blizzard, Siberian Frost, Arctic Midnight, Glacial Ice,
     - Polar Night, Snow Camouflage, Winter Cabin, Altai Cedar, Frozen Baikal,
     - Aurora Borealis, Whiteout, Hearthside Glow, Silver Fir, Birch Forest,
     - Winter Twilight, Frosted Cranberry, Tundra Moss, Ice Stalactite, Steppe Snowstorm.
  3. Preview both Light and Dark modes for each theme.
  4. Test High Contrast mode.
  5. Check visual legibility in direct ambient daylight and indoor low-light environments.
  6. Enable Android system "Monochrome / Grayscale" mode and confirm that status information (overdue, priority, stock levels) remains immediately identifiable through text badges and iconography.
- **Expected Behavior:**
  - All body text and headings achieve >= 4.5:1 contrast against surfaces.
  - High Contrast mode achieves >= 7.0:1 contrast on text and >= 4.5:1 on UI components.
  - Graphical indicators (`ReadinessRingView`, progress bars, dividers, focus outlines) achieve >= 3.0:1 contrast.
  - No information is conveyed solely by color.
- **Actual Result:** `NOT RUN / PENDING PHYSICAL DEVICE`
- **Evidence / Observations:** WCAG relative luminance contrast ratios exhaustively proven via automated test `ComprehensiveAccessibilityTest.all40WinterPalettesAndHighContrast_meetCompleteWcag22ContrastTargets`. Ambient lighting and panel color calibration check pending physical device.
- **Defect & Remediation Reference:** `A11Y-TRK-07` (Assessor: Er. Tapan Jatakia).

---

### Area 6: Motion & Animation Control

#### `A11Y-MAN-08`: Reduced Motion Mode & System Animation Settings
- **Scope:** Splash screen loading indicator, Onboarding transitions, Dialog animations.
- **Target WCAG Criteria:** 2.2.2 Pause, Stop, Hide, 2.3.1 Three Flashes or Below Threshold.
- **Reference Environment:** `DEV-REF-01` (Pixel 8 Pro, Android 15).
- **Test Procedure:**
  1. Set system "Remove animations" toggle to ON in Android Accessibility settings.
  2. Launch FrostReady and observe the Splash screen.
  3. In FrostReady Accessibility Settings, verify that Reduced Motion is set to "Follow system (Reduced)".
  4. Test explicit in-app overrides: "Always reduce animations" and "Standard animations".
- **Expected Behavior:**
  - When animations are reduced, the indeterminate spinning progress bar on the Splash screen is replaced by static, screen-reader-announced loading text.
  - Screen transitions switch instantaneously without slide/fade transitions.
  - No strobing, flashing, or rapid motion occurs anywhere in the application.
- **Actual Result:** `NOT RUN / PENDING PHYSICAL DEVICE`
- **Evidence / Observations:** Logic verified in `ComprehensiveAccessibilityTest.reducedMotion_respectsAppOverrideAndSystemSetting`. Physical visual frame-rate inspection pending device test.
- **Defect & Remediation Reference:** `A11Y-TRK-08` (Assessor: Er. Tapan Jatakia).

---

### Area 7: Device Orientation & Screen Sizes

#### `A11Y-MAN-09`: Portrait and Landscape Orientation Across Phones and Tablets
- **Scope:** Splash, Onboarding, Dashboard, Checklist, Dialogs on Phone (360dp) and Tablet (800dp).
- **Target WCAG Criteria:** 1.3.4 Orientation, 1.4.10 Reflow.
- **Reference Environment:** `DEV-REF-01` (Pixel 8 Pro) & `DEV-REF-04` (Pixel Tablet).
- **Test Procedure:**
  1. Open the application on phone in portrait; rotate to landscape.
  2. Verify Splash screen, Onboarding, Dashboard, and Checklist in landscape orientation.
  3. Test on tablet in landscape: verify that the side Navigation Rail activates and provides direct access to all tabs.
  4. Open an Add Task dialog while in landscape on a small phone; verify that fields scroll vertically and the on-screen keyboard does not trap or obscure the Save button.
- **Expected Behavior:**
  - The application supports both portrait and landscape orientations without crashing or locking orientation.
  - Content wraps and scrolls vertically; no horizontal scrolling is required for primary text.
  - Tablets take advantage of the Navigation Rail layout for ergonomic edge navigation.
- **Actual Result:** `NOT RUN / PENDING PHYSICAL DEVICE`
- **Evidence / Observations:** Multi-width layouts (`320dp`, `360dp`, `600dp`, `800dp`) verified in Robolectric tests. Physical rotation and sensor responsiveness pending device test.
- **Defect & Remediation Reference:** `A11Y-TRK-09` (Assessor: Er. Tapan Jatakia).

---

### Area 8: System Bars & Window Insets

#### `A11Y-MAN-10`: Edge-to-Edge System Bars, Cutouts & Gesture Insets
- **Scope:** Status bar, Navigation bar, Display cutouts (notches / pinholes), Soft keyboard (IME).
- **Target WCAG Criteria:** 2.4.11 Focus Not Obscured (Minimum), 1.4.3 Contrast (Minimum).
- **Reference Environment:** `DEV-REF-01` (Pixel 8 Pro, Gesture Nav) and `DEV-REF-02` (Galaxy S23, 3-Button Nav).
- **Test Procedure:**
  1. Inspect status bar icons (clock, battery, Wi-Fi) on both Light and Dark themes to ensure proper icon contrast (dark icons on light bars, light icons on dark bars).
  2. Verify that top-bar titles and actions sit cleanly below display cutouts and status bars.
  3. Verify that bottom navigation tabs and floating action buttons sit above the gesture navigation pill / 3-button navigation bar.
  4. Open an input field to display the software keyboard; verify that focused fields scroll above the keyboard without being obscured.
- **Expected Behavior:**
  - Zero overlap between system chrome and interactive application elements.
  - Interactive touch targets reserve at least 48dp x 48dp outside gesture exclusion zones.
  - System bar icons remain fully legible against dynamic theme header and navigation colors.
- **Actual Result:** `NOT RUN / PENDING PHYSICAL DEVICE`
- **Evidence / Observations:** Verified mathematically in `LaunchOnboardingInsetsTest.windowInsets_protectsGestureAnd3ButtonNavCutoutsLightDarkAnd200FontScale`. Physical OEM cutout alignment pending device test.
- **Defect & Remediation Reference:** `A11Y-TRK-10` (Assessor: Er. Tapan Jatakia).

---

### Area 9: Localization (English (India) & Russian)

#### `A11Y-MAN-11`: Bilingual Accessibility Content, Headings & Plural Rules
- **Scope:** All 23 screens, localized accessibility announcements, dates, and plural suffixes.
- **Target WCAG Criteria:** 3.1.2 Language of Parts, 2.4.6 Headings and Labels.
- **Reference Environment:** `DEV-REF-01` (`en-IN`) and `DEV-REF-02` (`ru-RU`).
- **Test Procedure:**
  1. Switch language to English (India) via Settings.
  2. Verify that dates format according to Indian conventions (DD/MM/YYYY) and numbers/labels use appropriate terminology.
  3. Switch language to Russian (`ru-RU`).
  4. Verify that Russian labels, headings, plural suffixes (дней, дня, день), and accessibility announcements are natural, complete, and free from truncation or clipped characters.
  5. Check TalkBack pronunciation with Russian TTS engine active.
- **Expected Behavior:**
  - 100% of user-facing copy and accessibility descriptions are fully translated in both locales.
  - No untranslated English strings appear when Russian is selected.
  - Text expansion in Russian does not cause text clipping or overlap at large font scales.
- **Actual Result:** `NOT RUN / PENDING PHYSICAL DEVICE`
- **Evidence / Observations:** Full string parity across `values/`, `values-en-rIN/`, and `values-ru/` verified; date formatting and notification strings verified in `ComprehensiveAccessibilityTest.notifications_useLocaleFormattingExplicitActionAndDoNotLeakAccessibilityPrefs`. Speech pronunciation pending physical device.
- **Defect & Remediation Reference:** `A11Y-TRK-11` (Assessor: Er. Tapan Jatakia).

---

### Area 10: Onboarding & Launch Screen Presentation

#### `A11Y-MAN-12`: Splash Launch Presentation & Onboarding Accessibility
- **Scope:** Splash launch screen (5-second window), 4 Onboarding pages, WCAG 2.2 AA Badge.
- **Target WCAG Criteria:** 2.2.1 Timing Adjustable, 1.1.1 Non-text Content, 2.4.5 Multiple Ways.
- **Reference Environment:** `DEV-REF-01` (Pixel 8 Pro, Android 15).
- **Test Procedure:**
  1. Fresh launch FrostReady: observe Splash screen logo and WCAG 2.2 AA badge.
  2. Allow 5 seconds to elapse without touching the screen; confirm automatic transition to Onboarding.
  3. Re-launch and immediately tap the screen; confirm instant continuation to Onboarding without waiting.
  4. Perform linear TalkBack sweep on Onboarding:
     - Verify page title and illustration content description.
     - Verify Accessibility Settings shortcut in Onboarding top header.
     - Verify Accessibility Statement button on Onboarding step 4 prior to completing setup.
     - Inspect WCAG 2.2 AA badge: confirm it renders undistorted with the approved `wcag_badge_desc` ("WCAG 2.2 AA blue badge indicating a self-assessed target only, not an independent certification").
- **Expected Behavior:**
  - Tap-anywhere or Continue button bypasses 5-second Splash presentation immediately.
  - Users can access Accessibility Settings and the Accessibility Statement directly from Onboarding before entering the main application.
  - The WCAG badge is clear, undistorted, and transparently described as a self-assessed target.
- **Actual Result:** `NOT RUN / PENDING PHYSICAL DEVICE`
- **Evidence / Observations:** Verified in `LaunchOnboardingInsetsTest` and `ComprehensiveAccessibilityTest.semantics_rolesStateDescriptionsHeadingsRequiredMarkersAndNavigationSemantics`. Real TalkBack interaction pending device test.
- **Defect & Remediation Reference:** `A11Y-TRK-12` (Assessor: Er. Tapan Jatakia).

---

## 4. Manual Verification Execution & Tracking Summary

| Test Case ID | Scope | Target WCAG Level | Automated Pre-check | Physical Device Status | Auditor Sign-off |
|---|---|---|---|---|---|
| `A11Y-MAN-01` | TalkBack Navigation & Chrome | Level A, AA | Passed in Robolectric | `NOT RUN / PENDING PHYSICAL DEVICE` | Er. Tapan Jatakia |
| `A11Y-MAN-02` | TalkBack Checklist & Focus | Level A | Passed in Robolectric | `NOT RUN / PENDING PHYSICAL DEVICE` | Er. Tapan Jatakia |
| `A11Y-MAN-03` | TalkBack Form Dialogs & Errors | Level A, AA | Passed in Robolectric | `NOT RUN / PENDING PHYSICAL DEVICE` | Er. Tapan Jatakia |
| `A11Y-MAN-04` | Switch Access Scanning | Level A, AA | Passed in Robolectric | `NOT RUN / PENDING PHYSICAL DEVICE` | Er. Tapan Jatakia |
| `A11Y-MAN-05` | Hardware Keyboard Traversal | Level A, AA | Passed in Robolectric | `NOT RUN / PENDING PHYSICAL DEVICE` | Er. Tapan Jatakia |
| `A11Y-MAN-06` | Text Scaling (50%–200%) | Level AA | Passed in Robolectric | `NOT RUN / PENDING PHYSICAL DEVICE` | Er. Tapan Jatakia |
| `A11Y-MAN-07` | Themes & Contrast (40 Palettes) | Level AA | Passed in Robolectric | `NOT RUN / PENDING PHYSICAL DEVICE` | Er. Tapan Jatakia |
| `A11Y-MAN-08` | Reduced Motion Mode | Level A | Passed in Robolectric | `NOT RUN / PENDING PHYSICAL DEVICE` | Er. Tapan Jatakia |
| `A11Y-MAN-09` | Orientation & Screen Sizes | Level AA | Passed in Robolectric | `NOT RUN / PENDING PHYSICAL DEVICE` | Er. Tapan Jatakia |
| `A11Y-MAN-10` | System Bars & Insets | Level AA | Passed in Robolectric | `NOT RUN / PENDING PHYSICAL DEVICE` | Er. Tapan Jatakia |
| `A11Y-MAN-11` | Localization (en-IN & ru-RU) | Level A, AA | Passed in Robolectric | `NOT RUN / PENDING PHYSICAL DEVICE` | Er. Tapan Jatakia |
| `A11Y-MAN-12` | Launch & Onboarding UX | Level A, AA | Passed in Robolectric | `NOT RUN / PENDING PHYSICAL DEVICE` | Er. Tapan Jatakia |

---

## 5. Auditor Sign-Off & Physical Protocol

- **Auditor:** Er. Tapan Jatakia — WCAG Auditor
- **Accessibility / WCAG contact:** `cyber.litigation.advisor@gmail.com` | `+91 9664332984` | `https://linktr.ee/ertapanjatakia`
- **Verification Rule:** Conformance to WCAG 2.2 Level AA is an engineering target. No test in this matrix shall be marked as `MANUAL VERIFICATION PASSED` until executed, observed, and signed off on the designated physical reference devices.
