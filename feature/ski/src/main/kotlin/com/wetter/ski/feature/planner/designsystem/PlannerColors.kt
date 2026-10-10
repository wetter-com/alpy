@file:Suppress("MagicNumber")

package com.wetter.ski.feature.planner.designsystem

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/** One set of planner colours; [LightPalette] is moodboard version 3, [DarkPalette] its night version. */
@Suppress("LongParameterList")
class PlannerPalette(
    val isDark: Boolean,
    val primary: Color,
    val primaryDark: Color,
    val primaryContainer: Color,
    val accent: Color,
    val ink: Color,
    val inkMuted: Color,
    val inkFaint: Color,
    val surface: Color,
    val surfaceSoft: Color,
    val page: Color,
    val outline: Color,
    val skyTop: Color,
    val warmTint: Color,
    val coolTint: Color,
    val sun: Color,
    val sunSoft: Color,
    val sunInk: Color,
    val eyebrow: Color,
    val warn: Color,
    val warnSoft: Color,
    val warnInk: Color,
    val bad: Color,
    val badSoft: Color,
    val snow: Color,
    val cloud: Color,
    val valley: Color,
    val summit: Color,
    val overLimit: Color,
    val easy: Color,
    val intermediate: Color,
    val difficult: Color,
    val shadowAmbient: Color,
    val shadowSpot: Color,
    val buttonShadow: Color,
    val barShadowAmbient: Color,
    val barShadowSpot: Color,
    val warnBorder: Color,
    val bestMatchGlow: Color,
    val livecamBackdrop: Color,
    val liveBadge: Color,
    val mapButton: Color,
    val markSkyTop: Color,
    val markSun: Color,
    val markMountain: Color,
    val markShade: Color,
    val onPrimary: Color,
    val cardBorder: Color,
    val glass: Color,
    val chartFillTop: Color,
    val chartFillBottom: Color,
    val chartChip: Color,
    val photoScrim: Color,
)

/** Moodboard version 3 "Real imaginations · neutral ski colours". */
val LightPalette = PlannerPalette(
    isDark = false,
    primary = Color(0xFF17233D), // navy: buttons, selected chips and tabs
    primaryDark = Color(0xFF0F1829),
    primaryContainer = Color(0xFFE7EBF2), // selected nav item, neutral pills
    accent = Color(0xFF2E5597), // lift progress, summit line, wind bars
    ink = Color(0xFF17233D),
    inkMuted = Color(0xFF4A566A),
    inkFaint = Color(0xFF8A94A6),
    surface = Color(0xFFFFFFFF),
    surfaceSoft = Color(0xFFF2F5F9),
    page = Color(0xFFEEF2F7),
    outline = Color(0xFFE2E7EF),
    skyTop = Color(0xFFE4EAF2),
    warmTint = Color(0xFFFFF4E6), // the warm glow at the top-left of cards
    coolTint = Color(0xFFEAF1FA), // and the cool one at the bottom-right
    sun = Color(0xFFF2B84B),
    sunSoft = Color(0xFFFFF1D6),
    sunInk = Color(0xFF6E4A08),
    eyebrow = Color(0xFF7C4A07),
    warn = Color(0xFFA9530F),
    warnSoft = Color(0xFFFBEBDD),
    warnInk = Color(0xFF9C4A0D),
    bad = Color(0xFFB4372E),
    badSoft = Color(0xFFFBE4E1),
    snow = Color(0xFF243A63),
    cloud = Color(0xFFD7DFEA),
    valley = Color(0xFF6FA7E2),
    summit = Color(0xFF23417A),
    overLimit = Color(0xFF9C4A12),
    easy = Color(0xFF2E6FD8),
    intermediate = Color(0xFFD9412F),
    difficult = Color(0xFF17233D), // shadows, borders and badges
    shadowAmbient = Color(0x14223A66),
    shadowSpot = Color(0x1A223A66),
    buttonShadow = Color(0x33223A66),
    barShadowAmbient = Color(0x22223A66),
    barShadowSpot = Color(0x2A223A66),
    warnBorder = Color(0xFFEBC9A9),
    bestMatchGlow = Color(0xFFFFF0DA),
    livecamBackdrop = Color(0xFF1B2333),
    liveBadge = Color(0xFFE0343B),
    mapButton = Color(0xF2FFFFFF), // app mark
    markSkyTop = Color(0xFF3B5A8C),
    markSun = Color(0xFFF6C35B),
    markMountain = Color(0xFFF2D49B),
    markShade = Color(0xFFC9DBF0),
    onPrimary = Color(0xFFFFFFFF), // text and icons on primary buttons and selected chips
    cardBorder = Color(0xFFFFFFFF), // hairline around cards
    glass = Color(0xFFFFFFFF), // frosted glass tint (used with alpha)
    chartFillTop = Color(0xFFE6F0FA), // chart backgrounds
    chartFillBottom = Color(0xFFD5E5F6),
    chartChip = Color(0xFFE4EFF8),
    photoScrim = Color(0x00000000), // dims the header photos in the dark theme
)

