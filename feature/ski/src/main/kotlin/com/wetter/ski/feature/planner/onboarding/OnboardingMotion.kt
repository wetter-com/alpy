@file:Suppress("MagicNumber")

package com.wetter.ski.feature.planner.onboarding

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Items of a step float in one after another (slide up and fade), [index] sets the delay. */
fun Modifier.staggeredAppear(index: Int): Modifier = composed {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(120L + index * 55L)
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

/** The bell of the notification step rings now and then. */
fun Modifier.ringing(): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "bell")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 2600
                0f at 0
                14f at 90
                -12f at 180
                9f at 270
                -6f at 360
                3f at 450
                0f at 540
                0f at 2600
            },
            repeatMode = RepeatMode.Restart,
        ),
        label = "bell-angle",
    )
    graphicsLayer {
        rotationZ = angle
        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0.1f)
    }
}

/** Fill of one progress segment, animated when the step changes. */
@Composable
fun animatedFill(done: Boolean): Float =
    animateFloatAsState(if (done) 1f else 0f, tween(520, easing = FastOutSlowInEasing), label = "progress").value

/** Forward slides in from the right, back from the left; to and from the welcome it fades. */
fun stepTransition(forward: Boolean, fromOrToWelcome: Boolean): ContentTransform =
    if (fromOrToWelcome) {
        fadeIn(tween(450)) togetherWith fadeOut(tween(300))
    } else {
        val enter = slideInHorizontally(tween(420, easing = FastOutSlowInEasing)) { if (forward) it / 2 else -it / 2 } +
            fadeIn(tween(360))
        val exit = slideOutHorizontally(tween(380)) { if (forward) -it / 3 else it / 3 } + fadeOut(tween(260))
        enter togetherWith exit
    }
