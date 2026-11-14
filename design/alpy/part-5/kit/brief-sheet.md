# Form sheet, place list (single choice), brief previews, brief schedule

Proposed DS addition (1 Nov 2026, row 3; rework 1 Nov after D213, D214; round 3, 2 Nov, after D219 to D221; round 4, 2 Nov, after D222, D223; round 5, 2 Nov, after D224 to D225) · CSS `kit.css` (ROW 3 · SKI BRIEF ACTIVATION) · screens `stay`, `optin` · states `review/row3-states.html`, `renders/row3-states@2x.png`; round 3 comparison kept as history (not regenerated): `review/stay-alt.html`, `renders/stay-alt@2x.png`; opt-in: variant B is the screen (`optin`, D224); variant A is rejected, history only: `review/optin-a.html`, `renders/optin-a@2x.png` (`review/optin-b.html` = the round 4 review copy of B); new kit parts at a glance: `review/row3-kit.html`, `renders/row3-kit@2x.png`.
Why: the ski brief is activated from the ski area page in two short steps (22 Oct part 1: stay asked only now; D38: one opt-in). Both are one modal sheet over the page, so the user never loses the area they were looking at.

## Form sheet (`.alpy-bottom-sheet.alpy-bottom-sheet--modal.kit-form-sheet`)
The library modal Bottom sheet (corners 28, Elevation/4) on **white** (`surface-container-lowest`), like every Alpy sheet: story, privacy, map and 3D map sheets (D214: one sheet colour for the product). The library default (`surface-container-low`) moves to white at the finish step (DS change with the kit). The elements inside are white too, calm and unfocused, set apart by thin outlines (D219), with ONE raised element, the library Search bar (Elevation/2, D223); choices are outlined tiles. No grey tonal fills (grey reads as disabled and leaves nothing for a real disabled state), no border wrapping a whole list, no shadows.
```html
<div class="kit-scrim alpy-scrim"></div>
<section class="alpy-bottom-sheet alpy-bottom-sheet--modal kit-form-sheet" role="dialog" aria-modal="true" aria-labelledby="t">
  <div class="alpy-bottom-sheet__handle"></div>
  <header class="kit-form-sheet__header"><h2 class="kit-form-sheet__title" id="t">Where are you staying?</h2><p class="kit-form-sheet__body">So your brief picks areas within reach.</p></header>
  <div class="kit-form-sheet__content"> search bar (--outlined) · Use my location · place list </div>
  <div class="kit-form-sheet__actions"><button class="alpy-button alpy-button--filled alpy-button--m">Continue</button></div>
</section>
```
| Part | Size | Token |
| --- | --- | --- |
| Page behind (`.kit-behind`) | the screen as it was, inert, under `scrim` | |
| Sheet | full width, padding 0 24 48 (gesture bar clear, D86) | `surface-container-lowest`, Elevation/4 |
| Handle | only on a sheet that can be dragged and dismissed (`stay`, like the map sheets): library handle 48 + 4 | `on-surface-variant` |
| `--decision` (`optin`) | no handle, like the privacy sheet (a decision with its own two buttons): top padding 32 | |
| Title | Headline/Small, balanced wrap | `alpy-title` |
| Header with spot (`__header--spot`) | title left, one library spot 64 right, centred (as on the brief card) | |
| Body | one line max, Body/Large, 8 under the title | `alpy-on-surface-secondary` |
| Content | 24 under the header, column gap 12 | |
| Section label | `kit-section-label`, 12 extra above | `on-surface-variant` |
| Actions | 32 above (proximity: the action belongs to the whole form), Filled M full width, optional Text button under it (gap 4) | library Button |
| `--full` | top 16 under the status bar (search focused, keyboard up); content grows, actions stay at the bottom | |
| Empty state in it (`.kit-empty-state--sheet`) | library Empty state at content width, spot 216 wide | |

