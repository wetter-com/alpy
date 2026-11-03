# Alpy foundations

Library 0.3.4. Values are generated from `tokens.json` (the same values as `tokens.css` and the Figma library). Light is the default; Dark values are a draft.

## Colour roles

Use roles, never primitives, in designs and code. Contrast is against the surface named in the next table.

| Role (Web) | Android | Light | Dark | Use |
| --- | --- | --- | --- | --- |
| `--md-sys-color-primary` | `MaterialTheme.colorScheme.primary` | `#1f68bc` | `#8dbbeb` | The one main action: Filled button, selected tab, links, progress on the main action |
| `--md-sys-color-on-primary` | `MaterialTheme.colorScheme.onPrimary` | `#ffffff` | `#0d243c` | Text and icons on primary |
| `--md-sys-color-secondary` | `MaterialTheme.colorScheme.secondary` | `#27465f` | `#c5d3df` | Neutral selection: selected toggles, segments, checkbox, switch, slider |
| `--md-sys-color-on-secondary` | `MaterialTheme.colorScheme.onSecondary` | `#ffffff` | `#0d243c` | Text and icons on secondary |
| `--md-sys-color-secondary-container` | `MaterialTheme.colorScheme.secondaryContainer` | `#dce3e8` | `#223a4f` | Neutral selected states: nav indicator, selected filter chip, unselected segments |
| `--md-sys-color-on-secondary-container` | `MaterialTheme.colorScheme.onSecondaryContainer` | `#0d243c` | `#e8f0f7` | Text and icons on secondaryContainer |
| `--md-sys-color-tertiary-container` | `MaterialTheme.colorScheme.tertiaryContainer` | `#fff5d2` | `#3a3214` | Sun chip, sun window |
| `--md-sys-color-error` | `MaterialTheme.colorScheme.error` | `#c62828` | `#ff8a80` | Error icons, borders and fills; closed and broken states. Always with icon and label |
| `--alpy-error-text` | `AlpyTheme.colors.errorText` | `#9b1c1c` | `#ffa59c` | Status words in red (closed, broken) on surface, Lowest or Low: 7:1 or more |
| `--md-sys-color-on-error` | `MaterialTheme.colorScheme.onError` | `#ffffff` | `#3b0a0a` | Text and icons on error |
| `--md-sys-color-error-container` | `MaterialTheme.colorScheme.errorContainer` | `#fdecec` | `#5a1414` | Closed and broken backgrounds, skip notes |
| `--md-sys-color-on-error-container` | `MaterialTheme.colorScheme.onErrorContainer` | `#8e1b1b` | `#ffdad6` | Text and icons on errorContainer |
| `--md-sys-color-surface` | `MaterialTheme.colorScheme.surface` | `#f1f5f8` | `#0b1622` | Screen background (page) |
| `--md-sys-color-surface-container-lowest` | `MaterialTheme.colorScheme.surfaceContainerLowest` | `#ffffff` | `#142636` | Cards, bars, sheets, dialogs, search bar |
| `--md-sys-color-surface-container-low` | `MaterialTheme.colorScheme.surfaceContainerLow` | `#eaf0f4` | `#0f1c2a` | Bottom sheets, grouped sections |
| `--md-sys-color-surface-container` | `MaterialTheme.colorScheme.surfaceContainer` | `#e3e9ee` | `#1a2e40` | Filled cards, filled text fields, tracks |
| `--md-sys-color-surface-container-high` | `MaterialTheme.colorScheme.surfaceContainerHigh` | `#dce3e8` | `#223a4f` | Dialogs, skeletons, media placeholders |
| `--md-sys-color-surface-container-highest` | `MaterialTheme.colorScheme.surfaceContainerHighest` | `#c2cdd7` | `#2e4a63` | Switch track (off) |
| `--md-sys-color-on-surface` | `MaterialTheme.colorScheme.onSurface` | `#0d243c` | `#e8f0f7` | Body text, default icons, text button labels |
| `--md-sys-color-on-surface-variant` | `MaterialTheme.colorScheme.onSurfaceVariant` | `#44637d` | `#9fb2c3` | Supporting text, captions, unselected nav and tab labels, placeholders |
| `--md-sys-color-inverse-surface` | `MaterialTheme.colorScheme.inverseSurface` | `#0d243c` | `#e8f0f7` | Snackbar, offline banner, selected outlined toggles |
| `--md-sys-color-inverse-on-surface` | `MaterialTheme.colorScheme.inverseOnSurface` | `#ffffff` | `#0d243c` | Text and icons on inverseSurface |
| `--md-sys-color-inverse-primary` | `MaterialTheme.colorScheme.inversePrimary` | `#8dbbeb` | `#1f68bc` | Snackbar action |
| `--md-sys-color-outline` | `MaterialTheme.colorScheme.outline` | `#798d9e` | `#7e93a6` | Control boundaries at 3:1: unselected filter chip, text field, switch track |
| `--md-sys-color-outline-variant` | `MaterialTheme.colorScheme.outlineVariant` | `#0d243c24` | `#ffffff29` | Dividers and soft outlines (decorative) |
| `--md-sys-color-scrim` | `MaterialTheme.colorScheme.scrim` | `#0d243c66` | `#00000099` | Behind modal sheets and dialogs |
| `--alpy-title` | `AlpyTheme.colors.title` | `#17406f` | `#dcebfa` | Screen and card titles |
| `--alpy-on-surface-secondary` | `AlpyTheme.colors.onSurfaceSecondary` | `#27465f` | `#c5d3df` | Supporting body text, freshness lines |
| `--alpy-eyebrow` | `AlpyTheme.colors.eyebrow` | `#245a8c` | `#b9d6f4` | Uppercase labels above titles |
| `--alpy-surface-float` | `AlpyTheme.colors.surfaceFloat` | `#ffffffed` | `#142636ed` | Floating cards on the screen background (93 %) |
| `--alpy-outline-float` | `AlpyTheme.colors.outlineFloat` | `#fffffff2` | `#ffffff14` | 1 dp edge of floating cards |
| `--alpy-shadow-float` | `AlpyTheme.colors.shadowFloat` | `#17406f1f` | `#00000066` | Colour of Elevation/Float |
| `--alpy-success` | `AlpyTheme.colors.success` | `#155a39` | `#7fd3a2` | Open, live, healthy data. With icon and label |
| `--alpy-success-container` | `AlpyTheme.colors.successContainer` | `#e3f4ea` | `#12301f` | Open and healthy backgrounds |
| `--alpy-on-success-container` | `AlpyTheme.colors.onSuccessContainer` | `#155a39` | `#7fd3a2` | Text on successContainer |
| `--alpy-caution` | `AlpyTheme.colors.caution` | `#6a4600` | `#f2c46b` | On hold, delayed, degraded data. With icon and label |
| `--alpy-caution-container` | `AlpyTheme.colors.cautionContainer` | `#fff1d6` | `#33260a` | On hold, degraded, could change backgrounds |
| `--alpy-on-caution-container` | `AlpyTheme.colors.onCautionContainer` | `#6a4600` | `#f2c46b` | Text on cautionContainer |
| `--alpy-focus-indicator` | `AlpyTheme.colors.focusIndicator` | `#1f68bc` | `#8dbbeb` | Keyboard focus ring |
| `--alpy-ice` | `AlpyTheme.colors.ice` | `#d7f1ff` | `#163a50` | Decoration only (splashes, sun window track) |
| `--alpy-sun` | `AlpyTheme.colors.sun` | `#f5d25b` | `#e4b828` | Sun window highlight (decoration) |
| `--alpy-piste-blue` | `AlpyTheme.colors.pisteBlue` | `#1d5fc4` | `#1d5fc4` | Easy piste (with number and label) |
| `--alpy-piste-red` | `AlpyTheme.colors.pisteRed` | `#d22f3a` | `#d22f3a` | Intermediate piste |
| `--alpy-piste-black` | `AlpyTheme.colors.pisteBlack` | `#111111` | `#111111` | Difficult piste (white ring) |
| `--alpy-piste-route` | `AlpyTheme.colors.pisteRoute` | `#f7ba0b` | `#f7ba0b` | Ski route (yellow diamond) |
| `--alpy-on-piste` | `AlpyTheme.colors.onPiste` | `#ffffff` | `#ffffff` | Number on blue, red, black piste signs |
| `--alpy-on-piste-route` | `AlpyTheme.colors.onPisteRoute` | `#0d243c` | `#0d243c` | Number on the ski route sign |
| `--alpy-state-hover-layer` | `MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)` | `#0d243c14` | `#ffffff14` | Hover layer (onSurface 8 %) |
| `--alpy-state-pressed-layer` | `MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)` | `#0d243c1a` | `#ffffff1a` | Pressed and focus layer (onSurface 10 %) |
| `--alpy-state-hover-layer-on-primary` | `MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.08f)` | `#ffffff14` | `#0d243c14` | Hover layer on dark containers |
| `--alpy-state-pressed-layer-on-primary` | `MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.10f)` | `#ffffff1a` | `#0d243c1a` | Pressed layer on dark containers |
| `--alpy-state-disabled-container` | `MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)` | `#0d243c1a` | `#ffffff1a` | Disabled container (10 %) |
| `--alpy-state-disabled-content` | `MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)` | `#0d243c61` | `#ffffff61` | Disabled text and icons (38 %) |
| `--alpy-chart-axis` | `AlpyTheme.colors.chartAxis` | `#44637d` | `#9fb2c3` |  |
| `--alpy-chart-grid` | `AlpyTheme.colors.chartGrid` | `#e3e9ee` | `#223a4f` |  |
| `--alpy-chart-shade` | `AlpyTheme.colors.chartShade` | `#3b9fe2` | `#8dbbeb` |  |
| `--alpy-chart-summit` | `AlpyTheme.colors.chartSummit` | `#005c95` | `#6fb6f0` |  |
| `--alpy-chart-sun` | `AlpyTheme.colors.chartSun` | `#e4b828` | `#f5d25b` |  |
| `--alpy-chart-valley` | `AlpyTheme.colors.chartValley` | `#3aaaf0` | `#9ad7ff` |  |
| `--alpy-on-caution` | `AlpyTheme.colors.onCaution` | `#ffffff` | `#33260a` |  |
| `--alpy-on-image` | `AlpyTheme.colors.onImage` | `#ffffff` | `#ffffff` |  |
| `--alpy-on-success` | `AlpyTheme.colors.onSuccess` | `#ffffff` | `#12301f` |  |
| `--md-sys-color-background` | `MaterialTheme.colorScheme.background` | `#f1f5f8` | `#0b1622` |  |
| `--md-sys-color-on-background` | `MaterialTheme.colorScheme.onBackground` | `#0d243c` | `#e8f0f7` |  |
| `--md-sys-color-on-primary-container` | `MaterialTheme.colorScheme.onPrimaryContainer` | `#133150` | `#dcebfa` |  |
| `--md-sys-color-on-primary-fixed` | `MaterialTheme.colorScheme.onPrimaryFixed` | `#133150` | `#133150` |  |
| `--md-sys-color-on-primary-fixed-variant` | `MaterialTheme.colorScheme.onPrimaryFixedVariant` | `#17406f` | `#17406f` |  |
| `--md-sys-color-on-secondary-fixed` | `MaterialTheme.colorScheme.onSecondaryFixed` | `#0d243c` | `#0d243c` |  |
| `--md-sys-color-on-secondary-fixed-variant` | `MaterialTheme.colorScheme.onSecondaryFixedVariant` | `#27465f` | `#27465f` |  |
| `--md-sys-color-on-tertiary` | `MaterialTheme.colorScheme.onTertiary` | `#ffffff` | `#3a3214` |  |
| `--md-sys-color-on-tertiary-container` | `MaterialTheme.colorScheme.onTertiaryContainer` | `#3a3214` | `#fff5d2` |  |
| `--md-sys-color-on-tertiary-fixed` | `MaterialTheme.colorScheme.onTertiaryFixed` | `#3a3214` | `#3a3214` |  |
| `--md-sys-color-on-tertiary-fixed-variant` | `MaterialTheme.colorScheme.onTertiaryFixedVariant` | `#7a5a00` | `#7a5a00` |  |
| `--md-sys-color-primary-container` | `MaterialTheme.colorScheme.primaryContainer` | `#dcebfa` | `#17406f` |  |
| `--md-sys-color-primary-fixed` | `MaterialTheme.colorScheme.primaryFixed` | `#dcebfa` | `#dcebfa` |  |
| `--md-sys-color-primary-fixed-dim` | `MaterialTheme.colorScheme.primaryFixedDim` | `#b9d6f4` | `#b9d6f4` |  |
| `--md-sys-color-secondary-fixed` | `MaterialTheme.colorScheme.secondaryFixed` | `#dce3e8` | `#dce3e8` |  |
| `--md-sys-color-secondary-fixed-dim` | `MaterialTheme.colorScheme.secondaryFixedDim` | `#c2cdd7` | `#c2cdd7` |  |
| `--md-sys-color-shadow` | `AlpyTheme.colors.shadow` | `#0d243c` | `#07111b` |  |
| `--md-sys-color-surface-bright` | `MaterialTheme.colorScheme.surfaceBright` | `#ffffff` | `#223a4f` |  |
| `--md-sys-color-surface-dim` | `MaterialTheme.colorScheme.surfaceDim` | `#dce3e8` | `#07111b` |  |
| `--md-sys-color-surface-tint` | `MaterialTheme.colorScheme.surfaceTint` | `#1f68bc` | `#8dbbeb` |  |
| `--md-sys-color-surface-variant` | `MaterialTheme.colorScheme.surfaceVariant` | `#c2cdd7` | `#2e4a63` |  |
| `--md-sys-color-tertiary` | `MaterialTheme.colorScheme.tertiary` | `#7a5a00` | `#f5d25b` |  |
| `--md-sys-color-tertiary-fixed` | `MaterialTheme.colorScheme.tertiaryFixed` | `#fff5d2` | `#fff5d2` |  |
| `--md-sys-color-tertiary-fixed-dim` | `MaterialTheme.colorScheme.tertiaryFixedDim` | `#fce7a0` | `#fce7a0` |  |

