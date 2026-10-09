package com.wetter.ski.feature.planner.onboarding

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.planner.PlannerViewModel
import com.wetter.ski.feature.planner.brief.SampleEveningBrief
import com.wetter.ski.feature.planner.data.Group
import com.wetter.ski.feature.planner.data.Resort
import com.wetter.ski.feature.planner.data.SkillLevel
import com.wetter.ski.feature.planner.data.Trip
import com.wetter.ski.feature.planner.designsystem.Eyebrow
import com.wetter.ski.feature.planner.designsystem.PhotoHeaderScreen
import com.wetter.ski.feature.planner.designsystem.glass
import com.wetter.ski.feature.R
import androidx.compose.ui.unit.sp
import com.wetter.ski.feature.planner.designsystem.PlannerCard
import com.wetter.ski.feature.planner.designsystem.PlannerChip
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.PrimaryButton
import com.wetter.ski.feature.planner.designsystem.WeatherGlyph
import com.wetter.ski.feature.planner.LongDateFormat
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
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(viewModel: PlannerViewModel, onFinished: () -> Unit) {
    // "Change trip" / "Add trip" open the set-up again: start from what is saved, not from the defaults
    val saved = remember { viewModel.settings.value }
    val editing = saved.onboardingDone
    var step by rememberSaveable { mutableStateOf(if (editing) Step.TRIP else Step.WELCOME) }
    var resortId by rememberSaveable { mutableStateOf<String?>(saved.trip?.resortId ?: viewModel.repository.resorts().first().id) }
    var startOffset by rememberSaveable {
        mutableIntStateOf(saved.trip?.let { ChronoUnit.DAYS.between(LocalDate.now(), it.startDate).toInt().coerceAtLeast(0) } ?: 1)
    }
    var days by rememberSaveable { mutableIntStateOf(saved.trip?.days ?: 1) }
    var groupSize by rememberSaveable { mutableIntStateOf(saved.group?.size ?: 4) }
    var skills by rememberSaveable { mutableStateOf(saved.group?.skills ?: setOf(SkillLevel.BEGINNER, SkillLevel.INTERMEDIATE, SkillLevel.ADVANCED)) }
    var evening by rememberSaveable { mutableStateOf(if (editing) saved.eveningBrief else true) }
    var morning by rememberSaveable { mutableStateOf(if (editing) saved.morningUpdate else true) }

    fun finish(withTrip: Boolean) {
        val trip = if (withTrip && resortId != null) Trip(resortId!!, LocalDate.now().plusDays(startOffset.toLong()), days) else null
        viewModel.completeOnboarding(trip, Group(groupSize, skills), evening, morning)
        onFinished()
    }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { finish(withTrip = true) }
    val firstStep = if (editing) Step.TRIP else Step.WELCOME
    // back from the first step of an edit leaves without changes
    BackHandler(enabled = step != Step.WELCOME) { if (step == firstStep) onFinished() else step = Step.entries[step.ordinal - 1] }

    Box(Modifier.fillMaxSize().background(PlannerColors.page)) {
        AnimatedContent(targetState = step, label = "onboarding") { current ->
            when (current) {
                Step.WELCOME -> Welcome(onStart = { step = Step.TRIP }, onSkip = { finish(withTrip = false) })
                Step.TRIP -> StepScaffold(
                    index = 1, title = "Where are you going?", subtitle = "We plan each ski day around this resort.",
                    primary = "Continue", onPrimary = { step = Step.GROUP },
                    secondary = "No trip yet, just show me snow", onSecondary = { resortId = null; step = Step.GROUP },
                ) {
                    viewModel.repository.resorts().filter { it.isLive }.forEach { r ->
                        ResortOption(r, selected = r.id == resortId) { resortId = r.id }
                        Spacer(Modifier.height(8.dp))
                    }
                    Text("When?", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 10.dp, bottom = 8.dp))
                    // on a Saturday or Sunday "this weekend" is today, not the next one
                    val today = LocalDate.now()
                    val weekend = if (today.dayOfWeek >= DayOfWeek.SATURDAY) 0L else ChronoUnit.DAYS.between(today, today.with(TemporalAdjusters.next(DayOfWeek.SATURDAY)))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Tomorrow" to 1, "This weekend" to weekend.toInt(), "In 10 days" to 10).distinctBy { it.second }.forEach { (label, offset) ->
                            PlannerChip(label, startOffset == offset, { startOffset = offset })
                        }
                    }
                    Text(
                        "Starts ${LocalDate.now().plusDays(startOffset.toLong()).format(LongDateFormat)}",
                        style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp),
                    )
                    Stepper(label = "Ski days", value = days, range = 1..14, onChange = { days = it })
                }
                Step.GROUP -> StepScaffold(
                    index = 2, title = "Who's coming?", subtitle = "We match resorts and runs to everyone's level.",
                    primary = "Continue", onPrimary = { step = Step.SAMPLE }, secondary = "Back", onSecondary = { step = Step.TRIP },
                ) {
                    Stepper(label = "People in the group", value = groupSize, range = 1..12, onChange = { groupSize = it })
                    Text("Skill levels in the group", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
                    SkillLevel.entries.forEach { level ->
                        SkillOption(level, selected = level in skills) { skills = if (level in skills) skills - level else skills + level }
                        Spacer(Modifier.height(8.dp))
                    }
                }
                Step.SAMPLE -> StepScaffold(
                    index = 3, title = "Your evening brief", subtitle = "Every evening at 19:00, one clear plan for tomorrow.",
                    primary = "Continue", onPrimary = { step = Step.NOTIFY }, secondary = "Back", onSecondary = { step = Step.GROUP },
                ) {
                    val sample = viewModel.resort(resortId) ?: viewModel.repository.resorts().first()
                    SampleEveningBrief(viewModel.repository.eveningBrief(sample.id), sample)
                    Spacer(Modifier.height(14.dp))
                    Explain("Where", "The resort and side of the mountain that fits tomorrow's weather and your group.")
                    Explain("When", "First lift, the best hours, and when to leave home.")
                    Explain("Why, and how sure", "What the plan is based on and how fresh the data is.")
                }
                Step.NOTIFY -> StepScaffold(
                    index = 4, title = "Get it without opening the app", subtitle = "Two short notifications. You can change this any time.",
                    primary = "Turn on notifications",
                    onPrimary = {
                        if (Build.VERSION.SDK_INT >= 33 && (evening || morning)) permission.launch(Manifest.permission.POST_NOTIFICATIONS) else finish(withTrip = true)
                    },
                    secondary = "Not now", onSecondary = { evening = false; morning = false; finish(withTrip = true) },
                ) {
                    NotifyOption("Evening brief", "Every evening at 19:00 · where to ski tomorrow", evening) { evening = it }
                    Spacer(Modifier.height(8.dp))
                    NotifyOption("Morning update", "Every ski morning at 06:30 · only what changed overnight", morning) { morning = it }
                }
            }
        }
    }
}

