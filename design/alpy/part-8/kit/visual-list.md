# Visual lists: verdict groups and the row anatomy (kv-group, kv-cond, kv-when)

Proposed DS addition (6 Nov 2026, approved r6; D310, D316, D321) · CSS `kit-visual.css` section 11 · written by `visual.py` (`piste_groups`, `piste_rows`).
Why: long lists must not be boring (D310), and the right side of a row was heavy (grade pill plus a time line) while the left held only the name (D321).

## 1. Grouped list
```html
<article class="alpy-card kit-card--page kit-card--list kv-pass">
  <div class="kv-pass__part" role="group" aria-label="Great tomorrow, 5 pistes">
    <div class="kv-group__head"><h3 class="kv-group__title">Great tomorrow</h3><span class="kv-group__count">5 pistes</span></div>
    …rows…
  </div>
  …Good tomorrow, Poor tomorrow…
</article>
```
| Part | Spec | Token |
| --- | --- | --- |
| Card | a pass (visual-pass.md): one part per group, the tear between groups | |
| Group head | min 48, padding 16 16 8, baseline row, gap 8; on the card's white (D341, 8 Nov: the soft ice-50 band was removed, "too much noise"; the tear line between the groups stays); first head keeps the card's top corners | proposed |
| Title | Title/Medium, title ink, the verdict word + the day ("Great tomorrow") | |
| Count | Label/Medium, secondary, tabular ("5 pistes") | |
| Order | great, good, poor; inside a group the source order (best first); empty groups are left out; official "Closed today" stays its own outlined card below (never a group of the forecast) | |
No art in the group heads (D316).

