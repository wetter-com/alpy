# Screens: In-area tabs: Weather, Lifts, Pistes, 3D map

Part `part-2`, package date 2026-11-12. Frame 360 x 800 dp, Android, light. Open `screens/<id>.html` in Chrome: the HTML is the reference (a preview picture of each screen is in `previews/<id>.webp` (to look at; the HTML wins where they differ); Dark comes through the design system, no Dark frames). Taps into other parts name the target id; those screens come in their part package.

## Row 2: in-area tabs (approved)

Flow: ski area page (`page`, part-1) → in-area bar Home · Weather · Lifts · Pistes · 3D map. The bar order matches the page sections.

| Id | Screen | What it does | Taps (data-to) | Notes |
| --- | --- | --- | --- | --- |
| `forecast` | Weather tab, Friday 19:24 (Tomorrow selected) | A half-height top (art 128 dp) with the **16-day picker**: Today and Tomorrow first, a hairline where hour by hour ends, then weekday and date; each day a soft tile with its weather icon and ONE temperature (the day's average at the top); the selected day has the 2 dp selection ring and a bold name (D377). Tomorrow is selected from 17:00. The big weather icon beside the answer "Sunny until 12, snow from 13" and "−7° on average at the top, feels like −13°."; under the tear Sun, Snow, Gusts with when each applies. Then **"Avalanche danger tomorrow"** as its own section (Today and Tomorrow only; the official card with the bulletin's elevation bands). Then Hour by hour (Summit / Valley switch, "Best conditions 09 to 13" over the chart, temperature curve, snow bars, wind arrows, rust from 50 km/h gusts) and More snow (Sunday night 10 to 20 cm) | Day tiles → that day (Today opens nothing on this frame); More snow → selects Sunday; in-area bar | The picker changes the whole page. Hours scroll sideways; the key column stays. States in `forecast-states` |
| `forecast-day6` | Weather, day 6 (Wednesday) picked (NEW) | From day 3 there is no hourly data: the same top (picker scrolled to Wednesday, big icon, "Cloudy, light snow", the could-change line), the three facts without "when"; ONE card "Average temperature": the mountain with "−9° at the top" and "1° in the valley", caption "Hour by hour from Tuesday". No day score, no Best conditions, no avalanche section from day 3. More snow stays | Day tiles; More snow → Sunday | `forecast-day6-full` shows the whole scroll |
| `lifts` | Lifts tab | The top runs **valley to mountain**: the valley lift (Hochzillertal I, Kaltenbach to 1,260 m) from its valley station up to its top station, "08:30 first lift up" and "16:15 last lift down" at the stations, no label along the cable; "Lifts open today 18 of 21" with the continuous ribbon; one control row with **Type and Sector** only (the sort chip is gone); lifts grouped by sector from the valley up, closed lifts last under "Closed today" | in-area bar, rows → that lift on sun3d | The 12:30 push "Last lift down 16:15" opens this tab (part-5). Fallback "Ski area directory" sorts A to Z, no sector. States in `lifts-states` |
| `pistemap` | Pistes tab (list) | The mountain section (snow height 160 cm at the top, 45 cm in the valley, 52 of 60 km open as a ribbon), difficulty filter All / Blue / Red / Black, "Conditions tomorrow" best first: name with the sun window under it, the grade pill at the end; closed last | in-area bar, rows → that piste on sun3d | Id kept for links; it is a list, not a map (D187). States in `pistemap-states` |
| `sun3d` | 3D map tab | Muhammad's 3D map with Alpy's layer. The same controls as the 2D map, under the app bar (never over it): the Today / Tomorrow pill and the score / sun switch, then recenter and layers. Sun mode: a soft sun glow, hut tags with sun or shade icons, the closed lift tag ("today": lift labels always show today's official status); sheet with key, hour, the followed hut's sun / shade strip, Play | closed lift tag → lift sheet; "Day scores" in the switch → the score map of this area (`area`); in-area bar | The map image is a crop of Muhammad's build (stand-in). 13 states in `sun3d-states` |
| `*-full` | Full length | The whole scroll of `forecast`, `forecast-day6`, `lifts`, `pistemap` | | Reference only |
| `*-states` | States pages | Healthy, degraded, fallback (ski area directory), broken, plus the screen-specific states. `forecast-states` adds the 16-day picker cases, low confidence for days 3+, no bulletin yet; Pistes adds "no piste data" | | Reference only; `forecast-states?row=N` shows one row (rows 1 to 4) |
| `pistemap-noreport`, `pistemap-notop` | Pistes, one snow height not reported | "no report" for the valley or the top: no I-beam, the snow layer fades toward that end | | Reference only |

Targets in other parts: page, area (part-1), hometom (part-4).

## Kit parts first used in this part

Hour table (`kit/hour-table.md`, r6 `kit/visual-hours.md`), lift list with Type and Sector menus (`kit/lift-list.md`), in-area tab scaffold (`kit/area-tab.md`), piste list and difficulty mark (`kit/piste-map.md`), 3D map overlay, tools, marks and sheets (`kit/sun-map.md`, `kit/map3d-tools.md`, `kit/map3d-marks.md`, `kit/map3d-sheets.md`; CSS in `kit.css` and `kit-map3d.css`). New since delivery 2026-11-02: the 16-day picker and the day card (`kit/visual-days.md`, kit-visual 10b), the fact cells (`kit/visual-facts.md`, the Lifts top 1c, kit-visual 20b, art `assets/visual/lifts-up*.svg`), Weather's avalanche section (`kit/visual-avalanche.md`, kit-visual 23d).

## Open points (product and data, not design)

- Weather API fields (Falco): 16 days of daily data (day average at the top and in the valley, sun hours, snow, gusts), hourly for 48 hours, wind direction per hour, a valley forecast point.
- Lifts: which lift is the valley lift and its first and last ride per area; whether "Sector" stays (Erfan to check).
- Avalanche: source, scale and bulletin times (Falco).
- No crowd data: "least crowded" is not built.
- Dark mode: the snow on the weather icons is blue and hard to see (known, fixed later, D374).

## Changed since delivery 2026-11-02

The r6 visual layer (approved) is on every screen (`kit-visual.css` after `kit.css`, specs `kit/visual-*.md`); where a generator comment names an older look, the drawn frame wins. Then the 11 and 12 Nov review: Weather's 16-day picker, day 3+ view and avalanche section; the Lifts top valley to mountain and no sort chip; the 3D map controls; "snow height" everywhere. What to change in code: `SCREENS_CHANGELOG.md`, from "Since delivery 2026-11-02" down.
