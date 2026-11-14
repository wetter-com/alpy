# Visual peek: the player's character behind a card (kv-perch, kv-peek)

Proposed DS addition (8 Nov 2026, the D1 + D2 mix: D333, D334 #4, D335, D336, D337) · CSS `kit-visual.css` sections 1 (tokens) and 14 · written by `visual.py` (`perch()`; recipes `brief_card`, `_brief_state`, `page_mix`) · art `gen_character_art.py` (called by `gen_visual_art.py`) → `assets/visual/peek-*.svg`, sizes in `assets/visual/characters.json` · placeholder art in the game's hand ("art needed").
Why: the middle of long pages was dull (D333); the crystals added little. The player's Snow Rush animal (Nussi by default) shows up where a card gives it something to react to, with an emotion from that card's data (D334 #4). One character at a time, with a break between them (D336 #4).

## 1. Anatomy
```html
<div class="kv-perch [kv-perch--brief]" style="--kv-peek-w:78.6px;--kv-peek-h:47.6px;--kv-peek-edge:47.6px">
  <img class="kv-peek" src="../assets/visual/peek-brief-nussi.svg" data-dark-src="../assets/visual/peek-brief-nussi-dark.svg" alt="" aria-hidden="true">
  <section class="alpy-card kv-brief …">…the card, unchanged…</section>
</div>
```
| Part | Value | Token |
| --- | --- | --- |
| Perch (wrapper) | `position: relative`; margin-top = edge + air - the gap already there | `--kv-peek-edge` (inline, from characters.json) |
| Air above the drawing | 12 dp under a card; the brief: 16 dp under the hero's card edge (D337 #2, was 8) | `--kv-peek-air`, `--kv-peek-air-brief` |
| Gap already there | 16 (the page gap); 24 under the hero sheet (gap 16 + the sheet's 8) | `.kit-scroll > .kv-hero + .kv-perch` |
| Peek | absolute, z 0, behind the card (z 1); its bottom = the card's top edge; right inset 16 (brief 8) | `--kv-peek-inset`, `--kv-peek-inset-brief` |
| Size | the art's own w x h (dp), inline | `--kv-peek-w`, `--kv-peek-h` (raw: art size) |
| Card | unchanged; in front (`.kv-perch > .alpy-card`: relative, z 1) | |
The card hides the lower body by design; nothing else may clip the drawing (only the frame's `kit-scroll` clips, and every peek sits inside the 360 frame).

## 2. The rules (from `_d334c/notes.md` "The rules", as amended by D335 to D337)
1. **Where:** a character where the card gives it something to react to (its data or a clear context); the snow load (visual-cap.md) on plain cards; everything else nothing.
2. **Count:** at most 2 characters per screen, never two in one viewport: 640 dp or more apart, one at a time with a break between them (D336 #4); fixed per screen in its recipe (no runtime measuring). The Profile's hero Nussi and the streak friends share a viewport: the game zone's exception (PLAN default 3). At most 2 snow loads per screen. Never a load and a character on the same card.
3. **Never** on the answer (hero, lead, score), on alerts (closures, Last lift home, the 06:30 change; **official warnings: since D346 #6 the small worried peek, see the D346 section, and nothing else**), on sheets, maps, the 3D map, stories or Settings. A screen or frame that shows a warning, a closure, broken data or a data banner (offline) shows **no character at all** (calm wins; `calm()` in visual.py: classes `alpy-freshness--broken`, `alpy-data-banner`, `kit-warning`, `kit-closure`, `kit-change`, `kit-lastlift`, and since part 2 `kit-snow-none`: Snow news not loading). Erfan's pick overrides this rule for the countdown on Home before your ski days (Ready, D335 #4).
4. **Never over text or a target:** a peek stands behind its own card, 12 dp or more from text, pointer-events none; inside a card the character takes the art's place and stays 12 dp above the button.
5. **Who:** the player's Profile pick (the last played Snow Rush animal), Nussi by default (before the first game, and whenever the pick has no art for a pose: `char_name()` falls back); only unlocked animals; the streak friends are two other animals. Review frames show Nussi (PLAN default 9).
6. **Emotion from the card's data**, not from the streak (the streak mood stays on the Profile hero and the nav avatar).
7. **Data honesty:** a pose claims only what fresh data says. Stale, late, fallback or broken data: no pose on that card (and the settled snow load where a load belongs).
8. **Motion:** a peek rises 12 dp from behind its edge on the first view per session (240 ms, emphasized decelerate) plus one beat (the brief: the banner slides 2 dp down onto the screen and the bell swings once, 150 ms; the dig: one snow puff). Reduce Motion (Android "Remove animations", `prefers-reduced-motion`): drawn in place.
9. **Accessibility:** decoration only (`aria-hidden`, `alt=""`; Compose `contentDescription = null`); text 4.5:1 and key data 7:1 untouched; in Dark every drawing has the moonlight rim (blue-300, a silhouette stroke under the shapes) so dark animals keep their outline on the night page.
10. **Never crop** a tail, ear, hat or ski tip (D336 #5): every SVG passes the crop check of `gen_character_art.py` (Light and Dark, 2 grid units of margin on the top, left and right; a peek's bottom is its card edge; the ready figure and the caps on all four sides). Light and Dark share one viewBox.

## 3. The pose vocabulary (files in `assets/visual/`, each with a `-dark` twin)
| File | Pose, meaning | Size (dp) | Edge (dp) | Used (D337 plan) |
| --- | --- | --- | --- | --- |
| `peek-brief-nussi`, `-pips` | Evening: head, nightcap and the paw holding up the phone; the notification banner with a **yellow bell** over the top of the screen, a small white moon (D336 #3 #6, D337 #2, D338, D339: the banner 17.5 grid units, the bell 12.9 units tall on its 13.1 tile, the moon 6.6 across with one faint halo: the bell is the first read, 2.0x the moon's height). No tail, no body | 78.6 x 47.6 (Pips 85 x 47.6) | 47.6 | the brief card, Get (page, homeoff, the opt-in backdrop) |
| `peek-brief-nussi-on`, `-pips-on` | the same **yellow bell** (D346 #3: no check; the card's words say "on"; the files equal the Get files, kept as names so the app can alias them) | same | same | the brief card On and On before 19:00 (pageon, row3-states) |
| `peek-brief-nussi-denied`, `-pips-denied` | the same, a **muted grey bell** (frost-400 on a frost-200 tile): notifications denied | same | same | the brief card, notifications denied (row3-states) |
| `peek-sun-nussi` | Sun: sunglasses, paws behind the head, the whole tail (drawn at .66, D336 #5) | 76.6 x 63 | 55.1 | Follow the sun, 3 h of sun or more on the shown day |
| `peek-dig-nussi` | Fresh snow: digs, snow flies up | 109.4 x 72.6 | 63.5 | not used: Today in your areas has no 24 h figure in the example data and Home Today always shows the change card (calm) |
| `peek-moresnow-nussi` | More snow (D340 #4): a rounded heap of fresh snow on its head (D345: about a semicircle with soft uneven lumps and two little drips, no outline, a soft radial shade at its edge; the ears sink into it, nothing pokes out; never rimmed in Dark), paws up, four Alpy snowflakes falling to it; the card's edge at the scarf (D344: head and paws, less body) | 96.0 x 58.1 | 58.1 | More snow on Weather, 10 cm+ (the card's own art is now the minimal flakes, kit/snow-news.md); Tomorrow in your areas on Home Tomorrow at 10 cm+ with no alert (not shown with the example's 8 cm) |
| `peek-snowcoming-nussi` | Snow coming: shovel, looking up | 100.3 x 78.1 | 69 | superseded by `peek-moresnow-nussi` (D340 #4: "I don't see the concept of more snow"); file kept, no recipe uses it |
| `peek-choosing-nussi` | Choosing: binoculars | 92.8 x 78 | 66.8 | areas-a, beside "Popular" (built, part 3); not on the Resort tab's empty favourites (no card to stand behind, OPEN_CALLS 74) |
| `peek-ready-nussi` | Ready as a peek (goggles up, skis) | 91.3 x 70 | 70 | not used by the plan (the countdown uses `ready-*`) |
| `peek-dressed-nussi` | Dressed: goggles down, buff (feels like −10 or colder) | 88.2 x 72.6 | 63.5 | Before you go on the brief, only without a warning (part 2: a warning is on screen, so none) |
| `peek-asleep-nussi` | Asleep in the evening nightcap | 88.2 x 79 | 69.9 | inside "Season starts soon" / "Season over" on the off-season Home (built, part 3: `kv-asleep`, section 4c) |
| `peek-sleep-nussi` | the D333 dozing pose, superseded by Asleep | 88.2 x 74.1 | 63.5 | none (kept for completeness) |
| `peek-friends`, `peek-friends-frozen` | the streak friends: Pips rings the cowbell, Hops cheers; frozen: the broken streak huddle | 121.5 x 73.2 / 121.5 x 67 | 69.4 / 63.2 | Your streak on the Profile, beside its head, 4 dp from the card's right edge (built, part 3) |
| `ready-nussi`, `ready-pips` | the countdown figure (not a peek): goggles up, skis, a wave, on a snow mound | 81.6 x 90 / 81.8 x 90 | none | the countdown on Home before your ski days (built, part 2: `kv-ready`, kit/trip-countdown.md) |
Only Nussi has every pose; Pips has the brief and Ready; Hops has none of its own yet (rule 5 falls back to Nussi). Art per animal: game team (OPEN_CALLS).

## 4. The ski area page (part 1, `page_mix` and `brief_card`)
| Touch | Data that earns it | Measured (page-full) |
| --- | --- | --- |
| Brief peek over "Get your ski brief" (pageon: the On art) | the brief state | art box 16 dp under the hero's card edge; 41 dp from the nearest text (the hour labels); card top 553.6 |
| Follow the sun peek | 5 h of sun tomorrow (the Weather card's own value; 3 h+), fresh forecast, no calm | 37 dp from the nearest text; 760 dp below the brief peek (rule 2) |
States (page-states): no character on forecast not loading, not loading, 3D map offline, offline, offline cams and lifts (calm); no sun peek on forecast late and stale (rule 7) and no sun tomorrow. The page grows 79 dp in all (page-full 1626 to 1705; D336's sample 1697 + the 8 dp of air D337 #2 added); long names: unchanged (the touches are below the half shown).

## 4b. Home, the brief and Weather (part 2, 8 Nov 2026: `trip_ready`, `areas_mix`, `next_snow_peek`; brief peek via `brief_card`)
| Screen (frames) | Character | Data that earns it | Measured |
| --- | --- | --- | --- |
| homebefore (-full, -dark), daysheet, row6 | Ready in the countdown's art slot (`kv-ready`, not a peek) | the countdown itself (Erfan's pick, D335 #4); none on calm frames (offline, Snow news or the forecast not loading: the phone stays) | 49.8 dp from the nearest text |
| homeoff (-full), row6 | the brief peek (Get) | the brief state | 62.8 dp from the nearest text |
| forecast (-full), forecast-states | More snow (`peek-moresnow-nussi`, D340) behind More snow | 10 to 20 cm Sunday night (middle 15: 10 cm or more), fresh; none on Monday's example (5 to 10 cm), cached, broken | 23.5 dp from the nearest text |
| hometom (-full), place, row4 | More snow (`peek-moresnow-nussi`) on Tomorrow in your areas (instead of its load) | 10 cm or more at your areas, fresh, no alert | not shown: the example's 5 to 11 cm (middle 8) earns the 12 dp load |
| hometoday, live, home-dark, brief (-full, -dark), share, row4, row5 | the worried peek on the warning card only (D346 #6; none in an offline or broken-data frame, QA E-m1) | calm otherwise: the change card, a closure, Last lift home or a warning is on screen | |
| restday | none | nothing to react to (the rest card is the answer) | |
One character per screen in part 2 (part 3: one per screen too, the Profile's hero Nussi aside: the game zone's exception, OPEN_CALLS 50); the brief peek on homeoff and the load on the next card are about 200 dp apart (a character, then a load: allowed, rule 2 counts characters).

## 4c. The Profile, the Resort tab, onboarding, Lifts, Pistes, the off-season Home (part 3, 8 Nov 2026: `streak_friends`, `areas_choosing`, `season_asleep`)
| Screen (frames) | Character | Data that earns it | Measured |
| --- | --- | --- | --- |
| ~~profile (-full), row7-main, row7-states, row7-kit~~ RETIRED 11 Nov (D367: the approved Profile; Nussi stands in the streak week, kit/game-profile.md; `streak_friends` no longer in the recipe) | the streak friends behind Your streak (`kv-perch--beside --friends`): met today = the cheer, broken (both frozen states) = the frozen huddle | the streak (on the phone); none while there is still time today, after a skip or before the first game (no streak news, OPEN_CALLS 73); none on the offline frames (rule 3) | 47.9 dp from the nearest text ("days in a row"); the section moves 25 dp lower (frozen 19) |
| areas-a | Choosing beside "Popular" (`kv-perch--beside` on the list) | a context, no data (always) | 44 dp from the nearest text (the search bar's placeholder); the drawing 12 dp under the search bar; label and list 23 dp lower |
| row8-offseason-home (-full), row8-main, row8-states | asleep INSIDE "Season starts soon" and "Season over" (`kit-status-card__art kv-asleep`, in the spot's place) | the opening dates, fresh; the spot stays when the card leads Home (the answer, OPEN_CALLS 77), with dates from the directory (rule 7), dates not loading and offline (rule 3) | 39.2 dp from the text (Dark 35.6); the card's bottom edge cuts it at the peek edge; 16 dp from the right edge |
| resorts (-full), row7 Resort cells | none (Your favourites takes a load); the empty favourites state has no card, so no Choosing (rule 4, OPEN_CALLS 74) | | |
| lifts, pistemap and their states, Dark, no report | none (one load on the first card) | | |
| stay, optin, row3-states, row3-kit | the brief peek (Get; On: the check; denied: the grey bell) on the page behind the sheet and on the kit's state cards; none on stay offline (calm) | the brief state | as part 1 |

### 14b · a peek beside a head (CSS)
The head keeps its 4 dp to its card (D354; the list label 12): the perch adds no room (`kv-perch--beside`, margin-top 0), the drawing rises beside the head on the right, and the head's container makes the room above the head (`kv-headroom`, `--kv-peek-edge` inline): a Home section's margin = edge + air - (16 page gap + 20 head + 4) (D354); the list label's margin = edge + air - (20 line + 12). The friends sit 4 dp from the card's right edge (`kv-perch--friends`, the approved D335 sample). The onboarding list (`kit-area-list`, one card group) stands in front like a card (`.kv-perch > .kit-area-list`, z 1).

### 14c · the character inside a card (CSS)
`kit-status-card__art.kv-asleep`: the art's own w x h inline; `align-self: flex-end` with a negative bottom margin of (16 card padding + h - edge), so the card's bottom edge cuts the drawing exactly where a peek's card edge would and the card (overflow hidden) clips the rest; the row's gap keeps 12 dp to the text; 16 dp from the right edge, so the rounded corner never touches the tail. Android: an `Image` in the card's art slot, `Modifier.offset(y)` to the card's foot inside a `clip(RoundedCornerShape)` card; `drawable-night` for Dark.

## 5. Android (Compose), iOS
- **Android:** `PeekBehind(card, pose)`: a `Box` with the pose's vector drawable under the card (`zIndex`), offset up by its edge, no hit area; `AnimatedVisibility(slideInVertically)` off under Remove animations. One vector drawable per file, `drawable-night` for `-dark` (the rim is one extra path, no filter). The banner, moon and bell are part of the drawable (no live content). Placeholders until the game team's art or Lottie rigs.
- **iOS:** the same art as PDF vectors in a `ZStack` behind the card; no other change.

## Changed 8 Nov 2026 (Fix 1)
- **#11e, rule 3 applied to the brief's denied state:** "Your 19:00 brief can't reach you" carries the amber alert disc (a caution), so it is calm: **no character** on that card (was the peek with a muted grey bell, which still smiled over the bad news). The `peek-brief-*-denied` files stay generated but unused (OPEN_CALLS 59 closed by this).
- **#11h, the streak friends:** the two Snow Rush animals OTHER than the player's pick (cast: Nussi, Pips, Hops), never the pick itself; locked or not (they are the game's cast, the streak's company, not a reward). Drawn: Pips and Hops (the default pick Nussi). Another pick needs its own pair (`peek-friends-nussi-hops`, `peek-friends-nussi-pips`, and their `-frozen`): until that file exists the art falls back to **no friends** (the section as on a neutral day), never to a pair that holds the pick (`visual.py friends_art`). Art needed: OPEN_CALLS.

## D346 (8 Nov): warnings, the brief bell, the rest pose
- **Warnings** (rule 3 changed for warnings): every official warning card gets `peek-worried-nussi` (any warning: worried eyes, raised inner brows, the paws gripping the card's edge; 39.7 x 28.5 dp) or `peek-worried-wind-nussi` (a wind warning: the ears blown back, three wind streaks; 58.5 x 28.5 dp). Only the top of the head shows. `kv-perch--beside kv-perch--warn`: the drawing rises into the "Official warnings" head row on the right, 24 dp from the card's right edge, no extra room. It is the only character on a screen with a warning (every other peek stays off, rule 3). Recipe: `visual.py warning_peek` (in `apply`, every screen).
- **"Get your ski brief" art**: the On state shows the yellow bell too (no check; the card's words say "on"); the moon on the phone 30 % bigger (`MOON_R` 4.3; the bell stays larger).
- **Rest figure** (`rest-nussi`, 74.6 x 82.5 dp): no skis; a big steaming mug held in both paws in front of its chest, eyes closed.
- **Guards (QA E, 9 Nov):** no worried peek in a frame with a data banner (offline) or broken data (rule 3 stands for those, E-m1). Larger text: when the font scale is over 1.3 or the "Official warnings" title comes within 12 dp of the drawing, the peek is not drawn (`kv-perch--quiet`, `visual.py WARN_GUARD`; Compose: `LocalDensity.current.fontScale` and `TextMeasurer` on the head title; E-m3). The wind streaks get no Dark rim (E-m5).


## 4d. Before you go on Home the evening before (D357 V2, D358 #2a, D360, 10 Nov 2026: `home_before_go` in visual.py; CSS sections 14 and 21)
The brief's "Before you go" card (same content: "Buff and goggles · feels −12° up top", "Sun cream · bright sun on the Hintertux glacier", drawn as the Why V3 reason list, kit/why-rows.md) joins Home the evening before, right under "Tomorrow in your areas" (hometom, hometom-full, place, Home's states in `row4-states` and `row8-states`, `hometom-dark-full`). Proposed DS addition (its place on Home).
| Part | Value | Token |
| --- | --- | --- |
| Pose | `peek-dressed-<animal>` (Nussi by default): goggles and buff, it reacts to the first line (feels −12° up top) | art 88.2 x 72.6, edge 63.5 (characters.json) |
| Tucked (D358 #2a) | the drawing shows 16 dp less above the card edge than its art edge: `--kv-peek-edge` inline = 63.5 − 16 = 47.5, on the section (kv-headroom) and the perch; inset 16 (`kv-perch--tucked`) | `--kv-peek-edge` (inline) |
| Beside the head | `kv-perch--beside` + `kv-headroom` (14b): the head keeps its 4 dp to the card, the drawing rises beside it on the right | |
| Air above (D360) | 12 dp more than a peek's own air between the last area card and the drawing's top, so the two parts read apart: `.kv-beforego { --kv-peek-air: 12 + 12 }` (the section's kv-headroom margin reads it) | `--kv-peek-air` (local value) |
States: shown wherever tomorrow has a forecast (also before 19:00: the answer exists from the 17:00 forecast, D148; offline: from the saved brief); not drawn when the areas have no forecast at all (`hometom-broken`). No character on a calm frame (rule 3: the offline and the late-forecast banners) or when the areas already carry one (rule 2): the card alone, no headroom. "No sun tomorrow" (`hometom-no sun tomorrow`) drops the sun cream line, so the card never contradicts the Sun and shade tile. Home with the brief off (homeoff) and Home before a rest day (restday) do not get it (the checklist belongs to the brief; a rest day has no ski day).
- **Changed 11 Nov 2026 (QA G1-m4):** the sun line names the place, "bright sun on the Hintertux glacier", on Home and in the brief, every frame (Home lists it under Hochzillertal and Kitzbühel, neither has a glacier; brand: name real places). One line at 1x (meaning column 240 dp), two lines from 1.15. Copy is Erfan's call ("up top in Hintertux" is the other form QA named). Source: `gen_row4.py CHECK`, `visual.py BEFORE_GO_ROWS` and `GLACIER` (the swap for sources made before it).
- **"Thursday added" (`row6-states`, restday · Thursday added; QA G1-m1):** Home turns into hometom's before-19:00 state for Thursday, but this frame draws the area cards as row 1 alone and no Before you go: the example data has no deciding reason and no checklist for Thursday (NOTES call 2), so none is invented. In the app both come from Thursday's forecast exactly as on hometom. The frame's caption says so.

Changed 11 Nov (D367): the streak friends (`peek-friends`, `peek-friends-frozen`) are retired on the Profile: the approved Profile draws Nussi in the hero and at today's gate of the streak week (kit/game-profile.md), so the friends would be a second and third character in the game zone. The files stay in assets/visual (unused); `streak_friends` and `friends_art` stay in visual.py (not in a recipe).

## Changed 11 Nov 2026 (D368)
- More snow (`peek-moresnow-nussi`) stays on every day of the Weather strip (forecast-day6 too): the card is the screen's next-snow highlight, from now. The card is tappable now (selects its day in the strip, trailing chevron); the peek is unchanged.
