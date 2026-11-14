# Share sheet and share picture

Proposed DS addition (2 Nov 2026, row 4) · CSS `kit.css` (ROW 4) · screen `share` (over `brief`) · states `review/row4-states.html` (link copied) · parts `review/row4-kit.html`.
Why: the brief is shared with the group, also with friends without the app (8 Oct). Android already has a share menu with every app (the system Sharesheet), so Alpy does not rebuild an app list (Claude's call, to confirm). Our sheet shows WHAT gets shared and hands off cleanly.

## Sheet (`.alpy-bottom-sheet.alpy-bottom-sheet--modal.kit-form-sheet`, `brief-sheet.md`)
```html
<section class="alpy-bottom-sheet alpy-bottom-sheet--modal kit-form-sheet" role="dialog" aria-modal="true" aria-labelledby="t">
  <div class="alpy-bottom-sheet__handle"></div>
  <header class="kit-form-sheet__header"><h2 class="kit-form-sheet__title" id="t">Share with your group</h2><p class="kit-form-sheet__body">A picture anyone can open, app or not.</p></header>
  <figure class="kit-share-preview"> share picture </figure>
  <div class="kit-form-sheet__actions">
    <button class="alpy-button alpy-button--filled alpy-button--m"><span class="alpy-icon alpy-icon--share"></span>Share picture</button>
    <button class="alpy-button alpy-button--text"><span class="alpy-icon alpy-icon--content-copy"></span>Copy link</button>
  </div>
</section>
```
| Part | Size | Token |
| --- | --- | --- |
| Sheet | the form sheet of row 3: white, handle (dismissable: drag, scrim, Back → brief), padding 0 24 48 | `surface-container-lowest` |
| Header | Headline/Small + one line Body/Large | `alpy-title`, `alpy-on-surface-secondary` |
| Preview | the share picture at its real layout size (content width 312), 24 under the header | |
| Actions | 24 under the picture, gap 4: Filled M "Share picture" (the one main action) + Text "Copy link" (library default S, 48 target) | library Button |
"Share picture" renders the picture (PNG, 1080 px wide from this layout, 3.46x) and opens the Android Sharesheet (`Intent.ACTION_SEND`, `image/png`, `EXTRA_TEXT` = one line with the link). "Copy link" copies the brief's web link; the library Snackbar "Link copied" (4 s, above the actions, `kit-snackbar--over-actions`). Android 13+ shows its own clipboard confirmation as well; keep ours only below 13 (build note).

## Share picture (`.alpy-card.alpy-card--splash.kit-share-card`)
The library Splash card (brand moment) drawn as a picture: WHERE only.
| Part | Size | Token |
| --- | --- | --- |
| Card | Splash card, corner 16, padding 16, gap 12; on the white sheet a hairline outline instead of the shadow (D219) | `surface-container-lowest`, ice and sun splashes, `outline-variant` |
| Brand line | app glyph 20 (the notification app icon placeholder) + "Alpy · ski brief for Saturday", Label/Small Prominent | `on-surface-variant` |
| Head | the top pick card head (`top-pick-card.md`): "Top pick" (the day is in the brand line: a picture is read later), "Hintertux", pill, spot 64 (`kit-pick__spot--s`) | |
| Hour strip | the large strip WITH the lift bracket (it puts the Poor bars from 16 in context); picture variant: the legend takes its own line under the best chip (278 dp inside, chip and legend need 294), see `hour-bars.md` | `hour-bars.md` |
| Also | one line Body/Small: "Also great: Hochzillertal, Kitzbühel" (names only) | `alpy-on-surface-secondary` |
Not interactive (`role="img"`); its label says exactly what the picture shows, nothing more (QA Q21): "Alpy ski brief for Saturday. Top pick: Hintertux, 9.0, great ski day. Best skiing 08 to 13, lifts 08:30 to 16:30, poor from 16. Also great: Hochzillertal and Kitzbühel."

## States
| State | Look |
| --- | --- |
| Healthy | as drawn |
| Link copied | Snackbar "Link copied" over the sheet, sheet stays open |
| Offline | both actions work: Android queues the message; the link is copied as text |
| Picture fails to render | Share picture falls back to text only (the same words as the picture), no error dialog |
| Could change | the picture carries no "could change" (a shared picture cannot update); the sheet adds nothing |
Not built: "Save as PDF" (IA): the picture already reaches friends without the app, and the Sharesheet offers save and print (to confirm). "Copy link" needs a web view of the brief (call for Rajat).
iOS: `UIActivityViewController` with the same picture and link; the sheet stays the same.