/** Moodboard version 3 onboarding: full-bleed skier photo, navy gradient, white text and buttons. */
@Composable
private fun Welcome(onStart: () -> Unit, onSkip: () -> Unit) {
    com.wetter.ski.feature.planner.designsystem.StatusBarIcons(dark = false)
    Box(Modifier.fillMaxSize().background(PlannerColors.primary)) {
        androidx.compose.foundation.Image(
            androidx.compose.ui.res.painterResource(R.drawable.planner_bg_onboarding), contentDescription = null,
            contentScale = androidx.compose.ui.layout.ContentScale.Crop, alignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxWidth().fillMaxSize(0.78f),
        )
        Box(
            Modifier.fillMaxSize().background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    0f to Color(0x661A253B), 0.16f to Color.Transparent, 0.42f to Color.Transparent, 0.62f to Color(0xB31C2840), 0.78f to Color(0xF01A253B), 1f to PlannerColors.primary,
                ),
            ),
        )
        Row(Modifier.statusBarsPadding().padding(22.dp), verticalAlignment = Alignment.CenterVertically) {
            AppMark(Modifier.size(42.dp))
            Spacer(Modifier.width(10.dp))
            Text("Snowthority", style = MaterialTheme.typography.headlineSmall, color = Color.White)
        }
        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding().padding(horizontal = 24.dp, vertical = 16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(28.dp, 6.dp).clip(CircleShape).background(Color.White))
                repeat(2) { Box(Modifier.size(6.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.5f))) }
            }
            Spacer(Modifier.height(18.dp))
            Text("Know where to ski tomorrow.", style = MaterialTheme.typography.displaySmall, color = Color.White, fontSize = 40.sp, lineHeight = 44.sp)
            Spacer(Modifier.height(12.dp))
            Text("One clear plan every evening. What changed, every morning.", style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.9f), fontSize = 18.sp, lineHeight = 25.sp)
            Spacer(Modifier.height(28.dp))
            Box(
                Modifier.fillMaxWidth().height(58.dp).clip(RoundedCornerShape(29.dp)).background(Color.White).clickable(onClick = onStart),
                contentAlignment = Alignment.Center,
            ) { Text("Get started", style = MaterialTheme.typography.titleMedium, color = PlannerColors.ink, fontSize = 17.sp) }
            TextButton(onClick = onSkip, modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                Text("I already have an account", color = Color.White, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

/** Small app mark (mountain and sun) used on the onboarding photo. */
@Composable
private fun AppMark(modifier: Modifier) {
    androidx.compose.foundation.Canvas(modifier.clip(RoundedCornerShape(12.dp)).background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFF3B5A8C), PlannerColors.primary)))) {
        val w = size.width; val h = size.height
        drawCircle(Color(0xFFF6C35B), w * 0.13f, androidx.compose.ui.geometry.Offset(w * 0.34f, h * 0.36f))
        val m = androidx.compose.ui.graphics.Path().apply { moveTo(w * 0.18f, h * 0.8f); lineTo(w * 0.56f, h * 0.24f); lineTo(w * 0.86f, h * 0.8f); close() }
        drawPath(m, Color(0xFFF2D49B))
        val shade = androidx.compose.ui.graphics.Path().apply { moveTo(w * 0.56f, h * 0.24f); lineTo(w * 0.86f, h * 0.8f); lineTo(w * 0.6f, h * 0.8f); close() }
        drawPath(shade, Color(0xFFC9DBF0))
    }
}

