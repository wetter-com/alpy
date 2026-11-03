# Chips and badges

Library 0.3.4 · Figma page Chips & badges · CSS section CHIPS AND BADGES · examples in `gallery.html`.
All chips: 32 dp high inside a 48 dp target, corner small 8, label Label/Medium, icons 18, 8 dp between chips. Chip labels stay on `on-surface` (M3 tints some primary; Alpy keeps blue for the main action).

## Assist chip
Figma `Assist chip` (139:373) · Compose `AssistChip`, `ElevatedAssistChip`

```html
<button class="alpy-chip alpy-chip--assist"><span class="alpy-icon alpy-icon--videocam"></span><span class="alpy-chip__label">Webcam</span></button>
```
A shortcut tied to the content (Webcam, Directions). Flat: `surface-container-lowest` + outline-variant border. `--elevated`: Elevation/1 (hover 2), over maps or photos. Padding 8 + label slot 8 on each side (16 without icon).

## Suggestion chip
Figma `Suggestion chip` (139:412) · Compose `SuggestionChip`, `ElevatedSuggestionChip`

```html
<button class="alpy-chip alpy-chip--suggestion"><span class="alpy-chip__label">Sunny slopes now</span></button>
```
A suggested query or next step. Same look as the Assist chip, no icon. Never truncate; wrap or scroll the row.

## Filter chip
Figma `Filter chip` (28:30) · Compose `FilterChip`, `ElevatedFilterChip`

```html
<button class="alpy-chip alpy-chip--filter" aria-pressed="false"><span class="alpy-icon alpy-icon--check alpy-chip__check"></span><span class="alpy-chip__label">Open now</span></button>
```
| State | Container | Content |
| --- | --- | --- |
| Off | `surface-container-lowest`, `outline` border (3:1 control boundary) | `on-surface` |
| On (`aria-pressed="true"`) | `secondary-container`, no border, leading check | `on-secondary-container` |
| Disabled | `state-disabled-container`, no border | `state-disabled-content` |

Optional leading icon (`alpy-chip__lead`, Off only) and a trailing `arrow-drop-down` for a chip that opens a menu. Role checkbox; multi-select. For one choice among days or times use the Button group.

## Input chip
Figma `Input chip` (28:53) · Compose `InputChip`

```html
<span class="alpy-chip alpy-chip--input"><span class="alpy-chip__label">Austria</span><button class="alpy-chip__remove" aria-label="Remove Austria"><span class="alpy-icon alpy-icon--close"></span></button></span>
```
An entry the user added and can remove. Leading none (start 4), `--with-icon` (icon 18, start 8) or an `.alpy-chip__avatar` (24). Off: outline-variant border; selected (`.is-selected`): `secondary-container`. The remove control is its own 48 dp target with a label naming the entry.

## Info chip
Figma `Info chip` (28:80) · Compose `Surface(shape = shapes.small) { Row { Icon; Text } }` (not clickable)

```html
<span class="alpy-info-chip alpy-info-chip--sun"><span class="alpy-icon alpy-icon--sun"></span>Sun from 11:00</span>
```
| Tone | Container | Content | Icon |
| --- | --- | --- | --- |
| `--sun` | `tertiary-container` | `on-surface` | sun |
| `--shade` | `surface-container-lowest` + outline-variant border | `on-surface` | shade |
| `--live` | `alpy-success-container` | `alpy-on-success-container` | live |
| `--warning` | `error-container` | `on-error-container` | warning |
| `--neutral` | `surface-container` (fallback data) | `on-surface` | info |
| `--could-change` | `alpy-caution-container` | `alpy-on-caution-container` | help |

Padding start 8, end 12, gap 6. Not focusable on its own; status text 7:1; always icon plus text.

## Badge
Figma `Badge` (141:435) · Compose `BadgedBox(badge = { Badge() })`

```html
<span class="alpy-badge-anchor"><span class="alpy-icon alpy-icon--notifications"></span><span class="alpy-badge alpy-badge--large">3</span></span>
```
Small: 6 dp dot (something new). `--large`: 16 high, padding 4, Label/Small, up to 4 characters (999+). `error` with `on-error`. Put the count in the accessible label (Brief, 3 new). Never the only signal of an alert.

## Piste badge
Figma `Piste badge` (141:478) · Compose custom `Box(background = pisteColor, CircleShape)`

```html
<span class="alpy-piste-badge alpy-piste-badge--intermediate" role="img" aria-label="Piste 12, intermediate">12</span>
```
The DACH piste sign. `--easy` blue, `--intermediate` red, `--difficult` black with a 1.5 dp white outer ring, `--route` yellow diamond with a 1 dp ink border and the number in `alpy-on-piste-route`. Sizes S 20 (Label/Small Prominent), `--m` 24 (Title/Small), `--l` 32 (Label/Large). Same in Light and Dark. Never colour alone: pair with the difficulty word.

## Piste chip
Figma `Piste chip` (141:508)

```html
<span class="alpy-piste-chip"><span class="alpy-piste-badge alpy-piste-badge--easy">12</span>Easy</span>
```
Piste badge S plus the difficulty word (Leicht, Mittelschwer, Schwer, Skiroute in German). 32 high, outline-variant border, padding start 6, end 12, gap 8. Not interactive; read as one item.
