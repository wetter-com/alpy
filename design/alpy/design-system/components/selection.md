# Selection

Library 0.3.4 · Figma page Selection · CSS section SELECTION · examples in `gallery.html`.
Native inputs sit inside the label (visually hidden, still keyboard and screen reader accessible). Selected states use `secondary` (neutral, Alpy rule; M3 uses primary). Always pair a control with a text label; the whole row is the target.

## Checkbox
Figma `Checkbox` (149:364) · Compose `Checkbox`, `TriStateCheckbox`

```html
<label class="alpy-checkbox"><input type="checkbox"><span class="alpy-checkbox__box"></span></label>
```
48 dp target, 18 dp box, corner 2, 2 dp `on-surface-variant` outline. Checked and indeterminate: `secondary` fill with `on-secondary` check or dash. Error (`.is-error`): `error` outline or fill with `on-error`. Disabled: `state-disabled-content` outline or fill, mark in `surface`. State layer: 40 dp circle.
Compose: `CheckboxDefaults.colors(checkedColor = secondary, uncheckedColor = onSurfaceVariant, checkmarkColor = onSecondary)`.

## Radio button
Figma `Radio button` (149:398) · Compose `RadioButton`

```html
<label class="alpy-radio"><input type="radio" name="unit"><span class="alpy-radio__ring"></span></label>
```
20 dp ring, 2 dp outline, 10 dp dot. Selected: ring and dot `secondary`. One choice from 2 to 5 options.

## Switch
Figma `Switch` (149:495) · Compose `Switch`

```html
<label class="alpy-switch"><input type="checkbox" role="switch"><span class="alpy-switch__track"><span class="alpy-switch__handle"></span></span></label>
```
| | Off | On |
| --- | --- | --- |
| Track (52 x 32) | `surface-container-highest` + 2 dp `outline` | `secondary` |
| Handle | 16, `on-surface-variant` (24 with icons) | 24, `on-secondary` |
| Icon (`--icons`, 16) | close in `surface-container-highest` | check in `secondary` |

Pressed handle 28. Disabled: track `state-disabled-container`, handle `state-disabled-content` (on: `surface`). For settings that apply at once (notifications, units).

## Slider
Figma `Slider` (150:714) · Compose `Slider`, `RangeSlider` (M3 Expressive)

```html
<div class="alpy-slider" style="--value: .4" role="slider" aria-valuemin="0" aria-valuemax="100" aria-valuenow="40" tabindex="0">
  <span class="alpy-slider__active"></span><span class="alpy-slider__handle"><span class="alpy-slider__bubble">40</span></span><span class="alpy-slider__inactive"></span>
</div>
```
| Size | Track | Handle | Outer corner |
| --- | --- | --- | --- |
| XS (default) | 16 | 4 x 44 | small 8 |
| `--m` | 40 | 4 x 52, inset icon 24 in the active track | medium 12 |

Active track and handle `secondary`, inactive track `secondary-container`, stop dots 4 dp `on-secondary-container`, 6 dp gap around the handle, inner corners 2. Pressed: handle narrows to 2 dp. Value indicator (`--value-indicator`): `inverse-surface` bubble, Label/Large, while dragging. `--discrete` adds `.alpy-slider__stops`; `--range` uses `.alpy-slider__inactive-start`, two handles and `--start` / `--end`. Hover has no visual change (M3 Expressive). For gloves and the sun map use M.
