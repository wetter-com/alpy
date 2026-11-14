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
| Selected | `.is-selected` | the dark card (D311, see "Dark card" below; Fix 2, 8 Nov: was a 2 dp `secondary` ring + Elevation/4, and no name), z above the others, its name under it (prominent label, D300); opens the area sheet |
| Dimmed | `.is-dimmed` | 38 %; not used on the Map tab (row 1: labels showed through and the dark top pick turned grey), kept for dense clusters |
| Disabled | – | not used (a missing score is the `--none` variant) |

## Accessibility
- Touch target 48 × 48 around the body (the SDK hit area), even when the body is smaller.
- Accessible name: area, "your area" if hearted, "day score 8.2", best window ("great 09 to 12"); top pick starts with "Top pick tomorrow".
- Colour never alone: number + bar height. Number 10.5:1 (white) and 13.4:1 (top pick).

Compose: a `Surface(shape = RoundedCornerShape(12.dp), shadowElevation)` with a `Column` (value `Text`, `HourBars`), drawn as a map annotation; top pick wrapped in `AlpyTheme(darkTheme = true)`. iOS: `MKAnnotationView` / SwiftUI `Annotation` with the same layout; top pick in `.environment(\.colorScheme, .dark)`.

## Changed 6 Nov 2026 (D300, D311): names on the map, bars on every marker, selected = dark card

Replaces "Changed 4 Nov 2026 (D251)" (number only) on the map. Erfan: a "7.8" without a name does not say which ski area it is, and the hours should compare at a glance.

| Part | Spec |
| --- | --- |
| Every marker (default, favourite) | White body: number (Data/Small) with the heart for your areas, mini hour bars under it (as before D251). `.kit-score-marker` without modifier |
| Name label (`.kit-score-marker__label`) | The area's short name ("Stubai", not "Stubaier Gletscher"), centred under the pointer tip, 2 dp gap; Label/Small prominent (12/16, 700) in `alpy-title` with a land-colour halo; inside the marker (one target, one accessible name; the label is `aria-hidden`) |
| Dark card (`--top`, D141 look) | Marks the area the sheet shows: the tapped one (`is-selected`), or the top pick while nothing is tapped. Number (Title/Large) and bars only, the name moved out to the map; its label is prominent (Title/Small, 14/20, 700). No 2 dp ring (the dark body says "selected"); Elevation/4 |
| No-score marker (`--none`) | Also named; selected = dark card |
| Home map tiles | Unchanged: number-only markers, the top pick with its name inside, no labels (a thumbnail) |
| Base map labels | Towns `slate-500`, country `slate-300`, water `blue-300`: one step lighter than before, so the areas lead |
| Collision | Base map labels under a marker or an area name hide (`build.py hidden_for`, as the map SDK); area names never hide. Compose / map SDK: symbol layer with text-anchor top, allow-overlap false for town labels |

## Number-only variant (`--number`, row 2, 29 Oct): Home tiles only since D300
Piste map: the white body with the number only (no bars, the sheet carries the hours), padding 6 8, 48 dp target (min-height and min-width on the button, the body stays on its anchor). States as above. See `piste-map.md`.

## Changed 4 Nov 2026 (D251): number only, the top pick keeps its bars
The score map was too busy (4 Nov meeting). Every marker except the top pick is now the number-only variant (`kit-score-marker--number`: number + heart for your areas, no hour bars, 48 dp target). The top pick (`--top`) keeps name, number and bars: it is the one answer, and the sheet under it shows the full hour strip. The day comes from the Today | Tomorrow pill on the map, so the bare number still reads as a day score (D159). Applies to `map`, `area`, `mapfirst`, `skipped`, `story1`, `privacy` (story 1 behind the sheet), and the Home map tile snapshots. `build.py` collision boxes: top 88 x 84, number 64 x 48.

