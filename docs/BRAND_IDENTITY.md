# FrostReady — Brand Identity & Visual Guidelines

**Last updated:** 2026-12-26  
**Application:** FrostReady (`com.frostready.app`)  
**Master Logo Path (strict single source):** `app/branding/FrostReady_Logo.png`  
**WCAG Auditor:** Er. Tapan Jatakia — Chartered Engineer and qualified WCAG Auditor

---

## 1. Logo Concept — “Warm Hearth Shield”

The FrostReady mark communicates **winter preparedness, safety, warmth, shelter, household resilience, reliability, organization, and confidence** within a **Russian winter context**, appealing calmly to households preparing for winter:

- **Protective Shield (`#0A3558` with `#A5D7F2` rim):** Represents readiness, reliability, and calm protection against harsh seasonal weather without intimidating emergency/siren imagery.
- **Symmetrical Winter House (`#FFFFFF`):** Features a strong pitched gable roof and chimney suited to northern and Russian winter homes, resting above a smooth curved snow horizon (`#4F708F`).
- **Warm Hearth Window & Arched Door (`#ECA436`):** Amber-gold warmth at the heart of the home contrasts reassuringly with the surrounding cold, symbolizing family comfort, power readiness, and safe shelter.
- **Six-Point Frost Crystal (`#A5D7F2`):** A restrained, symmetrical winter spark crowning the gable roof keeps seasonal recognition unmistakable at small sizes without turning into a generic snowflake-only icon.
- **No embedded text or watermarks:** Keeps the mark crisp across both `en-IN` and `ru-RU` locales and legible from `24dp` header tiles up to `4096 × 4096` print/store artwork.

---

## 2. Official Master Asset Specification

| Property | Verified Value |
|---|---|
| File path | `app/branding/FrostReady_Logo.png` |
| Format | PNG-32 (`srgba`, transparent exterior alpha `srgba(0,0,0,0)`) |
| Dimensions | `4096 × 4096` px |
| File size | ~3.5 MB (`3,576,142` bytes) |
| Integrity | Crisp edges, pure-white interior house preserved 100% opaque, zero text/watermark/borders |

> **Single-master policy:** Do not store copies of the master PNG in `assets/branding/`, `res/drawable/`, or project root. Derived Android integration resources live solely in their standard `app/src/main/res/` locations.

---

## 3. Official Colour Palette (Sampled from Master)

| Role | Name | Hex | Usage |
|---|---|---|---|
| Primary | Glacial Shield Navy | `#0A3558` | Top bars, light-theme buttons/headers, shield body |
| Accent / Ice | Frost Trim Ice-Blue | `#A5D7F2` | Dark-theme primary, active rings, shield rim & frost star |
| Warmth / Alert | Warm Hearth Amber | `#ECA436` | Dark-theme secondary, hearth glow, gentle attention accents |
| Supporting | Snow Horizon Slate | `#4F708F` | Secondary light-theme accents, horizon base |
| Launcher Canvas | Frosty Ice Tint | `#EAF3FA` | Adaptive launcher background & logo clear-space tiles |
| Light Canvas | Ice White | `#F3F7FB` | Light-theme window background |
| Dark Canvas | Polar Night | `#0B1622` | Dark-theme window background |
| High-Contrast | Pure Black / Vivid Gold | `#000000` / `#FFD60A` | High-Contrast accessibility mode |

All text pairings target WCAG 2.2 AA contrast (≥4.5:1 normal text, ≥3:1 large text and UI components).

---

## 4. Typography

FrostReady uses crisp platform sans-serif typography scaled strictly in `sp` so system font-size settings (up to 200%+) are respected across supported device configurations:

