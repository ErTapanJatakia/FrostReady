# FrostReady — Accessibility Test Matrix

**Standard:** WCAG 2.2 Level AA (completed owner assessment)  
**Accessibility Auditor:** **Er. Tapan Jatakia — Chartered Engineer and qualified WCAG Auditor**  
**Environment Note:** The automated cloud build environment executes Gradle builds and local JVM/Robolectric unit tests **only**. It has **no Android emulator, no physical device, and no ADB**. Any test requiring visual inspection or assistive-technology interaction on a real device is strictly marked **`NOT RUN`**.

## 1. Automated Verification Matrix (JVM / Robolectric)

| Test ID | Area | Verification Method | Target | Status | Notes |
|---|---|---|---|---|---|
| A11Y-AUTO-01 | Text Contrast (All 20 Themes × Light & Dark) | `AppExperienceAndNavigationTest.winterThemeCatalog_has20DistinctThemesWithWcagContrastAndCamoPatterns` | `>= 4.5:1` for `textPrimary/bg`, `textPrimary/surface`, `textSecondary/bg`, `textSecondary/surface`, `onPrimary/primary`, `onPrimaryContainer/container`, `onSuccessContainer/successContainer`, `onWarningContainer/warningContainer`, `onErrorContainer/errorContainer`, `topBarInk/topBar`, `topBarSub/topBar` | PASS (2026-12-26) | Updated in Prompt 7 |
| A11Y-AUTO-02 | Camo Canvas Text Contrast (4 Camo Themes × Light & Dark) | Same test as above | `>= 4.5:1` for `textPrimary` & `textSecondary` against both `camoColorA` and `camoColorB` | PASS (2026-12-26) | Covers `SNOW_CAMOUFLAGE`, `ARCTIC_DIGITAL_CAMO`, `WOODLAND_WINTER_CAMO`, `MILITARY_ARCTIC_CAMO` |
| A11Y-AUTO-03 | Non-Text UI & Chart Contrast (All 20 Themes × Light & Dark) | Same test as above | `>= 3.0:1` for `primary`, `chartFill`, `focusStroke`, `error`, `success`, `warning` against `surface` | PASS (2026-12-26) | SC 1.4.11 |
| A11Y-AUTO-04 | High-Contrast Theme Contrast | Same test as above | `>= 7.0:1` for primary text, primary button, status containers, and focus stroke | PASS (2026-12-26) | `FrostTheme.HighContrast` |
| A11Y-AUTO-05 | Chart Text Alternative | `AppExperienceAndNavigationTest.accessibilityHelpersAndViews_satisfySemanticsFocusAndTouchTargets` | `ReadinessRingView` has `IMPORTANT_FOR_ACCESSIBILITY_YES` and `contentDescription` containing percentage | PASS (2026-12-26) | SC 1.1.1 |
| A11Y-AUTO-06 | Form Label Association | Same test as above | `A11yHelper.linkLabelToControl` generates view ID, sets `labelFor`, and sets `contentDescription` | PASS (2026-12-26) | SC 1.3.1, 4.1.2 |
| A11Y-AUTO-07 | Navigation Chrome Touch Targets & Semantics | Same test as above | `topBar` actions and `bottomNavBar` items are focusable, have `contentDescription`, `selected` state, and `>= 48dp` width/height | PASS (2026-12-26) | SC 2.5.8, 4.1.2 |
| A11Y-AUTO-08 | Statement Attribution & Conformance | Same test as above | `a11y_self_assessment_note` and `a11y_p7` identify Er. Tapan Jatakia and the completed WCAG 2.2 Level AA assessment | PASS (2026-12-26) | Conformance attribution |
| A11Y-AUTO-09 | Reduced-Motion Splash | `AppExperienceAndNavigationTest.splash_respectsReducedMotionSetting` | Replaces indeterminate `ProgressBar` with static text when `ANIMATOR_DURATION_SCALE == 0f` | PASS (2026-12-26) | SC 2.3.3 |
| A11Y-AUTO-10 | Bilingual String & Plural Parity | `FrostDatabaseMigrationAndRepositoryTest.stringResourcesHaveExactKeyParityAcrossAllLocales` | Exact key parity across `values/`, `values-en-rIN/`, `values-ru/` for `<string>` and `<plurals>` | PASS (2026-12-26) | Includes new `a11y_*` & `splash_tap_to_continue` keys |
| A11Y-AUTO-11 | Launch Screen Logo/Badge Hierarchy, 5s Timer & Tap-to-Continue | `LaunchOnboardingInsetsTest.splash_displaysBadgeDirectlyBelowCenteredLogoUndistortedAndSupportsTapAnywhere` & `mainActivity_splashFiveSecondTimerTapDuplicateGuardAndConfigChangePreservation` | Centered logo with undistorted `wcag_badge_blue` directly below; non-focusable/non-repeating badge; 48dp+ tap button + full-screen tap; 5s auto-exit; config-change timer preservation; duplicate-nav prevention | PASS (2026-12-26) | Verified in Robolectric SDK 35 |
| A11Y-AUTO-12 | Onboarding 4-Step Bottom-Centered Badge & 200% Font Scale Layout | `LaunchOnboardingInsetsTest.onboardingAll4Steps_displayConsistentBottomCenteredBadgeAcrossFormFactorsAnd200FontScale` | `wcag_badge_blue` identically sized, undistorted, horizontally centered below content and above bottom controls on all 4 steps across 320dp/360dp/412dp phones, 800dp/1280dp tablets, and `fontScale = 2.0f`; non-focusable/non-repeating | PASS (2026-12-26) | SC 1.4.4, 1.4.10, 4.1.2 |
| A11Y-AUTO-13 | Edge-to-Edge System Bars, Cutouts, Gesture/3-Button Nav & Bar Contrast | `LaunchOnboardingInsetsTest.windowInsets_protectsGestureAnd3ButtonNavCutoutsLightDarkAnd200FontScale` | Safe `statusBars` + `navigationBars` + `displayCutout` + `ime` padding with zero double-padding across compact BottomNav, wide NavigationRail, Light/Dark system bar icon flags, and 200% phone/tablet layouts | PASS (2026-12-26) | Verified in Robolectric SDK 35 |
| A11Y-AUTO-14 | App-Wide Text Scale Clamp, 5% Snapping & Single-Pass `LocaleHelper` Scaling | `ComprehensiveAccessibilityTest.preferences_textScaleClampsSnapsAndResetsCleanly` & `localeHelper_preventsDoubleScalingAndRespectsLargerSystemScale` | Clamps `50%–200%` in `5%` increments, supports `Reset to system default`, respects larger OS scale without compounding (`2.0f` remains `2.0f`, never `4.0f`) | PASS (2026-12-26) | Verified in Robolectric SDK 35 |
| A11Y-AUTO-15 | Reduced Motion Override, Simplified Canvas & High Readability | `ComprehensiveAccessibilityTest.reducedMotion_respectsAppOverrideAndSystemSetting` & `visualConfig_suppressesCamoPatternAndStrengthensReadability` | `ReducedMotionMode` (`FOLLOW_SYSTEM`/`ALWAYS_REDUCE`/`STANDARD`) + OS fallback; Simplified Solid Canvas suppresses camo backgrounds; Increased Readability thickens borders & preserves contrast | PASS (2026-12-26) | SC 1.4.8, 2.3.3 |
| A11Y-AUTO-16 | Comprehensive 40-Palette + High-Contrast WCAG 2.2 Matrix | `ComprehensiveAccessibilityTest.all40WinterPalettesAndHighContrast_meetCompleteWcag22ContrastTargets` | All 20 themes × Light & Dark (`>=4.5:1` text/camo/status/bar, `>=3.0:1` UI/charts) + High-Contrast (`>=7.0:1`) | PASS (2026-12-26) | SC 1.4.3, 1.4.11 |
| A11Y-AUTO-17 | Theme Settings Live Draft Preview, Apply, Cancel & Reset | `ComprehensiveAccessibilityTest.themeSettings_draftPreviewApplyCancelAndResetWorkProperly` | Preview updates draft mode/theme live (text, charts, status badges, error input, enabled/disabled buttons); Apply saves, Cancel discards, Reset restores `RUSSIAN_WINTER_CLASSIC` + `SYSTEM` | PASS (2026-12-26) | SC 3.2.2, 3.3.4 |
| A11Y-AUTO-18 | Accessibility Settings Discoverability (All 4 Entry Points) & Controls | `ComprehensiveAccessibilityTest.accessibilitySettings_isDiscoverableFromAllFourEntryPoints` & `accessibilitySettings_rendersSliderBoundsPreviewSwitchesAndReset` | Reachable from Settings, Onboarding Step 1, global Top Bar `A11Y` button, and Accessibility Statement; SeekBar, `-5%`/`+5%` bounds, live preview, toggles, Reduced Motion radio group & Reset | PASS (2026-12-26) | Verified in Robolectric SDK 35 |
| A11Y-AUTO-19 | Dialog Labels, `(Required)`/`(Optional)`, Validation Focus Jump & Focus Restoration | `ComprehensiveAccessibilityTest.formDialogs_haveLinkedLabelsRequiredMarkersHelpersValidationFocusAndRestore` | Linked `labelFor` labels, required/optional cues, persistent helpers, assertive top `errorBanner`, focus jump to invalid input, and anchor focus restoration on close | PASS (2026-12-26) | SC 1.3.1, 2.4.3, 3.3.1, 3.3.3 |
| A11Y-AUTO-20 | 200% Text-Scale Reflow & 48dp+ Touch Targets | `ComprehensiveAccessibilityTest.reflowAt200PercentScale_stacksPairsWrapsBadgesAndPreserves48dpTargets` | Stacks pairs vertically on `320dp`/`360dp` phones (keeps horizontal on `800dp` tablets), renders Dashboard/Checklist/Accessibility at 200%, enforces `>=48dp` interactive sizes | PASS (2026-12-26) | SC 1.4.4, 1.4.10, 2.5.8 |
| A11Y-AUTO-21 | Keyboard Enter/Space Activation, Pane Titles, Headings & Chart/Disabled Semantics | `ComprehensiveAccessibilityTest.keyboardActivationAndSemantics_setPaneTitlesHeadingsAndEnterSpaceClick` | `Enter`/`Space` activate focused chips and cards in an attached window; verifies disabled `stateDescription`, headings, pane titles, `ReadinessRingView` & `ProgressBar` semantics | PASS (2026-12-26) | SC 1.1.1, 2.1.1, 4.1.2 |
| A11Y-AUTO-22 | All 23 Screens × 2 Locales × Populated/Empty Regression | `RegressionAndDstTest.all23Screens_renderPopulatedAndEmptyStatesInBothLocalesWithA11yChecks` | All 23 routes (including `AccessibilitySettings`) render cleanly in `en-IN` and `ru-RU` with 48dp+ targets and accessible labels | PASS (2026-12-26) | Expanded from 22 to 23 screens |

