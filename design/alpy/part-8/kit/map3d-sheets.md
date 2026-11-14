# 3D map sheets: sun and shade detents, best pistes, lift and piste sheets, ride panel, "What's on the map"

Proposed DS addition (29 Oct 2026, round 3; round 4 on 30 Oct after D199 to D201; QA fix round the same day; round 5 the same day after D205) · CSS `kit-map3d.css` (SHEETS) · states `review/sun3d-states.html`.
Goal (D201): every sheet as small as possible, so the map stays usable. Heights below are measured on the frames (360 × 800; the sheet bottom sits on the in-area bar at 712).

## Sun and shade sheet: two detents (D190, D201.1)
| Detent | Top · height | Content | Map visible |
| --- | --- | --- | --- |
| **Collapsed (default, `screens/sun3d.html`)** | 576 · 136 | handle; key Sun \| Shade (24 × 20 swatches with the DS `sun` / `shade` icon 16 in the swatch ink: they explain the pins) + Freshness "Forecast · 17:00" (one line); the time row: hour + sun tag \| named strip \| Play (`sun-map.md`) | 88 to 576 (78 %) |
| Expanded (`.kit-map3d-sheet` without `--collapsed`) | 468 · 244 | + huts (one-line rows, 48) | 88 to 468 |
Content gap 8, padding 0 16 16. Handle: the library handle as a `button` (`.kit-map3d-sheet__handle`, 48 target, `aria-expanded`, "Expand / Collapse sun and shade panel"), tap toggles, drag snaps; TalkBack custom actions. The time row keeps its place in both detents (persistent control); expanding only adds the huts below it.

### Huts (expanded)
`role="radiogroup"` "Show the sun hours of". Each row: library List item one-line interactive (48): `hut` icon, name, `kit-sun-tag --sun` "Sunny 09 to 12" (24 high; sun-300 like the key and pins, not the pale library Info chip, D199). **Selected** (kit modifier, proposed for the library List item): `secondary-container` fill, `on-secondary-container` ink = the strip's subject = the ringed pin. Tap = choose (the camera flies to the hut). In the Broken state the rows are information only (`--info`, no selection).

