# In-area tab scaffold (Weather, Lifts, Pistes, 3D map)

Proposed DS addition (29 Oct 2026, row 2) · CSS `kit.css` (ROW 2 · IN-AREA TABS) · gallery `kit.html` (#row2) · screens `forecast`, `lifts`, `pistemap`, `sun3d`.
Why: the four destinations of the ski area page share one frame: Back to the area, the area name, the in-area bar with the tab selected (`area-nav.md`). Lists (Weather, Lifts, Pistes: `pistemap` is a list, not a map, D187) scroll on the page colour; the one map tab (3D map, D187) fills the space between the bar and a sheet. Rows in the Lifts and Pistes lists open the 3D map with that lift or piste selected (`data-to="sun3d"`).

| Part | Size | Token |
| --- | --- | --- |
| Top app bar (`.kit-top-app-bar--fixed`) | library Small top app bar, pinned, covers the 24 dp status inset (padding-top 24, 88 in all); Back (`data-to="page"`, label "Back to Hochzillertal") + title = area name (Title/Large `alpy-title`). No trailing actions on tabs | lists: `background` at rest, `.is-scrolled` (white + hairline) once scrolled · maps: `.is-scrolled` always (no text on the map, no background behind Back, D170) |
| Scroll body (lists) | `.kit-scroll` (padding 88 16 120, gap 16); sections `.kit-tab-section` (head + card, gap 12; 24 between sections, proximity) | |
| List card (`.kit-card--list`) | library Card holding library List items on its surface (rows transparent); foot `.kit-card__foot` (padding 4 16 16) for the Freshness line | Alpy forecast: `kit-card--page` (white, Elevation/1); official data: `alpy-card--outlined` (white, 1 dp `outline-variant`, D173) |
| Map view (3D map tab only) | from 88 down to the in-area bar (the sheet covers its lower part); Muhammad's 3D render fills it (D189). CSS in `kit-map3d.css` (`map3d-*.md`); the old stand-in art class `.kit-map-art` and its `--veiled` modifier were removed (unused) | |
| Day pill on a tab map | Map controls compact day pill (`map-controls.md`), `.kit-map-control--under-bar`: 12 under the top app bar | as map-controls |
| Tab sheet (`.kit-map-sheet--tab`) | the Map sheet (`map-sheet.md`), compact, resting on the in-area bar; never covers more than the lower half in its resting detent (drag down = peek) | white, Elevation/3 |
| In-area bar | `area-nav.md`, the tab's item selected (indicator + line icon, label `on-surface`) | library |

| Map view, lower edge | the view runs under the sheet down to the in-area bar, filled `surface-container-lowest`, so a lower sheet (no-sun, no-score states) never opens a gap | |

Stand-in label: retired (D200: no label on the screens; that the map image is a crop of Muhammad's render is said only in the spec and the review captions). `.kit-standin-label` removed from kit.css (fix round 4).

**Inline coordinates are data, not styling.** `style="--x: …; --y: …"` on hut labels, piste badges and score markers come from the 3D scene (Muhammad's render: hut and piste anchors projected to screen dp) and change with the camera; they are not design tokens and not layout values to copy. Everything else is tokens.

**Today in the evening (sun3d):** Today stays enabled and shows **today as it was**, read-only: same layout, the sheet context reads "Sun and shade today", the slider and the strip show today's hours, no Play animation past the current hour, and the freshness line keeps its time. No disabled segment (a disabled half of the day pill cannot say why on touch).

## Quick facts (`.kit-facts`, round 3, D191)
The head of a list tab (Pistes, Lifts): library Outlined card (official, white, D173), a list of **two** short points, then the Freshness line.
| Part | Spec | Token |
| --- | --- | --- |
| Point (`__item`) | icon 24 + text, gap 12; points 12 apart; card body gap 16 | icon `alpy-title` |
| Text (`__text`) | Body/Large, the value bold in Data/Small tabular (`__value`): "**52 of 60 km** open today", "Snow **45 cm** in the valley, **160 cm** at the top" (`__keep` keeps a clause on one line so a wrap reads as two clean lines) | `on-surface` |
Rule: a point is an answer in plain words, the value says its unit and what it counts; never a bare range ("45 to 160 cm, valley to top" was rejected, D191).

## Section help line (`.kit-section-help`)
One line under a section head that says what its numbers are ("Day score: tomorrow's sun, wind and cold, 1 to 10"). Body/Small `alpy-on-surface-secondary`, 4 dp inset like the head, pulled 8 up to the head (it belongs to it). Use only where a number in the section would otherwise not explain itself (D192).

Changelog: 29 Oct round 3 (D191, D192): quick facts and section help line added. 29 Oct rework (D186 to D188): `pistemap` is a list, not a map; list tabs gain the library Filter chip row (`.kit-filter-row`) and drill-in rows (`.kit-row--drill`, `lift-list.md`). 29 Oct fix round: dead map CSS removed (`.kit-map-art`, `--veiled`, piste lines); the list card foot (`.kit-card__foot`) now carries the Pistes forecast source line.

Each tab document is named for the tab and area: `<title>Lifts, Hochzillertal</title>` (state frames: `aria-label` "Lifts, Hochzillertal (degraded)"); list tabs also name their `<main>`.

Behaviour: Back and system back return to `page` (open: back from tab to tab, `area-nav.md`). Switching tabs replaces the content, the bar stays. Each tab keeps its scroll position.
Compose: `Scaffold(topBar = TopAppBar(navigationIcon = Back, title = area), bottomBar = AreaNavigationBar(selected))`; map tabs `BottomSheetScaffold` inside. iOS: `NavigationStack` with a custom bottom bar; same structure.

Changelog: 30 Oct fix round 3 (QA): list tabs share one filter pattern, an explicit "All" Filter chip first, selected by default (Pistes, Lifts); a list made of Alpy forecast values carries its Freshness in the section head (Pistes "Forecast · 17:00").
Changelog: 30 Oct round 4 (D202, D203): the filter pattern now depends on what the row holds. Pistes keeps "All" + visible Filter chips (one dimension, and the chips are the colour legend, D191). Lifts holds three dimensions in ONE row of the same height: a toggle chip (Closest first) and two dropdown Filter chips (Type, Sector) with multi-select library Menus (`lift-list.md`). Both are library Filter chips in `.kit-filter-row` / `.kit-diff-filter`; neither grows the header. The Weather tab's hour by hour card gains a Summit | Valley switch in its head (`hour-table.md`, XS Connected buttons).
