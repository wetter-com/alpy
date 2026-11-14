# Spot illustrations: sun and shade, no sun (weather spots)

Proposed DS addition, approved with row 1 on 29 Oct (D184; moves into the Styleguide and the Figma library with the rest of the kit at the end of the build) (29 Oct 2026, D178 to D183) · files `assets/spot-sun-shade-light.svg`, `assets/spot-no-sun-light.svg` · generator `gen_spots.py` · gallery `kit.html` (#row1, 3D map card) · screen `page` (3D map card → `sun3d`).
Why: the 3D map card uses the brief-card template (D178), which needs a spot of its own. D182: the weather is the hero (a big sun or cloud), the mountain small; no blue night-like disc behind a day scene; the no-sun state gets its own art with a readable sadness, no emoji, no faces.
Superseded: v1 (big mountains, small sun, blue disc) kept at `review/rejected/spot-sun-shade-light_v1.svg`.

## Anatomy, shared
| Part | Content |
| --- | --- |
| Canvas | 240 x 180, transparent background, no frame, no crop (structure of library `spot-evening-brief-light.svg`) |
| Disc | soft circle r 68 at 122 to 126, 94: a day tint, never deep blue. Sun: warm cream top left to pale ice bottom right. No sun: pale grey haze |
| Mountain | small: a main peak (about 64 high) plus a lower second peak behind on the right, snow caps, a ground ellipse at the bottom, two pairs of little firs |
| Breaking out | the weather breaks out of the disc at the top and sides; ground and firs break out at the bottom |

## 1 · Sun and shade (`spot-sun-shade-light.svg`, used: healthy and broken)
| Part | Content |
| --- | --- |
| Sun (hero) | r 31 at 100, 60, gradient core (cream to yellow to gold), white gloss stroke, 8 equal rays in the Alpy ray shape (round-capped lines, 9 long, 5.2 wide, as in the library sun icon, D183), a warm glow r 66 behind |
| Mountain | sunlit west face (yellows), shaded east face (deep blues); the second peak the same split. Says "sun and shade" at 88 dp |
| Details | a small hut on the sunny face, four sparkles, a cast shadow to the right on the ground |

## 2 · No sun (`spot-no-sun-light.svg`, D183)
The same scene as the sun spot, so the two states read as one family.
| Part | Content |
| --- | --- |
| Disc | cool pale haze (#F1F5F8 to #DCEBFA), no warm glow |
| Sun | same position and size as spot 1; only its upper left shows, with two rays (upper left, left) in the Alpy ray shape |
| Cloud | one cloud in front of the sun (rounded base 92 x 26 plus three lobes, white to #CBD5DE), one small grey cloud upper right; no rain, no drops |
| Mountain | same shapes as spot 1, both faces in shade (blue gradients, no yellow face), cool snow cap; the hut window turns ice blue |
| Rejected | variant A (sad cloud with drops) and B (wilted sun under a cloud bank), D183; files in `review/rejected/` |

## Palette
The brief spot's family, no new hues: cream `#FFF5D2` / `#FFF6DA` / `#FFF9E8`, sun yellows `#FFF6CE` / `#FCE69B` / `#F5D25B` / `#F1C842` / `#E4B828`, ice `#DCEBFA` / `#B9D6F4` / `#9CC3E6`, blues `#5A98DC` / `#245A8C` / `#1F4A7A` / `#17406F` / `#133150`, white. Clouds and dim scenes: the token slates (`--alpy-prim-slate-50` to `-700`: `#F1F5F8` `#EAF0F4` `#E3E9EE` `#DCE3E8` `#C2CDD7` `#798D9E` `#5E7488` `#44637D` `#27465F`) plus in-between greys `#94A4B3`, `#A2B1BF`, `#AEBBC7`, `#B8C4CF`, `#D5DDE4` for gradient steps. Raw values live only inside the SVGs, like every library illustration.

## Use
| Rule | Value |
| --- | --- |
| Size in the card | `.kit-brief-cta__art`: 88 dp wide (`container-l` − 8), height auto (66 dp), top right of the brief-template card |
| State mapping | healthy → sun and shade · no sun tomorrow → no-sun A or B (Erfan picks one; the other goes to `review/rejected/`) · broken → sun and shade (the art is brand decoration, the text carries the state) |
| Decoration | `alt=""`; the card's text and button carry the meaning |
| Modes | Light only for now. Dark versions (`-dark.svg`, palette of `spot-evening-brief-dark.svg`) to come before the dark mode pass |
| Used on | `page` (3D map card, healthy). Candidate for the library `assets/illustrations/` after Erfan approves (D31, D32) |

Compose: vector drawable from the SVG (`Image(painterResource(R.drawable.spot_sun_shade), contentDescription = null, Modifier.width(88.dp))`; swap to `spot_no_sun` when tomorrow has no sun hours). iOS: PDF or SVG asset, `Image("spot-sun-shade").resizable().scaledToFit().frame(width: 88)`.

## Changed 4 Nov (D254)
On the ski area page the spot sits at 56 in the compact Follow the sun entry (`kit-feature-entry`, `area-page.md`), no longer at 88 in a promo card.
