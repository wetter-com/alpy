# Privacy sheet (modal story sheet) and art badge

Proposed DS addition · CSS `kit.css` (MODAL SHEET ON ONBOARDING, STORY ART) · gallery `kit.html` · used on `privacy`, `story2`.

## Privacy sheet (`.alpy-bottom-sheet--modal.kit-story-sheet.kit-story-sheet--modal`)
Why: D36, D155: the privacy choice is a required bottom sheet on Let's go from any story, not a dialog, with Erfan's copy and two equal Filled buttons.
```html
<div class="kit-scrim alpy-scrim"></div>
<section class="alpy-bottom-sheet alpy-bottom-sheet--modal kit-story-sheet kit-story-sheet--modal" role="dialog" aria-modal="true" aria-labelledby="pv-title">
  <h2 class="kit-story-sheet__title kit-story-sheet__title--s" id="pv-title">Your privacy choices</h2>
  <p class="kit-story-sheet__body">Alpy works fully without tracking. … <a class="kit-inline-link" href="…">Privacy policy</a></p>
  <div class="kit-story-sheet__actions kit-story-sheet__actions--split"><button class="alpy-button alpy-button--filled alpy-button--m">Deny</button><button class="alpy-button alpy-button--filled alpy-button--m">Accept</button></div>
</section>
```
| Part | Size | Token |
| --- | --- | --- |
| Scrim | full frame, over the status bar | `scrim` |
| Sheet | as the story sheet (white, corners 28, padding 32 24 48), Elevation/4, no fade | `surface-container-lowest` |
| Title | Headline/Small | `alpy-title` |
| Body | Body/Large, 12 below | `alpy-on-surface-secondary` |
| Link | inline, bold, underlined | `primary` (links may be blue, D20) |
| Actions | two Filled M, equal width, gap 12, 32 below | library Button |
Behaviour: not dismissable (no handle, the scrim and Back do nothing; Back leaves the app as on any first screen). The story timer pauses; the story's own text layer hides while the sheet is up. Both buttons store the choice and open `areas`. Wording: legal check open.
Compose: `ModalBottomSheet(sheetState = rememberModalBottomSheetState(confirmValueChange = { false }), dragHandle = null, properties = ModalBottomSheetProperties(shouldDismissOnBackPress = false))`. iOS: `.sheet` with `.interactiveDismissDisabled()`.

## Art badge (`.kit-art-badge`)
Label on illustration art (D62, D69): 32 high, padding 0 12 0 6, gap 6, corner medium 12, `alpy-surface-float` with a 1 dp `alpy-outline-float` edge and Elevation/1; Label/Small Prominent `alpy-title`; leading flat sun 20 (`assets/badge-sun.svg`: the art's disc and rays, no glass shadow, crisp at 16 to 20 dp, D166) or a system icon 20 `on-surface-variant` (`shade`). Positioned on the art (`--x`, `--y`). Not interactive, not focusable; the art's alt text carries the meaning.
