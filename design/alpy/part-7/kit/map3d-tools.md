# Map tools (3D map): mode pill, compass, "What's on the map"

Proposed DS addition (29 Oct 2026, round 3 after D193, D194; unchanged in round 4 except the rule's wording) · CSS `kit-map3d.css` (CHROME) · screen `sun3d`.
Why: all fixed controls share one look (white, Elevation/2, no pointer, grey icons) that differs from the content tags on the terrain, which wear their answer in colour and point at their place (D193, `map3d-marks.md`). Icons only on the map, no labelled buttons (the labelled "Map layers" button of round 2 is rejected, D193).

## Layout, current (D280, D281, 6 Nov): on the sheet's top edge

| Part | Position | Size |
| --- | --- | --- |
| Day pill | start of the dock row, 12 dp above the sheet's top edge, left 16 | 40 tall, `map-controls.md` |
| Mode switch (`.kit-map-layer-pill.kit-map3d-mode`) | end of the dock row, right 16 | 96 × 40, horizontal, 40 × 32 buttons, 48 × 48 targets |
| What's on the map | 8 above the switch, centred on its end button | 40 circle, 20 dp icon, 48 target |
| Compass | 8 above "What's on the map" | 40 circle, 20 dp icon, 48 target |

The tools show only while the sheet rests at its low detent; a raised sheet (a lift or piste selected, expanded, Day scores) fades them out. Map content keeps 12 dp from the dock and the tools (camera content padding). Full behaviour: `map-controls.md`, "Changed 6 Nov 2026".

## Layout before D280 (replaced, history: right column under the top app bar)
| Control | Place | Size |
| --- | --- | --- |
| Mode pill (`.kit-map-layer-pill.kit-map3d-mode`) | top 100 (under the top app bar + 12), right 16 | 48 × 92, `map-controls.md` (Day scores, Sun and shade) |
| Compass (`.kit-map3d-tool--compass`) | 8 under the pill (top 200) | 48 circle |
| What's on the map (`.kit-map3d-tool`) | 8 under the compass (top 256) | 48 circle |
Single round controls under the capsule, so they never read as a third mode. Content keeps 12 dp or more from the column (tags are placed or hidden by collision; the "Closed today" tag ends 15 dp left of it).

## Tool (`.kit-map3d-tool`)
```html
<div class="kit-map3d-tools">
  <button class="kit-map3d-tool kit-map3d-tool--compass" style="--heading: -24deg" aria-label="Compass, facing north-west. Tap for north up"><span class="alpy-icon alpy-icon--explore"></span></button>
  <button class="kit-map3d-tool" aria-haspopup="dialog" aria-label="What's on the map"><span class="alpy-icon kit-icon--map-layers"></span></button>
</div>
```
| Part | Spec | Token |
| --- | --- | --- |
| Circle | 40 (D281; was 48), corner full | `surface-container-lowest`, Elevation/2 |
| Icon | 24 | `on-surface-variant` |
States: hovered 8 %, pressed 10 % (pressed while its sheet is open), focused 3 dp ring 2 dp outside, disabled 38 %. Long-press: plain tooltip ("Compass", "What's on the map"). Hidden while riding along and when the view is broken.
Compass: the icon turns with the camera heading (`--heading`, data); tap = north up and flat. The 3D toggle and the lift button of Muhammad's build stay dropped (D190, D187).

## Kit icon "What's on the map" (`.alpy-icon.kit-icon--map-layers`, `assets/icon-map-layers.svg`)
24 grid, one colour, masked like the library icons: the library `layers` glyph (unchanged geometry) with a cut-out gap (r 6.4) bottom right and a filled check badge (r 4.9, check cut out, 1.6 stroke, round caps). Layers = what the map shows, check = choose. Accessible name "What's on the map"; it opens the sheet with the same title (filter chips since round 4, `map3d-sheets.md`). Proposed for the library at the finish step as `layers_check`.

Compose: `Surface(CircleShape, shadowElevation) { IconButton }` in a `Column(spacedBy(8.dp))` anchored above the dock row's end (D280); `TooltipBox(PlainTooltip)`. iOS: round `Button`s with `.background(.white, in: Circle())`, like Apple Maps' controls.
