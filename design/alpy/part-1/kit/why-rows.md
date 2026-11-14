# Why rows

Proposed DS addition (4 Nov 2026, D260, D261) · CSS `kit.css` (block "D260, D261") · screens `brief` ("Why", "Before you go"), `hometoday` (change card), `share` (behind the sheet).
Why: the plain icon + sentence lists read as cluttered and unorganized (Erfan). Same words, better structure: each line gets its icon in a small tinted disc; where a line has a key value, the value leads in bold in an aligned column.

```html
<ul class="kit-why">
  <li class="kit-why__row kit-why__row--good"><span class="kit-why__disc" aria-hidden="true"><span class="alpy-icon alpy-icon--fresh-snow"></span></span><b class="kit-why__value">15 cm</b><span class="kit-why__text">fresh snow overnight</span></li>
  <li class="kit-why__row kit-why__row--caution kit-why__row--plain"><span class="kit-why__disc" aria-hidden="true"><span class="alpy-icon alpy-icon--schedule"></span></span><span class="kit-why__text">Wind from <b>10:00</b>, so ski there early</span></li>
</ul>
```

| Part | Size | Token |
| --- | --- | --- |
| List | grid: 32 · max-content · 1fr, column gap 12, row gap 12; rows use subgrid so values align | – |
| Disc | 32 × 32, full radius, icon 20 | good: `alpy-success-container` / `alpy-on-success-container`; caution: `alpy-caution-container` / `alpy-on-caution-container`; neutral: `secondary-container` / `on-secondary-container` |
| Value | Title/Small, tabular, no wrap | `on-surface` |
| Words | Body/Medium; inline `<b>` for a number inside a sentence | `on-surface` |

Tone = what the line means for the ski day (good, caution), never decoration. Rows without a key value (`--plain`) let the words span the value column. Not interactive. Compose: a `Column` of rows with a fixed 32 dp disc, an intrinsic-width value column (measure the widest value) and the text.

Change card (`status-card.md`, D260): the title sits on one line with its status disc; the two sentences become two why rows; the spot illustration moves to the end of the "In your brief → Now" row.

## Quiet variant (`kit-why--quiet`, D262)
On a card that already carries colour (a status disc in the title, a day-score pill), the icons stand plain: no disc background, 24 dp icon column aligned under the title disc, `on-surface-variant`. Used on the morning change card. The brief's Why and Before you go keep the tinted discs (confirmed, D263).

Superseded (D265): the change card has no illustration any more; the change sits in a white outlined panel (`status-card.md`).

> **Superseded on 9 Nov 2026 (D349 to D352):** everything above this note and the two sections below (the tinted discs, the 32 dp element pictures, the tone on the value) is history. Build only "The reason list" at the end of this file.

## r6: the Why with element pictures (8 Nov 2026, D335 #2 "A Soft refined", D336 #2: 32 dp; superseded, its CSS removed)
On the brief (brief, its states, share behind the sheet, the kit's pick) the kit-visual pass (`visual.py` `why_pics`) turns the Why's tinted discs into element pictures; the words, values and tones are unchanged.
```html
<div class="kit-pick__why kv-why-pic"><span class="kit-card__context" id="briefk1why">Why</span>
  <ul class="kv-whypic" aria-labelledby="briefk1why">
    <li class="kv-whypic__row"><img class="kv-whypic__pic" src="../assets/visual/why-snow.svg" alt="" aria-hidden="true"><b class="kv-whypic__value">15 cm</b><span class="kv-whypic__text">fresh snow overnight</span></li>
    <li class="kv-whypic__row is-caution"><img class="kv-whypic__pic" src="../assets/visual/windsock-spot.svg" alt="" aria-hidden="true"><b class="kv-whypic__value">From 13:00</b><span class="kv-whypic__text">wind at the top</span></li>
  </ul></div>
```
| Part | Spec | Token |
| --- | --- | --- |
| List | grid 32 · max-content · 1fr, column gap 16, row gap 12; subgrid rows (values align) | `--kv-why-pic` 32 |
| Picture | 32 x 32, transparent, the element alone: `fresh-snow` → `why-snow` (the app's own snowflake), `sun` → `why-sun` (12 equal rays), `wind-gust` → `windsock-spot` (the blue and white windsock, the same drawing as the change card's spot); aria-hidden | art `why_art.py` (gen_visual_art.py), Light + `-dark` |
| Value | Title/Medium, tabular, `on-surface`; caution: `alpy-on-caution-container` (8.4:1) | |
| Words | Body/Medium `on-surface` | |
Only library blue and yellow in the art. The sun in Light is 1.9:1 on white (yellow on white, as the approved weather icons; decoration, PLAN default 8): the words and value carry the meaning. A reason type without a picture keeps its disc (no placeholder). **Before you go keeps the approved grey discs** (PLAN default 7). Compose: the same `Column`, a 32 dp `Image` (vector drawable, `drawable-night`) in place of the disc. iOS the same.

## Changed 8 Nov 2026 (Fix 1 #11c, QA C-m2): the tone stays (superseded by D347: no tone colour on the value)
The pictures stay transparent (D332 #4, no disc), so the tone marks of D261, D263 move onto the value: a good reason's value in the success ink (`--alpy-success`: #155a39, 7.9:1 on white; Dark #7fd3a2), a caution's value in the caution ink (as before). Each row starts with its tone as screen-reader text ("Good: ", "Caution: "), so the tone is never colour alone.

## The reason list (Why V3, D349 to D352, 9 Nov 2026; built app-wide)
One pattern for every list of reasons: the brief's Why, Home Today's change card reasons and Before you go (`kv-reasons`, kit-visual 16b; `visual.py _why`, `reason_lists`).
| Part | Spec |
| --- | --- |
| Row | min 64 dp, 68 dp with two lines (12 dp above and below, border-box; QA F-m4); a hairline divider between rows across the full content width (equal padding left and right); the list sits flush (its first and last padding taken back) |
| Picture | 40 dp at 65 % (D351), aria-hidden: the D348 element pictures (snowflake `why-snow`, sun `why-sun`, windsock `why-wind`), Before you go's thermometer (`why-cold`) and sun, the change card's clock (`reason-clock`) and flag on a summit (`reason-flag`); a better-change reason (`arrow-upward`, its cause is fresh snow) takes the snowflake (QA F-m3); a reason type with no picture at all would keep its library icon in the 40 dp slot at the same 65 % |
| Text | 16 dp after the picture: the value at Title/Medium over its meaning at Body/Medium, both in ink (on-surface; D349); no tone colour on the value (D347); the tone stays a screen-reader word ("Good:", "Caution:") |
| Splitting (kit rows) | the value is the part before the first colon, comma or " is ", the meaning the rest ("Wind from 10:00" / "so ski there early"; "Hintertux" / "still your top pick"; "Buff and goggles" / "feels −12° up top") |
| Dark | the pictures' -dark files (drawable-night), ink tokens, the divider outline-variant |
Compose: a `Column` of rows (`Row { Image(alpha = .65f); Column { Text(value); Text(meaning) } }`) with `HorizontalDivider` between them.


## Changed 10 Nov 2026 (D359, D360): the reason row on the area cards
"Tomorrow in your areas" takes ONE reason row per area under a solid hairline (kit/visual-arearow.md): the same row, unchanged (picture 40 at 65 %, value over meaning, ink), the one reason that shapes the area's best window ("From 13:00 · wind at the top", "Until 10:00 · low cloud"; the cloud is the new element picture `why-cloud.svg`). Before you go on Home the evening before is the brief's list as it is (kit/visual-peek.md 4d).
