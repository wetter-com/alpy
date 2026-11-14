# Screens: Home on the ski day: today and on the mountain

Part `part-5`, package date 2026-11-12. Frame 360 x 800 dp, Android, light. Open `screens/<id>.html` in Chrome: the HTML is the reference (a preview picture of each screen is in `previews/<id>.webp` (to look at; the HTML wins where they differ); Dark comes through the design system, no Dark frames). Taps into other parts name the target id; those screens come in their part package.

## Row 5: Home on the ski day (approved; NEW in this delivery)

Flow: the 06:30 change note or the app start on a ski day → `hometoday` (Home, Today selected). While the lifts run, Home Today turns into `live` (the same Home, other modules). The closure push → `live`; the 12:30 push "Last lift down 16:15" / "Hochzillertal I to Kaltenbach." → `lifts` (part-2). The **Last lift home screen is out of the app** (D368 (6)): there is no `lastlift` screen to build. The modules by time of day are in `kit/home-today.md`.

| Id | Screen | What it does | Taps (data-to) | Notes |
| --- | --- | --- | --- | --- |
| `hometoday` | Home · Today, Saturday 06:31 | The answer first: "Top pick today" (Hintertux, 9.0 Great ski day, 12 bars, "Best conditions 08 to 13"), the full-width Outlined "Open Hintertux". Then what changed since last night's brief: the change card "Wind at Hochzillertal" with the delta ("Good 5.4 now", last night's "Great 8.2" struck through), "Wind from 10:00, so ski there early", "Hintertux is still your top pick" (not interactive). "Official warnings": the avalanche danger first, then every other warning, with the worried peek. "Today in your areas" with live lift counts; the two map tiles | Open Hintertux → page; area rows → page; avalanche card → forecast; map tiles → map; Tomorrow → hometom; place button → place; nav | No change overnight: one quiet line, no push. States in `row5-states` (row 2) |
| `live` | Home · on the mountain, Saturday 10:44 (skiing Hochzillertal) | (1) The closure card: red mark with the block sign, red title "Wedelexpress closed", "Wind at the top · since 10:42", one Filled "See open lifts". (2) The **last lift card**, simplified: "Last lift home" / "Last lift down" 16:15 (the valley lift Hochzillertal I, no chain of lifts, no alternatives), the time-left ring beside it ("5:31 h left", full ring = the valley lift's day 08:30 to 16:15), under the tear "Hochzillertal I to Kaltenbach". **Not interactive: no chevron, opens nothing** (D370 (5)). (3) "Official warnings" (the avalanche danger for Hochzillertal today). (4) Today in your areas. (5) The maps | See open lifts → lifts; area rows → page; map tiles → map; nav | Under 30 min the ring and its number turn red and the last lift card moves above any closure card. Several closures: one card, one row per lift, at most 3 + "And N more". Reopened: a calm card for 30 min, no action. States in `row5-states` (row 3) and `row5-main` |
| `hometoday-full`, `live-full` | Full length | The whole scroll | | Reference only |
| `row5-main` | Main states of `live` | One closure, two closures, reopened, under 30 min, a lift down closed (each with the last lift card) | | Reference only |
| `row5-states` | States page | Row 1 the three push previews (06:30 change, closure, 12:30 last lift down → lifts); row 2 hometoday (no change, official warning, better, stale lifts, directory, could change, recheck late, offline, forecast broken); row 3 live (no news, reopened, two closures, stale, offline, a lift down closed, under 30 min, after the last lift, directory, lift status broken, forecast broken) | | Reference only; `?row=N` shows one row (rows 1 to 3) |
| `row5-kit` | Kit cells | Status disc, change card, closure card, the last lift card and its timer in every state | | Reference only |

Targets in other parts: page, map (part-1), forecast, lifts (part-2), hometom, place (part-4).

## Kit parts first used in this part

Change card (`kit/status-card.md`, r6 `kit/visual-change-card.md`), closure card (`kit-closure`, same spec), lift timer and last lift card (`kit/last-lift.md`, changed 11 Nov: the last lift down to the valley station only, not interactive), Home Today modules by time (`kit/home-today.md`), the day-score "was" value (`kit/day-score.md`), warnings with the avalanche first (`kit/official-warning.md`, `kit/visual-avalanche.md`). Block sign icon `assets/icon-block.svg`. CSS in the ROW 5 block of `kit.css` and in `kit-visual.css`.

## Open points (product and data, not design)

- Where you ski today: the area you opened today, or location while the app is open; never background location.
- Lift closure alerts are not a launch USP (22 Oct); confirm with Falco.
- Resort websites: which lift is the valley lift, its last ride down, the closure reason field, when the morning status is published (Falco).
- Lift names, times, reasons and counts are one example day.

## Changed since delivery 2026-11-02

New part: nothing to migrate. The `kit/last-lift.md` parts for the Last lift home screen (hero, the chain of lifts down, "Catch ... by") are out; build only the simplified Home card. `kit/trip-countdown.md`, `kit/week-timeline.md`, `kit/day-sheet.md` and `kit/snow-news.md` in the kit folder belong to removed planning screens: do not build them (`kit/rest-day.md` stays: part-8's off-season Home reuses its card).
