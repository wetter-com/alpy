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
| Supporting | the sun window on that piste tomorrow, one wording with the 3D map (fix round 3): "Sun 09 to 14", "Sun until 12", "Sun from 11"; "In the shade all day" when there is none (Alpy's 3D sun model). German "Sonne 09 bis 14", "Sonne bis 12", "Den ganzen Tag im Schatten" | `alpy-on-surface-secondary` |
| Trailing: score pill (`.kit-day-score--row`) | ONE tonal pill, round ends (`corner-full`), 32 high, padding 0 12, gap 6: verdict Label/Large + number Title/Small tabular, both in the band's on-container colour ("Great 9.2", copy system C rows). Round pill vs square or diamond mark: score and difficulty never share a shape or a place | band container / on-container (7:1) |
| Chevron | `chevron_right` 24, `.kit-row-chevron` | `on-surface-variant` |
Accessible name: "Kristallabfahrt, red piste, intermediate: great conditions tomorrow, day score 9.2, sun 09 to 14. Show on the 3D map". Tap: the 3D map tab opens with the piste selected (`sun-map.md`).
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
