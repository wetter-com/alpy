package com.wetter.ski.feature.planner.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Moodboard version 3 "Real imaginations · neutral ski colours". */
object PlannerColors {
    val primary = Color(0xFF17233D)          // navy: buttons, selected chips and tabs
    val primaryDark = Color(0xFF0F1829)
    val primaryContainer = Color(0xFFE7EBF2) // selected nav item, neutral pills
    val accent = Color(0xFF2E5597)           // lift progress, summit line, wind bars
    val ink = Color(0xFF17233D)
    val inkMuted = Color(0xFF4A566A)
    val inkFaint = Color(0xFF8A94A6)
    val surface = Color(0xFFFFFFFF)
    val surfaceSoft = Color(0xFFF2F5F9)
    val page = Color(0xFFEEF2F7)
    val outline = Color(0xFFE2E7EF)
    val skyTop = Color(0xFFE4EAF2)
    val skyBottom = Color(0xFFEEF2F7)
    val warmTint = Color(0xFFFFF4E6)          // the warm glow at the top-left of cards
    val sun = Color(0xFFF2B84B)
    val sunSoft = Color(0xFFFFF1D6)
    val sunInk = Color(0xFF6E4A08)
    val eyebrow = Color(0xFF7C4A07)
    val warn = Color(0xFFA9530F)
    val warnSoft = Color(0xFFFBEBDD)
    val warnInk = Color(0xFF9C4A0D)
    val good = Color(0xFF1E8A57)
    val goodSoft = Color(0xFFE7EBF2)
    val bad = Color(0xFFB4372E)
    val badSoft = Color(0xFFFBE4E1)
    val snow = Color(0xFF243A63)
    val cloud = Color(0xFFD7DFEA)
    val valley = Color(0xFF6FA7E2)
    val summit = Color(0xFF23417A)
    val overLimit = Color(0xFF9C4A12)
    val easy = Color(0xFF2E6FD8)
    val intermediate = Color(0xFFD9412F)
    val difficult = Color(0xFF17233D)
}

val PlannerTypography = Typography(
    displaySmall = TextStyle(fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.6).sp, color = PlannerColors.ink),
    headlineMedium = TextStyle(fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp, color = PlannerColors.ink),
    headlineSmall = TextStyle(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.4).sp, color = PlannerColors.ink),
    titleLarge = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold, color = PlannerColors.ink),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold, color = PlannerColors.ink),
    titleSmall = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold, color = PlannerColors.ink),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, color = PlannerColors.ink),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, color = PlannerColors.ink),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, color = PlannerColors.inkMuted),
    labelLarge = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp),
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
