# Avalanche danger card, the official piste map tile and viewer (kv-aval, kv-aval--severe, kv-aval-split, kv-plan, kv-viewer, kv-zoom)

Proposed DS addition (11 Nov 2026, D368 (2), D369; the 11 Nov design review, part E) · **Changed 11 Nov (E2, D370 (7), (9))**: the avalanche card is the official warning card with the library's avalanche warning icons (no numbered tiles, no green), new places, the piste map as a map tile plus a viewer. **Changed 12 Nov (E3, D372 (1) to (4))**: never a number anywhere (the push and the kit now say the official word; round 1's numbered tile CSS and tokens deleted); High and Very high are the **severe card** (`kv-aval--severe`, section 1b); the worried peek never at avalanche danger 3 to 5 (rule 4); the brief order hero, tiles, Official warnings verified. **Changed 12 Nov (E4, D373 (1), (2))**: the severe card is option A "Danger zone" (a red tint, the error-role edge, a picture band with the peak above the elevation line washed red; section 1b), not the solid deep red block (rejected: "bloody red"); option B "Day pass stub" is on the board only (`Sessions/2026-11-11_meeting-changes/parts/gen_e4b.py`); the worried peek shows **whenever** "Official warnings" holds a warning, any level (rule 4). **Changed 12 Nov (E5, D376)**: the severe card is **A2**, option A without the picture band (Erfan: the mountain on top is "extra ... just overwhelming"): the tint, the error edge, the red title and the icon on its white disc stay, the card keeps the official warning card's own height (82 dp); variant C "Red rule" is on the board only (`Sessions/2026-11-11_meeting-changes/parts/gen_e5c.py`).
CSS `kit-visual.css` section 23 (23b the piste map tile, 23c the Weather bands, 23e the viewer, 23f the severe card) · markup written by `d368_e.py` (run by `d368.py`, the last step of `build.py`) · states `review/d368-avalanche-states.html` · screen `screens/pisteplan.html` · art `assets/warnings-flat/avalanches_*.svg` (flat copies of the library icons), `assets/visual/pisteplan-standin.svg`, `pisteplan-xc-standin.svg` (GENERIC stand-ins), `plan-paper*.svg` (the "no map" picture), `assets/visual/aval-zone*.svg` (E4's picture band, no longer used since E5; generator `d368_e.zone_svg`, kept as a record).
Why: the 11 Nov meeting made avalanche danger important and prominent (priority equal to or above the official warnings, scale 1 to 5, shown even at level 1, push from level 3 or 4) and the resort's own piste map mandatory (separate from the 3D map; cross-country only where it exists). Erfan's review of round 1 (D370): "it is kind of a warning"; use the warning colours and the avalanche warning icons of our library; green for low danger is misleading; a clear button to the piste map on every ski area page, to view and download. Erfan's review of round 2 (D372): "we have such icons for the avalanches warning. Why do you still put numbers there?"; "avalanche is a part of official warnings and should be treated as such"; no scared head above level 2; for high and very high danger "not only rely on the redness of the icon, but also give it a more scary red vibe".

**To confirm (Falco):** the data source, the exact scale and its words, the push threshold (3 or 4) and its timing, the bulletin times ("usually out at 17:00" is example copy), the piste maps' source and whether every area has one. **Muhammad:** whether the app keeps a downloaded map for offline. Never name a source as decided. All values in the frames are example data.

## 1. Anatomy (the card = the official warning card)
```html
<article class="alpy-card alpy-card--outlined kit-warning-card kv-aval kv-lvl-2" role="link" tabindex="0" data-to="forecast"
         aria-label="Avalanche danger tomorrow at Hintertux: level 2 of 5, moderate, above 2,000 metres; level 1, low, below. Official avalanche bulletin, Friday 17:00. Opens the avalanche detail on Weather.">
  <div class="kit-card__body kit-card__body--even">
    <div class="kit-warning">
      <img class="kit-warning__icon kv-aval__icon" src="../assets/warnings-flat/avalanches_tolerable.svg" alt="">
      <div class="kit-warning__text"><h3 class="kit-warning__title">Moderate avalanche danger</h3><p class="kit-warning__when">Hintertux · Above 2,000 m</p></div>
      <span class="alpy-icon alpy-icon--chevron-right kit-row-chevron" aria-hidden="true"></span>
    </div>
    <!-- stale only: <span class="alpy-freshness alpy-freshness--degraded kv-aval__fresh"><span class="alpy-icon alpy-icon--warning"></span>Today's bulletin · Thu 17:00</span> -->
  </div>
</article>
```
| Part | Spec | Token |
| --- | --- | --- |
| Card | the official warning card as it is (one look for official notices, D288): white, 1 dp hairline, no shadow, corner 16, padding 16, 12 dp gaps | `alpy-card--outlined`, `kit-warning-card` |
| Icon | the library avalanche warning icon of the level, 32 dp, flat session copy (no gloss, no shadow; as `wind_difficult`); decoration (the word names the level) | `assets/warnings-flat/avalanches_<level>.svg` |
| Title | the official level word + "avalanche danger", Title/Medium, ink; wraps at larger text (Considerable takes two lines at 1x) | `kit-warning__title` |
| Line | where: the elevation band of the shown level ("Above 2,000 m", "All elevations"); on Home and the brief the area first ("Hintertux · Above 2,000 m"); Body/Medium, ink | `kit-warning__when` |
| Chevron | the whole card opens the avalanche detail on Weather (part D, `id="aval"`); 48 dp target is the whole card | `kit-row-chevron` |
| Freshness | only when the bulletin is not fresh (D256): the degraded line closes the card | `alpy-freshness--degraded` |
| Heading | `h2` on the ski area page (no section), `h3` inside "Official warnings" | |
| Severe (levels 4, 5) | `kv-aval--severe` on the card: section 1b | `kit-visual` 23f |

**Levels** (`kv-lvl-1` to `kv-lvl-5`, `kv-lvl-none` stay on the card as plain hooks, no style of their own). The five danger levels on the library's four warning levels:

| Danger level (data) | Word on screen | Library icon | Hue | Card |
| --- | --- | --- | --- | --- |
| 1 | Low (never "no risk", "safe", "all clear") | `avalanches_tolerable` | yellow | normal |
| 2 | Moderate | `avalanches_tolerable` | yellow | normal |
| 3 | Considerable | `avalanches_difficult` | orange | normal |
| 4 | High | `avalanches_danger` | red | severe |
| 5 | Very high | `avalanches_extreme` | dark red | severe |
| none | (no bulletin, no level) | `avalanches_no-level` | grey | normal, not a target |

Why this mapping: the levels that change a skier's plan (3 to 5) keep the colours of the official bulletins skiers already know (orange, red, dark red); the library has no "no danger" colour, so Low leaves green (D370 (9)) and shares yellow with Moderate; the official word tells them apart. Never a number on screen (D18, D372 (1)): not on the icon, not in the title, the line, the push or the kit; the number stays only in the accessible name ("level 4 of 5, high"), for screen readers. Level 3 keeps the normal card: Considerable is a common mid-winter level, and keeping the red for 4 and 5 keeps it rare, so it still means something.

## 1b. The severe card (levels 4 and 5; `kv-aval--severe`, kit-visual 23f; E5 "A2", D376, 12 Nov)
Add `kv-aval--severe` to any `kit-warning-card` (the avalanche card here; part D's Weather card too). No markup change. A2 is E4's option A "Danger zone" without its 56 dp picture band (D376: "extra ... overwhelming"); it replaced E3's solid deep red card (Erfan: "not to just simply take the whole block and make it bloody red").

| Part | Spec | Token |
| --- | --- | --- |
| Size | the official warning card's own padding and height (16 even; 82 dp with a one-line title; Weather's 8 dp): nothing added, so it lines up with the wind warning under it | `kit-card__body--even` |
| Fill | the error container tint (red-50), with A's deeper top kept as a short glow: red-100 at the top edge, red-50 by 16 dp (the body's padding), so every word sits on red-50. Dark: red-900 mixed into night-800, 75 % at the edge, 40 % from 16 dp | `--kv-sev-top`, `--kv-sev-end`, `--kv-sev-glow` 16 |
| Title | the red status text: red-750 on red-50 7.1:1 (it never sits on the red-100 glow, 6.3:1); Dark red-200 7.8:1 | `--alpy-error-text` |
| Line, chevron, bands | ink (13:1) | `md-sys-color-on-surface` |
| Icon | the library icon on a 40 dp disc (the icon 28 dp, 6 dp air): white in Light, frost-100 in Dark | `--kv-sev-plate` |
| Edge | 1 dp of the error role: Light red-700 5.3:1 on the page, Dark red-300 7.4:1 | `md-sys-color-error` |
| Bands (Weather) | the `kv-aval-split` icons on the same discs; the hairline between rows the error role at 30 % | |