## Best pistes (Day scores mode, D201.2)
| Row | Content | Token |
| --- | --- | --- |
| Head | "Best pistes tomorrow" (Label/Small Prominent) + Freshness "Forecast · 17:00" (no wrap) | `on-surface-variant` |
| Legend `.kit-map3d-diff-legend` | once, for beginners (D191): `kit-piste-mark` 18 + "Easy", "Intermediate", "Difficult", Label/Medium, 16 apart | `alpy-piste-*`, `alpy-on-surface-secondary` |
| Viewport `.kit-map3d-best` | **fixed height: 2 rows + 32** (128): the third row shows its name and is cut below, a 16 dp fade softens the cut. The list (all pistes of the area, best first) scrolls inside; the sheet never grows (top 482, 230 high) | fade to `surface-container-lowest` |
| Rows | library List item one-line interactive (48): `kit-piste-mark` (accessible name "Red, intermediate"), name, `kit-day-score` s row "9.2 Great" (value first, as on the pins; fix round); tap = piste selected | |
**Scrolled** (`.is-scrolled`): a top fade as well, cut rows at both ends, and the scrollbar (`.kit-map3d-best__bar`, 4 wide, `outline`, position from the scroll, shown while scrolling, fades after 1 s like Android's). Offset `--scroll` is data.

## Selection sheet head (`.kit-map3d-head`, lift and piste, D201.3, D201.4, round 5: D205)
**Rule exception (D205, Erfan's call, 30 Oct):** on the lift and piste sheets of the 3D map, a **healthy** value shows **no source and no age** ("Resort website · 16:40", "Forecast · 17:00" removed: noise there). The source and age come back only when they change what the value means: **outdated** (caution line, `--degraded`) or **fallback** (source line, `--fallback`). Everywhere else in the app the freshness rule stands (every live value shows its age and source, except the evening brief, D11).
| Line | Content | Token |
| --- | --- | --- |
| 1 | `.kit-map3d-head__title`: the name (Title/Medium) and **today's status right after it**, 8 apart (`kit-lift-status`: `check_circle` "Open today", `do_not_disturb_on` "Closed today" in the same place, `--stale` the word "Open" only (grey, never "Open today"; accessible name "Open as of 09:10, not updated since"), or `--unknown` `help` "No live status"). The group wraps: a long name pushes the status under it, never into the close. **Close** Icon button alone at the top right (40, 48 target, −8 margins so the line stays 24 high); the free space sits between the status and the close | `alpy-title`; `alpy-success` / `alpy-error-text` / `alpy-on-surface-secondary` |
| 2 | lift type ("Gondola") or difficulty (`kit-piste-mark` + "Intermediate"). **Outdated:** · Freshness `--degraded` `warning` "Resort website · 09:10" (the age is said here once, in caution). **Fallback:** · Freshness `--fallback` `info` "Ski area directory" (TouriSpo base data in skiers' words, never "TouriSpo" on screen). Healthy: nothing else | Body/Medium `alpy-on-surface-secondary` |
Head 46 high in every state (round 4: 62 for the outdated status, which stacked "Open / as of 09:10" top right). One detent; handle (drag down), close, the map or Back close it.

## Lift sheet (D195, D201.3)
| Part | Content |
| --- | --- |
| Head | as above: "Kristallbahn" "Open today" ........ close / "Gondola" |
| Hours `.kit-lift-hours` (the hero) | label Label/Small Prominent "Tomorrow" ("Today" when the pill says Today) over "08:30 to 16:00" Data/Medium tabular `alpy-title` |
| Action | Filled M (56) "Ride along in 3D" |
Nothing else: no length, vertical, top station, capacity or TouriSpo fact line (D201.3), no source line while healthy (D205). Top 492, 220 high, in all four states.
**Closed today:** "Closed today" right after the name (where "Open today" sits); hours stay the hero with the label "Tomorrow, if it reopens"; Ride along **Outlined** M (56): a 3D preview, not the main action. The map draws the lift dashed with a white casing and its stations.
**No live status (TouriSpo fallback):** status `--unknown` "No live status" after the name; line 2 "Gondola · Ski area directory" (the source stays in a fallback; skiers' words, "TouriSpo" only in the accessible description and this spec); label "Tomorrow, usual hours"; the map draws no closed lines anywhere (status unknown). **Status outdated** (frame `lift-stale`): `kit-lift-status--stale` "Open" (grey, one line) after the name, accessible name "Open as of 09:10, not updated since"; line 2 "Gondola · Resort website · 09:10" in caution (`--degraded`, `warning`): the age matters here, so it stays, said once; label "Tomorrow"; same height as healthy (round 4: 16 taller). The map tag of the closed lift keeps "Closed as of 09:10" (no caution line beside it).
The map under a lift sheet keeps the Sun and shade tint (the selection lives inside the mode; the pill still says Sun).

## Piste sheet (D201.4)
| Part | Content |
| --- | --- |
| Head | "Kristallabfahrt" "Open today" ........ close / red square "Intermediate" (no source line while healthy, D205) |
| Score row `.kit-map3d-score-row` | `kit-day-score` pill great "9.2 Great on this piste", alone (round 4 had "Forecast · 17:00" beside it, removed in D205). An outdated or cached forecast brings its caution line back here (D205) |
| Hours | `kit-hour-strip` (`hour-bars.md`): "Best skiing 09 to 13" with the day-score icon (`kit-icon--day-score`), not the sun icon: it is the best skiing window, not the sunniest (fix round), legend Great / Good / Poor, bars 07 to 18, "Lifts 08:30 to 16:00" |
Top 446, 266 high (the tallest sheet: the hour bars are the piste's answer). Open call: the difficulty as the mark before the name (as on the pins and the Pistes list) would drop line 2 and save 22 dp; not done, the word helps beginners (D191).

## Ride panel (`.kit-ride-panel`)
Map image: `assets/map3d-standin-ride-sharp.jpg` (fix round: a near 1:1 crop of `01.jpg`, the old upscaled crop looked like a loading failure). Floats 16 above the in-area bar, white, corner large, Elevation/3. Icon disc 40 (`secondary-container`), "Kristallbahn" Title/Medium, Outlined M (56) "Stop"; linear Progress with "Valley station" / "Top station" (round 4: no altitudes, they read like distances). Stop, a tap on the map or system back end the ride. Reduced motion: jump to the top station.

## "What's on the map" sheet (`.alpy-bottom-sheet--modal.kit-layers-sheet`, D190, D194, round 4: chips)
Modal over `.kit-map3d-scrim`. Title "What's on the map" (the control's accessible name). Map content only, never the Alpy modes. Six library **Filter chips** with a leading icon (Off) or the check (On), wrapping, 8 apart: the name says what appears.
| Chip | Icon | Default |
| --- | --- | --- |
| Pistes | `piste` | on |
| Lifts and stations | `gondola` | on |
| Mountain peaks | `summit` | on |
| Clouds by hour | `cloud` | on (moves with the time strip) |
| Webcams | `videocam` | off (they show today; this map is tomorrow) |
| Winter look | `fresh-snow` | off (cosmetic; "Snowy terrain" read like snow data) |
Attribution Body/Small: "Pistes and lifts © OpenStreetMap · imagery Esri · terrain AWS Terrain Tiles". 260 high instead of the six switch rows (about half). Dismiss: drag down, scrim, back.
Compose: `ModalBottomSheet { FlowRow { FilterChip(leadingIcon) } }`. iOS: `.sheet` with toggle chips in a flow layout.

## Changed 4 Nov 2026 (D251): piste scores read as conditions
- Day scores sheet head "Best pistes tomorrow" → **"Conditions tomorrow"** (same as the Pistes list).
- Piste sheet score pill "9.2 Great on this piste" → **"9.2 Great conditions tomorrow"**; difficulty stays under the name, apart from the score.
- Score pins on the map: the difficulty mark is **removed** from the pin's name line (the piste line on the map already carries the colour), so the pin is name + "9.2 Great" and never reads as part of the piste's difficulty. Accessible names say "great conditions tomorrow".
