# Screens: Onboarding

Part `onboarding`, package date 2026-11-12. Frame 360 x 800 dp, Android, light. Open `screens/<id>.html` in Chrome: the HTML is the reference (a preview picture of each screen is in `previews/<id>.webp` (to look at; the HTML wins where they differ); Dark comes through the design system, no Dark frames). Taps into other parts name the target id; those screens come in their part package.

## Onboarding row (approved)

Flow: story1 → story2 → story3 (auto-advance, 3.5 s per story, or tap) · "Let's go" on any story → privacy → areas-a → mapfirst (or Skip → skipped).

| Id | Screen | What it does | Taps (data-to) | Notes |
| --- | --- | --- | --- | --- |
| `story1` | Story 1: score map | Sells the core: the best ski area for tomorrow, every evening | story2, Let's go → privacy | No notification over the map since D327 #6; a dark top scrim behind the story bar and the status bar (D332 #2, QA fix 8 Nov) |
| `story2` | Story 2: sun and shade | Sells the 3D sun and shade map | story3, Let's go → privacy | The sun sits higher in the art (D327 #8); the same top scrim |
| `story3` | Story 3: lift closures | Sells closure alerts | Let's go → privacy | Closure alerts are not confirmed for launch (open with product) |
| `privacy` | Privacy choices | Required bottom sheet, not dismissable. Deny and Accept are equal Filled buttons. Accept = Firebase Analytics on | Deny or Accept → areas-a (corrected 8 Nov; `areas` was rejected, D171) | Wording still needs a legal check |
| `areas-a` | Favourite ski area | "What's your favourite ski area?" Search plus popular areas, multi-select | Show on the map → mapfirst, Skip → skipped | Home's header art on top (D327 #7); the player's character with binoculars over Popular (D337). `areas-b.html` and `areas.html` were rejected and are not in this package |
| `mapfirst` | Map, first visit | Score map for tomorrow with the map controls at the top (Today / Tomorrow, score / sun), the chosen area as top pick in the sheet ("Best conditions 08 to 13"), one-time explainer tooltip. The Profile nav icon is Nussi in the neutral new-user pose (no game played yet, D380 (1)) | area, page, sun3d, Home, Map, Ski areas, Profile | area and page are in part-1, sun3d in part-2, the tabs in parts 4 and 7 |
| `skipped` | Map, first visit, no favourite | Same map (controls at the top, neutral nav avatar), the sheet shows the best area overall; the sheet heart adds it to your favourites | same as mapfirst (the "Add favourites" button to areas was removed 6 Nov, D312) | |

## Open points (product, not design)

- Score formula and the bands (7+ Great, 4 to 6.9 Good, under 4 Poor) are placeholders (Falco).
- Hour bars cover 07 to 18; hours outside lift hours keep their colour (to confirm).
- Privacy wording: legal check.
- Android back inside a ski area and the in-area bar: to agree with Erfan when those screens arrive.

## Changed since delivery 2026-11-02

- Every screen: the r6 visual layer (approved; `kit-visual.css` after `kit.css`, specs `kit/visual-*.md`); where a generator comment names an older look, the drawn frame, its `data-c` notes and those specs win.
- `story1`, `privacy`, `mapfirst`, `skipped`: named markers with hour bars, the dark card for the sheet's area, one 28 dp heart on the sheet; `skipped` lost its "Add favourites" button.
- `mapfirst`, `skipped`: map controls back at the top (D368 (1)), "Best conditions" (D368 (3)), nav label "Ski areas" (D375), the neutral nav avatar for new users (D380 (1)).
- What to change in code: `SCREENS_CHANGELOG.md` at the delivery root, from "Since delivery 2026-11-02" down.
