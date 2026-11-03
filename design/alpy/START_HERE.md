# Alpy design handoff

Delivery 2026-11-02 · design system 0.3.4 · from Erfan (UX/UI)

There is no Figma file. Everything you need to build the approved Alpy screens is in this folder, made for you and your Claude (Claude Code).

## Two steps

1. Unzip at the root of the Android repo. It creates `design/alpy/` (an older `design/alpy/` can be replaced as a whole).
2. Tell your Claude:

   > Read design/alpy/CLAUDE.md and set up Alpy.

That is all. Your Claude links the instructions into the project, reads the design system and proposes a build plan for you to approve. Your Claude collects design questions in `design/alpy/QUESTIONS.md`; send that file to Erfan when it has entries.

## What is inside

| Path | What |
| --- | --- |
| `OVERVIEW.html`, `overview.png` | The whole app (the IA) as a map: what is designed pixel-perfect in this delivery, and what is still planned |
| `PROGRESS.md` | The same as text: every screen of the app, its purpose and its status |
| `design-system/` | Alpy design system 0.3.4: tokens with Compose names, component specs, icons, illustrations, Android WebP set |
| `onboarding/`, `part-1/`, `part-2/`, `part-3/` | The approved screens, one folder per part of the app: HTML screens, 2x PNGs, flow and taps (`SCREENS.md`), the screen kit |
| `CLAUDE.md` | The instructions for your Claude |

## Status

- **Onboarding** (`onboarding/`, pixel-perfect): `story1`, `story2`, `story3`, `privacy`, `areas-a`, `mapfirst`, `skipped`
- **Row 1 · Map tab and ski area page** (`part-1/`, pixel-perfect): `map`, `area`, `page`
- **Row 2 · In-area tabs** (`part-2/`, pixel-perfect): `forecast`, `lifts`, `pistemap`, `sun3d`
- **Row 3 · Ski brief activation** (`part-3/`, pixel-perfect): `stay`, `optin`, `pageon`
- Designed so far: 17 of 33 screens of the app (about 52 %).

Planned screens (Home, the brief, Resort, Profile, Settings, seasonal states) are listed in `PROGRESS.md` and come in later deliveries. Do not build them from older wireframes. Product open points (score formula, score bands, data sources) are listed in each part's `SCREENS.md`.
