# Kit tokens

Proposed DS addition (26 Oct 2026) · CSS `kit.css` (section Kit tokens) · gallery `kit.html`.
Why: the score needs its own Great / Good / Poor scale. Everything maps to library roles and primitives; the kit has no raw colour values.

## Score scale
Height + colour + word, never colour alone (D136). Light values; inside `data-theme="dark"` (the top pick marker) the Dark values apply.

| Token | Maps to | Light | Dark | Contrast (graphic, 3:1 target) |
| --- | --- | --- | --- | --- |
| `--kit-score-great` | `--alpy-success` | `#155a39` | `#7fd3a2` | 8.2:1 on white · 8.6:1 on Dark card |
| `--kit-score-good` | `--alpy-chart-sun` | `#e4b828` | `#f5d25b` | **1.9:1 on white** (meaning carried by bar height and the number) · 10.5:1 on Dark card |
| `--kit-score-poor` | `--md-sys-color-error` | `#c62828` | `#ff8a80` | 5.6:1 on white · 6.8:1 on Dark card |
| `--kit-score-great-container` / `--kit-score-on-great-container` | successContainer / onSuccessContainer | `#e3f4ea` / `#155a39` | | 7.2:1 (Day score number) |
| `--kit-score-good-container` / `--kit-score-on-good-container` | cautionContainer / onCautionContainer | `#fff1d6` / `#6a4600` | | 7.6:1 |
| `--kit-score-poor-container` / `--kit-score-on-poor-container` | errorContainer / onErrorContainer | `#fdecec` / `#8e1b1b` | | 7.9:1 |
| `--kit-score-none-container` / `--kit-score-on-none-container` | surfaceContainer / onSurfaceVariant | `#e3e9ee` / `#44637d` | | 5.2:1 (icon) |

Red is used only for Poor, and always with a short bar, the number and (in strips) the word.

## Other kit tokens
| Token | Value | Note |
| --- | --- | --- |
| (removed) `--kit-onboarding-page` | | Onboarding uses the library `--md-sys-color-background` (slate-50 `#f1f5f8`) since D165; no raw value left in the kit |
| `--kit-favourite` | `--alpy-eyebrow` | Heart on "your area"; blue but not the action blue |
| `--kit-frame-width` / `-height` | 360 / 800 px | Device frame (compact Android), not a design size |
| `--kit-bar-mini-great/good/poor` | space-12 / 8 / 4 | Mini bars in markers |
| `--kit-bar-large-great/good/poor` | space-32 / 20 / 8 | Large strip |
| `--kit-map-*` | slate, blue primitives | See `basemap.md` |

Compose: `AlpyTheme.colors.scoreGreat/Good/Poor` (+ containers), Light and Dark schemes. iOS: same names in the colour asset catalog.
