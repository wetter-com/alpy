# Lists and cards

Library 0.3.4 · Figma page Lists & cards · CSS section LISTS AND CARDS · examples in `gallery.html`.

## List item
Figma `List item` (32:116), slots `List slot/Leading` (173:274) and `List slot/Trailing` (173:305) · Compose `ListItem`; Segmented = `SegmentedListItem` (Expressive)

```html
<div class="alpy-list-item alpy-list-item--two">
  <span class="alpy-icon alpy-icon--lift"></span>
  <div class="alpy-list-item__text"><span class="alpy-list-item__headline">Panoramabahn</span><span class="alpy-list-item__supporting">Gondola · opens 08:30</span></div>
  <span class="alpy-icon alpy-icon--chevron-right"></span>
</div>
```
| Lines | Height | Padding | Align |
| --- | --- | --- | --- |
| One (default) | 56 | 8 16 | centre |
| `--two` | 72 | 8 16 | centre |
| `--three` | 88 | 12 16 | top, supporting up to 2 lines |

`surface-container-lowest`, gap 16. Text: overline Label/Small `on-surface-variant`, headline Body/Large `on-surface`, supporting Body/Medium `alpy-on-surface-secondary`. Leading: icon 24 `on-surface-variant`, `.alpy-list-item__avatar` 40 (`secondary`), `.alpy-list-item__image` 56 (corner 8), Checkbox or Radio. Trailing: `.alpy-list-item__trailing-text` (Label/Small), icon (chevron_right to drill in), Switch or Checkbox. Standard rows have a 1 dp `outline-variant` divider inset 16 (`--no-divider` to drop it; the last row has none). Segmented rows (`.alpy-list--segmented`): 2 dp gaps, corner 4, first and last 16, no dividers. The whole row is one target (`--interactive` adds the pointer and the state layer); a row with a switch toggles it on tap. Overline: `<span class="alpy-list-item__overline">` before the headline. Disabled: text and slots `state-disabled-content`.

## Divider
Figma `Divider` (173:394) · Compose `HorizontalDivider(color = outlineVariant)`, `VerticalDivider`

`<hr class="alpy-divider">` 1 dp `outline-variant`. Full between sections, `--inset` (16 start) inside lists, `--middle` (16 both sides) inside cards and menus, `--vertical`. Decorative: never the only separator of meaning.

## Card
Figma `Card` (32:37) · Compose `Card`, `OutlinedCard`

```html
<article class="alpy-card">
  <div class="alpy-card__media"><img src="…" alt="Webcam Penken"></div>
  <div class="alpy-card__content"><h3 class="alpy-card__title">Hochzillertal</h3><p class="alpy-card__body">East side sunny from 08:40.</p>
    <div class="alpy-card__actions"><button class="alpy-button alpy-button--text">Webcams</button><button class="alpy-button">Directions</button></div></div>
</article>
```
| Style | Container | Edge | Shadow | Use |
| --- | --- | --- | --- | --- |
| `--elevated` (default) | `alpy-surface-float` (white 93 %) | 1 dp `alpy-outline-float` | Elevation/Float | Floats on the screen background |
| `--filled` | `surface-container` | none | none | Inside other surfaces |
| `--outlined` | `surface-container-lowest` | 1 dp `outline-variant` | none | Dense lists |
| `--splash` | `surface-container-lowest` + blurred ice and sun splashes | none | Elevation/1 | Brand moments (brief, promos), no media |

Corner 16, content padding 16, gap 8. Title Title/Medium `alpy-title`, body Body/Medium `alpy-on-surface-secondary`. Media 160 high, full bleed (photo or webcam still, or a spot illustration with `--illustration`). Actions: none, one Text button, or one Filled main action plus an optional Text button; no Outlined or tonal buttons in cards. In a list of cards use Text buttons only (one blue button per screen). A tappable card is one target with one label (`alpy-card--interactive` adds the state layer).

## Promo card
Figma `Promo card` (32:38)

```html
<article class="alpy-promo-card"><img class="alpy-promo-card__art" src="assets/weather/light/d_100.svg" alt=""><span class="alpy-promo-card__eyebrow">New · Morning update</span>
  <h3 class="alpy-promo-card__title">Every ski morning at 06:30</h3><p class="alpy-promo-card__body">…</p><button class="alpy-button alpy-button--text">Understood</button></article>
```
Introduces a feature once (Morning update). Padding 20 20 12, gap 8, corner 28, `surface-container-lowest`, Elevation/2, splashes, a 56 weather icon top right, eyebrow (Brand/Eyebrow), title Title/Large `alpy-title`, body, one neutral Text button (Understood), then it is gone for good.

