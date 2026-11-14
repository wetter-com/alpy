# Alpy design handoff

Delivery 2026-11-12 · design system 0.3.4 · from Erfan (UX/UI)

## Delivery 2 (12 Nov): what is new

- **Replace the whole `design/alpy/` folder** of delivery 1 (2 Nov) with this one. Keep only your `QUESTIONS.md`.
- **New parts:** `part-4` to `part-8` (Home the evening before and the brief, Home on the ski day, Home without the brief, Ski areas / Profile / Settings, off-season and missing day score). Every screen of the app is now designed (31 screens).
- **Changed parts:** `onboarding`, `part-1`, `part-2`, `part-3`. New in them: the official piste map viewer `pisteplan` (part-1), the avalanche danger card and its states page `d368-avalanche-states` (part-1), Weather's 16-day picker and the day 3+ view `forecast-day6` (part-2), the r6 visual layer (`kit-visual.css`) on every screen.
- **Removed from the app (do not build):** Last lift home (`lastlift`), Home days before the trip (`homebefore`), the day sheet (`daysheet`), No ski day tomorrow (`restday`). Home keeps a simple last lift card; the 12:30 push opens Lifts.
- **To update what you already built:** read `SCREENS_CHANGELOG.md` from "Since delivery 2026-11-02" down, then each changed part's `SCREENS.md` ("Changed since delivery 2026-11-02").
- **Design system:** the `design-system/` folder is unchanged (0.3.4). All new components since delivery 1 (the Ski areas card, the avalanche warning card, the day tiles, the piste map card, the area rows, the Profile pieces and more) are in each part's screen kit (`<part>/kit-visual.css`, `<part>/kit.css`, specs in `<part>/kit/*.md`); build each once as a shared component. They move into the design system (0.4.0) in a later delivery.
- **Preview pictures:** every screen (and its full-length frame) has a picture in `<part>/previews/<id>.webp` (long, scrolling frames in screen-height pieces with a small overlap: `<id>-1.webp`, `<id>-2.webp`, ...), so you and your Claude can see it without a browser. The HTML (`<part>/screens/<id>.html`), `SCREENS.md` and the specs are the reference; where a picture and the HTML differ, the HTML wins. The states pages ship as HTML only (`<part>/screens/*-states.html`). `overview.png` shows the whole app.
- **No Dark frames:** Dark comes only through the design system's Dark tokens (as in delivery 1). Dark cells inside a states page are reference for those states only.

There is no Figma file. Everything you need to build the approved Alpy screens is in this folder, made for you and your Claude (Claude Code).

## Two steps

1. Unzip at the root of the Android repo. It creates `design/alpy/` (an older `design/alpy/` can be replaced as a whole).
2. Tell your Claude:

   > Read design/alpy/CLAUDE.md and set up Alpy.

That is all. Your Claude links the instructions into the project, reads the design system and proposes a build plan for you to approve. Your Claude collects design questions in `design/alpy/QUESTIONS.md`; send that file to Erfan when it has entries.

## What is inside

| Path | What |
| --- | --- |
| `OVERVIEW.html`, `overview.png` | The whole app (the IA) as one picture plus a link to every screen's HTML |
| `PROGRESS.md` | The same as text: every screen of the app, its purpose and its status |
| `SCREENS_CHANGELOG.md` | What changed in screens you already received, per delivery, with what to change in code |
| `design-system/` | Alpy design system 0.3.4: tokens with Compose names, component specs, icons, illustrations, Android WebP set |
| `onboarding/`, `part-1/` to `part-8/` | The approved screens, one folder per part of the app: HTML screens and states pages, flow and taps (`SCREENS.md`), the screen kit (`kit.css`, `kit-visual.css`, `kit/*.md`, `assets/`) |
| `CLAUDE.md` | The instructions for your Claude |

## Status

- **Onboarding** (`onboarding/`, pixel-perfect): `story1`, `story2`, `story3`, `privacy`, `areas-a`, `mapfirst`, `skipped`
- **Row 1 · Map tab and ski area page** (`part-1/`, pixel-perfect): `map`, `area`, `page`, `pisteplan`
- **Row 2 · Inside a ski area** (`part-2/`, pixel-perfect): `forecast`, `lifts`, `pistemap`, `sun3d`
- **Row 3 · Turning the ski brief on** (`part-3/`, pixel-perfect): `stay`, `optin`, `pageon`
- **Row 4 · Home, the evening before** (`part-4/`, pixel-perfect): `hometom`, `brief`, `share`, `place`
- **Row 5 · Home on the ski day** (`part-5/`, pixel-perfect): `hometoday`, `live`
- **Row 6 · Home without the brief** (`part-6/`, pixel-perfect): `homeoff`
- **Row 7 · Ski areas, Profile, Settings** (`part-7/`, pixel-perfect): `resorts`, `profile`, `settings`
- **Row 8 · Off-season and missing day score** (`part-8/`, pixel-perfect): `offseason`, `offseason-home`, `noscore`
- All 31 screens of the app are designed pixel-perfect.

Every screen of the current IA is in this delivery; `PROGRESS.md` lists them row by row. Do not build anything from older wireframes or from delivery 1's removed screens. Product open points (score formula, score bands, avalanche source, data sources) are listed in each part's `SCREENS.md`.
