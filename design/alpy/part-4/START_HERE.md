# Alpy screens: Home the evening before, the ski brief, share and place

Part `part-4` · package date 2026-11-12 · needs design system 0.3.4 · from Erfan (UX/UI)

The Alpy designs are not in Figma. Each part of the app comes as its own folder of HTML screens, built only from the Alpy design system. The design system is its own folder, `design-system/`, next to the part folders (the full delivery carries it; a later update of a single part may come without it).

## Where it goes in your project

```
design/alpy/
  design-system/   the design system package (README.md, tokens.json, components/, assets/ ...)
  onboarding/      part package
  part-1/          part package
  part-2/ ...      one folder per later part
```

Unzip this package into `design/alpy/`; it creates `design/alpy/part-4/`. The screens link to `../design-system/`, so they open correctly only with the design system next to them. A newer package of the same part replaces its folder.

## What is inside

| Path | What | Use it for |
| --- | --- | --- |
| `CLAUDE.md` | Instructions for your Claude (Claude Code) | Let Claude read it before UI work on this part |
| `SCREENS.md` | The screens of this part in flow order: what each does, where each tap leads, open points | Building the flow |
| `screens/*.html` | The approved screens, one file per screen, 360 x 800 dp, plus their full-length frames and the states pages (`*-states.html`) | Layout, copy, states. Open in Chrome; compare your build with them. A picture of each screen: `previews/<id>.webp`. |
| `kit.css`, `kit/*.md`, `kit.html` | The screen kit: parts the screens need that are not in the design system yet (marked "proposed DS addition") | Build them like library components; they move into the design system later |
| `assets/` | Art used only by the screens (illustrations, stand-in photos) | Reference; stand-in photos are placeholders |

## How to read a screen

- Every element carries `data-c="..."`, which names its component: `data-c="alpy-button filled m"` = Button, Filled, size M in `design-system/components/`; `data-c="kit-day-score pill great"` = the kit part in `kit/day-score.md`.
- `data-to="<id>"` on a tappable element = the screen it opens (it may be in another part).
- The HTML is a reference, not code to ship. Build in Compose from `design-system/tokens.json` and the specs.

## The kit across parts

The kit only grows: each part package carries the whole kit as of its date, so the newest part's `kit/` is the complete one. Build each kit part once, as a shared composable. At the end of the build the kit moves into the design system (0.4.0) and drops out of the part packages.

## Status

- Approved screens in this part: hometom, brief, share, place
- Everything is Draft for the product side: the score formula and score bands are still open (Falco).

Questions on design: Erfan.
