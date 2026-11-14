# Map tile

Proposed DS addition (2 Nov 2026, row 4) · CSS `kit.css` (ROW 4) · screen `hometom` (end of the page, `review/hometom-full.html`, `renders/hometom-full@2x.png`) · parts `review/row4-kit.html`.
Why: both maps stay on Home but come last, as two small side-by-side tiles (D148). Each tile opens the Map tab in one of its two modes (D194, D168 layer pill): Day scores and Sun and shade (fix round 2 Nov, QA Q2: no longer the in-area 3D map). Same anatomy as the approved Live cam tile (`webcam.md`): picture on top, caption under it, white card, one target.

```html
<div class="kit-map-tiles">
  <button class="kit-map-tile" aria-label="All ski areas: day scores for tomorrow on the map. Opens the Map tab" data-mode="scores">
    <span class="kit-map-tile__media"><span class="kit-map-tile__scene"> basemap crop + score markers (static) </span></span>
    <span class="kit-map-tile__caption"><span class="kit-map-tile__title"><span class="alpy-icon kit-icon--day-score"></span>All ski areas</span><span class="kit-map-tile__line">Tomorrow on the map</span></span>
  </button>
  <button class="kit-map-tile" aria-label="Sun and shade: sunny slopes tomorrow, hour by hour. Opens the Map tab in Sun and shade mode" data-mode="sun">
    <span class="kit-map-tile__media"><img class="kit-map-tile__art" src="assets/area-hero.svg" alt=""></span>
    <span class="kit-map-tile__caption"><span class="kit-map-tile__title"><span class="alpy-icon alpy-icon--sun"></span>Sun and shade</span><span class="kit-map-tile__line">Sunny slopes tomorrow</span></span>
  </button>
</div>
```
| Part | Size | Token |
| --- | --- | --- |
| Row | 2 equal columns, gap 12 (158 wide each at 360) | |
| Tile | corner 16, no border, Elevation/1, overflow clipped; the whole tile is one target (min 48, here about 160 high) | `surface-container-lowest` |
| Media | 16:10, full bleed | `--kit-map-land` while loading |
| Day scores snapshot | the Map tab at half size: a 2x scene (`__scene`, 200 %, scale 0.5) with the basemap crop and the same markers (top pick dark with name, your areas with hearts); map labels hidden (unreadable at this size) | basemap and marker tokens |
| Sun and shade snapshot | the Map tab's Sun and shade look as the approved story 2 shows it: `assets/area-hero.svg` (the story art without the sun badge, D175), full width, moved up 26.8 % of its height (`__art`) so it shows the peak with its sunny and its shaded face. No 3D render, no OSM labels, no hut names | art |
| No-sun snapshot | `--spot` media: the no-sun spot (D183) at 88 % height, centred on the page colour | `background` |
| Caption | padding 8 12 12, gap 2 | |
| Title | mode icon 18 + Title/Small: the SAME two icons as the Map tab layer pill (day score bars, sun), so the tile says which mode opens | `alpy-title` |
| Line | Body/Small, ONE line (about 22 characters at 360 dp): what you get, specific (D174): "Tomorrow on the map", "Sunny slopes tomorrow" | `alpy-on-surface-secondary` |

## States
| State | Look |
| --- | --- |
| Enabled | as above |
| Hovered | 8 % state layer over the tile + Elevation/2 |
| Pressed | 10 % state layer |
| Focused | 3 dp focus ring, 2 dp outside |
| Disabled | `state-disabled-container`, media at 38 %: only when the mode cannot open at all (offline without a saved snapshot); the line says why ("Needs a connection") |
| Before 19:00 | the Day scores snapshot shows the 17:00 answer, the same as the top pick card above it (QA Q4) |
| Broken (no forecast) | the snapshot follows Home (QA Q1): the same markers in their no-score look (`kit-score-marker--none`: no number, no bar, D137), line "No forecast yet"; still opens the map. The Sun and shade tile keeps its art and also says "No forecast yet" (its sun hours come from the forecast too). Sun and shade is terrain and stays |
| Offline, saved snapshot | snapshots stay (saved with the 19:00 brief), both lines "Opens when online"; a tap shows the library Snackbar "Maps open when you're back online" (4 s), never a dead tap |
| No sun tomorrow | Sun and shade tile: the no-sun spot, line "No sun tomorrow"; still opens the Sun and shade mode (shade all day) |
| Loading | media in `--kit-map-land` (no spinner: the snapshot is small and cached) |
Data: the snapshots are static pictures, the Day scores one refreshed with the forecast (17:00, 19:00 brief), the Sun and shade one a fixed picture unless tomorrow has no sun; no Freshness line on the tile (no values to read; the map itself shows its age). Snapshot data never contradicts the screen it sits on (QA Q1). Taps: Day scores → `map` with `data-mode="scores"` (Map tab, Tomorrow, Day scores); Sun and shade → `map` with `data-mode="sun"` (Map tab, Tomorrow, Sun and shade mode, D194). The in-area 3D map (`sun3d`) is reached from the ski area page, not from Home.
Build note (Muhammad): the Day scores snapshot = a map SDK snapshot (`MapSnapshotter`) of the Map tab extent with the marker layer; the Sun and shade picture = the bundled art (static, not a snapshot); the no-sun spot when the sun forecast has no sun hour tomorrow. Both may be a cached bitmap; they are not live maps.
Compose: `Row(spacedBy(12.dp)) { Card(onClick, Modifier.weight(1f)) { Image(snapshot, Modifier.aspectRatio(1.6f), contentScale = Crop); Column(Modifier.padding(12.dp, 8.dp, 12.dp, 12.dp)) { Row { Icon; Text(title) }; Text(line) } } }`. iOS: two `Button`s in an `HStack` with the same card style.

## Changed 4 Nov 2026 (D251): no section head, title only
On Home the tiles stand without the "Maps" section head (the section keeps `aria-label="Maps"`), and the caption is the title only ("All ski areas", "Sun and shade"): the healthy second lines ("Tomorrow on the map", "Sunny slopes tomorrow") are gone. State lines stay, because they carry news: "No forecast yet", "No sun tomorrow", "Opens when online". The markers in the score snapshot follow `score-marker.md` (number only, the top pick keeps its bars).