Calm by rule: the same words and anatomy as every level, no stripes, no hazard pattern, no motion, no exclamation mark. Status never by colour alone: the word (High, Very high) and the icon carry the level. On Home the worried peek rests its paws on the card's top edge. Rendered: states rows 2 to 6 and 10. E4's option A with the picture band (rejected D376) and variant C "Red rule" (E5, board only, not built: the white official card with a 4 dp red rule on its left edge, double for Very high, only the level word in red, the icon on a red-50 disc) are on the boards `E4-avalanche@2x.png` and `E5-avalanche@2x.png`. Option B "Day pass stub" (board only, not built): a deep red stub on the left with the icon on a white disc and a small white peak, the app's perforation, the body in the tint; compact, but "Very high avalanche danger" wraps to two lines.

## 2. Where it goes
- **Ski area page** (`page`, `pageon`, every page frame): after "Get your ski brief", before the Weather card (D370 (9): "it's more connected to the weather"). No section head.
- **Home Today, Home Tomorrow, the brief:** the FIRST item of "Official warnings" (D370 (9), D372 (2): it is an official warning and treated as one); the weather warnings follow it, 8 dp apart (one section). Home Tomorrow had no warnings section: it is created right under the answer (`ht-warn`), before "Tomorrow in your areas". The brief: the hero and its Why, the two map tiles, then "Official warnings" with the avalanche card first (D370 (2), D372 (2); verified on `brief`, `brief-full`, `brief-dark`, 12 Nov).
- Every screen shows the level of the shown day (Home Today: today's bulletin; the page, Home Tomorrow and the brief: tomorrow's). Weather (part D) shows both elevation bands (section 5).

