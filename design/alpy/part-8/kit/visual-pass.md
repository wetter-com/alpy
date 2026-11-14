# Visual pass: the perforated tear line (kv-pass, kv-tear, kv-tiles)

**Line rule, forward-looking (D360, scoped by D361, 10 Nov):** dashed tear = between two different elements; a part that describes the same element joins with a simple solid hairline (the Home area card, kit/visual-arearow.md). Applies to modules designed from 10 Nov on; existing passes stay (D361).

Proposed DS addition (6 Nov 2026, approved r6; D302, D318) · CSS `kit-visual.css` section 5 · written by `visual.py` (`change_pass`, `weather_card`, `forecast_hours`, `piste_groups`, `map_tiles`, `forecast_hero` stub).
Why: giant cards with everything in them do not work (D296): a card splits into parts torn by a dashed line with a half-circle notch cut out at each edge, like a day pass. The part below the tear is a separate, related part (the facts, what to do, the legend, the opener row, the next group).

## 1. Anatomy
```html
<article class="alpy-card kit-card--page … kv-pass">
  <div class="kit-card__body kv-pass__main">…the head part…</div>
  <div class="kit-card__body kv-pass__stub kv-tear">…the part under the tear…</div>
</article>
<!-- more than two parts (a grouped list): -->
<article class="alpy-card kit-card--page kit-card--list kv-pass">
  <div class="kv-pass__part">…</div><div class="kv-pass__part">…</div><div class="kv-pass__part">…</div>
</article>
```
| Part | Spec | Token |
| --- | --- | --- |
| Card (`kv-pass`) | transparent, no shadow, no border, no outline (D318): its edge is the card light `--kv-pass-light` (a CSS `filter`, so it follows the notches) | proposed |
| Main / stub / parts | white (surface-container-lowest); main corners large 16 top, stub large 16 bottom; first part 16 top, last part 16 bottom; parts touch (no gap: a gap shows a seam) | |
| Notches | a half circle, radius `--kv-notch` 9, cut out at both edges on the tear line (mask; the light follows) | proposed |
| Dashes (`kv-tear`, and every part after the first) | on the top edge of the lower part, centred on the notch line (top -1.5): dash `--kv-dash` 6, gap `--kv-dash-gap` 5, 3 high, radius 1, from notch + 8 to notch + 8 at each side; colour `--kv-perf` = outline (3.4:1), Dark frost-400 | proposed |
| Padding | main 16 above the tear, stub 16 below it (the kit's card padding elsewhere) | |
| Hero stub | `kv-hero__stub kv-tear`: the same tear under the hero sheet; the stub keeps the hero's curved foot 28 | |

## 2. kv-tiles: Home's map tiles (one whole card each, D324)
`kit-map-tiles kv-tiles`: each tile is ONE whole rounded card: the picture, then the opener row (48 high: icon, title, trailing chevron, `kit-row-chevron`). **No tear and no notches** (D324, 6 Nov: the tiles are too small to carry the pattern; back to the plain edge of the approved tile). The edge comes from the card light on the tile group, like every card on the r6 page. The Sun and shade tile shows the first-sun scene (`first-sun-scene-light.svg`, Dark `-dark`), object-position 30 % 38 % (D287, D309).

### 2b. Part-5 passes (`lastlift_pass`, `countdown_pass` in visual.py)
| Card | Above the tear | Below the tear |
| --- | --- | --- |
| Last lift home (Home on the mountain, a link card: the whole card is one target) | head (gondola, "Last lift home", chevron) and the deadline with the lift timer S | the way down ("Catch **Hochzillertal II**, then **Hochzillertal I**"; under 30 min the red disc + "**Head down now:** ..." in ink) and a caution Freshness when stale, saved or from the directory |
| Countdown (`lastlift`) | context "Hochzillertal to Kaltenbach", the deadline with the lift timer L | the one answer ("Catch Hochzillertal II by 16:00"; under 30 min, a lift down closed, usual hours: the kit's answer block) and its Freshness |
The tear replaces the kit's hairline (`kit-lastlift__route`, `kit-countdown__text` lose border and padding in the stub). After the last ride ("Lifts closed for today": no ring, one answer line) the card is one part: no tear.
**Link card states on a pass:** the hover and pressed layer (`--_state`) is drawn on the parts, not as the card's `::after` (which would show only in the notches); the focus ring stays on the card (3 dp, 2 offset, the card's corners).
**Map tiles with a state line** ("No forecast today", "Opens when online"): the opener row grows to 56 (`--kv-opener-row`), the notches follow; title over the line, the chevron centred at the right.

### 2c. Part-4 passes (`brief_hero`, `share_card`, `kit_review4` in visual.py)
| Pass | Above the tear | Below the tear |
| --- | --- | --- |
| The brief's hero (`kv-hero--brief`, `kv-why-stub`) | the band art and the answer (context, name, pill, the bars, the could-change line) | "Why" with its three rows (tinted discs) and the Outlined "Open Hintertux"; flex column, gap 12 (the opener's 8 on top: 20 under the rows, as on Home) |
| The share picture (`kit-share-card kv-pass kv-share`, proposed DS addition) | Home's band at the top of the picture (the art box 64 high since QA F-B1, faded out 4 dp above the brand line; the dawn light under it, corners 16), the brand line on the light only (Light 5.2:1, Dark 6.5:1 at its worst pixel, measured 9 Nov), "Top pick", the name at Headline/Medium, the pill, the strip with its plain caption, the legend (now beside the caption) and the lift bracket (the picture variant: read without the app) | "Also great: Hochzillertal, Kitzbühel" |
The share picture loses the Splash card (yellow and blue blobs, D286, D292v) and the plan-ready spot (as on Home's answer); no outline on the white sheet (the kit's hairline goes, D318): its edge is the card light. Same content and accessible name. The picture is 62 dp taller, so the share sheet rises by that much (the actions keep their place at the foot). Not interactive (`pointer-events: none`). Dark: the night band (`content:` swap; a shared PNG is rendered Light).
**Map tile states** (row4-kit): the focus ring is drawn inside the tile on its state layer (the card light, a filter on the pair, would clip a ring outside the tile); a disabled tile keeps the library disabled container; when one tile of the pair has a state line, both opener rows are 56 (the grid makes the tiles equal). Healthy tiles show the title only in the gallery too (kit/map-tile.md, D251).

