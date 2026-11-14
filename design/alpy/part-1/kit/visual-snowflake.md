# Visual pass: THE Alpy snowflake (proposed DS addition, D341, 8 Nov 2026; everywhere since D357, 10 Nov)

**Used everywhere, incl. icons and map (D357):** the weather icons, the library snow icons, the 3D map's snow particles, the page crystals, the header snowfall, the cards and the illustrations all draw this one shape; only the colour (and size and line, by context) differs.

One snowflake for every decorative snow in the app (Erfan, D341: "one snowflake, consistent everywhere, more realistic"; the round beads read as water drops, the three-line flake was another style). Source: `snowflake.py` (one function, used by every generator).

| Part | Spec |
| --- | --- |
| Shape | The app's own snowflake (the Why picture and the snow icon, `assets/visual/why-snow.svg`): six arms; one V pair of side branches per arm at 62 % of its length, 28 % long, 38 degrees off the arm; round caps and joins. Stroke only |
| Sizes (diameter) | D342 ("less attention-grabbing"): S 2.8 to 4.4 dp: six plain arms (branches would fill in) · M 4.4 to 6 dp · L 6 to 8 dp (cards and character art). Depth = size and opacity only, never another shape |
| Line | diameter / 9 (0.6 dp minimum); in character art 1.5 art units (about 1.1 dp at a peek's scale), to sit with the drawing's lines |
| Ink and opacity (D342: quite transparent) | cards: blue-300 #8dbbeb, near .75, far .5; the Light page tiles #9fc2ea at .3 to .62; header on a sky or photo: white at .42 to .68 with a soft shadow (0.4 dp down, 0.6 blur, #0d243c 30 %, 45 % on a photo); a pale sky: blue-300 at .32 to .52; Dark: white at .35 to .55 (header), cards 60 % of the Light value |
| Turn | each flake turned 0 to 60 degrees (seeded per screen, stable), so a field never looks stamped |
| Spacing | centres 17 dp or more apart on cards (clusters read as asterisks), 26 dp in a header (20 on a photo), 34 dp in the page tiles; 12 to 14 dp or more from any text or control |
| Never | round dots, drops, beads or pellets as snow; a rim or outline around a flake (Dark character art draws its flakes without the moonlight rim) |

Where (built 8 Nov, everywhere): Snow news (`snow_news_art.py`, 0.3 per reported cm), the More snow card on Weather (five flakes, `visual.py` NS_FLAKES), the characters' falling flakes (`gen_character_art.py` `flake`), the header snowfall (`place_visual.py` `snowfall`; the photo's open sky 24 small flakes, D343), the page's snow tiles (`gen_visual_art.py` `flake_tile`), the Snow Rush game's frost flakes (`gen_row7.py` `_flake`).

Android: one vector path per size class (S without branches) drawn with `rotate` and alpha; Compose `Canvas.drawPath` with `Stroke(cap = Round)`. iOS: the same `Path` in a SwiftUI `Canvas`.

## Used everywhere, incl. icons and map (D357, 10 Nov 2026)

Erfan: the 3D map's round snowflakes, the weather icons' snowflakes and the illustrations' snowflakes must all follow the Alpy snowflake; only the colour may differ. This extends D341 from decoration to the icons and the map (it overrides the fixed icon set of D298 for the snowflake glyph only; the rest of every icon stays as it is).

