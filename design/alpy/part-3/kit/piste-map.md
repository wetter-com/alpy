# Piste list: piste day scores, best first (Pistes tab)

Proposed DS addition (29 Oct 2026, row 2; rebuilt as a list after D187; round 3 after D191, D192; the file name is kept for links) · CSS `kit.css` (ROW 2: Piste list parts, Filter row, Drill-in rows) · gallery `kit.html` (#row2, to refresh) · screen `pistemap` (id kept; full length `review/pistemap-full.html`, states `review/pistemap-states.html`).
Why: score level 3 (22 Oct part 2): which piste is best tomorrow inside the area. The Pistes tab is a list that hands over to the one 3D map (D187). Every number, colour and symbol on it must explain itself to a first-time skier (D192).

## Benchmark: Bergfex (29 Oct 2026)
Source: https://www.bergfex.at/hochzillertal/panorama/#pists (piste table "Betrieb Tag/Nacht · Piste · Länge"; difficulty icons `images/site/icons/pisten/1.svg` to `3.svg`).
- Bergfex marks difficulty with a small coloured **shape**: blue circle (leicht), red square (mittel), black diamond (schwer), the word only as a tooltip. Colour + shape, so it also works for colour-blind skiers. **Taken.**
- Bergfex prints the resort's piste numbers in the name ("12 Topjet - Schwarz") and has no legend. **Not taken:** numbers mean nothing to users (D192); our filter is the legend (D191).
- Bergfex status: an icon column, no word. **Not taken:** status stays icon + word (Alpy rule).
- Bergfex shows only a total (90.7 km) and an open-lift count. We answer with two quick facts (open km, snow valley and top).

## Order
1. **Quick facts** (`.kit-facts`, `area-tab.md`; library Outlined card, white, official): "**52 of 60 km** open today" (`piste` icon) and "Snow **45 cm** in the valley, **160 cm** at the top" (`snow_depth`; the second clause never breaks, `.kit-facts__keep`, so it reads as two clean lines), then Freshness `--updated` "Resort website · 16:40".
2. **Difficulty filter** (`.kit-diff-filter`, D191, fix round 3): an explicit **"All"** Filter chip first, selected by default (library selected look: check + `secondary-container`; no caption under it), so the row reads as a filter, not a legend; then three library Filter chips, the difficulty mark as the chip's leading icon (`alpy-chip__lead`) + the colour word (Blue, Red, Black), and a small caption under each chip (Easy, Intermediate, Difficult; Label/Small `alpy-on-surface-secondary`, centred). Multi-select; picking a colour turns All off, clearing every colour turns All back on. The row bleeds to the screen edges and scrolls (as `.kit-filter-row`). Selected colour chip: the library fill (`secondary-container`); the mark stays (it is the key), the check is not shown (`.kit-diff-chip`). Accessible name "Blue pistes, easy".
3. **"Best pistes tomorrow"** (section head Title/Medium + Freshness `--updated` "Forecast · 17:00" on the right, so the first screen shows the score's age; no count: "19 open" was ambiguous next to "52 of 60 km open today", fix round 3) and one help line under it (`.kit-section-help`, Body/Small `alpy-on-surface-secondary`): "Day score: tomorrow's sun, wind and cold, 1 to 10" (copy system C: "Day score" only in help text; the factors are the ones from part 4, no snow quality). `kit-card--page` (white, Elevation/1: Alpy's forecast), every open piste (19 of 21), sorted by day score, best first; no card foot (the freshness moved to the head).
4. **"Closed today"** + count at the END: Outlined card (official), rows with the resort's status, supporting "No day score" (D137).
Sort: best first is the only sort (no A to Z in healthy, no nearest: location is not asked in onboarding; no crowd data).

## Difficulty mark (`.kit-piste-mark`)
| Variant | Shape | Size | Token |
| --- | --- | --- | --- |
| `--easy` | circle | 16 | `alpy-piste-blue` |
| `--intermediate` | square, corner 2 | 14 | `alpy-piste-red` |
| `--difficult` | diamond (12 square turned 45°), 1.5 outer ring `alpy-on-piste` (visible in Dark) | 17 diagonal | `alpy-piste-black` |
Slot 24 in a list row (the library leading icon slot), 18 as a chip lead. No number, no word inside (D191, D192). `role="img"`, `aria-label` "Red, intermediate". Same in Light and Dark.
Library note: the library Piste badge carries the resort number and must "pair with the difficulty word"; the mark replaces it on Alpy lists because numbers are not understood (D192). Proposed: add the mark to the library as Piste badge `--mark` (no number) at the finish step.

## Row (`.kit-row--drill`, library List item two-line, `--interactive`, `role="link"`, `data-to="sun3d"`)
| Slot | Content | Token |
| --- | --- | --- |
| Leading | difficulty mark (above) | piste colours |
| Headline | piste name, Body/Large | `on-surface` |
| Supporting | the sun window on that piste tomorrow, one wording with the 3D map (fix round 3): "Sunny 09 to 12", "Sunny until 12", "Sunny from 11" (Fix 1 #11f, 8 Nov: "Sun 09" read as Sunday under the name); "In the shade all day" when there is none (Alpy's 3D sun model). German "Sonne 09 bis 14", "Sonne bis 12", "Den ganzen Tag im Schatten" | `alpy-on-surface-secondary` |
| Trailing: score pill (`.kit-day-score--row`) | ONE tonal pill, round ends (`corner-full`), 32 high, padding 0 12, gap 6: verdict Label/Large + number Title/Small tabular, both in the band's on-container colour ("Great 9.2", copy system C rows). Round pill vs square or diamond mark: score and difficulty never share a shape or a place | band container / on-container (7:1) |
| Chevron | `chevron_right` 24, `.kit-row-chevron` | `on-surface-variant` |
Accessible name: "Kristallabfahrt, red piste, intermediate: great conditions tomorrow, day score 9.2, sun 09 to 12. Show on the 3D map". Tap: the 3D map tab opens with the piste selected (`sun-map.md`).
Closed row: difficulty mark **muted** (`.kit-piste-mark--muted`: shape kept, fill `outline`), so no red square competes with the red "Closed" status (fix round 3); supporting "No day score", trailing `kit-lift-status--closed` (icon + "Closed") + chevron; still opens the 3D map. The day score band colours stay as approved (Poor keeps its tonal fill and verdict word).
No-score rows (no scores, broken): library one-line List item (56), mark + name + chevron.

## Data states (`review/pistemap-states.html`)
| State | Facts | List |
| --- | --- | --- |
| Healthy | as above | "Forecast · 17:00" in the head, help line, best first; 2 closed at the end, marks muted |
| Degraded (resort page stale, as on Lifts) | library Data state banner `--degraded` "The Hochzillertal piste page has not updated since 09:10. Pistes may have opened or closed since." (the one warning); "**52 of 60 km** open at 09:10", snow as healthy, Freshness `--degraded` "Resort website · 09:10" | scores and "Forecast · 17:00" **as healthy** (other source); closed group "Closed at 09:10", status `kit-lift-status--stale` ("Closed" / "at 09:10", neutral), at the end |
| No piste scores (the area is scored, its pistes are not) | as healthy | head "Pistes A to Z" + library Info chip `--neutral` (small) "No piste scores here yet"; one-line rows A to Z, **no number, no pill** (D137); closed group as healthy |
| Could change | as healthy | not drawn: a quiet line in the help line slot ("Clouds could come earlier"), never a chip (D197) |
| Fallback (no live piste status) | banner `--fallback` "No live piste status for Hochzillertal. You see the pistes from TouriSpo."; one fact "**60 km** of pistes in total" (no snow depth in the base data) · `--fallback` "TouriSpo base data" | scores as healthy for all 21 pistes, "Forecast · 17:00" in the head; **no closed group** (status unknown) |
| Broken (forecast not loading) | as healthy (other source) | head "Pistes A to Z" + Freshness `--broken` (`cloud_off`) "Forecast not loading" once; one-line rows A to Z, no scores; closed group as healthy |
Rule: no score = no number and no pill, never a grey "0" or an empty pill.

Example data: all 21 piste names, difficulties, scores, sun windows. Real list: the resort's piste list (or OSM pistes, as in Muhammad's 3D map) + Alpy's piste scoring (Falco).
Compose: `LazyColumn { Facts; DifficultyFilter; stickyHeader { Head + Count; HelpLine }; items(pistes.sortedByDescending { it.score }) { ListItem(leading = PisteMark(difficulty), supporting = sunWindow, trailing = Row { ScorePill; chevron }) } }`; `PisteMark` = `Canvas` (circle, rounded square, rotated square). iOS: `List` with `Section`s and `NavigationLink` rows; marks as SF-style `Circle()`, `RoundedRectangle`, rotated `Rectangle`.

## Superseded
- Round 2 (29 Oct): neutral piste number disc as the leading slot, difficulty as a word ("Red · sun 09 to 14"), score as verdict + square, summary "Snow on the pistes 45 to 160 cm, valley to top", plain word filter chips. Rejected (D191, D192). `.kit-piste-number` stays in `kit.css` only for the 3D map tab (`gen_row2_map.py`), which the other co-designer owns.
- The 29 Oct piste MAP (D187).

Changelog: 29 Oct round 3 (D191, D192): Bergfex-style difficulty marks, filter as legend with captions, two quick facts, help line for the day score, score pill, sun window in words, no piste numbers; closed rows "No day score"; no-score rows one-line A to Z.
Changelog: 30 Oct fix round 3 (QA): "All" chip selected by default; "Forecast · 17:00" in the list head instead of "19 open" and the card foot; closed rows mute the difficulty mark (`.kit-piste-mark--muted`, added, no class renamed); time windows "Sun 09 to 14" as on the 3D map.

## Changed 4 Nov 2026 (D251): the score reads as tomorrow's conditions, apart from the difficulty
Why: journal 16 (3 Nov) and the 4 Nov meeting: "Great 9.2" next to a piste read as a rating of the piste; difficulty (blue, red, black) and the condition score need a clear split. Solved with structure and a label, no explanation sentence (Erfan: fewer words).
- **Head** "Best pistes tomorrow" → **"Conditions tomorrow"** (Freshness "Forecast · 17:00" stays right). The help line "Day score: tomorrow's sun, wind and cold, 1 to 10" is **removed** (it listed score inputs that are not final, 4 Nov, owner Falco; the head now says what the numbers are).
- **Row split in two**: the PISTE on the left (difficulty mark + name, one line, Body/Large) and TOMORROW ON IT on the right: **`.kit-piste-cond`** (proposed, D251): the score pill (`kit-day-score--row`, unchanged) with the sun window under it (Label/Medium, tabular, `alpy-on-surface-secondary`, right-aligned, gap 4). Row stays 72 (`alpy-list-item--two`, no supporting line). The score never sits next to the mark.
- **"In the shade all day" → "Shade all day"** in the list (the long phrase truncated "Sonntagskopf" in the narrow right column). German "Ganztags Schatten". The 3D map keeps its own wording.
- Closed rows, no-score and broken states: unchanged.
Accessible name unchanged ("…: great conditions tomorrow, day score 9.2, sun 09 to 12. Show on the 3D map").
Compose: `ListItem(leading = PisteMark, headline = name, trailing = Column(horizontalAlignment = End) { ScorePill; Text(sunWindow) } + chevron)`. iOS: same, trailing `VStack(alignment: .trailing)`.
Status uncertain on this screen (sources disagree): the facts card only, see `official-status.md` (D251). Review: `review/d251-states.html` (row A and B3).

## Changed 4 Nov 2026 (D254): bold piste names
Piste rows carry `kit-name-row` (name Title/Medium, `alpy-title`), as the lift rows.

## Changed 4 Nov 2026 (D256)
The facts card and the "Conditions tomorrow" head show no healthy Freshness line ("Resort website · 16:40", "Forecast · 17:00" are screen-reader text, `kit-sr-only`); stale, fallback and broken lines stay.

## Changed 8 Nov 2026 (D337 mix, part 3): one snow load on Conditions tomorrow
The kit-visual pass puts the snow load on the first card, Conditions tomorrow (12 dp from tomorrow's forecast, 5 to 11 cm; degraded, fallback, broken and no piste scores: the settled 6; `visual-cap.md` 2c). No character on Pistes.

Changed 8 Nov 2026 (Fix 1): the sun window reads "Sunny 09 to 14" (#11f); in Dark the blue and red marks carry the 1.5 dp white outline of the black diamond, 3:1 and more on the night card (#5, kit/visual-facts.md).

Changed 8 Nov 2026 (Fix 2 #1, QA B-M2): the example Saturday is r6's snow day (Weather: "Sunny until 12, snow from 13", best skiing 09 to 13), so every sun window ends by 12 ("Sunny 09 to 12", "Sunny 10 to 12", "Sunny until 11"; Waldabfahrt "Sunny 10 to 11", Schneekar "Sunny 11 to 12"); the scores and the order are unchanged. One story with Weather, the ski area page and the 3D map.

Changed 8 Nov 2026 (Fix 2 #2, calls 46, 47): two data states of the head: every piste source fails = the Lifts broken pattern (one empty state, "Piste data not loading", Try again; no facts, filter or list), the fifth cell "no piste data" of review/pistemap-states.html; the top snow depth not reported = review/pistemap-notop.html (kit/visual-facts.md 1b).
