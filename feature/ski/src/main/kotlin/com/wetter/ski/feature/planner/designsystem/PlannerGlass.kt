package com.wetter.ski.feature.planner.designsystem

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.preview.PlannerPreview
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

/** Haze state of the screen content behind the glass controls. */
val LocalHazeState = staticCompositionLocalOf<HazeState?> { null }

/** Bottom space reserved by the floating navigation bar. */
val LocalBottomBarInset = staticCompositionLocalOf { 0.dp }

/**
 * Apple-style frosted glass: blurs whatever is drawn behind (photo, cards) and tints it white.
 * On Android < 12 Haze falls back to a translucent scrim.
 */
@Composable
fun Modifier.glass(
    shape: Shape,
    tint: Color = PlannerColors.glass.copy(alpha = 0.42f),
    border: Boolean = true
): Modifier {
    val state = LocalHazeState.current?.takeIf { GlassConfig.blurEnabled }
    val base = this.clip(shape)
    val fallback = PlannerColors.glass.copy(alpha = 0.88f)
    val page = PlannerColors.page
    val style = remember(tint, page) {
        HazeStyle(
            backgroundColor = page,
            tint = HazeTint(tint),
            blurRadius = 24.dp,
            noiseFactor = 0.03f,
            fallbackTint = HazeTint(fallback),
        )
    }
    val blurred = if (state != null) {
        base.hazeEffect(state, style)
    } else {
        base.background(fallback)
    }
    val edge = if (PlannerColors.isDark) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.65f)
    return if (border) blurred.border(1.dp, edge, shape) else blurred
}

/**
 * Screen with a photo header that fades into the page (moodboard version 3), scrolling content that
 * starts on the fade, and fixed glass controls on top ([topBar]) that blur what scrolls beneath them.
 */
@Suppress("LongMethod", "LongParameterList")
@Composable
fun PhotoHeaderScreen(
    @DrawableRes photo: Int,
    modifier: Modifier = Modifier,
    /** Extra space between the bottom of the photo and the first line of content (negative = overlap). */
    contentTop: Dp = 0.dp,
    scrollState: ScrollState = rememberScrollState(),
    /** Light snow falling over the photo. */
    snowfall: Boolean = true,
    topBar: @Composable RowScope.() -> Unit = {},
    overlay: @Composable BoxScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val haze = rememberHazeState()
    val bottomInset = LocalBottomBarInset.current
    val painter = painterResource(photo)
    val aspect = painter.intrinsicSize.let { if (it.height > 0f) it.width / it.height else DEFAULT_PHOTO_ASPECT }
    Box(modifier.fillMaxSize().background(PlannerColors.page)) {
        Column(Modifier.fillMaxSize().hazeSource(haze).verticalScroll(scrollState)) {
            Box(Modifier.fillMaxWidth()) {
                // the photo keeps its own proportions (full width, like the moodboard) and fades into the page
                Box(
                    Modifier.fillMaxWidth().aspectRatio(aspect / PHOTO_STRETCH)
                        .then(if (snowfall) Modifier.snowfall() else Modifier),
                ) {
                    Image(
                        painter,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize().graphicsLayer {
                            translationY = scrollState.value * PHOTO_PARALLAX
                        },
                    )
                    Box(Modifier.fillMaxSize().background(PlannerColors.photoScrim))
                    Box(
                        Modifier.fillMaxSize().background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                PHOTO_FADE_START to Color.Transparent,
                                PHOTO_FADE_MIDDLE to PlannerColors.page.copy(alpha = PHOTO_FADE_MIDDLE_ALPHA),
                                1f to PlannerColors.page
                            ),
                        ),
                    )
                }
                Column(Modifier.fillMaxWidth()) {
                    Spacer(Modifier.fillMaxWidth().aspectRatio(aspect / PHOTO_STRETCH))
                    Column(Modifier.padding(top = contentTop).padding(horizontal = 18.dp), content = content)
                }
            }
            Spacer(Modifier.height(bottomInset + 28.dp))
        }
        CompositionLocalProvider(LocalHazeState provides haze) {
            // iOS-style: a frosted bar appears behind the status bar and buttons once content scrolls under them.
            // Only the threshold crossings recompose; the fade itself is read in the draw phase.
            val density = LocalDensity.current
            val fadeStart = with(density) { 60.dp.toPx() }
            val fadeLength = with(density) { 80.dp.toPx() }
            val stripShown by remember(scrollState, fadeStart) { derivedStateOf { scrollState.value > fadeStart } }
            val stripSolid by remember(scrollState, fadeStart, fadeLength) {
                derivedStateOf { scrollState.value > fadeStart + fadeLength / 2 }
            }
            StatusBarIcons(dark = photo in LightTopPhotos || stripSolid)
            if (stripShown) {
                Box(
                    Modifier.fillMaxWidth().height(statusBarHeight() + 72.dp)
                        .graphicsLayer { alpha = ((scrollState.value - fadeStart) / fadeLength).coerceIn(0f, 1f) }
                        .glass(RectangleShape, tint = PlannerColors.glass.copy(alpha = 0.55f), border = false),
                )
            }
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = topBar
            )
            overlay()
        }
    }
}