| Context | Size | Line | Ink |
| --- | --- | --- | --- |
| Weather icons (48 grid, shown at 32 and 48 dp) | 5.2 to 7.6 source units (6.9 to 10 px in the 48 grid): the largest flake that keeps 0.6 units from every rain drop, bolt and neighbour flake; its top rises at most 1.8 units over the old asterisk (never into the cloud) | diameter / 8 (an icon reads at full ink on white; a touch heavier than the decorative d / 9) | the icon's own: #065588 Light, #8DBBEB Dark |
| Library icons (24, masks) | fresh-snow: 16.4 (ink 18.2, as the old glyph); snow-depth: 8.4 (ink 9.7, the old 7.8) | 1.8 (the set's line); snow-depth 1.3 (1.8 would close its small branches) | currentColor |
| 3D map particles (Muhammad's renderer; the stand-ins baked) | 4.6 to 7.6 dp (one step over the old dot, so the branches read on the terrain) | diameter / 9, 1.1 px minimum | white at .74 to .90, soft shadow (0.7 down, 1 blur, #0d243c 45 %), as on a photo |
| Page crystals (place_visual.py) | 5 to 9 dp (unchanged) | diameter / 9 | #7fb0e6 at .38 to .55 (unchanged) |
| Under 4.4 dp anywhere | six plain arms (PLAIN_UNDER) | | |

### Swap table (visual-layer copies now; the library at the finish step)

| What | Library master (untouched) | Visual-layer copy (in use) | Swapped by | Where it shows |
| --- | --- | --- | --- | --- |
| 45 weather icons with snow (d_300 to d_480, d_640 to d_780 and their n_) | `Design System/Styleguide/assets/weather/light/` and `dark/` (and the session's shadowless copies `assets/weather-flat/`, D197) | `assets/visual/wx/<code>.svg` (only the flake paths changed, marked `data-flake="alpy"`) | `visual.py` `one_flake` (src swap after the recipe) | Weather hero and hours (forecast, forecast-full, forecast-states), the ski area page's Weather card (page, page-full, page-states, pageon, pageon-full, stay, optin, row3-states, long-name). In use today: d_410, d_420, d_440 |
| Icon fresh-snow | `assets/icons/fresh_snow.svg` | `assets/visual/icon-fresh-snow.svg` | `kit-visual.css` section 19 (mask-image) | Weather facts, the Resort tab, the day sheet, sun3d-states layers, row5 to row7 kits and states |
| Icon snow-depth | `assets/icons/snow_depth.svg` | `assets/visual/icon-snow-depth.svg` | `kit-visual.css` section 19 | the Resort tab, noscore, row7 and row8 pages |
| 3D map stand-ins (crops of Muhammad's build) | `assets/map3d-standin.jpg`, `assets/map3d-standin-ride-sharp.jpg` | `assets/visual/map3d-standin.jpg`, `assets/visual/map3d-standin-ride-sharp.jpg` (16 and 11 round particles retouched out, the flake drawn in their place) | `visual.py` `one_flake` | sun3d, sun3d-states, row5-states |
| Page crystals | (session art) | `assets/visual/placed/*.crystals.svg` (298 redrawn in place, positions kept) | `place_visual.py` `crystal()` now draws `snowflake.path_d` (`--redraw-crystals` converted the stored files) | every Light page with crystals |

Staged for the DS update (finish step): `Sessions/2026-11-06_visual-rollout/parts/d357/library/` holds the 90 library weather icons (light and dark, with their drop shadow) and the two icons redrawn the same way (`python3 gen_one_flake.py --library <dir>`). At the finish step: replace them in the Styleguide, outline the two icons' strokes for Figma and the Android vectors, re-export the Android WebP weather set (`drawable-*`, `drawable-night-*`), mirror the 45 Weather sets and the two icons in Figma, delete `assets/visual/wx/` and the two icon copies, drop section 19 of kit-visual.css and `one_flake`'s weather swap.

Still drawing an old flake, on no screen today (library follow-up): the illustrations `spot-fresh-snow-light/-dark` (asterisks); the warning icons frost, snowdrift, snowfall and thaw (5 levels each). Not snowflakes, kept: the snowmaking icon's spray dots, the night icons' stars, the dug-up snow clumps of `peek-dig-nussi` (no screen).

For Muhammad (the real 3D map): the snow particle sprite is this flake (one vector path per size class, white, the soft shadow), never a round dot; it shows only where snow is forecast for the shown place and time (D322; the 4 Nov removal of the snow animation stands for days without snow). Two particles in the stand-in stay round because they sit behind a station marker or inside a piste's white edge (the retouch would damage them).
