@file:Suppress("MagicNumber")

package com.wetter.ski.feature.planner.designsystem

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * One set of planner colours, picked from the Alpy design system (Figma "Design-System", collection Color). The
 * comment on each value names its Alpy role; [LightPalette] and [DarkPalette] are its Light and Dark modes.
 */
@Suppress("LongParameterList")
class PlannerPalette(
    val isDark: Boolean,
    val primary: Color,
    val primaryDark: Color,
    val primaryContainer: Color,
    val accent: Color,
    val action: Color,
    val onAction: Color,
    val ink: Color,
    val inkMuted: Color,
    val inkFaint: Color,
    val surface: Color,
    val surfaceSoft: Color,
    val surfaceFloat: Color,
    val outlineFloat: Color,
    val shadowFloat: Color,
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
    val onBadSoft: Color,
    val errorText: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val snow: Color,
    val cloud: Color,
    val valley: Color,
    val summit: Color,
    val overLimit: Color,
    val easy: Color,
    val intermediate: Color,
    val difficult: Color,
    val barShadowAmbient: Color,
    val barShadowSpot: Color,
    val bestMatchGlow: Color,
    val livecamBackdrop: Color,
    val liveBadge: Color,
    val mapButton: Color,
    val onPrimary: Color,
    val cardBorder: Color,
    val glass: Color,
    val chartFillTop: Color,
    val chartFillBottom: Color,
    val chartChip: Color,
    val photoScrim: Color,
)

/** Alpy Light. */
val LightPalette = with(AlpyPrimitives) {
    PlannerPalette(
        isDark = false,
        primary = slate700, // secondary: selected chips, tabs and toggles are neutral
        primaryDark = slate900, // onSurface
        primaryContainer = slate200, // secondaryContainer: selected filter chips, neutral pills
        accent = blue500, // primary: lift progress, summit line, wind bars
        action = blue500, // primary: the one main action per screen
        onAction = slate0, // onPrimary
        ink = slate900, // onSurface
        inkMuted = slate600, // onSurfaceVariant
        inkFaint = slate400, // outline
        surface = slate0, // surfaceContainerLowest: cards
        surfaceSoft = slate100, // surfaceContainerLow
        surfaceFloat = white93, // surfaceFloat: cards that float on the screen
        outlineFloat = white95, // outlineFloat
        shadowFloat = blue12, // shadowFloat (Elevation/Float)
        page = slate50, // surface, background
        outline = ink14, // outlineVariant: dividers and hairlines
        skyTop = slate150, // surfaceContainer
        warmTint = sun100, // tertiaryContainer: the warm glow at the top-left of cards
        coolTint = ice100, // ice: and the cool one at the bottom-right
        sun = sun300, // sun
        sunSoft = sun100, // tertiaryContainer
        sunInk = sun900, // onTertiaryContainer
        eyebrow = blue600, // eyebrow
        warn = amber700, // caution
        warnSoft = amber50, // cautionContainer
        warnInk = amber700, // onCautionContainer
        bad = red700, // error
        badSoft = red50, // errorContainer
        onBadSoft = red800, // onErrorContainer
        errorText = red750, // errorText: status words in red on surface, 7:1 or more
        successContainer = green50, // successContainer
        onSuccessContainer = green700, // onSuccessContainer
        snow = Color(0xFF243A63),
        cloud = Color(0xFFD7DFEA),
        valley = chartValley, // chart/valley
        summit = chartSummit, // chart/summit
        overLimit = red700, // error
        easy = pisteBlue, // piste/blue
        intermediate = pisteRed, // piste/red
        difficult = pisteBlack, // piste/black
        barShadowAmbient = elevationBarAmbient, // Elevation/3
        barShadowSpot = elevationBarSpot,
        bestMatchGlow = sun100, // tertiaryContainer
        livecamBackdrop = Color(0xFF1B2333),
        liveBadge = Color(0xFFE0343B),
        mapButton = white95, // surfaceContainerLowest at 95 %
        onPrimary = slate0, // onSecondary: text and icons on selected chips
        cardBorder = slate0, // hairline around cards
        glass = slate0, // frosted glass tint (used with alpha)
        chartFillTop = Color(0xFFE6F0FA), // chart backgrounds
        chartFillBottom = Color(0xFFD5E5F6),
        chartChip = Color(0xFFE4EFF8),
        photoScrim = Color(0x00000000), // dims the header photos in the dark theme
    )
}