### Text and icon contrast (computed)

| Foreground on background | Light | Dark |
| --- | --- | --- |
| on-surface on surface | 14.4:1 | 15.8:1 |
| on-surface on surface-container-lowest | 15.7:1 | 13.4:1 |
| alpy/on-surface-secondary on surface-container-lowest | 9.9:1 | 10.1:1 |
| on-surface-variant on surface-container-lowest | 6.3:1 | 7.1:1 |
| alpy/title on surface-container-lowest | 10.5:1 | 12.7:1 |
| on-primary on primary | 5.6:1 | 7.8:1 |
| on-secondary on secondary | 9.9:1 | 10.3:1 |
| on-secondary-container on secondary-container | 12.1:1 | 10.2:1 |
| error on surface-container-lowest | 5.6:1 | 6.8:1 |
| alpy/error-text on surface-container-lowest | 8.2:1 | 8.2:1 |
| alpy/error-text on surface | 7.4:1 | 9.6:1 |
| alpy/error-text on surface-container-low | 7.1:1 | 9.1:1 |
| on-error on error | 5.6:1 | 7.5:1 |
| on-error-container on error-container | 7.9:1 | 10.5:1 |
| alpy/on-success-container on alpy/success-container | 7.2:1 | 8.0:1 |
| alpy/on-caution-container on alpy/caution-container | 7.6:1 | 9.1:1 |
| alpy/success on surface-container-lowest | 8.2:1 | 8.6:1 |
| alpy/caution on surface-container-lowest | 8.4:1 | 9.5:1 |
| inverse-on-surface on inverse-surface | 15.7:1 | 13.7:1 |
| inverse-primary on inverse-surface | 7.8:1 | 4.8:1 |
| outline on surface-container-lowest | 3.4:1 | 4.9:1 |
| alpy/focus-indicator on surface | 5.1:1 | 9.1:1 |

