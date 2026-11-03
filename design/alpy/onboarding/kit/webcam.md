# Live cam tile and row

Proposed DS addition, approved with row 1 on 29 Oct (D184; moves into the Styleguide and the Figma library with the rest of the kit at the end of the build) (28 Oct 2026, reworked 29 Oct after D172 and the QA fix round; 1 Nov after D217: "Live cams", Live badge on every tile, no time under the tiles) · CSS `kit.css` (Webcam tile and row) · gallery `kit.html` · screen `page`.
Why: webcams are important on the ski area level (22 Oct part 4). D172: real photos, a Live badge, tiles that look tappable. D217: the section is "Live cams"; each tile carries the Live badge so people want to open it; no time under the tile (a time reads as a recorded video, the feed is live); the caption is the useful part, where the cam is. The library Card media is 160 high and full width: too big for a row of cams.

```html
<section class="kit-page-section">
  <div class="kit-section-head"><h2 class="kit-section-head__title">Live cams</h2></div>
  <div class="kit-webcams">
    <button class="kit-webcam" aria-label="Live cam Kristallhütte. Opens the live picture" data-to="webcam">
      <span class="kit-webcam__image"><img src="../assets/webcam-1.jpg" alt="…" class="kit-webcam-crop--hut"><span class="kit-live-badge"><span class="alpy-icon alpy-icon--play-arrow"></span>Live</span></span>
      <span class="kit-webcam__caption"><span class="kit-webcam__name">Kristallhütte</span></span>
    </button> …
  </div>
</section>
```
| Part | Size | Token |
| --- | --- | --- |
| Section head | "Live cams" only (Title/Medium). No "See all": the tiles are the targets and the peek says "more"; no notes without a source (D172) | `alpy-title` |
| Row | horizontal, gap 8, bleeds to the frame edge (−16 / +16), scrolls; two tiles plus a 40 dp peek of the third (M3 multi-browse carousel); 12 below the Weather card, 24 to the next section (proximity: the cams belong to Weather) | |
| Tile | a white card, one target (`data-to="webcam"`, the full-screen live viewer, a frame to come): width (360 − 32 − 8 − 40) / 2 = 140, corner large 16, Elevation/1 (Elevation/2 on hover) | `surface-container-lowest` |
| Image | full tile width, 16:10 (140 × 87.5), flush top, clipped by the tile corners | `surface-container-high` while loading |
| Live badge (`.kit-live-badge`) | every running feed: on the image, 8 from top and start: pill 24 high, padding 0 8 0 4, `play_arrow` 16 + "Live" Label/Small Prominent; says "this is live, it plays"; not a target of its own. The badge is the freshness of a live feed (age "now"), so no time line under the tile | `inverse-surface` / `inverse-on-surface` (14:1 on any photo) |
| Caption | padding 8 12 12: the cam's place, Title/Small, one line (hut, station or village with what it is: "Kristallhütte", "Wedelhütte", "Kaltenbach valley"). No "Resort cam" (every cam is the resort's, it adds nothing), no altitude until the resort feed provides it | `alpy-title` |
Text never sits on the image except the badges, which carry their own surface.

## States
| State | Change |
| --- | --- |
| Live (the page) | card, Elevation/1, Live badge, place caption only |
| Hovered / pressed | state layer 8 % / 10 % over the whole tile (hover adds Elevation/2) |
| Focused | 3 dp focus ring 2 dp outside the tile |
| Stale (feed stuck, or stopped for the night) | no Live badge; a second caption line, Freshness `--degraded` "Image from 11:20": a still that is not live must say its age |
| Unavailable (`--unavailable`) | tonal `surface-container-low`, no shadow, no badge: image slot `surface-container` with `image` icon 24 + "No image since 11:20" Label/Small; Freshness `--broken` "Camera offline"; not tappable |
| Loading (`--loading`) | image slot as skeleton `surface-container-high`, caption shown, no badge |
Retired (D217): the "last image" evening state with a play glyph and "Today 16:45 / Resort cam" under the tile (`.kit-play-badge` stays in kit.css only for old review files).
Tap opens the full-screen viewer (live picture, time-lapse of the day): library Dialog full screen, frame `webcam` to come (not drawn in row 1).

## Images
The generator (`gen_row1.py`, `cam_src`) uses `assets/webcam-<n>.jpg` when the file exists and falls back to a crop of library art (marked "Placeholder" in the frame note) when it does not. Crops per photo: `CAM_CROP` → kit classes `.kit-webcam-crop--hut / --view / --valley` (object-position; Wedelhütte zooms with `object-view-box` so peaks and slope lead, not the fence posts). Production: the feed's focal point.
**Placeholder photos: Wikimedia Commons, CC BY / BY-SA** (said in the page frame note and the kit.html cell). Current photos are stand-ins for the resort's live webcam feed (Wikimedia Commons):
- `webcam-1.jpg`: "Kristallhütte - panoramio.jpg" by DARIUSzpre, CC BY 3.0
- `webcam-2.jpg`: "ALPENBLICK Wedel Hütte - panoramio.jpg" by DARIUSzpre, CC BY 3.0
- `webcam-3.jpg`: "Kaltenbach, Talstation.jpg" by Herzi Pinki, CC BY-SA 3.0
The page (19:22) shows the live state with daylight stand-ins; a real feed at that hour shows the evening picture (call for Erfan: if a resort switches its cams off at night, that cam falls into the Stale state).

Compose: `HorizontalMultiBrowseCarousel(preferredItemWidth = 140.dp) { Card(onClick) { Box { AsyncImage(aspectRatio 16/10); LiveBadge() }; Caption() } }`. iOS: `ScrollView(.horizontal)` + `LazyHStack`, `.scrollTargetBehavior(.viewAligned)`.