/** Alpy Dark (still a draft in the design system). */
val DarkPalette = with(AlpyPrimitives) {
    PlannerPalette(
        isDark = true,
        primary = frost200,
        primaryDark = frost100,
        primaryContainer = night700,
        accent = blue300,
        action = blue300,
        onAction = slate900,
        ink = frost100,
        inkMuted = frost300,
        inkFaint = frost400,
        surface = night800,
        surfaceSoft = night850,
        surfaceFloat = night93,
        outlineFloat = white8,
        shadowFloat = black40,
        page = night900,
        outline = white16,
        skyTop = night750,
        warmTint = sun900,
        coolTint = ice900,
        sun = sun400,
        sunSoft = sun900,
        sunInk = sun100,
        eyebrow = blue200,
        warn = amber300,
        warnSoft = amber900,
        warnInk = amber300,
        bad = red300,
        badSoft = red900,
        onBadSoft = red100,
        errorText = red200,
        successContainer = green900,
        onSuccessContainer = green300,
        snow = Color(0xFFCFE0F7),
        cloud = Color(0xFF8E9DB3),
        valley = chartValleyDark,
        summit = chartSummitDark,
        overLimit = red300,
        easy = pisteBlue,
        intermediate = pisteRed,
        difficult = pisteBlack,
        barShadowAmbient = Color(0x44000000),
        barShadowSpot = Color(0x55000000),
        bestMatchGlow = sun900,
        livecamBackdrop = Color(0xFF0B111C),
        liveBadge = Color(0xFFE0343B),
        mapButton = night95,
        onPrimary = slate900,
        cardBorder = Color(0x14FFFFFF),
        glass = night800,
        chartFillTop = Color(0xFF22324C),
        chartFillBottom = Color(0xFF1B2940),
        chartChip = Color(0xFF263650),
        photoScrim = Color(0x66000000),
    )
}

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
    val action: Color get() = palette.action
    val onAction: Color get() = palette.onAction
    val ink: Color get() = palette.ink
    val inkMuted: Color get() = palette.inkMuted
    val inkFaint: Color get() = palette.inkFaint
    val surface: Color get() = palette.surface
    val surfaceSoft: Color get() = palette.surfaceSoft
    val surfaceFloat: Color get() = palette.surfaceFloat
    val outlineFloat: Color get() = palette.outlineFloat
    val shadowFloat: Color get() = palette.shadowFloat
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
    val onBadSoft: Color get() = palette.onBadSoft
    val errorText: Color get() = palette.errorText
    val successContainer: Color get() = palette.successContainer
    val onSuccessContainer: Color get() = palette.onSuccessContainer
    val snow: Color get() = palette.snow
    val cloud: Color get() = palette.cloud
    val valley: Color get() = palette.valley
    val summit: Color get() = palette.summit
    val overLimit: Color get() = palette.overLimit
    val easy: Color get() = palette.easy
    val intermediate: Color get() = palette.intermediate
    val difficult: Color get() = palette.difficult
    val barShadowAmbient: Color get() = palette.barShadowAmbient
    val barShadowSpot: Color get() = palette.barShadowSpot
    val bestMatchGlow: Color get() = palette.bestMatchGlow
    val livecamBackdrop: Color get() = palette.livecamBackdrop
    val liveBadge: Color get() = palette.liveBadge
    val mapButton: Color get() = palette.mapButton
    val onPrimary: Color get() = palette.onPrimary
    val cardBorder: Color get() = palette.cardBorder
    val glass: Color get() = palette.glass
    val chartFillTop: Color get() = palette.chartFillTop
    val chartFillBottom: Color get() = palette.chartFillBottom
    val chartChip: Color get() = palette.chartChip
    val photoScrim: Color get() = palette.photoScrim
}
