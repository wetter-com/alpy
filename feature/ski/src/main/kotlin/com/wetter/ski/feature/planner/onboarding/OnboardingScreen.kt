package com.wetter.ski.feature.planner.onboarding

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.LongDateFormat
import com.wetter.ski.feature.planner.PlannerViewModel
import com.wetter.ski.feature.planner.brief.SampleEveningBrief
import com.wetter.ski.feature.planner.data.Group
import com.wetter.ski.feature.planner.data.Resort
import com.wetter.ski.feature.planner.data.SkillLevel
import com.wetter.ski.feature.planner.data.Trip
import com.wetter.ski.feature.planner.designsystem.Eyebrow
import com.wetter.ski.feature.planner.designsystem.PhotoHeaderScreen
import com.wetter.ski.feature.planner.designsystem.PlannerCard
import com.wetter.ski.feature.planner.designsystem.PlannerChip
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.PrimaryButton
import com.wetter.ski.feature.planner.designsystem.WeatherGlyph
import com.wetter.ski.feature.planner.designsystem.glass
import com.wetter.ski.feature.planner.designsystem.plannerSwitchColors
import com.wetter.ski.feature.planner.formatDrive
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

private enum class Step { WELCOME, TRIP, GROUP, SAMPLE, NOTIFY }

/**
 * Set-up (journey phase 2, key moment): trip and group, then a sample brief that explains what the
 * user gets, then the notification opt-in (O3). Skipping the trip leads to general mode (O4).
 */
