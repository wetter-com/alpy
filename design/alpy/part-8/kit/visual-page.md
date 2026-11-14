# Visual page: the snow page, the crystals, the ending (kv-page, kv-crystals, kv-ending)

Proposed DS addition (6 Nov 2026, the approved r6 visual layer, D319 to D323) · CSS `kit-visual.css` sections 1, 2 · written by `visual.py` (`page_layers`) · art `gen_visual_art.py`, placement `place_visual.py` · proof frames: every frame of the rollout step 1 except `map`.
**D337 (8 Nov, PLAN default 1, OPEN_CALLS):** the crystals are OFF everywhere: `kv-crystals` is `display: none` (kit-visual section 2) and the page tiles are drawn without their crystals (`PAGE_CRYSTALS = False` in gen_visual_art.py; the pellets are unchanged). The layer, its placed files and place_visual.py stay, so they can return. The middle of pages now gets the D1 + D2 mix instead (kit/visual-peek.md, kit/visual-cap.md).
Why: one white page at every hour read dull (D283). The page is a near-white snow page with soft blue light under the card groups, lit snow pellets and a few real crystals, and it ends on settled snow with a small lift (D322). Atmosphere only: it never carries data and never sits under text.

## 1. Anatomy (first and last children of the frame / scroll)
```html
<div class="kit-frame kit-page-app" data-screen="…">
  <div class="kv-page" aria-hidden="true"></div>                                  <!-- first: the page tone, pellets, near snow -->
  <div class="kv-crystals" aria-hidden="true" style="background-image:url(../assets/visual/placed/<id>.crystals.svg)"></div>
  …status bar, top bar…
  <main class="kit-scroll">
    …content…
    <div class="kv-ending" aria-hidden="true"></div>                               <!-- last child of the scroll -->
  </main>
</div>
```
| Part | Light | Dark | Size, token |
| --- | --- | --- | --- |
| Page tone (`kv-page`) | `--md-sys-color-background` #f3f8ff (**token change**, was slate-50 #f1f5f8) | the night sky #0f1d33 (**token change**, was night-900) to `--kv-page-snow` #142844 at `--kv-drift-end` 1600 | absolute, inset 0, z 0 |
| Far flakes (was the pellets) | `snow-dust-pellet.svg` tile 240 x 300 at 30, 380: since D341, D342 nine far Alpy snowflakes (2.8 to 3.8 dp, plain, #9fc2ea at .3 to .5; kit/visual-snowflake.md) in place of the lit pellets (round dots read as drops) | `snow-dust-dark.svg` (blue-300 at .14 to .22) | vector tile, static |
| Near snow (`::before`) | `snow-near-pellet.svg` tile 360 x 520 at -20, 300 (since D341, D342: eight far and three nearer Alpy snowflakes, 4.4 to 5.4 dp branched, #9fc2ea at .38 to .62); masked: none above 300, full 380 to 900, 70 % at `--kv-near-until` 1800 | `snow-near-dark.svg` | vector tile, static |
| Crystals (`kv-crystals`) | **off since D337** (was: 2 to 5 per frame (height / 330), 5 to 9 dp, ink #7fb0e6 (raw: nearest token blue-300 #8dbbeb) at .38 to .55) | none (display none) | one SVG per screen, placed |
| Card light (`--kv-pass-light`) | drop-shadow 0 1 2 slate-900 8 % + 0 10 22 blue-400 26 %: the blue light pool under every card group (white on #f3f8ff is 1.07:1, the edge is the light) | drop-shadow 0 4 12 slate-900 9 % | proposed token |
| Ending (`kv-ending`) | `ground-lift.svg` 360 x 190: settled snow, firs, the dashed trail, a soft ridge with a small lift (valley station, dashed cable, two pylons, one cabin, top station); no sun; "Mist, light" (D331): the ridge, lift and firs fade in from the top and the sides, the snow and trail stay solid. None on Last lift home (D326 #4, D330) | `ground-dark.svg` 360 x 140: drifts and firs | margin 8 top, bleeds 16 left and right, -32 bottom |
| Full review frames | `.kit-frame--full .kit-scroll` bottom padding = nav bar + 24 + 32, so the ending ends above the bar | same | kit refinement |

## 2. Placement rules (place_visual.py, measured from the rendered frame)
- Crystal centre at least radius + 24 dp from any text; radius + 8 dp from any card, sheet, control, picture or the ending; 6 dp from the frame edge; 110 dp from another crystal and 48 dp apart vertically. Sizes in turn 9, 7, 5, 8, 6; roomiest spots first (seeded by the screen id, deterministic).
- Short frames get 0 to 2 (little open page), full pages 3. If a spot is not free, there is no crystal: never move content to make room.
- Run `python3 place_visual.py <id>` after every layout change of the screen; the SVG lives in `assets/visual/placed/<id>.crystals.svg`.

## 3. States
| State | Page |
| --- | --- |
| Light | snow page as above |
| Dark | night page, no crystals, the night ending |
| Map tab, 3D map | no page layers (the basemap is untouched, no colour on it); part-8: `offseason`, `noscore` and the Map cells of `row8-*` too; onboarding: the first map visit `mapfirst`, `skipped` (recipe `MAP`; the explainer open, the controls row hidden, D292) |
| Snow Rush Profile (part-7) | the snow page around the game: page tone, pellets, near layer, crystals, the bar transparent at rest, the ending; the game cards keep their own look exactly (the layer's Splash rule leaves `kit-game-hero` out with `:where()`, so its mood glows stay, D266, D267, D271, D272; OPEN_CALLS 29) |
| Onboarding stories (`story1` to `story3`, and `privacy` over story 1) | keep their own look: the art, the white story sheet, the story bar, Let's go, the privacy sheet with its two equal Filled buttons (D36). They load the layer for its tokens only (recipe `STORY` = link): the art fade above the sheet ends in the r6 page tone #f3f8ff (was slate-50); **D332 #2 (7 Nov): the status veil is a dark top scrim** (112 dp, the night blue `--kv-night-a` at 72 % to 0, kit-visual section 12) behind the status bar and the story bar on every story and on privacy, so the white tracks and the blue progress read on any art; the status bar turns light (`--alpy-on-image`) over it; story 1's score map (and privacy behind its scrim) takes the r6 markers (no-lift hours red, the Good bars' hairline edge, the night-blue top pick). No page layers, no crystals, no snowfall, no ending |
| Onboarding favourite area (`areas-a`, D170, D171) | the snow page (call 2): `kv-page` and placed `kv-crystals` under Home's band art (D327 #7, 7 Nov: `kit-hero--ski-area kv-band-art`, the band file itself, 186 high, fading into the page tone; was the story-2 crop); no snowfall (no place or time forecast, D322); **no ending** (the band already shows the mountain with its lift; 70 dp between the last row and the action bar; OPEN_CALLS 32); the title, its line and "Popular" carry the section heads' page-tone veil (kit-visual section 12, Light only); the rows as one card group with the card light (visual-list.md 1c); the search bar the library's (white, Elevation/2, as on the Resort tab); the action bar's own page-colour fade unchanged |
| Settings (part-7, a pushed page without a nav bar) | the snow page, no header art, the bar transparent at rest; full-length frames end with the ending at the gesture inset (`.kit-frame--full .kit-scroll.kit-scroll--page`: padding 24 + 32; the tabs' rule takes `:where(:not(.kit-scroll--page))`, same specificity) |
| Reduced motion | nothing moves here anyway (all static) |

Kit galleries (review only, `review/row5-kit.html`): `body.kv-review` carries the page tone and the layer's tokens (no app frame there), so the cards show their r6 surfaces; the closure is shown as a piece of Home's hero sheet (`kv-kit-sheet`, kit-visual section 13). **Last lift home (`lastlift`, every state) has no ending** (D326 #4, 7 Nov; recipe part `no_ending` in visual.py): the closed-for-today and broken states carry their own illustration, and under 30 minutes the ridge floated above the action instead of ending the page; one look for the screen. Its action sits above the nav bar and the scroll ends at the action's top edge (kit/last-lift.md).

## 4. Accessibility
Measured on #f3f8ff (r6 proposal): title blue-700 9.8:1, slate-900 14.8:1, slate-700 9.3:1, slate-600 5.9:1, outline slate-400 3.2:1. Crystal ink 2.1:1 on the page: decoration, never under or near text (24 dp keep-out). Section labels on the page keep 4.5:1 at the darkest point of a light pool.

## 5. Android (Compose)
`Box(Modifier.fillMaxSize().background(page))` with the pellet and near tiles as `ImageBitmap` shaders (`ShaderBrush(ImageShader(tile, TileMode.Repeated))`), the near layer under a vertical alpha gradient (`drawWithContent` + `BlendMode.DstIn`). Crystals: one vector drawable per screen (or drawn from the placed list). The card light: two `Modifier.shadow`-like layers do not follow notches; draw the light with `drawBehind` on the shape outline (blur baked into a nine-patch, or `RenderEffect.createBlurEffect` on API 31+ on a static layer, never on scroll). Ending: vector drawable at the end of the `LazyColumn`.
iOS: the same layers as `Image(resizable(resizingMode: .tile))`, the light as a shadow on the shape.

**D346 #5 (8 Nov):** a screen whose main content is the library empty state as the page (`alpy-empty-state kit-empty-state--page`: offline, broken, no results) ends without `kv-ending` (one illustration per screen; kit-visual section 2).
