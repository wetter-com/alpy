@file:Suppress("MagicNumber")

package com.wetter.ski.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * wetter.com colour tokens, ported 1:1 from `app/common/global.colors.scss`
 * (`--wcom-c-*-light` / `--wcom-c-*-dark`). Access via [SkiTheme.colors].
 */
@Immutable
data class SkiColors(
    val surface: Color,
    val surfaceVariant: Color,
    val onSurfaceContainer: Color,
    val onPrimarySecondary: Color,
    val onSurfaceVariant: Color,
    val primary: Color,
    val primaryContainer: Color,
    val secondary: Color,
    val secondaryContainer: Color,
    val tertiary: Color,
    val tertiaryContainer: Color,
    val outline: Color,
    val outlineVariant: Color,
    val outlineVariant2: Color,
    val error: Color,
    val errorContainer: Color,
    val success: Color,
    val successContainer: Color,
    val favourableContainer: Color,
    val onFavourableContainer: Color,
    val tolerableContainer: Color,
    val onTolerableContainer: Color,
    val difficultContainer: Color,
    val onDifficultContainer: Color,
    val dangerContainer: Color,
    val onDangerContainer: Color,
    val extremeContainer: Color,
    val featureBlue: Color,
    val isDark: Boolean,
) {
    /** Slope difficulty colours used by slope bars and lists (fixed, not themed). */
    val slopeBlue: Color get() = SlopeColors.blue
    val slopeRed: Color get() = SlopeColors.red
    val slopeBlack: Color get() = SlopeColors.black
    val slopeSkiroute: Color get() = SlopeColors.skiroute
}

object SlopeColors {
    val blue = Color(0xFF398FF9)
    val red = Color(0xFFE0343B)
    val black = Color(0xFF27313F)
    val skiroute = Color(0xFFF59E0B)
}

val LightSkiColors = SkiColors(
    surface = Color(0xFFFBFCFE),
    surfaceVariant = Color(0xFFEFF3F9),
    onSurfaceContainer = Color(0xFF27313F),
    onPrimarySecondary = Color(0xFFFFFFFF),
    onSurfaceVariant = Color(0xFF5A6472),
    primary = Color(0xFF054798),
    primaryContainer = Color(0xFFCEE3FD),
    secondary = Color(0xFF398FF9),
    secondaryContainer = Color(0xFFD9E3F0),
    tertiary = Color(0xFFFBBB21),
    tertiaryContainer = Color(0xFFFEEFCD),
    outline = Color(0xFF8F97A3),
    outlineVariant = Color(0xFFC4CAD4),
    outlineVariant2 = Color(0xFFE3E7ED),
    error = Color(0xFFBA1A3A),
    errorContainer = Color(0xFFFDCED7),
    success = Color(0xFF23A966),
    successContainer = Color(0xFFD5F6E5),
    favourableContainer = Color(0xFFA6E99C),
    onFavourableContainer = Color(0xFF2D6B24),
    tolerableContainer = Color(0xFFFAD000),
    onTolerableContainer = Color(0xFF645A2B),
    difficultContainer = Color(0xFFFBA566),
    onDifficultContainer = Color(0xFF623818),
    dangerContainer = Color(0xFFED6E72),
    onDangerContainer = Color(0xFF451718),
    extremeContainer = Color(0xFFCE5061),
    featureBlue = Color(0xFFDFF2FD),
    isDark = false,
)

val DarkSkiColors = SkiColors(
    surface = Color(0xFF14181F),
    surfaceVariant = Color(0xFF1E252F),
    onSurfaceContainer = Color(0xFFEFF2F5),
    onPrimarySecondary = Color(0xFF27313F),
    onSurfaceVariant = Color(0xFFA9B1BC),
    primary = Color(0xFF9CC7FC),
    primaryContainer = Color(0xFF054798),
    secondary = Color(0xFF398FF9),
    secondaryContainer = Color(0xFF3A495D),
    tertiary = Color(0xFFFDE09B),
    tertiaryContainer = Color(0xFF966B03),
    outline = Color(0xFF737D8C),
    outlineVariant = Color(0xFF5A6472),
    outlineVariant2 = Color(0xFF404A59),
    error = Color(0xFFFD9BAE),
    errorContainer = Color(0xFF96031F),
    success = Color(0xFFA5F3CC),
    successContainer = Color(0xFF1B7E4B),
    favourableContainer = Color(0xFFC3F7BB),
    onFavourableContainer = Color(0xFF2D6B24),
    tolerableContainer = Color(0xFFFFDF3D),
    onTolerableContainer = Color(0xFF645A2B),
    difficultContainer = Color(0xFFFCAA6E),
    onDifficultContainer = Color(0xFF623818),
    dangerContainer = Color(0xFFF37C80),
    onDangerContainer = Color(0xFF451718),
    extremeContainer = Color(0xFFDE4F62),
    featureBlue = Color(0xFF313944),
    isDark = true,
)

internal val LocalSkiColors = staticCompositionLocalOf { LightSkiColors }
