package com.wetter.ski.feature.alpy.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.core.view.WindowCompat

/**
 * The Alpy design system (handoff `design/alpy/`, design system 0.3.4) for Compose: Material 3 roles in
 * [MaterialTheme], Alpy-only roles, text styles, elevation and dimens in [AlpyTheme]. Light is the default; Dark
 * values are a draft.
 */
@Composable
fun AlpyTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (darkTheme) AlpyDarkColors else AlpyLightColors
    val typography = remember { alpyTypography(AlpyFontFamily) }
    val elevation = remember(colors) { alpyElevation(colors) }
    CompositionLocalProvider(
        LocalAlpyColors provides colors,
        LocalAlpyTypography provides typography,
        LocalAlpyElevation provides elevation,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) AlpyDarkScheme else AlpyLightScheme,
            typography = remember(typography) { alpyMaterialTypography(typography) },
            shapes = AlpyMaterialShapes,
            content = content,
        )
    }
}

object AlpyTheme {
    val colors: AlpyColors
        @Composable @ReadOnlyComposable
        get() = LocalAlpyColors.current
    val typography: AlpyTypography
        @Composable @ReadOnlyComposable
        get() = LocalAlpyTypography.current
    val elevation: AlpyElevation
        @Composable @ReadOnlyComposable
        get() = LocalAlpyElevation.current
    val dimens: AlpyDimens get() = AlpyDimens
    val shapes: AlpyShapes get() = AlpyShapes
}

/** The M3 shape scale plus the Alpy steps between (largeIncreased 20, extraLargeIncreased 32). */
object AlpyShapes {
    val extraExtraSmall = RoundedCornerShape(AlpyCorners.extraExtraSmall)
    val extraSmall = RoundedCornerShape(AlpyCorners.extraSmall)
    val small = RoundedCornerShape(AlpyCorners.small)
    val medium = RoundedCornerShape(AlpyCorners.medium)
    val large = RoundedCornerShape(AlpyCorners.large)
    val largeIncreased = RoundedCornerShape(AlpyCorners.largeIncreased)
    val extraLarge = RoundedCornerShape(AlpyCorners.extraLarge)
    val extraLargeIncreased = RoundedCornerShape(AlpyCorners.extraLargeIncreased)
    val extraExtraLarge = RoundedCornerShape(AlpyCorners.extraExtraLarge)
    val full = RoundedCornerShape(percent = 50)
}

private val AlpyMaterialShapes = Shapes(
    extraSmall = AlpyShapes.extraSmall,
    small = AlpyShapes.small,
    medium = AlpyShapes.medium,
    large = AlpyShapes.large,
    extraLarge = AlpyShapes.extraLarge,
)

/**
 * The design's font is Figtree (400 to 800, OFL). It is not bundled yet (see design/alpy/QUESTIONS.md): the system
 * font stands in with the token sizes, weights and tracking.
 */
private val AlpyFontFamily: FontFamily = FontFamily.Default

private val LocalAlpyColors = staticCompositionLocalOf { AlpyLightColors }
private val LocalAlpyTypography = staticCompositionLocalOf { alpyTypography(AlpyFontFamily) }
private val LocalAlpyElevation = staticCompositionLocalOf { alpyElevation(AlpyLightColors) }

/**
 * Draws an elevation style (soft shadow layers, straight down) behind the content with the given corner radius.
 * Compose's own shadow cannot take the design's blur and colour per layer.
 */
fun Modifier.alpyShadow(layers: List<AlpyShadow>, corner: Dp): Modifier = drawBehind {
    val radius = corner.toPx()
    drawIntoCanvas { canvas ->
        layers.forEach { layer ->
            val paint = android.graphics.Paint().apply {
                color = android.graphics.Color.TRANSPARENT
                setShadowLayer(layer.blur.toPx() / 2, 0f, layer.offsetY.toPx(), layer.color.toArgb())
            }
            canvas.nativeCanvas.drawRoundRect(0f, 0f, size.width, size.height, radius, radius, paint)
        }
    }
}

/**
 * The status bar icons: dark on the light Alpy screens ([darkIcons], also in the system's dark mode), light over a
 * photo with its night scrim (the ski area page).
 */
@Composable
fun AlpyStatusBar(darkIcons: Boolean = true) {
    val view = LocalView.current
    if (view.isInEditMode) return
    SideEffect {
        val window = view.context.findActivity()?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkIcons
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