@Suppress("CyclomaticComplexMethod", "LongMethod")
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(viewModel: PlannerViewModel, onFinished: () -> Unit) {
    // "Change trip" / "Add trip" open the set-up again: start from what is saved, not from the defaults
    val saved = remember { viewModel.settings.value }
    val editing = saved.onboardingDone
    var step by rememberSaveable { mutableStateOf(if (editing) Step.TRIP else Step.WELCOME) }
    var resortId by rememberSaveable {
        mutableStateOf<String?>(
            saved.trip?.resortId ?: viewModel.repository.resorts().first().id
        )
    }
    var startOffset by rememberSaveable {
        mutableIntStateOf(
            saved.trip?.let { ChronoUnit.DAYS.between(LocalDate.now(), it.startDate).toInt().coerceAtLeast(0) } ?: 1
        )
    }
    var days by rememberSaveable { mutableIntStateOf(saved.trip?.days ?: 1) }
    var groupSize by rememberSaveable { mutableIntStateOf(saved.group?.size ?: DEFAULT_GROUP_SIZE) }
    var skills by rememberSaveable {
        mutableStateOf(
            saved.group?.skills ?: setOf(SkillLevel.BEGINNER, SkillLevel.INTERMEDIATE, SkillLevel.ADVANCED)
        )
    }
    var evening by rememberSaveable { mutableStateOf(if (editing) saved.eveningBrief else true) }
    var morning by rememberSaveable { mutableStateOf(if (editing) saved.morningUpdate else true) }

    fun finish(withTrip: Boolean) {
        val trip = if (withTrip && resortId != null) {
            Trip(
                resortId!!,
                LocalDate.now().plusDays(startOffset.toLong()),
                days
            )
        } else {
            null
        }
        viewModel.completeOnboarding(trip, Group(groupSize, skills), evening, morning)
        onFinished()
    }

    val permission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { finish(withTrip = true) }
    val firstStep = if (editing) Step.TRIP else Step.WELCOME
    // back from the first step of an edit leaves without changes
    BackHandler(
        enabled = step != Step.WELCOME
    ) { if (step == firstStep) onFinished() else step = Step.entries[step.ordinal - 1] }

    Box(Modifier.fillMaxSize().background(PlannerColors.page)) {
        // forward slides in from the right, back from the left; the welcome fades
        AnimatedContent(
            targetState = step,
            transitionSpec = {
                stepTransition(
                    forward = targetState.ordinal > initialState.ordinal,
                    fromOrToWelcome = initialState == Step.WELCOME || targetState == Step.WELCOME,
                )
            },
            label = "onboarding",
        ) { current ->
            when (current) {
                Step.WELCOME -> WelcomeCarousel(onStart = { step = Step.TRIP }, onSkip = { finish(withTrip = false) })
                Step.TRIP -> StepScaffold(
                    index = 1,
                    title = "Where are you going?",
                    subtitle = "We plan each ski day around this resort.",
                    primary = "Continue",
                    onPrimary = { step = Step.GROUP },
                    secondary = "No trip yet, just show me snow",
                    onSecondary = {
                        resortId = null
                        step = Step.GROUP
                    },
                ) {
                    viewModel.repository.resorts().filter { it.isLive }.forEachIndexed { i, r ->
                        ResortOption(
                            r,
                            selected = r.id == resortId,
                            modifier = Modifier.staggeredAppear(i)
                        ) { resortId = r.id }
                        Spacer(Modifier.height(8.dp))
                    }
                    Text(
                        "When?",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 10.dp, bottom = 8.dp)
                    )
                    // on a Saturday or Sunday "this weekend" is today, not the next one
                    val today = LocalDate.now()
                    val weekend = if (today.dayOfWeek >= DayOfWeek.SATURDAY) {
                        0L
                    } else {
                        ChronoUnit.DAYS.between(
                            today,
                            today.with(TemporalAdjusters.next(DayOfWeek.SATURDAY))
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "Tomorrow" to 1,
                            "This weekend" to weekend.toInt(),
                            "In 10 days" to IN_TEN_DAYS
                        ).distinctBy { it.second }.forEach { (label, offset) ->
                            PlannerChip(label, startOffset == offset, { startOffset = offset })
                        }
                    }
                    Text(
                        "Starts ${LocalDate.now().plusDays(startOffset.toLong()).format(LongDateFormat)}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                    Stepper(label = "Ski days", value = days, range = 1..14, onChange = { days = it })
                }
                Step.GROUP -> StepScaffold(
                    index = 2,
                    title = "Who's coming?",
                    subtitle = "We match resorts and runs to everyone's level.",
                    primary = "Continue",
                    onPrimary = { step = Step.SAMPLE },
                    secondary = "Back",
                    onSecondary = { step = Step.TRIP },
                ) {
                    Stepper(
                        label = "People in the group",
                        value = groupSize,
                        range = 1..12,
                        onChange = { groupSize = it }
                    )
                    Text(
                        "Skill levels in the group",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                    )
                    SkillLevel.entries.forEachIndexed { i, level ->
                        SkillOption(
                            level,
                            selected = level in skills,
                            modifier = Modifier.staggeredAppear(i + 1)
                        ) { skills = if (level in skills) skills - level else skills + level }
                        Spacer(Modifier.height(8.dp))
                    }
                }
                Step.SAMPLE -> StepScaffold(
                    index = 3,
                    title = "Your evening brief",
                    subtitle = "Every evening at 19:00, one clear plan for tomorrow.",
                    primary = "Continue",
                    onPrimary = { step = Step.NOTIFY },
                    secondary = "Back",
                    onSecondary = { step = Step.GROUP },
                ) {
                    val sample = viewModel.resort(resortId) ?: viewModel.repository.resorts().first()
                    SampleEveningBrief(
                        viewModel.repository.eveningBrief(sample.id),
                        sample,
                        Modifier.staggeredAppear(0)
                    )
                    Spacer(Modifier.height(14.dp))
                    Column(Modifier.staggeredAppear(index = 2)) {
                        Explain(
                            "Where",
                            "The resort and side of the mountain that fits tomorrow's weather and your group."
                        )
                    }
                    Column(
                        Modifier.staggeredAppear(index = 3)
                    ) { Explain("When", "First lift, the best hours, and when to leave home.") }
                    Column(Modifier.staggeredAppear(index = 4)) {
                        Explain("Why, and how sure", "What the plan is based on and how fresh the data is.")
                    }
                }
                Step.NOTIFY -> StepScaffold(
                    index = 4,
                    title = "Get it without opening the app",
                    subtitle = "Two short notifications. You can change this any time.",
                    primary = "Turn on notifications",
                    onPrimary = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && (evening || morning)) {
                            permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            finish(withTrip = true)
                        }
                    },
                    secondary = "Not now",
                    onSecondary = {
                        evening = false
                        morning = false
                        finish(withTrip = true)
                    },
                ) {
                    Column(Modifier.staggeredAppear(0)) {
                        NotifyOption(
                            "Evening brief",
                            "Every evening at 19:00 · where to ski tomorrow",
                            evening
                        ) { evening = it }
                    }
                    Spacer(Modifier.height(8.dp))
                    Column(Modifier.staggeredAppear(1)) {
                        NotifyOption(
                            "Morning update",
                            "Every ski morning at 06:30 · only what changed overnight",
                            morning
                        ) { morning = it }
                    }
                }
            }
        }
    }
}

@Suppress("LongParameterList")
@Composable
private fun StepScaffold(
    index: Int,
    title: String,
    subtitle: String,
    primary: String,
    onPrimary: () -> Unit,
    secondary: String,
    onSecondary: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        PhotoHeaderScreen(
            photo = R.drawable.ski_planner_bg_resorts,
            topBar = {
                Row(
                    Modifier.weight(1f).glass(RoundedCornerShape(20.dp)).padding(horizontal = 14.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (step in 1..STEP_COUNT) {
                        val fill = animatedFill(done = step <= index)
                        Box(
                            Modifier.weight(1f).height(5.dp).clip(CircleShape)
                                .background(Color.White.copy(alpha = PROGRESS_TRACK_ALPHA))
                        ) {
                            Box(
                                Modifier.fillMaxWidth(fill).height(5.dp).clip(CircleShape).background(PlannerColors.ink)
                            )
                        }
                    }
                }
            },
        ) {
            Column(Modifier.staggeredAppear(index = -2)) {
                Eyebrow("Set up · step $index of $STEP_COUNT")
                Text(title, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 4.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = PlannerColors.inkMuted,
                    modifier = Modifier.padding(top = 4.dp, bottom = 18.dp)
                )
            }
            content()
            Spacer(Modifier.height(170.dp))
        }
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        0f to PlannerColors.page.copy(alpha = 0f),
                        CTA_FADE_END to PlannerColors.page,
                        1f to PlannerColors.page
                    )
                )
                .navigationBarsPadding().padding(start = 20.dp, end = 20.dp, top = 40.dp, bottom = 8.dp),
        ) {
            PrimaryButton(primary, onPrimary)
            TextButton(
                onClick = onSecondary,
                modifier = Modifier.fillMaxWidth()
            ) { Text(secondary, color = PlannerColors.ink, style = MaterialTheme.typography.titleSmall) }
        }
    }
}

