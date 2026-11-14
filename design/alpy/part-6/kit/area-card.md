# Area select card (and the onboarding form page)

Proposed DS addition · CSS `kit.css` (ONBOARDING FORM PAGE) · gallery `kit.html` · used on `areas`.
Why: "What's your favourite ski area?" (D153) needs a rich, glove-sized multi-select row. The IA's heart chips were shallow; the library List item has no selected card state on the onboarding page (white cards with a soft shadow, D79).

```html
<ul class="kit-area-list">
  <li><button class="kit-area-card is-selected" role="checkbox" aria-checked="true">
    <span class="kit-area-card__text"><span class="kit-area-card__name">Hochzillertal</span><span class="kit-area-card__meta">Zillertal, Austria · 81 km of pistes</span></span>
    <span class="kit-area-card__select"><span class="alpy-icon alpy-icon--favorite"></span><span class="alpy-icon alpy-icon--favorite-filled"></span></span>
  </button></li>
</ul>
```

## Anatomy
| Part | Size | Token |
| --- | --- | --- |
| Card | min 72 high, padding 12 20, gap 16, corner large 16 | `surface-container-lowest`, Elevation/1 (no border, D119) on the `background` page |
| Leading visual | none, on purpose: every row is the same kind of thing, so one calm typographic row (D165; the blue lift-type tiles are gone) | |
| Name | Title/Medium, one line, ellipsis | `alpy-title` |
| Meta | Body/Medium, tabular: valley or town, country, km of pistes (TouriSpo base data, no age needed). Distance from you joins it once location is known ("· 45 min"), not asked in onboarding | `alpy-on-surface-secondary` |
| Select mark | heart 24: outline off, filled on | off `on-surface-variant`, on `--kit-favourite` |
| List | gap 8 | |
| Section label | Title/Small | `on-surface-variant` |

## States
| State | Change |
| --- | --- |
| Enabled | as above |
| Hovered / Pressed | 8 % / 10 % state layer |
| Focused | 3 dp focus ring, 2 dp outside |
| Selected (`aria-checked="true"`) | 2 dp inset `secondary` ring + filled heart (neutral selection, the heart carries the meaning) |
| Disabled | `state-disabled-container`, content 38 %, no shadow; meta says why ("closed for the season") |

Whole card = one 72 dp target, `role="checkbox"`, name "Hochzillertal, Zillertal, Austria, 81 km of pistes, favourite".

## Page pattern (`areas`)
- `alpy-top-app-bar` (Back, spacer, Text button Skip → map with no favourites), `alpy-screen-header` (title Headline/Large, subtitle Body/Large), `alpy-search-bar` 24 below, section label 24 below, list 12 below.
- `.kit-action-bar`: fixed at the bottom, list fades out above it (32), Filled M full width with the count ("Show 2 on the map"), 16 + 24 gesture inset below. **0 picked: no action bar** (Skip is the way on; no disabled button, D50).
- Order: popular in the region first; with location permission later, nearby first. Selected cards stay where they are (no jumping).
- Search: tapping the Search bar opens the library **Search view** (full screen); results are the same area cards (multi-select stays), recent searches as List items with `history`. Not drawn as a frame: the layout is the library's.
- Day score on the cards: deliberately not shown. Favourites are a preference, not tomorrow's pick; the scores are the reveal on the next screen.

Compose: `LazyColumn` of `Card(onClick, colors = CardDefaults.cardColors(surfaceContainerLowest), elevation = 1.dp, border = if (selected) BorderStroke(2.dp, secondary) else null)` with `Modifier.toggleable(role = Role.Checkbox)`; bottom bar in `Scaffold(bottomBar)`. iOS: `List` with custom rows, `.accessibilityAddTraits(.isSelected)`.
