@file:Suppress("TooManyFunctions") // the set-up: one composable per step and option, plus previews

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
import androidx.compose.material.icons.outlined.Search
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.LongDateFormat
import com.wetter.ski.feature.planner.PlannerEvents
import com.wetter.ski.feature.planner.PlannerViewModel
import com.wetter.ski.feature.planner.brief.SampleEveningBrief
import com.wetter.ski.feature.planner.data.EveningBrief
import com.wetter.ski.feature.planner.data.Group
import com.wetter.ski.feature.planner.data.MockSkiData
import com.wetter.ski.feature.planner.data.Resort
import com.wetter.ski.feature.planner.data.SkillLevel
import com.wetter.ski.feature.planner.data.Trip
import com.wetter.ski.feature.planner.designsystem.CircleIconButton
import com.wetter.ski.feature.planner.designsystem.Eyebrow
import com.wetter.ski.feature.planner.designsystem.PhotoHeaderScreen
import com.wetter.ski.feature.planner.designsystem.PlannerCard
import com.wetter.ski.feature.planner.designsystem.PlannerChip
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.PrimaryButton
import com.wetter.ski.feature.planner.designsystem.WeatherGlyph
import com.wetter.ski.feature.planner.designsystem.glass
import com.wetter.ski.feature.planner.designsystem.plannerSwitchColors
import com.wetter.ski.feature.planner.designsystem.selectionBounce
import com.wetter.ski.feature.planner.designsystem.staggeredAppear
import com.wetter.ski.feature.planner.dotted
import com.wetter.ski.feature.planner.formatDriveOrNull
import com.wetter.ski.feature.planner.map.MapLook
import com.wetter.ski.feature.planner.map.MapLookCard
import com.wetter.ski.feature.planner.preview.PlannerPreview
import com.wetter.ski.feature.planner.preview.PreviewLightDarkGermanLocale
import com.wetter.ski.feature.planner.preview.PreviewSettings
import com.wetter.ski.feature.planner.preview.rememberPreviewViewModel
import com.wetter.ski.feature.planner.search.SkiAreaSearchScreen
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

private enum class Step { WELCOME, TRIP, GROUP, SAMPLE, NOTIFY }

