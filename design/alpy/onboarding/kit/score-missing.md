# Score missing: the no-number unit, the Home row state, the no-score marker in use

Proposed DS addition (5 Nov 2026, row 8; scope D274, main state approved D275; QA fix round 5 Nov) · CSS `kit.css` (ROW 8 block: `kit-score-missing`, `kit-score-missing--row`, `button.kit-score-marker--none`) · screen `noscore` · states `review/row8-states.html?row=3` (renders/row8-states-3@2x.png), closed-area sheet `?row=1` cell 4 · every part state `review/row8-kit.html` (renders/row8-kit@2x.png) · gallery `kit.html#row8` · generator `gen_row8.py` (`NS_SHEET`, `forecast_sheet`, `closed_sheet`, `ALL_MISSING_SHEET`, `hometom_missing`, `none_marker`, `marker_states_cell`).
Why: a day score needs today's snow report (snow depth, conditions) and tomorrow's forecast (weather, snowfall). When one input is missing for an area, Alpy shows **no number at all**: no "last day score", because an old score for tomorrow is still a score (D274); no hour bar (D137). Instead it says, in plain words, that it can't judge tomorrow yet and what is missing, and the ski area page stays one tap away (weather, cams and lifts still work).
Not the parked D251 parts (D254): never `kit-day-score--none`, `kit-day-score--loading`, skeletons or `kit-map-sheet__empty`.

## 1. Anatomy (`kit-score-missing`), in place of the pill and the hour strip
```html
<div class="kit-score-missing" role="status">
  <span class="kit-score-missing__mark" aria-hidden="true"><span class="alpy-icon alpy-icon--snow-depth"></span></span>
  <div class="kit-score-missing__text">
    <p class="kit-score-missing__title">Can't judge tomorrow yet</p>
    <p class="kit-score-missing__body">Kitzbühel hasn't reported snow depth and conditions today.</p>
  </div>
</div>
```
| Part | Size | Token |
| --- | --- | --- |
| Unit | row, align top, gap 12 | |
| Mark | 32 dp disc (`--alpy-space-32`), corner full; glyph 20 (`--alpy-size-icon-sm`) = what is missing. The same size as the why disc (`why-rows.md`, D261), so the app keeps ONE neutral disc next to the 24 dp status disc (D229) (QA V1) | `secondary-container` / `on-secondary-container` (neutral: nothing is broken in Alpy, a source is late) |
| Text | column, gap 2 | |
| Title | Title/Medium, the answer | `on-surface` |
| Body | Body/Medium, one sentence, the reason | `on-surface` (new information, not a grey supporting line, D256) |
Sits where the Day score pill and the hour strip sit in the map sheet (`area`): header (context + name) above, the one Filled S action below with 16 above and below (M3, D166). Not interactive.

