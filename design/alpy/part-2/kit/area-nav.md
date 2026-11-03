# In-area navigation bar

Proposed DS addition, approved with row 1 on 29 Oct (D184; moves into the Styleguide and the Figma library with the rest of the kit at the end of the build) (28 Oct 2026, reordered 29 Oct, D172) · CSS `kit.css` (In-area navigation bar) · gallery `kit.html` · screen `page`.
Why: inside a ski area the bottom bar switches to Home · Weather · Lifts · Pistes · 3D map (the 22 Oct part 4 items; order left to right = the page sections top to bottom, D172; 3D map last fits its secondary role, 22 Oct part 3); Home stays so the user can always get out (22 Oct part 4, a conscious Material 3 exception, fallback: a Tab row inside the page).

```html
<div class="kit-nav-inset">
  <nav class="alpy-nav-bar kit-area-nav" aria-label="Hochzillertal">
    <a class="alpy-nav-item" data-to="hometom">…home…Home</a>
    <span class="kit-area-nav__divider" aria-hidden="true"></span>
    <a class="alpy-nav-item" data-to="forecast">…cloud…Weather</a><a class="alpy-nav-item" data-to="lifts">…gondola…Lifts</a><a class="alpy-nav-item" data-to="pistemap">…piste…Pistes</a><a class="alpy-nav-item" data-to="sun3d">…summit…3D map</a>
  </nav>
</div>
```
| Part | Size | Token |
| --- | --- | --- |
| Bar | library Navigation bar, 5 items (the library allows 3 to 5), 64 high, in the nav inset | library |
| Divider | 1 × 32, centred, after Home: Home leaves the area, the four others stay in it | `outline-variant` |
| Icons | Home `home`, Weather `cloud`, Lifts `gondola`, Pistes `piste`, 3D map `summit` (the same icons head the page sections) (line; filled variants do not exist for the last four: selected = indicator + on-secondary-container) | |
| Selected | on the area overview no item is selected (the overview is the area itself); on 3D map, Pistes, Lifts, Weather that item is selected | library |
Accessible name of the bar: the area ("Hochzillertal"), so TalkBack says where the tabs belong. Back (top app bar and system back) returns to the map; Home goes to the Home tab and restores the global bar.
Open: system back from a tab inside the area (to the overview or to the map) and whether it survives an M3 review (Muhammad, part 4). Weather icon: the library has no line weather icon; `cloud` reads as "cloudy" (proposal: add `partly_cloudy_day`).
Compose: `ShortNavigationBar { item(Home); VerticalDivider(Modifier.height(32.dp)); items… }`. iOS: a custom bottom bar (a `TabView` cannot swap items per context cleanly).

Used on (row 2, 29 Oct): `forecast` (Weather selected), `lifts` (Lifts selected), `pistemap` (Pistes selected), `sun3d` (3D map selected); scaffold in `area-tab.md`.