Rules: body text 4.5:1 or more, status text (closed, open, broken) 7:1 or more, control boundaries and icons 3:1 or more. Status words in red use `alpy-error-text` (7:1 or more on surface, surfaceContainerLowest and Low); `error` is for icons, borders, fills and validation text in fields (4.6:1 or more on surface to surfaceContainer). On darker containers use onErrorContainer on errorContainer. Status is never shown by colour alone: always an icon and a word. Piste colours only for piste difficulty, always with number and label.

## Typography

Figtree (Google Fonts), weights 400 to 800. Data styles use tabular figures. 12 px is the minimum size.

| Style | Weight | Size / line | Tracking | Web | Android |
| --- | --- | --- | --- | --- | --- |
| display-large | 800 | 57px / 64px | -0.02em | `.alpy-display-large` or `var(--alpy-type-display-large)` | `MaterialTheme.typography.displayLarge` |
| display-medium | 800 | 45px / 52px | -0.02em | `.alpy-display-medium` or `var(--alpy-type-display-medium)` | `MaterialTheme.typography.displayMedium` |
| display-small | 800 | 36px / 44px | -0.02em | `.alpy-display-small` or `var(--alpy-type-display-small)` | `MaterialTheme.typography.displaySmall` |
| headline-large | 800 | 32px / 36px | -0.02em | `.alpy-headline-large` or `var(--alpy-type-headline-large)` | `MaterialTheme.typography.headlineLarge` |
| headline-medium | 800 | 28px / 32px | -0.015em | `.alpy-headline-medium` or `var(--alpy-type-headline-medium)` | `MaterialTheme.typography.headlineMedium` |
| headline-small | 700 | 24px / 30px | -0.01em | `.alpy-headline-small` or `var(--alpy-type-headline-small)` | `MaterialTheme.typography.headlineSmall` |
| title-large | 700 | 22px / 28px | -0.005em | `.alpy-title-large` or `var(--alpy-type-title-large)` | `MaterialTheme.typography.titleLarge` |
| title-medium | 700 | 16px / 24px | 0 | `.alpy-title-medium` or `var(--alpy-type-title-medium)` | `MaterialTheme.typography.titleMedium` |
| title-small | 700 | 14px / 20px | 0 | `.alpy-title-small` or `var(--alpy-type-title-small)` | `MaterialTheme.typography.titleSmall` |
| body-large | 400 | 16px / 24px | 0 | `.alpy-body-large` or `var(--alpy-type-body-large)` | `MaterialTheme.typography.bodyLarge` |
| body-medium | 400 | 14px / 20px | 0 | `.alpy-body-medium` or `var(--alpy-type-body-medium)` | `MaterialTheme.typography.bodyMedium` |
| body-small | 400 | 12px / 16px | 0 | `.alpy-body-small` or `var(--alpy-type-body-small)` | `MaterialTheme.typography.bodySmall` |
| label-large | 700 | 16px / 24px | 0 | `.alpy-label-large` or `var(--alpy-type-label-large)` | `MaterialTheme.typography.labelLarge` |
| label-medium | 600 | 14px / 20px | 0 | `.alpy-label-medium` or `var(--alpy-type-label-medium)` | `MaterialTheme.typography.labelMedium` |
| label-small | 500 | 12px / 16px | 0 | `.alpy-label-small` or `var(--alpy-type-label-small)` | `MaterialTheme.typography.labelSmall` |
| label-small-prominent | 700 | 12px / 16px | 0 | `.alpy-label-small-prominent` or `var(--alpy-type-label-small-prominent)` | `AlpyTheme.typography.labelSmallProminent` |
| brand-eyebrow | 800 | 12px / 16px | 0.08em | `.alpy-brand-eyebrow` or `var(--alpy-type-brand-eyebrow)` | `AlpyTheme.typography.eyebrow` |
| brand-freshness | 600 | 13px / 18px | 0 | `.alpy-brand-freshness` or `var(--alpy-type-brand-freshness)` | `AlpyTheme.typography.freshness` |
| data-large | 800 | 44px / 44px | -0.02em | `.alpy-data-large` or `var(--alpy-type-data-large)` | `AlpyTheme.typography.dataLarge` |
| data-medium | 800 | 28px / 32px | -0.01em | `.alpy-data-medium` or `var(--alpy-type-data-medium)` | `AlpyTheme.typography.dataMedium` |
| data-small | 700 | 16px / 24px | 0 | `.alpy-data-small` or `var(--alpy-type-data-small)` | `AlpyTheme.typography.dataSmall` |

