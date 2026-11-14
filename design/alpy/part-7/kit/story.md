# Story bar, story sheet, tap zones

Proposed DS addition · CSS `kit.css` (STORY) · gallery `kit.html`. Used on story1, story2, story3 (and privacy, over a paused story).
Why: onboarding opens with three stories on a timer (D46, D89, D91, D155). The library has a Progress indicator and a Bottom sheet, but not the story bar or a white full-width sheet with the art fading into the onboarding page (D81, D82, D86).

## Story bar (`.kit-story-bar`)
```html
<div class="kit-story-bar" role="progressbar" aria-label="Story 1 of 3" aria-valuenow="1" aria-valuemax="3">
  <span class="kit-story-bar__seg" style="--progress: 42%"><span class="kit-story-bar__fill"></span><span class="kit-story-bar__dot"></span></span>
  <span class="kit-story-bar__seg"></span><span class="kit-story-bar__seg"></span>
</div>
```
| Part | Size | Token |
| --- | --- | --- |
| Bar | top 32 (status bar + 8), sides 16, gap 6 | |
| Segment track | 4 high, corner full | `alpy-surface-float` + 1 dp `outline-variant` ring |
| Fill (done, active) | 4 high | `primary` (blue fill behind the dot, D89) |
| Dot | 12, 2 dp `surface-container-lowest` ring, Elevation/1 | `alpy-sun` |
States: segment empty, active (`--progress` 0 to 100 %), done (`--done`). Timer 3.5 s per story (D91); after story 3 it stops at 100 % and waits for Let's go (D89). Pauses while the finger is down; reduced motion: no animation, segments switch instantly.

## Tap zones (`.kit-story-tap`)
Left third `--prev` (previous story; on story 1 restarts it), right two thirds `--next` (next story, `data-to`). Full height behind the sheet. Buttons with labels "Previous story", "Next story"; focus ring inset. Not visible.

## Story sheet (`.alpy-bottom-sheet.kit-story-sheet`)
```html
<section class="alpy-bottom-sheet kit-story-sheet">
  <span class="kit-story-sheet__lead">3D Sun &amp; Shade Map</span>   (optional)
  <h1 class="kit-story-sheet__title">Know tonight where to ski tomorrow.</h1>
  <p class="kit-story-sheet__body">…</p>
  <div class="kit-story-sheet__actions"><button class="alpy-button alpy-button--filled alpy-button--m">Let's go</button></div>
</section>
```
| Part | Size | Token |
| --- | --- | --- |
| Sheet | full width, top corners 28, padding 32 24 48 (24 + gesture inset 24, D86) | `surface-container-lowest` (white, not the library's `surface-container-low`: no grey band, D80, D81), Elevation/3 |
| Art fade | 128 above the sheet, runs behind its corners | transparent → `background` (slate-50) at 70 % |
| Lead (optional) | Title/Small, highlighter 55 to 92 % | `alpy-title` on `tertiary-fixed-dim` (D69) |
| Title | Headline/Large 32/36, balanced wrap | `alpy-title` |
| Body | Body/Large, 12 below the title | `alpy-on-surface-secondary` (9.9:1) |
| Action | Button Filled M (56), full width, 32 below the body | library Button |
No handle, not draggable: it is the story's text layer, not a dismissable sheet. One Filled action (D21).

## Accessibility
Story text is real text; the art and the notification preview (story 3) are images with a description. Timer pauses for TalkBack (stories advance only by gesture or button when a screen reader is on).
Compose: `HorizontalPager` (user scroll off) + custom `StoryBar` (`Canvas` or `LinearProgressIndicator` per segment with a dot), sheet as a `Surface` aligned bottom with `WindowInsets.navigationBars` padding. iOS: `TabView(.page)` without dots, same bar.

## Story art (`.kit-story-art`, `.kit-story-spot`)
- `.kit-story-art`: full-width art from the top (story 2: `assets/story-sunshade.svg`, 360 × 517), the sheet's fade blends it into the page.
- Story 3: `assets/story-lift-closed.svg`, a full-width First Sun scene at the quality of story 2 (D165): light from the left, the mountain with lit and shaded faces, the gondola line with one stopped cabin, the valley station closed by the striped barrier and the round no entry sign (rust accents, no padlock, D22, D161). Same canvas (390 × 560) and palette as story 2; the notification preview sits on its sky. Cropped with `.kit-story-art--lift-closed` (scale 1.5 around the valley station) so the closed station, the stopped cabin, the barrier and the sign lead (D166). **Replaced 10 Nov 2026 (D358 #1, D360)** in the visual layer by `assets/visual/story-lift-gate.svg` (V1 "At the gate", one cabin in the station; kit/visual-art.md): the station at eye level is drawn for the frame, so the 1.5 zoom (`.kit-story-art--lift-closed`) is no longer used on story 3; alt "A gondola valley station at eye level: its doorway is closed by a striped barrier with a round no entry sign, a cabin waits inside, two cabins hang still on the line, and wind blows snow off the sunny summit." (QA G2-m1, 11 Nov: the art draws two cabins on the line, so the alt says two.) Art by `gen_d358_art.py` (`story3_art`). Proposed DS addition (the art).
- `.kit-story-spot`: a library spot centred, 304 wide, for later states that need a spot (no longer used on story 3).
- Story 1 uses the basemap with score markers instead of art (D155), and no example notification over the map (D327 #6, 7 Nov: the map already carries enough text; the 19:00 alert of D49 is gone, also behind the privacy sheet).
- Story 2's sun sits higher (D327 #8, 7 Nov): the disc and its glow at y 146 of the 390 × 560 art (was 196), above the peak (156), so it lights the whole scene; nothing else in the art moved. The rejected sun variants (`review/sun-a` to `sun-c`) and the cam fallback 3 of `gen_row1.py` reference the same file.
- Art labels: `.kit-art-badge` (see `privacy-sheet.md`).
- Last story: no next tap zone; the bar sits at 100 % and waits for Let's go (D89).
