# Visual cap: the snow load on a plain card (kv-capped, kv-cap)

Proposed DS addition (8 Nov 2026, the D1 + D2 mix: D333 D2, D334 #4, D335 #5, D336 #4) · CSS `kit-visual.css` sections 1 (tokens) and 15 · written by `visual.py` (`cap_wrap()`, `cap_tier()`; recipes `page_mix`, `snow_news`, `areas_mix`, `hours_cap`) · art `gen_character_art.py` → `assets/visual/cap-<6|12|18|24>[-dark].svg`, sizes in `assets/visual/characters.json` · placeholder art ("art needed").
Why: the middle of long pages was dull (D333). Plain cards (the less interesting ones, as Weather tomorrow) carry the snow that fell on them: "a lot of snow on top of the card" (D333, liked), no icicles (D334 #4, D335 #5: "looks more natural").

## 1. Anatomy
```html
<div class="kv-capped" style="--kv-cap-w:348px;--kv-cap-h:29.5px;--kv-cap-edge:15px;--kv-cap-ov:10px">
  <article class="alpy-card …">…the card, unchanged…</article>
  <img class="kv-cap" src="../assets/visual/cap-12.svg" data-dark-src="../assets/visual/cap-12-dark.svg" alt="" aria-hidden="true">
</div>
```
| Part | Value | Token |
| --- | --- | --- |
| Wrapper | `position: relative`; margin-top = edge - 4 (the load takes 4 dp of the gap above) + 6 under a section head | `--kv-cap-onto` 4, `--kv-cap-air` 6 |
| Load | absolute, z 3 over the card's top edge; left -ov (the round ends reach past the card's sides), top -edge | `--kv-cap-w`, `-h`, `-edge`, `-ov` (inline, raw: art size) |
| Shape | a pillow of a few long soft mounds along the 328 card; round ends that bulge a little past the sides and droop over the rounded corners as a soft overhang with a round tip that curls back onto the card's side; nothing hangs from them (D340 #2: the end is one piece with the load) | |
| Light | lit white, only the last 30 % of the depth tinted toward blue-50 (#eef5fc; D340 #2, was #d6e6f8 from 50 %: the drooping ends read as a separate, shaded piece), a blue-200 edge 1 dp under the outline (lifts the white off the near-white page), a soft blue-400 cast on the card under the foot | |
| Dark | the approved Pistes facts Dark snow: #b4c6d8 to #90a6bd, the #e8f0f7 surface line along the top (PLAN default 2; D334's #e8f0f7 fill read as a bright bar) | |

## 2. Tiers (depth of the snow above the card's edge)
| Tier | Data | File (w x h, edge, ov) |
| --- | --- | --- |
| 6 settled | no fresh data needed: it claims nothing (as the still header snow, D322); also every not-fresh case (rule 7) | `cap-6` (348 x 18.6, 9, 10) |
| 12 | 1 to 9 cm new snow (a forecast range counts by its middle: 5 to 11 cm = 8 cm) | `cap-12` (348 x 29.5, 15, 10) |
| 18 | 10 to 24 cm | `cap-18` (348 x 40.7, 21, 10) |
| 24 | 25 cm or more | `cap-24` (348 x 52, 27, 10; D340: the smaller bulge fits, no fitted viewBox any more) |
The data is the card's own (the forecast new snow for the shown day on Weather tomorrow and Hour by hour; 24 h new snow from the resort websites on Today in your areas, Lifts; the most new snow among the favourites). `cap_tier(cm)` in visual.py.

## 2b. Where the loads sit (part 1 and part 2, 8 Nov 2026)
| Screen (frames) | Card | Tier with the example data | Data |
| --- | --- | --- | --- |
| page, pageon, page-states (part 1) | Weather tomorrow | 12 (5 to 11 cm, middle 8); not fresh: 6 | the forecast for the shown day |
| homebefore (-full, -dark), daysheet, row6 | Snow news | 18 (16 cm at Hochzillertal); stale, directory, saved: 6; broken, none: no card, no load | the resort websites' overnight report, the card's own max (`snow_news`) |
| hometoday (-full), home-dark, live (-full), row5 | Today in your areas | 6 (the example day has no 24 h figure; with one it takes its tier) | the last 24 h of new snow at your areas (`TODAY_MIX`) |
| hometom (-full), homeoff (-full), place, row4, row6 | Tomorrow in your areas | 12 (Hochzillertal 5 to 11 cm, middle 8; Kitzbühel has no figure); late, offline, broken: 6 | the forecast for tomorrow at your areas (`TOMORROW_MIX`; Snow coming instead at 10 cm+) |
| brief (-full, -dark), share, row4 | Tomorrow in your areas | 12; offline, late: 6 | the same forecast (`BRIEF_MIX`) |
| restday (-full, -dark), row6 | Tomorrow in your areas | 6 (no figure for Thursday in the example) | the forecast for tomorrow (`REST_MIX`) |
| forecast (-full), forecast-states | Hour by hour | 12 (Saturday summit 9 cm over the day; valley 4 cm); Monday's example 18 (19 cm); cached 6; broken: no card | the chart's own hourly snow (`hours_cap`) |
| This week (homebefore) | none | | one load per viewport, on the card whose data earns it (D336 #4) |
Measured (part 2, `parts/d337-mix/check_part2.py`): the snow body 14 to 17 dp from the nearest text, every drawn pixel (with the faint cast) 12.5 dp or more; the card's first text 15 to 18 dp under its edge.

## 2c. Where the loads sit (part 3, 8 Nov 2026: `snowrush_cap`, `fav_cap`, `first_card_cap`)
| Screen (frames) | Card | Tier with the example data | Data |
| --- | --- | --- | --- |
| profile (-full), row7-main, row7-states, row7-kit | Snow Rush: since 11 Nov (D367) the leaderboard card ("Leaderboard today", under the two tiles; was the old stats card) | 6, every state, offline included (the first visit has no Snow Rush section, so none) | none: the settled snow claims nothing (PLAN default 4, OPEN_CALLS 51) |
| resorts (-full), row7-main, row7-states | Your favourites | 12 (the most new snow among the favourites: Hochzillertal 5 cm); a stale or directory row, a reports or forecast banner, offline: 6 (part 2's frame rule, OPEN_CALLS 75); no favourites yet: no card, no load | the resort websites' 24 h new snow on the rows |
| lifts (-full, -dark), lifts-states | the first sector card (Kaltenbach) | 12 (5 cm, Hochzillertal's resort website Friday 16:40, the Resort tab's figure, OPEN_CALLS 76); degraded, fallback: 6; broken: no list, no load | the resort website's 24 h new snow |
| pistemap (-full, -dark, -noreport), pistemap-states | Conditions tomorrow | 12 (Saturday 5 to 11 cm, the middle 8); degraded, fallback, broken, no piste scores (no forecast on the list): 6 | the forecast new snow for tomorrow |
| row8-states (hometom cell) | Tomorrow in your areas | 12 (as part 2's Home Tomorrow) | the forecast for tomorrow |
| areas-a, the off-season Home, stay and optin sheets (the sheet itself) | none | | |
Measured (part 3, `parts/d337-mix/check_part3.py`): the snow body 14 to 17 dp from the nearest text (Your favourites 17, Lifts 15, Pistes 17, Snow Rush 15.5); the card's first text 15 to 22 dp under its edge. Under a section head the load adds 6 (`kv-cap-air`), so the head sits 25 dp above its card (OPEN_CALLS 79).

## 3. Rules (kit/visual-peek.md section 2 holds the full list)
- Plain cards only; never on the answer, an alert, a sheet or a map; never a load and a character on the same card; at most 2 loads per screen (the plan uses one).
- 12 dp or more from any text: the snow body ends at the card's edge (+0.4), the drooping ends sit over the corners only, outside the text column (Weather tomorrow: 17 dp from the title, the left end 13 dp from the cloud icon).
- Data honesty (rule 7): late, stale, not loading, or the page offline: the settled 6 (claims nothing). The ski area page's states: forecast late, forecast stale, forecast not loading, 3D map offline, offline, offline cams and lifts take 6; the others the forecast's 12.
- Decoration only: `aria-hidden`, `alt=""`, pointer-events none (taps pass through to the card).
- Motion (spec): the snow settles in on the first open after new snow (400 ms); Reduce Motion: drawn in place.

## 4. Contrast (decoration; text and key data untouched)
Light: the white on the page 1.09:1, so the blue-200 edge (1.38:1) carries the shape (the foot is a whisper since D340) (accepted in D334). Dark: #b4c6d8 on the night page 9.7:1.

## 5. Android (Compose), iOS
- **Android:** `Modifier.snowCap(depth)`: a three-part vector drawable (two ends + a stretchable middle) drawn in `drawWithContent` above the card's top edge, no hit area; `drawable-night` for Dark; the settle-in animation off under Remove animations.
- **iOS:** an overlay `Shape` (or the same PDF vector) on the card's top edge; no other change.

## Changed 8 Nov 2026 (Fix 1 #11b, QA A-m2, C-m4): focus over the snow
While a capped card, or a row inside it, has focus, the card rises above its load (z 4): its focus ring (or the row's) shows whole. The load stays; its part over the card's edge tucks behind the card while focus lasts. Compose: `Modifier.zIndex(if (focused) 1f else 0f)` on the card over the load's layer.

## Changed 10 Nov 2026 (D360): the load on the first area card
"Tomorrow in your areas" is now one card per area (kit/visual-arearow.md): the section's snow load (same tier, same data, same settled 6) sits on the FIRST area card, the list item being the capped wrapper (`<li class="kv-capped">`); the head's extra 6 dp air before a capped card is kept through the list (`.kv-arearows > .kv-capped:first-child`). The Snow coming peek at 10 cm+ moves onto the first card the same way. "Today in your areas" is unchanged.

Changed 11 Nov (D367): on the approved Profile the settled 6 dp load sits on the leaderboard card (`visual.py _pf_board`, `cap_wrap(card, 6, …)`), 16 dp under the two Snow Rush tiles (`.kv-stat-tiles + .kv-capped`, kit-visual 22c: the load keeps 7 dp clear of the tiles); `snowrush_cap` is no longer in the recipe. The tiles carry no load (two loads in one section would be one too many).

## Changed 11 Nov 2026 (D368)
- forecast-day6 (-full), forecast-states row "Days 3 to 16": the day card "Top and valley" takes the snow load of the shown day: tier 12 (Wednesday 2 to 6 cm, middle 4); cached 6.