## 2. Manual / Physical-Device Verification Matrix (`NOT RUN`)

| Test ID | Area | Required Device / Tool | Expected Result | Status |
|---|---|---|---|---|
| A11Y-MAN-01 | TalkBack Exploration (All 23 Screens, `en-IN` & `ru-RU`) | Physical Android phone + TalkBack | Every interactive element announces clear name, role, state; decorative icons skipped; logical reading order. | **NOT RUN** |
| A11Y-MAN-02 | TalkBack Form Dialogs & Error Announcements | Physical Android phone + TalkBack | Labels read on field focus; validation failure moves focus to invalid field and announces error banner assertively. | **NOT RUN** |
| A11Y-MAN-03 | TalkBack Live Regions (Search/Filter Counts & Reminder Save) | Physical Android phone + TalkBack | Updated result counts and save confirmations are announced politely without stealing focus. | **NOT RUN** |
| A11Y-MAN-04 | Hardware Keyboard / D-Pad Traversal | Physical Android device + USB/Bluetooth keyboard | Full reachability via Tab/Arrows/Enter/Escape across all tabs, dialogs, spinners, and settings with no keyboard traps. | **NOT RUN** |
| A11Y-MAN-05 | Focus Indicator Visibility (All 20 Themes + HC) | Physical Android device + Keyboard | Focus outlines visibly stand out on buttons, cards, chips, inputs, spinners, and dark top bar actions. | **NOT RUN** |
| A11Y-MAN-06 | Switch Access Operation | Physical Android device + Switch Access | Linear/group scanning reaches every task toggle, chip, FAB/Add button, nav item, and dialog button cleanly. | **NOT RUN** |
| A11Y-MAN-07 | 200% Font Scaling Visual Reflow (`en-IN` & `ru-RU`) | Physical Android phone (360dp width) + Tablet | No essential text clipped, overlapped, or truncated beyond recovery; forms and nav remain usable at 200% scale. | **NOT RUN** |
| A11Y-MAN-08 | Real-Screen Contrast & Camo Pattern Legibility | Physical OLED/LCD display (indoor & daylight) | All 20 themes (Light, Dark, 4 Camo patterns, High-Contrast) remain comfortable and readable without glare/washout. | **NOT RUN** |
| A11Y-MAN-09 | Touch Target & Spacing Ergonomics | Physical Android device (older/younger user test) | Comfortable tap accuracy on checkboxes, filter chips, reminder timing inputs, and theme swatches. | **NOT RUN** |
| A11Y-MAN-10 | System "Remove Animations" Setting | Physical Android device | Splash shows static loading text and no distracting indeterminate spinner when animations are disabled. | **NOT RUN** |
| A11Y-MAN-11 | Accessibility Statement & Badge Rendering | Physical Android phone + tablet | Blue WCAG 2.2 AA conformance mark renders crisply; the complete statement and auditor attribution are readable in both locales. | **NOT RUN** |
| A11Y-MAN-12 | Launch 5s/Tap Flow, 4-Step Onboarding Badge & System-Bar Insets (Gesture, 3-Button, Notch/Cutout, Landscape, 200% Scale) | Physical Android phones (small/standard/large) + Tablet (portrait/landscape) | Launch badge directly below logo cleanly exits on tap or at 5s; all 4 onboarding screens show consistent non-overlapping bottom-centered badge; status/nav bars, cutouts, and icons never overlap or lose contrast in Light/Dark/HC. | **NOT RUN** |

