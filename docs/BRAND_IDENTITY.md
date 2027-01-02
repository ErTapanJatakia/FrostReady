# FrostReady — Brand Identity & Visual Guidelines

**Last updated:** 2027-01-02  
**Application:** FrostReady (`com.frostready.app`)  
**Master Logo Path (single source):** `app/branding/FrostReady_Logo.png`

---

## 1. Logo Concept — “FrostReady Winter Shield”

The updated square FrostReady identity combines a protective shield, winter snowflake, checkmark, snowy mountain landscape, and the **FrostReady** wordmark inside the artwork. Together these elements communicate winter preparedness, household safety, seasonal resilience, and confidence. The integrated wordmark makes the mark recognizable as FrostReady rather than a generic winter symbol.

The master artwork is the source of truth. Do not redraw, recolour, stretch, skew, or crop the mark in ways that remove the wordmark or key safety/winter elements.

## 2. Official Master Asset

| Property | Specification |
|---|---|
| File | `app/branding/FrostReady_Logo.png` |
| Format | PNG |
| Canvas | Square (equal width and height) |
| Wordmark | “FrostReady” embedded in the artwork |
| Usage | Master source for repository and Android branding |

Keep the master asset in `app/branding/`. Android runtime copies belong in the standard resource directories; do not create additional competing master-logo locations.

## 3. Visual Use

- Preserve the square aspect ratio.
- Keep the complete wordmark visible wherever the logo is used as a brand mark.
- Use sufficient clear space and avoid clipping the shield, snowflake, checkmark, mountains, or wordmark.
- Do not use the full wordmark artwork as a tiny monochrome notification glyph; retain the dedicated notification vector.
- Check legibility on both light and dark app surfaces.

## 4. Localization

The brand name remains **FrostReady** in both `en-IN` and `ru-RU`. Do not translate or replace the embedded wordmark.

## 5. Accessibility

Provide an appropriate accessible description (for example, “FrostReady winter safety logo”) when the image conveys brand identity. If the logo is purely decorative beside an equivalent visible app title, avoid redundant screen-reader announcements. Maintain text contrast and scaling independently of the raster logo.

## 6. WCAG 2.2 AA Badge Integrity

The repository supplies two official badges under `app/branding/`:
- `app/branding/WCAG-2._2-AA-Blue.png` (selected)
- `app/branding/WCAG-2._2-AA-Gold.png` (preserved)

These badges are separate from the FrostReady logo and must remain unchanged by this branding refresh.

## 7. Android Integration Assets

The current integration uses the master artwork for the in-app logo, adaptive foreground artwork, and legacy launcher density/round resources. Keep these resources visually consistent with the master. The adaptive icon background and dedicated monochrome notification vector remain separate Android assets.
