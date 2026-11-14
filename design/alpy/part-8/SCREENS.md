# Screens: Off-season and missing day score

Part `part-8`, package date 2026-11-12. Frame 360 x 800 dp, Android, light. Open `screens/<id>.html` in Chrome: the HTML is the reference (a preview picture of each screen is in `previews/<id>.webp` (to look at; the HTML wins where they differ); Dark comes through the design system, no Dark frames). Taps into other parts name the target id; those screens come in their part package.

## Row 8: Off-season and missing day score (approved; NEW in this delivery)

Flow: no fake scores, ever. Off-season (before and after the winter) the score map and Home keep working: areas whose lifts run (the glaciers, Hintertux all year) keep their day score; areas closed for the season show no number and no bar, but their opening date. While your areas are closed the ski brief stays silent. In season, an area whose score cannot be computed (`noscore`) shows no number and no bar and says in plain words what is missing; its ski area page still opens.

| Id | Screen | What it does | Taps (data-to) | Notes |
| --- | --- | --- | --- | --- |
| `offseason` | Map tab, off-season, Wed 11 Nov 12:40, Tomorrow | Hintertux 8.4 (top pick, dark marker with bars) and Stubai 6.1 open and scored; every closed area's marker carries a **word, never a dash** (D381 (3)): the opening date "From 20 Nov", "Closed" while no date is out, "No score yet" for any other reason; your areas keep the heart; a marker at the screen edge grows inward and is never clipped. Map controls at the top. Sheet "Your areas" / "Season starts soon", Kitzbühel "Opens Fri 20 Nov", Hochzillertal "Opens Fri 4 Dec", "Hintertux and Stubai glaciers are open now.", one Filled S "Open Hintertux" | Sun and shade → sun3d; Open Hintertux → page; a closed marker → its closed-area sheet (state cell); nav | The map colour stays normal (a grey map reads broken). States in `row8-states` (row 1) |
| `offseason-home` | Home · off-season, same day, Tomorrow | Tomorrow's open glacier in the top pick card (Hintertux 8.4, 12 bars, "Open Hintertux ›"); the season card "Season starts soon" / "No brief until your areas open. It's back Thu 19 Nov at 19:00."; "Official warnings" (avalanche first); "Your areas" with opening dates, no number; the two map tiles | Open Hintertux, area rows → page; map tiles → map; place button → place; Today → hometoday; nav | Files: `screens/offseason-home.html`, `screens/offseason-home-full.html`. States in `row8-states` (row 2) |
| `noscore` | Map tab, Fri 19:21, Kitzbühel tapped | Kitzbühel's marker with the word "No score yet", selected; sheet "Your area · tomorrow" / Kitzbühel / the score-missing unit "Can't judge tomorrow yet" / "Kitzbühel hasn't reported snow height and conditions today." / one Filled S "Open Kitzbühel" | Open Kitzbühel → page; Sun and shade → sun3d; nav | No number anywhere, no "last score", no hour bar. Reasons: snow report missing, forecast missing; all scores missing (broken). States in `row8-states` (row 3) |
| `offseason-home-full` | Full length | The whole scroll of `offseason-home` | | Reference only |
| `row8-main` | Main states | The three screens side by side | | Reference only |
| `row8-states` | States page | Row 1 Map off-season (main, nothing open within reach, after the season, closed area tapped, glacier forecast late, dates from the directory, dates not loading, offline); row 2 Home off-season (main, nothing open, brief not on, after the season, directory, dates not loading, offline); row 3 missing score (main, forecast missing, Home row without a score, no day scores at all, the marker states) | | Reference only; `?row=N` shows one row |
| `row8-kit` | Kit cells | The row 8 kit parts in every state, the marker with its word | | Reference only |

Targets in other parts: map, page (part-1), sun3d (part-2), hometom, place (part-4), hometoday (part-5), resorts, profile (part-7).

## Kit parts first used in this part

Season opening (`kit/season-opening.md`); score missing (`kit/score-missing.md`); the no-score marker with its word (`kit/score-marker.md`, kit-visual 25b and 26b: `kv-marker-word`, `kv-marker--end` / `--start`). CSS in the ROW 8 block of `kit.css` and in `kit-visual.css`. Reused: the top pick card, the rest-day card (`kit/rest-day.md`, as the season card), area rows, map tiles, the map sheet.

## Open points (product and data, not design; owner Falco, backend with Tim)

- Opening dates: source (resort websites live, the ski area directory as fallback) and how far ahead resorts publish them. Every date shown is example data.
- The retry interval in "We'll try again in 10 min."
- Does the score cover summer glacier skiing? The designs assume: any area whose lifts run is scored.
- Not designed yet: the ski area page in its off-season and missing-score states (hand-over in both specs).

## Changed since delivery 2026-11-02

New part: nothing to migrate. The dash marker of the 5 Nov version is replaced by the word ("From 20 Nov", "Closed", "No score yet"); the frames are the final state.