### 2d. Part-6 passes (`_trip_parts`, `home_brief`, `kit_review6` in visual.py)
| Pass | Above the tear | Below the tear |
| --- | --- | --- |
| Home's hero before the trip (`kv-hero--trip`, `kv-trip-stub`, proposed DS addition) | the band art and the countdown (number, words, date, the brief's picture) | the first brief ("Your first brief arrives **Friday at 19:00**", the bell 20 in title ink) and the one link "Edit ski days" (Text S edge, → settings); flex column, gap 8 (the kit's 12 − 4), 16 under the link (the Text button's 40 carries the rest); the tear replaces the kit's hairline above the brief line |
Not torn (single-purpose cards, section 3): the rest card (the link acts on its line, kit gap 8), the snow news card, the week timeline, the countdown sentence card of the day before (no brief line), the Get card.

## 3. When to use a tear (and when not)
- Use: a card whose second part is a different kind of thing (the facts under a summary, the actions under a change, the legend under a chart, the opener under a picture, groups of a long list).
- Do not: inside a map sheet (D314: no tear in the sheet), on a single-purpose card, on a small card such as Home's map tiles (D324), between a card and its title, twice in a row with nothing between, or on a card with an outline (official cards keep their outline and no tear).

## 4. States
Pressed / focus: the whole card keeps the kit's state layer when the card is a link (the Weather card); parts are not separate targets unless they hold their own control. Dark: same shapes, dashes frost-400, light = soft shadow.
A card whose lower part is missing in a state is one part, never a pass with an empty stub: the page's Weather card when the forecast is not loading (head + broken line only, part-1 `page-states`). A visible Freshness of a pass goes where the kit puts it: at the card's foot = the last line of the stub (late, stale).

## 5. Accessibility
Dashes and notches are decoration (the parts are already separate content). Boundary of the card: the light (white on #f3f8ff is 1.07:1, so the light carries the edge; the content keeps its own contrast). Dashes 3.4:1 on white (Light), 4.6:1 (Dark).

## 6. Android (Compose)
One `Shape` (`GenericShape`) per part: a rounded rect minus two arcs at the tear (`Path.op(…, PathOperation.Difference)`); the light drawn behind with the same outline (baked shadow or `drawBehind`). Dashes: `drawLine` with `PathEffect.dashPathEffect(floatArrayOf(6f, 5f))`, round-ish caps. iOS: `Path` with two arcs subtracted, `StrokeStyle(dash: [6, 5])`.

### The sun tile in Dark (D340 #5, 8 Nov 2026)
Home's "Sun and shade" tile in Dark shows `assets/visual/sun-scene-dark.svg`: the library's night scene (`first-sun-scene-dark`) with the sun in its sun colours (the Light scene's disc, #fff6ce to #f1c842, a sun-300 glow) and without the six stars, so it never reads as a moon (the card is about sun and shade). A visual-layer copy until the library illustration is updated at the finish step.

### Share picture art height (N2 fix, 8 Nov 2026)
The band art at the top of the share picture is 72 dp (was 96): the colour key on its own line (Fix 1 #2) had made the share sheet 24 dp taller, so its top cut the page title behind the scrim. The sheet's top is back at 80 dp, 10 dp under the top bar's title.
