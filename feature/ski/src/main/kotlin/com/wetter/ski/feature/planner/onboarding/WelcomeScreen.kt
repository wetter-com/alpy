@file:Suppress("MagicNumber")

package com.wetter.ski.feature.planner.onboarding

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.designsystem.LightPalette
import com.wetter.ski.feature.planner.designsystem.StatusBarIcons
import com.wetter.ski.feature.planner.designsystem.shimmerSweep
import com.wetter.ski.feature.planner.designsystem.snowfall
import com.wetter.ski.feature.planner.preview.PlannerPreview
import com.wetter.ski.feature.planner.preview.PreviewLightDarkGermanLocale
import kotlinx.coroutines.delay
import kotlin.math.absoluteValue

/** One slide of the welcome carousel: a full-height photo and what the app does for you. */
private data class WelcomeSlide(
    @param:DrawableRes val photo: Int,
    @param:StringRes val title: Int,
    @param:StringRes val text: Int,
)

// The skier is the moodboard's onboarding photo; the other three are built from its screen photos by
// scripts/design/extract_backgrounds.py. Replace them with the design team's originals (same file names).
private val Slides = listOf(
    WelcomeSlide(
        R.drawable.ski_planner_bg_onboarding,
        R.string.ski_planner_welcome_slide_plan_title,
        R.string.ski_planner_welcome_slide_plan_text
    ),
    WelcomeSlide(
        R.drawable.ski_planner_welcome_morning,
        R.string.ski_planner_welcome_slide_morning_title,
        R.string.ski_planner_welcome_slide_morning_text
    ),
    WelcomeSlide(
        R.drawable.ski_planner_welcome_evening,
        R.string.ski_planner_welcome_slide_snow_title,
        R.string.ski_planner_welcome_slide_snow_text
    ),
    WelcomeSlide(
        R.drawable.ski_planner_welcome_insights,
        R.string.ski_planner_welcome_slide_map_title,
        R.string.ski_planner_welcome_slide_map_text
    ),
)

private const val SLIDE_MILLIS = 4_500L
private const val SLIDE_TRANSITION_MILLIS = 900

/**
 * First screen: four photos that slide by on their own (each new one moves in to the right, the current one drifts
 * slowly to the right), a headline per photo, page dots, and the moodboard's "Get started".
 */
