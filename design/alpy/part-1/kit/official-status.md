# Official status card (Lifts, Pistes)

Proposed DS addition, approved with row 1 on 29 Oct (D184; moves into the Styleguide and the Figma library with the rest of the kit at the end of the build) (28 Oct 2026, reworked 29 Oct after D172 and the QA fix round, D173) · CSS `kit.css` (Official status card) · gallery `kit.html` · screen `page` (Lifts → `lifts`, Pistes → `pistemap`).
Why: official lift, piste and snow data must stay visually apart from Alpy's forecast and the day score (Define, D11 rule set). D172: one topic per card, the title names the destination ("From the resort" mixed lifts and snow and did not say where it leads). Built on the Section link card (`link-card.md`, `--official`). D173: white like every other card, no grey tonal fill (tonal grey + hairline read as disabled, QA M4); the separation from Alpy's forecast is carried by the outline instead of a shadow and by the source line. D174: no "Official" mark; the Freshness line "Resort website · 16:40" names the resort as the source, and that carries the official signal.

```html
<article class="alpy-card alpy-card--outlined kit-link-card kit-link-card--official" role="link" tabindex="0" aria-label="Lifts, official: 18 of 21 open today. Closed: …. Resort website, 16:40. Opens all lifts." data-to="lifts">
  <div class="kit-card__body kit-card__body--even">
    <div class="kit-link-card__head"><span class="alpy-icon alpy-icon--gondola"></span><h2 class="kit-link-card__title">Lifts</h2><span class="kit-link-card__hint">All lifts</span><span class="alpy-icon alpy-icon--chevron-right"></span></div>
    <p class="kit-official__figure"><span class="kit-official__value">18</span><span class="kit-official__unit">of 21 open today</span></p>
    <p class="kit-official__line">Closed: Wimbachexpress, Kreuzjoch, Platzlbahn</p>
    Freshness line "Resort website · 16:40"
  </div>
</article>
```
| Part | Size | Token |
| --- | --- | --- |
| Card | Section link card `--official`: library Outlined card, white, 1 dp `outline-variant`, no shadow, corner 16, padding 16, gap 12; the whole card is one target | `surface-container-lowest`, `outline-variant` |
| Head | icon 20 (same as the in-area bar item) + Title/Medium ("Lifts", "Pistes") + noun hint ("All lifts" → `lifts`, "Piste map" → `pistemap`) + chevron. Never a verb or Alpy's score in the hint (QA M1: "Plan with day scores" retired) | `alpy-title`, `alpy-on-surface-secondary`, `on-surface-variant` |
| Figure | value Data/Medium tabular + unit Title/Small on the baseline; both say "today" in the evening ("18 of 21 open today", "52 of 60 km open today"), "now" while lifts run | `on-surface` (key data 15:1) |
| Line | one line, two at most, Body/Medium, 4 closer to the figure: what is closed, or the measured snow depth ("Snow on the pistes 45 to 160 cm, valley to top"). Key data: secondary ink, not variant (QA C1, was 5.49:1) | `alpy-on-surface-secondary` (slate-700, 9:1 on white) |
| Freshness | library Freshness line: source and age, always. It is the official signal: "Resort website · 16:40" (or TouriSpo in fallback) says whose data this is; no separate mark (D174) | see states |

## Data states (Lifts / Pistes)
| State | Freshness line | Figure | Line |
| --- | --- | --- | --- |
| Healthy, lifts running | `--live` "Live · resort website · 6 min ago" | "18 of 21 open now" / "52 of 60 km open now" | closed lifts / snow depth |
| Healthy, evening | `--updated` "Resort website · 16:40" | "18 of 21 open today" / "52 of 60 km open today" | as above |
| Degraded (late) | `--degraded` "Resort website · not updated since 09:10" | last values | as above |
| Fallback (TouriSpo) | `--fallback` "TouriSpo base data · no live status" | "21 lifts" / "60 km of pistes" (no open count) | "No live status. Check the boards at the valley station." / "Snow depth not reported" |
| Broken | `--broken` "Lift status not loading" / "Piste status not loading" | `--none` "Not available" | none; the card still opens its tab (which explains) |
All lifts open: line "All lifts open". Status words in the Lifts tab always icon + word (Open, Closed); red text only `alpy-error-text`.
States: as `link-card.md` (hovered 8 % + Elevation/1, pressed 10 %, focused 3 dp ring 2 dp outside).
Compose: `OutlinedCard(onClick)` (default white container); the source line closes the card, no mark in the head. iOS: a `Button` with a rounded stroked container.
