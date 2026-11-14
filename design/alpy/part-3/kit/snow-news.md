# Snow news card

Proposed DS addition (3 Nov 2026, row 6, main state only) · CSS `kit.css` (ROW 6) · screen `homebefore`.
Why: the snow building up at your areas is the reason to look before the trip (D106, O5). Shown in the app only: no push before the trip (D242).

## Anatomy
Page card (white, Elevation/1), body padding 16 even, gap 12:
| Part | Spec |
| --- | --- |
| Head row | context "Snow news" (Label/Small prominent) + Freshness "Resort websites · 06:40" (official resort data: the source line carries it, D173) |
| Title | Title/Large `alpy-title`, the news in plain words: "Fresh snow overnight" |
| Stats | your areas as equal columns (2 per card, a 1 dp `outline-variant` hairline between, 16 padding): value Data/Medium (28/32, 800) `on-surface` (ink: official resort data, as `.kit-official__value` on the Pistes card; Alpy forecast values are `alpy-title` blue, QA V4) tabular + unit Title/Small, gap 4; area Body/Medium `alpy-on-surface-secondary` under it. Every value has the same shape (D216) |
| Spot | library `spot-fresh-snow` 64, frameless, right |
Not interactive (no link: the areas open from Home's other cards). More than 2 areas: the 2 with the most new snow (to confirm).

## States (built 4 Nov 2026: `review/row6-kit.html`, `review/row6-states.html` row 2)
| State | Change |
| --- | --- |
| Healthy (main) | as above, "Resort websites · 06:40" |
| No new snow | the card is not shown (no "0 cm" news) |
| Stale | yesterday's report: title "Fresh snow yesterday", Freshness degraded "Resort websites · Mon 16:40" (the weekday in every age line, as the forecast's "Forecast · Mon 17:00", QA M2); values stay |
| Directory (fallback) | the same card from the ski area directory (TouriSpo, never named on screen): Freshness fallback "Ski area directory · 07:15". Assumption for Rajat: only if the directory carries a daily snow report (TouriSpo is static base data in the context); otherwise the broken line shows (QA M5) |
| Offline | Freshness fallback "Saved · 06:40" |
| Broken | no card; ONE quiet line in its place (`kit-warning-none` look + `cloud-off`): "Snow news is not loading right now." so the absence is not read as "no new snow" |
Not interactive in every state.

Compose: `Card { Row(context, freshness); Text(title); Row { Row(Modifier.weight(1f)) { stat; VerticalDivider; stat }; Image(spot) } }`. iOS: the same.

## r6 look on Home: "Snowfall on the line" (8 Nov 2026, D334 #1, D335 #6, D336 #1 #4, D337 #1; kit-visual section 17)
The kit card above is the kit layer (kit.html shows it). On every Home frame the kit-visual pass (`visual.py` `snow_news`, drawing in `snow_news_art.py`, ported from `_d336s/`) draws the same data as a picture; `gen_row6.py` `snow_card()` holds the data (three favourites).

