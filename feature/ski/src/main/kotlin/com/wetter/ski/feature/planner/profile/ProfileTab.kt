package com.wetter.ski.feature.planner.profile

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.core.host.ConsentProvider
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.PlannerViewModel
import com.wetter.ski.feature.planner.consent.PrivacyCard
import com.wetter.ski.feature.planner.data.DemoPhase
import com.wetter.ski.feature.planner.data.Freshness
import com.wetter.ski.feature.planner.designsystem.Eyebrow
import com.wetter.ski.feature.planner.designsystem.FreshnessChip
import com.wetter.ski.feature.planner.designsystem.KeyValueRow
import com.wetter.ski.feature.planner.designsystem.PhotoHeaderScreen
import com.wetter.ski.feature.planner.designsystem.PlannerCard
import com.wetter.ski.feature.planner.designsystem.PlannerChip
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.SecondaryButton
import com.wetter.ski.feature.planner.designsystem.SectionHeader
import com.wetter.ski.feature.planner.designsystem.plannerSwitchColors
import org.koin.compose.koinInject

/** Profile: trip, group, notifications, favourites, data sources and the demo clock. */
@Suppress("LongMethod")
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileTab(viewModel: PlannerViewModel, onEditTrip: () -> Unit, onOpenResort: (String) -> Unit) {
    val s by viewModel.settings.collectAsStateWithLifecycle()
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    fun ensurePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val consent: ConsentProvider = koinInject()
    val consentState by consent.state.collectAsStateWithLifecycle()

    PhotoHeaderScreen(photo = R.drawable.ski_planner_bg_evening) {
        Eyebrow("Your set-up")
        Text("Profile", style = MaterialTheme.typography.displaySmall)

        SectionHeader("Trip", action = "Change", onAction = onEditTrip)
        PlannerCard(Modifier.fillMaxWidth()) {
            val trip = s.trip
            if (trip == null) {
                Text("No trip yet · general mode", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Add a trip to get the evening brief and morning update.",
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                val resort = viewModel.resort(trip.resortId)
                Text(resort?.name ?: trip.resortId, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${trip.startDate.format(
                        com.wetter.ski.feature.planner.ShortDateFormat
                    )} · ${trip.days} ski day${if (trip.days > 1) "s" else ""}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        SectionHeader("Group")
        PlannerCard(Modifier.fillMaxWidth()) {
            val g = s.group
            KeyValueRow("People", "${g?.size ?: "–"}")
            HorizontalDivider(color = PlannerColors.outline)
            KeyValueRow("Skill levels", g?.skills?.sortedBy { it.ordinal }?.joinToString { it.name.lowercase() } ?: "–")
        }

        SectionHeader("Notifications")
        PlannerCard(Modifier.fillMaxWidth()) {
            ToggleRow("Evening brief · 19:00", "Where to ski tomorrow, when and why", s.eveningBrief) {
                viewModel.setNotifications(evening = it)
                if (it) ensurePermission()
            }
            HorizontalDivider(color = PlannerColors.outline)
            ToggleRow("Morning update · 06:30", "Only what changed overnight", s.morningUpdate) {
                viewModel.setNotifications(morning = it)
                if (it) ensurePermission()
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SecondaryButton("Test evening", {
                    ensurePermission()
                    viewModel.sendSampleEveningBrief()
                }, Modifier.weight(1f))
                SecondaryButton("Test morning", {
                    ensurePermission()
                    viewModel.sendSampleMorningUpdate()
                }, Modifier.weight(1f))
            }
        }

        if (s.favourites.isNotEmpty()) {
            SectionHeader("Favourite resorts")
            PlannerCard(Modifier.fillMaxWidth()) {
                s.favourites.mapNotNull(viewModel::resort).forEachIndexed { i, r ->
                    if (i > 0) HorizontalDivider(color = PlannerColors.outline)
                    TextButton(onClick = { onOpenResort(r.id) }, modifier = Modifier.fillMaxWidth()) {
                        Text(r.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        Text("${r.newSnowCm} cm fresh", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        SectionHeader("Privacy")
        PrivacyCard(consentState, consent)

        SectionHeader("Demo clock")
        PlannerCard(Modifier.fillMaxWidth()) {
            Text(
                "Show the Brief tab as it looks at a given moment of the trip.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    DemoPhase.AUTO to "Real time",
                    DemoPhase.COUNTDOWN to "10 days before",
                    DemoPhase.EVENING to "Evening 19:00",
                    DemoPhase.MORNING to "Morning 07:00",
                    DemoPhase.SKI_DAY to "Ski day 12:55"
                ).forEach { (phase, label) ->
                    PlannerChip(label, s.demoPhase == phase, { viewModel.setDemoPhase(phase) })
                }
            }
        }

        SectionHeader("Data sources")
        PlannerCard(Modifier.fillMaxWidth()) {
            Text(
                "Every screen shows how fresh its data is. Sources in this preview are mocked.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FreshnessChip(Freshness.Live(minutesAgo = 4))
                FreshnessChip(Freshness.Updated("18:05"))
                FreshnessChip(Freshness.Fallback("Lifts", "3 h old", "TouriSpo"))
                FreshnessChip(Freshness.CouldChange("forecast changed overnight"))
                FreshnessChip(Freshness.Degraded("resort website not answering", "last night"))
            }
            Text(
                "Pistes and lifts © OpenStreetMap contributors · weather wetter.com",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 10.dp)
            )
        }

        Spacer(Modifier.height(16.dp))
        TextButton(onClick = viewModel::restartOnboarding, modifier = Modifier.fillMaxWidth()) {
            Text("Restart set-up", color = PlannerColors.bad)
        }
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    // the whole row is the switch, so TalkBack reads its title with the state
    Row(
        Modifier.fillMaxWidth().toggleable(
            checked,
            role = Role.Switch,
            onValueChange = onChange
        ).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked, null, colors = plannerSwitchColors())
    }
}
