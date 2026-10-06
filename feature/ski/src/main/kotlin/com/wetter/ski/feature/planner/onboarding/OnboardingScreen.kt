package com.wetter.ski.feature.planner.onboarding

import android.Manifest
import android.os.Build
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.planner.PlannerViewModel
import com.wetter.ski.feature.planner.brief.EveningBriefCard
import com.wetter.ski.feature.planner.data.Group
import com.wetter.ski.feature.planner.data.Resort
import com.wetter.ski.feature.planner.data.SkillLevel
import com.wetter.ski.feature.planner.data.Trip
import com.wetter.ski.feature.planner.designsystem.Eyebrow
import com.wetter.ski.feature.planner.designsystem.IllustratedBackground
import com.wetter.ski.feature.planner.designsystem.PlannerCard
import com.wetter.ski.feature.planner.designsystem.PlannerChip
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.PrimaryButton
import com.wetter.ski.feature.planner.designsystem.SecondaryButton
import com.wetter.ski.feature.planner.designsystem.WeatherGlyph
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

private enum class Step { WELCOME, TRIP, GROUP, SAMPLE, NOTIFY }

/**
 * Set-up (journey phase 2, key moment): trip and group, then a sample brief that explains what the
 * user gets, then the notification opt-in (O3). Skipping the trip leads to general mode (O4).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(viewModel: PlannerViewModel, onFinished: () -> Unit) {
    var step by rememberSaveable { mutableStateOf(Step.WELCOME) }
    var resortId by rememberSaveable { mutableStateOf<String?>(viewModel.repository.resorts().first().id) }
    var startOffset by rememberSaveable { mutableIntStateOf(1) }
    var days by rememberSaveable { mutableIntStateOf(1) }
    var groupSize by rememberSaveable { mutableIntStateOf(4) }
    var skills by rememberSaveable { mutableStateOf(setOf(SkillLevel.BEGINNER, SkillLevel.INTERMEDIATE, SkillLevel.ADVANCED)) }
    var evening by rememberSaveable { mutableStateOf(true) }
    var morning by rememberSaveable { mutableStateOf(true) }

    fun finish(withTrip: Boolean) {
        val trip = if (withTrip && resortId != null) Trip(resortId!!, LocalDate.now().plusDays(startOffset.toLong()), days) else null
        viewModel.completeOnboarding(trip, Group(groupSize, skills), evening, morning)
        onFinished()
    }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { finish(withTrip = true) }

    IllustratedBackground(showMountains = step != Step.WELCOME) {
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
                    val weekend = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.SATURDAY)).toEpochDay() - LocalDate.now().toEpochDay()
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Tomorrow" to 1, "This weekend" to weekend.toInt(), "In 10 days" to 10).forEach { (label, offset) ->
                            PlannerChip(label, startOffset == offset, { startOffset = offset })
                        }
                    }
                    Text(
                        "Starts ${LocalDate.now().plusDays(startOffset.toLong()).format(DateTimeFormatter.ofPattern("EEEE, d MMM"))}",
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
                    Eyebrow("Sample · ${sample.name}", Modifier.padding(bottom = 6.dp))
                    EveningBriefCard(viewModel.repository.eveningBrief(sample.id), sample, compact = true, onSeeDayPlan = null)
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

@Composable
private fun Welcome(onStart: () -> Unit, onSkip: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        WelcomeIllustration(Modifier.fillMaxSize())
        Row(Modifier.statusBarsPadding().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(PlannerColors.primary), contentAlignment = Alignment.Center) {
                WeatherGlyph(com.wetter.ski.feature.planner.data.WeatherState.SUNNY, Modifier.size(22.dp))
            }
            Spacer(Modifier.width(8.dp))
            Text("Snowthority", style = MaterialTheme.typography.titleMedium)
        }
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(Color.White).navigationBarsPadding().padding(24.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Box(Modifier.size(18.dp, 5.dp).clip(CircleShape).background(PlannerColors.ink))
                repeat(2) { Box(Modifier.size(5.dp).clip(CircleShape).background(PlannerColors.outline)) }
            }
            Spacer(Modifier.height(16.dp))
            Text("Know where to ski tomorrow.", style = MaterialTheme.typography.displaySmall)
            Spacer(Modifier.height(10.dp))
            Text("One clear plan every evening. What changed, every morning.", style = MaterialTheme.typography.bodyLarge, color = PlannerColors.inkMuted)
            Spacer(Modifier.height(24.dp))
            PrimaryButton("Get started", onStart)
            TextButton(onClick = onSkip, modifier = Modifier.fillMaxWidth()) { Text("I already have an account", color = PlannerColors.primary) }
        }
    }
}

@Composable
private fun StepScaffold(
    index: Int, title: String, subtitle: String, primary: String, onPrimary: () -> Unit, secondary: String, onSecondary: () -> Unit,
    content: @Composable () -> Unit,
) {
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..4).forEach { Box(Modifier.weight(1f).height(4.dp).clip(CircleShape).background(if (it <= index) PlannerColors.primary else Color.White)) }
            }
            Spacer(Modifier.height(22.dp))
            Eyebrow("Set up · step $index of 4")
            Text(title, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = PlannerColors.inkMuted, modifier = Modifier.padding(top = 4.dp, bottom = 18.dp))
            content()
            Spacer(Modifier.height(16.dp))
        }
        Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            PrimaryButton(primary, onPrimary)
            TextButton(onClick = onSecondary, modifier = Modifier.fillMaxWidth()) { Text(secondary, color = PlannerColors.primary) }
        }
    }
}

@Composable
private fun ResortOption(resort: Resort, selected: Boolean, onClick: () -> Unit) {
    PlannerCard(
        onClick = onClick, background = if (selected) PlannerColors.primaryContainer else Color.White,
        border = if (selected) PlannerColors.primary else PlannerColors.outline, contentPadding = 12.dp, modifier = Modifier.fillMaxWidth(),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            WeatherGlyph(resort.weather, Modifier.size(30.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(resort.name, style = MaterialTheme.typography.titleSmall)
                Text("${resort.countryCode} · ${resort.region} · ${formatDrive(resort.driveMinutes)}", style = MaterialTheme.typography.bodySmall)
            }
            if (selected) Icon(Icons.Filled.Check, null, tint = PlannerColors.primary)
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
        onClick = onClick, background = if (selected) PlannerColors.primaryContainer else Color.White,
        border = if (selected) PlannerColors.primary else PlannerColors.outline, contentPadding = 12.dp, modifier = Modifier.fillMaxWidth(),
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
        StepperButton(Icons.Filled.Remove, enabled = value > range.first) { onChange(value - 1) }
        Text("$value", style = MaterialTheme.typography.titleLarge, modifier = Modifier.width(44.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        StepperButton(Icons.Filled.Add, enabled = value < range.last) { onChange(value + 1) }
    }
}

@Composable
private fun StepperButton(icon: androidx.compose.ui.graphics.vector.ImageVector, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(38.dp).clip(CircleShape).background(Color.White).border(1.dp, PlannerColors.outline, CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = if (enabled) PlannerColors.primary else PlannerColors.inkFaint) }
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
    PlannerCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.NotificationsActive, null, tint = PlannerColors.primary)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall)
            }
            Switch(checked, onChange, colors = SwitchDefaults.colors(checkedTrackColor = PlannerColors.primary))
        }
    }
}

fun formatDrive(minutes: Int): String = if (minutes < 60) "$minutes min" else "${minutes / 60} h ${"%02d".format(minutes % 60)}"

/** The moodboard's onboarding illustration: sun, snowy mountain, skier trail, fir trees. */
@Composable
private fun WelcomeIllustration(modifier: Modifier) {
    val sky = remember { listOf(Color(0xFFBFD9F6), Color(0xFFE9F2FC)) }
    androidx.compose.foundation.Canvas(modifier.background(androidx.compose.ui.graphics.Brush.verticalGradient(sky))) {
        // the bottom sheet covers the lower part of the screen, so the scene uses the top 62 %
        val w = size.width; val h = size.height * 0.62f
        drawRect(Color(0xFFF4F8FD), androidx.compose.ui.geometry.Offset(0f, h - 1f), androidx.compose.ui.geometry.Size(w, size.height - h + 1f))
        drawCircle(Color(0xFFFFD36B), 34.dp.toPx(), androidx.compose.ui.geometry.Offset(w * 0.68f, h * 0.22f))
        drawCircle(Color(0x40FFF3C9), 70.dp.toPx(), androidx.compose.ui.geometry.Offset(w * 0.68f, h * 0.22f))
        fun mountain(x0: Float, peakX: Float, peakY: Float, x1: Float, color: Color) {
            val p = androidx.compose.ui.graphics.Path().apply { moveTo(x0, h); lineTo(peakX, peakY); lineTo(x1, h); close() }
            drawPath(p, color)
        }
        mountain(-w * 0.2f, w * 0.25f, h * 0.38f, w * 0.75f, Color(0xFFD5E5F7))
        mountain(w * 0.15f, w * 0.62f, h * 0.24f, w * 1.15f, Color(0xFFF4F8FD))
        val snowCap = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.62f, h * 0.24f); lineTo(w * 0.53f, h * 0.38f); lineTo(w * 0.58f, h * 0.36f); lineTo(w * 0.62f, h * 0.40f)
            lineTo(w * 0.67f, h * 0.36f); lineTo(w * 0.72f, h * 0.38f); close()
        }
        drawPath(snowCap, Color.White)
        val trail = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.60f, h * 0.45f); cubicTo(w * 0.40f, h * 0.55f, w * 0.75f, h * 0.65f, w * 0.45f, h * 0.80f)
        }
        drawPath(trail, Color(0xFF9DBCE0), style = androidx.compose.ui.graphics.drawscope.Stroke(3.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(14f, 10f))))
        listOf(0.08f, 0.16f, 0.88f, 0.94f).forEachIndexed { i, fx ->
            val base = h * (0.88f + (i % 2) * 0.04f); val tw = 16.dp.toPx(); val th = 46.dp.toPx()
            val tree = androidx.compose.ui.graphics.Path().apply { moveTo(w * fx, base - th); lineTo(w * fx - tw, base); lineTo(w * fx + tw, base); close() }
            drawPath(tree, Color(0xFF3E5C76))
        }
    }
}
