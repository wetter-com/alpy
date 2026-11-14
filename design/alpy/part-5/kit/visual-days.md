# Visual days: the 16-day picker (kv-days), the day card (kv-dayfc) and the avalanche section (kv-aval-sec) on Weather

Proposed DS addition (11 Nov 2026, D368 (4), 11 Nov design review; round 2, D370 (8); **round 3, D372 (6), 12 Nov**) · CSS `kit-visual.css` sections 10b and 23d · frames `screens/forecast.html`, `review/forecast-full.html`, `review/forecast-day6.html`, `review/forecast-day6-full.html`, `review/forecast-states.html` (rows "Days 3 to 16" and "Avalanche danger") · written by `Sessions/2026-11-11_meeting-changes/parts/D2-weather/gen_d2_weather.py` (from the approved sources in `before/src-D/`; not by visual.py); art by `parts/D2-weather/gen_d2_art.py` (`temp_scene`); the avalanche section by `d368_d.py` (also run by `d368.py`, build.py's last step). Round 1's `parts/D-weather/gen_d_weather.py` is retired (it refuses to run).
Why: the Weather top took too much space and showed two days of sixteen. wetter.com gives 16 days of daily data (data only) and the hourly forecast for the next 48 hours, so days 3 to 16 need their own look.

## Changed 12 Nov, round 3 (D372 (6))
Erfan on round 2: Sun, Snow and Gusts belong to the top (directly under the summary); the avalanche danger is its own section after the top card; the day tiles read as tappable but "the borders are maybe too much ... more minimal visual beauty"; day 6 "looks terrible, too much text without much of a concept ... just make it simplified".
- Top card = picker · answer · tear · Sun, Snow, Gusts (as before part D). The avalanche rows left it.
- Avalanche danger = its own section (5b) after the top card, before Hour by hour, Today and Tomorrow only.
- Tiles: no outline. Soft ice tiles (blue-50, corner large); the selected day a white tile lifted by Elevation/1, its name bold navy, a 3 dp navy bar under its temperature.
- Day 3 to 16: ONE idea, the Pistes top's Berg und Tal for temperature: the card "Average temperature" with the mountain and two labels, "−9° at the top", "1° in the valley". No low / high, no wind line, no snow line, no columns.

## Changed 11 Nov, round 2 (D370 (8))
Erfan on round 1: the 16 days did not read as tappable; one average temperature instead of min and max; the "Top and valley" card was unclear (what are −12 and −7, what is the bar, where is the wind); without the big icon beside the answer "what is the weather" was lost; with 16 days it is closer to a weather app, so be more creative. Hour by hour and More snow stay as they are.
- Every day is an outlined tile (a button), one temperature (the day's average at the top), the selected tile in the secondary container with a 2 dp ring.
- The big weather icon is back beside the answer; for Today and Tomorrow its line names the tile's number: "−7° on average at the top, feels like −13°."
- The day card draws the mountain (where) and puts the values in two labelled columns under their places (what). No bars.
- The avalanche detail (d368_d.py) was written after the marker `<!-- kv-aval-slot -->` under the answer (round 3: moved to its own section).

## 1. The top (`kv-hero--weather kv-hero--days`)
- Art box 128 dp (was 248), the baked snow-day sky at 120 % and 72 dp up; the mask fades from 46 %. Content from 92 dp (4 under the app bar).
- Dark: the short hero's night sky (D332 #3): the baked art is hidden, a night gradient #0b1830 to #132a4a to the sheet; the still flakes stay.
- Order on the sheet: (banner, if any) · the picker · (Freshness, if not fresh) · the answer (icon + sentence + line) · tear · the three facts (round 3: joined to the answer again). After the top card: [Today, Tomorrow: the avalanche section] · Hour by hour (or the day card).
- The answer (`kit-forecast-summary kv-answer-wx`): the selected day's weather icon at 56 (container-m, the kit's size) and 12 gap, the sentence at Title/Medium navy, then:
  - Today and Tomorrow: "−7° on average at the top, feels like −13°." (Body/Medium, secondary). The number is the selected tile's; this line is where the picker's temperature is named.
  - Day 3 to 16: the could-change line (below).
- Measured (frame `forecast`, round 3, dp from the frame top): picker 92 to 206 (tiles 100 high, 12 under them for the lift), the answer's title at 222 (round 2: 210; before part D: 240); the top card ends at 406; the avalanche heading 446, its card 470 to 584; Hour by hour from 627.

## 2. The picker (`kv-days`)
```html
<div class="kv-days [is-scrolled]">
  <div class="kv-days__scroll" role="radiogroup" aria-label="Forecast day, 16 days">
    <button class="kv-day" role="radio" aria-checked="false" aria-label="Today, Friday 13 December: mostly sunny, −6° on average at the top.">
      <span class="kv-day__name">Today</span><img class="kv-day__icon" src="…/d_110.svg" alt=""><span class="kv-day__temp">−6°</span></button>
    <button class="kv-day is-selected" role="radio" aria-checked="true" …>Tomorrow …</button>
    <span class="kv-days__split" aria-hidden="true"></span>
    <button class="kv-day" …>Sun 15 …</button> … 16 days in all
  </div>
</div>
```
| Part | Value |
| --- | --- |
| Scroll | edge to edge (bleeds out of the sheet's 16 padding), content inset 16, gap 8, padding 2 above and 12 below (the selected tile's lift), snap to a day's start; the last 32 dp fade out (mask); scrolled: the first 16 fade too. At 360 dp four tiles and most of the fifth show: the cut tile is the scroll cue |
| Tile | 64 wide at least (grows with larger text), about 100 high, padding 8 / 4 / 12, gap 4; NO outline (round 3): the soft ice fill `--kv-day-tile` (proposed token: Light blue-50 #eef5fc on the white sheet, Dark `surface-container` night-750 on the night sheet), corner large (16): a soft container still reads as a button (as the tonal chips). Hover / pressed state layers, focus ring 3 |
| Name | Today, Tomorrow, then weekday + date ("Sun 15"); Label/Small, ink |
| Icon | the day's weather icon, 32 (container-xs; the Alpy flake set `assets/visual/wx/` where it exists) |
| Temperature | ONE value: the day's average at the top (2,500 m), Title/Medium, ink, tabular. Named in the answer's line and in each tile's accessible name |
| Selected | round 3: `surface-container-lowest` (white) lifted by Elevation/1 out of the soft row; the name Label/Small prominent and the temperature in `--alpy-title` navy; a 3 dp navy bar (20 wide, full corner) 6 dp from the tile's bottom, under the temperature: the indicator (10:1 on white). Three cues, none of them colour alone. Not a navy fill (the icons' dark-blue flakes would vanish on it). Dark: `surface-container-highest` (night-600), no shadow, the bar blue-200 (6.9:1), the name and temperature ink |
| Split | a hairline (outline-variant, 64 high) between Tomorrow and day 3: where hour by hour ends; no words |
| Default | Tomorrow from 17:00 (11 Nov meeting; conflict with the 18:00 baseline and the 19:00 brief flagged there), Today before |
| Targets | 64 x 100, every tile above 48 x 48 |

Compose: `LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = spacedBy(8.dp), flingBehavior = rememberSnapFlingBehavior(...))` of tonal `Surface(selected, onClick, color = dayTile / surfaceContainerLowest, shadowElevation = if (selected) 1.dp else 0.dp, shape = large, Modifier.selectable(role = Role.RadioButton).widthIn(min = 64.dp))` with the indicator drawn under the temperature, `selectableGroup()` on the row; the selected day is scrolled into view (`animateScrollToItem`).

## 3. Days 1 and 2 vs days 3 to 16
| | Today, Tomorrow | Day 3 to 16 |
| --- | --- | --- |
| Answer | icon + sentence + "−7° on average at the top, feels like −13°." | icon + sentence + the quiet could-change line ("Wednesday's forecast can still change.", `kit-could-change`); "Low confidence." strong note when the data says so (day sheet pattern) |
| Avalanche | its own section after the top card (5b) | none (bulletins cover today and tomorrow) |
| Facts | Sun, Snow, Gusts with their "when" line | the same three, values only (the "when" needs hourly data) |
| Card | Hour by hour (kit/visual-hours.md), "Best conditions 09 to 13" | the day card "Average temperature" (below) |
| Day score / best window | as before | none: the score needs the hourly forecast (D128); nothing is invented |

## 4. The day card (`kv-dayfc`), round 3
- ONE idea: how cold it is up there and down there. The Pistes top's Berg und Tal (kit/visual-facts.md 1b) for temperature: the same pattern for the same kind of fact (top vs valley).
- Library `alpy-card kit-card--page`, the snow load of the shown day on top (kit/visual-cap.md: 2 to 6 cm, middle 4 = tier 12; cached = 6).
- Head as Hour by hour: title "Average temperature" (Title, navy: it says what the two numbers are), caption "Hour by hour from Tuesday" (when the day becomes Tomorrow).
- **The picture** (`kv-dayfc__scene`, 328 x 146, bleeds to the card edges; `assets/visual/dayfc-temp.svg`, `-dark`; `dayfc-temp-novalley` when the valley has no forecast): the village on the valley floor, the mountain (lit face, shade face), a small ink point on the summit (the top point, 2,500 m) and one beside the village (the valley point, 560 m), each with the Pistes dotted leader up to its label. No windsock, no snow line. Not to scale. `role="img"` with the spoken summary ("Wednesday at Hochzillertal, the day's average temperature: −9° at the top, 2,500 metres; 1° in the valley, 560 metres.").
- **Two labels** on the picture's sky (`kv-dayfc__lab --top` right-aligned to the summit, `--valley` left-aligned to the valley point; places from the art as `--x`, `--b`), in the Pistes labels' classes: the value `kv-pf1__value --big` (Headline/Small, ink, tabular) over the note `kv-pf1__note` (Label/Small, on-surface-variant): "−9°" "at the top", "1°" "in the valley". The top value is the selected tile's number.
- Degraded (the valley without a forecast): its label says "No forecast" (Data/Small, secondary) over "in the valley"; its point is a dashed ring with a fainter leader (as Pistes' "no report").
- Gone in round 3: low / high, the wind line (Gusts is in the facts above), the snow line and its tag, the two columns.
- Larger text: measured at 1x, the top label spans x 197 to 250 of the card, the valley label 82 to 146 and starts 8 dp below the top label's end; at fontScale 1.3 the top label grows up and left, the valley label up and right, and they stay about 16 dp apart sideways; above that, the Pistes rule (the labels leave the picture as rows). Not rendered.
- Compose: `Card { Column { Head; Box { Canvas(scene); Text(top) ; Text(valley) } } }`.

## 5b. The avalanche section (`kv-aval-sec`, kit-visual 23d; `d368_d.py`)
```html
<!-- kv-aval-section -->
<section class="kit-home-section kv-aval-sec" aria-labelledby="fc-aval" id="aval" data-review-anchor="aval">
  <div class="kit-section-head"><h2 class="kit-section-head__title" id="fc-aval">Avalanche danger tomorrow</h2></div>
  <article class="alpy-card alpy-card--outlined kit-warning-card kv-aval kv-aval-weather kv-lvl-2" role="group" aria-label="Avalanche danger tomorrow at Hochzillertal: above 2,000 metres level 2 of 5, moderate; below 2,000 metres level 1 of 5, low. Official avalanche bulletin, Friday 17:00 (…)">
    <div class="kit-card__body kit-card__body--even"><div class="kv-aval-split" aria-hidden="true">
      <div class="kv-aval-split__row kv-lvl-2"><img class="kv-aval-split__icon" src="../assets/warnings-flat/avalanches_tolerable.svg" alt=""><span class="kv-aval-split__word">Moderate</span><span class="kv-aval-split__band">above 2,000 m</span></div>
      <div class="kv-aval-split__row kv-lvl-1">… Low · below 2,000 m</div>
    </div></div>
  </article>
</section>
```
- Place: after the top card, before Hour by hour; Today and Tomorrow only (the heading names the day: "Avalanche danger today" / "tomorrow"); from day 3 none.
- Heading: the app's section heading (Title/Small navy, 4 dp over the card, 32 dp from the top card: D354). The card: the official warning card (outlined white, D288), body padding 8 above and below (the 48 dp rows carry the rhythm), the rows of part E (kit-visual 23c): the library avalanche warning icon (flat copy, 32), the official word (Title/Small), the band (Body/Medium); a solid hairline between them (one element, D360); the higher band first; one band = "all elevations".
- Icons (part E's mapping): 1, 2 tolerable (yellow; never green), 3 difficult (orange), 4 danger (red), 5 extreme (dark red), no level = no-level (grey). Never a number on screen; "level N of 5" is in the accessible name.
- Levels 4 and 5: the card takes part E's `kv-aval--severe` (kit-visual 23f: the deep red card, white words, the icons on white discs; Dark adds a red-300 edge). Not styled in 23d.
- Not a target: no chevron, no state layer. It is the destination (id `aval`) of the avalanche cards on the ski area page, Home and the brief. Whether it should open the bulletin: Falco.
- No bulletin yet: one row, the grey no-level icon, "No bulletin yet", "usually out at 17:00" (copy and time to confirm). Not fresh: part E's degraded Freshness line closes the card (D256).
- No character near it (D372 (3)).
- Spacing: the Hour by hour card's snow load keeps 16 dp from the avalanche card (`.kv-aval-sec + .kv-capped`).

## 5. States (`review/forecast-states.html`)
Every approved state takes the new top and, where it has a hero, the avalanche section before Hour by hour (valley, hours scrolled, snow example on Sunday with Monday as Tomorrow, could change, cached; broken has no hero). The three "page scrolled to the section" frames now really scroll to Hour by hour (round 3: the review script measured offsetTop, 0 inside kv-capped). Row "Days 3 to 16": day 6 cached (banner above the picker, "Cached forecast · 11:00" under it, snow load settled), day 12 low confidence (strong note; −8° / −2°), day 6 valley missing ("No forecast" label, dashed ring). Healthy day 6 = `review/forecast-day6.html`. Row "Avalanche danger": level 4 with `kv-aval--severe` (Light and Dark), level 1 all elevations, no bulletin yet. The page has a `?row=N` switch; its full render is stitched from the four rows (`parts/D3-weather/stitch_states.py`: one 3200 x 8600 headless shot drops tiles).

## 6. More snow opens its day
Unchanged from round 1: the More snow card (kit/visual-peek.md, D340) stays the screen's fresh-snow highlight on every day and is one destination (D363): tap selects its day (Sunday) in the picker and scrolls to the top; `alpy-card--interactive`, role button, the trailing chevron.

## Assumed daily fields (wetter.com daily forecast, data only; to confirm with Falco)
Per day, for the top point and the valley point: weather state (icon, sentence), daily mean temperature (the picker's number; if only min and max exist, their midpoint, said so in the spec), min and max, mean wind speed and direction, max gusts, sun hours, new snow (precipitation sum and type), and the snowfall line (Schneefallgrenze) or the freezing level (snow line about 300 m under it). Round 3 shows only the two daily means (top, valley); min, max, wind direction and the snow line are no longer drawn (they stay in the data for later).

## Open
- Dark: the snow weather icons (`assets/visual/wx/`, light set only) put dark-blue flakes on the night sheet in the picker, beside the answer and in hour by hour: the dark set of the one-flake icons is staged for the finish step (kit/visual-snowflake.md).
- Larger text: the tiles grow in width (min-width); the day card's labels: see 4. Not rendered at fontScale 1.3 yet.
- A derived Dark frame (visual.DERIVED) would swap the scene art by `data-dark-src`; visual.py's swap list does not know `kv-dayfc__scene` yet (the review Dark renders swap every `data-dark-src`).


## Changed 12 Nov (D377)
- Selected day = the selectable-card pattern (D4 option A): a 2 dp `secondary` ring outside the tile + Elevation/1, the name Label/Small Prominent, text ink; Dark: surface-container-highest with the Dark secondary ring, no shadow. The 3 dp underline is gone (D373 (4)). Compose: `Modifier.border(2.dp, secondary, shape)` + `shadowElevation = 1.dp` on the selected tile.
