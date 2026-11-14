# Visual art: the art of the kit-visual layer and how it is made

Proposed DS addition (6 Nov 2026, approved r6, D287, D302 to D322) · generator `gen_visual_art.py` (one deterministic script) · placement `place_visual.py` · output `assets/visual/` and `assets/visual/placed/`.
Why: one illustration family runs through the app: the two-face mountain with the sun on its left side (the first-sun art, D287, D305), soft shapes, the first-sun palette, round caps, baked blur only.

## 1. Inventory (every file is placeholder art: "art needed", an illustrator redraws it; names and sizes stay)
| File | Size | Used by | Notes |
| --- | --- | --- | --- |
| `band-home-bluehour.svg` / `band-home-night.svg` | 360 x 200 | Home hero `--band`; the brief hero `--brief` and the share picture (part-4) | Sundial's band (D314) with ONE long gondola across the sky (D328, D325 v2: a dashed cable sagging from the valley off-frame left to a top station on the summit's left shoulder, one pylon, two cabins 4.6 x 5); no sun arc (a dotted arc over a peak echoes a known logo, D325), no lit-face or shade-face lift, no light streak; night with stars. Header snow a step quieter and 9 dp clear of the cable (`place_visual.py`, D328). Android: baked WebP per state |
| `head-snow@2x.png` / `head-clear@2x.png` | 720 x 520 px | Weather hero; Pistes, Lifts and the Resort tab (`--short`, part-2, part-7) | the Styleguide first-sun scene pushed right, blurred once (baked by the script's bake page); snow adds clouds and flakes. Dark (D332 #3): `head-clear` is not shown; the short hero's art box is a night gradient (CSS, visual-hero.md 3d) |
| `pistes-section.svg` / `-dark`, `pistes-section-novalley.svg` / `-dark` | 360 x 190 | the Pistes header (`--short --pf1`, D332 #3) | V1 "Berg und Tal" (`pistes_section(top, valley, theme)`, carried over unchanged from `_d327p`): the mountain cut open, the snow layer drawn from the two depths (160 cm, 45 cm example data), the dashed lift, two I-beams; `-novalley`: the valley not reported (the layer fades toward it, a dashed ring, no I-beam). Android: one Compose Canvas from the two values, not these files |
| photo (`assets/webcam-2.jpg`, not in this folder) | | ski area page hero `--photo` | **art needed: a real photo of each ski area** (D284, Falco); a light grade per state (day, golden, night) is optional and not in r6 |
| `windsock-spot.svg` / `-dark` | 40 (was 48); 32 in the Why | change card (40), the brief's Why wind row (32) | wind only; since D337 part 2 the blue and white windsock of the Why set (D335 #2, `why_art.py`) |
| `why-snow.svg` / `-dark`, `why-sun.svg` / `-dark` | 32 (drawn on a 40 grid) | the brief's Why (kit/why-rows.md) | the app's own snowflake; a sun with 12 equal rays (D335 #2, `why_art.py`); only the library blue and yellow |
| `brief-phone-light.svg` / `brief-phone.svg` | 80 x 72 (was 128 x 112) | brief card Light / Dark (80 wide); the brief-on states (64); the trip countdown on Home only on calm frames since D337 part 2 (offline, Snow news or the forecast not loading; elsewhere the player's character Ready, `ready-<animal>.svg`, kit/trip-countdown.md; 80 wide since D326, was the kit's 88 spot slot; OPEN_CALLS 25, 36) | since Fix 1 #8 (8 Nov): the brief peek's phone (phone_v3, D337 #2, D338, D339): a white moon on the night screen, the banner over the screen's top with the yellow bell bigger than the moon, no stars, no character; Light and Dark banners (was D330's gold moon and four stars beside a navy bell) |
| `glyph-sun-high.svg` | 56 (shown 48) | Follow the sun | the family sun on the mountain |
| (none yet) | 48 | Follow the sun when there is no sun tomorrow (`page-states` row 4) | keeps the kit's cloud-only weather icon `d_130` in the same 48 box (D268); a family glyph (the mountain under cloud) is OPEN_CALLS 14, art needed |
| `snow-dust-pellet.svg`, `snow-near-pellet.svg` | 240 x 300, 360 x 520 | page Light | lit pellets (white core to blue-200 edge) + pale crystals |
| `snow-dust-dark.svg`, `snow-near-dark.svg` | same | page Dark, the night brief card | blue-300 dust |
| `ground-lift.svg` / `ground-dark.svg` | 360 x 190 / 360 x 140 | page ending | Light: ridge + small lift + drifts + firs + dashed trail; Dark: drifts + firs. "Mist, light" (D331): ridge, lift and firs under a gentle top and side fade (SVG masks; Android: a WebP with alpha per theme or gradient-alpha fills), the snow and the trail solid |
| `placed/<id>.crystals.svg` | 360 x frame height | every page frame | per screen, `place_visual.py` |
| `placed/<id>.snowfall.svg` | the art box | heroes with `kv-snowfall` | per screen, `place_visual.py` |

## 2. Rules for new art (co-designer)
- Draw in the family: the mountain's left face lit (cream to sun-200), right face shade (blue-400 to blue-600), the sun left of the peak, sun-300; no outlines heavier than 2; no text in art; no new palette.
- Card spots are 48 dp inside the padding at the top right (change card) or 104 wide on the right of a text block (brief card); never under text, never a frame around the art (D177).
- Header art fades into the sheet before the first text; text never on sharp art; controls over art carry their own surface.
- Snow that moves only where snow is forecast (D322); anything that looks like a condition must be true (4 Nov).
- Add the new piece to `gen_visual_art.py` (one function, `write()` in `main()`), never as a hand-made file.

## 3. Commands
`python3 gen_visual_art.py` (all vectors + the two baked headers; `--no-bake` for vectors only) · `python3 place_visual.py <id>` (one screen's crystals and snowfall) · `python3 place_visual.py --all`.

## Changed 8 Nov 2026 (Fix 1 #8, QA C-M3): brief-phone
`brief-phone.svg` / `brief-phone-light.svg` (80 x 72) are now the brief peek's phone exactly (`gen_character_art.phone_v3`, D337 #2, D338, D339): the night screen with a small white moon, the notification banner a little out over the screen's top with the yellow bell (bigger than the moon), no stars, no moon beside the phone, no character. Used where the brief is shown calm: the countdown's calm states (offline, Snow news broken, the day sheet offline and broken). The D330 drawing (gold moon, four stars, navy bell) is retired.
## Changed 8 Nov 2026 (Fix 1 #11g, QA D-m4): head-clouds
`head-clouds@2x.png` (baked like `head-clear`, bake state `clouds`): the lists' short sky with soft light clouds and no sun, no mountain. The Resort tab uses it: a tab of all 61 areas states no weather and no hour (a midday sun at 19:40 was wrong). Pistes and Lifts keep `head-clear`.

## Changed 8 Nov 2026 (Fix 1 #4, QA A-B1, B-B2): Follow the sun in Dark (token change)
`--kv-calm-wash` has a Dark value (kit-visual section 1, the Dark frame block): sun-900 and ice-900 corners, each mixed 55 % into the card surface (#182a44), around the surface in the middle. The Light wash (sun-50 to ice-50) had stayed pale in Dark under light text (2.2:1). Measured on a scratch Dark render of the page: title 10.3:1, line 10.8:1, chevron 5.7:1. Android: a values-night gradient drawable.

## Changed 10 Nov 2026 (D358, D360): three pieces from the D357 boards into the app
Copied from the review folders into `assets/visual/` (unchanged files; their generators stay where they were drawn, so a redraw runs there and is copied again). Placeholder art in the family hand, art needed.
| File | Size | Used by | Notes |
| --- | --- | --- | --- |
| `story-lift-gate.svg` | 390 x 560 | onboarding story 3 (`story3_art` in visual.py), proposed DS addition | D358 #1: V1 "At the gate" with ONE cabin in the station (was two and a half). The valley station at eye level: the closed gate (striped boom, round no entry sign with a white rim) across the open hall, the bull wheel behind the gable glass, one cabin parked inside, two cabins hanging still on the line, wind tearing snow off the sunny summit; first-sun sky, the same shapes and palette as stories 1 and 2. Drawn for the frame, so the kit's 1.5 zoom (`kit-story-art--lift-closed`) is dropped with it; the library's `story-lift-closed.svg` stays untouched. Alt (QA G2-m1): "…a cabin waits inside, two cabins hang still on the line, and wind blows snow off the sunny summit." Generator: `gen_d358_art.py` `story3_art` (QA G2-m4, 11 Nov: moved out of `_d357/story3/make_story3.py`, byte-identical; the file's own comment still names its first generator) |
| `lifts-section.svg` / `-dark` (+ `-plain`, `-plain-dark`) | 360 x 190 | the Lifts top (`--short --pf1`, kit/visual-facts.md 1c) | D358 #3: V1 "Peak to peak", drawn from the two times (08:30, 16:00) by `gen_d358_art.py` `lifts_scene` (QA G2-m4: moved out of `_d357/lifts/gen_d357_lifts.py`, byte-identical; `-plain` = the same scene without its two leaders, the larger-text layout, QA G2-M1): two knolls with a station each at its hour on the 07 to 18 day, the dashed cable sagging between them, three resting cabins, a far massif, firs; the foot melts into the sheet. Android: one Compose Canvas from the two times, not these files |
| `why-cloud.svg` / `-dark` | 40 (shown at 65 %) | the reason row of an area card (kit/visual-arearow.md): "Until 10:00 · low cloud" | D357 #3: the element itself (a soft three-lobe cloud) with two thin mist lines under it, in the reason-picture hand of `why_art.py` (40 grid, Styleguide blues and white, round caps, no filter). Generator: `gen_d358_art.py` `cloud` (QA G2-m4: moved out of `_d357/home/d357-home-art.py`, byte-identical) |

## Changed 11 Nov 2026 (QA G2-m1, G2-M1, G2-m4)
- The three D358 pieces (`lifts-section`, `story-lift-gate`, `why-cloud`) are made by `gen_d358_art.py` next to `gen_visual_art.py` (which calls it), no longer by the review folder `_d357/` (kept as history). Regenerated: byte-identical (sha256 in `Sessions/2026-11-06_visual-rollout/parts/d360/NOTES.md`, "QA G2 fixes").
- New: `pistes-section-plain(-dark)`, `-novalley-plain(-dark)`, `-notop-plain(-dark)` (`gen_visual_art.py` `write_pistes`) and `lifts-section-plain(-dark)`: the two tops without their leaders, shown only in the larger-text layout (kit/visual-facts.md 1b).
- Story 3's alt text names the two cabins on the line (the art draws two).