## 3. States (review/d368-avalanche-states.html, rows 1 to 4)
| State | Card |
| --- | --- |
| Healthy | the level's icon, "<Word> avalanche danger", the band of the higher level; no Freshness line (D256) |
| Two levels (by elevation) | the higher level with its band; the lower one only on Weather and in the accessible name |
| Level 3 (Considerable) | the normal card with the orange icon; the push (section 6); on Home the worried peek beside the section head (rule 4) |
| Levels 4 and 5 (High, Very high) | the severe card (section 1b), on the page and on Home (row 2, Light and Dark); on Home the worried peek (rule 4) |
| No bulletin yet | grey icon, "No avalanche bulletin yet", "Usually out at 17:00" (example); not a target. Out of season: "No avalanche bulletin", "Bulletins start with the season". Never hidden |
| Stale | the last level kept, the degraded Freshness line closing the card ("Today's bulletin · Thu 17:00"); still opens Weather |
| Area without a bulletin | grey icon, "No bulletin for this area", "Ask the resort before you go off-piste"; not a target; never a guessed level |
| Offline | the saved level under the screen's one offline banner, no line of its own |

## 4. Rules
1. Official data on the official warning card; the library's warning icons, never the EAWS pictograms or another brand's artwork. Status never by colour alone: the word always.
2. Level 1 is "Low". Copy never says "no risk", "safe" or "all clear".
3. Brand voice: candid, calm, specific. The card states the level and where; the push adds one calm step. No exclamation marks.
4. **Characters (D373 (2), 12 Nov; replaces D372 (3)):** never ON the avalanche card. The worried peek (D346 #6) beside the "Official warnings" head (it rises into the head row; its paws rest on the first card's top edge, the avalanche card) shows **whenever the section holds a warning**: any weather warning, or the avalanche danger at any level, alone or not, Low included. Erfan: if the head shows only sometimes, people read its presence as danger. No warning (no section): no peek. The grey no-level card alone is not a warning: no peek. Pose: the wind pose with a wind warning in the section (as approved), else the plain worried peek. It is the only character on the screen (rule 3, D346 #6): on Home Tomorrow the dressed character over Before you go steps aside while the section is there (call). Offline or broken data: no character (QA E-m1). Larger text: the existing guard (`kv-perch--quiet`). The ski area page has no "Official warnings" head: its brief card keeps its approved peek at every level and no worried peek is added (call). Recipe: `d368_e.rebuild_warn`, `drop_other_peeks`.
5. One card, one destination: the whole card opens Weather's avalanche detail; the no-level states are not targets.

## 5. For part D: the two elevation bands (kv-aval-split) with the icon
```html
<div class="kv-aval-split" role="group" aria-label="Avalanche danger tomorrow at Hochzillertal: above 2,000 metres level 2 of 5, moderate; below 2,000 metres level 1 of 5, low. Official avalanche bulletin, Friday 17:00.">
  <div class="kv-aval-split__row kv-lvl-2"><img class="kv-aval-split__icon" src="../assets/warnings-flat/avalanches_tolerable.svg" alt="">
    <span class="kv-aval-split__word">Moderate</span><span class="kv-aval-split__band">above 2,000 m</span></div>
  <div class="kv-aval-split__row kv-lvl-1"><img class="kv-aval-split__icon" src="../assets/warnings-flat/avalanches_tolerable.svg" alt="">
    <span class="kv-aval-split__word">Low</span><span class="kv-aval-split__band">below 2,000 m</span></div>
</div>
```
One row per band, the higher band first, 48 dp rows, a solid hairline between them (the same element, D360). The icon 32 dp (`kv-aval-split__icon`, the warning card's size), the word Title/Small ink, the band Body/Medium ink. A single level: one row, "all elevations". Icon per level: section 1's table. At levels 4 and 5 the card around the bands takes `kv-aval--severe` (section 1b; states row 7 shows it). Round 1's numbered tile (`kv-aval__level`, `kv-aval__num`, the `--kv-aval-*` tokens, the level variables and the raw orange) was deleted on 12 Nov (E3): nothing used it.

## 6. The push (from Considerable; threshold and timing: Falco)
Title "Hochzillertal: considerable avalanche danger tomorrow", body "Above 2,200 m. Leaving the piste? Read the bulletin first." The official word, never the number (E3, D372 (1)). Sent once when tomorrow's bulletin for one of your areas reaches the threshold; opens the ski area page. No character. With the brief on, whether the brief carries it instead: to confirm.

## 7. The official piste map on the ski area page (kv-plan: a map tile)
```html
<div class="kit-map-tiles kv-tiles kv-plan kv-plan--one" role="group" aria-label="Official maps">
  <button class="kit-map-tile kv-plan-tile" aria-label="Piste map: the official piste map of Hochzillertal, to view and download. Opens the map viewer." data-to="pisteplan">
    <span class="kit-map-tile__media kv-plan-tile__media"><img class="kit-map-tile__art kv-plan-tile__art" src="../assets/visual/pisteplan-standin.svg" alt=""></span>
    <span class="kit-map-tile__caption"><span class="kit-map-tile__title"><span class="alpy-icon alpy-icon--map" aria-hidden="true"></span>Piste map</span>
      <span class="alpy-icon alpy-icon--chevron-right kit-row-chevron" aria-hidden="true"></span></span>
  </button>
</div>
```
- On **every** ski area page, right after "Today on the mountain", before Follow the sun (the official resort data together; then the 3D map).
- Home's map tile pattern (kv-tiles: one whole card, the picture, the opener row with icon, title and chevron; a button): the picture says "a map you open" at a glance (D370 (7): "a clear button"). One map: one full-width tile, the picture at 21:9. With a cross-country map (only where the resort publishes one): the pair of Home's tiles, "Piste map" | "Cross-country" (`alpy-icon--cross-country`), each its own destination (D363).
- The picture is the resort's own map (its image, or the first page of its PDF), cropped to the tile. The review uses a **generic stand-in** (`pisteplan-standin.svg`): never a real resort's artwork.
- Offline: the caption adds "Opens when you're online" (`kit-map-tile__line`, as Follow the sun, D269); a downloaded map opens anyway (then no line).
- No map from the resort (a data gap, to confirm with Falco): one quiet line in the tile's place, `kit-warning-none kv-plan-none` with the map icon, "Hochzillertal has no piste map to show". Not a target, never a blank.

## 8. The viewer (screens/pisteplan.html; kv-viewer, kv-zoom)
- Full screen, no navigation bar. Pinned top app bar: Back (to the page), the resort's name (Title/Large), "Official piste map" (Body/Medium) under it; a last-season map shows the degraded Freshness line there instead ("Last season's map · 2025/26").
- The canvas (`surface-container`): the map fitted to the width (pinch to zoom up to 4x, drag to pan, double tap zooms in); "Pinch to zoom" (Info chip, shade) on the first open only; the zoom pill (two 48 dp icon buttons, zoom in / out, on the map controls' white pill) at the canvas's bottom right, for gloves and screen readers (zoom out disabled at the fitted size). Turning the phone shows the map in landscape.
- The actions bar over the gesture bar: **Download** (Filled M 56 dp, the one main action: saves the file to the phone's Downloads and keeps it for offline) and **Share** (Outlined M: the system share sheet with the file). After Download: Snackbar "Piste map saved to Downloads", the button reads "Saved" with a check.
- States (review/d368-avalanche-states.html, row 6): zoomed; saved; last season's map; offline and not downloaded (library spot `source-offline`, "The piste map needs a connection", "Download it once while you're online and it opens anywhere, even without signal.", both actions disabled); no map from this resort (the file is gone: the folded map, "No piste map from Hochzillertal right now", "The resort's map can't be found. The 3D map shows every piste and lift.", Outlined "Open the 3D map", no actions bar); Dark (the night canvas; the picture keeps its own colours).

## 9. Android (Compose)
The card: the official warning card's OutlinedCard Row (Image 32 dp from `warning_avalanches_<level>`, the Column of title and line, the chevron Icon), clickable, `semantics { contentDescription = … }` with the full sentence. Severe (4, 5): the same OutlinedCard with `BorderStroke(1.dp, colorScheme.error)`, `containerColor = Color.Transparent` over a `Brush.verticalGradient` (red-100 to errorContainer over the first 16 dp, errorContainer below; Dark the night mixes), no picture (E5), the title in the error text colour, the icon inside a 40 dp white `CircleShape` Box. The piste map tile: the Home map tile Card (AsyncImage of the resort's map with ContentScale.Crop, the caption row). The viewer: a Scaffold with a TopAppBar (two lines), a zoomable image (`Modifier.transformable` or a zoom library; a PDF page through PdfRenderer), a small column of IconButtons, a bottom Row of Button and OutlinedButton; Download through `DownloadManager` (or MediaStore), Share through `Intent.ACTION_SEND` with a FileProvider URI.

## iOS
The card: a grouped inset row with the same icon; severe: the row's background the same red tint (no picture, E5), the title in the red status text, the icon on a white circle. The tile: the same card. The viewer: QuickLook (image and PDF) gives zoom, share and "Save to Files" natively; keep Alpy's top bar text and the Download / Share pair if QuickLook is not used. No rethink needed.

## Changed 12 Nov (D380 (2)): the official piste map entry is a row card
Round E2's map tile (23b) "looks a bit gigantic": the entry is now `kv-plancard` (kit-visual 25a, proposed DS addition), the Follow the sun card's anatomy and height (`alpy-card--splash kit-card--list kit-feature-entry`: 48 dp art, Title/Medium, one Body/Medium line with ellipsis, chevron, the whole row one target), on an ice wash (`--kv-plan-wash`; Dark: ice-900 mixed 55 % into the card surface) so it reads apart from the sun card under it. Place unchanged: after "Today on the mountain", before Follow the sun.

| Case | Card |
|---|---|
| Piste map | art `assets/visual/glyph-pistemap.svg` (a light folded map: snowy massif, two pistes, one lift line, firs; no piste difficulty colours), "Piste map", "Official map to download" → screens/pisteplan.html |
| With a cross-country map | the same card as a second row right under it (`kv-plancards`, gap 12, `role="group"` "Official maps"): `glyph-xcmap.svg`, "Cross-country map", "Official trails to download". Rows, never tiles |
| Offline | the line says "Opens when you're online" (as Follow the sun, D269); a saved map opens anyway |
| No map from the resort | the same card, not a target: no chevron, no shadow, `surface-container-low`, the art at 50 %: "Piste map" / "No map from the resort yet" |

Why "Piste map", not "View piste map": the card names the thing like its neighbours (the row itself is the action) and matches the viewer's title. Written by `d368_f.py` (step plan) over the tile `d368_e.py` still writes on every build. Compose: the Follow the sun `ListItem` in the same Card, `Brush.linearGradient` for the wash.

## Changed 12 Nov (D381 (1), (2)): white card, no card without a map
- The piste map and cross-country cards are WHITE like the official warning cards: `surface-container-lowest` (Dark: the card surface), no wash, no gradient (`--kv-plan-wash` removed); the card's hairline and its lift stay as on Follow the sun. Compose: the plain Card colour, no `Brush`.
- No map from the resort: NO card at all (no greyed card, no line, no announcement). The table row "No map from the resort" above is void; the states page lost that cell (row 8 is now 5a to 5c).
- The viewer keeps one "no map" case, 6e, renamed "the map is gone after the tap": the card was there, but the file cannot be loaded when the viewer opens (the resort removed or moved it). A resort without a map never reaches the viewer.

## Changed 12 Nov (QA fix round, d368_e.py, d368_g.py)
- The ski area page's card names its day in the line: "Tomorrow · Above 2,000 m" (Home names the area: "Hintertux · Above 2,000 m"). The stale state says "Today · Above 2,000 m" plus the degraded Freshness line (QA 1 M2).
- The bulletin for a day is the one from 17:00 the day before; no frame names a bulletin time after its own clock (Home Today 06:31: "Friday 17:00"). "No avalanche bulletin yet" only before 17:00, the same words on the page and on Weather (QA 1 M3, QA 2 M10).
- Every Home shows the card: `live` (Hochzillertal today), `homeoff` (Hintertux tomorrow, with the worried peek as the only character), the off-season Home (the grey no-level card "No avalanche bulletin" / "Bulletins start with the season": the regional bulletin is not daily yet; never silence, never a guessed level; not a target, no peek) (QA 2 B1).
- The piste map card's line is "Official map to download" (one verb with the viewer's Download); cross-country "Official trails to download" (QA 1 m10).
