# Status card (change) and closure card

Proposed DS addition (2 Nov 2026, row 5) · CSS `kit.css` (ROW 5) · screens `hometoday` (change), `live` (closure) · main states of the closure rework `review/row5-rework.html`, `renders/row5-rework@2x.png` · states `review/row5-states.html` · parts `review/row5-kit.html`, `renders/row5-kit@2x.png` · gallery `kit.html#row5`.
Why: Home Today leads with ONE piece of news, answer first: what changed since last night's brief (morning) or which lift closed (on the mountain). The change card uses the title pattern Erfan chose for the brief card (D229: a flat 24 dp status disc before the title words) and the brief card's text-plus-spot layout. The closure card is the one exception: a 40 dp mark (no spot), because a closure is the one card that must read as serious at a glance (D237; Claude's call, listed for Erfan, fix round E1). The 24 dp disc stays the pattern for every other status (change card, brief card, the red answers on `lastlift`). Plain words, never "score" outside the pill (D221). Status never by colour alone: the disc is decoration (`aria-hidden`), the title words carry the status.

```html
<!-- change (Alpy forecast): page card -->
<article class="alpy-card kit-card--page kit-status-card kit-change" aria-labelledby="td-change">
  <div class="kit-card__body">
    <div class="kit-card__row"><span class="kit-card__context">Since last night's brief</span>[Freshness "Forecast · 06:00"]</div>
    <div class="kit-status-card__top">
      <div class="kit-status-card__text">
        <h2 class="kit-status-card__title" id="td-change"><span class="kit-status-disc kit-status-disc--alert" aria-hidden="true"><span class="alpy-icon alpy-icon--wind-gust"></span></span><span>Wind at Hochzillertal</span></h2>
        <p class="kit-status-card__body">Wind from 10:00, so ski there early. Hintertux is still great.</p></div>
      <img class="kit-status-card__art" src="…/illustrations/spot-morning-update-light.svg" alt="">
    </div>
    <div class="kit-change__delta" role="img" aria-label="Hochzillertal today: in your brief great, 8.2; now good, 5.4">
      <span class="kit-change__step"><span class="kit-change__when">In your brief</span><span class="kit-day-score kit-day-score--row kit-day-score--was">…Great 8.2…</span></span>
      <span class="alpy-icon alpy-icon--arrow-forward kit-change__arrow"></span>
      <span class="kit-change__step"><span class="kit-change__when">Now</span><span class="kit-day-score kit-day-score--row kit-day-score--good">…Good 5.4…</span></span>
    </div>
  </div>
</article>
```

| Part | Size | Token |
| --- | --- | --- |
| Card, change | page card (library Card on white, no edge, Elevation/1), corner 16, padding 16, gap 16 (context row 12 to the title) | `surface-container-lowest`, `elevation-1` |
| Context row | Label/Small Prominent left ("Since last night's brief" / the area name) + library Freshness line right (always: outside the brief, D11) | `on-surface-variant` |
| Title | Title/Large, wraps to 2 lines at 360 dp; disc 24 (`kit-status-disc`, D229) before the words, gap 8, 2 down so it centres on the first line | `alpy-title` |
| Body | one line, two at most, Body/Medium: when, why (only when the source gives it), the answer ("Hintertux is still great"; "18 of 21 still open") | `alpy-on-surface-secondary` |
| Spot | a library spot, 64, frameless (D177, D178): change worse `spot-morning-update`, change better `spot-fresh-snow` (the closure card has no spot, D237) | art |
| Delta (change only) | after a hairline, 16 above: two steps 12 apart with an `arrow-forward` 20 between; each step = label (Label/Small Prominent, "In your brief" / "Now": the old value is last night's FORECAST for today, never last night's conditions, QA Q7) over the value. The old value is `kit-day-score--was` (spec in `day-score.md`): plain text, verdict and number in muted ink, no fill, no outline, no padding (nothing that looks tappable); the new one is a row pill (`kit-day-score--row`, copy C) | `outline-variant`, `alpy-on-surface-secondary` |

## Status disc colours (`.kit-status-disc`, D229; row 5 adds cause glyphs; the closed mark is the closure card's own 40 dp mark, below)
| Modifier | Fill / glyph | Used for | Glyph |
| --- | --- | --- | --- |
| (default) on | `alpy-success` / `alpy-on-success` | a change for the better, a lift open again, "Ski brief on" | `check`, or the cause (`fresh-snow`) |
| `--alert` | `--kit-status-alert-container` (amber-300) / `--kit-status-on-alert` (amber-700) | a change for the worse, "brief can't reach you" | the cause (`wind-gust`) or `kit-icon--priority-high` |
| `--error` (row 5, D238, D239) | `md-sys-color-error` / `on-error` | danger: "Head down now" (under 30 min), "Hochzillertal II is closed" on `lastlift`. Only the disc is red: the words next to it and any instruction under them stay in ink (D239) | `kit-icon--priority-high`, `kit-icon--block` |
The cause glyph says WHAT changed at a glance; the colour says better or worse; the words say both. Dark (draft): success, caution and error roles of the dark theme.

## Variants and states
| Variant / state | Look |
| --- | --- |
| Change, worse | amber disc + cause glyph, delta to a lower verdict (Great 8.2 → Good 5.4) |
| Change, better | green disc + cause glyph, "More fresh snow at Kitzbühel", "Better than last night's forecast. Hintertux is still your top pick." (a forecast change: no measured amount under the "Forecast" line, QA Q20), delta upward (Great 7.8 → Great 8.6): the same 06:30 note goes out |
| No change | **no card**: one quiet line in its place (`kit-warning-none` look, `check-circle`): "No change since last night's brief". No 06:30 note was sent |
| Change, offline | Freshness `--fallback` "Saved · forecast 06:00" (the forecast keeps its own age, QA Q19); the offline banner on the page |
| Recheck late / forecast broken | no card (we do not know what changed); the page banner says it |
Lift counts (QA Q4, same shape as `official-status.md`): "<n> of <m> open today" before the lifts run, "open now" while they run. The closure card carries no count (the area row shows it).
Interaction: the cards themselves are not interactive. The closure action has the library Filled button states (hovered, pressed, focused; disabled not used). TalkBack: the change delta is one `role="img"` with "in your brief great, 8.2; now good, 5.4".

Copy rules: the title names the thing and what happened, in plain words ("Wind at Hochzillertal", "More fresh snow at Kitzbühel"); the place name is the same on every screen ("Hintertux", never "the glacier"); the reason for a closure only when the resort website gives one (to confirm with Rajat: the scraper's reason field); never "score dropped" (D221).
Compose (change): `Card { Column(spacedBy(16.dp)) { Row(context, Freshness); Row(verticalAlignment = CenterVertically) { Column(Modifier.weight(1f)) { Row(spacedBy(8.dp)) { StatusDisc(); Text(title) }; Text(body) }; Image(spot, Modifier.width(64.dp)) }; [HorizontalDivider; Row(delta)] | [Button(Modifier.fillMaxWidth().height(56.dp))] } }`. iOS: the same stack; the disc as a 24 pt `Circle` with an SF-like line glyph from the Alpy set.

## Closure card (`kit-closure`), rework 3 Nov 2026 (D237), polish 3 Nov (D238)
**Proposed DS addition.** Fix round 3 Nov (`review/row5-rework-qa.md`: V4 table rows, V5 caution line last, M6 wrap, E1; previous markup in `before_row5_fix2/`). Replaces the outlined closure variant with the minus disc and the storm spot (rejected D237; markup in `before_row5_rework/`) and the D237 rework (small context label stacked above the red title, rows with the time only; rejected D238, markup in `before_row5_polish/`).
Why: a lift closure is the one piece of bad news on the mountain. It reads as serious at a glance (red title, a clear closed sign), stays short (why, since when), and leads to one action. Red is an accent on a white card (D115, D116, D160, D163): on the mark and the short title only, never on the "why · since" line or the table rows (D239); status never by colour alone (the block sign + the word "closed"). Same rhythm as the top pick card (`top-pick-card.md`): a context row across the top, then the head. Head grammar on Home row 5 (V5): the closure card is NEWS (context row + mark + red title, not a link, its one action is the button); the last lift card is a LINK card (icon + Title/Medium + chevron, as the official cards on `page`). Both put a caution Freshness line in the same place: last, left, under the card's text (on the closure card above its button).

```html
<article class="alpy-card kit-card--page kit-closure" role="status" aria-label="Lift closed in Hochzillertal: Wedelexpress, wind at the top, since 10:42.">
  <div class="kit-card__body">
    <div class="kit-card__row"><span class="kit-card__context">Hochzillertal</span></div>
    <div class="kit-closure__head">
      <span class="kit-closure__mark" aria-hidden="true"><span class="alpy-icon kit-icon--block"></span></span>
      <div class="kit-closure__text"><h2 class="kit-closure__title">Wedelexpress closed</h2><p class="kit-closure__body">Wind at the top · since 10:42</p></div>
    </div>
    [several closures: <ul class="kit-closure__items" aria-label="Closed lifts">
      <li class="alpy-list-item alpy-list-item--two kit-closure__item"><div class="alpy-list-item__text"><span class="alpy-list-item__headline">Wedelexpress</span><span class="alpy-list-item__supporting">Wind at the top</span></div>
        <span class="kit-ride-time"><span class="kit-ride-time__value">10:42</span><span class="kit-ride-time__note">closed</span></span></li>…
      [more than 3: <li class="kit-closure__more">And 2 more</li>]</ul>]
    [caution Freshness, only when not live: <span class="alpy-freshness alpy-freshness--fallback">…Saved · 10:43</span>]
    <button class="alpy-button alpy-button--filled alpy-button--m">See open lifts</button>
  </div>
</article>
```

### Anatomy and measurements (dp)
| Part | Size | Token |
| --- | --- | --- |
| Card | page card: white, Elevation/1, corner 16 (`corner-large`), padding 16 all round, gap 16. The first card on `live` | `surface-container-lowest`, `elevation-1` |
| Context row | `kit-card__row`, min 20: the area (Label/Small Prominent). 12 to the head (gap 16 minus 4) | `on-surface-variant` |
| Mark | 40 disc (`size-container-s`) with the closed sign 28 (`size-icon-fab-m`): `kit-icon--block`, the Material block sign (ring + slash) in the Alpy line style, session icon `assets/icon-block.svg` (moves to the library at the finish step). Top-aligned with the title (M6: a title that wraps keeps the mark on its first line). Decorative (`aria-hidden`) | `md-sys-color-error` / `on-error` (5.6:1) |
| Head | row, gap 12, top-aligned: mark + text (title over body, gap 2). The text column is at least 40 high and centres its content, so a title alone ("2 lifts closed") centres on the mark | |
| Title | Title/Large 22/28, the lift + "closed" ("Wedelexpress closed", "2 lifts closed"); at most 2 lines (long or German lift names wrap; a lift name never breaks inside, `&nbsp;` in "Hochzillertal&nbsp;II") | `alpy-error-text` (red-750, 8.2:1) |
| Body | Body/Medium 14/20, one line: why · since ("Wind at the top · since 10:42"); the reason only when the resort website gives one (Rajat: the scraper's reason field); without a reason: "Since 10:42". Tabular figures | `alpy-on-surface-secondary` |
| Items (2 or more closures) | a small table across the full card width (no indent, no empty gutter under the mark, V4): one library two-line List item per lift, not interactive, min 72 (`size-list-item-two-line`), padding 12 0, gap 16, a hairline above each: the name Title/Medium 16/24 (bold, D234) over the reason Body/Medium (D238); trailing `kit-ride-time` (the same column as the ride rows on `lastlift`): the time it closed Title/Medium (tabular) over "closed" Label/Small, right-aligned. The head has no body line then (no repetition). The reason is written to fit one line beside the time | `on-surface`, `alpy-on-surface-secondary`, `outline-variant` |
| More than 3 closures | the 3 newest as items, then one last line "And 2 more" (`kit-closure__more`, Body/Medium, 12 under a hairline); the title keeps the total ("5 lifts closed") | `alpy-on-surface-secondary` |
| Caution Freshness | only when not live (saved, stale): LAST, left, under the head or the items, 12 above the action (V5: the same place as on the last lift card) | Freshness roles |
| Action | ONE library Filled M, full width, 56 high (gloves): "See open lifts" → `lifts` (today's live list; QA Q15); 12 under the last item. **r6 (D326 #2, 7 Nov):** where the closure opens onto Home's hero sheet (`live`, every state; kit/visual-answer.md) the action is lighter: the library Outlined M, hugging its label, the neutral outline border (`kv-lead-action`, OPEN_CALLS 33) | `primary` / `on-primary`; r6 lead: `surface-container-lowest` / `on-surface`, border `outline` |
| Reopened (`--reopened`) | mark `alpy-success` with `check` (on-success), title `alpy-on-success-container` ("Wedelexpress reopened"), body "Since 11:50", no action | success roles |

### States
| State | Look |
| --- | --- |
| One closure | red mark + "Wedelexpress closed" + "Wind at the top · since 10:42" + See open lifts |
| Two or more closures | ONE card: "2 lifts closed", then the table: "Wedelexpress / Wind at the top" with "10:42 / closed", "Marchkopfbahn / Technical fault" with "10:51 / closed", the same one action. Never two red cards stacked |
| More than 3 closures | "5 lifts closed", the 3 newest, "And 2 more" (drawn in `review/row5-kit.html`) |
| A lift down closed | the same card ("Hochzillertal II closed", "Strong wind · since 14:02"); the last lift card under it moves to the next lift down that runs (`last-lift.md` section 2, `live` cell "a lift down closed") |
| Lift reopened | the calm counterpart in the same structure; leaves after 30 min |
| Offline (saved) | the closure we know stays; "Saved · 10:43" (`alpy-freshness--fallback`) last, left, above the action (V5); the offline banner on the page |
| Stale lift data, directory only, lift status broken | NO closure card (we cannot know of one): the page banner says it (`live` states) |
| Forecast broken, lifts live | the card stays (official data and Alpy's forecast fail apart) |
| Dark (draft) | error, error-text, success roles of the dark theme; card `surface-container-lowest` dark |

### Interaction states
The card itself is not interactive (`role="status"`, no state layer). The action is the library Filled M: enabled, hovered (8 % `on-primary` layer), pressed (10 %), focused (3 dp `alpy-focus-indicator` ring, 2 offset); disabled not used. Every state in `review/row5-kit.html` (`renders/row5-kit@2x.png`). TalkBack: one sentence per card ("Two lifts closed in Hochzillertal: Wedelexpress, wind at the top, since 10:42; Marchkopfbahn, technical fault, since 10:51").

Copy: the title names the lift and the word "closed"; the line says why first, then since when; the push says the same in the same order ("Hochzillertal: Wedelexpress closed" / "Wind at the top since 10:42. 18 of 21 still open.", M3).
Example day (one day, M2): 10:42 Wedelexpress closes (wind, 18 of 21), 10:51 Marchkopfbahn (technical fault, 17), 11:10 Marchkopfbahn runs again (18), 11:50 Wedelexpress reopened (19), 14:02 Hochzillertal II closes (strong wind, 18), 15:00 it runs again (19).
Compose: `Card(elevation = 1.dp) { Column(Modifier.padding(16.dp), spacedBy(16.dp)) { Row(context, freshness?); Row(verticalAlignment = Top, spacedBy(12.dp)) { Box(Modifier.size(40.dp).background(error, CircleShape)) { Icon(block, 28.dp, tint = onError) }; Column(Modifier.heightIn(min = 40.dp), verticalArrangement = Center) { Text(title, titleLarge, color = errorText, maxLines = 2); Text(body) } }; [Column { items.take(3).forEach { HorizontalDivider(); ListItem(headlineContent = name, supportingContent = why, trailingContent = Column(End) { Text(time, titleMedium); Text("closed", labelSmall) }) }; if (more > 0) { HorizontalDivider(); Text("And $more more") } }]; [Freshness]; Button(Modifier.fillMaxWidth().height(56.dp)) } }`. iOS: the same stack; the mark as a 40 pt circle with the block glyph.


Closing time, two shapes (QA R5, intended): one closure says it in the supporting line ("Wind at the top · since 10:42"); a table of several closures puts it in the trailing time column ("10:42 / closed"), like the ride rows. They never appear together.

Long lists on Home (QA R4, Claude's call): when the last lift card is under 30 min, it moves ABOVE the closure card, so the urgent answer (red disc) is never pushed off screen; otherwise the closure card shows at most 3 closures plus "And N more".

## Changed 4 Nov 2026 (D260): organized change card, nothing removed
Title on one line with its disc (no art beside it), the body sentences as two why rows (`why-rows.md`: "Wind from 10:00, so ski there early" caution, "Hintertux is still great" good), the spot illustration at the right end of the "In your brief → Now" row.

## Changed 4 Nov 2026 (D264): one story, three groups
Order: header (context, disc + "Wind at Hochzillertal") → the change right under it ("In your brief Great 8.2 → Now Good 5.4", art at the end, no rule above) → hairline → the two action lines close together (6 apart, quiet why rows): sunrise icon "Wind from 10:00, so ski there early", flag icon "Hintertux is still your top pick". No second verdict word on the card (one great/good story: the area that changed); icons differ in shape (disc, horizon, flag).

## Changed 4 Nov 2026 (D265): the change gets the attention
No illustration on the change card. The change "In your brief → Now" sits in a soft panel (`surface-container-low`, corner medium, padding 12 16) 20 under the title; the new value is the larger row pill (40 high, verdict Title/Medium, number Title/Large), the old value plain text at the same height so labels and values line up; the arrow is centred on the pill. The two action lines follow without a rule (the panel separates): clock icon "Wind from 10:00, so ski there early", flag icon "Hintertux is still your top pick".
