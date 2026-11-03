# Score marker

Proposed DS addition · CSS `kit.css` (SCORE MARKER) · gallery `kit.html`.
Why: the map's main element. White marker with the day score and the hourly intensity bars for the lift hours; top pick dark with its name (D141, D144, D157). No mountain icon, no "Day score" label on the marker (D159), the bars make it read as a day, not a venue rating.

```html
<div class="kit-score-marker" style="--x: 214px; --y: 318px" role="button" aria-label="Hochzillertal, your area, day score 8.2, great 09 to 12">
  <div class="kit-score-marker__body">
    <span class="kit-score-marker__value">8.2<span class="alpy-icon alpy-icon--favorite-filled kit-score-marker__fav"></span></span>
    <span class="kit-hour-bars"><i class="kit-hour-bars__bar kit-hour-bars__bar--good"></i>…</span>
  </div>
</div>
```
`--x`, `--y`: the anchor (pointer tip) in map coordinates, set by the map SDK. On story 1 the markers are `role="img"` (not interactive).

## Anatomy
| Part | Size | Token |
| --- | --- | --- |
| Body | min width 40, padding 4 8 8, gap 4, corner medium 12 | `surface-container-lowest`, Elevation/2 |
| Pointer | 12 × 6 triangle, centred | same as body |
| Value | Data/Small 16, line 20, tabular | `alpy-title` (10.5:1) |
| Heart (your area) | 16 | `--kit-favourite` (`alpy-eyebrow`) |
| Name (top pick, selected) | Label/Small Prominent 12 | `on-surface-variant` |
| Hourly bars | 9 bars (08 to 16) × 4 wide, gap 2, height 12 / 8 / 4 | `--kit-score-*` (see `hour-bars.md`) |

## Variants
| Variant | Class | Look |
| --- | --- | --- |
| Default | – | white body, number, bars |
| Your area | heart in the value | as default + heart |
| Top pick | `--top`, body `data-theme="dark"` | Dark roles: `surface-container-lowest` Dark `#142636`, number Title/Large `on-surface` Dark, name on top, padding 6 12 8, corner large 16, Elevation/4. Bars in Dark score colours |
| No score | `--none` | no number, no bar (D137): `remove` icon 20 `on-surface-variant`; label "No day score yet" in the accessible name |
| Other ski area | `.kit-map-dot` | 12 dp dot, no number (D127) |

## States
| State | Class | Change |
| --- | --- | --- |
| Hovered | `.is-hovered`, `:hover` | state layer 8 % on the body |
| Pressed | `.is-pressed`, `:active` | state layer 10 % |
| Focused | `.is-focused`, `:focus-visible` | 3 dp focus ring, 2 dp outside the body |
| Selected | `.is-selected` | 2 dp `secondary` ring + Elevation/4, z above the others; opens the area sheet. Name only when it fits without collision; on `area` the sheet names the area (row 1) |
| Dimmed | `.is-dimmed` | 38 %; not used on the Map tab (row 1: labels showed through and the dark top pick turned grey), kept for dense clusters |
| Disabled | – | not used (a missing score is the `--none` variant) |

## Accessibility
- Touch target 48 × 48 around the body (the SDK hit area), even when the body is smaller.
- Accessible name: area, "your area" if hearted, "day score 8.2", best window ("great 09 to 12"); top pick starts with "Top pick tomorrow".
- Colour never alone: number + bar height. Number 10.5:1 (white) and 13.4:1 (top pick).

Compose: a `Surface(shape = RoundedCornerShape(12.dp), shadowElevation)` with a `Column` (value `Text`, `HourBars`), drawn as a map annotation; top pick wrapped in `AlpyTheme(darkTheme = true)`. iOS: `MKAnnotationView` / SwiftUI `Annotation` with the same layout; top pick in `.environment(\.colorScheme, .dark)`.

## Number-only variant (`--number`, row 2, 29 Oct)
Piste map: the white body with the number only (no bars, the sheet carries the hours), padding 6 8, 48 dp target (min-height and min-width on the button, the body stays on its anchor). States as above. See `piste-map.md`.
