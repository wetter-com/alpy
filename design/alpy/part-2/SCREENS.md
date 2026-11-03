# Screens: In-area tabs: Weather, Lifts, Pistes, 3D map

Part `part-2`, package date 2026-11-02. Frame 360 x 800 dp, Android, light. Open `screens/<id>.html` in Chrome; images in `renders/<id>@2x.png`. Taps into other parts name the target id; those screens come in their part package.

## Row 2: in-area tabs (approved)

Flow: ski area page (`page`, part-1) → in-area bar Home · Weather · Lifts · Pistes · 3D map. The bar order matches the page sections.

| Id | Screen | What it does | Taps (data-to) | Notes |
| --- | --- | --- | --- | --- |
| `forecast` | Weather tab | Tomorrow at a glance (answer, "Best skiing" chip, Sun / Feels like / Gusts tiles, "Forecast · 17:00"), Hour by hour with a Summit / Valley switch (sticky key column: Temp, Feels, cm, Gusts, km/h; temperature curve, snow and rain bars, wind arrows, strong gusts in rust), Next snow card with spot art | in-area bar | Hours scroll sideways; the key column stays. Valley, scrolled, snowy and data states in `forecast-states` |
| `lifts` | Lifts tab | "18 of 21 lifts open today", lift hours, source line; one control row: sort chip (Open first / Closest first), Type and Sector menus; lifts grouped by sector, closed lifts last | in-area bar, rows → lift on the 3D map | Closest first asks for location once (foreground only). Fallback "Ski area directory" sorts A to Z, no sector. States in `lifts-states` |
| `pistemap` | Pistes tab (list) | Two quick facts (open km, snow valley and top), difficulty filter All / Blue easy / Red intermediate / Black difficult (Bergfex shapes), piste rows with day score ("Great 9.2") and sun hours, closed last | in-area bar, "Show on 3D map" → sun3d | Id kept for links; it is a list, not a map (D187). States in `pistemap-states` |
| `sun3d` | 3D map tab | Muhammad's 3D map with Alpy's layer: two modes on the pill (Day scores / Sun and shade, never mixed); sun mode shows a soft sun glow, hut tags with the sun or shade icon, closed lift tag; sheet with key, hour, sun/shade strip for the followed hut, Play | closed lift tag → lift sheet (`sun3d-lift-closed` state), in-area bar | Map image is a crop of Muhammad's build (stand-in, say so nowhere on screen). The glow and shade light only the terrain, under piste and lift lines. 13 states in `sun3d-states` |
| `*-full` | Full length | The whole scroll of each tab | | Reference only |
| `*-states` | States pages | Healthy, degraded (as of 09:10), fallback (ski area directory), broken, plus the screen-specific states | | Reference only |

Targets in other parts: page (part-1), hometom.

## Kit parts first used in this part

Hour table (`kit/hour-table.md`), lift list with sort chip and check-lead menus (`kit/lift-list.md`), in-area tab scaffold (`kit/area-tab.md`), piste list and difficulty mark (`kit/piste-map.md`), 3D map overlay, tools, marks and sheets (`kit/sun-map.md`, `kit/map3d-tools.md`, `kit/map3d-marks.md`, `kit/map3d-sheets.md`; CSS in `kit.css` and `kit-map3d.css`).

## Open points (product, not design)

- Data to confirm (Rajat): snow and rain amount and type per hour, wind direction per hour, a valley forecast point (560 m), valley-station coordinates per lift (for Closest first).
- No crowd data: "least crowded" is not built (D100, open).
- 3D map sheets show no source line while data is healthy (D205, rule exception); outdated or fallback data shows its age.
- Score formula and bands are placeholders (Falco). Sector names (for example "Hochzillertal top") come from the resort website.
