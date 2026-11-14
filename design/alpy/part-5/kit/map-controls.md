# Map controls

Proposed DS addition · CSS `kit.css` (Map bar, kit icon) · gallery `kit.html` (section "Map bar", crop `renders/layer-switch@2x.png`) · used on `mapfirst`, `skipped`, Map tab.

## Changed 6 Nov 2026 (D280, D281, QA fixes): controls at the bottom, on the sheet's top edge

Rahul (CPO, via Erfan): the day switch must sit on top of the bottom sheet so the thumb reaches it; the other map controls follow. **This section is current; the sections below keep the older top layout for history (their sizes are replaced).**

Used on: `map`, `area`, `mapfirst`, `skipped`, `noscore`, `offseason` (Map tab) and `sun3d` (3D map, also from Last lift home), with their states pages.

| Part | Spec |
| --- | --- |
| Dock (`.kit-map-dock`) | One row 12 dp above the map sheet's top edge, 16 dp side margins, items centred on one line. Anchored to the sheet: it moves with the sheet. z: dock 9, sheet 10, nav 11, modal 14 |
| Start | Day pill (`kit-map-control--compact`, library Connected buttons XS), 40 dp tall, unchanged |
| End | Layer / mode switch (`kit-map-layer-pill`), **horizontal**: two 40 x 32 dp buttons, 8 dp apart, 4 dp padding = 96 x 40 dp pill; touch targets 48 x 48 dp, never overlapping. Selected = `secondary` / `on-secondary`. Compose: `Row(Modifier.selectableGroup())` of two `selectable` icon buttons sized 40 x 32 with `minimumInteractiveComponentSize()` |
| 3D tools | Compass and "What's on the map" stack above the switch, centred on its end button (right inset 4 dp), 40 dp circles (M3 small FAB size; D281, were 48), 20 dp icons, 48 dp targets, 8 dp apart and 8 dp above the row |

