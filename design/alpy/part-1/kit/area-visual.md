# Favourite area: hero, illustrated tile (A), postcard (B), heart badge and stamp

Proposed DS addition (D169) · CSS `kit.css` (FAVOURITE AREA VARIANTS) · gallery `kit.html` · screens `areas-a.html`, `areas-b.html`.
Why: "What's your favourite ski area?" read dry and texty (D169). Two popular areas only (typing replaces them), shown as pictures; no map on this screen (22 Oct part 1).

## Area vignettes (assets)
`assets/area-hintertux.svg` (glacier massif with the ice cap and the glacier gondola) and `assets/area-kitzbuehel.svg` (the Hahnenkamm with the Streif winding through the forest to the town, the Wilder Kaiser behind). 300 × 240, First Sun style and palette (light from the left, lit face warm, shade face blue, navy details). One vignette per popular area; other areas get a vignette when they are promoted, never a stock photo. Decorative (`alt=""`): the card's accessible name carries the content.

## Hero (`.kit-hero`), variant A
The library `first-sun-scene-light.svg` (soft, baked blur) across the top 256 dp, cropped at 30 %, fading into `background` over its last 96 dp. Top bar controls carry their own background on it (Icon button On photo, Button Elevated "Skip", D112). The title starts where the fade is solid: no text on art.

## Illustrated tile (`.kit-area-tile`), variant A
| Part | Size | Token |
| --- | --- | --- |
| Tile | half width (2 columns, gap 12), corner 16, clips | `surface-container-lowest`, Elevation/1 |
| Art | 104 high, cover, focus 50 % 40 % | vignette |
| Heart badge | 32 disc top right, heart 20 | `surface-container-lowest`, Elevation/1; heart `on-surface-variant`, selected filled `--kit-favourite` |
| Name | Title/Medium, up to 2 lines | `alpy-title` |
| Character line | Body/Small: one fact ("Glacier · skiing all year", "Home of the Streif") | `alpy-on-surface-secondary` |

## Postcard (`.kit-postcard`), variant B
| Part | Size | Token |
| --- | --- | --- |
| Card | half width (gap 16), white print border 6, corner 16, tilted ±1.5° (odd left, even right) | `surface-container-lowest`, Elevation/2 |
| Art | 256 high, corner 12, cover zoomed 1.18 to crop the snow foreground (`.kit-art--focus-right` for right-hand summits) | vignette |
| Heart stamp | 40 disc with a dashed postmark ring (1 dp `outline`), heart 20 | as the badge |
| Caption | name Title/Medium; one stat: Data/Small number + Body/Small word ("3,250 m glacier", "233 km of pistes") | `alpy-title`, `on-surface`, `alpy-on-surface-secondary` |

## States (tile and postcard: the whole card is one `role="checkbox"` target, far above 48 dp)
| State | Change |
| --- | --- |
| Enabled | as above (postcard tilted) |
| Hovered / Pressed | 8 % / 10 % state layer over the whole card |
| Focused | 3 dp focus ring 2 dp outside |
| Selected (`aria-checked="true"`) | 2 dp `secondary` ring outside, heart filled `--kit-favourite`. Postcard: straightens (0°), lifts to Elevation/4, the stamp turns −12° and grows to 1.08 (200 ms, emphasized decelerate; none with reduced motion) |
| Disabled | 38 %, no shadow; the character line says why ("Not scored this season") |
Accessible name: "Kitzbühel, Home of the Streif, favourite" / "Hintertux, 3,250 m glacier, favourite"; TalkBack reads the checked state. Badge and stamp are `aria-hidden` indicators.

## Page contracts
- **A, illustrated:** hero, title + one line ("We score it for tomorrow, every evening."), Search bar, "Popular", two tiles, action bar ("Show 1 on the map"; none when nothing is picked).
- **B, postcards:** top app bar (Back, Skip), title only, two postcards, Search bar below them in the thumb zone ("Or search all ski areas"), action bar.
- Search opens the library Search view; its results use `area-card.md` rows (the text row stays the pattern for long lists).
Not in tokens: the tilt (±1.5°), the stamp turn (−12°, 1.08), the 200 ms motion and the art zoom (1.18) are art direction and motion values the library has no tokens for yet.
Compose: `Card(onClick, modifier = Modifier.toggleable(role = Role.Checkbox).graphicsLayer { rotationZ = tilt })` with `animateFloatAsState` for tilt and stamp; vignettes from the raster set. iOS: `Button` + `.rotationEffect`, `.accessibilityAddTraits(.isSelected)`.

## Rework of variant A (D170), current
D170 rejected the tiles, the per-area vignettes and the backgrounds behind Back and Skip. `areas-a.html` now:
- **Hero** (`.kit-hero--ski-area`): one existing illustration, `assets/story-sunshade.svg` (the First Sun ski area: two lifts, huts, snow), crisp, cropped at 66 % so the lifts and huts lead; 200 dp (a quarter of the frame). A light page-colour veil from the top keeps the plain top bar readable (a gradient, not a container), and the art fades into the page over its last 64 dp, before the title.
  - **r6 (D327 #7, 7 Nov):** the shipped screen shows Home's header band instead (`kv-band-art`, kit-visual section 3, `kit/visual-hero.md` 3j): `assets/visual/band-home-bluehour.svg` (Dark `band-home-night.svg`), 186 high, cropped from the bottom, no top veil, the same 64 dp fade. The kit source above keeps the story-2 crop; the visual layer swaps it.
- **Top bar**: the plain library Top app bar (Icon button Back, Text button Skip), no background. Skip shows only while nothing is picked; with one pick it is gone (the main action takes over).
- **Rows**: the popular areas are full-width `kit-area-card` rows, the same shape as the search results that replace them, with one identical neutral leading glyph for every area (`.kit-area-card__glyph`: 40 circle, `surface-container-low`, `resorts` icon 20 in `on-surface-variant`), name, one fact line, heart. No per-area art. Short names so rows align ("Hintertux").
- **Accessible name**: area + fact ("Kitzbühel, Home of the Streif"); the state is "Favourite" / "Not a favourite" (Compose `stateDescription`, `Role.Checkbox`).
- The tile, postcard, heart badge, heart stamp and area vignettes above stay in the kit only as rejected options (D170).
