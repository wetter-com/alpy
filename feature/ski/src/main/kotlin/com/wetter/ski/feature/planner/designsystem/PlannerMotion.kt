@file:Suppress("MagicNumber", "TooManyFunctions")

package com.wetter.ski.feature.planner.designsystem

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.data.WeatherState
import com.wetter.ski.feature.planner.preview.PlannerPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/** Entrance animations start finished in previews and screenshots, where no frames are played. */
@Composable
private fun initialProgress(): Float = if (LocalInspectionMode.current) 1f else 0f

/** Items of a list float in one after another (slide up and fade); [index] sets the delay. */
fun Modifier.staggeredAppear(index: Int): Modifier = composed {
    val start = initialProgress()
    val progress = remember { Animatable(start) }
    LaunchedEffect(Unit) {
        delay(120L + index.coerceIn(-2, 10) * 55L)
        launch { progress.animateTo(1f, tween(480, easing = FastOutSlowInEasing)) }
    }
    val lift = with(LocalDensity.current) { 22.dp.toPx() }
    graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * lift
    }
}

/** A short springy bounce whenever [selected] becomes true (cards and chips). */
fun Modifier.selectionBounce(selected: Boolean): Modifier = composed {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(selected) {
        if (selected) {
            scale.animateTo(0.96f, tween(70))
            scale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
            )
        }
    }
    graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}

private class Flake(val x: Float, val y: Float, val radius: Float, val speed: Int, val sway: Float, val alpha: Float)

/**
 * Light snowfall drawn over the content (photo headers, welcome). Flakes fall at one of two speeds and sway a little;
 * whole-number speeds keep the loop seamless. Only the drawing is redone each frame, nothing recomposes.
 */
fun Modifier.snowfall(flakes: Int = 36, maxRadius: Dp = 2.6.dp, seed: Int = 7): Modifier = composed {
    val all = remember(flakes, seed) {
        val random = Random(seed)
        List(flakes) {
            Flake(
                x = random.nextFloat(),
                y = random.nextFloat(),
                radius = 0.35f + random.nextFloat() * 0.65f,
                speed = if (random.nextFloat() < 0.6f) 1 else 2,
                sway = 0.006f + random.nextFloat() * 0.018f,
                alpha = 0.35f + random.nextFloat() * 0.5f,
            )
        }
    }
    val time by rememberInfiniteTransition(label = "snow").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(16_000, easing = LinearEasing)),
        label = "snow-time",
    )
    val radiusPx = with(LocalDensity.current) { maxRadius.toPx() }
    drawWithContent {
        drawContent()
        all.forEach { f ->
            val y = (f.y + time * f.speed) % 1f
            val x = (f.x + sin((time * f.speed + f.y) * 2 * PI).toFloat() * f.sway + 1f) % 1f
            drawCircle(Color.White.copy(alpha = f.alpha), f.radius * radiusPx, Offset(x * size.width, y * size.height))
        }
    }
}

/** A soft light sweeping across a button now and then, like light on fresh snow. Apply after the button's clip. */
fun Modifier.shimmerSweep(): Modifier = composed {
    val position by rememberInfiniteTransition(label = "shimmer").animateFloat(
        initialValue = -0.6f,
        targetValue = -0.6f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 4200
                -0.6f at 0
                -0.6f at 1800
                1.6f at 3000 using FastOutSlowInEasing
                1.6f at 4200
            },
        ),
        label = "shimmer-x",
    )
    drawWithContent {
        drawContent()
        val x = position * size.width
        drawRect(
            Brush.linearGradient(
                0f to Color.Transparent,
                0.5f to Color.White.copy(alpha = 0.28f),
                1f to Color.Transparent,
                start = Offset(x - size.width * 0.25f, 0f),
                end = Offset(x + size.width * 0.25f, size.height),
            ),
        )
    }
}

/** Reveals the content from left to right the first time it is shown (charts, timelines). */
fun Modifier.revealFromStart(durationMillis: Int = 900, delayMillis: Int = 150): Modifier = composed {
    val start = initialProgress()
    val progress = remember { Animatable(start) }
    LaunchedEffect(Unit) {
        delay(delayMillis.toLong())
        progress.animateTo(1f, tween(durationMillis, easing = FastOutSlowInEasing))
    }
    drawWithContent { clipRect(right = size.width * progress.value) { this@drawWithContent.drawContent() } }
}

