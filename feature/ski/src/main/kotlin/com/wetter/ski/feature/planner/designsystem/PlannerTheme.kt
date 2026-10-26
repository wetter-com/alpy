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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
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

/** Alpy colour roles under their Material 3 names (Figma collection Color, mode Light). */
private val AlpyLightScheme = with(AlpyPrimitives) {
    lightColorScheme(
        primary = blue500,
        onPrimary = slate0,
        primaryContainer = blue100,
        onPrimaryContainer = blue800,
        inversePrimary = blue300,
        secondary = slate700,
        onSecondary = slate0,
        secondaryContainer = slate200,
        onSecondaryContainer = slate900,
        tertiary = sun700,
        onTertiary = slate0,
        tertiaryContainer = sun100,
        onTertiaryContainer = sun900,
        background = slate50,
        onBackground = slate900,
        surface = slate50,
        onSurface = slate900,
        surfaceVariant = slate300,
        onSurfaceVariant = slate600,
        surfaceTint = blue500,
        inverseSurface = slate900,
        inverseOnSurface = slate0,
        error = rust800,
        onError = slate0,
        errorContainer = rust50,
        onErrorContainer = rust800,
        outline = slate400,
        outlineVariant = ink14,
        scrim = ink40,
        surfaceBright = slate0,
        surfaceDim = slate200,
        surfaceContainer = slate150,
        surfaceContainerHigh = slate200,
        surfaceContainerHighest = slate300,
        surfaceContainerLow = slate100,
        surfaceContainerLowest = slate0,
        primaryFixed = blue100,
        primaryFixedDim = blue200,
        onPrimaryFixed = blue800,
        onPrimaryFixedVariant = blue700,
        secondaryFixed = slate200,
        secondaryFixedDim = slate300,
        onSecondaryFixed = slate900,
        onSecondaryFixedVariant = slate700,
        tertiaryFixed = sun100,
        tertiaryFixedDim = sun200,
        onTertiaryFixed = sun900,
        onTertiaryFixedVariant = sun700,
    )
}

/** Alpy colour roles under their Material 3 names (Figma collection Color, mode Dark). */
private val AlpyDarkScheme = with(AlpyPrimitives) {
    darkColorScheme(
        primary = blue300,
        onPrimary = slate900,
        primaryContainer = blue700,
        onPrimaryContainer = blue100,
        inversePrimary = blue500,
        secondary = frost200,
        onSecondary = slate900,
        secondaryContainer = night700,
        onSecondaryContainer = frost100,
        tertiary = sun300,
        onTertiary = sun900,
        tertiaryContainer = sun900,
        onTertiaryContainer = sun100,
        background = night900,
        onBackground = frost100,
        surface = night900,
        onSurface = frost100,
        surfaceVariant = night600,
        onSurfaceVariant = frost300,
        surfaceTint = blue300,
        inverseSurface = frost100,
        inverseOnSurface = slate900,
        error = rust300,
        onError = rust900,
        errorContainer = rust900,
        onErrorContainer = rust300,
        outline = frost400,
        outlineVariant = white16,
        scrim = black60,
        surfaceBright = night700,
        surfaceDim = night950,
        surfaceContainer = night750,
        surfaceContainerHigh = night700,
        surfaceContainerHighest = night600,
        surfaceContainerLow = night850,
        surfaceContainerLowest = night800,
        primaryFixed = blue100,
        primaryFixedDim = blue200,
        onPrimaryFixed = blue800,
        onPrimaryFixedVariant = blue700,
        secondaryFixed = slate200,
        secondaryFixedDim = slate300,
        onSecondaryFixed = slate900,
        onSecondaryFixedVariant = slate700,
        tertiaryFixed = sun100,
        tertiaryFixedDim = sun200,
        onTertiaryFixed = sun900,
        onTertiaryFixedVariant = sun700,
    )
}

/** Alpy shape scale (Figma Dimensions, Shape/extraSmall to Shape/extraLarge). */
private val AlpyShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/** Planner colours, type and shapes; follows the system's dark theme unless [darkTheme] says otherwise. */
@Composable
fun PlannerTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val palette = if (darkTheme) DarkPalette else LightPalette
    // set during composition so this very frame is drawn with the right colours
    if (PlannerColors.palette !== palette) PlannerColors.palette = palette
    MaterialTheme(
        colorScheme = if (darkTheme) AlpyDarkScheme else AlpyLightScheme,
        typography = remember(palette) { plannerTypography(palette.ink, palette.inkMuted) },
        shapes = AlpyShapes,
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