/** Night version: navy page, ice-white primary, the same warm and cool accents a little brighter. */
val DarkPalette = PlannerPalette(
    isDark = true,
    primary = Color(0xFFE9EEF6),
    primaryDark = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF27344B),
    accent = Color(0xFF86A9E6),
    ink = Color(0xFFEEF2F8),
    inkMuted = Color(0xFFA8B3C5),
    inkFaint = Color(0xFF717E94),
    surface = Color(0xFF1A2436),
    surfaceSoft = Color(0xFF212D42),
    page = Color(0xFF0E1522),
    outline = Color(0xFF2C3A52),
    skyTop = Color(0xFF131C2C),
    warmTint = Color(0xFF2A2721),
    coolTint = Color(0xFF1B283E),
    sun = Color(0xFFF2B84B),
    sunSoft = Color(0xFF3A3121),
    sunInk = Color(0xFFF6D28A),
    eyebrow = Color(0xFFE8B56C),
    warn = Color(0xFFE89B5A),
    warnSoft = Color(0xFF3A2B1F),
    warnInk = Color(0xFFF0B07A),
    bad = Color(0xFFF07A70),
    badSoft = Color(0xFF3D2326),
    snow = Color(0xFFCFE0F7),
    cloud = Color(0xFF8E9DB3),
    valley = Color(0xFF6FA7E2),
    summit = Color(0xFF9DB8E8),
    overLimit = Color(0xFFF0A060),
    easy = Color(0xFF5B9BF0),
    intermediate = Color(0xFFF0675A),
    difficult = Color(0xFFE9EEF6),
    shadowAmbient = Color(0x33000000),
    shadowSpot = Color(0x40000000),
    buttonShadow = Color(0x55000000),
    barShadowAmbient = Color(0x44000000),
    barShadowSpot = Color(0x55000000),
    warnBorder = Color(0xFF6B4A2E),
    bestMatchGlow = Color(0xFF3A3121),
    livecamBackdrop = Color(0xFF0B111C),
    liveBadge = Color(0xFFE0343B),
    mapButton = Color(0xF21A2436),
    markSkyTop = Color(0xFF3B5A8C),
    markSun = Color(0xFFF6C35B),
    markMountain = Color(0xFFF2D49B),
    markShade = Color(0xFFC9DBF0),
    onPrimary = Color(0xFF0F1829),
    cardBorder = Color(0x14FFFFFF),
    glass = Color(0xFF1A2436),
    chartFillTop = Color(0xFF22324C),
    chartFillBottom = Color(0xFF1B2940),
    chartChip = Color(0xFF263650),
    photoScrim = Color(0x66000000),
)

/**
 * The current planner colours. [PlannerTheme] sets the palette from the system setting; reads are snapshot state,
 * so everything drawn with these colours follows a theme switch.
 */
@Suppress("TooManyFunctions")
object PlannerColors {
    internal var palette by mutableStateOf(LightPalette)

    val isDark: Boolean get() = palette.isDark
    val primary: Color get() = palette.primary
    val primaryDark: Color get() = palette.primaryDark
    val primaryContainer: Color get() = palette.primaryContainer
    val accent: Color get() = palette.accent
    val ink: Color get() = palette.ink
    val inkMuted: Color get() = palette.inkMuted
    val inkFaint: Color get() = palette.inkFaint
    val surface: Color get() = palette.surface
    val surfaceSoft: Color get() = palette.surfaceSoft
    val page: Color get() = palette.page
    val outline: Color get() = palette.outline
    val skyTop: Color get() = palette.skyTop
    val warmTint: Color get() = palette.warmTint
    val coolTint: Color get() = palette.coolTint
    val sun: Color get() = palette.sun
    val sunSoft: Color get() = palette.sunSoft
    val sunInk: Color get() = palette.sunInk
    val eyebrow: Color get() = palette.eyebrow
    val warn: Color get() = palette.warn
    val warnSoft: Color get() = palette.warnSoft
    val warnInk: Color get() = palette.warnInk
    val bad: Color get() = palette.bad
    val badSoft: Color get() = palette.badSoft
    val snow: Color get() = palette.snow
    val cloud: Color get() = palette.cloud
    val valley: Color get() = palette.valley
    val summit: Color get() = palette.summit
    val overLimit: Color get() = palette.overLimit
    val easy: Color get() = palette.easy
    val intermediate: Color get() = palette.intermediate
    val difficult: Color get() = palette.difficult
    val shadowAmbient: Color get() = palette.shadowAmbient
    val shadowSpot: Color get() = palette.shadowSpot
    val buttonShadow: Color get() = palette.buttonShadow
    val barShadowAmbient: Color get() = palette.barShadowAmbient
    val barShadowSpot: Color get() = palette.barShadowSpot
    val warnBorder: Color get() = palette.warnBorder
    val bestMatchGlow: Color get() = palette.bestMatchGlow
    val livecamBackdrop: Color get() = palette.livecamBackdrop
    val liveBadge: Color get() = palette.liveBadge
    val mapButton: Color get() = palette.mapButton
    val markSkyTop: Color get() = palette.markSkyTop
    val markSun: Color get() = palette.markSun
    val markMountain: Color get() = palette.markMountain
    val markShade: Color get() = palette.markShade
    val onPrimary: Color get() = palette.onPrimary
    val cardBorder: Color get() = palette.cardBorder
    val glass: Color get() = palette.glass
    val chartFillTop: Color get() = palette.chartFillTop
    val chartFillBottom: Color get() = palette.chartFillBottom
    val chartChip: Color get() = palette.chartChip
    val photoScrim: Color get() = palette.photoScrim
}
