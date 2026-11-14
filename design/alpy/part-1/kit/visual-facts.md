# Visual fact cells (kv-facts)

Proposed DS addition on `kit-weather__stats` (6 Nov 2026, approved r6; D295 #8, D296 #7, D320 #5, #6, D288) · CSS `kit-visual.css` section 6 · written by `visual.py` (`weather_card`, `forecast_hero`, `pistes_hero`, `lifts_hero`). Since 10 Nov (D358 #3) the Lifts tab has its own picture (1c), no cells.
Why: three facts read as one row of equal cells, not as sentences: one pattern for one job on Weather, the ski area page's Weather card and the Pistes header.

## 1. Anatomy
```html
<div class="kit-weather__stats kv-facts" aria-label="Sun 5 hours, 07 to 12. Snow 5 to 11 centimetres from 13. Gusts up to 55 kilometres per hour, 14 to 16.">
  <div class="kit-weather__stat"><span class="kit-weather__stat-head"><span class="alpy-icon alpy-icon--sun"></span>Sun</span>
    <span class="kit-weather__value">5 h</span><span class="kit-weather__when">07 to 12</span></div>
  …two more cells…
</div>
```
| Part | Spec | Token |
| --- | --- | --- |
| Row | grid of 3 equal columns (`minmax(0, 1fr)`), no gap, no margin | |
| Cell | centred, padding 0 8, no surface; hairline divider before cells 2 and 3 (outline-variant) | |
| Label row | 20 dp icon + Label, centred, 6 below | kit-weather__stat-head |
| Value | Data/Small, tabular, on-surface (key data) | `--alpy-type-data-small` |
| Note (`kit-weather__when`) | 2 below the value, close to it (D296 #7); one time format ("07 to 12", "from 13", "14 to 16") | |
| ~~`--pistes`~~ | replaced by the Pistes section (6b, D332 #3, 7 Nov): was three cells Open "52 of 60 km" today · Top "160 cm" · Valley "45 cm" snow depth | |
| ~~`--lifts`~~ (part-2) | replaced by the Lifts top (1c, D358 #3, 10 Nov): was three cells Lifts "18 of 21" open today · First lift "08:30" today · Last lift "16:00" today (OPEN_CALLS 15); the class stays in kit-visual.css section 6 for the record, no screen writes it | |
| `--one` (part-2) | one fact only, one centred cell over the full width, never empty or fake cells. Not used on Pistes since D332 #3 (its directory fallback is the section's one line, 6b) | |
The group carries one accessible name with every value (and the source for official data: "Resort website, 16:40"); the cells are not targets.

## 1b. The Pistes facts: the mountain section, V1 "Berg und Tal" (D332 #3, 7 Nov; proposed DS addition `kv-pf`, `kv-pf1`, `kv-ribbon`; CSS section 6b; `_piste_facts`, `pistes_hero`, `today_ribbons` in visual.py)
Picked from three variants (`_d327p/`, board `boards/d327-pistes-facts@2x.png`, column V1) and carried over unchanged. The open kilometres and the two snow depths read as one picture: a mountain cut open edge to edge, the snow drawn as a measured layer, thick at the top station and thin at the valley station.
```html
<div class="kv-hero kv-hero--short kv-hero--pf1">            <!-- content from 88: the section starts under the app bar -->
  <div class="kv-hero__art">…short sky (Dark: the night sky, visual-hero.md 3d)…</div>
  <div class="kv-pf kv-pf1" role="group" aria-label="Pistes in Hochzillertal: 52 of 60 km open today. Snow depth 160 cm at the top, 45 cm in the valley. Resort website, 16:40">
    <div class="kv-pf1__scene" aria-hidden="true"><img src="../assets/visual/pistes-section.svg" alt="" width="360" height="190">
      <span class="kv-pf1__lab kv-pf1__lab--top" style="--x: 258px; --b: 50px"><span class="kv-pf1__value">160 cm</span><span class="kv-pf1__note">snow at the top</span></span>
      <span class="kv-pf1__lab kv-pf1__lab--valley" style="--x: 60px; --b: 94px"><span class="kv-pf1__value">45 cm</span><span class="kv-pf1__note">snow in the valley</span></span></div>
    <div class="kv-pf1__open" aria-hidden="true"><span class="kv-pf1__row"><span class="kv-pf1__label">Pistes open today</span><span class="kv-pf1__km">52 of 60 km</span></span>
      <span class="kv-ribbon"><i style="--v: .8667"></i></span></div>
  </div>
</div>
```
| Part | Spec | Token |
| --- | --- | --- |
| Hero | `--short` + `--pf1`: content from 88 (8 under the app bar), the sheet's foot as `--short` | raw 88 |
| Scene | 360 x 190 edge to edge (margin 0 -16), aria-hidden; art `pistes-section.svg` (Dark `-dark`, not reported `-novalley`): sky (continues the hero's sky), a far ridge, the hatched ground melting into the sheet, the snow layer (its thickness from the two depths, 0.12 dp per cm, 2.5 to 30, interpolated by height), the dashed lift with three pylons and one cabin between the valley and the top station, an I-beam at each measuring point (x 60 valley, x 258 top) with a dotted leader up to its label | art needed |
| Labels | on the scene's sky over their measuring points, the top label right-aligned to its leader, the valley label left-aligned, each ending at its --b line (grows upward): value **Headline/Small number (tabular) + Title/Small unit** on-surface (D347 #2, 9 Nov: one level smaller than D334 #3's Data/Medium; "no report" stays Data/Small words), note Label/Small on-surface-variant ("snow at the top", "snow in the valley") | `--alpy-type-headline-small`, `--alpy-type-title-small`, `--alpy-type-label-small` |
| Open row | 4 under the scene: "Pistes open today" Body/Medium on-surface-variant left, "52 of 60 km" Data/Small right (baseline), the ribbon 8 under it | `--alpy-type-body-medium` |
| Ribbon `kv-ribbon` | 10 high, radius 5, full width: the open share in blue-600 on slate-150 (Dark blue-300 on night-600), width = open / total | proposed: ribbon 10 dp |
| Page rows (`today_ribbons`) | the ski area page's "Today on the mountain": the same ribbon `kv-ribbon--row` under each count, 6 high, at most 200 wide, 6 under the headline (lifts 18 of 21, pistes 52 of 60 km); the card gets `kv-today--pf1` (text centred in the 56 row); the rows keep their height, accessible names and taps. Only rows with "X of Y": the directory's "21 lifts", "60 km of pistes" and the broken rows have none | proposed |
| Lifts tab | since D358 #3 (10 Nov) its own picture in the same anatomy: the lift day, section 1c | |

States (V1, `review/pistemap-states.html`, `review/pistemap-noreport.html`): healthy = as above, the source in the accessible name only (D256). Stale = "Pistes open as of 09:10" in the open row, the caution banner above the block and "Resort website · 09:10" under it unchanged (outside the block). A depth not reported = "no report" as the value, no I-beam (a dashed ring at the measuring point), the layer fades out toward that end, no thickness claimed; the accessible name says "in the valley not reported" (review frame `pistemap-noreport`, art `-novalley`) or "at the top not reported" (Fix 2 #2, 8 Nov, call 46: review frame `pistemap-notop`, art `-notop`). Neither depth reported is not designed (the pass stops with a clear error). Directory fallback (only "60 km in total") = the open row alone, "Pistes in total · 60 km", no picture and no ribbon (`kv-pf1--one`, the hero keeps `--short`'s content line 132) and "Ski area directory" under it. Broken = every piste source fails (no live status, no saved list, no ski area directory entry; Fix 2 #2, 8 Nov, call 47): the Lifts broken pattern: no facts, so no hero and no sky; one empty state (Source offline) "No piste list right now" / "Check the piste board at the valley station in Kaltenbach.", "Piste data not loading" once, one Outlined "Try again"; no filter and no list (without a piste list Alpy's day scores have nothing to sit on); the top bar on the page (`bar_on_page`). Drawn as the fifth cell of `review/pistemap-states.html` ("no piste data"). The resort website failing alone never shows this (degraded or directory instead). Dark: the night drawing (`pistes-section-dark.svg`) on the night sky (`review/pistemap-dark.html`).
Contrast (measured on the renders, board d327): values 13.1 to 15.7:1 Light, 10.7 to 12.5:1 Dark; labels 5.3 to 6.3:1 Light, 5.6 to 6.6:1 Dark; ribbon and I-beams 7.2:1 and 10.5:1 (graphics, floor 3:1); snow and ground lines are decoration (2.5:1), never the only carrier of a value. Every picture aria-hidden; the group's accessible name keeps the kit's sentences.
Android: ONE Compose `Canvas` draws the section from the two values (gradients, a clipped path for the hatching; the fade of a missing value as a horizontal alpha gradient on the layer's paint; no filter, no mask), the labels and the open row are `Text`, the ribbon a `LinearProgressIndicator`-shaped `Box` (no animation). About one day.

**Larger text (QA G2-M1, 11 Nov; CSS 6b "larger text", `kv-pf1--stack`; visual.py `PF1_FIT`, `_pf1_open(facts)`, `_pf1_plain`).** The labels on the scene's sky are placed for 1x text and grow sideways and upward with it. So the block switches layout when either holds:
- the font scale is above 1.3 (Android's 130 % step; Android 14's non-linear 200 % counts as 2.0), or
- two label boxes come within 8 dp of each other, or a label comes within 8 dp of the app bar's title or icons (the bar itself is transparent over the sky and ends where the scene starts, so its content is what counts).

Then the labels leave the scene: their values become rows of the open block in the normal flow, above the open row, in the open row's style (Body/Medium label on-surface-variant left, Data/Small value on-surface right): "Snow at the top · 160 cm", "Snow in the valley · 45 cm" ("no report" when not reported), then "Pistes open today · 52 of 60 km" 12 dp under them (gap 8 + 4) and the ribbon. The scene stays as decoration without its leaders (the `-plain` art: same drawing, no dotted leaders; the I-beams and the ring of a missing value stay). Any row whose value does not fit wraps the value under its label at the start ("52 of 60 km"), 2 dp under it; the label wraps between words; nothing is ever cut or ellipsized. The directory's one line (`--one`) has no labels, so only the wrap applies.
```html
<div class="kv-pf kv-pf1 kv-pf1--stack" …>                 <!-- the class is set by the fit measure, never by hand -->
  <div class="kv-pf1__scene" aria-hidden="true"><img src="…/pistes-section.svg"> <img class="kv-pf1__plain" src="…/pistes-section-plain.svg"> …labels (hidden)…</div>
  <div class="kv-pf1__open" aria-hidden="true">
    <span class="kv-pf1__row kv-pf1__row--fact"><span class="kv-pf1__label">Snow at the top</span><span class="kv-pf1__km">160 cm</span></span>
    <span class="kv-pf1__row kv-pf1__row--fact"><span class="kv-pf1__label">Snow in the valley</span><span class="kv-pf1__km">45 cm</span></span>
    <span class="kv-pf1__row"><span class="kv-pf1__label">Pistes open today</span><span class="kv-pf1__km">52 of 60 km</span></span> <span class="kv-ribbon">…</span></div>
</div>
```
The fact rows and the `-plain` image are always in the markup and drawn only in `--stack` (at 1x nothing stacks, so every 1x render is unchanged). The screen reader is unaffected: the group's accessible name already says every value. Probed at 1.0, 1.3, 1.5, 2.0 and Android 14's non-linear 200 % (`Sessions/2026-11-06_visual-rollout/qa/fix-G/probe_pf1.py`, shots `pf1-*.png`, board `G2-M1-larger-text-board.png`): Pistes keeps the scene at 1.0 and stacks from 1.15 (its two labels come 2.3 dp apart there; at 1.3 the top label is also 4 dp under the title); no text overlaps or is cut in any frame or state at any scale.
Compose: read `LocalDensity.current.fontScale`; lay the labels out once (`SubcomposeLayout`, or `onTextLayout` on each label `Text`) and compare their bounds with each other and with the app bar's title and navigation icon; when `fontScale > 1.3f` or any gap is under 8.dp, draw the `Canvas` without leaders and put the two values as `Row`s (label `weight(1f)`, value) in the `Column` above the open row; `FlowRow` for a row whose value must wrap. Re-measure on configuration change.


## 1c. The Lifts top: V1 "Peak to peak" (D357 #1, D358 #3, D360, 10 Nov; proposed DS addition `kv-lf1` = the `kv-pf1` anatomy as it is; CSS section 20; `_lift_facts`, `lifts_hero` in visual.py)
**Changed 11 Nov 2026 (D368): the top now runs valley to mountain (one lift, its first ride up and last ride down, its name along the cable); see "Changed 11 Nov 2026 (D368 (5), D369)" at the end of this file, which wins over this section where they differ.**
Picked from two variants (`_d357/lifts/`, review copies `review/d358-lifts.html`, `-dark`, `-stale`; V2 Panorama rejected). Erfan's fixes are in: the two times in the Pistes depth style, and the open lifts as one continuous ribbon like Pistes' "open today" (not 21 segments). Lifts and Pistes now read as one pattern when you switch tabs: a picture of the place with its two key numbers on its sky, one row and one ribbon under it.
```html
<div class="kv-hero kv-hero--short kv-hero--pf1">            <!-- content from 88, as Pistes -->
  <div class="kv-hero__art">…short sky (Dark: the night sky)…</div>
  <div class="kv-pf kv-pf1 kv-lf1" role="group" aria-label="Lifts in Hochzillertal: 18 of 21 lifts open today. Lifts run 08:30 to 16:00. Resort website, 16:40">
    <div class="kv-pf1__scene" aria-hidden="true"><img src="../assets/visual/lifts-section.svg" alt="" width="360" height="190">
      <span class="kv-pf1__lab kv-pf1__lab--valley" style="--x: 60.7px; --b: 82px"><span class="kv-pf1__value kv-pf1__value--big">08:30</span><span class="kv-pf1__note">first lift</span></span>
      <span class="kv-pf1__lab kv-pf1__lab--top" style="--x: 284.4px; --b: 74px"><span class="kv-pf1__value kv-pf1__value--big">16:00</span><span class="kv-pf1__note">last lift</span></span></div>
    <div class="kv-pf1__open" aria-hidden="true"><span class="kv-pf1__row"><span class="kv-pf1__label">Lifts open today</span><span class="kv-pf1__km">18 of 21</span></span>
      <span class="kv-ribbon"><i style="--v: .8571"></i></span></div>
  </div>
</div>
```
| Part | Spec | Token |
| --- | --- | --- |
| Hero | `--short` + `--pf1`, exactly as Pistes (1b) | raw 88 |
| Scene | 360 x 190 edge to edge, aria-hidden; art `lifts-section.svg` (Dark `-dark`; without leaders `-plain`, `-plain-dark` for larger text), drawn by `gen_d358_art.py` `lifts_scene` (QA G2-m4, 11 Nov: moved out of the review folder `_d357/lifts/`, byte-identical): the far massif (depth only), two snowy knolls with a station each, the dashed cable sagging between the stations with three resting cabins, a few firs, the foot melting into the sheet. Each station stands at its time on the app's 07 to 18 day (the hour strips' frame, D295): x = 16 + (h − 7) / 11 × 328, so 08:30 at x 60.7 and 16:00 at x 284.4; a short lift day draws a short span. A dotted leader runs from each label down to its station (the Pistes I-beam leaders) | art needed |
| Labels | on the scene's sky over their stations, LEFT and RIGHT by time on the 07 to 18 day (QA G2-m3f: the first lift's label starts at its leader, the last lift's ends at its leader; the classes `--valley` / `--top` only name the anchor side, never bind valley or mountain data to them), each ending 40 dp over its station (--b 82 and 74): the time in **Headline/Small (tabular)** on-surface, the note "first lift" / "last lift" in Label/Small on-surface-variant: the Pistes depth style, 24 over 12 (D358 #3a) | `--alpy-type-headline-small`, `--alpy-type-label-small` |
| Open row | "Lifts open today" Body/Medium left, "18 of 21" Data/Small right, then the Pistes ribbon (`kv-ribbon`, continuous, 10 high, open share blue-600 on slate-150, Dark blue-300 on night-600; D358 #3b) | as 1b |

States (`review/lifts-states.html`, `review/lifts-dark.html`): healthy = as above, the source in the accessible name only (D256). Stale (degraded, the resort page stopped at 09:10) = "Lifts open as of 09:10" over the ribbon, the caution banner above the block and "Resort website · 09:10" closing the sheet under it (outside the block, unchanged). Directory fallback (no live status) = the usual times at their stations with the healthy notes "first lift" and "last lift" (QA G2-M1a, 11 Nov: "usually" left the notes; the banner right above the scene says "Usual hours, no live status", and the accessible name keeps "Lifts usually run 08:30 to 16:00"), the row "Lifts in total · 21" without a ribbon (`kv-lf1--usual`; the row keeps the count, its height unchanged), "Ski area directory" under it. Broken (no lift source at all) = unchanged: no facts, so no hero and no sky; the empty state, the bar on the page. Other times than 08:30 and 16:00: the art is drawn from the times, so the pass stops with a clear error until `gen_d358_art.py` `lifts_scene(theme, first, last)` has drawn them (the app draws the scene from the two times at runtime).
Larger text: exactly 1b's rule (`kv-pf1--stack`): the rows "First lift · 08:30" and "Last lift · 16:00" above the open row ("Lifts in total · 21" in the directory), the scene without its two leaders (`lifts-section-plain`). The healthy, stale and directory tops keep the scene up to 1.3 (labels 62 dp apart, 28 dp under the app bar's icons) and stack above it; nothing overlaps or is cut at 1.5, 2.0 or Android 14's 200 %.
Contrast (measured on the Lifts render pixels, QA G2, 11 Nov): the times 13.1 to 13.6:1 Light, 10.7 to 11.2:1 Dark (key data, floor 7:1); the notes 5.3 to 5.5:1 Light, 5.7 to 5.9:1 Dark (floor 4.5:1); the ribbon's pixels are the same as Pistes' (7.2:1, graphic). In the larger-text rows the values and labels sit on the sheet's white (Dark: the night sheet), higher than on the sky. Every picture aria-hidden; the group's accessible name keeps the kit's sentences.
Android: ONE Compose `Canvas` draws the knolls, the cable and the cabins from the two times (x from the times as above); the labels and the row are `Text`, the ribbon as Pistes. Under a day.

## 2. Rules
- Exactly three cells (one only when the source has one fact, `--one`); label, value and note rows sit at the same y in every cell (measured r4: 0 / 22 / 48 dp).
- A value that does not fit wraps under large font scaling; never ellipsize a number.
- Official facts (Pistes) and Alpy forecast facts (Weather) use the same cells; the hero or card they sit in says which they are.

## 3. States
Data states are the kit's own (weather-card.md, official-status.md): this layer adds no state and no copy; healthy data shows no source line (D256), stale, fallback and broken keep the kit's Freshness line under the cells. Dark: tokens only.
Drawn on the ski area page's Weather card (part-1, `review/page-states.html`): late or stale = the degraded "Forecast · 11:00" closes the stub under the three cells (the kit's "the line closes the card"); forecast not loading = no cells at all: the card is its head and the broken line "Forecast not loading" in one part, no tear (`weather_card` leaves it as the kit card; the chevron at the head's trailing edge as everywhere). Every Weather card for Hochzillertal on Saturday shows the r6 snow day (OPEN_CALLS 5: "Sunny until 12, then snow", Sun 5 h, feels like −13°, gusts 55 km/h); its accessible name keeps the state's own age ("Forecast 17:00", "Forecast from 11:00, the 17:00 one is late").

Drawn on the short hero (part-2, `review/lifts-states.html`; Pistes since D332 #3: 1b): stale = the note says it ("as of 09:10", "open as of 09:10") and the caution line "Resort website · 09:10" closes the sheet under the cells (`kv-hero__fresh`); directory = the cells the base data has ("21" in total and the usual hours on Lifts; one cell on Pistes) and the line "Ski area directory"; healthy = the source in the group's accessible name only. The group's accessible name is the kit's own sentences ("Lifts in Hochzillertal: 18 of 21 lifts open today. Lifts run 08:30 to 16:00. Resort website, 16:40").

Drawn in the day sheet (part-6, `daysheet`, row6-states, row6-kit; `day_facts`, `kv-facts--day`): Summit, Valley and New snow (the kit's `kit-day-stats`, Alpy's forecast for a day ahead) take these cells: icon 16 + Label/Small over the value at Data/Small in ink (`kit-weather__stat` markup, the same as Weather; was Data/Medium in alpy-title blue, left-aligned, with the unit at Title/Small). Two rows (no note row: the sheet has no "when"). The sheet keeps the kit's frame around them (16 under the header, hairlines above and below, padding 16); content, the list role and its name ("Saturday at Hochzillertal") unchanged; the too-early and broken sheets have no stats. Value 15.7:1 on white. OPEN_CALLS 26.

## 4. Accessibility
Label 6.3:1, value 15.7:1 on white (r4); on the Lifts sheet over the art's fade: label 5.9:1, value 14.6:1. Pistes section: 1b.

## 5. Android (Compose)
`Row(Modifier.height(IntrinsicSize.Min))` with three `Modifier.weight(1f)` columns centred and `VerticalDivider` between; values with `fontFeatureSettings = "tnum"`.

## Changed 8 Nov 2026 (Fix 1 #5, QA B-B3): difficulty marks in Dark
In Dark the blue circle and the red square get the 1.5 dp on-piste (white) outline the black diamond already has (`--alpy-stroke-piste-outline`, `--alpy-on-piste`): the mark is the information on Pistes (D191), and white against the night card is 14:1 (the blue alone was 2.4:1, the red 2.9:1). The piste colours stay reserved and the same in both themes; no token change.

## Changed 8 Nov 2026 (Fix 2 #2, QA B-M3, B-m8)
The Pistes facts gain two states: every source fails (the Lifts broken pattern, `pistemap-states` cell 5; `_short_hero` without a facts card returns the page with the bar on it) and the top depth not reported (`pistes-section-notop(-dark).svg`, `review/pistemap-notop.html`; `_piste_facts` no longer stops). 1b says how each looks.

## Changed 11 Nov 2026 (QA G2: M1, m3e, m3f, m4)
- 1b and 1c: a larger-text rule for the `kv-pf1` anatomy (both tops): above font scale 1.3, or when labels come within 8 dp of each other or of the app bar's content, the labels leave the scene and become rows of the open block; the scene stays without leaders (`-plain` art); a row's value wraps under its label. 1x is unchanged.
- 1c: the directory fallback's notes are the healthy "first lift" / "last lift" (the banner says usual hours; the accessible name says "usually").
- 1c: the labels are described as left and right by time (not valley and mountain station), in the `data-c` too; the contrast measured on the Lifts renders is in.
- 1c: the art's generator is `gen_d358_art.py` (`lifts_scene`), no longer the review folder.


## Changed 11 Nov 2026 (D368 (5), D369: the 11 Nov design review)
1c, the Lifts top, runs **valley to mountain** (Erfan: "these lifts go from valley to the mountain, not mountain to mountain"). Written by `d368_c.py` (run by `d368.py`, the last step of `build.py`), CSS `kit-visual.css` 20b, art `assets/visual/lifts-up.svg`, `-dark`, `-plain`, `-plain-dark` (`gen_d358_art.py` `lifts_up_scene`, section 1b). The D358 files (`lifts-section*.svg`, `lifts_scene`) stay unchanged as the record (`review/d358-*` use them).
- **Kept exactly (D358 craft):** the hero (`--short --pf1`, content from 88), the scene 360 x 190, the sky, the far massif, the knoll drawing (lit body, shade face, ribs, the fading snow outline), the station and cabin shapes, the dashed cable with a real sag and three resting cabins, the firs, the dotted leaders, the foot melting into the sheet; the labels in the Pistes depth style (Headline/Small 24 over Label/Small 12); "Lifts open today 18 of 21" over the continuous Pistes ribbon; every state and the larger-text rule of 1b.
- **Changed, the direction:** the scene is ONE lift, the valley lift (Hochzillertal I, Kaltenbach to 1,260 m; example data). Its valley station sits low on the left (y 146) in the village (a few houses and a church tower in the station's house shape, the snow's light tones, snow on every roof; Dark: night tones), the cable rises to its top station high on the right (y 86) on the D358 knoll raised into a mountain (left face 0.86, shoulder 0.34), with three small firs on its lower face. x still comes from the two times on the 07 to 18 day (08:30 at 60.7, 16:15 at 291.8), so left to right reads both ways: up the mountain and through the day. The labels end 40 over their stations (--b 106 and 46).
- **Changed, the labels:** "08:30" / "first ride up" over the valley station, "16:15" / "last ride down" over the top station (the classes `--valley` / `--top` now ARE the valley and the top station). New: the lift's **name along its cable**, as piste maps name a lift (`kv-pf1__lab kv-lf1__name`): "Hochzillertal I" in Label/Medium on-surface-variant, rotated to the cable (−15.7°), its bottom centre 3 dp over the cable at t 0.6; being a `kv-pf1__lab`, the fit measure keeps it 8 dp from the times. Larger text: the name leaves with the labels; the fact rows read "First ride up, Hochzillertal I · 08:30" and "Last ride down · 16:15".
- **Accessible name:** "Lifts in Hochzillertal: 18 of 21 lifts open today. Hochzillertal I, Kaltenbach to 1,260 m: first ride up 08:30, last ride down 16:15. Resort website, 16:40" (stale: "open as of 09:10", no source in it, the line shows; directory: "usually first ride up 08:30, last ride down 16:15").
- **States:** unchanged in anatomy (stale: "Lifts open as of 09:10" + banner + "Resort website · 09:10"; directory: the valley lift's usual times with the healthy notes, "Lifts in total 21" without a ribbon; broken: no top). Data to confirm with Falco: the resort website gives per-lift times (the valley lift's first ride up and last ride down); whether the ski area directory knows one lift's hours (the directory state assumes it does).
- **Contrast (render pixels, 11 Nov):** times 13.2 to 14.5:1 Light, 10.9 to 12.2:1 Dark; notes 5.3 to 5.5:1 Light, 5.7 to 6.0:1 Dark; the name 5.3:1 Light (slate-600 on the sky), 5.7:1 Dark.
- **Android:** the same ONE Compose `Canvas` (valley, mountain, village, cable, cabins from the two times); the name with `drawText` under `rotate()` at the cable's angle; the times and the row are `Text`.
- **Controls under the top (`kit-filter-row`):** Type and Sector only; the Sort chip is gone ("Where" = Closest first needs location; the 3D map shows where a lift is; with one order left the chip has nothing to say). The order stays status first: open lifts by sector from the valley up, closed lifts at the END under "Closed today". Directory: Type only, the group head "All lifts, A to Z" says the order.