## 3. All 20 Themes Coverage Checklist

| # | Theme ID | Light & Dark Text Contrast (`>=4.5:1`) | Non-Text UI/Chart Contrast (`>=3.0:1`) | Camo Patch Contrast (`>=4.5:1`) | Physical Visual Check |
|---|---|---|---|---|---|
| 1 | `ARCTIC_BLUE` | Automated (`A11Y-AUTO-01`) | Automated (`A11Y-AUTO-03`) | N/A | **NOT RUN** |
| 2 | `SIBERIAN_MIDNIGHT` | Automated (`A11Y-AUTO-01`) | Automated (`A11Y-AUTO-03`) | N/A | **NOT RUN** |
| 3 | `AURORA_BOREALIS` | Automated (`A11Y-AUTO-01`) | Automated (`A11Y-AUTO-03`) | N/A | **NOT RUN** |
| 4 | `SNOWFIELD_WHITE` | Automated (`A11Y-AUTO-01`) | Automated (`A11Y-AUTO-03`) | N/A | **NOT RUN** |
| 5 | `FROSTED_SILVER` | Automated (`A11Y-AUTO-01`) | Automated (`A11Y-AUTO-03`) | N/A | **NOT RUN** |
| 6 | `WINTER_PINE` | Automated (`A11Y-AUTO-01`) | Automated (`A11Y-AUTO-03`) | N/A | **NOT RUN** |
| 7 | `TAIGA_FOREST` | Automated (`A11Y-AUTO-01`) | Automated (`A11Y-AUTO-03`) | N/A | **NOT RUN** |
| 8 | `FROZEN_LAKE` | Automated (`A11Y-AUTO-01`) | Automated (`A11Y-AUTO-03`) | N/A | **NOT RUN** |
| 9 | `POLAR_DAWN` | Automated (`A11Y-AUTO-01`) | Automated (`A11Y-AUTO-03`) | N/A | **NOT RUN** |
| 10 | `RUSSIAN_WINTER_CLASSIC` | Automated (`A11Y-AUTO-01`) | Automated (`A11Y-AUTO-03`) | N/A | **NOT RUN** |
| 11 | `BIRCH_FOREST` | Automated (`A11Y-AUTO-01`) | Automated (`A11Y-AUTO-03`) | N/A | **NOT RUN** |
| 12 | `KREMLIN_WINTER` | Automated (`A11Y-AUTO-01`) | Automated (`A11Y-AUTO-03`) | N/A | **NOT RUN** |
| 13 | `SNOWSTORM` | Automated (`A11Y-AUTO-01`) | Automated (`A11Y-AUTO-03`) | N/A | **NOT RUN** |
| 14 | `ICE_CRYSTAL` | Automated (`A11Y-AUTO-01`) | Automated (`A11Y-AUTO-03`) | N/A | **NOT RUN** |
| 15 | `MIDNIGHT_AURORA` | Automated (`A11Y-AUTO-01`) | Automated (`A11Y-AUTO-03`) | N/A | **NOT RUN** |
| 16 | `WINTER_EXPEDITION` | Automated (`A11Y-AUTO-01`) | Automated (`A11Y-AUTO-03`) | N/A | **NOT RUN** |
| 17 | `SNOW_CAMOUFLAGE` | Automated (`A11Y-AUTO-01`) | Automated (`A11Y-AUTO-03`) | Automated (`A11Y-AUTO-02`) | **NOT RUN** |
| 18 | `ARCTIC_DIGITAL_CAMO` | Automated (`A11Y-AUTO-01`) | Automated (`A11Y-AUTO-03`) | Automated (`A11Y-AUTO-02`) | **NOT RUN** |
| 19 | `WOODLAND_WINTER_CAMO` | Automated (`A11Y-AUTO-01`) | Automated (`A11Y-AUTO-03`) | Automated (`A11Y-AUTO-02`) | **NOT RUN** |
| 20 | `MILITARY_ARCTIC_CAMO` | Automated (`A11Y-AUTO-01`) | Automated (`A11Y-AUTO-03`) | Automated (`A11Y-AUTO-02`) | **NOT RUN** |
