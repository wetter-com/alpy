# Top pick card

Proposed DS addition (2 Nov 2026, row 4) · CSS `kit.css` (ROW 4) · screens `hometom`, `brief` (+ `share` behind the sheet) · states `review/row4-states.html` · parts `review/row4-kit.html`.
Why: Home and the brief lead with the answer (D148, 22 Oct part 2): where it is best tomorrow. One card, two contexts. Built from approved parts: the page card (`area-page.md`), the map sheet header (`map-sheet.md`: context, name, Day score pill), the hour strip (`hour-bars.md`) and the quick-facts rows (`area-tab.md`); new is only the head with the spot and the Why block.

```html
<article class="alpy-card kit-card--page kit-pick" aria-labelledby="pick">
  <div class="kit-card__body">
    <div class="kit-card__row"><span class="kit-card__context">Top pick tomorrow</span> [Freshness line, Home only] </div>
    <div class="kit-pick__head">
      <div class="kit-pick__text"><h2 class="kit-pick__name" id="pick">Hintertux</h2>[<p class="kit-pick__sub">Within reach of Kaltenbach</p>, brief only]
        <div class="kit-day-score kit-day-score--pill kit-day-score--great"><span class="kit-day-score__value">9.0</span><span class="kit-day-score__verdict">Great ski day</span></div></div>
      <img class="kit-pick__spot" src="…/illustrations/spot-plan-ready-light.svg" alt="">
    </div>
    [hour strip]
    [Home: edge Text button "Open tomorrow's brief ›" (before 19:00: quiet line "Your ski brief comes at 19:00")]
    [Brief: <div class="kit-pick__why"> "Why" + quick-facts rows </div> + edge Text button "Open Hintertux ›" → the pick's ski area page]
  </div>
</article>
```
| Part | Size | Token |
| --- | --- | --- |
| Card | library Card on white, no edge, Elevation/1, corner 16, padding 16 16 8 (the link keeps its 48 target; before 19:00 without a link: 16), gap 12 | `surface-container-lowest`, `elevation-1` |
| Context row | Label/Small Prominent left: "Top pick tomorrow" (the map sheet's words, QA Q6); the share picture says "Top pick" (its brand line carries the day); Home: Freshness line right ("Forecast · 17:00"); brief: none (D11) | `on-surface-variant` |
| Head | text column + spot, gap 12, centred | |
| Name | Headline/Small, one line at 360 dp; the same name as on the map markers and every other screen ("Hintertux", QA Q3) | `alpy-title` |
| Sub (brief) | one line Body/Medium, 2 under the name ("Within reach of Kaltenbach": the brief picks within reach of the stay; never a travel time, D233) | `alpy-on-surface-secondary` |
| Pill | Day score pill default (Data/Medium + Title/Medium), 8 under the name; copy C ("9.0 Great ski day") | band container / on-container |
| Spot | library `spot-plan-ready-light.svg` (a flag on the summit = the pick), 88 wide, frameless (D177, D178); 64 (`--s`) inside the share picture | art |
| Hour strip | `hour-bars.md` large strip, best chip "Best skiing 08 to 13", legend, lift bracket | |
| Link | edge Text button S, the ONE action of the card (D172, D215): Home "Open tomorrow's brief ›" → brief; brief "Open Hintertux ›" → the pick's ski area page (QA Q12) | `on-surface` |
| Why (brief) | hairline on top (`outline-variant`), 16 padding, 4 more above; label "Why" (Label/Small Prominent); rows: icon 20 `on-surface-variant` + Body/Medium with the value bold (Title/Small), gap 8 | quick facts |

## States
| State | Change |
| --- | --- |
| Healthy | as drawn |
| Could change | one quiet line under the strip (`kit-could-change`, help icon, Body/Small, as on the Weather tab, D197, D207): "Wind could come before 14:00. If it does, we tell you at 06:30." No chip, no banner |
| Fallback (offline, saved) | Home: Freshness `--fallback` "Saved · 19:00" + offline banner on the page; brief: offline banner only (no age inside the brief) |
| Degraded (forecast late) | Home: Freshness `--degraded` "Forecast · 11:00" + degraded banner on the page; brief: the library degraded Data state banner on top, "Made from the 11:00 forecast. The 17:00 one is late." (D11 drops the age of healthy data, not a caution, as D205) |
| Broken (no forecast, no brief) | the card is not shown; the broken banner on the page says what happens next (Home) |
| Before 19:00 (Home) | the card already shows the answer from the 17:00 forecast (as the Map tab does, D148) with its Freshness line; in place of the link one quiet line (`kit-could-change` look, `schedule` icon): "Your ski brief comes at 19:00" (nothing to open yet, QA Q4) |
Not interactive itself; the link is the target. Accessible: the pill reads "Great ski day tomorrow, day score 9.0"; the strip has its own `aria-label`.
Compose: `Card(colors = surfaceContainerLowest, elevation = 1.dp) { Column(spacedBy(12.dp)) { Row(context, Freshness); Row(verticalAlignment = CenterVertically) { Column(Modifier.weight(1f)) { Text(name); DayScorePill() }; Image(spot) }; HourStrip(); … } }`. iOS: the same stack; the spot as an `Image` at 88 pt.

## Related lists in the brief (composition, no new part)
- **Tomorrow in your areas / Skip tomorrow**: library List items (two-line, interactive) in a page card (`kit-card--list`), name + one supporting line in the same shape on every row ("Best skiing 09 to 13"; a skipped area says why: "Rain and wind all day"), the row pill "Great 8.2" / "Poor 3.4" (`kit-day-score--row`, copy C), chevron → that ski area page (EVERY row, QA Q8). When the top pick is one of your areas, "Tomorrow in your areas" does not repeat it (QA Q9). "Skip tomorrow" lists your areas or areas within reach of the stay that score Poor (QA Q17; Spitzingsee is example data, kept as on story 1). No leading mark: the section title says whose areas they are, and the full supporting line needs the width (D216). Missing score: no pill, "No forecast for tomorrow yet" (D137).
- **Before you go** (day-of checklist, 22 Oct part 2): the quick-facts rows in a page card, compact (`kit-facts--compact`: icon 20 + Body/Medium, value in Title/Small), one or two lines, not tickable. Each line pairs the thing to bring with the reason in numbers or plain words, one line each ("Buff and goggles: feels −12° up top": felt temperature, like the "Feels like" stat, QA Q18).


**Area rows (D234):** the place name uses `kit-area-row` (Title/Medium, `--alpy-title`), like the names on the area cards; the supporting line stays Body/Medium.

## Changed 4 Nov 2026 (D251): lean on Home
Home was too texty (journal 17, Erfan: the clutter on the first Home is important feedback). On **Home only** (`hometom`, `homeoff`, `hometoday`, `homebefore`, `restday`), the hour strip inside this card drops its colour key (`kit-hour-legend`) and its lift-hours bracket (`kit-hour-strip__lifts`): the pill colour and the "Best skiing 08 to 13" chip already carry the meaning, and the strip's accessible name still says the lift hours. The brief, the map sheet and the ski area page keep the full strip. Under the card, "Tomorrow in your areas" rows are one-line list items on Home (name + row pill + chevron, no "Best skiing 09 to 13" line); a row without a score keeps its state line ("No forecast for tomorrow yet"). Generator: `lean_home()` in `gen_row4.py`, applied to every Home body.

## Changed 4 Nov 2026 (D256, QA)
The brief's top pick card uses the lean strip too (no colour key, no lift bracket; D256 app-wide), and has no "Within reach of" line. The D251 note "the brief keeps the full strip" is superseded. Only the share picture keeps the full strip (`share-sheet.md`): it leaves the app.
