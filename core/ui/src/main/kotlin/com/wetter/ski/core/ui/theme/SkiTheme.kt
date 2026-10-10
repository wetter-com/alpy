package com.wetter.ski.core.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Theme of the ski feature. The web app enables light/dark only in webview mode
 * (`data-support-color-scheme-light-and-dark`), which is exactly our case.
 *
 * Use [SkiTheme.colors] for wetter.com tokens; the Material [ColorScheme] is derived from them so
 * stock Material 3 components look right too.
 */
object SkiTheme {
    val colors: SkiColors
        @Composable @ReadOnlyComposable
        get() = LocalSkiColors.current
}

@Composable
fun SkiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkSkiColors else LightSkiColors
    CompositionLocalProvider(LocalSkiColors provides colors) {
        MaterialTheme(
            colorScheme = colors.toMaterialScheme(),
            typography = SkiTypography,
            content = content,
        )
    }
}

private fun SkiColors.toMaterialScheme(): ColorScheme {
    val base = if (isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = primary,
        onPrimary = onPrimarySecondary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onSurfaceContainer,
        secondary = secondary,
        onSecondary = onPrimarySecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSurfaceContainer,
        tertiary = tertiary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onSurfaceContainer,
        background = surface,
        onBackground = onSurfaceContainer,
        surface = surface,
        onSurface = onSurfaceContainer,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceContainer = surfaceVariant,
        outline = outline,
        outlineVariant = outlineVariant,
        error = error,
        errorContainer = errorContainer,
    )
}

/**
 * Web base is 12px/16px on mobile (`global.root.scss`); ski headings are 18px semibold,
 * body 15px, captions 12px. The web uses Open Sans 400/600 (`app/common/fonts/index.ts`); bundling it
 * as a font resource is part of the design-system work package, until then the platform default is used.
 */
val SkiTypography = Typography(
    headlineSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 24.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 14.sp),
)

@PreviewLightDark
@Composable
private fun SkiThemePreview() {
    SkiTheme {
        Surface {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val colors = SkiTheme.colors
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(
                        colors.primary,
                        colors.primaryContainer,
                        colors.secondary,
                        colors.tertiary,
                        colors.surfaceVariant,
                        colors.featureBlue,
                        colors.outline,
                        colors.error,
                        colors.success,
                    ).forEach { color ->
                        Box(modifier = Modifier.size(24.dp).background(color))
                    }
                }
                val typography = MaterialTheme.typography
                listOf(
                    "headlineSmall" to typography.headlineSmall,
                    "titleLarge" to typography.titleLarge,
                    "titleMedium" to typography.titleMedium,
                    "titleSmall" to typography.titleSmall,
                    "bodyLarge" to typography.bodyLarge,
                    "bodyMedium" to typography.bodyMedium,
                    "bodySmall" to typography.bodySmall,
                    "labelLarge" to typography.labelLarge,
                    "labelMedium" to typography.labelMedium,
                    "labelSmall" to typography.labelSmall,
                ).forEach { (name, style) ->
                    Text(text = name, style = style)
                }
                Button(onClick = {}) { Text(text = "Material button") }
            }
        }
    }
}
