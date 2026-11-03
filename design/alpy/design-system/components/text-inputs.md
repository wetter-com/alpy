# Text inputs

Library 0.3.4 · Figma page Text inputs · CSS section TEXT INPUTS · examples in `gallery.html`.

## Text field
Figma `Text field` (153:528) · Compose `TextField`, `OutlinedTextField`

```html
<div class="alpy-text-field">
  <label class="alpy-text-field__field">
    <span class="alpy-text-field__content">
      <span class="alpy-text-field__label">Where are you staying?</span>
      <span class="alpy-text-field__row"><input class="alpy-text-field__input" placeholder="Village or hotel"></span>
    </span>
    <span class="alpy-icon alpy-icon--error alpy-text-field__error-icon"></span>
  </label>
  <div class="alpy-text-field__supporting"><span>Supporting text</span></div>
</div>
```

| Part | Filled (default) | `--outlined` |
| --- | --- | --- |
| Field | 56 high, min width 280, `surface-container`, top corners 4 | `surface-container-lowest`, 1 dp `outline`, corner 4 |
| Indicator | 1 dp `on-surface-variant` bottom line | the outline |
| Focused | 2 dp `alpy-focus-indicator`, label and caret in focus colour | 2 dp focus outline, label in a notch on the outline |
| Error | `error` line, label, icon and supporting text | same |
| Disabled | `state-disabled-container` field, `state-disabled-content` text | white field, `state-disabled-container` outline |

Label Body/Large, floats to Body/Small when focused or filled (works live through `:focus-within` and `:placeholder-shown`; `.is-filled` / `.is-focused` for mockups). Input Body/Large `on-surface`; placeholder, prefix and suffix (`.alpy-text-field__affix`) `on-surface-variant`. Field padding 12, content padding 4, gap 12, icons 24. Supporting text and counter Body/Small, padding 4 16 0. Error text says how to fix it. Filled uses `surface-container` (M3 `surfaceContainerHighest` leaves the label at 3.9:1).
Compose: `TextFieldDefaults.colors(focusedContainerColor = surfaceContainer, unfocusedContainerColor = surfaceContainer, focusedIndicatorColor = focusIndicator, focusedLabelColor = focusIndicator, cursorColor = focusIndicator)`.

## Dropdown field
Figma `Dropdown field` (153:680) · Compose `ExposedDropdownMenuBox` with a read-only `TextField`

Same as Text field with `alpy-text-field--dropdown is-filled`, a read-only input and a trailing `arrow-drop-down` icon (`arrow-drop-up` and focus line when `.is-expanded`). Opens a Menu. Use for more than 5 options; for 2 to 5 visible options use Radio buttons.

## Search bar
Figma `Search bar` (30:350) · Compose `SearchBar` with `SearchBarDefaults.InputField`

```html
<div class="alpy-search-bar" role="search"><span class="alpy-icon alpy-icon--search"></span><input class="alpy-search-bar__input" placeholder="Search resorts or towns"></div>
```
56 high, corner full, `surface-container-lowest` with Elevation/2, padding 16 (end 4 with a trailing icon button or `.alpy-search-bar__avatar` 30), gap 12. Search icon `on-surface`, placeholder a real example in `on-surface-variant` (6.3:1). Tap opens the Search view. In a static mockup use `<span class="alpy-search-bar__placeholder">` instead of the input.

## Search view
Figma `Search view` (155:448) · Compose `ExpandedFullScreenSearchBar` / `ExpandedDockedSearchBar`

```html
<div class="alpy-search-view">
  <div class="alpy-search-view__header"><button class="alpy-icon-button" aria-label="Back">…</button><input class="alpy-search-view__input" value="Hoch"><button class="alpy-icon-button" aria-label="Clear">…</button></div>
  <div class="alpy-search-view__results"> List items </div>
</div>
```
Full screen on phones: header 72, padding 4, 1 dp `outline` divider, results padding 8 0 with List items (history for recent, location_on for suggestions). `--docked` on wide screens: header 56, corner 28, Elevation/2. Caret `alpy-focus-indicator`.