| Role | Size | Weight | Notes |
|---|---|---|---|
| Splash App Name | `31sp` | Bold | High contrast on navy or high-contrast black |
| Top Bar / Page Title | `19sp` | Bold | Marked as accessibility heading |
| Section Heading | `18sp` | Bold | Marked as accessibility heading |
| Card Title | `15–16sp` | Bold | Generous spacing, never all-caps |
| Body Copy | `14–15sp` | Regular | `1.25×` line height for comfortable reading |
| Supporting Labels | `12–13sp` | Regular | Muted slate with accessible contrast |
| Status Badges | `12sp` | Bold | Always paired with text, never color alone |

---

## 5. Clear Space, Minimum Size & Approved Backgrounds

- **Clear space:** Maintain a minimum transparent margin equal to **0.25× the shield width** on all four sides (`app/branding/FrostReady_Logo.png` already includes balanced transparent padding inside the `4096 × 4096` canvas).
- **Minimum display size:**
  - In-app header tile: `30dp` emblem inside a `38dp` rounded `#EAF3FA` tile (absolute minimum `24dp`).
  - Android launcher icon: `48dp` (`mdpi`) through `192dp` (`xxxhdpi`), safe inside the `66/108dp` adaptive icon circle.
  - Print / store documentation: `96 × 96 px` minimum.
- **Approved backgrounds:** Pure white (`#FFFFFF`), Frosty Ice Tint (`#EAF3FA`), Light Canvas (`#F3F7FB`), and inside a rounded `#EAF3FA` clear-space tile when placed over Glacial Shield Navy (`#0A3558`), Polar Night (`#0B1622`), or High-Contrast Black (`#000000`).
- **Avoid:** Recoloring the mark with monochrome tints, stretching/skewing aspect ratio, placing directly on cluttered photography, or cropping the shield tip.

---

## 6. WCAG 2.2 AA Badge Selection & Integrity

The repository supplies two official badges under `app/branding/`:
- `app/branding/WCAG-2._2-AA-Blue.png` *(Selected)*
- `app/branding/WCAG-2._2-AA-Gold.png` *(Preserved untouched in `app/branding/`, not bundled in APK)*

**Selection rationale:** `WCAG-2._2-AA-Blue.png` pairs a crisp white W3C panel with a cool ice-blue WCAG 2.2 AA panel (`#B6CEE2`) and bold black lettering. This matches FrostReady's glacial navy/ice palette far more harmoniously than the gold variant while preserving high contrast against both Light surfaces and the Splash screen's Glacial Shield Navy backdrop.

**Integrity:** The bundled resource (`app/src/main/res/drawable-nodpi/wcag_badge_blue.png`) is a **byte-identical, unmodified copy** of `app/branding/WCAG-2._2-AA-Blue.png` (verified via `cmp`). It is displayed at its natural aspect ratio (`adjustViewBounds = true`) on the **Splash screen** and **Accessibility Statement** screen alongside clear attribution to Er. Tapan Jatakia as the qualified WCAG Auditor responsible for the completed assessment.

---

## 7. Derived Android Integration Assets

| Asset | Location | Source |
|---|---|---|
| Master logo (single source) | `app/branding/FrostReady_Logo.png` | `4096 × 4096` RGBA PNG |
| In-app logo | `app/src/main/res/drawable-nodpi/ic_frostready_logo.png` | `512 × 512` RGBA PNG |
| Adaptive icon foreground | `app/src/main/res/drawable-nodpi/ic_launcher_foreground_img.png` | `432 × 432` RGBA PNG (safe-zone padded) |
| Adaptive icon background | `app/src/main/res/values/colors.xml` (`#EAF3FA`) | Official Frosty Ice Tint |
| Adaptive icon XMLs | `app/src/main/res/mipmap-anydpi-v26/ic_launcher*.xml` | API 26+ adaptive & round |
| Legacy & round mipmaps | `app/src/main/res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher*.png` | `48–192 px` square & circular mask |
| Monochrome notification icon | `app/src/main/res/drawable/ic_notification_frost.xml` | Android status-bar safe vector |
| WCAG 2.2 AA Blue badge | `app/src/main/res/drawable-nodpi/wcag_badge_blue.png` | Byte-identical copy of `app/branding/WCAG-2._2-AA-Blue.png` |