/** The search slides in from a third of the screen height. */
private const val SEARCH_SLIDE_DIVISOR = 3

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
    var searching by rememberSaveable { mutableStateOf(false) }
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
    ) { granted ->
        viewModel.onNotificationPermission(granted)
        finish(withTrip = true)
    }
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
                Step.WELCOME -> WelcomeCarousel(
                    onStart = {
                        viewModel.track(PlannerEvents.onboardingStarted())
                        step = Step.TRIP
                    },
                    onSkip = { finish(withTrip = false) },
                )
                Step.TRIP -> StepScaffold(
                    index = 1,
                    title = stringResource(R.string.ski_planner_onboarding_trip_title),
                    subtitle = stringResource(R.string.ski_planner_onboarding_trip_subtitle),
                    primary = stringResource(R.string.ski_planner_onboarding_continue),
                    onPrimary = { step = Step.GROUP },
                    secondary = stringResource(R.string.ski_planner_onboarding_no_trip),
                    onSecondary = {
                        resortId = null
                        step = Step.GROUP
                    },
                ) {
                    // dates first: they decide which resorts make sense
                    PlannerCard(Modifier.fillMaxWidth().staggeredAppear(index = 0)) {
                        Text(
                            stringResource(R.string.ski_planner_onboarding_when),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(10.dp))
                        // on a Saturday or Sunday "this weekend" is today, not the next one
                        val today = LocalDate.now()
                        val weekend = if (today.dayOfWeek >= DayOfWeek.SATURDAY) {
                            0L
                        } else {
                            ChronoUnit.DAYS.between(today, today.with(TemporalAdjusters.next(DayOfWeek.SATURDAY)))
                        }
                        val inTenDays =
                            pluralStringResource(R.plurals.ski_planner_onboarding_in_days, IN_TEN_DAYS, IN_TEN_DAYS)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(
                                stringResource(R.string.ski_planner_onboarding_tomorrow) to 1,
                                stringResource(R.string.ski_planner_onboarding_this_weekend) to weekend.toInt(),
                                inTenDays to IN_TEN_DAYS,
                            )
                                .distinctBy { it.second }
                                .forEach { (label, offset) ->
                                    PlannerChip(
                                        label,
                                        startOffset == offset,
                                        { startOffset = offset },
                                        modifier = Modifier.selectionBounce(startOffset == offset),
                                    )
                                }
                        }
                        StartDateLine(LocalDate.now().plusDays(startOffset.toLong()))
                        Stepper(
                            label = stringResource(R.string.ski_planner_onboarding_ski_days),
                            value = days,
                            range = 1..14,
                            onChange = { days = it }
                        )
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 6.dp).staggeredAppear(index = 1),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            stringResource(R.string.ski_planner_onboarding_resort),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        // any wetter.com ski area, or the ones near you (asks for the location)
                        CircleIconButton(
                            Icons.Outlined.Search,
                            stringResource(R.string.ski_planner_onboarding_search_ski_areas),
                            { searching = true }
                        )
                    }
                    // a ski area picked in the search comes first
                    val picked = resortId?.let { id -> viewModel.resort(id)?.takeIf { !it.isLive } }
                    val options = listOfNotNull(picked) + viewModel.repository.resorts().filter { it.isLive }
                    options.forEachIndexed { i, r ->
                        ResortOption(
                            r,
                            selected = r.id == resortId,
                            modifier = Modifier.staggeredAppear(index = i + 2),
                        ) { resortId = r.id }
                        Spacer(Modifier.height(8.dp))
                    }
                }
                Step.GROUP -> StepScaffold(
                    index = 2,
                    title = stringResource(R.string.ski_planner_onboarding_group_title),
                    subtitle = stringResource(R.string.ski_planner_onboarding_group_subtitle),
                    primary = stringResource(R.string.ski_planner_onboarding_continue),
                    onPrimary = { step = Step.SAMPLE },
                    secondary = stringResource(R.string.ski_planner_onboarding_back),
                    onSecondary = { step = Step.TRIP },
                ) {
                    GroupStepContent(
                        groupSize = groupSize,
                        onGroupSizeChange = { groupSize = it },
                        skills = skills,
                        onSkillsChange = { skills = it },
                    )
                }
                Step.SAMPLE -> StepScaffold(
                    index = 3,
                    title = stringResource(R.string.ski_planner_onboarding_sample_title),
                    subtitle = stringResource(R.string.ski_planner_onboarding_sample_subtitle),
                    primary = stringResource(R.string.ski_planner_onboarding_continue),
                    onPrimary = { step = Step.NOTIFY },
                    secondary = stringResource(R.string.ski_planner_onboarding_back),
                    onSecondary = { step = Step.GROUP },
                ) {
                    val sample = viewModel.resort(resortId) ?: viewModel.repository.resorts().first()
                    SampleStepContent(viewModel.repository.eveningBrief(sample.id), sample)
                }
                Step.NOTIFY -> StepScaffold(
                    index = 4,
                    title = stringResource(R.string.ski_planner_onboarding_notify_title),
                    subtitle = stringResource(R.string.ski_planner_onboarding_notify_subtitle),
                    primary = stringResource(R.string.ski_planner_onboarding_notify_turn_on),
                    onPrimary = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && (evening || morning)) {
                            permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            finish(withTrip = true)
                        }
                    },
                    secondary = stringResource(R.string.ski_planner_onboarding_not_now),
                    onSecondary = {
                        evening = false
                        morning = false
                        finish(withTrip = true)
                    },
                ) {
                    NotifyStepContent(
                        evening = evening,
                        onEveningChange = { evening = it },
                        morning = morning,
                        onMorningChange = { morning = it },
                    )
                    // make the map theirs: the two look options, saved right away
                    val settings by viewModel.settings.collectAsStateWithLifecycle()
                    MapLookCard(
                        look = MapLook(snowfall = settings.mapSnowfall, winter = settings.mapWinterLook),
                        onSnowfall = viewModel::setMapSnowfall,
                        onWinterLook = viewModel::setMapWinterLook,
                        modifier = Modifier.padding(top = 16.dp).staggeredAppear(2),
                    )
                }
            }
        }
        // the search opens over the set-up and returns the picked resort
        AnimatedVisibility(
            searching,
            enter = slideInVertically { it / SEARCH_SLIDE_DIVISOR } + fadeIn(),
            exit = slideOutVertically { it / SEARCH_SLIDE_DIVISOR } + fadeOut(),
        ) {
            SkiAreaSearchScreen(
                onPicked = { id, area ->
                    area?.let(viewModel::rememberSkiArea)
                    resortId = id
                    searching = false
                },
                onClose = { searching = false },
            )
        }
    }
}