/** Grows horizontally from its start edge the first time it is shown (progress bars, the best-hours pill). */
fun Modifier.growFromStart(durationMillis: Int = 800, delayMillis: Int = 200): Modifier = composed {
    val start = initialProgress()
    val progress = remember { Animatable(start) }
    LaunchedEffect(Unit) {
        delay(delayMillis.toLong())
        progress.animateTo(1f, tween(durationMillis, easing = FastOutSlowInEasing))
    }
    graphicsLayer {
        scaleX = progress.value
        transformOrigin = TransformOrigin(0f, 0.5f)
    }
}

/** The first number in [text] counts up from 0 when shown ("11 cm", "38/41", "145 cm"). */
@Composable
fun countUpText(text: String, durationMillis: Int = 900): String {
    val match = remember(text) { Regex("""\d+""").find(text) }
    val target = match?.value?.toIntOrNull() ?: return text
    val start = if (LocalInspectionMode.current) target.toFloat() else 0f
    val value = remember { Animatable(start) }
    LaunchedEffect(target) { value.animateTo(target.toFloat(), tween(durationMillis, easing = FastOutSlowInEasing)) }
    return text.replaceRange(match.range, value.value.roundToInt().toString())
}

/** A slow, calm pulse (the sun on the morning-update card). */
fun Modifier.breathing(): Modifier = composed {
    val scale by rememberInfiniteTransition(label = "breathing").animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breathing-scale",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/** Loading: a small gondola gliding up and down its cable, swinging a little. */
@Composable
fun GondolaLoader(modifier: Modifier = Modifier, color: Color = PlannerColors.ink) {
    val transition = rememberInfiniteTransition(label = "gondola")
    val travel by transition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "gondola-travel",
    )
    val swing by transition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "gondola-swing",
    )
    val loading = stringResource(R.string.ski_planner_core_loading)
    Canvas(modifier.size(120.dp, 72.dp).semantics { contentDescription = loading }) {
        val start = Offset(0f, size.height * 0.62f)
        val end = Offset(size.width, size.height * 0.12f)
        val stroke = 2.dp.toPx()
        drawLine(color.copy(alpha = 0.45f), start, end, stroke, cap = StrokeCap.Round)
        val hook = Offset(start.x + (end.x - start.x) * travel, start.y + (end.y - start.y) * travel)
        rotate(swing, pivot = hook) {
            val cabin = Size(22.dp.toPx(), 18.dp.toPx())
            val top = hook.y + 8.dp.toPx()
            drawLine(color, hook, Offset(hook.x, top), stroke)
            drawRoundRect(color, Offset(hook.x - cabin.width / 2, top), cabin, CornerRadius(4.dp.toPx()))
            drawRoundRect(
                PlannerColors.page,
                Offset(hook.x - cabin.width / 2 + 3.dp.toPx(), top + 3.dp.toPx()),
                Size(cabin.width - 6.dp.toPx(), cabin.height * 0.38f),
                CornerRadius(2.dp.toPx()),
            )
        }
    }
}

/** The "live" dot: a small solid dot with a soft ring that keeps spreading out from it, like a radar ping. */
@Composable
fun LiveDot(color: Color, modifier: Modifier = Modifier) {
    val ping by rememberInfiniteTransition(label = "live").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing)),
        label = "live-ping",
    )
    Canvas(modifier.size(8.dp)) {
        val r = size.minDimension / 2
        drawCircle(color.copy(alpha = 0.4f * (1f - ping)), r * (1f + 1.5f * ping))
        drawCircle(color, r)
    }
}

@PreviewLightDark
@Composable
private fun LoadingAndLivePreview() {
    PlannerPreview {
        Row(
            Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GondolaLoader()
            LiveDot(PlannerColors.ink)
            WeatherGlyph(WeatherState.SUNNY, Modifier.size(48.dp).breathing())
        }
    }
}

@PreviewLightDark
@Composable
private fun MotionModifiersPreview() {
    PlannerPreview {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier.fillMaxWidth().height(96.dp).clip(RoundedCornerShape(16.dp))
                    .background(PlannerColors.primary).snowfall(),
            )
            listOf("Hochzillertal", "Hintertux", "Zillertal Arena").forEachIndexed { i, name ->
                Text(
                    name,
                    Modifier.staggeredAppear(i).selectionBounce(selected = i == 0),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Text(countUpText("38/41 Lifte offen"), style = MaterialTheme.typography.headlineSmall)
            Box(
                Modifier.fillMaxWidth(0.7f).height(6.dp).growFromStart()
                    .clip(CircleShape).background(PlannerColors.accent),
            )
            Box(Modifier.fillMaxWidth().height(24.dp).revealFromStart().background(PlannerColors.valley))
            Box(
                Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(24.dp))
                    .background(PlannerColors.primary).shimmerSweep(),
            )
        }
    }
}
