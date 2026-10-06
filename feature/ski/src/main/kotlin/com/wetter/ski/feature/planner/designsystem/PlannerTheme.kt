package com.wetter.ski.feature.planner.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Moodboard version 2 "Clean illustration · vibrant ski colours". */
object PlannerColors {
    val primary = Color(0xFF2867D6)
    val primaryDark = Color(0xFF1B4FAE)
    val primaryContainer = Color(0xFFDCE8FB)
    val ink = Color(0xFF14213D)
    val inkMuted = Color(0xFF5B6B82)
    val inkFaint = Color(0xFF8D9AAD)
    val surface = Color(0xFFFFFFFF)
    val surfaceSoft = Color(0xFFF3F7FC)
    val outline = Color(0xFFE1E8F2)
    val skyTop = Color(0xFFDDEBFA)
    val skyBottom = Color(0xFFF6F9FD)
    val sun = Color(0xFFF6B73C)
    val sunSoft = Color(0xFFFFF3D9)
    val sunInk = Color(0xFF8A5A00)
    val eyebrow = Color(0xFFC07812)
    val warn = Color(0xFFE5822F)
    val warnSoft = Color(0xFFFFF0E3)
    val warnInk = Color(0xFFB45A14)
    val good = Color(0xFF1E9A60)
    val goodSoft = Color(0xFFE2F5EB)
    val bad = Color(0xFFD64545)
    val badSoft = Color(0xFFFCE6E6)
    val snow = Color(0xFF9CC4F0)
    val cloud = Color(0xFFC9D5E3)
    val valley = Color(0xFF7FB2EC)
    val summit = Color(0xFF2867D6)
    val easy = Color(0xFF3B8BEB)
    val intermediate = Color(0xFFE0453A)
    val difficult = Color(0xFF1B2333)
}

val PlannerTypography = Typography(
    displaySmall = TextStyle(fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, color = PlannerColors.ink),
    headlineMedium = TextStyle(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold, color = PlannerColors.ink),
    headlineSmall = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold, color = PlannerColors.ink),
    titleLarge = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold, color = PlannerColors.ink),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold, color = PlannerColors.ink),
    titleSmall = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold, color = PlannerColors.ink),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, color = PlannerColors.ink),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, color = PlannerColors.ink),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, color = PlannerColors.inkMuted),
    labelLarge = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp),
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
            background = PlannerColors.skyBottom,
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