/** Step 2: group size and skill levels. */
@Composable
private fun GroupStepContent(
    groupSize: Int,
    onGroupSizeChange: (Int) -> Unit,
    skills: Set<SkillLevel>,
    onSkillsChange: (Set<SkillLevel>) -> Unit,
) {
    Stepper(
        label = stringResource(R.string.ski_planner_onboarding_group_size),
        value = groupSize,
        range = 1..12,
        onChange = onGroupSizeChange
    )
    Text(
        stringResource(R.string.ski_planner_onboarding_skill_levels),
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
    )
    SkillLevel.entries.forEachIndexed { i, level ->
        SkillOption(
            level,
            selected = level in skills,
            modifier = Modifier.staggeredAppear(i + 1)
        ) { onSkillsChange(if (level in skills) skills - level else skills + level) }
        Spacer(Modifier.height(8.dp))
    }
}

/** Step 3: a sample evening brief for [resort] and what it tells the user. */
@Composable
private fun SampleStepContent(brief: EveningBrief, resort: Resort) {
    SampleEveningBrief(brief, resort, Modifier.staggeredAppear(0))
    Spacer(Modifier.height(14.dp))
    Column(Modifier.staggeredAppear(index = 2)) {
        Explain(
            stringResource(R.string.ski_planner_onboarding_explain_where),
            stringResource(R.string.ski_planner_onboarding_explain_where_text)
        )
    }
    Column(Modifier.staggeredAppear(index = 3)) {
        Explain(
            stringResource(R.string.ski_planner_onboarding_explain_when),
            stringResource(R.string.ski_planner_onboarding_explain_when_text)
        )
    }
    Column(Modifier.staggeredAppear(index = 4)) {
        Explain(
            stringResource(R.string.ski_planner_onboarding_explain_why),
            stringResource(R.string.ski_planner_onboarding_explain_why_text)
        )
    }
}