@Composable
private fun StepScaffold(
    index: Int, title: String, subtitle: String, primary: String, onPrimary: () -> Unit, secondary: String, onSecondary: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        PhotoHeaderScreen(
            photo = R.drawable.planner_bg_resorts,
            topBar = {
                Row(Modifier.weight(1f).glass(RoundedCornerShape(20.dp)).padding(horizontal = 14.dp, vertical = 14.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..4).forEach { Box(Modifier.weight(1f).height(5.dp).clip(CircleShape).background(if (it <= index) PlannerColors.ink else Color.White.copy(alpha = 0.7f))) }
                }
            },
        ) {
            Eyebrow("Set up · step $index of 4")
            Text(title, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = PlannerColors.inkMuted, modifier = Modifier.padding(top = 4.dp, bottom = 18.dp))
            content()
            Spacer(Modifier.height(170.dp))
        }
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .background(androidx.compose.ui.graphics.Brush.verticalGradient(0f to PlannerColors.page.copy(alpha = 0f), 0.35f to PlannerColors.page, 1f to PlannerColors.page))
                .navigationBarsPadding().padding(start = 20.dp, end = 20.dp, top = 40.dp, bottom = 8.dp),
        ) {
            PrimaryButton(primary, onPrimary)
            TextButton(onClick = onSecondary, modifier = Modifier.fillMaxWidth()) { Text(secondary, color = PlannerColors.ink, style = MaterialTheme.typography.titleSmall) }
        }
    }
}

@Composable
private fun ResortOption(resort: Resort, selected: Boolean, onClick: () -> Unit) {
    PlannerCard(
        onClick = onClick, border = if (selected) PlannerColors.ink else Color.White, contentPadding = 14.dp,
        modifier = Modifier.fillMaxWidth().semantics { this.selected = selected },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            WeatherGlyph(resort.weather, Modifier.size(30.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(resort.name, style = MaterialTheme.typography.titleSmall)
                Text("${resort.countryCode} · ${resort.region} · ${formatDrive(resort.driveMinutes)}", style = MaterialTheme.typography.bodySmall)
            }
            if (selected) Box(Modifier.size(26.dp).clip(CircleShape).background(PlannerColors.ink), contentAlignment = Alignment.Center) { Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(16.dp)) }
        }
    }
}

@Composable
private fun SkillOption(level: SkillLevel, selected: Boolean, onClick: () -> Unit) {
    val (title, sub) = when (level) {
        SkillLevel.BEGINNER -> "Beginner" to "Blue runs, wide and gentle"
        SkillLevel.INTERMEDIATE -> "Intermediate" to "Red runs with confidence"
        SkillLevel.ADVANCED -> "Advanced" to "Black runs, any snow"
        SkillLevel.EXPERT -> "Expert" to "Off-piste and steep terrain"
    }
    PlannerCard(
        onClick = onClick, border = if (selected) PlannerColors.ink else Color.White, contentPadding = 14.dp,
        modifier = Modifier.fillMaxWidth().semantics { this.selected = selected },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(sub, style = MaterialTheme.typography.bodySmall)
            }
            Box(
                Modifier.size(22.dp).clip(RoundedCornerShape(6.dp)).background(if (selected) PlannerColors.primary else Color.White)
                    .border(1.5.dp, if (selected) PlannerColors.primary else PlannerColors.outline, RoundedCornerShape(6.dp)),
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
        Text("$value", style = MaterialTheme.typography.titleLarge, modifier = Modifier.width(44.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        StepperButton(Icons.Filled.Add, "More: $label", enabled = value < range.last) { onChange(value + 1) }
    }
}

@Composable
private fun StepperButton(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(44.dp).clip(CircleShape).background(Color.White).border(1.dp, PlannerColors.outline, CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, description, tint = if (enabled) PlannerColors.primary else PlannerColors.inkFaint) }
}

@Composable
private fun Explain(title: String, text: String) {
    Row(Modifier.padding(vertical = 6.dp)) {
        Box(Modifier.padding(top = 3.dp).size(18.dp).clip(CircleShape).background(PlannerColors.primaryContainer), contentAlignment = Alignment.Center) {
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
            Icon(Icons.Outlined.NotificationsActive, null, tint = PlannerColors.primary)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall)
            }
            Switch(checked, null, colors = SwitchDefaults.colors(checkedTrackColor = PlannerColors.ink, checkedThumbColor = Color.White))
        }
    }
}