@Composable
private fun ResortOption(resort: Resort, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    PlannerCard(
        onClick = onClick,
        border = if (selected) PlannerColors.ink else Color.White,
        contentPadding = 14.dp,
        modifier = modifier.selectionBounce(selected).fillMaxWidth().semantics { this.selected = selected },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            WeatherGlyph(resort.weather, Modifier.size(30.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(resort.name, style = MaterialTheme.typography.titleSmall)
                Text(
                    "${resort.countryCode} · ${resort.region} · ${formatDrive(resort.driveMinutes)}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            AnimatedVisibility(
                selected,
                enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
                exit = scaleOut() + fadeOut()
            ) {
                Box(
                    Modifier.size(26.dp).clip(CircleShape).background(PlannerColors.ink),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun SkillOption(level: SkillLevel, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val (title, sub) = when (level) {
        SkillLevel.BEGINNER -> "Beginner" to "Blue runs, wide and gentle"
        SkillLevel.INTERMEDIATE -> "Intermediate" to "Red runs with confidence"
        SkillLevel.ADVANCED -> "Advanced" to "Black runs, any snow"
        SkillLevel.EXPERT -> "Expert" to "Off-piste and steep terrain"
    }
    PlannerCard(
        onClick = onClick,
        border = if (selected) PlannerColors.ink else Color.White,
        contentPadding = 14.dp,
        modifier = modifier.selectionBounce(selected).fillMaxWidth().semantics { this.selected = selected },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(sub, style = MaterialTheme.typography.bodySmall)
            }
            Box(
                Modifier.size(
                    22.dp
                ).clip(RoundedCornerShape(6.dp)).background(if (selected) PlannerColors.primary else Color.White)
                    .border(
                        1.5.dp,
                        if (selected) PlannerColors.primary else PlannerColors.outline,
                        RoundedCornerShape(6.dp)
                    ),
                contentAlignment = Alignment.Center,
            ) { if (selected) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(16.dp)) }
        }
    }
}

@Composable
private fun Stepper(label: String, value: Int, range: IntRange, onChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        StepperButton(Icons.Filled.Remove, "Fewer: $label", enabled = value > range.first) { onChange(value - 1) }
        // the number rolls up or down
        AnimatedContent(
            targetState = value,
            transitionSpec = {
                val up = targetState > initialState
                (slideInVertically { if (up) it else -it } + fadeIn()).togetherWith(
                    slideOutVertically { if (up) -it else it } + fadeOut()
                )
            },
            label = "stepper",
        ) { v ->
            Text(
                "$v",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.width(44.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
        StepperButton(Icons.Filled.Add, "More: $label", enabled = value < range.last) { onChange(value + 1) }
    }
}

@Composable
private fun StepperButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        Modifier.size(44.dp).clip(CircleShape).background(Color.White).border(1.dp, PlannerColors.outline, CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, description, tint = if (enabled) PlannerColors.primary else PlannerColors.inkFaint) }
}

@Composable
private fun Explain(title: String, text: String) {
    Row(Modifier.padding(vertical = 6.dp)) {
        Box(
            Modifier.padding(top = 3.dp).size(18.dp).clip(CircleShape).background(PlannerColors.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Check, null, tint = PlannerColors.primary, modifier = Modifier.size(12.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(text, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun NotifyOption(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    PlannerCard(modifier = Modifier.fillMaxWidth().toggleable(checked, role = Role.Switch, onValueChange = onChange)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Outlined.NotificationsActive,
                null,
                tint = PlannerColors.primary,
                modifier = if (checked) Modifier.ringing() else Modifier
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall)
            }
            Switch(checked, null, colors = plannerSwitchColors())
        }
    }
}

private const val STEP_COUNT = 4
private const val DEFAULT_GROUP_SIZE = 4
private const val IN_TEN_DAYS = 10
private const val PROGRESS_TRACK_ALPHA = 0.7f

/** The pinned buttons sit on a fade from transparent to the page colour. */
private const val CTA_FADE_END = 0.35f