```html
<div class="kv-capped" style="--kv-cap-w:348px;--kv-cap-h:40.7px;--kv-cap-edge:21px;--kv-cap-ov:10px">
  <article class="alpy-card kit-card--page kit-snow kv-sl kv-sn" aria-labelledby="bf-snow">
    <div class="kv-sl__pic"><svg class="kv-sl__art kv-sn__art" viewBox="0 0 328 141" aria-hidden="true">…glassy flakes, one curve, the hairline base, a dot per amount (D340)…</svg>
      <h2 class="kit-snow__title" id="bf-snow">Fresh snow overnight</h2></div>
    <div class="kit-card__body kit-card__body--even">
      <ul class="kv-sl__list" style="--n: 3" aria-label="New snow overnight at your areas, most first">
        <li class="kv-sl__item" aria-label="Hochzillertal: 16 centimetres, first of your 3 areas" style="--ay: 81.5px; --x: 62.7px">
          <span class="kv-sl__amt" aria-hidden="true"><span class="kv-sl__num">16</span><span class="kv-sl__unit">cm</span></span>
          <span class="kv-sl__name" aria-hidden="true">Hochzillertal</span></li> …
      </ul>
      <span class="kit-sr-only">Resort websites · 06:40</span>
    </div>
  </article>
  <img class="kv-cap" src="../assets/visual/cap-18.svg" alt="" aria-hidden="true">
</div>
```
| Part | Spec |
| --- | --- |
| Card | the library white page card (no sky, no hatching, no context label "Snow news": D334 #1, D336 #1), 183 dp with three areas |
| Title | unchanged (Title/Large `alpy-title`), on the picture's air at 16 / 16 |
| Picture | 328 x 125 dp (D340: the air under the title 16 dp, was 36), edge to edge at the card's top (clipped by its corners). The new snow at each area to scale from zero (the leader = 34 dp) as ONE smooth curve (blue-300, 1.5 dp; eased between the areas, flat at each amount) over a pale blue-100 fill that fades toward the base; last night's surface as a solid hairline (outline-variant, no dashes); a small dot (3.25 dp, white with a blue-400 ring) where each amount sits; no I-beams (D340 #1: "too colourful for no reason, a bit chaotic") |
| Amounts | ride their own surface, 4 dp over its dot: Label/Medium digits + Body/Medium "cm", `on-surface` (key data 15.7:1 Light, 12.6:1 Dark) |
| Names | Title/Small `alpy-title`, centred under each column, 10 dp under the base line, at most 2 lines |
| Snowfall | THE Alpy snowflake (kit/visual-snowflake.md, D341: the glassy beads read as water drops), blue-300, near 6.4 to 8 dp at .75, far 4.2 to 5.2 dp at .5 (D342), centres 17 dp apart; **0.3 flakes per reported cm over each area** (16 / 12 / 8 cm = 5 / 4 / 2, 9 in the example after keep-outs; was 0.6 in two depths), none over an area without a report; every flake's edge 12 dp or more from any text box, 6 dp over the surface, inside the card; seeded (stable for a value set). Decoration (aria-hidden, 2.0:1 and 1.5:1) |
| Snow load | on the card's top edge (kit/visual-cap.md), its tier from the card's own max: 16 cm = the 10 to 24 cm tier, 18 dp; not fresh: the settled 6 |
| Order | most first; an area without a report last ("No report", ink, no dot, a hollow ring on the base line, the layer fades out before its column: no thickness claimed); more than 3 favourites: the 3 with the most (to confirm, Falco) |
| This week | no load (one per viewport, on the card whose data earns it; PLAN default 4) |

### States (r6)
| State | Card | Load |
| --- | --- | --- |
| Healthy | as above; the Freshness only for screen readers (D256) | tier from the max (18) |
| Stale | title "Fresh snow yesterday"; the degraded Freshness "Resort websites · Mon 16:40" closes the card; picture and flakes drawn (the snow did fall: title and line say when) | settled 6 |
| Directory | fallback "Ski area directory · 07:15" closes the card | settled 6 |
| Offline | fallback "Saved · 06:40" closes the card (and the page's offline banner) | settled 6 |
| One area not reported | Kitzbühel last, "No report" (`review/row6-kit.html`) | tier from the reported max (18) |
| Broken | no card; the one quiet line (unchanged) | none |
| No new snow | no card | none |
Data: Hochzillertal 16, Kitzbühel 12 = the approved card; Hintertux 8 = EXAMPLE DATA (the third favourite). Contrast and keep-outs measured in `_d336s/renders/measure.json`.
Motion (spec): on the first open after a new report the new snow rises from the base line (480 ms, emphasized decelerate, 60 ms stagger by rank); the flakes fall 12 dp and stop (1.6 s); nothing loops. Remove animations: drawn in place.
Compose: M3 `Card`; the picture ONE `Canvas` drawn from the values (the curve `Path` with `cubicTo`, `Brush.verticalGradient`, the hairline, the dots, `drawCircle` with `Brush.radialGradient` per flake from a seeded generator with the measured text boxes as keep-outs); names and amounts as `Text` placed from the same layout; the load `Modifier.snowCap(depth)`. iOS: SwiftUI `Canvas`, the same.

### Larger text (Fix 1 #9, 8 Nov 2026, QA C-M4; kit-visual 17b)
The picture's text (the title on its air, the amounts on their surfaces) and its flakes are placed for 1x text, and three names share 304 dp. So:
- **Names never break inside a word** (`overflow-wrap: normal`; was `anywhere`, which made "Hochzillert / al" at 1.3x). They wrap between words, two lines at most.
- **The card stacks** (`kv-sl--stack`) when the text is larger than 1x (Android `fontScale > 1.0`; the 1.15 step already pushes "Hochzillertal" past its column) **or** the longest word of a name does not fit its column (any scale, any name).
- **Stacked anatomy:** the title in the card's flow above the picture (Title/Large, wraps freely); the picture without any text (the base line, the curve and its dots, the flakes), its empty top air tucked 40 dp under the title (the highest flake stays 12 dp or more under it: 16 measured at 1.5x); then one row per area in rank order, the name at the start (Title/Small, wraps between words), the amount at the end (Label/Medium + Body/Medium unit), 8 between rows. Nothing overlaps at 1.15, 1.3, 1.5 or 2.0 (scratch renders, `Sessions/2026-11-06_visual-rollout/boards/fix1@2x.png`).
- Screen readers read the same list in both layouts (each row keeps its aria-label).
- Build: HTML `visual.py SN_REFLOW` (one measure per page; a frame at 1x never stacks). Compose: `LocalDensity.current.fontScale` and a `TextMeasurer` pass over the names.

### More snow on Weather (D340 #4, 8 Nov 2026; kit-visual 17c)
The Weather tab's More snow / Next snow card takes this picture's flakes in place of its spot art (five Alpy snowflakes since D341, 92 x 72 dp, aria-hidden): one illustration per card; at 10 cm or more the player's character peeks over it (kit/visual-peek.md, `peek-moresnow-nussi`).
The More snow card's flakes are the same snowflake (five, 4.6 to 8 dp, D341, D342).