## Spacing, sizes and strokes

| Token (Web) | Value | Android |
| --- | --- | --- |
| `--alpy-space-0` | 0px | `AlpyTheme.dimens.space0` |
| `--alpy-space-2` | 2px | `AlpyTheme.dimens.space2` |
| `--alpy-space-4` | 4px | `AlpyTheme.dimens.space4` |
| `--alpy-space-6` | 6px | `AlpyTheme.dimens.space6` |
| `--alpy-space-8` | 8px | `AlpyTheme.dimens.space8` |
| `--alpy-space-12` | 12px | `AlpyTheme.dimens.space12` |
| `--alpy-space-16` | 16px | `AlpyTheme.dimens.space16` |
| `--alpy-space-20` | 20px | `AlpyTheme.dimens.space20` |
| `--alpy-space-24` | 24px | `AlpyTheme.dimens.space24` |
| `--alpy-space-32` | 32px | `AlpyTheme.dimens.space32` |
| `--alpy-space-40` | 40px | `AlpyTheme.dimens.space40` |
| `--alpy-space-48` | 48px | `AlpyTheme.dimens.space48` |
| `--alpy-space-64` | 64px | `AlpyTheme.dimens.space64` |
| `--alpy-stroke-hairline` | 1px | `AlpyTheme.dimens.strokeHairline` |
| `--alpy-stroke-indicator` | 2px | `AlpyTheme.dimens.strokeIndicator` |
| `--alpy-stroke-focus` | 3px | `AlpyTheme.dimens.strokeFocus` |
| `--alpy-stroke-outline-l` | 2px | `AlpyTheme.dimens.strokeOutlineL` |
| `--alpy-stroke-outline-xl` | 3px | `AlpyTheme.dimens.strokeOutlineXl` |
| `--alpy-stroke-piste-outline` | 1.5px | `AlpyTheme.dimens.strokePisteOutline` |
| `--alpy-stroke-control` | 2px | `AlpyTheme.dimens.strokeControl` |
| `--alpy-stroke-indicator-primary` | 3px | `AlpyTheme.dimens.indicatorPrimary` |
| `--alpy-size-touch-target` | 48px | `AlpyTheme.dimens.sizeTouchTarget` |
| `--alpy-size-icon-xs` | 18px | `AssistChipDefaults.IconSize` |
| `--alpy-size-icon-sm` | 20px | `AlpyTheme.dimens.sizeIconSm` |
| `--alpy-size-icon` | 24px | `AlpyTheme.dimens.sizeIcon` |
| `--alpy-size-icon-fab-m` | 28px | `AlpyTheme.dimens.sizeIconFabM` |
| `--alpy-size-icon-lg` | 32px | `AlpyTheme.dimens.sizeIconLg` |
| `--alpy-size-icon-xl` | 40px | `AlpyTheme.dimens.sizeIconXl` |
| `--alpy-size-container-xs` | 32px | `ButtonDefaults.ExtraSmallContainerHeight` |
| `--alpy-size-container-s` | 40px | `ButtonDefaults.MinHeight` |
| `--alpy-size-container-m` | 56px | `ButtonDefaults.MediumContainerHeight` |
| `--alpy-size-container-fab-m` | 80px | `AlpyTheme.dimens.sizeContainerFabM` |
| `--alpy-size-container-l` | 96px | `ButtonDefaults.LargeContainerHeight` |
| `--alpy-size-container-xl` | 136px | `ButtonDefaults.ExtraLargeContainerHeight` |
| `--alpy-size-button-min-width` | 58px | `ButtonDefaults.MinWidth` |
| `--alpy-size-fab-extended-m-padding` | 26px | `AlpyTheme.dimens.sizeFabExtendedMPadding` |
| `--alpy-size-fab-extended-l-padding` | 28px | `AlpyTheme.dimens.sizeFabExtendedLPadding` |
| `--alpy-size-badge-small` | 6px | `AlpyTheme.dimens.sizeBadgeSmall` |
| `--alpy-size-badge-large` | 16px | `AlpyTheme.dimens.sizeBadgeLarge` |
| `--alpy-size-checkbox` | 18px | `AlpyTheme.dimens.sizeCheckbox` |
| `--alpy-size-radio-dot` | 10px | `AlpyTheme.dimens.sizeRadioDot` |
| `--alpy-size-switch-track-width` | 52px | `AlpyTheme.dimens.switchTrackWidth` |
| `--alpy-size-switch-handle` | 16px | `AlpyTheme.dimens.switchHandle` |
| `--alpy-size-switch-handle-selected` | 24px | `AlpyTheme.dimens.switchHandleSelected` |
| `--alpy-size-switch-handle-pressed` | 28px | `AlpyTheme.dimens.switchHandlePressed` |
| `--alpy-size-switch-icon` | 16px | `SwitchDefaults.IconSize` |
| `--alpy-size-slider-track-xs` | 16px | `AlpyTheme.dimens.sliderTrackXs` |
| `--alpy-size-slider-track-m` | 40px | `AlpyTheme.dimens.sliderTrackM` |
| `--alpy-size-slider-handle-width` | 4px | `AlpyTheme.dimens.sliderHandleWidth` |
| `--alpy-size-slider-handle-width-pressed` | 2px | `AlpyTheme.dimens.sliderHandleWidthPressed` |
| `--alpy-size-slider-handle-xs` | 44px | `AlpyTheme.dimens.sliderHandleXs` |
| `--alpy-size-slider-handle-m` | 52px | `AlpyTheme.dimens.sliderHandleM` |
| `--alpy-size-slider-stop` | 4px | `AlpyTheme.dimens.sliderStop` |
| `--alpy-size-slider-value-indicator` | 44px | `AlpyTheme.dimens.sliderValueIndicator` |
| `--alpy-size-text-field-min-width` | 280px | `TextFieldDefaults.MinWidth` |
| `--alpy-size-search-avatar` | 30px | `AlpyTheme.dimens.searchAvatar` |
| `--alpy-size-search-view-header` | 72px | `AlpyTheme.dimens.searchViewHeader` |
| `--alpy-size-snackbar-single-line` | 48px | `AlpyTheme.dimens.snackbarSingleLine` |
| `--alpy-size-snackbar-two-lines` | 68px | `AlpyTheme.dimens.snackbarTwoLines` |
| `--alpy-size-snackbar-max-width` | 600px | `AlpyTheme.dimens.snackbarMaxWidth` |
| `--alpy-size-dialog-min-width` | 280px | `AlpyTheme.dimens.dialogMinWidth` |
| `--alpy-size-dialog-max-width` | 560px | `AlpyTheme.dimens.dialogMaxWidth` |
| `--alpy-size-sheet-max-width` | 640px | `BottomSheetDefaults.SheetMaxWidth` |
| `--alpy-size-drag-handle-width` | 32px | `AlpyTheme.dimens.dragHandleWidth` |
| `--alpy-size-drag-handle-height` | 4px | `AlpyTheme.dimens.dragHandleHeight` |
| `--alpy-size-menu-min-width` | 112px | `AlpyTheme.dimens.menuMinWidth` |
| `--alpy-size-menu-max-width` | 280px | `AlpyTheme.dimens.menuMaxWidth` |
| `--alpy-size-tooltip-plain-min-height` | 24px | `AlpyTheme.dimens.tooltipPlainMinHeight` |
| `--alpy-size-tooltip-plain-max-width` | 200px | `AlpyTheme.dimens.tooltipPlainMaxWidth` |
| `--alpy-size-tooltip-rich-max-width` | 320px | `AlpyTheme.dimens.tooltipRichMaxWidth` |
| `--alpy-size-progress-track` | 4px | `ProgressIndicatorDefaults.CircularStrokeWidth` |
| `--alpy-size-progress-circular` | 40px | `AlpyTheme.dimens.progressCircular` |
| `--alpy-size-loading-indicator` | 48px | `LoadingIndicatorDefaults.ContainerWidth` |
| `--alpy-size-loading-indicator-shape` | 38px | `LoadingIndicatorDefaults.IndicatorSize` |
| `--alpy-size-skeleton-line` | 12px | `AlpyTheme.dimens.skeletonLine` |
| `--alpy-size-top-app-bar` | 64px | `TopAppBarDefaults.TopAppBarExpandedHeight` |
| `--alpy-size-top-app-bar-medium` | 112px | `AlpyTheme.dimens.topAppBarMedium` |
| `--alpy-size-top-app-bar-large` | 120px | `AlpyTheme.dimens.topAppBarLarge` |
| `--alpy-size-list-item-two-line` | 72px | `AlpyTheme.dimens.listItemTwoLine` |
| `--alpy-size-list-item-three-line` | 88px | `AlpyTheme.dimens.listItemThreeLine` |
| `--alpy-size-card-media` | 160px | `AlpyTheme.dimens.cardMedia` |
| `--alpy-size-nav-indicator-width` | 56px | `AlpyTheme.dimens.navIndicatorWidth` |
| `--alpy-size-nav-indicator-height` | 32px | `AlpyTheme.dimens.navIndicatorHeight` |
| `--alpy-size-navigation-bar` | 64px | `AlpyTheme.dimens.navigationBar` |
| `--alpy-size-tab-with-icon` | 64px | `AlpyTheme.dimens.tabWithIcon` |

