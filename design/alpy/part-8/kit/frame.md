# Frame chrome

Proposed DS addition (presentation and handoff only) · CSS `kit.css` (FRAME CHROME) · gallery `kit.html`.
Why: every screen file shows the real Android insets so spacing to the status and gesture bars can be measured.

```html
<body class="kit-stage">
  <div class="kit-frame kit-page-onboarding" data-screen="story1" data-c="kit-frame onboarding">
    <div class="kit-status-bar"><span>17:40</span><span class="kit-status-bar__icons"><i class="kit-status-bar__icon kit-status-bar__icon--signal"></i>…</span></div>
    …
    <div class="kit-gesture-bar"></div>
  </div>
</body>
```

| Part | Size | Tokens |
| --- | --- | --- |
| `.kit-stage` | full page, padding 40 | `surface-container-high` |
| `.kit-frame` | 360 × 800 dp, corner 28, clips | `surface` (app) or `.kit-page-onboarding` (`--md-sys-color-background`, slate-50, D165), Elevation/4 |
| `.kit-status-bar` | 24 high, padding 0 16 | time Label/Medium tabular `on-surface`; icons 16 (`assets/status-*.svg`); `--on-dark` → `on-image` |
| `.kit-gesture-bar` | 24 high, handle 108 × 4, corner full | `on-surface`; `--on-dark` → `on-image` |

- Content never sits under the gesture bar: sheets and bottom actions keep 24 dp above the 24 dp inset (D86).
- Not built in the app: Android draws both bars (edge-to-edge, `WindowInsets.systemBars`). Status bar icons dark on light screens (`isAppearanceLightStatusBars = true`).
- Screens may scroll; the frame shows the first 800 dp.
- iOS: status bar 54 pt with the Dynamic Island, home indicator 34 pt; same rule, keep clear of the indicator.
