# Ski area list (Resort tab) · B2a

Proposed DS addition (4 Nov 2026, row 7; direction D246, D248, D250; facts as labelled values D267, D271; layout B2a chosen and finalized D272, D273; finish 5 Nov) · CSS `kit.css` (ROW 7 block: "Resort B2a" and "Row 7 finish"; the retired rows sit in its HISTORY sub-block) · screen `resorts` (full length `review/resorts-full.html`) · states `review/row7-states.html?row=1` (renders/row7-states-1@2x.png) · every part state `review/row7-kit.html?part=1` (renders/row7-kit@2x.png) · gallery `kit.html#row7` · generator `gen_row7.py` (`b2a_row`, `b2a_body`, `b_chips`, `b_strip`, `fav_section`).
Why: the score map as a list with search (D246): what the map lacks (search, a ranked list, today's resort reports, your favourites) built from the approved parts, so the tab reads as the same product as Home, Lifts and the ski area page (D248). B2a: the photo shrinks to the name line, so photo, name and tomorrow's answer are one ordinary list line (nothing floats, nothing empty, D272), and the facts read as labelled values, never three bare numbers (D267, D271).

## Anatomy
```html
<header class="alpy-top-app-bar kit-top-app-bar--fixed kit-top-app-bar--tab">…<h1 class="alpy-top-app-bar__title">Ski areas</h1>…</header>
<main class="kit-scroll">
  <div class="alpy-search-bar kit-search--page" role="search"><span class="alpy-icon alpy-icon--search"></span><span class="alpy-search-bar__placeholder">Search ski areas or villages</span></div>
  <section class="kit-home-section">
    <div class="kit-section-head">
      <h2 class="kit-section-head__title kit-section-head__title--icon"><span class="alpy-icon alpy-icon--favorite-filled"></span>Your favourites</h2>
      <span class="kit-section-head__count kit-section-head__col">Tomorrow</span>
    </div>
    <article class="alpy-card kit-card--page kit-card--list"><div>
      <div class="alpy-list-item alpy-list-item--interactive kit-area-row kit-fav-row kit-fav-row--b2a">
        <span class="kit-fav-row__link" role="link" tabindex="0" aria-label="Hochzillertal: great ski day tomorrow, day score 8.2 (Alpy forecast at 17:00). Resort website today at 16:40: 5 centimetres new snow, 160 centimetres snow depth at the top, 18 of 21 lifts open. Opens the ski area"></span>
        <img class="alpy-list-item__image kit-area-row__image" src="…preview.webp" alt="">
        <span class="alpy-list-item__headline" aria-hidden="true">Hochzillertal</span>
        <span class="kit-day-score kit-day-score--row kit-day-score--great" aria-hidden="true"><span class="kit-day-score__verdict">Great</span><span class="kit-day-score__value">8.2</span></span>
        <span class="kit-area-facts kit-area-facts--stats" aria-hidden="true">
          <span class="kit-area-stat"><span class="kit-area-stat__label">New snow</span><span class="kit-area-stat__value">5 cm</span></span>
          <span class="kit-area-stat"><span class="kit-area-stat__label">Snow depth</span><span class="kit-area-stat__value">160 cm</span></span>
          <span class="kit-area-stat"><span class="kit-area-stat__label">Lifts open</span><span class="kit-area-stat__value">18 of 21</span></span>
        </span>
        <button class="alpy-icon-toggle kit-fav-toggle is-selected" aria-label="Remove Hochzillertal from your favourites"><span class="alpy-icon alpy-icon--favorite-filled kit-icon--favourite"></span></button>
      </div> …
    </div></article>
  </section>
  <section class="kit-home-section">
    <div class="kit-section-head"><h2 class="kit-section-head__title">All 61 ski areas</h2><span class="kit-section-head__count kit-section-head__col">Tomorrow</span></div>
    <div class="kit-filter-row kit-sort-chips" role="radiogroup" aria-label="Sort the ski areas">
      <button class="alpy-chip alpy-chip--filter is-selected" role="radio" aria-checked="true"><span class="alpy-icon alpy-icon--check alpy-chip__check"></span><span class="alpy-icon kit-icon--day-score alpy-chip__lead"></span><span class="alpy-chip__label">Best tomorrow</span></button>
      … Most new snow · Deepest snow · Most lifts open · Nearest …
    </div>
    <article class="alpy-card kit-card--page kit-card--list"><div> … the same rows, ranked … </div></article>
  </section>
</main>
<!-- library Navigation bar, Resort selected; the Profile item carries the nav avatar (kit/nav-avatar.md) -->
```

| Part | Spec |
| --- | --- |
| Tab bar | library Top app bar small + `kit-top-app-bar--tab` (kit/settings-list.md): "Ski areas", title on the 20 edge of the section heads, no Back, page colour at rest |
| Search bar | library Search bar, default (white, Elevation/2, full corner, 56), "Search ski areas or villages", the first thing under the title (the main way in, as on `stay` and `areas-a`) |
| Favourites head `kit-section-head__title--icon` | Title/Medium `alpy-title`, the heart `favorite_filled` 20 in `kit-favourite` before the title (gap 8): the same heart the user taps, so the head says on what basis the areas are there (D267). Right: `kit-section-head__col` "Tomorrow" (Label/Medium `alpy-on-surface-secondary`, right edge on the pills' right edge, `margin-right: 12`): the pills are tomorrow (D159), the values are today's reports |
| Ranked head | "All 61 ski areas", Title/Medium `alpy-title`; right: the same `kit-section-head__col` "Tomorrow" as the favourites head (final QA Q1, 5 Nov: the pills are tomorrow in EVERY sort, also when "Best tomorrow" is off or scrolled out of the chip row, e.g. Nearest). Left out only when there are no pills (forecast not loading) |
| Sort chips `kit-sort-chips` | ONE row of library Filter chips (32 high, 48 target) in the existing `kit-filter-row` (bleeds to the screen edges, scrolls; the chip cut off at the edge is the cue), 4 above its head (proximity, `margin-top: -4`), 12 above the card. Single-select: one is always on (role radio, the library check replaces the lead icon). Off chips show their lead icon: `kit-icon--day-score` Best tomorrow (default), `fresh_snow` Most new snow, `snow_depth` Deepest snow, `lift` Most lifts open, `my_location` Nearest. A sort without data right now is the library disabled chip |
| Row `kit-fav-row--b2a` | library List item, interactive, as a 3-column grid (`auto | 1fr | auto`), padding 12 top and bottom (library side padding 16), column gap 12, row gap 12. Line 1 (centred): photo, name, pill. Line 2: the labelled values strip from the photo's left edge across the full row, the heart at its end. Height 112 (12 + 40 + 12 + 36 + 12). White on the page card, library inset dividers between rows. No chevron: the photo and the whole-row ripple say "opens" |
| Photo `kit-area-row__image` | library leading image (`.alpy-list-item__image`, corner small) at 40 × 40 (`--alpy-size-container-s`, the M3 list avatar size); the pill (32) sits 4 inside its top and bottom edges. PLACEHOLDER photos (below) |
| Name | Title/Medium `alpy-title` (bold list names, D234, D254); wraps once, then an ellipsis (line clamp 2); the name gets 140 dp at 360: every one of the 61 names up to "Stubaier Gletscher" fits; longer ones ("Saalbach Hinterglemm", example) wrap and the photo and pill centre on the two lines |
| Pill | the row day score pill (`kit-day-score--row`, copy C: "Great 8.2", kit/day-score.md), tomorrow, forecast 17:00 |
| Strip `kit-area-facts--stats` | three equal columns (`repeat(3, minmax(0, 1fr))`, gap 8), each `kit-area-stat`: label Label/Small `alpy-on-surface-secondary` over the value Title/Small `on-surface` (tabular). "New snow / 5 cm" (last 24 h, resort website), "Snow depth / 160 cm" (at the top), "Lifts open / 18 of 21" ("of", never "18/21"). The same three on every row (D216). The strip keeps the heart's room on the right (`padding-right: 24 + 16`). Active sort: that column's value in `alpy-title` (`kit-area-stat--active`) |
| Heart `kit-fav-toggle` | library Icon toggle button, standard (40 state layer and on-shape inside a 48 box: `--_size: 48`, inset 4), at the strip's end, its icon under the pill's right edge (margins −6 / −12). Off: `favorite` outline in `on-surface-variant`, "Add Hochzillertal to your favourites". On: `favorite_filled` in `kit-favourite` (`kit-icon--favourite`, the heart of the ski area page and the section head), "Remove Hochzillertal from your favourites". Outline vs filled: never colour alone |
| Row link `kit-fav-row__link` | the row's own target, absolutely stretched over the whole row UNDER the toggle (`z-index` 0; toggle 1), so the toggle is a sibling, never nested in a link. → ski area page (`page`). The visible parts are `aria-hidden`: the link and the toggle carry the names |
| Snackbar | after a heart tap: library Snackbar, single line with action, above the nav bar (`kit-snackbar`): "Added to your favourites" / "Removed from your favourites" + "Undo" (4 s) |
Tokens: `--alpy-title`, `--alpy-on-surface-secondary`, `--md-sys-color-on-surface`, `--md-sys-color-on-surface-variant`, `--kit-favourite`, `--alpy-size-container-s`, `--alpy-size-touch-target`, `--alpy-size-icon`, `--alpy-size-icon-sm`, `--alpy-space-4/6/8/12/16`, `--alpy-type-title-medium/title-small/label-small/label-medium`, `--md-sys-shape-corner-small`. No raw values.

## Behaviour
- Your favourites = the areas you marked with the heart, here or on their page (the same list), best tomorrow first. They stay in the ranked list too (complete list: you see where they rank), with the filled heart.
- A heart tap moves the area in or out of Your favourites at once, with the Snackbar and Undo; the list does not jump (Compose keeps the scroll anchored to the first visible item).
- Removing INSIDE Your favourites (final QA M11, Claude's call): the row stays where it is with its outlined heart while the Snackbar shows (4 s), so Undo has a target and nothing moves under the thumb; when the Snackbar closes (or the user leaves the tab) the row leaves the section and it closes up. Undo fills the heart again and nothing moves. Removing from the ranked list: the favourites section above loses the row at once (it is out of view).
- The list filters in place while typing (no separate search view: the tab IS the list); a village finds its ski area (Kaltenbach → Hochzillertal).
- Sorts only on data we have (D186, D246): Best tomorrow (Alpy day score, areas without a score at the end), Most new snow, Deepest snow, Most lifts open (resort websites; ties keep the best tomorrow first), Nearest (your location while the app is open, D203, + the area's valley station, TouriSpo). The first Nearest tap asks for location (Android dialog); "Don't allow" leaves Best tomorrow on, no error. After a permanent "Don't allow" (Android shows no dialog again, final QA M10): a tap on Nearest shows the library Snackbar "Nearest needs your location" with the action "Settings" (opens Alpy's app settings in Android, `Settings.ACTION_APPLICATION_DETAILS_SETTINGS`); Best tomorrow stays on; the chip stays enabled (the sort is still possible). With Nearest on, the distance takes the FIRST column, "Distance / 3 km" (straight line, no route, no travel time, D246), active, and Snow depth steps out (four columns collide at 360; call to confirm). No crowds (D100), no family-friendly filters (journal 19).
- No healthy Freshness line (D256): source and age are in the row link's spoken label; only stale, directory, broken and offline show a line or a banner.

## Images (4 Nov part 2; PLACEHOLDERS in every frame)
- Production: one preview photo per ski area (61), sourced by Erfan, the focal point (peaks or the main slope) set per photo; served square at 80 / 120 px (2x, 3x) as WebP.
- In these frames: the session stand-in photos (Wikimedia Commons, credits in `kit/webcam.md`) with the row 1 crops and `kit-area-row__image--ridge`, assigned by rank so neighbours differ; Kitzbühel has its own stand-in, the valley photo `webcam-3.jpg` with `kit-area-row__image--village` (final QA V4: it showed the same ridge as Kitzsteinhorn in the "Kitz" search results). They are NOT the areas' photos; this is said in the notes, captions and here, never on the screen.
- No photo yet: the library image slot with the one neutral glyph `resorts` 24 (D170). Loading: the empty slot in its tone; the row is complete without it. Offline: cached photos show, an uncached one shows the no-photo slot.

## States (built: `review/row7-states.html?row=1`, 16 cells; `review/row7-kit.html?part=1`)
| State | Change |
| --- | --- |
| Healthy (main, `resorts`) | as above, Friday 19:40; the same evening values as the approved map and Home: Hintertux Great 9.0, Kitzsteinhorn 8.4, Hochzillertal 8.2, Kitzbühel 7.8, Stubaier Gletscher Good 6.1, Spitzingsee Poor 3.4 |
| Search: results | Search bar focused (typed text, Clear; ring inside the bar) ; one section "2 ski areas" with "Tomorrow" over the pills, the same rows with their hearts and their own photos; keyboard not drawn |
| Search: no results | library Empty state `spot-no-results`: "No ski area matches Cortina", one line why, ONE Outlined M "Show all ski areas" |
| Another sort (Most new snow) | the chip selected, the New snow column in `alpy-title` on every row, Your favourites too; the pill stays (tomorrow's answer whatever the sort) and "Tomorrow" over the pills in the ranked head says so (Q1) |
| Nearest: asks for location | the chip pressed, Android's own dialog (not built, drawn as the OS draws it, as on Lifts). After a permanent deny: Snackbar "Nearest needs your location" + "Settings" (M10, not drawn) |
| Nearest: with location | the chip selected (scrolled to the end); "Distance / 3 km" first and active, then New snow, Lifts open |
| No favourites yet | "♥ Your favourites" stays, with ONE quiet line, not interactive (`kit-could-change--pending` look + `kit-hint--fav`, the outline heart in `kit-favourite`): "Tap the heart on a ski area to keep it here."; no column label; every heart below outlined |
| Heart just tapped | the heart fills at once; Snackbar "Added to your favourites" + Undo; next cell: Your favourites holds three, best first. Removed inside Your favourites: the row stays until the Snackbar closes (M11) |
| One area stale | the row keeps its last values and adds ONE line under its strip (`kit-fav-row__fresh`, grid row 3, 8 below the values): `alpy-freshness--degraded` "Website not updated · Thu 16:40", wherever the area is listed. No banner: one area, one line, in its row |
| One area from the directory | TouriSpo fills the strip in the same shape; no live lift status, so the third value says what it is, "Lifts / 57 in total"; fallback line `alpy-freshness--fallback` "Ski area directory · 07:15" |
| Resort websites not loading | caution banner "Snow and lift reports are not loading. Tomorrow's forecast is up to date."; each strip gives way to ONE state line `kit-fav-row__state` (Body/Medium `alpy-on-surface-secondary`, one line): "No snow or lift report today", the heart keeps its place; the three report sorts disabled |
| An area without a forecast | no number, no pill colour (D137): the library trailing text "No forecast yet" in the pill's place (`kit-area-row__noscore`, Label/Medium, 9.9:1); last in its lists |
| Forecast late | degraded banner "Tomorrow's 17:00 forecast is late. This is the one from 11:00."; pills and ranking from the 11:00 run |
| Forecast not loading | the library broken banner with the row 6 copy (its text draws red today, against D239 "red only on the icon": a library fix at the finish step, E8; final QA M4 corrected this line); no pills, no "Tomorrow" label in either head; Best tomorrow disabled, Most new snow selected and its column promoted |
| Offline | offline banner "You're offline. Saved at 18:40." (the age once, the approved shape of rows 4 and 6, final QA M2); search, sort and hearts work on the saved list (hearts sync later); Nearest disabled |
| Photos missing / loading | the glyph slot / the empty slot, the rows complete |
| Row hovered / pressed / focused | library list item state layers 8 % / 10 % over the whole row; focus ring 3 dp inside the row (the card clips outside rings) |
| Heart hovered / pressed / focused | library Icon toggle states on its 40 layer inside the 48 box |
| Chip pressed / focused / disabled | library Filter chip states |
No disabled row (every area opens its page). No error state. Not adopted (D254): the parked D251 states (score loading, "no score yet" coverage, status uncertain).

## Accessibility
Two targets per row: the link ("Hochzillertal: great ski day tomorrow, day score 8.2 (Alpy forecast at 17:00). Resort website today at 16:40: 5 centimetres new snow, 160 centimetres snow depth at the top, 18 of 21 lifts open. Opens the ski area"; stale: "Resort website, last update Thursday at 16:40"; directory: "Ski area directory at 07:15, no live lift status: … 57 lifts in total"; no report: "no snow or lift report today"; no forecast: "no forecast for tomorrow yet"; Nearest adds "3 kilometres away") and the toggle ("Add / Remove Hochzillertal … your favourites", the library toggle's pressed state). The photo is decorative. Chips: `role="radio"` in a `radiogroup` "Sort the ski areas", "Sort: nearest first, uses your location"; disabled chips add "not available right now". Snackbar `role="status"`. Contrast on white: name and active values `alpy-title` 10.5:1, values ink 15.7:1, labels and state line `alpy-on-surface-secondary` 9.9:1, outline heart `on-surface-variant` 6.3:1 (non-text 3:1 met), pill text 7.2:1. Targets: row 112, heart 48, chips 32 in 48, Clear 40 in 48, Snackbar action 40 in the 48 bar (library).

## Compose / iOS
Compose: `LazyColumn { item { SearchBar(…) }; item { SectionHead(icon = Favorite, "Your favourites", trailing = "Tomorrow") }; item { Card { favourites.forEach { AreaRow(it) } } }; item { SectionHead("All 61 ski areas") }; item { LazyRow { sorts.forEach { FilterChip(selected, onClick, leadingIcon = if (selected) Check else it.icon, enabled = it.hasData) } } }; item { Card { ranked.forEach { AreaRow(it) } } } }`. `AreaRow` = `Box { Row(Modifier.fillMaxSize().clickable(onClickLabel = "Open ski area") {…}) {}; Column(Modifier.padding(16.dp, 12.dp)) { Row(verticalAlignment = CenterVertically) { AsyncImage(Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)), contentScale = Crop); Text(name, Modifier.weight(1f), maxLines = 2, overflow = Ellipsis); DayScorePill() }; Spacer(12.dp); Row(verticalAlignment = CenterVertically) { Row(Modifier.weight(1f)) { stats.forEach { Column(Modifier.weight(1f)) { Text(label, labelSmall); Text(value, titleSmall) } } }; IconToggleButton(checked = fav, onCheckedChange = toggle) { Icon(if (fav) FavoriteFilled else Favorite) } } } }` with `Modifier.semantics(mergeDescendants)` on the link part and the toggle outside it; Snackbar via `SnackbarHostState.showSnackbar("Added to your favourites", actionLabel = "Undo")`. iOS: `List` with `.searchable` (filters in place), `Section`s with a custom header (heart + title + "Tomorrow"), the chips as a horizontal `ScrollView` of capsule `Toggle`s (single selection), rows as `NavigationLink` with the heart as a separate `Button` (`.buttonStyle(.borderless)` so it does not fire the row), no disclosure indicator; the undo as a toast-style overlay (iOS has no Snackbar: same copy, same 4 s).

## Open calls (to confirm)
- Nearest: Snow depth steps out while Nearest is on (four columns collide at 360). Alternative: drop Lifts open instead.
- "0 cm" for no new snow in the strip: kept as the approved B2a renders show it (labelled, so it reads; the same shape as its neighbours, D216, and sortable). The words "No new snow" belonged to the retired one-line facts row (final QA M13 corrected the reference).
- Today's reports next to tomorrow's pill (D250 E1, final QA Q1 part 2 = E1): "Tomorrow" now sits over the pills in both heads (Q1 part 1, built). The strip labels still do not say "today": at 19:40 "Lifts open 18 of 21" reads as now, though the lifts are closed. Option: the third label "Lifts today" (fits the column at Label/Small; the directory variant stays "Lifts / 57 in total"). Erfan's call: it changes an approved label.
- The promoted sort column (final QA V3): the active column changes from ink to `alpy-title` only (hue at Title/Small), barely visible on the render; the chip says the sort anyway. Options: accept and drop the "promoted column" claim from captions and this spec, or promote by weight. Erfan's call; kept as built.
- "Snow depth" does not say where (final QA M1): the value is the summit depth (spoken "at the top"); the approved piste map shows 160 at the top, 45 in the valley. Option: the label "Snow on top". Erfan's call; kept as built.
- One state line on every row when the reports are not loading (final QA M15): "No snow or lift report today" repeats on all 61 rows under a banner that says it; consistent with the approved row 6 broken rows. Kept as built.
- Areas closed for the season (final QA M18, D274): no Resort row state drawn yet (no number, no bar, the opening date): for row 8 or the finish step.
- One name for the hearted areas app-wide (final QA E2): Resort "Your favourites", Home "Tomorrow in your areas", the map and page accessible names "your area", row 8 (D274, D275) Home's wording "Your areas". Erfan picks one.
- Red body text in the library broken banner (final QA E8): finish step, as rows 5 and 6.
- Missing-score wording across rows (final QA E9): here "No forecast yet", row 8 `noscore` (D275) "Can't judge tomorrow yet" with a reason. Align once row 8's call is answered.
- The list filters in place instead of opening the library Search view (M3): Claude's call.
- Snackbar "Undo" on the iOS port (no native Snackbar).
- Resort tab during a ski day (QA E10, final QA E7): the list always ranks tomorrow; a "Best today" sort until the lifts close is Erfan's call.
- Directory values (TouriSpo snow) and valley station coordinates for Nearest: Rajat.
- Hearts offline: stored on the phone and synced later (assumption).

## Retired (history, CSS in the HISTORY sub-block of kit.css row 7)
The area row with the facts as one line in words (`kit-area-row--facts`, `--img`, `__fav`), its card feet (`kit-card__foot--stack`, `--rule`), the Sort chip with its menu (D267: dropdown rejected), variant A (icons, D271), variant B row spacing, B1, B2, B3 and B2b (D272, D273). Review history: `review/resorts-var-*.html`, `resorts-variants*.html`.

Changelog: 4 Nov rework (D248), states, fix round (preview images). 5 Nov: favourites section, sort chips, labelled values (D267, D271); B2a layout and the heart toggle (D272, D273); finish: every data state rebuilt for B2a (stale and directory lines in the row, state line for no report, Nearest column, disabled chips), the old Resort CSS moved to HISTORY. 5 Nov final QA fix round (`review/row7-final-qa.md`): "Tomorrow" over the pills in the ranked head too (Q1 part 1), Kitzbühel's own stand-in photo (V4), offline banner "Saved at 18:40" (M2), the broken-banner line corrected (M4), Nearest after a permanent deny (M10), removing inside Your favourites (M11), the "0 cm" reference (M13); the open calls above list what waits for Erfan. Backups `before_row7_finalfix/`.

## Changed 8 Nov 2026 (D337 mix, part 3): the snow load on Your favourites
The kit-visual pass puts the snow load on the Your favourites card, its depth from the most new snow among the favourites' rows (5 cm: 12 dp; settled 6 when a row is stale or from the directory, under a data banner, offline; `visual-cap.md` 2c). The card sits 25 dp under its head (the load's room). No favourites yet has no card, so no load and no character (OPEN_CALLS 74).