/** Photos whose top edge is bright: white status bar icons would vanish on them (mean luminance > 200). */
private val LightTopPhotos = setOf(R.drawable.ski_planner_bg_resorts, R.drawable.ski_planner_bg_detail)

/** Dark or light status bar icons for the screen on show (the screen composed last wins). */
@Composable
fun StatusBarIcons(dark: Boolean) {
    val view = LocalView.current
    val isDarkTheme = PlannerColors.isDark
    if (view.isInEditMode) return
    SideEffect {
        val window = view.context.findActivity()?.window ?: return@SideEffect
        // dark icons only on a light background: in the dark theme the photos are dimmed and the page is navy
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = dark && !isDarkTheme
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun statusBarHeight(): Dp = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

/** Round glass button (back, favourite, map) as on the moodboard's photo headers. */
@Composable
fun GlassCircle(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier.size(48.dp).glass(CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/** Pill on glass, e.g. "Live · 4 min ago" or "Updated 18:05" over a photo. */
@Composable
fun GlassPill(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier.heightIn(min = 48.dp).glass(RoundedCornerShape(24.dp)).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/** Header photos are shown a little taller than their own proportions, scroll at a third of the speed and fade out. */
private const val PHOTO_STRETCH = 1.18f
private const val PHOTO_PARALLAX = 0.35f
private const val DEFAULT_PHOTO_ASPECT = 2.8f
private const val PHOTO_FADE_START = 0.55f
private const val PHOTO_FADE_MIDDLE = 0.82f
private const val PHOTO_FADE_MIDDLE_ALPHA = 0.75f

@PreviewLightDark
@Composable
private fun PhotoHeaderScreenPreview() {
    PlannerPreview {
        PhotoHeaderScreen(
            photo = R.drawable.ski_planner_bg_detail,
            modifier = Modifier.height(640.dp),
            topBar = {
                BackButton(onBack = {})
                Spacer(Modifier.weight(1f))
                GlassPill {
                    LiveDot(PlannerColors.ink)
                    Spacer(Modifier.width(8.dp))
                    Text("Live · vor 4 Min.", style = MaterialTheme.typography.titleSmall)
                }
                Spacer(Modifier.width(8.dp))
                GlassCircle(onClick = {}) {
                    Icon(Icons.Filled.FavoriteBorder, contentDescription = null, tint = PlannerColors.ink)
                }
            },
        ) {
            Text("Hochzillertal", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(12.dp))
            PlannerCard(Modifier.fillMaxWidth()) {
                Eyebrow("Zillertal · Tirol")
                Text("38 von 41 Liften offen", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