/** Step 4: the evening brief and morning update switches. */
@Composable
private fun NotifyStepContent(
    evening: Boolean,
    onEveningChange: (Boolean) -> Unit,
    morning: Boolean,
    onMorningChange: (Boolean) -> Unit,
) {
    Column(Modifier.staggeredAppear(0)) {
        NotifyOption(
            stringResource(R.string.ski_planner_onboarding_evening_brief),
            stringResource(R.string.ski_planner_onboarding_evening_brief_text),
            checked = evening,
            onChange = onEveningChange
        )
    }
    Spacer(Modifier.height(8.dp))
    Column(Modifier.staggeredAppear(1)) {
        NotifyOption(
            stringResource(R.string.ski_planner_onboarding_morning_update),
            stringResource(R.string.ski_planner_onboarding_morning_update_text),
            checked = morning,
            onChange = onMorningChange
        )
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
                                .background(PlannerColors.inkFaint.copy(alpha = PROGRESS_TRACK_ALPHA))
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
                Eyebrow(stringResource(R.string.ski_planner_onboarding_step_of, index, STEP_COUNT))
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
            PrimaryButton(primary, onPrimary, shimmer = true)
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
        border = if (selected) PlannerColors.ink else PlannerColors.cardBorder,
        contentPadding = 14.dp,
        modifier = modifier.selectionBounce(selected).fillMaxWidth().semantics { this.selected = selected },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            WeatherGlyph(resort.weather, Modifier.size(30.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(resort.name, style = MaterialTheme.typography.titleSmall)
                Text(
                    dotted(resort.countryCode, resort.region, formatDriveOrNull(resort.driveMinutes)),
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
                    Icon(Icons.Filled.Check, null, tint = PlannerColors.onPrimary, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun SkillOption(level: SkillLevel, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val (title, sub) = when (level) {
        SkillLevel.BEGINNER ->
            R.string.ski_planner_onboarding_skill_beginner to R.string.ski_planner_onboarding_skill_beginner_text
        SkillLevel.INTERMEDIATE ->
            R.string.ski_planner_onboarding_skill_intermediate to
                R.string.ski_planner_onboarding_skill_intermediate_text
        SkillLevel.ADVANCED ->
            R.string.ski_planner_onboarding_skill_advanced to R.string.ski_planner_onboarding_skill_advanced_text
        SkillLevel.EXPERT ->
            R.string.ski_planner_onboarding_skill_expert to R.string.ski_planner_onboarding_skill_expert_text
    }
    PlannerCard(
        onClick = onClick,
        border = if (selected) PlannerColors.ink else PlannerColors.cardBorder,
        contentPadding = 14.dp,
        modifier = modifier.selectionBounce(selected).fillMaxWidth().semantics { this.selected = selected },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(title), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(sub), style = MaterialTheme.typography.bodySmall)
            }
            Box(
                Modifier.size(
                    22.dp
                ).clip(
                    RoundedCornerShape(6.dp)
                ).background(if (selected) PlannerColors.primary else PlannerColors.surface)
                    .border(
                        1.5.dp,
                        if (selected) PlannerColors.primary else PlannerColors.outline,
                        RoundedCornerShape(6.dp)
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Icon(
                        Icons.Filled.Check,
                        null,
                        tint = PlannerColors.onPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun Stepper(label: String, value: Int, range: IntRange, onChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        StepperButton(
            Icons.Filled.Remove,
            stringResource(R.string.ski_planner_onboarding_stepper_fewer, label),
            enabled = value > range.first
        ) { onChange(value - 1) }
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
        StepperButton(
            Icons.Filled.Add,
            stringResource(R.string.ski_planner_onboarding_stepper_more, label),
            enabled = value < range.last
        ) { onChange(value + 1) }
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
        Modifier.size(
            44.dp
        ).clip(CircleShape).background(PlannerColors.surface).border(1.dp, PlannerColors.outline, CircleShape)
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
private const val PROGRESS_TRACK_ALPHA = 0.35f

/** The pinned buttons sit on a fade from transparent to the page colour. */
private const val CTA_FADE_END = 0.35f

/** "Starts Sunday, 11 Oct", sliding to the new date when the choice changes. */
@Composable
private fun StartDateLine(date: LocalDate) {
    AnimatedContent(
        targetState = date,
        transitionSpec = { dateChange(forward = targetState > initialState) },
        label = "start-date",
    ) { d ->
        Text(
            stringResource(R.string.ski_planner_onboarding_starts, d.format(LongDateFormat)),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@PreviewLightDarkGermanLocale
@Composable
private fun OnboardingTripStepPreview() {
    PlannerPreview { OnboardingScreen(rememberPreviewViewModel(), onFinished = {}) }
}

@PreviewLightDarkGermanLocale
@Composable
private fun OnboardingGroupStepPreview() {
    PlannerPreview {
        StepScaffold(
            index = 2,
            title = stringResource(R.string.ski_planner_onboarding_group_title),
            subtitle = stringResource(R.string.ski_planner_onboarding_group_subtitle),
            primary = stringResource(R.string.ski_planner_onboarding_continue),
            onPrimary = {},
            secondary = stringResource(R.string.ski_planner_onboarding_back),
            onSecondary = {},
        ) {
            GroupStepContent(
                groupSize = PreviewSettings.group?.size ?: DEFAULT_GROUP_SIZE,
                onGroupSizeChange = {},
                skills = PreviewSettings.group?.skills.orEmpty(),
                onSkillsChange = {},
            )
        }
    }
}

@PreviewLightDarkGermanLocale
@Composable
private fun OnboardingSampleStepPreview() {
    val resort = MockSkiData.resorts.first()
    PlannerPreview {
        StepScaffold(
            index = 3,
            title = stringResource(R.string.ski_planner_onboarding_sample_title),
            subtitle = stringResource(R.string.ski_planner_onboarding_sample_subtitle),
            primary = stringResource(R.string.ski_planner_onboarding_continue),
            onPrimary = {},
            secondary = stringResource(R.string.ski_planner_onboarding_back),
            onSecondary = {},
        ) {
            SampleStepContent(MockSkiData.eveningBrief(resort), resort)
        }
    }
}

@PreviewLightDarkGermanLocale
@Composable
private fun OnboardingNotifyStepPreview() {
    PlannerPreview {
        StepScaffold(
            index = STEP_COUNT,
            title = stringResource(R.string.ski_planner_onboarding_notify_title),
            subtitle = stringResource(R.string.ski_planner_onboarding_notify_subtitle),
            primary = stringResource(R.string.ski_planner_onboarding_notify_turn_on),
            onPrimary = {},
            secondary = stringResource(R.string.ski_planner_onboarding_not_now),
            onSecondary = {},
        ) {
            NotifyStepContent(evening = true, onEveningChange = {}, morning = false, onMorningChange = {})
        }
    }
}
