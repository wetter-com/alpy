# Day score

Proposed DS addition · CSS `kit.css` (DAY SCORE) · gallery `kit.html`.
Why: outside the map markers every score is joined to a calm "Day score" label with its day, so it reads as tomorrow's conditions, not a rating of the area (D156, D158, D159).

```html
<div class="kit-day-score kit-day-score--great">
  <span class="kit-day-score__value">8.2</span>
  <span class="kit-day-score__text"><span class="kit-day-score__label">Day score</span><span class="kit-day-score__day">Tomorrow</span></span>
</div>
```

| Size | Square | Number | Label | Day | Use |
| --- | --- | --- | --- | --- | --- |
| `--l` | 56, corner 16 | Data/Medium 28 | Title/Medium | Body/Small | Ski area header, top pick sheet |
| M (default) | 40, corner 12 | Title/Medium 16 tabular | Title/Small | Body/Small | Cards, piste sheet, brief |
| `--s` | 32, corner 8 | Title/Small 14 tabular | none | none | List rows; the list heading carries "day score tomorrow" |

| Band | Class | Square | Number |
| --- | --- | --- | --- |
| Great (7 to 10) | `--great` | `--kit-score-great-container` | `--kit-score-on-great-container` (7.2:1) |
| Good (4 to 6.9) | `--good` | `--kit-score-good-container` | `--kit-score-on-good-container` (7.6:1) |
| Poor (below 4) | `--poor` | `--kit-score-poor-container` | `--kit-score-on-poor-container` (7.9:1) |
| None | – | `--kit-score-none-container` | `remove` icon, day text says why ("No day score for tomorrow yet") |

Label "Day score" `alpy-title` (10.5:1), day `alpy-on-surface-secondary` (9.9:1). Gap 12 (S: 8). Tonal squares on purpose: calmer than a filled badge, which read as a venue rating (D156). Band thresholds are placeholders until Falco defines the scoring (22 Oct part 2).
Not interactive by itself; when it opens "What makes a good ski day", wrap the row in a Text button or list item. Accessible text: "Day score 8.2, tomorrow".
Compose: `Row { Surface(color = scoreContainer, shape = RoundedCornerShape(12.dp)) { Text(tnum) }; Column { Text("Day score"); Text(day) } }`. iOS: `HStack` with a `RoundedRectangle` background.

## Pill (`--pill`): the number and the verdict as one unit (D158, D165)
```html
<div class="kit-day-score kit-day-score--pill kit-day-score--great"><span class="kit-day-score__value">9.0</span><span class="kit-day-score__verdict">Great ski day</span></div>
```
| Size | Number | Verdict | Padding, corner |
| --- | --- | --- | --- |
| default (map sheet header, cards) | Data/Medium 28 | Title/Medium | 4 12, corner medium 12 (about 40 high) |
| `--l` (ski area page header) | Data/Large 44 | Title/Large | 6 16 |
Colours: the band's container and on-container (Great 7.2:1, Good 7.6:1, Poor 7.9:1); None: `surface-container` with `remove` and the reason ("No forecast for tomorrow yet"). The verdict is as visible as the number, so the unit reads "a great ski day", never "a 9.0 resort". Not interactive (no ripple, no chevron); it sits under the area name, never beside it like a review badge.

## Copy
The score stays a 1 to 10 number for tomorrow's conditions (sun, wind chill, rain, temperature in lift hours; the formula is ours, part 4). The copy has one job: make the subject **the day**, never the venue.

