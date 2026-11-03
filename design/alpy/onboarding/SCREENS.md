# Screens: Onboarding

Part `onboarding`, package date 2026-11-02. Frame 360 x 800 dp, Android, light. Open `screens/<id>.html` in Chrome; images in `renders/<id>@2x.png`. Taps into other parts name the target id; those screens come in their part package.

## Onboarding row (approved)

Flow: story1 → story2 → story3 (auto-advance, 3.5 s per story, or tap) · "Let's go" on any story → privacy → areas-a → mapfirst (or Skip → skipped).

| Id | Screen | What it does | Taps (data-to) | Notes |
| --- | --- | --- | --- | --- |
| `story1` | Story 1: score map | Sells the core: the best ski area for tomorrow, every evening | story2, Let's go → privacy | Shows the evening notification preview; previews are not tappable |
| `story2` | Story 2: sun and shade | Sells the 3D sun and shade map | story3, Let's go → privacy | |
| `story3` | Story 3: lift closures | Sells closure alerts | Let's go → privacy | Closure alerts are not confirmed for launch (open with product) |
| `privacy` | Privacy choices | Required bottom sheet, not dismissable. Deny and Accept are equal Filled buttons. Accept = Firebase Analytics on | Deny or Accept → areas | Wording still needs a legal check |
| `areas-a` | Favourite ski area | "What's your favourite ski area?" Search plus popular areas, multi-select | Show on the map → mapfirst, Skip → skipped | `areas-b.html` and `areas.html` were rejected and are not in this package |
| `mapfirst` | Map, first visit | Score map for tomorrow, the chosen area as top pick in the sheet, one-time explainer tooltip | area, page, sun3d, Home, Resort, Profile | area and page are in part-1; sun3d and the tabs come in later parts |
| `skipped` | Map, first visit, no favourite | Same map, the sheet shows the best area overall | same as mapfirst, plus back to areas | |

## Open points (product, not design)

- Score formula and the bands (7+ Great, 4 to 6.9 Good, under 4 Poor) are placeholders (Falco).
- Hour bars cover 07 to 18; hours outside lift hours keep their colour (to confirm).
- Privacy wording: legal check.
- Android back inside a ski area and the in-area bar: to agree with Erfan when those screens arrive.
