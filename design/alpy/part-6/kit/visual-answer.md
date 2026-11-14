# Visual answer: the lead block, the answer, the 12 bars, the opener (kv-lead, kv-answer, kv-best, kv-opener)

Proposed DS addition + kit refinement of `kit-hour-strip` / `kit-hour-bars` (6 Nov 2026, approved r6; D292v, D294, D295, D303, D315, D320 #1) · CSS `kit-visual.css` section 4 · written by `visual.py` (`home_hero`, `page_hero`, `best_caption`).
Why: the answer must lead (D283): the area name, the Day score pill with the most attention (D295), the day's 12 bars full width with the best window as their caption. A card's content opened onto the hero sheet carries no card chrome.

## 1. Anatomy
```html
<section class="kv-lead kit-pick" aria-labelledby="td-pick">           <!-- kv-lead + the kit part it was (kit-pick, kit-day-card, kit-card--page) -->
  <div class="kit-card__body">
    <div class="kv-answer">
      <div class="kit-card__row"><span class="kit-card__context">Top pick today</span><span class="kit-sr-only">Forecast · 06:00</span>
        <div class="kit-map-control kit-map-control--compact kit-map-control--static kv-daypill">…Today | Tomorrow…</div></div>
      <h2 class="kit-pick__name kv-answer__name" id="td-pick">Hintertux</h2>
      <div class="kit-day-score kit-day-score--pill kit-day-score--great" aria-label="Great ski day today, day score 9.0">…</div>
    </div>
    <div class="kv-answer__chart"><div class="kit-hour-strip" …><div class="kit-hour-strip__head">
      <span class="kit-hour-strip__best kv-best">Best skiing 08 to 13</span></div>…12 bars, axis…</div></div>
    <button class="alpy-button alpy-button--outlined kv-opener" data-to="page" aria-label="Open Hintertux, the ski area page">Open Hintertux</button>
  </div>
</section>
```
| Part | Spec | Token |
| --- | --- | --- |
| Lead | no surface, no shadow, no border, no padding; body gap 12 | |
| Context row | full width, centred, gap 8, min 48 (the day pill's target), pulled up 8 | context `kit-card__context` |
| Name | Headline/Medium, title ink, wraps (`overflow-wrap: anywhere`) | `--alpy-title` (blue-700) |
| Day score pill | the kit pill at the kit size (D303), 2 above; on the page with its quiet help button (`kit-day-card__score`, gap 8) | kit-day-score |
| Chart | the kit hour strip, full width (D302), 4 above | |
| Best caption (`kv-best`) | plain Title/Small in title ink, tabular, no icon chip (D295) | |
| Bars | 12 bars 07 to 18, gap `--kv-bar-gap` 6, round top caps `--kv-bar-cap` 10 (bottom 2), heights from the kit (great tall, good mid, poor short) | kit-hour-strip |
| **No-lift hours** | red at the poor height (`--kv-closed-bar` = `--kit-score-poor`): three colours, no neutral (D295, call 1 of the rollout); the map marker bars follow (`kit-hour-bars__bar--closed`) | proposed token |
| Best window | a 3 dp tertiary line above the bars over the best hours (`--kv-best-mark`), no halo (D292v) | |
| Good bars | an inset hairline sun-700 at 70 % so yellow reaches 3:1 on white (Light only) | |
| Opener (`kv-opener`) | the library Outlined button, full width, 40 high, 8 above, neutral ink, border `outline` (3.4:1, M3 Outlined; the library uses outline-variant), 48 dp target; label "Open <name>", or "Open ski area" when that is over 20 characters (the accessible name keeps the full name) | proposed DS addition |
| Map sheet | the same anatomy keeps its full-width Filled "Open Hintertux" (approved map, D313); only the caption becomes `kv-best` | |

### 1b. Home's lead by time of day (part-5, `live`, `review/row5-*`; `home_hero` in visual.py)
Home's hero sheet holds whatever leads Home at that hour (kit/home-today.md, module order): the **top pick** (morning, above), else a **lift closure** when it is the first card (on the mountain), else **no lead**.
| Part | Spec | Class |
| --- | --- | --- |
| Closure lead | the kit-closure parts unchanged (context "Hochzillertal", 40 dp red mark with the block sign, red title Title/Large, reason line, items table, Freshness when saved or stale); ONE "See open lifts": the full-width blue Filled button, one size smaller than the kit's M: the library S (40, 48 dp target) (D330, Erfan: "less chubby" = smaller, still full width and blue; replaces D326's Outlined M; `kv-lead-action`, OPEN_CALLS 33); no card chrome; body gap 16; the day switch at the right of its context row (pulled up 8, as the pick's); reopened = green mark, green title, no action | `kv-lead kit-closure` |
| Live region | `role="status"` wraps the news only (head, items, Freshness, action), not the day switch; `display: contents`, so the kit's gaps hold | `kv-lead__status` |
| No lead | the day switch alone at the top right of the sheet, 48 high, pulled up 8 (on the mountain without news: the last lift card stays a card under the hero; forecast broken; lift status broken) | `kv-dayrow` |
| Banners | a data banner at the top of Home's scroll moves onto the sheet ABOVE the answer, 16 above it (banners stay first, kit/home-today.md) | `alpy-data-banner kv-notice` |
| Pick Freshness | a visible Freshness of the pick (degraded "Forecast · Fri 17:00", saved "Saved · forecast 06:00") gets its own line under the context row; the row keeps the day switch | `kv-answer > .alpy-freshness` |
| Could change | the pick's could-change line stays, between the bars and the opener | `kit-could-change` |
The last lift card never opens onto the sheet: one look in every state (a pass, visual-pass.md). Measured: the red title on the dawn light 7.07:1 at its darkest point (Light, `live`); the context line and the reason line 7.1:1.

### 1c. The ski area page's day card by state (part-1, `review/page-states.html`; `page_hero` in visual.py)
The day card opens onto the photo sheet in every state with the kit's own state parts; the layer adds no copy.
| State | On the sheet |
| --- | --- |
| Healthy | context row (Freshness as screen-reader text, D256), the pill at the kit size (D303) + the quiet help button, the 12 bars with `kv-best` (`screens/page.html`) |
| Could change | as healthy, plus the kit's quiet line `kit-could-change` ("Wind could come before 13:00.") 12 under the axis, the last thing on the sheet |
| Forecast late (degraded) | the visible `alpy-freshness--degraded` "Forecast · 11:00" at the right of the context row (the row has no day switch on the page) |
| No day score yet (D137) | the kit's neutral pill `kit-day-score--none` "No day score yet" at the kit pill size (the `--l` size goes, as the score pill's did, D303); no bars, no help, no number; the pill keeps its own note |
| Offline | the banner above the answer (visual-hero.md 3c); the answer keeps its saved values, no Freshness of its own |

### 1d. The 3D map's piste sheet (part-2, `sun3d-states`; `best_caption` + CSS)
The piste selected on the 3D map shares the map sheet's job (how good, when): its strip takes the r6 strip (12 bars 07 to 18, round caps, no-lift hours red, the best line over the best hours) and "Best skiing 09 to 13" becomes the plain caption (no chip, no icon). The pill, "Open today" next to the name, the close button, the lift sheets with their Filled "Ride along in 3D", the sun timeline and the scores list stay as approved (D189, D204, D209 to D211); the 3D image is never touched.

### 1e. Home Tomorrow and the brief (part-4; `_pick_lead`, `_opener`, `brief_hero` in visual.py)
| Screen | The answer on the sheet |
| --- | --- |
| Home Tomorrow (`hometom`) | as Home Today, Tomorrow selected; the pick's one link becomes the Outlined opener with its own words: "Open tomorrow's brief" → brief (D215; `_opener`: a link to the ski area page keeps r6's "Open <name>" rule, any other link keeps its words). Before 19:00 there is no link: no opener, the kit's quiet line "Your ski brief comes at 19:00" stands under the bars |
| The brief (`brief`) | context "Top pick tomorrow" (no day switch), name, pill, the 12 bars with the plain caption, the could-change line under the bars; the why (tinted discs, value · words, D261, D263) and the Outlined "Open Hintertux" go under the tear as the hero's stub (`_pick_lead(split=True)`); the tear replaces the kit's hairline above "Why". Share stays the fixed Filled action (D111), so the screen holds one Filled action |
| Kit gallery (`row4-kit`) | the four pick cards as the pieces of the sheet they open onto: Home (`kv-kit-sheet`) and the brief (`kv-kit-hero`: the answer, the tear, the why) |

### 1f. Home without a top pick (part-6; `home_hero` → `_trip_lead`, `_rest_lead`; `_trip_parts`, `_rest_html` in visual.py)
Whatever answers the moment opens onto Home's band sheet (kit/home-today.md module order; 1b). Before the trip and on a rest day there is no top pick, so:
| Screen | The lead on the sheet | Class |
| --- | --- | --- |
| Before the trip (`homebefore`, `daysheet` behind, row6-states) | the countdown: the number (Display/Large, tabular) + "days to go", the date line, the brief's picture (`brief-phone`, 88, the kit's slot; Dark: the night drawing) beside them; no card chrome. The first brief line and the one link "Edit ski days" go under the tear as the hero's stub (`kv-trip-stub`, visual-pass.md 2d). No day switch (the kit has none before the trip) | `kv-lead kit-trip` |
| The day before (`homebefore` 1 day) | the top pick leads (it is tomorrow's answer, as Home Tomorrow before 19:00: the quiet line "Your ski brief comes at 19:00" under the bars, no opener); the countdown sentence stays a card right under the hero, in the Splash card's r6 surface (section 9) with the brief's picture (OPEN_CALLS 24) | `kv-lead kit-pick` + card `kit-trip--nobrief` |
| No ski day tomorrow (`restday`, row6-states) | the rest card (kit/rest-day.md): the day switch alone at the top right (`kv-dayrow`, pulled up 8, as the pick's context row; no context words), then the title, the line with the next ski day, the quiet evening spot 64 and the ONE link "Add Thursday as a ski day"; no card chrome; body gap 8 as the kit (the link close to the text it acts on) | `kv-lead kit-status-card kit-rest` |
| Thursday added (`restday`) | Home Tomorrow before 19:00: the pick leads (1e) | `kv-lead kit-pick` |
| Brief not on (`homeoff`) | the pick as on Home Tomorrow, its one link "Open Hintertux ›" → the Outlined opener "Open Hintertux" (r6's rule, 1e); the Get card follows 8 below the hero (visual-brief-card.md) | `kv-lead kit-pick` |
Banners go onto the sheet above the lead (1b): homeoff late, offline, broken (broken: no pick, the banner and the day switch alone, the Get card right under the hero); homebefore offline; restday late, offline. Kit gallery (`row6-kit`): the countdown cells as pieces of the hero (`kv-kit-hero`: the lead, the tear, the stub), the rest cards as pieces of the sheet (`kv-kit-sheet`, no day switch). Measured (Light, on the dawn light): countdown number 9.2:1, date 9.4:1, rest title 9.3:1, rest line 8.8:1; Dark (night sheet): number 11.8:1, rest line 9.4:1.

### 1g. The off-season and the missing score (part-8; `home_hero` → `_season_lead`; recipes `OFFSEASON_HOME`, `MAP`, router `ROW8` in visual.py)
| Screen | The answer |
| --- | --- |
| Home off-season (`review/row8-offseason-home`, `-full`, row8-main, row8-states row 2) | the open glacier is tomorrow's top pick (D274, D275): it leads on the band's sheet as on Home Tomorrow (1e): context row with the day pill, "Hintertux", the 8.4 pill, the 12 bars with the plain caption and red no-lift hours, the Outlined "Open Hintertux" (r6's label rule; the kit's Text link "Open Hintertux ›" and the plan-ready spot go). The season card ("Season starts soon", the rest card without its link, kit/season-opening.md §5) stays a card right under the hero, as approved; "Your areas" with the opening dates (the row anatomy unchanged: name left, the date in the pill's place, the chevron) and the tiles (D324) on the snow page, the ending. Banners (offline) on the sheet above the pick (1b) |
| Home off-season, nothing open within reach | no top pick (kit/season-opening.md §5: "the season card leads"): the season card opens onto the band's sheet exactly as the rest card does (1f): the day switch alone at its top right (`kv-dayrow`), then the title, the line with the date and the quiet evening spot 64; no card chrome; body gap 8 as the rest lead (OPEN_CALLS 31) | `kv-lead kit-status-card kv-season` |
| Home Tomorrow, an area without a score (row8-states row 3) | Home Tomorrow's states recipe (1e); the row's "Can't judge yet" (`kit-score-missing--row`) unchanged in the pill's place |
| Map off-season (`offseason`, row8-states row 1) and the missing score (`noscore`, row 3) | the Map tab as `map` / `area` (D313): basemap untouched, named markers, the tapped area the dark card, the marker bars with red no-lift hours (the only visible change, measured: 0.05 % and 0.10 % of the frame, all on marker bars); the sheets keep their approved anatomy (no hero, tear or art in a sheet, D309, D314): the opening list and the open-now line, `kit-score-missing` in place of the pill and the bars (no number, no bar, D137, D274), the heart top right on a one-area sheet, ONE Filled action full width ("Open Hintertux", "Open Kitzbühel"; none where nothing can open) |
| Kit gallery (`row8-kit`) | `body.kv-review` (the r6 page and tokens); the parts unchanged; the season cards stay cards (they lead only with nothing open within reach; the note says so) |
Measured (Light, the season lead on the dawn light): the rest card's values hold (title 9.3:1, line 8.8:1, part-6); the opening dates `on-surface` on white above 7:1 (kit/season-opening.md).

## 2. Rules
- One Filled main action per card (D21); on Home's answer no coloured button under the bars (D315): the Outlined opener.
- The score is plain and prominent; no green block behind it (D292v). Numbers at the kit size, never display size (D294 #9, D303).
- Strips everywhere use the same refinement (the CSS is global to screens that load kit-visual.css).

## 3. States
Score missing or season closed: the kit's `kit-score-missing` replaces pill and strip (score-missing.md), no bars, no opener change. Dark: tokens only (pill and bars from the kit's Dark roles; good bars lose the hairline). Loading: none designed (D254 parked).

## 4. Accessibility
Pill and caption keep the kit's 7:1 key-data floor (caption 9.5:1 Light, 11.7:1 Dark; ticks 6.1 / 6.5:1). The strip is one `role="img"` with the full sentence (hours, levels, lift hours). Opener label 15.7:1, outline 3.4:1.

## 5. Android (Compose)
`Column` (no `Card`) inside the hero; the strip as one `Canvas` with 12 rounded-top rects (`CornerRadius(10.dp)` top only via `Path`), the best line as a 3 dp rounded rect; semantics `contentDescription` on the canvas. Opener: `OutlinedButton(border = BorderStroke(1.dp, colorScheme.outline), modifier = Modifier.fillMaxWidth())`.

## Changed 8 Nov 2026 (Fix 1)
- **#10 (WCAG 2.5.3):** a long name's opener shows "Open ski area"; its accessible name starts with those words: "Open ski area: Saalbach Hinterglemm Leogang Fieberbrunn". A short name keeps "Open Hintertux, the ski area page".
- **#1, the hour strip's accessible name** is built from the drawn bars (`visual.py strip_names`, every frame and states page and kit.html): "<day> at <place>, 07 to 19. Best skiing 09 to 13. No lifts 07 to 08, good 08 to 09, great 09 to 13, good 13 to 16, no lifts 16 to 19. Lifts run 08:30 to 16:00." Every span "HH to HH" with the end hour exclusive (as "Best skiing 09 to 13"), in time order; the no-lift hours (drawn red at the poor height, call 1) are "no lifts", never "good" or "poor"; a reason stays on its verdict ("poor 14 to 17 (soft snow)"). The strip is `role="img"`, so its visible caption is part of the name. Compose: one `contentDescription` built from the same hourly list that draws the bars.
- **#3:** the no-lift bars and the Good bars on the dark marker card take the Dark inks (closed #ff8a80, 6.3:1 on #182a44; no Light hairline on the yellow).

### The best-window caption (D348 #5, 9 Nov 2026)
"Best skiing 08 to 13" under the bars is led by a 16 dp clock icon (`alpy-icon--schedule`, the title ink, aria-hidden; the kit's gap 4), so its text starts 20 dp in. The score pill above it in the same answer block takes a 20 dp start padding, so "9.0" and "Best skiing" begin on one vertical line (Home, the brief, the ski area page, the share picture, and since QA F-M1 the Map tab's sheet and the 3D map's piste sheet: `.kit-map-sheet__content:has(.kv-best)`). Weather's hour-by-hour caption is not this structure and stays as it is.