### Three candidate systems
| | A · "Day score", sharper | B · "Ski conditions" | C · Verdict-led "Great ski day" (**recommended**) |
| --- | --- | --- | --- |
| Noun | Day score | Conditions | Ski day (verdict + day) |
| How the day attaches | "Day score · tomorrow" | "Tomorrow's conditions" | "Great ski day tomorrow" / "… Saturday" |
| Map marker | 9.0 (number only, D157) | 9.0 | 9.0 |
| Map sheet header | 9.0 · Day score tomorrow | 9.0 · Tomorrow's conditions | **9.0 Great ski day** (context line "Top pick tomorrow") |
| Ski area page header | 9.0 · Day score, Saturday | Conditions Saturday: 9.0 | **9.0 Great ski day** · Saturday (pill L) |
| List heading / rows | "Day score tomorrow" / 8.2 | "Conditions tomorrow" / 8.2 | "**Tomorrow in your areas**" / row: name + "Great · 8.2" (S square + verdict word) |
| Notification | "Best tomorrow: Hintertux, day score 9.0" | "Best conditions tomorrow: Hintertux, 9.0" | "**Hintertux: great ski day tomorrow, 9.0**" / "Best from 08 to 13. Skip Spitzingsee." |
| Piste sheet | Day score 9.2 · this piste, Saturday | Conditions on this piste: 9.2 | "**9.2 Great on this piste**" · Saturday |
| Hourly strip | Great / Good / Poor hours | same | "Best 08 to 13" + Great / Good / Poor (the same three words as the verdict) |
| One-time explainer | "Day score: tomorrow's conditions. Not a rating of the ski area." | "Conditions: sun, wind, rain, cold." | "**9.0 means a great ski day tomorrow**" / "Sun, wind, rain and cold in lift hours." |
| Link | "What is the day score?" | "How conditions are scored" | "**What makes a great ski day ›**" |
| Strength | Keeps D159, one term everywhere | Neutral, weather-like | Answer first (brand voice); the subject is the day, so it cannot read as a venue rating; one vocabulary from marker to hour strip |
| Risk | "score" still reads like a rating next to a place name (D156) | "conditions" is vague and sounds like the snow report; the number floats without meaning | Verdict bands must be defined (Falco's scoring); "Poor ski day" must stay candid, not alarming |

**Recommendation: C.** It answers before it explains (decisive, candid, brand voice), it names what is rated (the ski day, tomorrow) in the label itself instead of in a disclaimer, and the verdict words are the ones the hour strip already uses, so the system has one vocabulary. "Day score" stays the internal and help-text term ("the 9.0 is tomorrow's day score").

### Rules (C)
- Verdict words by band (placeholders until Falco sets the scoring): Great ski day 7.0 to 10, Good ski day 4.0 to 6.9, Poor ski day below 4. Pistes: "Great on this piste".
- Always the day: "tomorrow", a weekday ("Saturday") or "today"; never a score without its day outside the map markers.
- The number follows the verdict in text ("great ski day, 9.0"), leads in the pill (big number, words beside it).
- No score: "No forecast for tomorrow yet" (no number, no bar, D137). Off-season: "No ski days scored until the season starts".
- German draft: "Super Skitag morgen · 9,0", "Guter Skitag", "Schwacher Skitag" (du-form elsewhere).
- Applied in this run: story 1 notification, marker accessible names, map sheet (mapfirst, skipped), coach mark.

## Was (`--was`, row 5): an earlier value as plain text
Added 2 Nov 2026 (row 5 fix round, QA Q7). Used ONLY inside the change card (`status-card.md`) for the value Alpy gave in last night's brief, before "→ Now" and the current row pill.
```html
<span class="kit-day-score kit-day-score--row kit-day-score--was"><span class="kit-day-score__verdict">Great</span><span class="kit-day-score__value">8.2</span></span>
```
| Part | Look | Token |
| --- | --- | --- |
| Container | no fill, no outline, no padding: plain figure text on the card (an outlined capsule read as a tappable chip, QA Q7) | `--_c: transparent` |
| Verdict + number | the row pill's type (Label/Large + Title/Small tabular), muted | `alpy-on-surface-secondary` (9.9:1 on white) |
Label above it: "In your brief" (never "Last night": it is last night's forecast for today, not last night's conditions). Not interactive, one state. The approved pills (`--pill`, `--row`, squares) are unchanged.

## Changed 4 Nov 2026 (D251): piste copy, loading and none
- **Piste copy**: "9.2 Great on this piste" → "9.2 Great conditions tomorrow" (3D map piste sheet); piste lists head "Conditions tomorrow" (rows keep "Great 9.2"). Area-level copy (Home, map, page) unchanged.
- **Loading** `kit-day-score--loading` (proposed, D251): the score can arrive minutes after the screen (client-side scoring fallback, 4 Nov meeting). The pill keeps its place and shape in the None tone (`--kit-score-none-container` / `--kit-score-on-none-container`): the library circular progress (indeterminate) at icon size 20 (24 in `--l`), 2 dp track, with a faint full track (`outline-variant`) so a still frame still reads as a ring, + "Checking conditions" (Title/Medium). No number, no bars, no Freshness line until there is a value. `--l` keeps a 56 min height so nothing jumps when the score lands. One ring per screen; other score places wait as library Skeletons (`kit-skeleton--pill` 88 x 32, `--name` 136 x 24, `--strip` full width x 40, flat, never bars). `role="status"`, name "Checking tomorrow's conditions". Reduced motion: the library stops the spin.
- **None** `kit-day-score--none` (D137, look proposed D251): an area the score does not cover yet: the same neutral pill, library `remove` icon 20 + "No day score here yet"; default size everywhere (on the ski area page too: a final state, calmer than an L block of grey). No hours, no explainer link; the rest of the screen works as usual.
Compose: `Surface(color = scoreNoneContainer, shape = RoundedCornerShape(12.dp)) { Row { CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp); Text("Checking conditions") } }`. iOS: `ProgressView().controlSize(.small)` in the same capsule.
Review: `review/d251-states.html` (B1, B2).

## Changed 11 Nov 2026 (QA G2, larger text): the row pill grows with its text
The row pill (`kit-day-score--row`: Home Today's areas, the area cards, Pistes, the Resort tab, the map sheet, the brief) had a fixed 32 dp height, so its text spilled out of it at font scale 2.0. It now grows with its text: `min-height` 32 (the library `container-xs`), height auto, border-box (kit-visual.css section 12, after the map tile rules; the area card had it since QA G1-B1). 1x is unchanged: a layout snapshot of the 43 frames that carry a row pill or a map tile is identical before and after. Pills with their own height (the change card's step pill, 40) keep it. Compose: the pill `Surface` with `Modifier.heightIn(min = 32.dp)`, never a fixed `height`.
