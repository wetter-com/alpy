# 3D map (3D map tab): two modes, Sun and shade | Day scores

Proposed DS addition (29 Oct 2026, row 2 round 3; round 4 on 30 Oct after Erfan's review, D198 to D201; QA fix round the same day; round 5 the same day after D204, D205) · CSS `kit-map3d.css` (imported by `kit.css`) · generator `gen_row2_map.py` · screen `sun3d` · states `review/sun3d-states.html` · renders `renders/sun3d@2x.png`, `renders/sun3d-states@2x.png` · earlier rounds in `before_round3_map3d/`, `before_round4/map3d/`.
Why: the ONE 3D map of the app (D187), launch USP "where is the sun when, tomorrow" (22 Oct parts 2 and 3), built on Muhammad's build (D189). Round 4: the map is what people came for, every sheet as small as possible (D201), and every colour, icon and number reads without thinking (D192, D198, D199).

**Map image (stand-in, D200).** Every frame shows a crop of Muhammad's 3D render as a stand-in: `assets/map3d-standin.jpg` (from `reference/muhammad-3d/02.jpg`, his baked livecam pin painted out) and the ride-along close-up `assets/map3d-standin-ride-sharp.jpg` (from `01.jpg`, 640 × 1110 at x 0, y 340: close to 1:1 at 2x, so it is sharp; the older upscaled `map3d-standin-ride.jpg` is no longer used). It is not our art. The frames carry NO label for this (D200: "Stand-in render" was not understood); only this spec and the states page captions say it.

## The one rule: chrome is white, content wears its answer (D193, round 4 wording)
| | Chrome (fixed controls) | Content (anchored to the terrain) |
| --- | --- | --- |
| What | Today \| Tomorrow, mode pill, compass, "What's on the map" | hut pins, piste score pins, closed lift tag ("Wimbachexpress / Closed today") |
| Look | white (`surface-container-lowest`) circles and pills, Elevation/2, grey icons, selected = `secondary` fill | a coloured tag with a 2 dp white ring and a pointer, coloured by what it says: sun yellow, shade navy, day score band, closed red; always icon or number plus a word |
| Where | screen edges (top left, right column) | on the terrain, moves with the camera |
| Spec | `map-controls.md`, `map3d-tools.md` | `map3d-marks.md` |
Round 3's dark pins are retired: Erfan did not read them as content (D198). The colour now IS the message, so it reads at first sight, and it can never be mistaken for a white control.

## Two modes, one switch (D194)
The Map tab's two-icon layer pill (`map-controls.md`, D168), under the top app bar (`.kit-map3d-mode`). One mode at a time, never mixed, never in the "What's on the map" sheet.
| Mode | Answers | On the map | Sheet |
| --- | --- | --- | --- |
| **Sun and shade** (default; "Follow the sun" on `page` opens it; a Lifts row opens it with the lift selected) | where is the sun at this hour tomorrow, when is my hut in the sun | sun yellow and shade navy over the terrain at the chosen hour; hut pins (DS `sun` icon on a sun tag, DS `shade` icon on a shade tag, with the name, D198) | collapsed (default): key (swatches carry the same DS icons as the pins) + freshness, then ONE row: hour + its sun tag, the named strip, Play. Expanded: + the huts (choose the strip's subject) |
| **Day scores** (top icon; Pistes tab "Show on 3D map" opens it with the piste selected) | which pistes are best tomorrow | no tint; score pins wear the band (Great green, Good yellow, Poor red containers) with the piste's name over "9.2 Great"; only pins that fit (here 2) | "Best pistes tomorrow" + Forecast · 17:00; colours explained once; a fixed viewport (2 rows + the top of the third) that scrolls inside; rows "9.2 Great" like the pins |
**Map content in both modes** (D194, fix round): lifts and their official status are map content, not mode content. The closed lift (dashed line + its tag) shows in Sun and shade, Day scores, No sun and every selection; only "No live status" hides it (status unknown). Mode content (the tint, hut pins, score pins) belongs to its mode. **A selection stays inside its mode:** a selected lift keeps the Sun and shade tint (the pill still says Sun); other mode tags hide for focus.
Webcams are off by default on this map (they show today; this map is tomorrow).

## Colours (D199, D204): the round 2 key at full strength on the sheet, the same two colours softly on the map
| Token | Value | Used by |
| --- | --- | --- |
| `--kit-map3d-sun` | `sun-300` #f5d25b | key swatch, strip cells, sun pins, sun tag (full strength); the map glow (partly, below) |
| `--kit-map3d-on-sun` | `sun-900` #3a3214 (9.6:1 on sun) | text and icon on sun |
| `--kit-map3d-shade` | `ice-900` #163a50 | key swatch, strip cells, shade pins, shade tag (full strength); the map cooling (faint, below) |
| `--kit-map3d-on-shade` | `slate-0` white (11.9:1 on shade) | text and icon on shade |
**Map tint (round 5, D204): sun and shade on a bright day, never day and night.** Round 4 laid the key yellow at full strength next to a 40 % navy: Erfan read a full yellow side next to a night side. Now the map carries the same two key colours, softly; the key swatches, the strip cells, the pins and the sun tag keep them at full strength (unchanged, D204).
| Layer | Token values | Reads as |
| --- | --- | --- |
| Sun glow (`.kit-map3d__sun` + `.kit-map3d__sun-wash`, the sunny slopes) | the key yellow in `overlay` at **.6** (relief stays) + the key yellow in `hard-light` at **.3** (warm light, lifts the slopes) | sunlit snow, warm, the relief visible |
| Shade (`.kit-map3d__shade`) | the key navy in `multiply` at **.08** (round 4: .4; round 5 first pass .15 still read overcast) | a light cooling: the slopes stay daylight, a little bluer and darker |
| Edge | feathered, SVG blur 14 view dp (`EDGE_FEATHER`), **no edge line** (round 4: blur 6 + a 2 dp sun line) | a soft transition, like light on a slope |
Picked from 20 variants rendered side by side (scratch, not kept): overlay alone at 1 = a flat yellow field (round 4); overlay .55 to .7 with or without a screen wash = khaki or olive on this blue-grey render (yellow at mid lightness turns olive); screen or soft-light alone = pale cream (rejected in D199); hard-light alone = warm but flat; navy in `color` = piste colours went muddy; ice-100 in `screen` = milky, pistes faded. Overlay .6 + hard-light .3 keeps the relief and gives the warmest glow that is still clearly the key yellow; navy multiply .08 (first pass .15) keeps the piste colours true and the shaded side in daylight. The sun pins keep their ink hairline and stay distinct on the glow. **No sun tomorrow** is unaffected (overcast veil + cloud shadows, no glow anywhere): it still reads as no sun.
**For Muhammad: the sun/shade edge.** The stand-in draws the edge as one smooth curve (`SUN_PATH`). That is only a stand-in. In the build the edge comes from the terrain lighting at the chosen hour, so it follows the ridges and the slope aspect (a north face can be in shade next to a sunny south face) and moves with the hour. Keep the edge soft (about 14 dp feather at the default zoom, no edge line, D204) and the tint light: a glow on the sunny slopes, a light cooling in the shade, never a flat colour field. **In the app** the tint lights the terrain UNDER the OSM lines (Muhammad's terrain lighting), so piste colours stay true. The stand-in has its lines baked in: the one piste in the sun (Kristallabfahrt) is redrawn on top (`.kit-map3d__line-on-top`, path fitted to the render in round 4); a short red piste near the edge still takes the tint in the stand-in only.

## Anatomy (healthy = Sun and shade, sheet collapsed, `screens/sun3d.html`)
| Part | Spec |
| --- | --- |
| Top app bar | Small, Back → `page`, "Hochzillertal" |
| 3D view `.kit-map3d` | 88 to the in-area bar (712); map image (stand-in, above) |
| Day pill | compact Today \| Tomorrow, top 100, left 16 |
| Mode pill | top 100, right 16, 48 × 92: Day scores, Sun and shade |
| Compass, What's on the map | two 48 circles under the mode pill (8 apart): `map3d-tools.md` |
| Sun and shade tint | SVG in view dp: sun glow (key yellow overlay .26 + sun-100 in screen .25: warm light between yellow and white (D211; .18 + .45 was too white, D210; .6 + hard-light .3, then .3 + .15 were too yellow, D209)), shade (multiply .08), 14 dp feathered edge, no edge line (D204) |
| Pins | `map3d-marks.md`: Kristallhütte (sun, selected = the strip's subject), Wedelhütte (shade), "Wimbachexpress / Closed today" (48 dp button → lift sheet) at 283, 340 |
| Sheet | collapsed: top 576, 136 high (map 88 to 576 = 488 dp, 78 % of the view). Expanded: top 468, 244 high (`map3d-sheets.md`) |
| In-area bar | Home · Weather · Lifts · Pistes · 3D map (selected) |

## Sun time control (`.kit-sun-time`, D199, D201.1)
One row: `[hour + sun tag] [named strip] [Play]`, 16 margins, 12 gaps.
| Part | Spec | Token |
| --- | --- | --- |
| Hour | "11:00" Title/Large, tabular, min width 56 | `alpy-title` |
| Sun tag `.kit-sun-tag` | under the hour: the subject's state at that hour. `--sun`: DS `sun` icon 16 + "Sun"; `--shade`: DS `shade` icon + "Shade". 20 high, pill, Label/Medium. Same look as the pins, so it doubles as a live key. Also the hut rows' "Sunny 09 to 12" (24 high there), never the pale library Info chip sun (D199) | `--kit-map3d-sun` / `-shade` + their ink |
| Strip label | "Kristallhütte · Sunny 09 to 12": the subject and its sun hours in words (answer first), Title/Small, one line, ellipsis | `on-surface` |
| Strip `.kit-sun-strip__track` | one cell per hour 08 to 16 (9), 16 high, 2 gaps, corner 2 (ends 8); a cell is sun or shade at that hour for the subject | `--kit-map3d-sun`, `--kit-map3d-shade` |
| Thumb (lens) | a white 3 dp ring (cell + 6 wide, 28 high, corner 8) with a hairline ink edge inside and out and Elevation/2; hollow, so the chosen hour's colour shows through. White, raised and larger than a cell: it never reads as a segment (D199). Dragged: Elevation/3 | `surface-container-lowest`, `on-surface` |
| Axis | every hour under its cell, Label/Small tabular; the chosen hour Label/Small Prominent | `alpy-on-surface-secondary` (7:1), `on-surface` |
| Play | library Icon button outlined (40, 48 target); Pause while playing, one hour per second | |
Interaction: the strip is one `role="slider"` (08 to 16, step 1 hour); tap or drag anywhere on it; arrow keys step. It drives the tint, the pins (they switch sun/shade tag), the sun tag and the "Clouds by hour" layer. Value text: "11:00, Kristallhütte in the sun. Sunny 09 to 12".

### Default subject (D199: "a named thing")
The strip always shows ONE named thing, and the map rings its pin. When nothing is chosen: **the hut with the most sun hours tomorrow** (here Kristallhütte, 5 h). Why: a hut is a point, so sun or shade per hour is unambiguous (a piste spans sunny and shaded sides); huts in the sun are the concrete plan this map sells (USP 2, "huts in the sun"); the sunniest one is the best answer to "where do I sit in the sun". Changing it: tap another hut pin or a hut row (expanded). Open call: let a tapped piste be the subject (sun on most of its length; needs Muhammad's per-segment sun data).

## Kit tokens (`kit-map3d.css`, top)
`--kit-map3d-sun`, `-on-sun`, `-shade`, `-on-shade` (above), `--kit-map3d-ring` (white ring of content tags); map tint (D204): `--kit-map3d-sun-opacity` .26 + `--kit-map3d-sun-blend` overlay, `--kit-map3d-sun-wash` sun-100, `--kit-map3d-sun-wash-opacity` .25 + `--kit-map3d-sun-wash-blend` screen, `--kit-map3d-shade-opacity` .08 + `--kit-map3d-shade-blend` multiply (the terminator token and line are gone); cloud .3, overcast .45, closed mute .5, done .38. Flagged: overlay colours, blends and opacities the roles do not cover.

## States (`review/sun3d-states.html`, 13 cells)
| Cell | View | Sheet |
| --- | --- | --- |
| Sheet expanded | as healthy | + hut rows (radio): selected row = the strip's subject (`secondary-container`), its pin ringed. Top 468 |
| Forecast saved, offline | as healthy | Freshness `--fallback` "Offline · saved forecast from 06:30": the reason, then what it is and when it was saved, so it never reads as the chosen hour. Too long to share the key's line: the key row wraps (`.kit-map3d-keyrow--wrap`), the sheet is 24 taller (top 552) |
| No sun tomorrow | overcast veil + cloud shadows, no hut pins; the closed lift stays | no-sun spot (D183), no strip. Top 564 |
| Broken | empty state "3D map not loading", Try again; no chrome | "Huts in the sun tomorrow" + rows (information). Top 546 |
| Day scores mode | no tint, 2 score pins, the closed lift and its tag | best pistes viewport, rows "9.2 Great". Top 482 |
| Day scores, scrolled | as above | list scrolled inside: fades and cut rows at both ends, scrollbar. Same height |
| Piste selected | piste drawn in its colour with a white casing; its pin selected; the closed lift stays | `map3d-sheets.md`. Top 446 |
| What's on the map | under the scrim; the control pressed | modal chips, 260 high |
| Lift selected / closed / status outdated / no live status | the Sun and shade tint stays (the pill says Sun); the lift drawn (casing + `secondary`, dashed when closed); the closed lift's tag stays (selected when it is the selection); no hut pins; no closed line when the status is unknown | lift sheet: status next to the name, no source line while healthy (D205). Top 492 in all four |
| Riding along | camera on the cable, cabin disc; no chrome | ride panel |
| Could change (no frame) | as healthy | the strip label adds "· could change" and the uncertain cells get a hatched edge; never a chip (D197) |
| Today (no frame) | read-only, the strip ends at the current hour | context "Sun and shade today" |

## Data
Example data, not from a source: hut sun hours (Kristallhütte 09 to 12, Wedelhütte 09 to 11), piste scores (= Pistes list), lift hours. Coordinates in `style` and SVG paths are projected from the 3D scene (data).

## Compose and iOS
Compose: Muhammad's `AndroidView`; pins as view annotations (`Surface(shape = CircleShape, color = sun/shade, border = 2.dp white)`); chrome as `Surface(CircleShape)` controls; `BottomSheetScaffold(sheetPeekHeight = 136.dp)`, expanded 244; the strip as a custom `Slider` track (`SliderDefaults.Track` replaced by a `Row` of 9 cells, thumb = a ring). iOS: same structure, `.sheet` with `.presentationDetents([.height(136), .height(244)])`; the strip as a custom `Slider` style; no rethink needed.

## Changelog
- Round 5 (30 Oct, Erfan's review of round 4, D204, D205): the map tint is a soft sun glow on the sunny slopes (key yellow overlay .6 + hard-light .3) and a light cooling in the shade (key navy multiply .08 after the QA recheck), feathered 14 dp edge, no edge line; key, strip and pins unchanged. Lift and piste sheets: no source lines while healthy, status next to the name, close alone (`map3d-sheets.md`).
- QA fix round (30 Oct): the key swatches carry the DS sun and shade icons; the closed lift is map content in both modes, its tag "Wimbachexpress / Closed today" is a 48 dp button to the lift sheet, one place clear of every pin; the piste sheet's best window says "Best skiing 09 to 14" with the day-score icon; no "TouriSpo" on screen ("Ski area directory"); "Offline · saved forecast from 06:30"; tint lighter (no wash, shade 40 %) + the note on the ridge edge; sun pins get an ink hairline; hut rows use the sun tag (sun-300); list "9.2 Great"; lift selections keep the tint; new cell "Lift status outdated"; sharper ride crop (`assets/map3d-standin-ride-sharp.jpg`).
- Round 4 (30 Oct, Erfan's review, D198 to D201): hut pins = DS sun / shade icon on a sun-yellow / shade-navy tag (D198); content tags wear their answer, dark pins retired; round 2 key colours back and the map tint matched to them (D199); the time control redesigned as a named sun strip by hour with a lens thumb, collapsed sheet = key line + one row and the default detent (D199, D201.1); Day scores list scrolls in a fixed viewport + scrolled state (D201.2); lift and piste sheets: status top right, source and age in the subtitle, no facts, no source row (D201.3, D201.4); "Stand-in render" removed from the frames (D200); "What's on the map" as filter chips; piste path fitted to the render; cached time 06:30; ride ends "Valley station / Top station".
- Round 3 QA fixes (30 Oct): one difficulty system (kit-piste-mark), "What's on the map" icon (layers + check), every score pin named, hut rows not tappable, states cached forecast and no live lift status.

## Open calls for Erfan
1. Default detent: the main frame opens **collapsed** (map first); the hut list is one drag up. Say if the 3D map should open expanded.
2. Default subject: the sunniest hut, ringed on the map. Alternative: the top pick piste of the day (ties the two modes, but a piste is rarely all sun or all shade).
3. The DS `shade` icon at 18 dp on the navy tag can read like a warning triangle; the navy tag and the "Shade" key carry it. If it still trips people, the icon needs a redraw (DS change), not a different pin.
4. The closed tag names the lift over "Closed today" (fix round, QA: the bare "Closed today" did not say what is closed). A one-line "Wimbachexpress · closed today" is about 240 dp wide and would collide with the pins or the tool column, so the name stacks over the status like the score pins.
5. Piste colours under the tint: for Muhammad, the sun glow and the shade light only the terrain, UNDER the piste and lift lines, so red stays red and blue stays blue in the sun. The stand-in has the lines baked into the image, so the glow tints them (a red piste reads orange near the top): stand-in only.
6. Tint strength (round 5, D204): soft glow and light cooling as above. On this blue-grey stand-in any partial yellow drifts toward khaki; the build's own terrain lighting (or the "Winter look" snow) will carry the glow more cleanly. Say if the sunny side should be warmer or the shade a touch darker; both are one token each.
7. Score copy on this map is "9.2 Great" in the pins and the list (QA, fix round); copy system C (`day-score.md`) and the Pistes tab still write rows "Great 9.2". One order should win everywhere.

8. D205 removes source lines from the lift and piste sheets. The Sun and shade key line and the "Best pistes tomorrow" head still show "Forecast · 17:00" (not in the round 5 scope). D205's wording ("on the 3D map sheets") could cover them too; removing them saves no height there. Say if they go as well.
## Changed 4 Nov 2026 (D251)
Day scores mode: head "Conditions tomorrow", score pins without the difficulty mark, piste sheet "9.2 Great conditions tomorrow" (details in `map3d-sheets.md`). Sun and shade mode unchanged.

Changed 8 Nov 2026 (Fix 2 #1, QA B-M2): the example Saturday is r6's snow day (sun 07 to 12, snow from 13): Kristallhütte "Sunny 09 to 12" (still the hut with the most sun, the default subject, in the sun at 11:00), Wedelhütte "Sunny 09 to 11" (in the shade at 11:00, as the map's tint shows); the piste sheet's strip on the Kristallabfahrt: great 09 to 13, good 13 to 16, "Best skiing 09 to 13" (the area's window).
