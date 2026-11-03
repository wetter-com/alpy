# Alpy Design System 0.3.4

The complete Alpy design system as files: tokens, components, icons, weather and warning icons, illustrations. This folder is the source of truth (version 0.3.4, 2026-10-26). The Figma library mirrors it and every size was checked against it. You do not need Figma to build Alpy: everything is in this folder.

Platform: Android first (Material 3, Compose), then iOS. Light is the default theme; Dark values are a draft.

## What is in the folder

| File | What | For |
| --- | --- | --- |
| `README.md` | This guide | Everyone |
| `CHANGELOG.md` | Every version with Added, Changed, Removed | Developers: apply every entry newer than your version |
| `foundations.md` | Colour roles (Light, Dark, contrast), type scale, spacing, sizes, shapes, elevation, states | Developers, designers |
| `components/*.md` | One spec per component group: variants, sizes, the token on each part, states, accessibility, the Compose and iOS equivalent | Developers |
| `tokens.json` | Every token in the W3C design token format, with the Web name and the Android (Compose) name | Code generation, Android |
| `tokens.css` | The same tokens as CSS variables, Light and Dark, plus text style classes | Web, HTML prototypes |
| `components.css`, `icons.css`, `alpy.css` | Every component as CSS classes; `alpy.css` loads tokens, icons and components in one line | HTML prototypes |
| `gallery.html` | Every component and variant in Light and Dark; the page checks each size against Figma | Visual reference |
| `swatches.html` | All colour roles side by side, Light and Dark | Visual reference |
| `assets/icons/` | 149 system icons, 24 x 24 SVG, one colour (`currentColor`) | All |
| `assets/weather/light`, `dark`, `overlay` | 83 weather icons per mode (glass style, 48 x 48) and 4 overlays | All |
| `assets/warnings/` | 110 official warning icons: 22 types x 5 levels (`<type>_<level>.svg`) | All |
| `assets/illustrations/` | 14 illustrations in Light and Dark (First Sun scene, hero, blurred background, screen background, 10 spots) | All |
| `assets/shapes/` | The loading indicator shape | All |
| `assets/android/` | Raster set for Android: weather icons, overlays, warning icons and illustrations as WebP in `drawable-mdpi` to `drawable-xxxhdpi` (1x, 1.5x, 2x, 3x, 4x); Dark art in `drawable-night-*`. Names such as `weather_d_100`, `warning_avalanches_danger`, `illustration_spot_fog` | Android, iOS |

## Use it in Android (Compose)

- Colours: Material 3 roles map 1 : 1 to `MaterialTheme.colorScheme` (same names). Alpy-only roles live in `AlpyTheme.colors` (title, onSurfaceSecondary, eyebrow, success, caution, piste colours, float surfaces). Build both schemes (Light, Dark) from `tokens.json` (`color.<role>.light` / `.dark`).
- Type: `MaterialTheme.typography` for the M3 styles, `AlpyTheme.typography` for Data, Eyebrow, Freshness and Label Small Prominent. Font Figtree, weights 400 to 800; Data styles use tabular figures (`fontFeatureSettings = "tnum"`).
- Elevation: `AlpyTheme.elevation.level1` to `level4` and `float` (shadows only).
- Spacing and sizes: `AlpyTheme.dimens` (or the Compose defaults named in `tokens.json`, for example `ButtonDefaults.MinHeight`).
- Shapes: `MaterialTheme.shapes` (extraSmall 4 to extraExtraLarge 48), plus largeIncreased 20 and extraLargeIncreased 32.
- Components: each spec names the Compose component and the colour overrides Alpy needs (for example selection in `secondary`, not `primary`).
- System icons: import `assets/icons` as vector drawables (24 x 24, one colour); tint with the role named in the spec.
- Weather icons, warning icons and the blurred illustrations use SVG filters (drop shadow, blur) for the glass look. Android vector drawables drop filters: use the raster set in `assets/android/` for these (copy the folders into `res/`). iOS can use the same files: xhdpi = @2x, xxhdpi = @3x.
- Font: Figtree from Google Fonts (SIL Open Font License), weights 400 to 800; bundle it as a font resource.

## Use it in HTML (prototypes and design work)

```html
<link rel="stylesheet" href="Design System/Styleguide/alpy.css">
<div class="screen">…</div>                    <!-- Light -->
<div class="screen" data-theme="dark">…</div>  <!-- Dark (draft) for that element -->

<button class="alpy-button alpy-button--filled alpy-button--m"><span class="alpy-icon alpy-icon--share"></span>Share plan</button>
<span class="alpy-info-chip alpy-info-chip--sun"><span class="alpy-icon alpy-icon--sun"></span>Sun from 11:00</span>
```

- Classes: `.alpy-<component>` plus `--<style>` and `--<size>` modifiers.
- States work live (`:hover`, `:active`, `:focus-visible`, `:disabled`). For static mockups, add `.is-hovered`, `.is-pressed`, `.is-focused`, `.is-disabled`, `.is-selected`, `.is-filled` or `.is-error`.
- Only tokens: colours as roles (`var(--md-sys-color-primary)`, `var(--alpy-title)`), spacing `var(--alpy-space-16)`, radius `var(--md-sys-shape-corner-large)`, text `.alpy-title-large` or `font: var(--alpy-type-title-large)`, shadows `var(--alpy-elevation-1)`. Never primitives (`--alpy-prim-*`) or raw hex.
- A pattern the system does not have yet: build it from tokens and mark it "proposed DS addition".

## Rules that come with the system

- Blue (`primary`) is only for the one main action of a screen. No tonal (grey) action button: it reads as disabled. Selection is neutral (`secondary`).
- Status (open, closed, live, broken) is never shown by colour alone: icon plus word. Status text 7:1 or more, body text 4.5:1, controls and icons 3:1.
- Every live value shows its age and source (Freshness line), except inside the evening brief.
- Piste colours only for piste difficulty, always with number and label. Error red (`error`) is for icons, borders and fills of errors and closed states; status words in red use `alpy-error-text` (7:1). Always icon and label.
- Touch targets 48 dp; on the mountain use buttons of 56 dp or more.
- Screens float cards on a blurred scene (the screen background illustration); the components themselves come from this system.

## Versions and changes

This folder is the source of truth. The Figma library mirrors it. Every change is written here and in Figma in the same task, and gets a `CHANGELOG.md` entry. When a designer changes the Figma library first, the change is copied back into this folder and logged here before it counts.

Example content in the library (place names, card text, the navigation destinations Brief · Map · Resorts · Profile) is a placeholder, not a decision. The brief parts (Brief card, timeline, note) were built for the full evening brief and may change with the lighter brief.
