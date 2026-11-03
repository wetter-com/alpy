# Map controls

Proposed DS addition · CSS `kit.css` (Map bar, kit icon) · gallery `kit.html` (section "Map bar", crop `renders/layer-switch@2x.png`) · used on `mapfirst`, `skipped`, Map tab.

## Chosen (D168): day pill top left + layer pill at the right edge, two separate elements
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

