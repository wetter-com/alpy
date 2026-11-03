# Hourly intensity bars

Proposed DS addition · CSS `kit.css` (HOURLY INTENSITY BARS) · gallery `kit.html`.
Why: the day's timeline, one bar per hour from 07 to 18 (D132, D136, D168). Height and colour both carry the score, so it works without colour. Every bar has a condition colour, also outside the lift hours (no colourless bars, D137); the lift hours are marked on the large strip.

## Mini (`.kit-hour-bars`, inside markers and list rows)
```html
<span class="kit-hour-bars"><i class="kit-hour-bars__bar kit-hour-bars__bar--great"></i><i class="kit-hour-bars__bar kit-hour-bars__bar--good"></i><i class="kit-hour-bars__bar kit-hour-bars__bar--poor"></i></span>
```
| Bar | Width | Height | Token |
| --- | --- | --- | --- |
| `--great` | 3 | 12 (`--kit-bar-mini-great`) | `--kit-score-great` |
| `--good` | 3 | 8 | `--kit-score-good` |
| `--poor` | 3 | 4 | `--kit-score-poor` |
12 bars (07 to 18), gap 1, corner full, bottom-aligned: 47 dp wide, the same marker width as the 8-hour version. Decorative inside a marker (the marker's accessible name says the window).

## Large strip (`.kit-hour-strip`, sheets and pages): an intensity bar (D165)
```html
<div class="kit-hour-strip" style="--n: 12" role="img" aria-label="Tomorrow at Hintertux, 07 to 19: good at 07, great 08 to 13, good 13 to 16, poor from 16. Lifts run 08:30 to 16:30.">
  <div class="kit-hour-strip__head"><span class="kit-hour-strip__best"><span class="alpy-icon kit-icon--day-score"></span>Best skiing 08 to 13</span><span class="kit-hour-legend">…Great · Good · Poor…</span></div>
  <div class="kit-hour-strip__bars"><span class="kit-hour-strip__window" style="--from: 0.0833; --span: 0.4167"></span><i class="kit-hour-strip__seg kit-hour-strip__seg--great"></i>…</div>
  <div class="kit-hour-strip__axis"><span class="kit-hour-strip__tick">07</span><span class="kit-hour-strip__tick"></span><span class="kit-hour-strip__tick">09</span>…</div>
  <div class="kit-hour-strip__lifts" style="--from: 0.125; --span: 0.6667"><span class="kit-hour-strip__lifts-label">Lifts 08:30 to 16:30</span></div>
</div>
```
| Part | Size | Token |
| --- | --- | --- |
| Head | 24 high: best chip left, inline legend right (no extra row) | |
| Best chip | 24, padding 0 8, corner 8, day score icon 16 (`.kit-icon--day-score`, not the sun: it read as "sunniest", fix round 4 30 Oct), "Best skiing 08 to 13", Label/Small Prominent | `tertiary-container` / `on-tertiary-container` |
| Bars | full width, **one segment per hour, 07 to 18** (12 segments, D168), 4 dp gaps, padding 4 4 0, top corners 4; `--n` = number of hours | `--kit-score-*`; heights 32 / 20 / 8 (`--kit-bar-large-*`) |
| Best window | band behind the best segments, `--from`, `--span` as fractions of the lift day, corner 8 | `tertiary-container` |
| Axis | labels centred on their bars, every second hour (07, 09, 11, 13, 15, 17): twelve labels 27 dp apart crowd; the same flex columns as the bars keep them aligned. Label/Small tabular | `on-surface-variant` |
| Lifts bracket | under the axis: a 2 dp `outline` dimension line from first to last lift (fractions `--from`, `--span`), label "Lifts 08:30 to 16:30" centred on it (Label/Small, sheet colour behind it) | `outline`, `on-surface-variant` |
| Legend | mini bar of each height + word, Label/Small | `on-surface-variant` |
07 to 18 (D168): the strip shows the day around the lift hours so the bars stay narrow; the bracket says when the lifts run. One segment per hour, so the drawing never shows more detail than the hourly forecast has. Claude's call to confirm: conditions before and after the lifts keep their colour (they matter for the drive, the first lift queue and the après).
States (`--interactive`): the whole bar is one 48 dp scrub target (`role="slider"`, value text "10:00, great"); tap or drag selects the hour under the finger: selected segment 2 dp `secondary` outline, the sheet says why. Focus ring 3 dp around the bar. One-time hint on first tap (D142).

## Data states
Healthy: as drawn. Could change (uncertain forecast): a Data state banner `--could-change` above the strip. Missing score: no strip, the Day score `none` text instead. Freshness: the sheet's Freshness line names the forecast time (not inside the evening brief, D11).

Compose: `Row` of `Box(Modifier.height(h).width(4.dp))` (mini) or a `LazyRow`-free `Row` with `weight(1f)` columns (strip), `selectableGroup()` for the interactive version. iOS: `HStack` of `Capsule`s; strip with `Grid`.
