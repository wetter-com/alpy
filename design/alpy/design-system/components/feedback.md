# Feedback

Library 0.3.4 · Figma page Feedback · CSS section FEEDBACK · examples in `gallery.html`.

## Snackbar
Figma `Snackbar` (161:284) · Compose `SnackbarHost` + `Snackbar(shape = shapes.extraSmall, containerColor = inverseSurface, actionColor = inversePrimary)`

```html
<div class="alpy-snackbar" role="status"><span class="alpy-snackbar__message">Plan shared with your group</span><button class="alpy-snackbar__action">Undo</button></div>
```
Short confirmation above the navigation bar for 4 to 10 s. Min height 48 (`--two-lines` 68), max width 600, padding 4 8 4 16, gap 8, corner 4, `inverse-surface`, Elevation/4. Message Body/Medium `inverse-on-surface`; one action in `inverse-primary`, optional close icon button. Not for data states (use the Data state banner) or blocking errors (use a Dialog).

## Tooltip
Figma `Tooltip` (161:299) · Compose `TooltipBox` with `PlainTooltip` / `RichTooltip`

Plain `<span class="alpy-tooltip">`: max 200, min height 24, padding 4 8, corner 4, `inverse-surface`, Body/Small; a label for an icon-only control, never the only place for key info. Rich `.alpy-tooltip--rich`: max 320, padding 12 16 8, corner 12, `surface-container` + Elevation/2, title Title/Small, body Body/Medium `on-surface-variant`, one neutral Text button.

## Progress indicator
Figma `Progress indicator` (161:314) · Compose `LinearProgressIndicator`, `CircularProgressIndicator`

```html
<div class="alpy-progress" role="progressbar" aria-valuenow="60" style="--value: .6"></div>
<div class="alpy-progress-circular" role="progressbar" style="--value: .6"></div>
```
`secondary` on a `secondary-container` track (`alpy-progress--primary` only when it belongs to the main action). Linear: track 4, gap 4, end stop 4. Circular: 40, stroke 4, gap. Indeterminate variants (`--indeterminate`) animate in code. Wavy versions for waits over 5 s exist in Compose but are not drawn.

## Loading indicator
Figma `Loading indicator` (161:319) · Compose `LoadingIndicator`, `ContainedLoadingIndicator` (Expressive)

`<span class="alpy-loading"></span>`: 48 dp, a 38 dp morphing shape (`assets/shapes/loading-indicator.svg`) in `secondary`. `--contained` on top of content and for pull to refresh: `secondary-container` circle, shape in `on-secondary-container`. For waits under 5 s; use the Progress indicator when progress is known and the Skeleton when the layout is known. Motion stops with reduced motion.

## Skeleton
Figma `Skeleton` (161:332) · Compose `Box(background = surfaceContainerHigh, shape)` + a shimmer modifier

`<span class="alpy-skeleton"></span>` line 12 high (corner full), `--block` (corner 12), `--avatar` (40 circle), `.alpy-skeleton-card` (card pattern: padding 16, gap 12, Elevation/1). Shapes in `surface-container-high`; the shimmer sweeps about every 1.5 s and is off with reduced motion. Not an M3 component.

## Menu and Menu item
Figma `Menu` (162:546), `Menu item` (162:449) · Compose `DropdownMenu`, `DropdownMenuItem`; Vertical = `DropdownMenuGroup` (Expressive)

```html
<div class="alpy-menu" role="menu">
  <button class="alpy-menu-item" role="menuitem"><span class="alpy-icon alpy-icon--share"></span><span class="alpy-menu-item__label">Share plan</span></button>
  <hr class="alpy-menu__divider">
</div>
```
Menu: width 112 to 280, padding 8 0, corner 4, `surface-container-lowest`, Elevation/2. `--vertical`: groups (`.alpy-menu__group`) with corner 16, padding 4, 2 dp gaps; first and last items corner 12. Item: 48 high (gloves; M3 Vertical uses 44), padding 0 12, gap 12, leading icon 24 `on-surface-variant`, label Body/Large, trailing text Label/Large. Selected: `secondary-container` + check. Focus ring inset 3 dp. A disabled item stays and says why in the trailing text.

