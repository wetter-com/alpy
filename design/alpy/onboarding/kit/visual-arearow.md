# Visual area card: row and reason (kv-arearows, kv-arearow)

Proposed DS addition (10 Nov 2026, D357 #3, D359, D360: V2d "Row and reason", picked over V2c) · CSS `kit-visual.css` section 21 · written by `visual.py` (`area_cards`, run in `apply()` after every recipe; data `AREA_REASONS`) · review copies `review/d359-home-b-full.html`, `d359-home-b-dark-full.html` (`_d357/home/d359-home-build.py`).
Why: Home the evening before looked boring and empty, above all "Tomorrow in your areas" (D357 #3). Each area now says what matters first (its Day score and best window) and why in one line, built only from layouts the app already has: Home Today's area row and the Why V3 reason row (D359: as consistent as possible with the rest of the app).

Changed 11 Nov 2026 (QA G1 fix round 1): larger text and long names (section 3, CSS `kv-arearow__win`, `kv-arearow__keep`, `kv-arearow--stack`, the fit measure `visual.py AREAROW_FIT`); the could-change reason row (section 3); heights corrected (68 dp reason row, cards 144, 72, 56); why Skip tomorrow and Today keep their lists, and how many areas (section 2).

## 1. Anatomy
```html
<section class="kit-home-section" aria-labelledby="ht-areas">
  <div class="kit-section-head"><h2 class="kit-section-head__title" id="ht-areas">Tomorrow in your areas</h2></div>
  <ul class="kv-arearows">
    <li class="kv-capped" style="--kv-cap-w:…">                      <!-- the section's snow load on the first card (kit/visual-cap.md) -->
      <article class="alpy-card kit-card--page kit-link-card kv-arearow" role="link" tabindex="0" data-to="page"
               aria-label="Hochzillertal, your area: great ski day tomorrow, day score 8.2, best skiing 09 to 13; wind at the top from 13:00. Opens the ski area">
        <div class="alpy-list-item alpy-list-item--two kit-row--drill kit-area-row kv-arearow__head" aria-hidden="true">
          <div class="alpy-list-item__text"><span class="alpy-list-item__headline">Hochzillertal</span>
            <span class="alpy-list-item__supporting kv-arearow__best"><span class="alpy-icon alpy-icon--schedule"></span>
              <span class="kv-arearow__win"><span class="kv-arearow__keep">Best skiing</span> <span class="kv-arearow__keep">09 to 13</span></span></span></div>
          <span class="kit-day-score kit-day-score--row kit-day-score--great">…Great 8.2…</span>
          <span class="alpy-icon alpy-icon--chevron-right kit-row-chevron"></span></div>
        <div class="kv-arearow__why" aria-hidden="true">
          <ul class="kv-reasons__list kv-reasons kv-reasons--plain"><li class="kv-reasons__item">…why-wind 40 at 65 %, "From 13:00" over "wind at the top"…</li></ul></div>
      </article><img class="kv-cap" …></li>
    <li><article class="… kv-arearow">…Kitzbühel…</article></li>
  </ul>
</section>
```
| Part | Spec | Token |
| --- | --- | --- |
| List `kv-arearows` | your areas in rank order, one card each, 12 apart; no list chrome | `--alpy-space-12` |
| Card `kv-arearow` | one plain card (one whole rounded card on the page's card light, as Before you go and the tiles); one target: it opens the ski area page (the row's link moves onto it); kit-link-card states (hover, pressed layer; focus ring 2 out). Heights at 1x: **144** with a reason (row 1 72 + row 2 72), **72** row 1 alone with its line (no reason, or "No forecast for tomorrow yet"), **56** row 1 alone with the row-8 words ("Can't judge yet", one-line text) | kit-link-card |
| Row 1 `kv-arearow__head` | Home Today's area row unchanged (D321): the two-line list item, padding 12 top and bottom (72 dp at 1x); name Title/Medium ink; the line = the best window led by the hero's clock (16 dp schedule icon, gap 4, tabular, the icon centred on the first line), the list's supporting style; the row pill right (kit-day-score--row); the chevron. Not a separate control (aria-hidden; the card carries the name). Larger text and long names: section 3 | `--alpy-type-title-medium`, list supporting |
| Divider | a SOLID hairline across the content width, 16 dp in on both sides (the reason list's divider, D350). D360 line rule: the row below describes the SAME area, so a solid line; a dashed tear line only separates two different elements | `--alpy-stroke-hairline`, outline-variant |
| Row 2 `kv-arearow__why` | the Why V3 reason row unchanged (kit/why-rows.md): the picture 40 at 65 %, the value Title/Medium over its meaning Body/Medium, both ink; the row **68 dp** (two lines, border-box, QA F-m4) inside padding 0 16 4, so row 2 is **72** | kv-reasons |
| Snow load | the section's approved load (or the Snow coming peek at 10 cm+) on the first card, the head's extra 6 dp air kept (`.kv-arearows > .kv-capped:first-child`) | `--kv-cap-air` |

The accessible name: the area row's own sentence plus the reason ("…best skiing 09 to 13; wind at the top from 13:00. Opens the ski area"). Nothing else is read (both rows aria-hidden); no hour bars are drawn, so none are named.

## 2. Where
Every "Tomorrow in your areas" section: Home the evening before (hometom, hometom-full, place, `hometom-dark-full`), the brief (brief, brief-full, brief-dark, share), Home with the brief off (homeoff, homeoff-full), Home before a rest day (restday, restday-full, restday-dark), and their states (`row4-states`, `row6-main`, `row6-states`, `row8-states`). Renders: the single frames above (`renders/<id>@2x.png`); the states row by row in `renders/row4-states@2x.png`, `row6-states-1@2x.png` to `row6-states-4@2x.png` and `row8-states-1@2x.png` to `row8-states-3@2x.png` (the one-file `row6-states@2x.png` renders blank: the page is too big for one screenshot; use the four row renders).

**Two lists that stay lists (QA G1-m2, G1-m3; Erfan's call):**
- **"Skip tomorrow"** in the brief (Spitzingsee, "Rain and wind all day") stays the compact list: these are areas to avoid, not choices, so they need no window and no card each; their reason is the row's supporting line. A card per area would give a "skip" the same weight as a pick. Erfan's call: keep it, or give Skip tomorrow the same card with its reason row.
- **"Today in your areas"** on Home Today keeps its list card when the Today | Tomorrow switch flips: today's reason lives in the change card above it ("In your brief → Now"), so a reason row under each area would repeat it. The section changes anatomy with the day on purpose. Erfan's call: confirm, or give Today the same cards.

**How many areas:** every favourite area gets its card, all of them, in rank order (best Day score first; areas without a score last). No cap and no "All your areas" link: favourites are few (the onboarding picks two or three, Settings edits them). At 5 areas the section is about 780 dp (5 x 144 + 4 x 12) before Before you go and the map tiles: Home scrolls, the answer and the first cards stay on top. If favourites ever grow past about 6, a cap with "All your areas" is the next step (a new decision, not drawn).

## 3. States
| State | Drawn |
| --- | --- |
| Healthy | as above; the section's source and age in the head for screen readers only (D256) |
| Could change (QA G1-M2, 11 Nov) | the answer above carries the doubt (its quiet line, help icon). An area whose deciding reason is the uncertain element carries it too, in its reason row: the value unchanged ("From 13:00"), the meaning adds the doubt in ink ("wind at the top, could come earlier"; an end time: "could last longer"); the accessible name says it ("…; wind at the top from 13:00, could come earlier. Opens the ski area"). Same confidence flag as the answer's line; an area whose reason is another element stays as healthy. Drawn: `row4-states` hometom · could change and brief · could change, `row6-states` homeoff · could change (review only: the hometom and homeoff frames scroll just enough that the first card ends 8 dp above the nav bar while the doubt line stays in view, `visual.py REVEAL_JS`; the brief's cards sit under its Why at 1001 dp, so that frame stays at rest and the doubt is in its HTML and accessible name). **Copy is a placeholder, Erfan's call** (QA's other form: the value "From about 13:00"). Source: `visual.py DOUBT_RX`, `DOUBT_PIC`, `DOUBT_WORDS` |
| Stale or late forecast, offline (saved) | the head's Freshness line stays where it was ("Forecast · 11:00", "Saved · 17:00"); the cards stay; the load settles to 6 |
| Area without a score (D137, row 8) | row 1 alone: the name with its approved line ("No forecast for tomorrow yet") or the row-8 words ("Can't judge yet") in the pill's place; no pill, no hairline, no reason; it still opens the page. Review frames `row4-states` hometom · area without a score and `row8-states` hometom · Home, Kitzbühel without a score are scrolled to the section (`data-review-scroll="areas"`, the scrolled bar), so Kitzbühel's card is in view (QA G1-M1) |
| Broken (no forecast) | every card row 1 alone with "No forecast for tomorrow yet" (or "No forecast right now") |
| No reason for the example day | row 1 alone (Home before a rest day: the example Thursday has no deciding reason, so none is invented) |
| Larger text and long names (QA G1-B1, 11 Nov) | row 1 wraps, it never cuts. The name wraps (no ellipsis, no line limit). The window wraps only after "Best skiing": both halves are kept whole (`kv-arearow__keep`), the second line hangs under the text, the clock stays on the first line. When a word still does not fit its column, or the name would need more than two lines beside the pill, the pill drops under the text (`kv-arearow--stack`: a grid, text then the pill 8 dp under it at the text's start line, the chevron centred on both). The pill's height grows with its text (min 32). At 1x with the example names nothing moves (renders byte-identical). Probe (`Sessions/2026-11-06_visual-rollout/qa/fix-G/probe_arearow.py`, board `G1-B1-larger-text-board.png`): 1.15 and 1.3 = the window on two lines beside the pill; 2.0 = stacked; "Saalbach Hinterglemm Leogang" stacks at every scale (two lines from 1.15, three at 2.0); no word cut, no text under the pill. Card heights with a reason: 144 (1x), 178 (1.15), 194 (1.3), 326 (2.0) |
The D359 review comment named a "No score yet" pill for an area without a score; the approved D137 and row-8 wording wins here (the "No score yet" marker means an area the score does not cover, kit/score-marker.md).

## 4. Data
The deciding reason is the one thing that shapes the best window (the end or the start of it): the same element pictures as the brief's Why (`why-wind`, `why-snow`, `why-sun`, `why-cloud`). Example data (`AREA_REASONS`, the D357 Saturday, consistent with the brief): Hochzillertal 8.2, 09 to 13, "From 13:00 · wind at the top"; Kitzbühel 7.8, 10 to 15, "Until 10:00 · low cloud". The app takes it from the same scoring output that writes the Why.

## 5. Android (Compose)
`Card(onClick) { ListItem(headline, supporting = Row(Icon(schedule, 16.dp), Text), trailing = Row(DayScorePill, Icon(chevron))); HorizontalDivider(Modifier.padding(horizontal = 16.dp)); ReasonRow }`. Larger text: headline and window `softWrap = true`, no `maxLines` (never `maxLines = 1, softWrap = false`); the window as "Best\u00A0skiing 09\u00A0to\u00A013" (wraps only after "Best skiing"); the clock aligned to the first line. Measure with `TextMeasurer` at `LocalDensity.current.fontScale` (the name's line count and the longest word against the column beside the pill); if a word does not fit or the name needs more than two lines, use the stacked layout (`Column { text; Spacer(8.dp); DayScorePill }` beside the chevron). The pill: `heightIn(min = 32.dp)` in a `Column(verticalArrangement = spacedBy(12.dp))`; the snow load as on every capped card. iOS: a `Button` with a plain style around the same stack, `Divider().padding(.horizontal, 16)`.


## Changed 11 Nov (D368)
- The window reads "Best conditions 09 to 13" (was "Best skiing"; includes snowboarders). It is 16 dp wider, so the area rows leave out the 16 dp clock to keep the window on one line at 1x (176 dp needed, 160 dp free beside the pill). The answer's caption keeps its clock. Larger text: the QA G1-B1 wrap and stack rules as before. Call to confirm with Erfan (alternative: keep the clock and let the window wrap after "Best conditions").
