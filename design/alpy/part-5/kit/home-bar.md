# Home bar: place button and day switch

Proposed DS addition (2 Nov 2026, row 4) · CSS `kit.css` (ROW 4) · screens `hometom`, `place` (behind the sheet) · states `review/row4-states.html` · parts `review/row4-kit.html`, `renders/row4-kit@2x.png`.
Why: Home is the start tab (D139). Its top answers two questions before any content: where am I staying (the brief picks areas within reach of it, D233) and which day am I looking at. Both are library controls; the kit only places them.

## Place button (`.alpy-button.alpy-button--text.alpy-button--m.kit-place-button`)
```html
<header class="alpy-top-app-bar kit-top-app-bar--fixed">
  <div class="alpy-top-app-bar__row">
    <button class="alpy-button alpy-button--text alpy-button--m kit-place-button" aria-label="Your stay: Kaltenbach. Change where you stay">
      <span class="alpy-icon alpy-icon--location-on"></span>Kaltenbach<span class="alpy-icon alpy-icon--arrow-drop-down"></span></button>
  </div>
</header>
```
| Part | Size | Token |
| --- | --- | --- |
| Top app bar | library Small, pinned (`kit-top-app-bar--fixed`, row 2), page colour at rest, `.is-scrolled` once scrolled; no title, no trailing actions | `background` |
| Button | library Text button M (56 high, Title/Medium), padding 0 12 so the pin sits on the 16 dp page edge (row padding 4 + 12), gap 6 | label `alpy-title` |
| Leading icon | `location-on` 24 | `alpy-title` |
| Trailing icon | `arrow-drop-down` 24, 4 closer to the label | `on-surface-variant` |

| State | Look |
| --- | --- |
| Enabled | as above |
| Hovered / pressed | library Text button state layer 8 % / 10 %, full pill |
| Focused | library focus ring (3 dp, 2 dp outside) |
| Disabled | not used (the stay can always be changed) |
Tap = the place sheet (`place`, `brief-sheet.md`). Accessible name says what it is and what it does: "Your stay: Kaltenbach. Change where you stay". Long names ellipsize at the content width (Text button max width = content width).

## Day switch (`.kit-map-control.kit-map-control--compact.kit-map-control--static.kit-map-control--fill`)
The Map tab's Today | Tomorrow pill (`map-controls.md`, D167, D168) in the page flow: the same kind of choice uses the same element everywhere. Library Button group with Connected buttons XS inside a white pill.
```html
<div class="kit-map-control kit-map-control--compact kit-map-control--static kit-map-control--fill">
  <div class="alpy-button-group" role="radiogroup" aria-label="Day">
    <button class="alpy-connected-button" role="radio" aria-checked="false"><span class="alpy-icon alpy-icon--check alpy-connected-button__check"></span>Today</button>
    <button class="alpy-connected-button is-selected" role="radio" aria-checked="true"><span class="alpy-icon alpy-icon--check alpy-connected-button__check"></span>Tomorrow</button>
  </div>
</div>
```
| Part | Size | Token |
| --- | --- | --- |
| Pill | full content width (`--fill`), padding 4, corner full, Elevation/1 on the page (`--static`; the map keeps Elevation/2) | `surface-container-lowest` |
| Halves | two equal Connected buttons XS (32 visible, 48 dp target via an 8 dp hit area above and below), Label/Medium | unselected: transparent, `on-surface-variant`; selected: `secondary` / `on-secondary` with the check |
| Spacing | first element of the scroll, 16 to the card under it | |

| State | Look |
| --- | --- |
| Selected | `secondary` fill + check (shape + tone + icon, never colour alone) |
| Unselected | white (no grey tonal fill, D219) |
| Hovered / pressed | 8 % / 10 % state layer on the unselected half |
| Focused | 3 dp focus ring, 2 dp outside the half |
| Disabled | `state-disabled-content` label (not used on Home: both days always exist) |
`role="radiogroup"`, arrow keys move. Today = Home Today (`hometoday`, row 5); Tomorrow = this screen. Default after 19:00: Tomorrow (the brief is the news); from the 06:30 note: Today (row 5).

Compose: `TopAppBar(title = {}, navigationIcon = { TextButton(onClick) { Icon; Text; Icon } })`; day switch `Row(Modifier.fillMaxWidth().background(surfaceContainerLowest, CircleShape).padding(4.dp)) { ToggleButton(...) x2 with ButtonGroupDefaults.connected…Shapes(), weight(1f) }`. iOS: a plain toolbar button with the pin and a chevron; the day switch as a two-segment `Picker(.segmented)` restyled to the white pill (same states).

## Page rhythm on Home and in the brief (`.kit-home-section`, `.kit-scroll--over-action`)
Sections are a head (`kit-section-head`, Title/Medium + optional Freshness line) and their card, 12 apart; 24 between sections (proximity, as the row 2 tab pages). The brief has no navigation bar: its one action ("Share with your group", Filled M) sits in the fixed `kit-action-bar` (fade from the page colour, 16 above the gesture inset) and the scroll ends above it (`--over-action`). Home order (D148): day switch · top pick card · "Tomorrow in your areas" · "Maps" (tiles last).

## Changed 4 Nov 2026 (D251)
Home order unchanged, but the tiles section has no visible head any more ("Maps" is only the section's accessible name), and "Tomorrow in your areas" rows are one line (see `top-pick-card.md`, `map-tile.md`).


## Changed 12 Nov (D380): scroll behaviour
See `kit/scroll-behaviour.md`: the bottom nav bar and the brief's Share bar are sticky; Home's place bar and the ski area page's Back and favourite scroll away with the page.
