# Buttons

Library 0.3.4 · Figma page Buttons · CSS in `components.css` (section BUTTONS) · live examples in `gallery.html`.
Shared rules for every button: 48 dp touch target, state layer for hover (8 %) and pressed or focused (10 %), 3 dp focus ring 2 dp outside, disabled = `state-disabled-container` + `state-disabled-content`. Pressed buttons morph their corners (M3 Expressive). Blue (`primary`) only for the one main action of a screen; there is no tonal action button (it reads as disabled).

## Button
Figma `Button` (26:110) · Compose `Button`, `OutlinedButton`, `TextButton`, `ElevatedButton`

```html
<button class="alpy-button alpy-button--filled alpy-button--s"><span class="alpy-icon alpy-icon--add"></span>Label</button>
```

| Style | Container | Label and icon | Use |
| --- | --- | --- | --- |
| `--filled` (default) | `primary` | `on-primary` | The one main action per screen |
| `--outlined` | `surface-container-lowest`, outline-variant border (1 / 1 / 1 / 2 / 3 dp by size) | `on-surface` | Usual second action |
| `--text` | none | `on-surface` | Low emphasis; second action in cards and dialogs |
| `--elevated` | `surface-container-lowest` + Elevation/1 (hover 2) | `on-surface` | Over a map or photo |

| Size | Height | Padding | Gap | Icon | Label | Pressed corner |
| --- | --- | --- | --- | --- | --- | --- |
| `--xs` | 32 | 12 | 4 | 20 | Label/Medium | small 8 |
| `--s` (default) | 40 | 16 | 8 | 20 | Label/Large | small 8 |
| `--m` | 56 | 24 | 8 | 24 | Title/Medium | medium 12 |
| `--l` | 96 | 48 | 12 | 32 | Headline/Small | large 16 |
| `--xl` | 136 | 64 | 16 | 40 | Headline/Large | large 16 |

Min width 58. Corner full at rest. On the mountain use M (56) or larger; XL is for tablets.
Compose: `Button(colors = ButtonDefaults.buttonColors(containerColor = primary))`, sizes with `ButtonDefaults.MediumContainerHeight` etc. and `shapes = ButtonDefaults.shapes()`. iOS: `Button` with `.buttonStyle(.borderedProminent)` / `.bordered` / `.plain`.

## Icon button
Figma `Icon button` (26:169) · Compose `IconButton`, `FilledIconButton`, `OutlinedIconButton`

```html
<button class="alpy-icon-button alpy-icon-button--standard" aria-label="Back"><span class="alpy-icon alpy-icon--arrow-back"></span></button>
```

| Style | Container | Icon |
| --- | --- | --- |
| `--standard` (default) | none | `on-surface` |
| `--on-photo` | `surface-container-lowest` + Elevation/2 (stays white when disabled) | `on-surface` |
| `--filled` | `primary` (only when it is the main action) | `on-primary` |
| `--outlined` | outline-variant border | `on-surface` |

Sizes `--xs` 32 (icon 20), `--s` 40 (24, default), `--m` 56 (24), `--l` 96 (32), `--xl` 136 (40). Width = height. Pressed corners 8, 8, 12, 16, 16. Always set an accessible label.

## Toggle button
Figma `Toggle button` (80:607) · Compose `FilledTonalToggleButton`, `OutlinedToggleButton`

```html
<button class="alpy-toggle-button" aria-pressed="true"><span class="alpy-icon alpy-icon--favorite-filled"></span>Saved</button>
```

| Style | Off | On (`aria-pressed="true"`) |
| --- | --- | --- |
| `--tonal` (default) | `secondary-container` / `on-secondary-container` | `secondary` / `on-secondary`, corner medium 12 (M large 16) |
| `--outlined` | `surface-container-lowest`, outline-variant border, `on-surface` | `inverse-surface` / `inverse-on-surface`, no border |

Sizes `--xs` 32, `--s` 40, `--m` 56 (same paddings and type as Button). Swap to the filled icon when on; never colour alone. Pressed corners 8 (M 12).

## Button group and Connected button
Figma `Button group` (81:1122), `Connected button` (81:787) · Compose `Row` of `FilledTonalToggleButton` with `ButtonGroupDefaults.connected…ButtonShapes()`

```html
<div class="alpy-button-group" role="radiogroup">
  <button class="alpy-connected-button is-selected" role="radio" aria-checked="true"><span class="alpy-icon alpy-icon--check alpy-connected-button__check"></span>Today</button>
  <button class="alpy-connected-button" role="radio" aria-checked="false"><span class="alpy-icon alpy-icon--check alpy-connected-button__check"></span>Tomorrow</button>
</div>
```

- Connected (default): the Alpy segmented control for 2 to 5 days or times inside a section; single select, one item always selected. 2 dp gap.
- Corners by position: outer half the height (S 20, M 28), inner 8, inner 4 when pressed. Selected: `secondary` / `on-secondary`, full round, check icon.
- Unselected: `secondary-container` / `on-secondary-container`. Disabled: `state-disabled-container` / `state-disabled-content`, no outline.
- `--standard`: tonal toggle buttons with gap S 12, M 8 (map layers on and off). Size `--m` on the group: 56 high.
- Use Tabs when the switch changes the whole page.

## Icon toggle button
Figma `Icon toggle button` (85:930) · Compose `IconToggleButton`, `FilledTonalIconToggleButton`, `OutlinedIconToggleButton`

```html
<button class="alpy-icon-toggle" aria-pressed="false" aria-label="Favorite"><span class="alpy-icon alpy-icon--favorite"></span></button>
```

Standard: off `on-surface-variant`, on `on-surface` (M3 uses primary; Alpy keeps blue for the main action). `--tonal`: off `secondary-container`, on `secondary`. `--outlined`: off outline-variant border, on `inverse-surface`. On = filled icon + corner medium 12 (M large 16). Sizes S 40, `--m` 56; icon 24.

## FAB and Extended FAB
Figma `FAB` (85:1075), `Extended FAB` (85:1268) · Compose `FloatingActionButton`, `MediumFloatingActionButton`, `LargeFloatingActionButton`, `…ExtendedFloatingActionButton`

```html
<button class="alpy-fab" aria-label="My location"><span class="alpy-icon alpy-icon--my-location"></span></button>
<button class="alpy-extended-fab alpy-fab--primary"><span class="alpy-icon alpy-icon--share"></span>Share plan</button>
```

| Size | FAB | Extended FAB |
| --- | --- | --- |
| default | 56, corner 16, icon 24 | 56 high, padding 16, gap 8, icon 24, Title/Medium, corner 16 |
| `--medium` | 80, corner 20, icon 28 | 80 high, padding 26, gap 16, icon 28, Title/Large, corner 20 |
| `--large` | 96, corner 28, icon 32 | 96 high, padding 28, gap 20, icon 32, Headline/Small, corner 28 |

Secondary (default, `secondary-container`) for map actions; `alpy-fab--primary` only for the one main action. Elevation/2 at rest, hovered Elevation/4 (since 0.3.3). 16 dp from screen edges, clear of the navigation bar.