## Dialog
Figma `Dialog` (164:449) · Compose `AlertDialog`; full screen `Dialog(usePlatformDefaultWidth = false)` with a `Scaffold`

```html
<div class="alpy-dialog" role="dialog" aria-labelledby="t">
  <h2 class="alpy-dialog__headline" id="t">Turn on the evening brief?</h2><p class="alpy-dialog__body">…</p>
  <div class="alpy-dialog__actions"><button class="alpy-button alpy-button--text">Not now</button><button class="alpy-button">Turn on</button></div>
</div>
```
Basic: width 280 to 560 (312 on phones), padding 24, gap 16, corner 28, `surface-container-high`, Elevation/4 over `.alpy-scrim`. Headline Headline/Small, body Body/Medium `on-surface-variant`, actions at the end: Text buttons, plus one Filled button only when it is the main action. `--icon`: icon 24 `secondary`, centred headline. Full screen (`.alpy-dialog-fullscreen`): header 64 (close, Title/Large title, one Text action), content padding 8 16 16, gap 16.

## Bottom sheet
Figma `Bottom sheet` (164:651) · Compose `BottomSheetScaffold(sheetPeekHeight = 112.dp)`, `ModalBottomSheet`

```html
<section class="alpy-bottom-sheet"><div class="alpy-bottom-sheet__handle"></div>
  <header class="alpy-bottom-sheet__header"><h2 class="alpy-bottom-sheet__title">Mayrhofen · Penken</h2> Freshness line </header>
  <div class="alpy-bottom-sheet__content"> List items </div></section>
```
Top corners 28, `surface-container-low`, drag handle 32 x 4 `on-surface-variant` in a 48 dp area, header padding 0 16 8 with Title/Large title and the Freshness line. Standard (stays with the screen): Peek 112 (`--peek`), Half, Full; Elevation/3 upward. `--modal`: Half or Full over the scrim, Elevation/4. Live data in a sheet keeps its Freshness line.

## Data state banner
Figma `Data state banner` (165:581) · Compose custom `Row` with `semantics { liveRegion = Polite }`

```html
<div class="alpy-data-banner alpy-data-banner--broken" role="status"><span class="alpy-icon alpy-icon--cloud-off"></span><p class="alpy-data-banner__message">Sölden's lift data is not loading. Check the boards at the valley station.</p><button class="alpy-data-banner__action">Retry</button></div>
```
| Status | Container | Content | Icon |
| --- | --- | --- | --- |
| `--degraded` (late source) | `alpy-caution-container` | `alpy-on-caution-container` | warning |
| `--could-change` (uncertain forecast) | `alpy-caution-container` | `alpy-on-caution-container` | help |
| `--fallback` (TouriSpo or cached) | `surface-container` | `on-surface`, icon `on-surface-variant` | info |
| `--broken` (source not answering) | `error-container` | `on-error-container` | cloud_off |
| `--offline` (device) | `inverse-surface` | `inverse-on-surface` | wifi_off |

Healthy: no banner, the Freshness line alone. Min height 48, padding 4 8 4 16, gap 12, corner 12, message Body/Medium (what is wrong, what you see instead, what happens next; name the resort and time), optional neutral action. Sits above the affected section.

## Empty state
Figma `Empty state` (165:709) · Compose custom `Column`; iOS `ContentUnavailableView`

```html
<div class="alpy-empty-state"><img src="assets/illustrations/spot-no-results-light.svg" alt="" width="240" height="180">
  <div class="alpy-empty-state__text"><h3 class="alpy-empty-state__headline">No matches for Kitzbühl</h3><p class="alpy-empty-state__body">…</p></div>
  <button class="alpy-button alpy-button--outlined">Clear search</button></div>
```
Width 320, padding 24, gap 16, centred. Spot 240 x 180 (use the `-dark` file in Dark), headline Title/Large `alpy-title`, body Body/Medium `alpy-on-surface-secondary`, one Outlined action (Filled only when it is the main action). Types in the library: No results, Source offline, Lifts closed. Copy: answer first, then the reason; name the place and time.