**Behaviour**
- **Sheet travel:** the row follows the sheet up to the half detent (sheet top at 50 % of the screen); past it the row fades out with the sheet's progress (`graphicsLayer { alpha = ... }`) and comes back on the way down. It never rides into the status bar or the top app bar. No map sheet in the designs goes past half today.
- **3D tools:** shown only while the sheet rests at its low detent. When the sheet is raised (a lift or piste selected, the sheet expanded, the Day scores list; class `kit-map-sheet--raised`) they fade out, so they never cover map content such as a closed lift's tag. Map content (pins, tags, labels) keeps 12 dp from the dock and the tools column: the camera's content padding includes them.
- **Modal sheet** (What's on the map) open: the row is hidden.
- **First visit** (`mapfirst`, `skipped`): while the one-time score explainer (`kit-coach`) is open the row is hidden (the explainer sits where the row goes). The explainer closes on its X, a tap on the map or a marker, or a sheet drag; the row then fades in (150 ms). Decided by Erfan (D292, option A, from review/d280-coach-options.html); the one-line explainer was rejected.
- **Labels:** map labels under the row hide, as under markers (`build.py` `hidden_for`).
- **Reading order:** visually above the sheet, so screen readers reach the row first: day pill, switch, (3D tools), then the sheet, then the nav bar. Compose: the row is a traversal group with `traversalIndex = -1f`. (In the HTML reference the dock comes after the sheet in the DOM, only because CSS anchor positioning needs the sheet first.)
- HTML: generators still write the controls at the top; `build.py` (`dock_controls`) moves them into the dock after each frame's sheet; CSS block "D280" in `kit.css` (anchor positioning, Chrome).

## Chosen (D168), placement replaced by D280: day pill top left + layer pill at the right edge, two separate elements
Why: two decisions, two objects, each with all its options visible and the selected one filled. Erfan chose the separate elements over the unified bar (D168): they read as different kinds of choice (day in words, layer in icons) and never grow into one long strip.

### Day pill (`.kit-map-control--compact`)
See "Day pill" below: library Connected button logic at XS with the check, unselected on white. Top 32, left 16, about 190 × 40. German "Heute | Morgen".

### Layer pill (`.kit-map-layer-pill`)
```html
<div class="kit-map-layer-pill" role="radiogroup" aria-label="Map layer">
  <button class="is-selected" role="radio" aria-checked="true" aria-label="Day scores"><span class="alpy-icon kit-icon--day-score"></span></button>
  <button role="radio" aria-checked="false" aria-label="Sun and shade"><span class="alpy-icon alpy-icon--sun"></span></button>
</div>
```
| Part | Size | Token |
| --- | --- | --- |
| Pill | top 32, right 16, padding 4, gap 4, corner full, 48 × 92 (small-FAB width) | `surface-container-lowest`, Elevation/2 |
| Item | 40 circle, icon 20, hit area 48 | unselected transparent, `on-surface-variant` |
| Selected | filled circle (shape + tone) | `secondary` / `on-secondary` (9.9:1) |
| Icons | `kit-icon--day-score` (four hourly bars, new) and the library `sun` | |
States: hovered 8 %, pressed 10 %, focused 3 dp ring 2 dp outside, disabled 38 % (Sun without a sun model, for example off-season). Long-press shows a plain tooltip to the left ("Day scores", "Sun and shade"); TalkBack: "Map layer, Day scores, selected, 1 of 2". Icon-only, so it never changes width in any language.
Map: markers keep 12 dp or more from both controls (no-marker zones 16 to 206 × 32 to 72 and 296 to 344 × 32 to 122; on `mapfirst` the nearest marker, Kitzbühel, sits 30 below the pill). Labels under them hide (label collision, `basemap.md`).
Compose: `Surface(shape = CircleShape, shadowElevation) { Column(Modifier.selectableGroup()) { IconToggleButton(…) } }` with `TooltipBox(PlainTooltip)`. iOS: a vertical capsule of two `Button`s with `.accessibilityAddTraits(.isSelected)`.

## Alternative, not chosen (D168): one map bar (`.kit-map-bar`)
One capsule with [Today | Tomorrow] and the two layer icons, split by a thin divider. Shown in `kit.html` for comparison; CSS kept in `kit.css`. Rejected by Erfan: he prefers separate elements.

## Retired
- Labelled vertical Scores | Sun switch (26 Oct): too big, weak scores glyph, broke in German.
- Single "Sun & shade" Filter chip (D166): showed one option only (D167).

## Kit icon: day score (`.alpy-icon.kit-icon--day-score`)
24 × 24 grid, one colour (`currentColor`), four rounded bars 3.4 wide, heights 11 / 16 / 13 / 7, bottom-aligned at 20. Masked like the library icons (the mask is set in `kit.css`, path relative to it). Use: the day score layer, and anywhere the day score needs an icon. Not a chart icon: it stands for the hourly intensity bars.

## Day pill (standalone, used by the alternative and inside pages) (`.kit-map-control` + library Connected buttons)
```html
<div class="kit-map-control kit-map-control--top-start">
  <div class="alpy-button-group" role="radiogroup" aria-label="Day">
    <button class="alpy-connected-button" role="radio" aria-checked="false">Today</button>
    <button class="alpy-connected-button is-selected" role="radio" aria-checked="true"><span class="alpy-icon alpy-icon--check alpy-connected-button__check"></span>Tomorrow</button>
  </div>
</div>
```
Container: padding 4, corner full, `surface-container-lowest`, Elevation/2, top 32 (status bar + 8), left 16. Changes every score on the map and the sheet.

**Compact variant `.kit-map-control--compact` (used on the Map tab):** the library Connected button logic at XS: 32 high, padding 0 12, gap 4, check 18, Label/Medium, outer corner 16, min width 58. Selected = `secondary` / `on-secondary` with the check (library). Unselected sits on the control's white (transparent, `on-surface-variant`) instead of `secondary-container`, so the map control reads light; hover and pressed use the 8 % / 10 % layers. Control 40 high, about 190 wide; the touch target is 48 (`Modifier.minimumInteractiveComponentSize()`, the extra 4 dp falls outside the pill). Default (S, 40) stays for in-page use.


## Changed 11 Nov (D368, replaces the D280 position)
- The row goes back to the TOP of the map and stays there: 8 dp under the status bar (top 32 dp), day pill at the start, the horizontal score / sun switch at the end (D289 sizes and 48 dp targets kept). On the sheet's edge it jumped with every sheet height (the Map tab vs an area's sheet), 11 Nov design review.
- The 3D map tools (compass, what's on the map) stack under the switch's end, 8 dp apart; they no longer hide when the sheet is raised (they do not cover it any more).
- A fully raised sheet (z 10) passes over the row; a modal sheet and the first-visit explainer still hide it.
- Implementation: build.py still wraps the controls in `.kit-map-dock` (markup unchanged); kit.css block "D368" moves it; build.py hides basemap labels under the row's new boxes.
