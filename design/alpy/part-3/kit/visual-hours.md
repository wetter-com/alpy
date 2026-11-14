# Visual hour by hour: the Weather chart (kv-hours)

Proposed DS addition, replaces `kit-hourly` on the Weather screen (6 Nov 2026, approved r6; D206, D288, D294 #10, D295 #8, D296 #8) · CSS `kit-visual.css` section 10 · written by `visual.py` (`forecast_hours`, data in `hours_chart_html`).
Why: the chart must show the change through the day at a glance (a snow day is the hard case, D294 #10): the hours with the best window, the sky, a temperature curve, snow bars, wind arrows; "Best skiing" said once.

## 1. Anatomy
```html
<article class="alpy-card kit-card--page kv-pass" aria-labelledby="fc-hours">
  <div class="kit-card__body kit-card__body--even kit-card__body--hourly kv-pass__main">
    <div class="kit-card__row kit-hourly-head">…"Hour by hour", "At 2,500 m"… <div class="kit-map-control kit-map-control--compact kit-map-control--static">Summit | Valley</div></div>
    <p class="kv-hours-caption">Best skiing 09 to 13</p>
    <div class="kv-hours" role="img" aria-label="…every hour in words…">
      <div class="kv-hours__keys">…Temp · cm · km/h (sticky)…</div>
      <div class="kv-hours__viewport"><div class="kv-hours__scroll" tabindex="0"><div class="kv-hours__track" style="--n: 12">
        <div class="kv-hours__row kv-hours__row--head"><span class="kv-hours__band" style="--from: 2; --span: 4"></span>…hour + sky icon per cell…</div>
        <div class="kv-hours__row kv-hours__row--temp"><svg class="kv-hours__chart">…line, dots, values…</svg></div>
        <div class="kv-hours__row kv-hours__row--snow">…cm + bar per snowy hour…</div>
        <div class="kv-hours__row kv-hours__row--wind">…arrow + speed per hour…</div>
      </div></div></div>
    </div>
  </div>
  <div class="kit-card__body kv-pass__stub kv-tear"><div class="kv-hours-legend">Where the wind blows · Gusts from 50 km/h</div></div>
</article>
```
| Part | Spec | Token |
| --- | --- | --- |
| Switch | Summit / Valley as the Today / Tomorrow pill (D288): compact static map control, hairline outline, no shadow | |
| Caption | "Best skiing 09 to 13" once, Title/Small, title ink, tabular, no icon | |
| Keys | 40 wide, sticky: head row empty, "Temp" in chart ink, snow icon + "cm", wind icon + "km/h" (units once, D206) | |
| Track | 48 per hour, 12 hours, scroll x with snap per hour, 07 to 12 visible at rest; right edge fades 40 into white; once scrolled a 16 left fade (`.is-scrolled`) | |
| Rows | head (24 + 4 + 32: hour + sky icon) · temperature 72 · snow 40 · wind 40; 12 between rows | |
| Best band | a pill 24 high behind the best hours in tertiary-container, their hours in on-tertiary-container | |
| Temperature | a 3 dp line with 4 r dots (white fill), the value above each point (Title/Small, tabular) | `--alpy-chart-summit` |
| Snow | per snowy hour: the amount (Label/Small prominent) over a 12 wide bar, 3 cm = 20 high, capped at 20 (OPEN_CALLS 16); dry hours draw nothing; baseline hairline (chart-grid) | `--kv-snow-bar` |
| Wind | an arrow pointing where the wind blows (longer when stronger: 6, 9, 12 tail), the speed under it; rust when gusts reach 50 km/h | `--kv-gust-strong` (rust-700, D161) |
| Legend | under the tear: the arrow rule and the gust rule | |

## 2. Data (no new data)
Hours, sky icon, temperature, snow per hour, wind speed and direction, gusts: all from the forecast the Weather screen already has. The example in the proof frames is a declared snow day (Saturday at Hochzillertal, D294 #10): sunny 07 to 12, snow from 13, 5 to 11 cm, gusts 55 km/h 14 to 16.

## 3. States
Dry day: the snow row draws nothing (no "No snow" sentence needed). Forecast missing or broken: the kit's Freshness line in the card head and no chart (the kit's state). Dark: tokens only.
Part-2 (`review/forecast-states.html`, one data set per chart: `hours_chart_html(d, scroll_id)` with `SAT`, `SAT_VALLEY`, `MON`):
- **Valley**: the same snow day at 560 m in Kaltenbach (example data, OPEN_CALLS 5): sunny until 12, light snow 14 to 17 (1 cm an hour), −6° to −1°, calm winds as the kit's valley (from the south in the morning, the north after; arrows up and down, 90°); the long height caption wraps beside the pill (`.kit-hourly-head .kit-card__caption`).
- **Hours scrolled**: the chart scrolled to 13 to 18 (`id="fc-scrolled"`, 6 × 48), the left fade on (`is-scrolled`), as `forecast-full`.
- **Snow example** (review only, Sunday for Monday): the kit's amounts 10, 6, 2, 0, 1 cm; the scale stays 3 cm = 20 dp, more stays at full height and the number says the amount (OPEN_CALLS 16); best skiing 12 to 15.
- The best band, the caption and the aria follow the data set; the next snow card reads "More snow" whenever the shown day snows (`forecast_next`).

## 4. Accessibility
The chart is one `role="img"` with every hour in words; the scroller is focusable (`tabindex="0"`, focus ring inset). Values on white: on-surface (key data 7:1+); the band hours 7:1+ on tertiary-container.

## 5. Android (Compose)
`Row { Column(keys); LazyRow(snap per item) { hour columns } }` with the temperature drawn once on a `Canvas` the width of the row (scrolls with it), the band as a rounded rect behind the head row, arrows as rotated vector paths.

## Changed 11 Nov 2026 (D368)
- Hour by hour is drawn for Today and Tomorrow only (the hourly forecast covers 48 hours). From day 3 the day card `kv-dayfc` takes its place (kit/visual-days.md); no "Best conditions" window there.
