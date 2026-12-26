# FrostReady — Accessibility Requirements

**Application:** FrostReady (`com.frostready.app`)  
**Target audience:** Household members aged 10–80  
**Target standard:** WCAG 2.2 Level AA (adapted alongside Android accessibility practices)  
**Owner & Self-Assessor:** Er. Tapan Jatakia — WCAG Auditor  
**Disclaimer:** This document defines internal engineering targets and self-assessment evidence. FrostReady does **not** claim independent certification, third-party accreditation, or external verification.

## 1. Core Engineering Requirements

1. **Text Alternatives (SC 1.1.1):** All meaningful icons, brand logo marks, badge graphics (`wcag_badge_blue`), and custom charts (`ReadinessRingView`, `ProgressBar`) expose concise localized `contentDescription` values. Purely decorative elements (tab/action icons paired with text, onboarding dots, logo containers) are marked `IMPORTANT_FOR_ACCESSIBILITY_NO`.
2. **Structure & Semantics (SC 1.3.1, 4.1.2):**
   - Screen titles and section headings call `A11yHelper.setHeading(view)` (`isAccessibilityHeading = true` on API 28+).
   - Custom clickable layouts (`card`, `chip`, `statTile`, `settingsRow`, `navItem`, `iconActionButton`) call `A11yHelper.applyButtonSemantics` exposing `Button` className, `isSelected`, and `stateDescription` (API 30+).
   - All inputs and spinners in modal dialogs and Reminder Settings associate visible labels via `A11yHelper.linkLabelToControl` (`labelFor` + generated view ID + `contentDescription`).
3. **Reading Order & Consistent Navigation (SC 1.3.2, 2.4.3, 3.2.3):** Standard vertical/horizontal Android view hierarchy maintains natural top-to-bottom reading order. Shared `NavigationChrome` (`topBar`, `bottomNavBar` on `<600dp`, `navigationRail` on `>=600dp`) keeps global destinations in consistent order across screens.
4. **Keyboard & Switch Access Operability (SC 2.1.1, 2.1.2, 2.4.7):**
   - All interactive controls set `isFocusable = true` and `isClickable = true` with zero keyboard traps.
   - `FrostTheme.focusableButtonDrawable` and `FrostTheme.focusableInputDrawable` draw high-visibility focus strokes (2dp standard, 3dp High-Contrast). Top bar icon buttons explicitly override focus stroke with `barInk` so focus remains visible on dark light-mode top bars.
5. **Contrast & Non-Colour Indicators (SC 1.4.1, 1.4.3, 1.4.11):**
   - Normal text contrast target: `>= 4.5:1` across all 20 themes (Light & Dark), camo patch backgrounds (`camoColorA`, `camoColorB`), status containers, and top bar inks. High-Contrast targets `>= 7.0:1`.
   - Non-text UI/graphical component contrast target: `>= 3.0:1` (`primary`, `chartFill`, `focusStroke`, `error`, `success`, `warning` against `surface`).
   - Status (overdue, low stock, expired, active selection) is always reinforced with explicit text badges/labels and never conveyed by colour alone.
6. **App-Wide Text Scaling & Single-Pass Reflow (SC 1.4.4, 1.4.10):**
   - Typography uses scalable `sp` units throughout and supports **50%–200% text scaling in 5% increments** from the in-app **Accessibility Settings Centre** (Slider / SeekBar, `-5%` / `+5%` buttons, **Reset to system default**, live typography preview, and **Respect larger system text size** toggle, default `ON`).
   - `LocaleHelper` applies a single-pass `Configuration.fontScale` override cleanly (never compounding `systemBaseFontScale`) and updates the active context immediately without restarting or recreating the `Activity`.
   - `FrostUi.responsivePair` / `shouldStackPairs` stack adjacent buttons and metric tiles vertically when `fontScale >= 1.45f` on compact screens (`< 520dp`), and `FrostUi.wrappingBadgeRow` (`WrapLayout`) wraps status badges multi-line so essential content never clips at `200%` scale.
7. **Display, Readability, Focus & Motion Controls (SC 1.4.3, 1.4.8, 2.3.3, 2.4.7):**
   - **High-Contrast Mode**, **Increased Text Readability** (wider line spacing & stronger borders/strokes), **Enhanced Focus Indicators** (default `ON`, high-visibility 2dp/3dp focus outlines), and **Simplified Solid Canvas** (suppresses camouflage texture drawables behind text without altering data).
   - **Reduced Motion Override (`ReducedMotionMode`):** Supports `Follow system`, `Always reduce animations`, and `Standard animations`; `A11yHelper.prefersReducedMotion(context)` resolves the app override first and falls back to `Settings.Global.ANIMATOR_DURATION_SCALE == 0f`.
8. **Touch Target Sizing (SC 2.5.8 / Android 48dp):** All interactive controls (`Button`, `CheckBox`, `Switch`, `Spinner`, `EditText`, `chip`, `navItem`, `iconActionButton`, `settingsRow`, `-5%` / `+5%` steppers, dialog action buttons) enforce minimum `48dp` dimensions.
9. **Error Identification, Suggestions & Status Messages (SC 3.3.1, 3.3.3, 4.1.3):**
   - Form dialogs include `(Required)` / `(Optional)` field markers, persistent format helpers, an assertive live-region `errorBanner` at the top, scroll to top, announce errors via `A11yHelper.announcePolite`, focus the first invalid field with actionable format suggestions (`YYYY-MM-DD`, `1–3650`), and capture/restore the invoking anchor's focus on dismissal.
   - Dynamic filter result counts (`Checklist`, `Inventory`, `Maintenance`, `Search`), reminder save confirmations, high-contrast notice, and onboarding step indicators use polite live regions (`ACCESSIBILITY_LIVE_REGION_POLITE`).
10. **Theme Preview & Draft Safety:** **Themes** edits a draft selection with an interactive preview (sample card, readiness ring & progress bar, status badges, simulated validation error input, enabled/disabled buttons) and requires explicit **Apply**, **Cancel**, or **Reset to default** (`Russian Winter Classic`, `Follow system`).
11. **Accessibility Settings Centre & Statement Discoverability:**
   - **Accessibility Settings** (`ScreenRoute.AccessibilitySettings`) is reachable from **4 entry points**: Settings, Onboarding (Step 1), the global Top Bar action (`A11Y`), and the Accessibility Statement screen.
   - **Accessibility Statement** (`Settings` & `Settings → About`) displays the unmodified blue `WCAG-2._2-AA-Blue.png` badge (`wcag_badge_blue`) strictly as a self-assessed target indicator alongside commitment, implemented features, supported AT, known limitations, standard/scope across all 23 screens, and **Er. Tapan Jatakia — WCAG Auditor** attribution with explicit non-certification disclaimer.