## Added 4 Nov 2026 (D251): loading, and the no-score marker in use
- **Loading** `kit-score-marker--number kit-score-marker--loading` (proposed, D251): the number-only marker with a library Skeleton (24 x 12, `kit-skeleton--marker`) where the number goes; the your-area heart stays. While scores load there is no top pick (no dark marker): it appears with the scores. Not interactive while loading (`role="img"`, "Hochzillertal, your area: checking conditions"). Home map tile snapshot follows (same look as a picture).
- **No score yet** (`--none`, existing): used for areas the score does not cover yet (maybe only ~10 big areas first, 4 Nov). Now a button (opens the area sheet with "No day score here yet") and keeps the heart for your areas (`.kit-score-marker--none .kit-score-marker__fav`, 16).
Review: `review/d251-states.html` (B1, B2, B4).

## Changed 12 Nov (D380 (4)): a sign instead of the dash on the no-score map marker
The bare `remove` dash "looks like a bug". Option A (built): a library icon at 20 dp in the number's place, in the marker's ink (`on-surface-variant` on the white body; `on-surface` on the selected dark card; both well over 3:1): `calendar-today` = closed for the season (it opens on a date, which the sheet names), `schedule` = no day score yet (no report, or the forecast is not in). Shape, pointer, the name label and the your-area heart stay; the accessible names already say it in words. Applied to every map marker and map tile picture with `kit-score-marker--none` (offseason, noscore, rows 4, 5, 6, 8 states and kits, kit.html; class `kv-marker-sign`, kit-visual 25b) by `d368_f.py` (step markers); the kind comes from the marker's (or its tile's) name: "closed" = off season. Not touched: Day score pills with a dash (kit.html "No forecast for tomorrow yet"): not map markers. Option B (board only, `review/d380-marker-b-*.html`): a word in the marker ("From 20 Nov", "Closed", "No score"); wider, a marker near the edge clips.

## Changed 12 Nov (D381 (3)): a word, not an icon (option B); never clipped
- The no-score map marker says it in a word in the number's place (`kv-marker-word`, Label/Small prominent 12/16 700, the marker's ink: `on-surface-variant`, `on-surface` on the selected dark card): off season "From 20 Nov" (the first lift day from the map data, day and short month); closed while the date is not out "Closed"; no score for any other reason (no report, forecast not in) "No score yet". Option A's icons and the `kv-marker-sign` rule are gone. The accessible name stays the full sentence; the word is `aria-hidden`.
- Edge rule (holds for every marker; built on the no-score markers, the only ones wide enough to reach the edge): the body keeps inside the frame's 8 dp margin and grows inward; the pointer and the name label stay on the location (as a real map would pan the marker into view). `kv-marker--end` (right edge) / `kv-marker--start` (left edge), kit-visual 25b: the body is aligned to the 8 dp margin, the pointer and the label are placed at `--x` with `calc()`, exact. `d368_f.py` sets the class from the anchor and an estimated body width (it only decides whether the rule applies). Android: clamp the marker view's x to [8 dp, width - 8 dp - body width] and draw the pointer at the anchor.
- Example: Kitzbühel at x 319 on a 360 frame, "From 20 Nov" plus the heart: the body ends at 352, the pointer stays at 319.

## Changed 12 Nov (QA fix round; kit-visual 26b, d368_f.py, d368_g.py)
- The no-score word ("From 20 Nov", "Closed", "No score yet") is ink (on-surface, 7:1; key data) in Label/Small (not the prominent weight), so it stays quieter than a score without a lighter colour (QA 2 M6).
- The Home map tile's off-season markers say the opening date too ("From 20 Nov", "From 4 Dec") when the screen knows it; "Closed" only while no date is out (QA 2 M7, D381 (3)).
- No body covers another body, heart or name (D381 "never clipped"; QA 2 M4, M5). The mock maps move Kitzbühel and Spitzingsee on the off-season and no-score maps and in the off-season Home tile; the real map keeps bodies apart by zoom or clustering (Muhammad).
