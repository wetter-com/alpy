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

## State: opened from Settings (row 7 fix round, 4 Nov, QA Q6) · `.kit-privacy-sheet--settings`
The approved onboarding sheet above is unchanged. From Settings → Privacy choices the same choice opens as a normal, dismissable sheet, because the user is not in a flow that needs an answer:
```html
<div class="kit-scrim alpy-scrim"></div>
<section class="alpy-bottom-sheet alpy-bottom-sheet--modal kit-form-sheet kit-privacy-sheet--settings" role="dialog" aria-modal="true" aria-labelledby="pvs-title">
  <div class="alpy-bottom-sheet__handle" aria-label="Drag down to close"></div>
  <h2 class="kit-story-sheet__title kit-story-sheet__title--s" id="pvs-title">Your privacy choices</h2>
  <p class="kit-story-sheet__body">Alpy works fully without tracking. … <a class="kit-inline-link" href="…">Privacy policy</a></p>
  <p class="kit-could-change kit-could-change--pending kit-privacy-sheet__now"><span class="alpy-icon alpy-icon--check-circle"></span>Right now, measuring app use is allowed.</p>
  <div class="kit-story-sheet__actions kit-story-sheet__actions--split"><button class="alpy-button alpy-button--filled alpy-button--m">Deny</button><button class="alpy-button alpy-button--filled alpy-button--m">Accept</button></div>
</section>
```
| Part | Change from the onboarding sheet |
| --- | --- |
| Sheet | the form sheet base (`kit-form-sheet`: white, padding 0 24 48, Elevation/4) WITH the library handle (48 target); the page behind is Settings (inert), scrim as above |
| Title, body, link, actions | the same: D155 copy verbatim (title, body with "You can change this anytime in Profile.", Privacy policy link), Deny and Accept equal Filled M, gap 12, 32 above |
| Current choice `kit-privacy-sheet__now` | one quiet line 16 under the body (`kit-could-change--pending` look, `check_circle` 20, Body/Medium): "Right now, measuring app use is allowed." / "… is not allowed." |
Behaviour: dismissable: drag down, the scrim and Back close it and nothing changes. Deny or Accept stores the choice and closes back to Settings; the Privacy choices row line updates ("Measuring app use: allowed / not allowed"). The story timer and `areas` do not apply here. Connector (final QA M7): on the canvas the Settings row "Privacy choices" points at the `privacy` frame (the onboarding sheet), because this from-Settings state exists only as a state cell; read that connector as THIS dismissable sheet, never as the onboarding one (not dismissable, opens `areas`). Open call (final QA E11): the body keeps "You can change this anytime in Profile." verbatim (D155) although the user is already in Settings; keep it, or drop the sentence in this state only (Erfan's call; kept as built). CSS `kit.css` (ROW 7 block). Drawn: `review/row7-states.html?row=3` (last cell, renders/row7-states-3@2x.png), `review/row7-kit.html?part=2` (allowed and not allowed, renders/row7-kit-2@2x.png). Row 7 finish (5 Nov): unchanged; the Settings behind it now shows five switches (kit/settings-list.md).
Compose: `ModalBottomSheet(onDismissRequest = close, dragHandle = { BottomSheetDefaults.DragHandle() })` with the same content. iOS: `.sheet` with `.presentationDragIndicator(.visible)`, dismissable.