## 2. Reasons and their copy
| Reason | Mark glyph | Title | Body | Action |
| --- | --- | --- | --- | --- |
| **Snow report missing** (main, `noscore`) | `snow-depth` | Can't judge tomorrow yet | Kitzbühel hasn't reported snow depth and conditions today. | Filled S "Open Kitzbühel" → page |
| Forecast missing (this area) | `cloud` | Can't judge tomorrow yet | Kitzbühel's forecast hasn't come in. | "Open Kitzbühel" |
| Closed for the season | `calendar-today` | Opens Fri 20 Nov (the date is the answer; spoken in full through a `kit-sr-only` span, QA M6) | Closed for the season until then. | "Open Kitzbühel"; no `role="status"` (static, nothing changes soon); the date's source as sr text in the header (D256) |
| Closed, date not out yet (spring) | `calendar-today` | Closed until next winter | No opening date yet. | "Open Kitzbühel" |
| No day scores at all (forecast broken) | `cloud-off` | Can't judge tomorrow right now | We'll try again in 10 min. | none; the header row carries the library Freshness `--broken` "Forecast not loading" and the context "All ski areas · tomorrow"; the title is the sheet's heading (`h2`) |
Rules: title = the answer for tomorrow, never "No score" ("score" alone is not understood, D221); body = one sentence: who, what is missing, plain words; no source labels, no Freshness line for a single area (the words say what is missing, D256); "yet" only once per unit; red never on the title or body (D239: the broken line's icon carries it). One area per sheet (D264). The spring row (closed, no date) is specified, not drawn as its own cell.

## 3. Home row state (`kit-score-missing--row`)
In a list of areas ("Tomorrow in your areas", hometom; homeoff the same), an area without a score keeps its row at the end (missing last, D186) and its pill gives way to words in the same trailing place: `<span class="kit-score-missing kit-score-missing--row">Can't judge yet</span>`. Body/Medium `on-surface`, one line, the same shape as `kit-opening-date` (no disc, no number, no bar). The row stays a link to the ski area page (library list item states: hover 8 %, pressed 10 %, focus ring). The Home map tile snapshot shows that area on the no-score marker, with the your-area heart when it is one of your areas (as the Map tab and the healthy tile, QA M1).
**One pattern, Erfan's call (QA Q5, finish step).** The approved rows 4 and 6 (`hometom` and `homeoff` "area without a score") draw the same state as a two-line row: the supporting line "No forecast for tomorrow yet" under the name, no trailing value. Row 8 puts "Can't judge yet" in the trailing place instead (lean per D256, the same trailing shape as `kit-opening-date`, the same words as the sheet). Until Erfan picks one, the developer gets two patterns for one state; whichever he picks, the other row's cells are re-rendered at the finish step (row 8 keeps its pattern until then; the approved rows are not touched).
Copy: "Can't judge yet" (tomorrow is in the section title). Accessible name: "Kitzbühel, your area: can't judge tomorrow yet, its snow report is missing. Opens the ski area".

## 4. In the map sheet
| State | Header | Unit | Action |
| --- | --- | --- | --- |
| One area, report missing (main) | "Your area · tomorrow" / name | snow report reason | Open <area> |
| One area, forecast missing | same | forecast reason | Open <area> |
| A closed area tapped (off-season) | "Your area" / name (no "tomorrow": nothing to judge) | closed reason, the date as title | Open <area> |
| All areas, forecast broken | "All ski areas · tomorrow" + broken Freshness | broken reason, title as `h2` | none |
Not your area: context "Tomorrow" (as `area`).

**Hand-over to the ski area page (QA Q6; spec only, the page cells are drawn later with the page owner).** "Open Kitzbühel" lands on `page`, which must say the same thing in the same unit and words, so one tap never changes the wording:
- Score missing (report or forecast): the page's tomorrow card shows this unit in place of its pill and hour strip: the same glyph, "Can't judge tomorrow yet" and the same reason sentence. Not the page's earlier drawn state "No day score yet" on the parked `kit-day-score--none` pill (D254; "score" alone is not understood, D221): that cell is replaced.
- Closed for the season: the same unit with the calendar glyph, "Opens Fri 20 Nov" / "Closed for the season until then."; "Today on the mountain" says "Closed for the season" (no lift or piste counts); "Follow the sun" hidden while closed (season-opening.md §4).
- Weather, Live cams, Lifts, Pistes and the in-area bar stay as they are (they do not depend on the score).

## 5. The no-score marker in use (`kit-score-marker--none`, D137; spec in `score-marker.md`)
As a map button (`offseason`, `noscore`): `button.kit-score-marker--none` gets the 48 × 48 target of the number marker (min height and width 48, content at the bottom so the body stays on its anchor). White body, padding 6 8, the library `remove` glyph 20 `on-surface-variant`, the your-area heart after it. Heart size: 16, as on the number markers, on the map buttons (`offseason`, `noscore`: the ROW 8 rule `button.kit-score-marker--none .kit-score-marker__value > .kit-score-marker__fav`). Tile pictures (Home map tiles) still render 20, because the base rule `.kit-score-marker--none .kit-score-marker__value > .alpy-icon` (20) outranks the heart there; one size for all is a one-line change at the finish step, waiting for Erfan's word (it re-renders approved row 4 and row 6 tile cells).
| State | Look |
| --- | --- |
| Enabled | white body, Elevation/2 |
| Hovered | 8 % state layer |
| Pressed | 10 % state layer |
| Focused | 3 dp focus ring, 2 dp outside the body |
| Selected | the dark card (`kit-score-marker--none.is-selected`: the dash and the heart on the night surface, the name under it prominent, D300, D311; Fix 2, 8 Nov: was a 2 dp `secondary` ring), above the others; opens the sheet (§4) |
| Disabled | not used: a closed or missing area is still tappable (it opens its sheet) |
All markers missing (forecast broken): every marker is the no-score marker and there is no top pick (no dark marker); labels that a marker covers hide as usual (number-marker collision box).
Accessible name: area, "your area" if hearted, the reason, "no day score": "Kitzbühel, your area: no day score for tomorrow, its snow report is missing" / "…closed for the season, first lift day Friday 20 November, no day score" / "…no day score, the forecast is not loading".

## Data states
The unit IS the missing-data state of the day score. Healthy areas keep the pill and the strip. Offline: a saved score shows as saved (the screen's offline banner); a score that was missing when saved stays missing with the same words. Could change does not apply (no number to be uncertain about).

## Accessibility
- `role="status"` on the unit when it replaces a score that may still come (report, forecast, broken): announced politely; the closed reason is static.
- Mark `aria-hidden` (the words carry it); status never by colour or glyph alone.
- Contrast: title and body `on-surface` on white, well above 7:1; the mark glyph on its disc above 3:1 (non-text).
- Targets: markers 48 × 48; Home rows 56 high; the Filled S action 40 visible, 48 target.

## Compose / iOS
Compose: `Row(verticalAlignment = Top) { Box(Modifier.size(32.dp).clip(CircleShape).background(secondaryContainer)) { Icon(…, Modifier.size(20.dp)) }; Column(verticalArrangement = spacedBy(2.dp)) { Text(titleMedium); Text(bodyMedium) } }` with `Modifier.semantics { liveRegion = LiveRegionMode.Polite }`. Row state: `ListItem(trailingContent = { Text("Can't judge yet", style = bodyMedium) })`. iOS: `HStack(alignment: .top)` with a `Circle()` behind an `Image`, `.accessibilityAddTraits(.updatesFrequently)` where it may change.

## Open calls (to confirm)
- "Can't judge tomorrow yet" (alternative "No verdict on tomorrow yet", D275); "Can't judge yet" in rows.
- Score inputs named in the copy (snow depth and conditions from the report, weather and snowfall from the forecast): to check with Falco and Falco once the formula is fixed.
- One pattern for "area without a score" in Home lists (§3): rows 4 and 6 use a second line, row 8 the trailing words. Erfan's call at the finish step (QA Q5).
- Heart size on no-score markers: 16 like the number markers, or keep 20 (§5).
- The page's off-season and missing-score cells (§4 hand-over): drawn with the page owner.
- `map-sheet.md` "Broken: remove + No forecast for tomorrow yet" and its parked D251 rows: replaced by §4 at the finish step.

## Changed 12 Nov (D380 (4)): a sign instead of the dash on the no-score map marker
The bare `remove` dash "looks like a bug". Option A (built): a library icon at 20 dp in the number's place, in the marker's ink (`on-surface-variant` on the white body; `on-surface` on the selected dark card; both well over 3:1): `calendar-today` = closed for the season (it opens on a date, which the sheet names), `schedule` = no day score yet (no report, or the forecast is not in). Shape, pointer, the name label and the your-area heart stay; the accessible names already say it in words. Applied to every map marker and map tile picture with `kit-score-marker--none` (offseason, noscore, rows 4, 5, 6, 8 states and kits, kit.html; class `kv-marker-sign`, kit-visual 25b) by `d368_f.py` (step markers); the kind comes from the marker's (or its tile's) name: "closed" = off season. Not touched: Day score pills with a dash (kit.html "No forecast for tomorrow yet"): not map markers. Option B (board only, `review/d380-marker-b-*.html`): a word in the marker ("From 20 Nov", "Closed", "No score"); wider, a marker near the edge clips.
