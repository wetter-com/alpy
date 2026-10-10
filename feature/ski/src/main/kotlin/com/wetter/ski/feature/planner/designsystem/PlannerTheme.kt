@file:Suppress("MagicNumber")

package com.wetter.ski.feature.planner.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val PlannerTypography = Typography(
    displaySmall = TextStyle(
        fontSize = 32.sp,
        lineHeight = 38.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.6).sp,
        color = PlannerColors.ink
    ),
    headlineMedium = TextStyle(
        fontSize = 30.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.5).sp,
        color = PlannerColors.ink
    ),
    headlineSmall = TextStyle(
        fontSize = 26.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.4).sp,
        color = PlannerColors.ink
    ),
    titleLarge = TextStyle(
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.ExtraBold,
        color = PlannerColors.ink
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Bold,
        color = PlannerColors.ink
    ),
    titleSmall = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
        color = PlannerColors.ink
    ),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, color = PlannerColors.ink),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, color = PlannerColors.ink),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, color = PlannerColors.inkMuted),
    labelLarge = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 1.1.sp
    ),
)

@Composable
fun PlannerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = PlannerColors.primary,
            onPrimary = Color.White,
            primaryContainer = PlannerColors.primaryContainer,
            onPrimaryContainer = PlannerColors.ink,
            secondary = PlannerColors.sun,
            background = PlannerColors.page,
            onBackground = PlannerColors.ink,
            surface = PlannerColors.surface,
            onSurface = PlannerColors.ink,
            surfaceVariant = PlannerColors.surfaceSoft,
            onSurfaceVariant = PlannerColors.inkMuted,
            outline = PlannerColors.outline,
            outlineVariant = PlannerColors.outline,
            surfaceContainer = PlannerColors.surface,
            surfaceContainerLow = PlannerColors.surface,
            surfaceContainerHigh = PlannerColors.surface,
            error = PlannerColors.bad,
        ),
        typography = PlannerTypography,
        content = content,
    )
}