## Shape (corner radius)

| Token (Web) | Value | Android |
| --- | --- | --- |
| `--md-sys-shape-corner-none` | 0px | `RectangleShape` |
| `--alpy-shape-extraextrasmall` | 2px | `RoundedCornerShape(2.dp)` |
| `--md-sys-shape-corner-extra-small` | 4px | `MaterialTheme.shapes.extraSmall` |
| `--md-sys-shape-corner-small` | 8px | `MaterialTheme.shapes.small` |
| `--md-sys-shape-corner-medium` | 12px | `MaterialTheme.shapes.medium` |
| `--md-sys-shape-corner-large` | 16px | `MaterialTheme.shapes.large` |
| `--md-sys-shape-corner-large-increased` | 20px | `MaterialTheme.shapes.largeIncreased` |
| `--md-sys-shape-corner-extra-large` | 28px | `MaterialTheme.shapes.extraLarge` |
| `--md-sys-shape-corner-extra-large-increased` | 32px | `MaterialTheme.shapes.extraLargeIncreased` |
| `--md-sys-shape-corner-extra-extra-large` | 48px | `MaterialTheme.shapes.extraExtraLarge` |
| `--md-sys-shape-corner-full` | 999px | `CircleShape` |

## Elevation

Shadows only; Alpy does not tint elevated surfaces.

