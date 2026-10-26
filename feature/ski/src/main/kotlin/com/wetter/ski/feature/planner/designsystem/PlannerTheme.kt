@file:Suppress("MagicNumber")

package com.wetter.ski.feature.planner.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wetter.ski.feature.planner.preview.PlannerPreview

/** Alpy text styles (Figma "Typography"), mapped 1:1 onto the Material 3 type scale; text takes the palette's ink. */
private fun plannerTypography(ink: Color, inkMuted: Color) = Typography(
    displayLarge = alpyStyle(57, 64, FontWeight.ExtraBold, -0.02f, ink),
    displayMedium = alpyStyle(45, 52, FontWeight.ExtraBold, -0.02f, ink),
    displaySmall = alpyStyle(36, 44, FontWeight.ExtraBold, -0.02f, ink),
    headlineLarge = alpyStyle(32, 36, FontWeight.ExtraBold, -0.02f, ink),
    headlineMedium = alpyStyle(28, 32, FontWeight.ExtraBold, -0.015f, ink),
    headlineSmall = alpyStyle(24, 30, FontWeight.Bold, -0.01f, ink),
    titleLarge = alpyStyle(22, 28, FontWeight.Bold, -0.005f, ink),
    titleMedium = alpyStyle(16, 24, FontWeight.Bold, color = ink),
    titleSmall = alpyStyle(14, 20, FontWeight.Bold, color = ink),
    bodyLarge = alpyStyle(16, 24, FontWeight.Normal, color = ink),
    bodyMedium = alpyStyle(14, 20, FontWeight.Normal, color = ink),
    bodySmall = alpyStyle(12, 16, FontWeight.Normal, color = inkMuted),
    labelLarge = alpyStyle(16, 24, FontWeight.Bold),
    labelMedium = alpyStyle(14, 20, FontWeight.SemiBold),
    labelSmall = alpyStyle(12, 16, FontWeight.Medium),
)

/** Alpy text styles that have no Material 3 slot. */
object PlannerType {
    /** Brand/Eyebrow: the small uppercase line above titles. */
    val eyebrow = alpyStyle(12, 16, FontWeight.ExtraBold, 0.08f)
}

/** [tracking] is the letter spacing as a share of the font size, as Figma gives it in per cent. */
private fun alpyStyle(
    size: Int,
    lineHeight: Int,
    weight: FontWeight,
    tracking: Float = 0f,
    color: Color = Color.Unspecified,
) = TextStyle(
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    fontWeight = weight,
    letterSpacing = (size * tracking).sp,
    color = color,
)

/** Planner colours and type; follows the system's dark theme unless [darkTheme] says otherwise. */
@Composable
fun PlannerTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val palette = if (darkTheme) DarkPalette else LightPalette
    // set during composition so this very frame is drawn with the right colours
    if (PlannerColors.palette !== palette) PlannerColors.palette = palette
    val scheme = if (darkTheme) darkColorScheme() else lightColorScheme()
    MaterialTheme(
        colorScheme = scheme.copy(
            primary = palette.primary,
            onPrimary = palette.onPrimary,
            primaryContainer = palette.primaryContainer,
            onPrimaryContainer = palette.ink,
            secondary = palette.sun,
            background = palette.page,
            onBackground = palette.ink,
            surface = palette.surface,
            onSurface = palette.ink,
            surfaceVariant = palette.surfaceSoft,
            onSurfaceVariant = palette.inkMuted,
            outline = palette.outline,
            outlineVariant = palette.outline,
            surfaceContainer = palette.surface,
            surfaceContainerLow = palette.surface,
            surfaceContainerHigh = palette.surface,
            surfaceContainerLowest = palette.surface,
            surfaceContainerHighest = palette.surfaceSoft,
            error = palette.bad,
        ),
        typography = remember(palette) { plannerTypography(palette.ink, palette.inkMuted) },
        content = content,
    )
}

@PreviewLightDark
@Composable
private fun PlannerThemePreview() {
    PlannerPreview {
        CompositionLocalProvider(LocalContentColor provides PlannerColors.ink) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val type = MaterialTheme.typography
                listOf(
                    "Display medium" to type.displayMedium,
                    "Display small" to type.displaySmall,
                    "Headline large" to type.headlineLarge,
                    "Headline medium" to type.headlineMedium,
                    "Headline small" to type.headlineSmall,
                    "Title large" to type.titleLarge,
                    "Title medium" to type.titleMedium,
                    "Title small" to type.titleSmall,
                    "Body large" to type.bodyLarge,
                    "Body medium" to type.bodyMedium,
                    "Body small" to type.bodySmall,
                    "Label large" to type.labelLarge,
                    "Label medium" to type.labelMedium,
                    "Label small" to type.labelSmall,
                    "EYEBROW" to PlannerType.eyebrow,
                ).forEach { (name, style) -> Text(name, style = style) }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        PlannerColors.action,
                        PlannerColors.primary,
                        PlannerColors.sun,
                        PlannerColors.warn,
                        PlannerColors.bad,
                        PlannerColors.valley,
                        PlannerColors.summit,
                        PlannerColors.easy,
                        PlannerColors.intermediate,
                        PlannerColors.difficult,
                    ).forEach { Box(Modifier.size(24.dp).clip(CircleShape).background(it)) }
                }
            }
        }
    }
}