## Expandable section
Figma `Expandable section` (176:338) · Compose `ListItem` + `AnimatedVisibility`; iOS `DisclosureGroup`

```html
<details class="alpy-expandable"><summary class="alpy-expandable__header"><span class="alpy-expandable__title">Opening hours</span><span class="alpy-icon alpy-icon--expand-more"></span></summary>
  <div class="alpy-expandable__content">Lifts 08:30 to 16:30.</div></details>
```
Corner 16, `surface-container-lowest`. Header min 56, padding 8 16, gap 16, optional leading icon, title Title/Medium `alpy-title`, expand_more / expand_less (swapped by CSS when open). Content padding 0 16 16, Body/Medium `alpy-on-surface-secondary`. For secondary facts (opening hours, why the brief picked a resort).

## Brief card
Figma `Brief card` (218:1245). **May change**: built for the full evening brief; the product now plans a lighter brief.

```html
<article class="alpy-brief-card"><div class="alpy-brief-card__top"><span class="alpy-brief-card__eyebrow">Tomorrow</span> [Info chip Example]</div>
  <h3 class="alpy-brief-card__resort">Hochzillertal</h3>
  <div class="alpy-brief-card__plan"><span class="alpy-brief-card__time">08:30</span><span class="alpy-brief-card__step">Be at the Kristallbahn</span></div>
  <hr class="alpy-divider">
  <div class="alpy-brief-card__row"><span class="alpy-icon alpy-icon--sun"></span>East side gets sun first.</div>
  <div class="alpy-brief-card__row alpy-brief-card__row--avoid"><span class="alpy-icon alpy-icon--do-not-disturb-on"></span>Skip Hintertux: summit wind.</div>
  <div class="alpy-brief-card__chips"> Info chips </div></article>
```
Float card (like Card Elevated), padding 16, gap 12: eyebrow (TOMORROW), resort Headline/Medium `alpy-title`, plan line (time Data/Large + step Title/Medium, baseline aligned, gap 12), divider, detail rows (icon 20 + Body/Medium, gap 12): why (sun), avoid (do_not_disturb_on in `error`, the word Skip), travel. Optional chips row (Sun, Could change). Compact (home, lists): eyebrow, resort and plan line only. No freshness line inside the brief. Add the Example info chip on every static sample.

## Brief timeline
Figma `Brief timeline` (234:1356). **May change** with the lighter brief.

```html
<article class="alpy-brief-timeline" style="--sun-start: .125; --sun-end: .5; --start: .0625">
  <div class="alpy-brief-timeline__block"><div class="alpy-brief-timeline__bar"><span class="alpy-brief-timeline__window">Sun 9 to 12</span><span class="alpy-brief-timeline__marker"></span></div>
    <div class="alpy-brief-timeline__hours"><span>08</span><span>10</span><span>12</span><span>14</span><span>16</span></div></div>
  <div class="alpy-brief-timeline__row"><span class="alpy-brief-timeline__time">08:10</span><span>Leave Kaltenbach by car</span></div></article>
```
Float card, padding 16, gap 12. Sun window bar 32 high (corner 12, `alpy-ice` track, `alpy-sun` window with a Title/Small `on-primary-fixed` label, start marker 3 x 40 in `alpy-on-surface-secondary`) positioned by fractions of the 08 to 16 lift day (`--sun-start`, `--sun-end`, `--start`); hour axis Body/Small; rows: time Data/Small (48 wide) + step Body/Large, gap 12. No sun: `.alpy-brief-timeline__empty` says so in words.

## Brief note
Figma `Brief note` (234:1396). **May change** with the lighter brief.

| Tone | Container | Lead and icon |
| --- | --- | --- |
| `--condition` | float card, rows of a 28 glass weather icon + Body/Large text | none |
| `--skip` | `error-container`, 1 dp `alpy-outline-float` | `on-error-container`, do_not_disturb_on, lead Skip &lt;place&gt; |
| `--could-change` | `alpy-caution-container`, 1 dp `alpy-outline-float` | `alpy-on-caution-container`, help, lead Could change |

```html
<div class="alpy-brief-note alpy-brief-note--condition"><div class="alpy-brief-note__row"><img src="assets/weather/light/d_420.svg" alt="" width="28" height="28">11 cm fresh snow overnight</div></div>
<div class="alpy-brief-note alpy-brief-note--skip"><span class="alpy-icon alpy-icon--do-not-disturb-on"></span><p><b>Skip Hintertux.</b> Summit wind, the glacier lifts may open late.</p></div>
```
Padding 12 16, gap 12, corner 16. Lead in Title/Medium (`<b>`), rest Body/Large `on-surface`. Says what tomorrow holds; the Data state banner says the data is unhealthy.