| Token | CSS value | Use |
| --- | --- | --- |
| `--alpy-elevation-1` | `0 1px 3px 0 #0e1a2c1f, 0 4px 12px 0 #0e1a2c0f` | Cards on the page, elevated buttons and chips |
| `--alpy-elevation-2` | `0 2px 6px 0 #0e1a2c24, 0 8px 22px 0 #0e1a2c14` | Search bar, icon buttons on photos, menus, rich tooltip, FABs at rest |
| `--alpy-elevation-3` | `0 -1px 0 0 #0e1a2c14, 0 -6px 16px 0 #0e1a2c0d` | Navigation bar and standard sheets (shadow upward) |
| `--alpy-elevation-4` | `0 12px 32px 0 #0e1a2c29, 0 2px 8px 0 #0e1a2c14` | Modal sheets, dialogs, snackbar, hovered FAB |
| `--alpy-elevation-float` | `0 10px 30px 0 var(--alpy-shadow-float)` | Floating cards on the blurred screen background |

## Interaction states

- Hover: state layer `--alpy-state-hover-layer` (on dark containers `-on-primary`).
- Pressed and focused: `--alpy-state-pressed-layer`; buttons and toggles also morph their corners (pressed shape).
- Focus ring: 3 dp `--alpy-focus-indicator`, 2 dp outside the container (inset in menus).
- Disabled: container `--alpy-state-disabled-container`, content `--alpy-state-disabled-content` (exempt from contrast rules).
- Touch target 48 dp on every control, whatever its visible size.