@Suppress("LongMethod")
@Composable
fun WelcomeCarousel(onStart: () -> Unit, onSkip: () -> Unit) {
    StatusBarIcons(dark = false)
    // a very large page count makes the loop endless in both directions; the slide is page % 4
    val pager =
        rememberPagerState(initialPage = Int.MAX_VALUE / 2 - (Int.MAX_VALUE / 2) % Slides.size) { Int.MAX_VALUE }
    val dragged by pager.interactionSource.collectIsDraggedAsState()
    val slide = pager.currentPage % Slides.size

    LaunchedEffect(pager, dragged) {
        if (dragged) return@LaunchedEffect // the user swipes: the timer starts again when they let go
        while (true) {
            delay(SLIDE_MILLIS)
            pager.animateNext()
        }
    }

    Box(Modifier.fillMaxSize().background(LightPalette.primary)) {
        // reverseLayout: the next photo comes in from the left, so the slides move to the right
        HorizontalPager(
            pager,
            Modifier.fillMaxWidth().fillMaxSize(0.8f).snowfall(flakes = 48, maxRadius = 3.dp),
            reverseLayout = true,
            beyondViewportPageCount = 1
        ) { page ->
            // clip: the parallax moves the photo inside its own page, never over the neighbour
            Box(Modifier.fillMaxSize().clipToBounds()) { SlidePhoto(Slides[page % Slides.size].photo, pager, page) }
        }
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to Color(0x661A253B),
                    0.16f to Color.Transparent,
                    0.40f to Color.Transparent,
                    0.60f to Color(0xB31C2840),
                    0.76f to Color(0xF01A253B),
                    1f to LightPalette.primary,
                ),
            ),
        )
        Row(Modifier.statusBarsPadding().padding(22.dp), verticalAlignment = Alignment.CenterVertically) {
            AppMark(Modifier.size(42.dp))
            Spacer(Modifier.width(10.dp))
            Text("Snowthority", style = MaterialTheme.typography.headlineSmall, color = Color.White)
        }
        Column(
            Modifier.align(
                Alignment.BottomCenter
            ).fillMaxWidth().navigationBarsPadding().padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            PageDots(count = Slides.size, current = slide)
            Spacer(Modifier.height(18.dp))
            // the words follow the photos: in from the left, out to the right
            AnimatedContent(
                targetState = slide,
                transitionSpec = {
                    (
                        slideInHorizontally(tween(600, easing = FastOutSlowInEasing)) { -it / 3 } +
                            fadeIn(tween(500, delayMillis = 120))
                        )
                        .togetherWith(slideOutHorizontally(tween(500)) { it / 3 } + fadeOut(tween(300)))
                },
                label = "welcome-text",
            ) { i ->
                Column(Modifier.fillMaxWidth().height(196.dp)) {
                    Text(
                        stringResource(Slides[i].title),
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White,
                        fontSize = 38.sp,
                        lineHeight = 42.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        stringResource(Slides[i].text),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 18.sp,
                        lineHeight = 25.sp
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier.fillMaxWidth().height(58.dp).clip(RoundedCornerShape(29.dp)).background(Color.White)
                    .shimmerSweep().clickable(onClick = onStart),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(R.string.ski_planner_welcome_get_started),
                    style = MaterialTheme.typography.titleMedium,
                    color = LightPalette.ink,
                    fontSize = 17.sp
                )
            }
            TextButton(onClick = onSkip, modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                Text(
                    stringResource(R.string.ski_planner_welcome_have_account),
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

private suspend fun PagerState.animateNext() {
    // scroll by one page width so the step uses our slower, softer timing (reverseLayout flips the direction)
    animateScrollBy(
        layoutInfo.pageSize.toFloat() + layoutInfo.pageSpacing,
        tween(SLIDE_TRANSITION_MILLIS, easing = FastOutSlowInEasing)
    )
}

/** Photo with depth: it lags behind the page while sliding, and the visible one drifts slowly to the right. */
@Composable
private fun SlidePhoto(@DrawableRes photo: Int, pager: PagerState, page: Int) {
    val drift = with(LocalDensity.current) { 28.dp.toPx() }
    val visible = pager.currentPage == page
    val pan by animateFloatAsState(
        targetValue = if (visible) drift else -drift,
        animationSpec = if (visible) {
            tween(
                SLIDE_MILLIS.toInt() + SLIDE_TRANSITION_MILLIS,
                easing = LinearEasing
            )
        } else {
            tween(0)
        },
        label = "drift",
    )
    Image(
        painterResource(photo),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        alignment = Alignment.TopCenter,
        modifier = Modifier.fillMaxSize().graphicsLayer {
            val offset = (pager.currentPage - page) + pager.currentPageOffsetFraction
            // parallax against the page movement (reverse layout: positive offset = page leaving to the right)
            translationX = -offset * size.width * 0.35f + pan
            scaleX = 1.12f
            scaleY = 1.12f
            alpha = 1f - (offset.absoluteValue * 0.25f).coerceIn(0f, 0.25f)
        },
    )
}

@Composable
private fun PageDots(count: Int, current: Int) {
    val description = stringResource(R.string.ski_planner_welcome_slide_position, current + 1, count)
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.semantics { contentDescription = description },
    ) {
        repeat(count) { i ->
            val width by animateDpAsState(if (i == current) 28.dp else 6.dp, tween(400), label = "dot")
            val alpha by animateFloatAsState(if (i == current) 1f else 0.5f, tween(400), label = "dot-alpha")
            Box(Modifier.size(width, 6.dp).clip(CircleShape).background(Color.White.copy(alpha = alpha)))
        }
    }
}

@PreviewLightDarkGermanLocale
@Composable
private fun WelcomeCarouselPreview() {
    PlannerPreview { WelcomeCarousel(onStart = {}, onSkip = {}) }
}
