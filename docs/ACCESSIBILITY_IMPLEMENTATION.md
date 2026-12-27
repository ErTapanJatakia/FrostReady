# FrostReady — Comprehensive Accessibility Architecture & Implementation Guide

**Application:** FrostReady (`com.frostready.app` — Offline Winter-Readiness & Emergency Preparedness Manager)  
**Target Standard:** W3C Web Content Accessibility Guidelines (WCAG) 2.2 Level AA (Engineering Design Target)  
**Owner & Self-Assessor:** **Er. Tapan Jatakia — WCAG Auditor**  
*Accessibility / WCAG email:* [cyber.litigation.advisor@gmail.com](mailto:cyber.litigation.advisor@gmail.com) | *Phone:* [+91 9664332984](tel:+919664332984) | *Portfolio:* [https://linktr.ee/ertapanjatakia](https://linktr.ee/ertapanjatakia)  
**Document Status:** Complete Architecture & Engineering Reference  

---

## 1. Executive Summary & Design Target

FrostReady is engineered from the ground up to achieve strict alignment with **WCAG 2.2 Level AA** as a primary software design target. Rather than treating accessibility as an afterthought or a superficial checklist, the application integrates accessible design principles into every subsystem: core typography, theme palette computation, focus navigation, assistive technology semantics, form validation, dynamic layout reflow, and offline persistence.

### Transparent Non-Certification Disclosure
FrostReady is **not independently certified or officially endorsed by the W3C, Google, or any external accessibility certification body**. All conformance claims in this repository represent thorough internal engineering evaluations. Automated unit and Robolectric tests verify deterministic accessibility properties (contrast ratios, semantics flags, touch targets, preference persistence, focus restoration logic, and layout bounds); interactive verification on physical hardware (TalkBack audio output, physical Switch pedals, hardware keyboard traversal, and real display panels) is reserved for Er. Tapan Jatakia on designated physical reference devices.

---

## 2. Core Architectural Subsystems

### 2.1 Centralized Accessibility Engine (`A11yHelper.kt`)
The accessibility engine (`com.frostready.app.ui.accessibility.A11yHelper`) provides consistent accessibility semantics across all Android API levels (API 23 to 35+):

- **Heading Semantics (`setHeading`):** Marks `TextView` headers with `isAccessibilityHeading = true` (API 28+), enabling TalkBack users to jump directly between major sections using the heading rotor navigation mode.
- **Pane Titles (`setPaneTitle`):** Assigns `accessibilityPaneTitle` (API 28+) to major container views upon screen transitions. When a user navigates between screens (e.g., Dashboard to Accessibility Settings), TalkBack immediately announces the new screen context without requiring a manual swipe.
- **Live Regions (`setAssertiveLiveRegion`, `setPoliteLiveRegion`):**
  - *Assertive:* Used for critical form validation banners and error summaries, prompting immediate announcement by the screen reader.
  - *Polite:* Used for non-disruptive dynamic feedback, such as filtered task count updates and readiness tier announcements, allowing the screen reader to finish its current utterance before speaking.
- **Control & Label Association (`linkLabelToControl`):** Uses Android's `labelFor` API to programmatically associate visible label `TextView` instances with their target `EditText` or `Spinner` controls. If no explicit content description is present, the control adopts the label text automatically.
- **Button Semantics & Keyboard Activation (`applyButtonSemantics`):** Ensures that custom interactive layouts (e.g., clickable cards, chips, and icon action containers) announce their role as `android.widget.Button` in TalkBack. Additionally, it attaches an `OnKeyListener` that triggers click actions upon receiving `KEYCODE_ENTER`, `KEYCODE_NUMPAD_ENTER`, `KEYCODE_SPACE`, or `KEYCODE_DPAD_CENTER`, enabling standard hardware keyboard and Switch Access operation.
- **Disabled State Semantics (`applyDisabledSemantics`):** Marks non-interactive buttons with `isEnabled = false` and assigns an explicit localized `stateDescription` (`R.string.a11y_disabled_state`) so screen reader users understand that the control is currently unavailable.
- **Reduced Motion Resolution (`prefersReducedMotion`):** Unifies the app-level user preference (`ReducedMotionMode`: `FOLLOW_SYSTEM`, `ALWAYS_REDUCE`, `STANDARD`) with the underlying Android OS `Settings.Global.ANIMATOR_DURATION_SCALE`. When reduced motion is preferred, indeterminate animations (such as the Splash progress indicator) are replaced with static, accessible indicators.

---

### 2.2 Dynamic Typography & Non-Compounding Text Scaling

FrostReady implements an advanced typography scaling pipeline managed via `AppPreferencesStore` and `LocaleHelper`:

```
┌─────────────────────────────────┐      ┌───────────────────────────────┐
│ System Font Scale (e.g., 1.30f) │      │ App Text Scale (50%–200%)     │
└────────────────┬────────────────┘      └───────────────┬───────────────┘
                 │                                       │
                 ▼                                       ▼
    ┌─────────────────────────────────────────────────────────┐
    │ LocaleHelper.resolveEffectiveFontScale()                │
    │ - Clamps to [0.50f, 2.00f]                              │
    │ - Snaps to discrete 5% increment steps                  │
    │ - Checks 'respectSystemLargerText' override             │
    │ - Prevents double-scaling on repeated context wrapping  │
    └────────────────────────────┬────────────────────────────┘
                                 │
                                 ▼
              ┌──────────────────────────────────────┐
              │ Wrapped Context Configuration        │
              │ (resources.configuration.fontScale)  │
              └──────────────────────────────────────┘
```

1. **Granularity & Bounds:** Text scaling spans from **50% (0.50x)** minimum to **200% (2.00x)** maximum in exact **5% increments** (31 discrete levels: 50%, 55%, 60%, ..., 195%, 200%).
2. **Double-Scaling Prevention:** In standard Android applications, wrapping an already-scaled context can cause exponential compounding (`scale * scale`). `LocaleHelper.wrapContext` explicitly sets the final calculated `fontScale` on a fresh `Configuration` instance, ensuring deterministic scaling regardless of the number of context re-wraps.
3. **Respect Larger System Font Size:** When enabled, if the user's Android system font size is set higher than the app's custom scale, the application respects the larger system size to prevent accidental reduction of accessibility accommodations.
4. **Interactive Adjustability:** The Accessibility Settings screen features a 30-step `SeekBar` accompanied by accessible `-5%` and `+5%` stepper buttons, ensuring that users with fine motor impairments can adjust text size incrementally without needing to drag a slider handle. A live sample preview displays real-time rendering changes before settings are committed.

---

### 2.3 Theming, Contrast & Visual Modes (`FrostTheme.kt`)

FrostReady provides **20 distinctive winter theme palettes**, each supporting both **Light** and **Dark** variants (40 total palettes), plus a dedicated high-legibility **High Contrast** mode:

#### Algorithmic Contrast Guarantee
Every color combination in every theme is evaluated against the W3C relative luminance formula:
$$\text{Contrast Ratio} = \frac{L_1 + 0.05}{L_2 + 0.05}$$

- **Body Text & Headings:** $\ge 4.5:1$ against surface and background colors ($\ge 7.0:1$ in High Contrast mode).
- **Interactive UI Components & Charts:** $\ge 3.0:1$ against adjacent surfaces for button strokes, checkboxes, progress bars, chart arcs, and focus outlines.
- **Focus Rings (`focusStroke`):** Evaluated at $\ge 3.0:1$ against all card and container surfaces, rendering in a 2dp stroke by default and expanding to 3dp in **Enhanced Focus Indicators** mode.

#### Special Visual Accessibility Modes
- **Increased Readability:** Thickens all container borders and card outlines to $\ge 2\text{dp}$, darkens secondary text, increases card padding, and boosts divider contrast.
- **Simplified Layout:** Suppresses decorative canvas textures (such as the Snow Camouflage background pattern), replacing them with solid, high-contrast, distraction-free surfaces.
- **High Contrast Theme:** Employs pure black (`#000000`), pure white (`#FFFFFF`), and vibrant high-contrast yellow (`#FFD600`) and cyan accents, achieving contrast ratios exceeding $12:1$ across all interface components.

---

### 2.4 Layout Reflow & Touch Targets (`FrostUi.kt`)

- **Touch Target Sizing:** All interactive elements—including primary buttons, secondary icons, navigation items, checkboxes, filter chips, and dialog actions—strictly reserve a minimum touch target of **$48\text{dp} \times 48\text{dp}$**.
- **Responsive Stacking (`responsivePair`):** On compact screens ($< 520\text{dp}$ width), when text scaling reaches or exceeds $145\%$, horizontal button pairs (such as "Save" and "Cancel") automatically reflow into a vertical stack to prevent text clipping or button compression.
- **Wrap Layout (`wrappingBadgeRow`):** Dynamic metadata chips (priority badges, due-date labels, stock indicators) are rendered in a custom wrapping container that automatically flows elements onto multiple lines, eliminating horizontal clipping even at $200\%$ font scale.
- **Scroll Containment:** Every screen body is enclosed within a vertical `ScrollView` with viewport filling enabled, ensuring that content expands smoothly without vertical or horizontal cutoff.

---

## 3. Screen-by-Screen Accessibility Coverage (All 23 Screens)

| Screen ID | Route / Component | Primary Accessibility Features | WCAG Alignment |
|---|---|---|---|
| **SCR-01** | Splash Launch Screen | Prominent logo with content description; approved WCAG 2.2 AA badge with non-certification disclaimer; 5-second presentation with instant tap-to-continue; static loading indicator in reduced-motion mode. | 1.1.1, 2.2.1, 2.2.2 |
| **SCR-02** | Onboarding Screen 1 (Welcome) | Heading semantics; accessible hero illustration; top header shortcut to Accessibility Settings; bottom navigation controls with $\ge 48\text{dp}$ targets. | 1.1.1, 1.3.1, 2.4.5 |
| **SCR-03** | Onboarding Screen 2 (Readiness) | Textual explanations of readiness weights (60% tasks, 20% supplies, 20% maintenance); accessible feature highlights; heading structure. | 1.3.1, 2.4.6 |
| **SCR-04** | Onboarding Screen 3 (Supplies) | Category breakdown; clear units of measurement; non-color status representations. | 1.3.1, 1.4.1 |
| **SCR-05** | Onboarding Screen 4 (Reminders) | Localized reminder permissions guidance; direct cross-link to Accessibility Statement prior to setup completion; WCAG 2.2 AA badge. | 1.1.1, 2.4.5, 3.3.2 |
| **SCR-06** | Dashboard | Accessible `ReadinessRingView` with composite percentage and level text; Quick Metrics cards; non-color overdue and urgent badges; polite live region for status summaries. | 1.1.1, 1.3.1, 1.4.1, 4.1.3 |
| **SCR-07** | Readiness Overview | Textual tabular representation (`a11y_readiness_table_*`) accompanying graphical charts; category percentage breakdowns; clear guidance for incomplete tasks. | 1.1.1, 1.3.1, 2.4.6 |
| **SCR-08** | Categories Screen | Clear heading hierarchy; Heating and Insulation guidance cards; non-positional category descriptions; direct drilldown actions. | 1.3.1, 2.4.6 |
| **SCR-09** | Checklist Screen | Custom checkboxes with role and state descriptions; polite count summaries; predictable focus restoration upon task completion; non-positional task cards. | 1.3.1, 2.4.3, 4.1.2 |
| **SCR-10** | Task Details Screen | Semantic label-value pairings; priority and due-date text badges; accessible edit and delete action buttons. | 1.3.1, 2.4.6, 4.1.2 |
| **SCR-11** | Supplies / Inventory Screen | Quantitative announcements with units; clear low-stock and sufficient-stock badges; polite summary counters; accessible FAB creation. | 1.3.1, 1.4.1, 4.1.2 |
| **SCR-12** | Supply Details Screen | Item details; inventory tracking status; confirmation dialogs for destructive delete operations. | 1.3.1, 3.3.4, 4.1.2 |
| **SCR-13** | Maintenance Screen | Recurrence interval descriptions; overdue and due-date text badges; predictable focus management upon record completion. | 1.3.1, 2.4.3, 4.1.2 |
| **SCR-14** | Maintenance Details Screen | Full maintenance history; associated supply item links; confirmation dialogs. | 1.3.1, 2.4.4, 3.3.4 |
| **SCR-15** | Search Screen | Real-time filtering across tasks, supplies, and maintenance; live count announcements; instant search input with clear button. | 1.3.1, 2.4.5, 4.1.3 |
| **SCR-16** | Reminders Screen | Accessible hour/minute pickers; localized date previews; permission status card with system settings launcher. | 1.3.1, 3.3.2, 4.1.2 |
| **SCR-17** | Theme Settings | 20 winter themes catalog; live draft preview; pending change badge; simulated validation error sample; discrete Apply, Cancel, and Reset actions. | 1.4.1, 1.4.3, 3.3.4 |
| **SCR-18** | Language Settings | Radio group semantics for English (India) and Russian; instant locale switching without process termination. | 1.3.1, 3.1.2, 4.1.2 |
| **SCR-19** | Accessibility Settings Centre | Text scale slider with -5%/+5% steppers; live preview; toggles for Readability, Enhanced Focus, Simplified Layout, Reduced Motion; Reset All button. | 1.4.4, 2.2.2, 2.5.1 |
| **SCR-20** | Data Management Screen | Local backup export/import; confirmation dialog with destructive consequences for clearing local records. | 1.3.1, 3.3.4, 4.1.2 |
| **SCR-21** | About & Help Screen | Structured heading layout; offline privacy verification; direct cross-links to Privacy Policy and Accessibility Statement. | 1.3.1, 2.4.4, 2.4.5 |
| **SCR-22** | Privacy Policy Screen | Plain-language statements confirming zero cloud tracking, zero analytics, zero data transmission; publisher contact actions. | 1.3.1, 2.4.4, 2.4.6 |
| **SCR-23** | Accessibility Statement Screen | Formal self-assessment statement; detailed WCAG 2.2 AA target breakdown; direct contact buttons for reporting accessibility barriers to Er. Tapan Jatakia. | 1.3.1, 2.4.4, 3.3.5 |

---

## 4. Assistive Technology Integration Details

### 4.1 TalkBack Screen Reader
- **Semantic Roles:** Custom interactive controls declare their role as `android.widget.Button` or `android.widget.CheckBox`.
- **State Descriptions:** Checkbox state changes announce "Checked" or "Not checked" (or localized "Отмечено" / "Не отмечено").
- **Structural Heading Navigation:** Heading markers allow users to swipe between sections using TalkBack's heading rotor.
- **Descriptive Iconography:** All functional icons define non-null content descriptions. Decorative icons embedded inside labeled buttons are marked `IMPORTANT_FOR_ACCESSIBILITY_NO` to avoid redundant announcements.

### 4.2 Switch Access & Motor Accessibility
- **Predictable Traversal:** Focus flows strictly in natural top-to-bottom reading order.
- **Focus Rings:** Enhanced focus indicators display a bold, high-contrast border ($\ge 3\text{dp}$) around the actively focused control.
- **Alternative Affordances:** Sliders provide discrete step buttons; the Splash screen allows tapping anywhere or pressing an accessible button to continue.

### 4.3 Hardware Keyboard Navigation
- **Traversal:** `Tab` moves focus forward; `Shift + Tab` moves focus backward.
- **Activation:** `Enter` and `Space` activate buttons, cards, and chips.
- **Escape / Back:** `Escape` dismisses open dialogs and returns focus to the calling trigger.

---

## 5. Form Validation & Error Recovery Architecture

All form dialogs (`FormDialogs.kt`) adhere to strict accessibility validation workflows:
1. **Explicit Markers:** Every form field displays a visible `(Required)` or `(Optional)` marker, programmatically linked via `labelFor`.
2. **Help Text:** Fields with constraints (such as dates) provide persistent visible helper text rather than transient tooltips.
3. **Assertive Live Announcements:** Submitting a form with invalid or missing data immediately displays an error banner with `accessibilityLiveRegion = ACCESSIBILITY_LIVE_REGION_ASSERTIVE`, ensuring screen reader users are promptly notified.
4. **Focus Displacement:** Focus automatically shifts to the first invalid input field upon validation failure, allowing users to make immediate corrections without manually searching the form.
5. **Dismissal Focus Restoration:** Closing a dialog returns focus to the calling element on the parent screen.

---

## 6. Privacy & Accessibility Data Isolation

FrostReady maintains a strict separation between accessibility preferences and application domain data:
- **Zero Leakage into Backups:** JSON backup snapshots (`LocalBackupManager.toJson`) serialize only domain entities (tasks, supplies, maintenance, activity log) and general preferences (theme mode, winter theme ID, locale mode, onboarding status). User accessibility configurations (such as custom text scaling, increased readability, and reduced motion) are strictly retained in device-local preferences and never written to backup files.
- **Zero Leakage into Notifications:** Notification intents and extras contain solely task/reminder IDs and localized text, completely isolated from user accessibility settings.
- **100% Offline Architecture:** The app does not request the `android.permission.INTERNET` permission and operates entirely on local SQLite storage.
