# Screens: Home the evening before, the ski brief, share and place

Part `part-4`, package date 2026-11-12. Frame 360 x 800 dp, Android, light. Open `screens/<id>.html` in Chrome: the HTML is the reference (a preview picture of each screen is in `previews/<id>.webp` (to look at; the HTML wins where they differ); Dark comes through the design system, no Dark frames). Taps into other parts name the target id; those screens come in their part package.

## Row 4: Home, the evening before (approved; NEW in this delivery)

Flow: the 19:00 notification or the app start → `hometom` → "Open tomorrow's brief ›" → `brief` → "Share with your group" → `share`. The place button in Home's top bar ("Kaltenbach ▾") → `place`. Home's top bar scrolls away with the page (not sticky); the bottom nav bar is sticky.

| Id | Screen | What it does | Taps (data-to) | Notes |
| --- | --- | --- | --- | --- |
| `hometom` | Home · Tomorrow (start tab), Friday 19:32 | The answer first on the band art: "Top pick tomorrow" (Hintertux, "9.0 Great ski day", 12 bars with "Best conditions 08 to 13", the day switch top right), "Open tomorrow's brief ›". "Official warnings": every official warning for the shown area and day, the **avalanche danger first** ("Moderate avalanche danger", "Hintertux · Above 2,000 m"), then the others ("Level 2 wind warning", "Hintertux · Sat 16:00 to 22:00"), the worried character peeking at the section head whenever it holds a warning. "Tomorrow in your areas" as two-row cards (area row: name, "Best conditions 09 to 13", grade pill; reason row). "Before you go" (two short items). The two map tiles "All ski areas" and "Sun and shade" | Open tomorrow's brief → brief; area cards → page; avalanche card → forecast; All ski areas → map (Day scores); Sun and shade → map (sun mode); place button → place; Today → hometoday; nav | Before 19:00 the card shows the 17:00 answer and "Your ski brief comes at 19:00" in place of the link. States in `row4-states` |
| `brief` | Your ski brief, Friday 19:33 | The light brief, where only (no travel or start times): top app bar Back + "Your ski brief"; the top pick with its strip; "Why" in three plain rows (15 cm fresh snow overnight · Until 13:00 sun on the glacier · From 13:00 wind at the top); **the two map tiles right after the answer**; "Official warnings" (avalanche first, then the wind warning); Tomorrow in your areas; Skip tomorrow (Spitzingsee, Poor 3.4); Before you go; **"Share with your group" sticky at the bottom** (the brief has no nav bar) | area cards → page; map tiles → map; Share with your group → share; Back → hometom | No "Open Hintertux" button any more (D369). No Freshness line inside the brief (D11); caution banners only for a late forecast and offline. The top bar scrolls away |
| `share` | Share with your group (sheet over `brief`) | The picture that gets shared (where only: top pick, score, best hours, your other great areas), "Share picture" (Filled, opens the Android share menu with the image), "Copy link" (Text) | Share picture → Android share menu; Copy link → snackbar "Link copied"; drag down → brief | The picture works for friends without the app |
| `place` | Where are you staying? (sheet over `hometom`) | The `stay` sheet (part-3) reused: search, "Use my location" (Filled S), "Near your ski areas" tiles, the current stay marked "Your stay now", Save disabled until another place is picked | Save → hometom with snackbar "Brief updated for your stay in Fügen"; drag down → hometom | Same components and states as `stay` (`kit/brief-sheet.md`) |
| `hometom-full`, `brief-full` | Full length | The whole scroll | | Reference only |
| `row4-states` | States page | Home: before 19:00, could change, area without a score, offline (saved brief; map tile tapped), forecast late, broken, no sun tomorrow; brief: could change, forecast late, with warning, no weather warning, offline; share: link copied; place: another place picked, place saved | | Reference only |
| `row4-kit` | Kit cells | The row 4 kit parts in every state | | Reference only |

Targets in other parts: page, map (part-1), forecast (part-2), stay (part-3), hometoday (part-5).

## Kit parts first used in this part

Place button in the Home top bar (`kit/home-bar.md`), top pick card (`kit/top-pick-card.md`, r6 `kit/visual-answer.md`), area cards "Tomorrow in your areas" (`kit/visual-arearow.md`), why rows (`kit/why-rows.md`), map tiles (`kit/map-tile.md`), official weather warning and the avalanche card (`kit/official-warning.md`, `kit/visual-avalanche.md`), the worried peek (`kit/visual-peek.md`), share picture and sheet (`kit/share-sheet.md`), the brief card in Dark (`kit/visual-brief-card.md`), scroll behaviour (`kit/scroll-behaviour.md`). CSS in the ROW 4 block of `kit.css` and in `kit-visual.css`.

## Open points (product and data, not design)

- Warnings feed: level scale, region size, the issuer (in the accessible name only). Avalanche: source and scale (Falco).
- "Copy link" needs a web view of the brief (Falco).
- Is the brief recomputed when the place changes after 19:00?
- Map tile snapshots need caching (map snapshot and the sun layer, Muhammad).
- Place names, scores and warnings are example data. "Alpy" on the share picture is the working name.

## Changed since delivery 2026-11-02

New part: nothing to migrate. Build it in its current form; the changelog entries that name `hometom`, `brief`, `share` or `place` describe how it got here, the frames are the final state.
