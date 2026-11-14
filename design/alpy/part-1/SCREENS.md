# Screens: Map tab, ski area page and the official piste map

Part `part-1`, package date 2026-11-12. Frame 360 x 800 dp, Android, light. Open `screens/<id>.html` in Chrome: the HTML is the reference (a preview picture of each screen is in `previews/<id>.webp` (to look at; the HTML wins where they differ); Dark comes through the design system, no Dark frames). Taps into other parts name the target id; those screens come in their part package.

## Row 1: Map tab, ski area page and the official piste map (approved)

Flow: map → tap a marker → area (sheet) → "Open <area>" → page → "Piste map" → pisteplan.

| Id | Screen | What it does | Taps (data-to) | Notes |
| --- | --- | --- | --- | --- |
| `map` | Map tab, returning visit | Score map for tomorrow: every marker named, with its hour bars; the Today / Tomorrow pill and the score / sun switch fixed at the TOP of the map (D368 (1), they no longer move with the sheet); low sheet with the top pick: "9.0 Great ski day", "Best conditions 08 to 13", 12 bars 07 to 18 (no-lift hours red), the full-width "Open Hintertux", one 28 dp heart top right | Open Hintertux → page, marker → area, sun switch → sun3d, nav Home · Map · Ski areas · Profile | No explainer on return visits. Markers without a score show a word, never a dash (part-8) |
| `area` | Map tab, sheet for a tapped area | The same sheet for the tapped area ("Your area · tomorrow"); the tapped marker is the dark card with its name under it | Open Hochzillertal → page | Drag down, tap the map or Back returns to `map` |
| `page` | Ski area page | Overview, the tabs hold the detail. (1) Photo header with Back and the heart (both scroll away, not sticky), the answer: name, place, "Tomorrow, Saturday", "8.2 Great ski day" with a help icon, "Best conditions 09 to 13", 12 bars. (2) "Get your ski brief" card (Filled S). (3) **Avalanche danger** (NEW): the official warning card with the library avalanche warning icon, "Moderate avalanche danger", "Tomorrow · Above 2,000 m"; levels 4 and 5 use the severe card. (4) Weather tomorrow card (Sun, Feels like, Gusts). (5) Live cams. (6) "Today on the mountain" (lifts and pistes rows). (7) **Piste map** (NEW): a row card like Follow the sun on white, "Piste map", "Official map to download"; a cross-country map is the same card as a second row. (8) Follow the sun. In-area bar Home · Weather · Lifts · Pistes · 3D map | Start my ski brief → stay; avalanche card → forecast (its avalanche section); Weather card → forecast; lifts row → lifts; pistes row → pistemap; Piste map → pisteplan; Follow the sun → sun3d; live cams → webcam view; Back → map | `page-full` shows the whole scroll. No piste map from the resort = no card at all (D381 (2)). Live cam photos are placeholders. No Freshness line on healthy data (D256) |
| `pisteplan` | Official piste map viewer (NEW) | Full screen, no nav bar: top app bar with the resort name and "Official piste map", the resort's own map (image or first PDF page) fitted to the width, pinch to zoom and pan, two zoom buttons (gloves, screen readers), Download (the one Filled action: saves the file, keeps it for offline) and Share | Back → page | The picture is a GENERIC STAND-IN, never a real resort's map. States (zoomed, saved, last season's map, offline, file gone after the tap, Dark): `d368-avalanche-states` row 9 |
| `page-full` | Ski area page, full length | The complete scroll of `page` | | Reference only |
| `page-states` | States page | The ski area page's data states on the current layout: degraded, fallback, offline, broken, could change; every frame with the avalanche card and the piste map card | | Reference only; `?row=N` shows one row (rows 1 to 5) |
| `d368-avalanche-states` | States page (NEW) | Avalanche danger: Low, Considerable, High and Very high (severe card) on the page, Home Tomorrow and Home Today, Light and Dark; no bulletin yet, stale, area without a bulletin; the worried peek rule on "Official warnings"; the piste map card (scrolled, two maps, offline) and the viewer's states | | Reference only; `?row=N` shows one row (rows 1 to 10) |
| `long-name` | Long names | Home Today and the ski area page with a long ski area name (D304): how the layout holds it | | Reference only |

Targets in other parts: stay (part-3), forecast, lifts, pistemap, sun3d (part-2), hometom (part-4), resorts, profile (part-7), webcam view (not designed).

## Kit parts first used in this part

In-area bar (`kit/area-nav.md`), area page scaffold and brief card (`kit/area-page.md`), weather card (`kit/weather-card.md`), live cam tile (`kit/webcam.md`), official cards (`kit/official-status.md`, `kit/link-card.md`), the "Follow the sun" row (`kit/spot-sun-shade.md`, `kit/visual-page.md` section 9, `kit/visual-peek.md`), map controls at the top (`kit/map-controls.md`). New since delivery 2026-11-02: the avalanche card and its severe variant, the piste map row card and the viewer (`kit/visual-avalanche.md`; CSS `kit-visual.css` sections 23, 23f, 23e, 25a; art `assets/visual/pisteplan-*`, `assets/warnings-flat/avalanches_*`), scroll behaviour (`kit/scroll-behaviour.md`).

## Open points (product and data, not design)

- Score formula and bands (7+ Great, 4 to 6.9 Good, under 4 Poor) are placeholders (Falco).
- Avalanche: data source, the scale words (European scale 1 Low to 5 Very high), bulletin times, push threshold (3 or 4) (Falco). The level number is never on screen, only in the accessible name.
- Official piste maps: source per resort, and whether the app keeps a downloaded map for offline (Falco, Muhammad).
- Privacy wording: legal check.

## Changed since delivery 2026-11-02

The r6 visual layer (approved) is on every screen: each links `kit-visual.css` after `kit.css` (specs `kit/visual-*.md`). Where a generator comment in a frame names an older look, the drawn frame, its `data-c` notes and those specs win. Then the 11 and 12 Nov review: map controls back at the top, "Best conditions", the avalanche card, the piste map card and viewer, Back and heart not sticky, "Ski areas" in the nav bar. What to change in code: `SCREENS_CHANGELOG.md` at the delivery root, from "Since delivery 2026-11-02" down.