## 1b. The Resort tab's ranked list (part-7, `resort_groups`)
"All 61 ski areas" sorted **Best tomorrow** is a forecast ranking (skills rule 14), so its list card becomes the same pass: one part per verdict (Great, Good, Poor tomorrow; an area without a forecast last, "No forecast yet"), the group head with the count in ski areas ("7 ski areas"), the tear between the groups. The rows are the approved B2a rows unchanged (kit/resort-list.md, D273: photo 40, name, pill, the labelled values strip, the heart toggle); the section head ("All 61 ski areas" · "Tomorrow") and the sort chips stay above the pass.
| Case | List |
| --- | --- |
| Best tomorrow (default), forecast late, an area stale or from the directory, offline | grouped (the pills are tomorrow's verdict, the order is the verdict's) |
| Another sort (Most new snow, Deepest snow, Most lifts open, Nearest) | one card, the kit's (the order is not the verdict's; groups would contradict it) |
| Search results ("2 ski areas"), forecast not loading (no pills, Best tomorrow disabled) | one card |
| An area without a forecast (D137) | its own last part "No forecast yet" (the row keeps "No forecast yet" in the pill's place) |

Counts: Great = the great rows (all in the frames, ranks 1 to 7); Good 33 and Poor 21 are example data (61 = 7 · 33 · 21; the frames show ranks 1 to 10, resorts-full also 59 to 61). The full-length review marker "ranks 11 to 58 left out" is split at the boundary ("11 to 40" closes Good, "41 to 58" opens Poor; the tear is the lower edge of a marker that ends a group). OPEN_CALLS 28.
"Your favourites" (2 to 3 rows, D267) stays one ordinary page card (Elevation 1), as "Today in your areas" on Home.

## 1c. The onboarding favourite-area rows (onboarding, `area_list`; `kv-area-list`, kit-visual section 11)
"What's your favourite ski area?" (`areas-a`, D170, D171): the two full-width Popular rows (and the search results that replace them, same shape) are one card group on the snow page. The group gets the card light (`--kv-pass-light`, as the map tiles, D324); each row's own Elevation/1 goes; the selected row keeps its 2 dp `secondary` ring (kit/area-card.md). Rows, glyph, heart, sizes, gap 8, states (pressed, focus, disabled) unchanged; no pass, no tear (a pick list is not a ranking).
```html
<ul class="kit-area-list kv-area-list" aria-label="Popular ski areas">…kit-area-card rows…</ul>
```
Proposed DS addition. Android: the group as one `Column` with the light drawn behind it (visual-page.md, card light); the rows keep their `Surface`, no tonal elevation.

## 2. Row anatomy (the "Today in your areas" row, D321)
```html
<div class="alpy-list-item alpy-list-item--two alpy-list-item--interactive kit-row--drill kit-name-row" role="link" …>
  <span class="kit-piste-mark kit-piste-mark--intermediate" role="img" aria-label="Red, intermediate"></span>
  <div class="alpy-list-item__text"><span class="alpy-list-item__headline">Kristallabfahrt</span>
    <span class="alpy-list-item__supporting kv-when">Sunny 09 to 12</span></div>
  <span class="kit-piste-cond kv-cond"><span class="kit-day-score kit-day-score--row kit-day-score--great">…Great 9.2…</span></span>
  <span class="alpy-icon alpy-icon--chevron-right kit-row-chevron" aria-hidden="true"></span>
</div>
```
| Part | Spec |
| --- | --- |
| Leading | the difficulty mark (piste colour only for difficulty) |
| Text | bold name (kit-name-row) + the supporting line under it (Body/Medium, secondary, tabular): the sun window or "Shade all day" |
| Trailing | the grade pill alone, vertically centred (`kv-cond`), then the chevron |
| Height | two-line list item, 72 dp, ≥ 48 target |
Every name and line on one left edge, every pill's right edge on one line (measured r6: 300 dp). Rows without a score ("Closed today") already follow this: name + "No day score" left, "Closed" right.

## 3. States and Dark
Pressed / focus: the kit list states. Score missing: the row keeps its line, the pill gives way to the kit's missing state (score-missing.md). Dark: tokens (no band since D341).
Part-2: the groups need day scores. Pistes without piste scores and with the forecast broken keep the kit's "Pistes A to Z" card (one part, names and marks, the chip or the broken line in the head); stale and directory lists are grouped as healthy ones (the scores are Alpy's, another source). **Official status lists** (Lifts by sector, Closed today, the directory's "All lifts, A to Z") stay the kit's outlined cards in their own order (D186), no verdict groups (OPEN_CALLS 7): name + line left, status alone right, then the chevron.

## 4. Accessibility
Group head is a heading (h3) inside a `role="group"` with its count; each row keeps its full accessible name (name, difficulty, verdict, score, sun).

## 5. Android (Compose)
`LazyColumn` with `stickyHeader`-free group items: a `Surface` per group (the pass shape), the head as a plain `Row` on the card's surface (no band, D341); rows as M3 `ListItem(headlineContent, supportingContent, leadingContent, trailingContent)`.

## Changed 8 Nov 2026 (D337 mix, part 3): Choosing over the onboarding list (1c)
On areas-a the player's character with binoculars peeks behind the Popular list's top edge, beside the "Popular" label on the right (`visual-peek.md` 4c, 14b); the label and the list move 23 dp lower so the drawing keeps 12 dp under the search bar; the rows, their states and the pinned action unchanged.

## Changed 8 Nov 2026 (Fix 1 #11f, QA B-m3)
A sun window reads "Sunny 09 to 12", "Sunny until 12", "Sunny from 11" (screen readers "sunny ..."), on the Pistes rows and on the 3D map (strip label, hut tags): "Sun 09" under a name read as "Sunday 09". One wording with Weather's "Sunny until 12, snow from 13". `visual.py sunny_words` (frames) and build.py (kit.html). German stays "Sonne 09 bis 14" (no weekday clash).

## Headings and names (D352 to D354, 9 Nov 2026; kit-visual section 18)
| Part | Spec |
| --- | --- |
| Section heading (the outer title above a card or list: "Official warnings", "Today in your areas", "Your favourites", "Conditions tomorrow", "Before you go") | Title/Small 14/700 in the title navy (`--alpy-title`); no icon, no rule (the one exception: "Your favourites" keeps its 20 dp heart, the favourite mark itself, QA F-m6); 4 dp over its card (the kit's gap 8 less the head's -4); 32 dp between sections (the page gap 16 + a 16 margin); min height 20; Dark: blue-200 (`--alpy-prim-blue-200`, 11:1 on the night page; the title blue-100 equals the names' ink there) [token change, Dark, QA F-m2] |
| List labels over a list ("Popular", "Near Hochzillertal": `kit-section-label`) | the same look as a section heading: Title/Small navy (one look per job; QA F-M4) |
| Help line under a heading ("In the order you ride them") | 0 top margin (was -8, made for the old 24 dp head): about 6 dp of air under the heading (QA F-M3) |
| List item names (Home's areas, the brief's lists, the Resort tab, Pistes, Lifts, This week, Snow news names, the onboarding and village area cards, the season's opening list, webcam names) | ink (`on-surface`), size unchanged (Title/Medium 16/700): navy on lists of items read as more headings (D353, D354) |
| Navy stays for | section headings, group heads inside a list ("Great tomorrow"), the answer's name, top bars |
| Peeks beside a heading | the warning peek's large-text guard compares against 14 (`visual.py WARN_GUARD`); the Profile's streak friends make their room with the 20 dp head and the 4 dp gap (`kv-headroom`) |
Rejected on the way: quiet grey labels, ruled headings with a leading icon, the heading inside the card (D352, D353); big 22 dp headings (B) and colour only (C) (D354).

