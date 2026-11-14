# Marks on the 3D map: content tags, highlights, cabin

Proposed DS addition (29 Oct 2026, round 3; round 4 on 30 Oct after D198, D199; QA fix round the same day) · CSS `kit-map3d.css` (CONTENT) · screen `sun3d`, `review/sun3d-states.html`.
Everything anchored to the terrain is a **content tag that wears its answer** (D193, round 4): its fill says what it means (sun yellow, shade navy, day score band, closed red), a 2 dp white ring lifts it off any terrain, and a pointer marks its point. Icon or number plus a word always carry the meaning too (never colour alone). White, pointerless circles and pills are chrome (`map3d-tools.md`), so the two never mix up. `style="--x; --y"` is the projected point (data); the pointer tip sits on it. A tag that would sit under chrome or the sheet hides (collision, like map labels); tags keep 12 dp from chrome and each other.

## Tag (`.kit-map3d-pin`)
```html
<span class="kit-map3d-pin kit-map3d-pin--sun is-selected" style="--x: 104px; --y: 214px" role="img" aria-label="Kristallhütte, in the sun at 11:00, sun hours shown below">
  <span class="kit-map3d-pin__body"><span class="alpy-icon alpy-icon--sun"></span>Kristallhütte</span></span>
```
| Part | Spec | Token |
| --- | --- | --- |
| Body | 32 high, padding 0 12 0 8, gap 6, corner full; 2 dp ring + Elevation/2 | `--_bg` / `--_on` per variant, ring `--kit-map3d-ring` (white) |
| Pointer | 12 × 6 in the tag colour inside a white 16 × 8 (the ring continues around it) | |
| Icon | 18, the tag's ink | |
| Name | Title/Small | the tag's ink |

| Variant | Fill · ink | Content | Interactive |
| --- | --- | --- | --- |
| `--sun` | `--kit-map3d-sun` · `--kit-map3d-on-sun` (9.6:1) | DS `sun` icon + hut name (D198). Always an ink hairline (`on-surface`, 1 dp) outside the white ring: the edge stays ≥ 3:1 on the yellow sunny terrain (fix round). The tag switches to `--shade` when the hour moves the hut into shade | tap = make it the strip's subject (sheet), camera flies to it |
| `--shade` | `--kit-map3d-shade` · `--kit-map3d-on-shade` (11.9:1) | DS `shade` icon + hut name (D198). The sheet's key shows the same icon on the navy swatch, so the icon is explained on screen (fix round; it can read as a warning sign alone) | same |
| `--score --great/--good/--poor` | `--kit-score-*-container` · `--kit-score-on-*-container` | name line (`kit-piste-mark` 18 + name, Label/Small Prominent) over value Title/Medium tabular + verdict Label/Large ("9.2 Great"); corner medium 12, padding 4 12 4 8. Never an unnamed score | button → piste selected, 48 target |
| `--score --top` | as above | the best piste in view, value Title/Large | button |
| `--closed --flat` | `error-container` · `on-error-container`, icon `error` | two lines (fix round): the lift's name (Label/Small Prominent) over `do_not_disturb_on` 16 + "Closed today" (Label/Medium); padding 4 8, corner medium 12, 44 high, no pointer: it sits on its dashed line. Every mode and selection (lifts are map content, D194); hidden only when the status is unknown. One place for all modes (here 283, 340), chosen clear of hut pins, score pins and the tool column (≥ 12 dp) | **button**, 48 dp target, → lift sheet (closed), `data-to="sun3d-lift-closed"`; selected when its sheet is open |

States: hovered 8 %, pressed 10 % (state layers), focused 3 dp ring 4 dp outside, **selected** (also "followed by the time strip"): an ink ring (`on-surface`, 2 dp) outside the white ring + Elevation/4, on top. No disabled (a piste without a score has no tag, D137).
Retired in round 4: the dark Dark-theme body (D198: not read as content), the hut glyph + coloured "Sun"/"Shade" word, the selected lift tag (the highlighted line + stations and the sheet name the lift; fewer things on the map).
Copy: score tags follow copy system C (`day-score.md`), "9.2 Great". Accessible names: "Kristallhütte, in the sun at 11:00"; "Kristallabfahrt, intermediate: great on this piste tomorrow, day score 9.2. Opens the piste"; "Wimbachexpress, closed today. Opens the lift". No piste numbers anywhere (D191, D192).

## Highlights (SVG overlay)
| Class | Use | Token |
| --- | --- | --- |
| `__sun`, `__sun-wash`, `__shade`, `__terminator` | sun and shade tint at the chosen hour (`sun-map.md`, Colours) | kit tokens |
| `__line-on-top` | stand-in only: the piste inside the sun tint redrawn in its colour (in the app the tint is under the lines) | `alpy-piste-*` |
| `__casing` | under every selection, 12 | `surface-container-lowest` |
| `__lift`, `__station` | selected lift 6, stations r 5 to 6 | `secondary` |
| `__piste-selected--easy/--intermediate/--difficult` | selected piste 6, in its difficulty colour (D191) | `alpy-piste-blue/red/black` |
| `__closed-mute`, `__closed` | closed lift: render line veiled (white 6, 50 %), dashed 2 (4 on, 6 off); every mode (fix round), not when the status is unknown | `on-surface-variant` |
| `__closed-selected` | closed and selected: casing + dashed 4 + stations | `secondary` |
| `__cloud` | clouds by hour | kit tokens |
| `__cable`, `__cable-done`, `__tower` | ride along | `secondary` |

## Cabin (`.kit-map3d-cabin`)
40 disc `secondary` with `gondola` in `on-secondary`, 2 dp white ring, Elevation/2; stays in the middle while the terrain moves.

Compose: view annotations as `Surface(shape = CircleShape, color = fill, border = BorderStroke(2.dp, Color.White), shadowElevation = 2.dp)` with a pointer drawn by a `GenericShape`. iOS: `MapAnnotation`-style SwiftUI views, same fills; no rethink needed.
