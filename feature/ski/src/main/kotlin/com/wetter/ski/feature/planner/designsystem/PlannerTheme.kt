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

/** Planner type scale; text takes the palette's ink. */
private fun plannerTypography(ink: Color, inkMuted: Color) = Typography(
    displaySmall = TextStyle(
        fontSize = 32.sp,
        lineHeight = 38.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.6).sp,
        color = ink
    ),
    headlineMedium = TextStyle(
        fontSize = 30.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.5).sp,
        color = ink
    ),
    headlineSmall = TextStyle(
        fontSize = 26.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.4).sp,
        color = ink
    ),
    titleLarge = TextStyle(
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.ExtraBold,
        color = ink
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Bold,
        color = ink
    ),
    titleSmall = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
        color = ink
    ),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, color = ink),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, color = ink),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, color = inkMuted),
    labelLarge = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 1.1.sp
    ),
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
                    "Display small" to type.displaySmall,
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
                    "LABEL SMALL" to type.labelSmall,
                ).forEach { (name, style) -> Text(name, style = style) }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        PlannerColors.primary,
                        PlannerColors.accent,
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
