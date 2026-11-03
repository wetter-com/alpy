# Navigation and structure

Library 0.3.4 · Figma page Navigation · CSS section NAVIGATION AND STRUCTURE · examples in `gallery.html`.

## Freshness line
Figma `Freshness line` (30:30) · Compose custom `Row { Icon; Text(style = AlpyTheme.typography.freshness) }`

```html
<span class="alpy-freshness alpy-freshness--live"><span class="alpy-icon alpy-icon--live"></span>Live · lifts checked 4 min ago</span>
```
| Status | Icon | Colour |
| --- | --- | --- |
| `--live` | live in `alpy-success` | text `alpy-on-surface-secondary` |
| `--updated` (default) | update | `alpy-on-surface-secondary` |
| `--degraded` | warning | `alpy-caution` |
| `--fallback` | info | `on-surface-variant` |
| `--broken` | do_not_disturb_on in `error` | text `alpy-error-text` (7:1) |

Icon 16, gap 6, Brand/Freshness (13/18). Always the age and the source. Under titles, in the top app bar subtitle and on data cards; never inside the evening brief (the brief does not show data age).

## Navigation bar and Navigation item
Figma `Navigation bar` (30:322), `Navigation item` (30:209) · Compose `ShortNavigationBar` + `ShortNavigationBarItem`

```html
<nav class="alpy-nav-bar">
  <a class="alpy-nav-item is-selected" aria-current="page"><span class="alpy-nav-item__indicator"><span class="alpy-icon alpy-icon--home-filled"></span></span>Home</a>
  <a class="alpy-nav-item"><span class="alpy-nav-item__indicator"><span class="alpy-icon alpy-icon--map"></span></span>Map</a>
</nav>
```
Bar: 64 high, 3 to 5 equal items, solid `surface-container-lowest`, Elevation/3 (upward), never translucent; the gesture inset sits below it. Item: padding 4 0, gap 4, indicator 56 x 32 (corner full), icon 24, label Label/Medium (always visible). Selected: `secondary-container` indicator, filled icon `on-secondary-container`, label `on-surface`. Unselected: line icon and label `on-surface-variant`. Badge in the indicator (dot at 34,4; number at 30,0).
The library sample destinations (Brief, Map, Resorts, Profile) are placeholders. Current IA: Home · Map · Resort · Profile (`home`, `map`, `resorts`, `profile` icons; filled when selected).

## Top app bar
Figma `Top app bar` (30:433) · Compose `TopAppBar`, `CenterAlignedTopAppBar`, `MediumFlexibleTopAppBar`, `LargeFlexibleTopAppBar`, `AppBarWithSearch`

```html
<header class="alpy-top-app-bar">
  <div class="alpy-top-app-bar__row"><button class="alpy-icon-button" aria-label="Back">…</button>
    <div class="alpy-top-app-bar__titles"><h1 class="alpy-top-app-bar__title">Hochzillertal</h1> Freshness line </div>
    <button class="alpy-icon-button" aria-label="More options">…</button></div>
</header>
```
| Type | Height | Title |
| --- | --- | --- |
| Small (default) | 64 | Title/Large `alpy-title`, subtitle = Freshness line |
| `--center` | 64 | centred |
| `--medium` | 112 (136 with subtitle) | Headline/Medium in `.alpy-top-app-bar__headline` (padding 0 16 12) |
| `--large` | 120 (152 with subtitle) | Display/Small |
| `--on-photo` | 64 | none; On photo icon buttons |
| `--search` | 64 | a Search bar, padding 16 |

Row padding 0 4, gap 8. Transparent at rest; `.is-scrolled`: `surface-container-lowest` + 1 dp `outline-variant` line, flexible bars collapse to Small. Back first; at most 2 trailing icon buttons, the rest in More options. Optional eyebrow (`.alpy-top-app-bar__eyebrow`).

## Tabs and Tab row
Figma `Tab` (28:100), `Tab row` (28:133) · Compose `SecondaryTabRow`, `PrimaryTabRow` + `Tab`

```html
<div class="alpy-tab-row" role="tablist">
  <button class="alpy-tab is-selected" role="tab" aria-selected="true"><span class="alpy-tab__content">Lifts</span></button>
  <button class="alpy-tab" role="tab" aria-selected="false"><span class="alpy-tab__content">Pistes</span></button>
</div>
```
Tabs switch the whole page content (Lifts, Pistes, Huts on a resort); the Button group switches days or times inside a section. Secondary (default): label only, 48 high, padding 0 16, unselected Label/Medium `on-surface-variant`, selected Title/Small `primary` with a 2 dp `primary` line across the tab. `--primary`: icon 24 and label (Title/Small), 64 high, 3 dp indicator under the content. Row: `surface-container-lowest`, 1 dp `outline-variant` divider; 2 to 4 tabs, otherwise scrollable.

## Screen header
Figma `Screen header` (231:1002) · Compose custom `ScreenHeader`

```html
<header class="alpy-screen-header"><div class="alpy-screen-header__eyebrow-row"><span class="alpy-screen-header__eyebrow">What lands at 19:00</span></div>
  <h1 class="alpy-screen-header__title">Hochzillertal</h1><p class="alpy-screen-header__subtitle">First lift 08:30 at the Kristallbahn</p></header>
```
Header block of every content screen: eyebrow (Brand/Eyebrow `alpy-eyebrow`) with an optional Info chip (gap 8), title Headline/Large `alpy-title`, one subtitle line Body/Large `alpy-on-surface-secondary` (key data may be bold `on-surface`), optional Freshness line. Gap 6, inset 4 inside the 16 dp page margin, under the back button, on the top fade of the screen background illustration.
