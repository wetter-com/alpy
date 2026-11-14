# Alpy screens, part `part-4` (Home the evening before, the ski brief, share and place): instructions for Claude

This folder holds approved screens of the Alpy Android app (then iOS). There is no Figma file to read. Package date 2026-11-12, design system 0.3.4. The design system is a separate package in `../design-system/` (next to this folder); other parts sit in sibling folders (`../onboarding/`, `../part-1/` ...).

## Read first, before any UI work on this part

1. `../design-system/README.md`: how the system maps to Compose (MaterialTheme roles, `AlpyTheme` for Alpy-only roles, typography, dimens, shapes, elevation, icons, the WebP raster set).
2. `../design-system/CHANGELOG.md`: check the design system version against 0.3.4; apply every entry newer than the version the app is on.
3. `SCREENS.md`: the screens of this part in flow order, taps, data states, open points.
4. The spec of each component you build: `../design-system/components/*.md`, or `kit/*.md` for kit parts.

## Sources and priority

| Question | Source |
| --- | --- |
| Colours, type, spacing, radius, elevation | `../design-system/tokens.json` (W3C format, Compose names). Never hard-code a value that a token covers |
| A component's sizes, states, colours per part | `../design-system/components/*.md`; `../design-system/gallery.html` shows every variant |
| What a screen looks like, its copy and layout | `screens/<id>.html` (read the markup and the CSS it links; open it in Chrome to see it). A picture of each screen is in `previews/<id>.webp`; the HTML, `SCREENS.md` and the specs are the reference (the HTML wins where they differ) |
| Which component an element is | The `data-c` attribute on that element in the screen HTML |
| Where a tap leads | The `data-to` attribute, and `SCREENS.md` (targets may live in another part) |
| A part with a `kit-` class | `kit/<part>.md` and `kit.css`. It is a proposed design system addition: build it once as a reusable composable, tokens only. If several part folders hold the kit, the one with the newest package date wins |
| Icons, weather and warning icons, illustrations | `../design-system/assets/` (use `assets/android/drawable-*` WebP for weather, warning icons and illustrations: vector drawables drop their SVG filters); screen-only art in `assets/` here |

Only the part folders hold final designs. Do not take visuals from any IA canvas, wireframe or older mockup, even if one is in the repo.

## Rules that must survive implementation

- Light theme first; Dark values are a draft and come only from the design system's Dark tokens (no Dark screen frames ship). Onboarding is light only.
- One Filled (blue, pill) main action per screen. Selection uses `secondary`, not `primary`. No tonal action buttons.
- Status (open, closed, live, broken) never by colour alone: icon plus word. Status words in red use `errorText`.
- Every live value keeps its age and source in the data model and the accessible name; the Freshness line shows on screen only when the data is not fresh (stale, fallback, broken), never inside the evening brief (D256).
- Official resort data (lifts, pistes, warnings) stays visually apart from Alpy's own forecast and day score.
- Every data surface needs these states: healthy, degraded, fallback (cached or TouriSpo), broken, and "could change" for uncertain forecasts. A missing day score shows no number and no bar. The kit specs list each part's states.
- Touch targets 48 dp, 56 dp for actions used on the mountain. Text contrast 4.5:1, key data 7:1.
- Font Figtree 400 to 800; Data styles use tabular figures.
- Copy in the screens is final English copy unless SCREENS.md says otherwise. German uses "du".
- Example content in the design system gallery (places, card text) is placeholder. Stand-in photos in `assets/` are placeholders for live feeds.

## When something is missing or unclear

Do not invent a design. Note the question for Erfan (UX/UI) with the part, screen id and element, and use the closest library component meanwhile, marked as a placeholder.
