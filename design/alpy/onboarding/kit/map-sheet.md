# Map sheet, top pick, score explainer, fact chip, nav inset

Proposed DS addition · CSS `kit.css` (MAP SHEET, TOP PICK, EXPLAINER) · gallery `kit.html` · used on `mapfirst`, `skipped`, later `map`, `area`.

## Map sheet (`.alpy-bottom-sheet.kit-map-sheet`)
Standard bottom sheet over the map, above the navigation bar. White (`surface-container-lowest`, not the library's grey Low, D80, D81, D118), top corners 28, Elevation/3, padding 0 16 16, handle band 24 (the drag area covers the handle and the header, 48+). Content column gap 12. The map is the hero on the Map tab: the sheet never covers more than half the frame in its resting detent.

| Detent | Height (360 × 800) | Content |
| --- | --- | --- |
| Peek | 112 + nav | handle, top pick header |
| **Low (resting, first visit)** | about 326 + nav (sheet top at 386, map visible 0 to 386 = 48 %; the lifts bracket adds 20) | handle, top pick header (context + freshness, name, Day score pill), hour strip (best chip and inline legend in one row), main action Filled S ("Open Hintertux"; on `skipped` "Add favourites" Text S + "Open Hintertux") |
| Expanded (drag up) | full height under the status bar | everything in Low, plus fact chips (15 cm fresh, −7° summit, lifts 08 to 16), "What makes a great ski day ›" (inline explainer) (Text button, opens the explainer inline), your areas compared (rows with Day score S), where not to ski tomorrow (poor areas), Data state banner when the forecast is degraded or could change |

Legend: no extra row. The words Great / Good / Poor sit inline next to "Best 08 to 13"; the bar heights carry the scale too (D136) and the strip's accessible text names the hours.

## Top pick header (`.kit-top-pick--stack`)
```html
<div class="kit-top-pick kit-top-pick--stack">
  <div class="kit-top-pick__row"><span class="kit-top-pick__context">Top pick tomorrow</span><span class="alpy-freshness alpy-freshness--updated"><span class="alpy-icon alpy-icon--update"></span>Forecast · 17:00</span></div>
  <h2 class="kit-top-pick__name">Hintertuxer Gletscher</h2>
  <div class="kit-day-score kit-day-score--pill kit-day-score--great"><span class="kit-day-score__value">9.0</span><span class="kit-day-score__verdict">Great ski day</span></div>
</div>
```
Row 1: context Label/Small Prominent `on-surface-variant` ("Top pick tomorrow"; "Best tomorrow" without favourites) and the Freshness line on the right, short: clock icon + "Forecast · 17:00" (source: Alpy's forecast, age: its time; never "Live", official status stays apart). Row 2: name Title/Large `alpy-title`. Row 3: the Day score pill (number + verdict as one unit, `day-score.md`). Gap 8. Copy per `day-score.md` Copy (system C).
| Data state | Pill | Freshness line |
| --- | --- | --- |
| Healthy | band colour | `--updated` "Forecast · 17:00" |
| Could change | band colour | `--degraded` "Forecast · 11:00, could change" (+ a `--could-change` Data state banner in the expanded sheet) |
| Fallback | band colour | `--fallback` "Forecast · 14:00, cached" |
| Broken | none: `remove` + "No forecast for tomorrow yet" | `--broken` "Forecast not loading" |

## Actions
Low detent: one Filled S (40 visible, 48 target) full width ("Open Hintertux"). M3 spacing (D166): 16 dp above the button (content gap 12 + 4) and 16 dp below it to the navigation bar (`--compact` bottom padding 16). The 56 dp M stays for full-screen pages and onboarding sheets; on the map the action must not crowd the map (D165).
On `skipped`: Text S with a heart icon "Add favourites" (hugs its label) before the Filled "Open Hintertux"; it opens "What's your favourite ski area?" with the same cards. The heart ties it to the hearts on the cards and markers.

## Coach mark (`.alpy-tooltip--rich.kit-coach`), first map visit only
The library rich tooltip in the inverse colours: `inverse-surface` / `inverse-on-surface` (15.7:1), corner 12, Elevation/4, padding 12 48 12 16, 8 dp arrow up to the top pick marker (`--y`, `--left`, `--arrow-x`), close Icon button (48 target, label "Got it, hide this") top right. Title Title/Small, one supporting line Body/Small. Optional Text action "What makes a great ski day" in `inverse-primary` when there is room (expanded or on the area page). Never covers a marker; labels under it hide (label collision).
Copy (system C): "9.0 means a great ski day tomorrow" / "Sun, wind, rain and cold in lift hours." It says what a high number means for tomorrow, so no disclaimer is needed. Shown once per device; closes on the button, on a map tap or when the sheet is dragged.

## Inline explainer (`.kit-score-explainer`)
For the expanded sheet and the ski area page ("What makes a great ski day"): `surface-container` / `on-surface`, corner 12, info icon, Title/Small + Body/Small, close. The light blue (`primary-container`) version is retired (low contrast, D165).

## Fact chip (`.alpy-info-chip.kit-info-chip--fact`)
The library Info chip on white with a 1 dp `outline-variant` edge and an `on-surface-variant` icon, for neutral facts (15 cm fresh, −7° summit). The library tones all carry a meaning (sun, shade, live, warning, fallback, could change); this one does not. Not interactive.

## Navigation bar inset (`.kit-nav-inset`)
Wraps the library Navigation bar (Home · Map · Resort · Profile; `home`, `map`, `resorts`, `profile`, filled when selected) and extends its white surface under the 24 dp gesture inset (edge-to-edge). Elevation/3 moves to the wrapper. No new nav icons needed.

Compose: `BottomSheetScaffold(sheetPeekHeight, sheetContainerColor = surfaceContainerLowest)`, header `Row`, explainer as a `Popup` anchored to the marker (coach) or a `Surface` (inline), `ShortNavigationBar` with `windowInsets = NavigationBarDefaults.windowInsets`. iOS: `.sheet` with `.presentationDetents([.height(…), .large])` and `.presentationBackgroundInteraction(.enabled)`, `TabView`.