## Content groups (`.kit-form-sheet__content--grouped` + `.kit-form-sheet__group`, D223: proximity)
Group 1 (`--find`): Search bar + "Use my location", **16** apart (D225: near, never touching). Group 2: section label + its tiles (or the Empty state), 8 inside. **32** between groups (round 5; was 24), so 16 inside < 32 between keeps the find group one unit (offline banner = its own group on top). The action keeps 32 above.

## Search bar on a sheet (library `.alpy-search-bar`, no modifier, D223)
The library Search bar as it is: white, Elevation/2, full pill, 56. On the white sheet it is the ONE raised element: the main way in. Everything else stays flat (thin outlines). Focused or typed: the library focus ring over the same elevation; typed shows the clear Icon button.
Retired: `kit-search-bar--tonal` (D219), `kit-search-bar--outlined` (round 3; its CSS stays only for the history file `review/stay-alt.html`).

Gesture bar over the sheet: `.kit-gesture-bar--over-sheet` (z 35). Behaviour: `stay` is dismissable (handle drag, scrim tap, Back); `optin` closes with "Not now", scrim tap or Back (Back returns to `stay`); neither while Android's own dialog is up. Step 2 (`optin`) replaces the content in the same sheet; Back returns to step 1. The one Filled action uses the library disabled state until the form can go on.
Compose: `ModalBottomSheet(containerColor = surfaceContainerLowest, dragHandle = if (decision) null else { BottomSheetDefaults.DragHandle() }) { Column(Modifier.padding(horizontal = 24.dp).navigationBarsPadding()) }`; `--full` = `skipPartiallyExpanded` + `imePadding()`. iOS: `.sheet` with `.presentationDetents([.medium, .large])`, `.large` while searching.

## "Use my location" (`.alpy-button.alpy-button--filled.alpy-button--s.kit-button--start`, D227)
The library Filled button, size S (40, 48 dp target), icon `my-location`, blue action colour, hugging its label, 16 under the search bar (one group). No new button type: the round 5 navy variant (`kit-button--secondary`) is withdrawn (D227). M3 sets lower emphasis by button type, not by a second Filled colour, and the library already has Filled, Elevated, Outlined and Text.
Hierarchy: "Continue" is the main action (Filled L, full width, bottom) and stays disabled until a place is picked, so while nothing is picked the small location button is the one live action; once a tile is picked, Continue takes over. Size, width and position keep them apart. States: the library Filled ones.

## Place choice, single (`.kit-area-list.kit-place-list.kit-place-list--choice` + tiles `.kit-area-card.kit-area-card--glyph.kit-area-card--single.kit-area-card--row`, D223)
Flat white tiles with a thin outline, 8 apart, under their label. No radios: the tile is the radio, the selected tile carries the mark.
```html
<div class="kit-form-sheet__group">
  <h3 class="kit-section-label">Near Hochzillertal</h3>
  <ul class="kit-area-list kit-place-list kit-place-list--choice" role="radiogroup" aria-label="Where you stay">
    <li><button class="kit-area-card kit-area-card--glyph kit-area-card--single kit-area-card--row is-selected" role="radio" aria-checked="true" aria-label="Kaltenbach, Zillertal, Tyrol">
      <span class="kit-area-card__glyph"><span class="alpy-icon alpy-icon--location-on"></span></span>
      <span class="kit-area-card__text"><span class="kit-area-card__name">Kaltenbach</span><span class="kit-area-card__meta">Zillertal, Tyrol</span></span>
      <span class="kit-select-mark" aria-hidden="true"><span class="alpy-icon alpy-icon--check"></span></span>
    </button></li>
    <li> … (unselected: no mark) </li>
  </ul>
</div>
```
| Part | Size | Token |
| --- | --- | --- |
| List | content width, gap 8, 8 under the label | |
| Tile | min 72, padding 12 16, corner large 16, gap 16, no shadow | `surface-container-lowest`, outline 1 dp `outline-variant` (inset) |
| Glyph | 40 disc, `location-on` 20 (as `areas-a`, D170) | `surface-container-low`, `on-surface-variant` |
| Name / meta | Title/Medium / Body/Medium, ellipsis | `alpy-title` / `alpy-on-surface-secondary` |
| Selection mark (`.kit-select-mark`) | 24 disc, `check` 18, only on the selected tile; drawn only | `secondary`, `on-secondary` |

