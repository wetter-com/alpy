# Screens: Map tab and ski area page

Part `part-1`, package date 2026-11-02. Frame 360 x 800 dp, Android, light. Open `screens/<id>.html` in Chrome; images in `renders/<id>@2x.png`. Taps into other parts name the target id; those screens come in their part package.

## Row 1: Map tab and ski area (approved)

Flow: map → tap a marker → area (sheet) → "Open <area>" → page.

| Id | Screen | What it does | Taps (data-to) | Notes |
| --- | --- | --- | --- | --- |
| `map` | Map tab, returning visit | Score map for tomorrow (Today / Tomorrow pill top left, layer pill Day scores / Sun at the right edge), sheet with the top pick: day score, best hours, hour bars 07 to 18, lift hours | Open Hintertux → page, marker → area, layer pill Sun → sun3d, tabs Home · Map · Resort · Profile | No explainer on return visits |
| `area` | Map tab, sheet for a tapped area | The same sheet for the area the user tapped ("Your area · tomorrow") | Open Hochzillertal → page | Sheet low detent keeps about half the map visible |
| `page` | Ski area page | Answers "should I go here tomorrow, and when" first (day score, best hours, hour bars), then the brief entry, weather, live cams, lifts, pistes, 3D sun entry. In-area bar Home · Weather · Lifts · Pistes · 3D map (same order as the page sections) | Start my ski brief → stay, Forecast and radar → forecast, All lifts → lifts, Piste map → pistemap, Open 3D sun map → sun3d, live cam tiles → webcam view, Back → map | The frame shows the first 800 dp; `page-full` shows the whole scroll. Live cam photos are placeholders until the resort feed exists. Weather stats: Sun, Feels like, Gusts (same three as the Weather tab). Official data (lifts, pistes) carries its source line "Resort website · 16:40" |
| `page-full` | Ski area page, full length | The complete scroll of `page` | | Reference only |

Targets in later parts: stay, forecast, lifts, pistemap, sun3d, webcam view, hometom, resorts, profile.

## Kit parts first used in this part

In-area bar (`kit/area-nav.md`), area page scaffold and brief card (`kit/area-page.md`), weather card (`kit/weather-card.md`), live cam tile (`kit/webcam.md`), official cards Lifts and Pistes (`kit/official-status.md`, `kit/link-card.md`), the 3D map card with its sun and no-sun spots (`kit/spot-sun-shade.md`; states in `renders/kit-sun-card@2x.png`).

## Open points (product, not design)

- Score formula and the bands (7+ Great, 4 to 6.9 Good, under 4 Poor) are placeholders (Falco).
- Hour bars cover 07 to 18; hours outside lift hours keep their colour (to confirm).
- Privacy wording: legal check.
- Android back inside a ski area and the in-area bar: to agree with Erfan when those screens arrive.
