# Season opening: opening list, opening date, open-now line, off-season sheet and Home

Proposed DS addition (5 Nov 2026, row 8; scope D274, main states approved D275; QA fix round 5 Nov) · CSS `kit.css` (ROW 8 block) · screens `offseason`, Home off-season review frame `review/row8-offseason-home.html` (full length `-full.html`) · states `review/row8-states.html?row=1` (Map) and `?row=2` (Home), renders `renders/row8-states-1@2x.png`, `row8-states-2@2x.png` · every part state `review/row8-kit.html` (renders/row8-kit@2x.png) · gallery `kit.html#row8` · generator `gen_row8.py` (`season_sheet`, `head_row`, `sheet_rows`, `oshome_v`, `season_card`, `opening_row_v`, `tiles_v`).
Why: before and after the season most of your areas have no lift day tomorrow, so there is nothing to score (no fake numbers, D137). The question becomes "when can I ski there, and what is open now". The open glaciers (Hintertux all year, Stubai and Kitzsteinhorn from October) keep their day score and stay the answer for tomorrow (D274); your areas show their first lift day instead of a pill. The map keeps its normal colour (a grey map reads broken).

EXAMPLE DATA in every frame (never said on screen): Kitzbühel opens Fri 20 Nov, Hochzillertal Fri 4 Dec, Spitzingsee Sat 12 Dec (not your area: in its marker's accessible name, not in the list); the brief is back Thu 19 Nov at 19:00 (the evening before the first of your areas opens); Hintertux 8.4 best 09 to 13, Stubai 6.1; spring frames Tue 4 May 2027 with Hintertux 6.4 and Stubai 4.8. The frames' example has two open areas within reach, Hintertux and Stubai; with real data Kitzsteinhorn (Kaprun, open from October, inside the reach of your stay) counts too, and the line then reads "Hintertux, Stubai and 1 more are open now." (§3). The source of opening dates is open (Falco: the resort websites as the live source, the ski area directory (TouriSpo) as fallback?); "Resort websites · 07:15" in the accessible names is an EXAMPLE source and age.

## 1. Opening list (`kit-opening-list`), map sheet
```html
<ul class="kit-opening-list" aria-label="When your areas open">
  <li class="kit-opening-list__row" aria-label="Kitzbühel: first lift day Friday 20 November">
    <span class="kit-opening-list__name">Kitzbühel</span>
    <span class="kit-opening-date">Opens <b>Fri 20 Nov</b></span>
  </li>
  …
</ul>
```
| Part | Spec | Token |
| --- | --- | --- |
| List | no list padding; margin top −8 (closer to its title), bottom 4 (a little apart from the open-now line, proximity) | |
| Row | min height 48 (`--alpy-size-touch-target`), name left, date right, gap 12 | |
| Divider | hairline between rows (never above the first, never below the last) | `--alpy-stroke-hairline`, `outline-variant` |
| Name | Title/Medium, one line, ellipsis | `alpy-title` (10.5:1 on white) |
| Date | `kit-opening-date` (below) | |
White rows on the white sheet, separated by the hairline only (D214, D219). **Not interactive**: the markers on the map and the sheet's one action are the targets (a row that looks like a list item but does nothing would be a dead tap). Your areas only (the hearts of onboarding and the Resort tab), soonest first; an area without a date (unknown or not loading) keeps its place in the order the user knows (as marked), after the dated ones.

## 2. Opening date (`kit-opening-date`), sheet rows and Home rows
| State | Content | Type |
| --- | --- | --- |
| Date known (main) | "Opens" + date: `Opens <b>Fri 20 Nov</b>` | "Opens" Body/Medium, the date Title/Small, both `on-surface` (key data, 7:1), tabular figures, one line |
| Date not out yet (after the season, unknown) | "No date yet" | Body/Medium `on-surface`, no bold |
| Dates not loading (broken) | "No date" | Body/Medium `on-surface`, no bold; never red (red stays on the line's icon, D239) |
Plain text, **never a pill**: it is not a score and must not look like one. Date format: short weekday, day, short month ("Fri 20 Nov"); the spoken label says it in full ("Friday 20 November"). More than six months ahead (spring, the next winter): no date at all unless the source has one ("No date yet"); never an estimate from last season.

## 3. Open-now line (`kit-open-now`)
`<p class="kit-open-now"><span class="alpy-icon alpy-icon--gondola"></span><span>Hintertux and Stubai glaciers are open now.</span></p>`
Library `gondola` icon 24 (`--alpy-size-icon`, the size of the sheet's other glyphs; at 20 it read as a bar over a circle) in `alpy-title` (the "lifts open" icon of the ski area page) + Body/Medium `on-surface`, gap 8. New information, so ink, not a grey supporting line (D256). Copy: the open areas by name, at most two ("Hintertux and Stubai glaciers are open now."; one: "Hintertux glacier is open now."; three or more: the two closest to your stay by distance, by name, then "and N more": "Hintertux, Stubai and 1 more are open now."). Within reach = the score map's reach around your stay (the same areas the Map tab scores). Shown only when something within reach is open; never "Nothing is open" (the empty sheet says it). Not interactive.

## 4. Off-season sheet (map, `offseason`)
The library standard Bottom sheet + `kit-map-sheet--compact`, low detent, white (D214). Order: header (context "Your areas" + title), opening list, open-now line, one Filled S action.

**Two sources, one header slot (QA Q2b).** The sheet stands on two sources: Alpy's forecast behind the glacier scores on the map and the opening dates in the list. The header row has ONE Freshness slot, on the right of the context. It shows **the less fresh of the two**, in that source's own words: broken wins over fallback or saved, fallback or saved over late (degraded). Both healthy: nothing drawn (D256); the forecast's age stays as screen-reader text in the slot (`kit-sr-only` "Forecast · 06:00", as the approved map sheet), the dates' source and age in the list's accessible name ("When your areas open, from the resort websites, checked 07:15", EXAMPLE source). When the dates win the slot, the healthy forecast keeps its screen-reader text next to the drawn line; the list name always names the dates' source. Both not fresh in the same way (offline): the older one ("Saved · 06:00", the 06:00 forecast; the dates were checked 07:15). Never two drawn lines in the header.
| State | Header | List | Open-now | Action |
| --- | --- | --- | --- | --- |
| **Main** (Wed 11 Nov) | "Your areas" / "Season starts soon"; slot: sr "Forecast · 06:00" | dates | yes | Filled S "Open Hintertux" (the top pick's page) |
| Nothing open within reach (IA version) | same; no forecast text (nothing is scored) | dates | none | none (nothing to open; every marker still opens its sheet). Every marker is the no-score marker, no top pick (no dark marker) |
| After the season (spring) | "Your areas" / "Season over" | "No date yet" | yes (glaciers) | "Open Hintertux" |
| Glacier forecast late | + library Freshness `--degraded` right: "Glacier forecast · Tue 17:00" (names what is late, so it never reads as your areas' forecast; the last run; runs 06:00 and 17:00) | dates | yes | yes |
| Dates from the directory (fallback) | + library Freshness `--fallback` right: "Ski area directory · 07:15" | dates | yes | yes |
| Dates not loading (broken) | + library Freshness `--broken` right: "Dates not loading"; title "Closed for the season" (lift status, another source, still backs it; "Season starts soon" would claim a timing the screen cannot back, QA M3) | "No date" | yes (lift status is another source) | yes |
| Offline | slot: library Freshness `--fallback` "Saved · 06:00" (the older saved source; one saved wording "Saved · <run>", row 6). No banner: the low detent and the map (≥ ~48 %) stay (QA M2) | saved dates | saved | stays live (the page has its own offline state) |
| A closed area tapped | see `score-missing.md` §4 (reason: closed for the season); the date's source as sr text in the header | | | "Open Kitzbühel" |
Markers: open glaciers keep their day score (number-only, the top pick dark with name and bars, D251); every area closed for the season is the no-score marker (`score-marker.md --none`, `score-missing.md` §5), your areas with their heart. Sun mode is unchanged: sun and shade on the open glaciers only.

**Hand-over to the ski area page (QA Q6; spec only, the page cells are drawn later with the page owner).** "Open Kitzbühel" on a closed area lands on `page`, which must say the same thing in the same unit and words: its tomorrow card shows `kit-score-missing` (score-missing.md §1) with the calendar glyph, title "Opens Fri 20 Nov", body "Closed for the season until then." (no pill, no hour strip); "Today on the mountain" says "Closed for the season" (no lift or piste counts); the "Follow the sun" entry is hidden while the area is closed (no sunny slopes to follow). Weather, Live cams and the in-area bar stay. "Open Hintertux" lands on the normal page (Hintertux is open).

## 5. Off-season Home (start tab)
Lean as hometom and homeoff (D251, D270). Order: place button, Today | Tomorrow (Tomorrow selected: off-season nothing is happening today at your areas, to confirm), top pick card (the open glacier), season card (only while the brief is on), "Your areas" with opening dates, map tiles.
**Season card** = the rest-day card (`rest-day.md`) without its link: `alpy-card` + `kit-card--page` + `kit-status-card`, no status disc (nothing is wrong), title Title/Large `alpy-title`, one body line Body/Medium with the date bold (Title/Small, `kit-rest__when`), library spot `spot-evening-brief-sunset` 64. Not interactive. Shown only while the brief is on (it says the brief pauses); the body always scopes the title to your areas, because the card sits right under an open glacier's pick (QA Q3).
**Your areas rows** = the library one-line interactive List item with `kit-area-row` (bold name, D251), `kit-opening-date` in the row pill's place, chevron; the row opens that ski area page. States: library list item hover 8 %, pressed 10 %, focus ring.
**Sources on Home:** each source keeps its own place, so the one-slot rule of §4 is not needed here: the pick card's row carries the forecast (approved homeoff patterns: late, saved, could change), the "Your areas" section head carries the dates (healthy: sr text "Resort websites · 07:15", EXAMPLE; not fresh: the library line, drawn, right of the heading).
| State | Top pick card | Season card | "Your areas" head | Rows |
| --- | --- | --- | --- | --- |
| **Main** (brief on) | Hintertux 8.4, "Open Hintertux ›" | "Season starts soon" / "No brief until your areas open. It's back **Thu 19 Nov** at 19:00." | sr only | "Opens Fri 20 Nov", "Opens Fri 4 Dec" |
| Nothing open within reach | none (the season card leads) | as main | sr only | as main; the map tile snapshot shows only no-score markers (your areas with their heart) |
| Brief not on (as homeoff, D242) | as main; the place button empty "Set your stay" | **none**: there is no brief to pause, and the dates are the rows under it (QA Q4). No "Get your ski brief" card off-season: it would sell a 19:00 brief that cannot come yet; turning the brief on stays on the ski area page (D38) | sr only | as main |
| After the season (Tue 4 May) | Hintertux 6.4 (open all year) | "Season over" / "Your areas are closed until next winter. No brief until then." | sr only | "No date yet" |
| Dates from the directory | as main | as main | `--fallback` "Ski area directory · 07:15" | dates |
| Dates not loading | as main | "Your areas are closed" / "No brief until they open." (no date, no claim on timing) | `--broken` "Dates not loading" | "No date" |
| Offline | `--fallback` "Saved · 06:00" (the approved homeoff offline card) | as main (saved dates) | `--fallback` "Saved · 07:15" | saved dates; above the pick the library offline banner "You're offline. This is what was saved this morning." (the approved homebefore wording: two saved sources); the map tiles "Opens when online" |
The 19:00 brief and the 06:30 update stay silent while all your areas are closed (no pointless pushes, D106, D274); the change alert has nothing to compare. The card says it once; the brief is back the evening before the first of your areas opens.

## Copy rules
- Answer first: the title says the season ("Season starts soon", "Season over"), the rows say when.
- Never invent a date: no date from the source = "No date yet" (after the season) or "No date" (not loading). No "around", no last season's date.
- No push promise in a card when the brief is off; never "we'll tell you when".
- Real names, your areas in Home's wording ("Your areas"); "glacier" only for glacier areas.
- Dates as "Fri 20 Nov" on screen, in full in the spoken label.

## Accessibility
- Opening list: `aria-label` = "When your areas open" + the dates' source and age ("…, from the resort websites, checked 07:15" / "…, from the ski area directory, 07:15" / "…: the dates are not loading" / "…, saved this morning, checked 07:15"); the header slot's sr text carries the forecast's age (§4); each row one label: "Kitzbühel: first lift day Friday 20 November" / "…closed until next winter, the opening date is not out yet" / "…the opening date is not loading".
- Home rows: one link label: "Kitzbühel, your area: closed for the season, first lift day Friday 20 November. Shows the ski area". The "Your areas" head: the dates' source as sr text (§5).
- Markers: names as on screen ("Hintertux", "Stubai"; never "Hintertux glacier" or "Stubaier Gletscher"); a closed area's marker says its first lift day when known ("Spitzingsee: closed for the season, first lift day Saturday 12 December, no day score"). The approved `map` and `area` still say "Stubaier Gletscher": align at the finish step.
- Season card and the closed sheet's title: the date spoken in full. HTML: the visible line is `aria-hidden` and a `kit-sr-only` span carries the full sentence (`aria-label` is ignored on a paragraph, QA M6); Compose: `contentDescription` on the `Text`.
- Contrast: names 10.5:1, dates and lines `on-surface` on white (above 7:1). Targets: sheet rows are not targets; Home rows 56 high, full width.
- Status never by colour alone: "Opens" and "No date" are words; the markers carry the remove glyph.

## Compose / iOS
Compose: the sheet `Column` with a `LazyColumn`-free `Column` of `Row`s (`HorizontalDivider` between), `Text` styles Title/Medium and Body/Medium + `SpanStyle(fontWeight)` for the date; `Modifier.semantics(mergeDescendants = true) { contentDescription = … }` per row. Home rows: `ListItem` with `trailingContent`. iOS: the same in a `.sheet` with `presentationDetents`; rows as `HStack` with `Divider()`, `accessibilityElement(children: .combine)`.

## Open calls (to confirm)
- Source of opening dates and how far ahead resorts publish them (Falco; TouriSpo base data?).
- Tomorrow selected at midday off-season (D275); glacier pick first on Home (D275).
- "No brief until your areas open" without naming the 06:30 update and the change alert (D275); whether the brief should start for an open glacier while your areas are closed (now: silent).
- Home shows the season card only while the brief is on (QA Q4); offline on Home uses the homebefore banner wording, not the map sheet's slot (Home has room, the map must stay ≥ 48 %).
- Nothing open within reach: is the sheet useful without an action, or should it offer "Show open ski areas" (zoom out)? (not built: no source for "open anywhere" beyond the 61 areas).

## Changed 8 Nov 2026 (D337 mix, part 3): the character asleep in the season card
On Home, while "Season starts soon" (or "Season over") is a card under the glacier pick and the opening dates are fresh, the quiet evening spot gives way to the player's character asleep in the evening nightcap, inside the card in the spot's place, rising from the card's foot (`kit-status-card__art kv-asleep`, `visual-peek.md` 4c, 14c). The spot stays when the card leads Home (the answer; OPEN_CALLS 77), with dates from the directory, dates not loading and offline. The text column is 24 dp narrower; both lines still fit.

## Changed 12 Nov (D380 (4)): a sign instead of the dash on the no-score map marker
The bare `remove` dash "looks like a bug". Option A (built): a library icon at 20 dp in the number's place, in the marker's ink (`on-surface-variant` on the white body; `on-surface` on the selected dark card; both well over 3:1): `calendar-today` = closed for the season (it opens on a date, which the sheet names), `schedule` = no day score yet (no report, or the forecast is not in). Shape, pointer, the name label and the your-area heart stay; the accessible names already say it in words. Applied to every map marker and map tile picture with `kit-score-marker--none` (offseason, noscore, rows 4, 5, 6, 8 states and kits, kit.html; class `kv-marker-sign`, kit-visual 25b) by `d368_f.py` (step markers); the kind comes from the marker's (or its tile's) name: "closed" = off season. Not touched: Day score pills with a dash (kit.html "No forecast for tomorrow yet"): not map markers. Option B (board only, `review/d380-marker-b-*.html`): a word in the marker ("From 20 Nov", "Closed", "No score"); wider, a marker near the edge clips.