| State | Look |
| --- | --- |
| Enabled | white tile, hairline outline, tinted glyph disc, nothing at the end |
| Selected | 2 dp `secondary` outline, glyph disc `secondary` with the pin `on-secondary`, the check mark at the end |
| Hovered / pressed / focused | 8 % / 10 % state layer over the tile, focus ring (from `kit-area-card`) |
| Disabled | content 38 % (`alpy-state-disabled-content`), outline and glyph ring `alpy-state-disabled-container`, no mark, no state layer, not focusable; the meta line gives the reason ("Too far from Hochzillertal") |
`role="radio"` in a `radiogroup`; arrow keys move the choice (Compose: `Modifier.selectable(role = Role.RadioButton)` on an `OutlinedCard`, `selectableGroup()` on the column). "Your location" leads the meta line of a place found by location; only the village is stored.
Retired: the divided list with radios (round 3, D223), `kit-area-card--tonal` (D219). `kit-place-list--tiles` + radios stay only for the history file.

## Brief previews (`.kit-brief-previews`): RETIRED in round 5 (D224: the opt-in is variant B). Kept for the record of round 3; CSS stays until the finish step drops it.
Was: opt-in sheet, D220: show, do not tell.
What arrives, shown as the real notifications, before any permission is asked. No prose, no rail, no inner card. Not interactive.
```html
<ul class="kit-brief-previews" aria-label="What you get">
  <li class="kit-brief-previews__item">
    <p class="kit-brief-previews__when"><span class="alpy-icon alpy-icon--dark-mode"></span><b class="kit-brief-previews__time">19:00</b>Every evening</p>
    <div class="kit-notification kit-notification--inline" role="img" aria-label="A notification at 19:00, for example: …"> header (app badge + "Alpy · 19:00"), title, body </div>
  </li>
  <li class="kit-brief-previews__item"> sunrise · 06:30 Only if conditions change · notification </li>
</ul>
```
| Part | Size | Token |
| --- | --- | --- |
| List | 16 under the header, items gap 12 | |
| Time label (tiny) | icon 18 (`dark-mode` at 19:00, `sunrise` at 06:30), gap 8; Label/Medium, time tabular; 4 above its notification (proximity) | icon and words `on-surface-variant`, time `alpy-title` |
| Notification preview | the story 1 part (`kit-notification`, `notification-preview.md`) as `--inline`: white, 1 dp outline, corner large 16, padding 8 16, no shadow, no chevron; header 20 ("Alpy · 19:00"), title one line (ellipsis), body | `surface-container-lowest`, `outline-variant`, `on-surface`, `alpy-on-surface-secondary` |
| Actions | 24 under the previews (the previews already explain; the sheet stays at 500) | |
Copy: "19:00 Every evening" + "Hintertux: great ski day tomorrow, 9.0" / "Best from 08 to 13. Skip Zillertal Arena." (story 1; the real one names tomorrow's top pick within reach of the stay); "06:30 Only if conditions change" + "Hintertux: strong wind from 10:00" / "Ski before 10, or go to Hochzillertal." (a concrete overnight change in plain words, no bare numbers). No Freshness line: brief content (D11). Height: the sheet is 500 dp (as before).
Retired: the schedule card (D213), the timeline rows with a rail and prose lines (`kit-brief-moments`, D220).

## Brief schedule, compact (`.kit-brief-schedule`, brief card on)
No card; rows gap 8: icon 20 (`dark-mode`, `sunrise`), time Title/Small tabular, what Body/Medium on one baseline. Tokens `on-surface-variant`, `alpy-title`, `alpy-on-surface-secondary`. Copy: "19:00 Every evening", "06:30 Only if conditions change" (D221: plain words, no "score").

## Android notification permission dialog
Drawn by Android (13+), not built; shown with the library Dialog `--icon` (`notifications`) as in row 2 (`.kit-system-dialog`), here over the sheet (`.kit-scrim--over-sheet`, `.kit-system-dialog--top`). Asked once, right after "Turn on my ski brief". Android 12 and older: no dialog.

iOS: the same sheet; the system alert for notifications follows the same button. No rethink needed.


**Too far, one rule (QA row 3):** a search match outside reach shows as a disabled row with the reason ("Too far from Hochzillertal") when other rows match; when nothing within reach matches, the Empty state says it ("Cortina is too far from Hochzillertal").

## Opt-in sheet = variant B (`.kit-optin`, `optin`, round 5, D224)
Erfan chose B (D224: "two different labels for 19 and 6:30 on the illustration"). Same decision sheet (white, no handle, 32 top), height 488 (≤ 500).
```html
<section class="alpy-bottom-sheet alpy-bottom-sheet--modal kit-form-sheet kit-form-sheet--decision kit-optin" role="dialog" aria-modal="true" aria-labelledby="oi-title">
  <div class="kit-optin__hero kit-optin__hero--spot">
    <img class="kit-optin__spot" src="…/spot-evening-brief-light.svg" alt="">
    <span class="kit-art-badge kit-optin__badge" style="--x: 0px; --y: 64px"><span class="alpy-icon alpy-icon--dark-mode"></span><b>19:00</b><span>every evening</span></span>
    <span class="kit-art-badge kit-optin__badge" style="--x: 88px; --y: 128px"><span class="alpy-icon alpy-icon--sunrise"></span><b>06:30</b><span>only if conditions change</span></span>
  </div>
  <div class="kit-optin__text"><h2 class="kit-form-sheet__title" id="oi-title">Know tonight where to ski tomorrow</h2><p class="kit-form-sheet__body">For your stay in Kaltenbach.</p></div>
  <div class="kit-form-sheet__actions"> Filled M "Turn on my ski brief" · Text "Not now" </div>
</section>
```
| Part | Size | Token |
| --- | --- | --- |
| Hero (`--spot`) | 168 high; library `spot-evening-brief` 168 wide, centred; frameless (no panel) | |
| Time labels | the story 2 art badge (`kit-art-badge`, not interactive), icon 18 (`dark-mode` 19:00, `sunrise` 06:30), gap 6; time Label/Large tabular, words Label/Small | time `alpy-title`, words `alpy-on-surface-secondary` |
| Text | 24 under the hero (r6: 32, D327 #3, kit-visual section 12: more air under the art and its labels): title Headline/Small + one line Body/Large, 8 apart; 24 above the actions | `alpy-title`, `alpy-on-surface-secondary` |
| Actions | Filled M "Turn on my ski brief" (the one main action) + Text "Not now", gap 4 | library Button |
Copy: headline = the brand promise (story 1), line = whose brief it is (the stay from step 1). The two labels say what arrives and when; no notification previews, no prose (D222). States: `review/row3-states.html` (notification dialog over the sheet, activation fails).

## Opt-in variants (round 4): history
| Variant | Status | Hero (`.kit-optin__hero`) | Copy |
| --- | --- | --- | --- |
| A · show the thing (`--notif`) | **REJECTED (D224)**; history only, `review/optin-a.html`. `--notif` CSS stays until the finish step drops it | 168 high, frameless: the brief card's splash glow on the sheet, spot 96 top right, the 19:00 notification over it | "Tomorrow's top pick, every evening at 19:00" / "At 06:30 only if conditions change." |
| B · show the rhythm (`--spot`) | **CHOSEN (D224)**: the `optin` screen (section above) | as above | "Know tonight where to ski tomorrow" / "For your stay in Kaltenbach." |
