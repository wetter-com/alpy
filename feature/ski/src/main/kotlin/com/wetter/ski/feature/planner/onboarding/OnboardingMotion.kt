@file:Suppress("MagicNumber")

package com.wetter.ski.feature.planner.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.preview.PlannerPreview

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

/** A changed date slides in from the side it moves to. */
fun dateChange(forward: Boolean): ContentTransform =
    (slideInHorizontally(tween(320)) { if (forward) it / 4 else -it / 4 } + fadeIn(tween(240)))
        .togetherWith(slideOutHorizontally(tween(260)) { if (forward) -it / 4 else it / 4 } + fadeOut(tween(160)))

@PreviewLightDark
@Composable
private fun OnboardingMotionPreview() {
    PlannerPreview {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Icon(
                Icons.Outlined.NotificationsActive,
                contentDescription = null,
                tint = PlannerColors.ink,
                modifier = Modifier.size(40.dp).ringing(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(4) { step ->
                    Box(Modifier.weight(1f).height(4.dp).clip(CircleShape).background(PlannerColors.primaryContainer)) {
                        Box(
                            Modifier.fillMaxWidth(animatedFill(done = step < 2)).height(4.dp)
                                .background(PlannerColors.primary),
                        )
                    }
                }
            }
            AnimatedContent(
                targetState = 2,
                transitionSpec = { stepTransition(forward = true, fromOrToWelcome = false) },
                label = "step",
            ) { step ->
                Text("Schritt $step von 4", style = MaterialTheme.typography.titleMedium)
            }
            AnimatedContent(
                targetState = "Sa, 14. Dez.",
                transitionSpec = { dateChange(forward = true) },
                label = "date",
            ) { date ->
                Text(date, style = MaterialTheme.typography.headlineSmall)
            }
        }
    }
}
