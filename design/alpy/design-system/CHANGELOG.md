# Changelog

Newest first. Developers: apply every entry newer than the version your app is on. Figma links point to the library EkGBbNG05BpkGpj7Ay2aBs.

## 0.3.4 · 2026-10-26

**Added**
- Colour role `alpy/error-text` (Web `--alpy-error-text`, Android `AlpyTheme.colors.errorText`): status words in red (closed, broken, not answering) on surface, surfaceContainerLowest or Low at 7:1 or more. Light `#9B1C1C` (8.2:1 on white), Dark `#FFA59C` (8.2:1 on cards). Primitives `red/200`, `red/750`.

**Changed**
- Freshness line Broken: text in `alpy/error-text`, icon stays `error`.
- Rule: `error` stays for icons, borders, fills and validation text in fields; status words use `alpy/error-text`.

**Fixed**
- Weather icons inside Promo card and Brief note no longer get an extra drop shadow on top of their own glass shadow (the sun looked smudged).

## 0.3.3 · 2026-10-26

**Changed**
- FAB and Extended FAB rest on Elevation/2 (downward); hovered stays Elevation/4. Elevation/3 is the upward navigation bar shadow and is no longer used on FABs.
- Connected button, disabled: no outline (like every other disabled tonal control).

**Fixed**
- 41 fills in the Figma library whose stored colour or opacity no longer matched their variable (Filter chip Flat On Disabled showed a solid block, List item Enabled a black fill, Connected button state layers). Code built from the tokens was not affected.

**Added**
- `assets/android/`: the weather icons, overlays, warning icons and illustrations as WebP in five densities (mdpi to xxxhdpi), Dark art in `drawable-night-*`. Needed because Android vector drawables cannot draw the SVG filters (glass shadow, blur).

## 0.3.2 · 2026-10-26

**Added**
- The design system as files (this folder): `tokens.json` (W3C format with Web and Android names), `foundations.md`, `components/*.md`, `components.css`, `icons.css`, `alpy.css`, `gallery.html` with a size check against Figma, and every asset as SVG (149 icons, 166 weather icons (83 per mode), 4 overlays, 110 warning icons, 28 illustration files, the loading shape).
- Primitives `red/50, 100, 300, 700, 800, 900, 950` (`--alpy-prim-red-*`, `AlpyPrimitives.red*`).
- Text styles as CSS variables: `--alpy-type-<style>` and `--alpy-tracking-<style>` (same values as the classes).

**Changed**
- Error colour is a clear red instead of rust (rust read as brown). Light: error `#C62828`, onError `#FFFFFF`, errorContainer `#FDECEC`, onErrorContainer `#8E1B1B`. Dark: `#FF8A80`, `#3B0A0A`, `#5A1414`, `#FFDAD6`. Every component bound to the Error roles follows (badges, closed and broken states, error fields, skip notes, warning chip). [Color page](https://www.figma.com/design/EkGBbNG05BpkGpj7Ay2aBs/Design-System?node-id=49-569)
- Rule: text in `error` only on surface, surfaceContainerLowest, Low or Container (4.6:1 or more); on darker containers use onErrorContainer on errorContainer.

**Unchanged**
- Rust primitives stay as raw art colours in illustrations (for example the closed lift barrier). Piste red stays for pistes only.

## 0.3.1 · 2026-10-13 to 14

**Added**
- Brief card (Full, Compact; Example On/Off) built from Info chips, Divider and icons.
- Float look (cards that float on the blurred screen background): colour roles `surfaceFloat`, `outlineFloat`, `shadowFloat`, five alpha primitives, effect style Elevation/Float.
- Illustration/Screen background (Light, Dark), Screen header, Brief timeline, Brief note.

**Changed**
- Card Elevated and Brief card use the float look (surfaceFloat, 1 dp outlineFloat, Elevation/Float).

## 0.3 · 2026-10-11

**Added**
- Component set for the on-site MVP: buttons in 5 sizes, toggle, connected and icon toggle buttons, button group, FABs, chips, badges, piste badge and chip, selection controls, text inputs, search, feedback (snackbar, tooltip, progress, loading, skeleton, menu, dialog, bottom sheet, data state banner, empty state), lists and cards, expandable section, navigation, tabs. Light and Dark docs.
- 149 system icons, weather icons in the glass style, 110 warning icons (22 types x 5 levels), illustrations in Light and Dark.

**Changed**
- No tonal action button: cards use one Filled main action plus a Text button. Lifts closed illustration without a padlock. Property naming: State is the interaction state only; two-value properties use Off/On.

**Removed**
- `ski_school` icon. Numbered avalanche level icons.

## 0.2 · 2026-10-09

**Changed**
- Variables renamed to Material 3 names so they map 1 : 1 to Compose (`MaterialTheme.colorScheme`), Alpy-only roles in `AlpyTheme.colors`, state layers in `State/*`. Twelve duplicate roles merged. Radius renamed to the M3 shape scale.

## 0.1 · 2026-10-09

**Added**
- First build: foundations (primitives, colour roles, type, spacing, shape, elevation) and core components.
