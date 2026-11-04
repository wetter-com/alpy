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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.core.host.ConsentProvider
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.PlannerViewModel
import com.wetter.ski.feature.planner.ShortDateFormat
import com.wetter.ski.feature.planner.consent.PrivacyCard
import com.wetter.ski.feature.planner.data.DemoPhase
import com.wetter.ski.feature.planner.data.Freshness
import com.wetter.ski.feature.planner.data.SkillLevel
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
import com.wetter.ski.feature.planner.designsystem.staggeredAppear
import com.wetter.ski.feature.planner.map.MapLook
import com.wetter.ski.feature.planner.map.MapLookCard
import com.wetter.ski.feature.planner.preview.PlannerPreview
import com.wetter.ski.feature.planner.preview.PreviewLightDarkGermanLocale
import com.wetter.ski.feature.planner.preview.PreviewSettings
import com.wetter.ski.feature.planner.preview.rememberPreviewViewModel
import org.koin.compose.koinInject

/** Profile: trip, group, notifications, favourites, data sources and the demo clock. */
@Suppress("LongMethod")
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileTab(
    viewModel: PlannerViewModel,
    onEditTrip: () -> Unit,
    onOpenResort: (String) -> Unit,
    onPlayGame: () -> Unit,
) {
    val s by viewModel.settings.collectAsStateWithLifecycle()
    val permission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
        viewModel::onNotificationPermission,
    )
    fun ensurePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val consent: ConsentProvider = koinInject()
    val consentState by consent.state.collectAsStateWithLifecycle()

    PhotoHeaderScreen(photo = R.drawable.ski_planner_bg_evening) {
        Eyebrow(stringResource(R.string.ski_planner_profile_eyebrow))
        Text(stringResource(R.string.ski_planner_profile_title), style = MaterialTheme.typography.displaySmall)

        SectionHeader(
            stringResource(R.string.ski_planner_profile_section_trip),
            action = stringResource(R.string.ski_planner_profile_trip_change),
            onAction = onEditTrip
        )
        PlannerCard(Modifier.staggeredAppear(index = 0).fillMaxWidth()) {
            val trip = s.trip
            if (trip == null) {
                Text(stringResource(R.string.ski_planner_profile_no_trip), style = MaterialTheme.typography.titleSmall)
                Text(
                    stringResource(R.string.ski_planner_profile_no_trip_hint),
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                val resort = viewModel.resort(trip.resortId)
                Text(resort?.name ?: trip.resortId, style = MaterialTheme.typography.titleMedium)
                Text(
                    pluralStringResource(
                        R.plurals.ski_planner_profile_trip_days,
                        trip.days,
                        trip.startDate.format(ShortDateFormat),
                        trip.days
                    ),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        SectionHeader(stringResource(R.string.ski_planner_profile_section_group))
        PlannerCard(Modifier.staggeredAppear(index = 1).fillMaxWidth()) {
            val g = s.group
            KeyValueRow(stringResource(R.string.ski_planner_profile_people), "${g?.size ?: "–"}")
            HorizontalDivider(color = PlannerColors.outline)
            val skills = g?.skills?.sortedBy { it.ordinal }?.map { stringResource(it.labelRes()) }
            KeyValueRow(stringResource(R.string.ski_planner_profile_skill_levels), skills?.joinToString() ?: "–")
        }

        SectionHeader(stringResource(R.string.ski_planner_profile_section_notifications))
        PlannerCard(Modifier.staggeredAppear(index = 2).fillMaxWidth()) {
            ToggleRow(
                stringResource(R.string.ski_planner_profile_evening_title),
                stringResource(R.string.ski_planner_profile_evening_subtitle),
                s.eveningBrief
            ) {
                viewModel.setNotifications(evening = it)
                if (it) ensurePermission()
            }
            HorizontalDivider(color = PlannerColors.outline)
            ToggleRow(
                stringResource(R.string.ski_planner_profile_morning_title),
                stringResource(R.string.ski_planner_profile_morning_subtitle),
                s.morningUpdate
            ) {
                viewModel.setNotifications(morning = it)
                if (it) ensurePermission()
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SecondaryButton(stringResource(R.string.ski_planner_profile_test_evening), {
                    ensurePermission()
                    viewModel.sendSampleEveningBrief()
                }, Modifier.weight(1f))
                SecondaryButton(stringResource(R.string.ski_planner_profile_test_morning), {
                    ensurePermission()
                    viewModel.sendSampleMorningUpdate()
                }, Modifier.weight(1f))
            }
        }

        SectionHeader(stringResource(R.string.ski_planner_alerts_section))
        PlannerCard(Modifier.staggeredAppear(index = 3).fillMaxWidth()) {
            ToggleRow(
                stringResource(R.string.ski_planner_alerts_powder_title),
                stringResource(R.string.ski_planner_alerts_powder_subtitle),
                s.powderAlerts,
            ) {
                viewModel.setAlerts(powder = it)
                if (it) ensurePermission()
            }
            HorizontalDivider(color = PlannerColors.outline)
            ToggleRow(
                stringResource(R.string.ski_planner_alerts_safety_title),
                stringResource(R.string.ski_planner_alerts_safety_subtitle),
                s.safetyAlerts,
            ) {
                viewModel.setAlerts(safety = it)
                if (it) ensurePermission()
            }
        }

        Spacer(Modifier.height(20.dp))
        MapLookCard(
            look = MapLook(snowfall = s.mapSnowfall, style = s.mapStyle),
            onSnowfall = viewModel::setMapSnowfall,
            onStyle = viewModel::setMapStyle,
            modifier = Modifier.staggeredAppear(index = 4),
        )

        if (s.favourites.isNotEmpty()) {
            SectionHeader(stringResource(R.string.ski_planner_profile_section_favourites))
            PlannerCard(Modifier.staggeredAppear(index = 4).fillMaxWidth()) {
                s.favourites.mapNotNull(viewModel::resort).forEachIndexed { i, r ->
                    if (i > 0) HorizontalDivider(color = PlannerColors.outline)
                    TextButton(onClick = { onOpenResort(r.id) }, modifier = Modifier.fillMaxWidth()) {
                        Text(r.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        Text(
                            stringResource(R.string.ski_planner_profile_fresh_snow, r.newSnowCm),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        SectionHeader(stringResource(R.string.ski_game_profile_section))
        PlannerCard(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.ski_game_title), style = MaterialTheme.typography.titleSmall)
                    Text(stringResource(R.string.ski_game_profile_subtitle), style = MaterialTheme.typography.bodySmall)
                }
                SecondaryButton(stringResource(R.string.ski_game_play), onPlayGame)
            }
        }

        SectionHeader(stringResource(R.string.ski_planner_profile_section_privacy))
        PrivacyCard(consentState, consent)

        SectionHeader(stringResource(R.string.ski_planner_profile_section_demo_clock))
        PlannerCard(Modifier.staggeredAppear(index = 5).fillMaxWidth()) {
            Text(
                stringResource(R.string.ski_planner_profile_demo_clock_hint),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    DemoPhase.AUTO to stringResource(R.string.ski_planner_profile_demo_real_time),
                    DemoPhase.COUNTDOWN to stringResource(R.string.ski_planner_profile_demo_countdown),
                    DemoPhase.EVENING to stringResource(R.string.ski_planner_profile_demo_evening),
                    DemoPhase.MORNING to stringResource(R.string.ski_planner_profile_demo_morning),
                    DemoPhase.SKI_DAY to stringResource(R.string.ski_planner_profile_demo_ski_day)
                ).forEach { (phase, label) ->
                    PlannerChip(label, s.demoPhase == phase, { viewModel.setDemoPhase(phase) })
                }
            }
        }

        SectionHeader(stringResource(R.string.ski_planner_profile_section_data_sources))
        PlannerCard(Modifier.staggeredAppear(index = 6).fillMaxWidth()) {
            Text(
                stringResource(R.string.ski_planner_profile_data_sources_hint),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FreshnessChip(Freshness.Live(minutesAgo = 4))
                FreshnessChip(Freshness.Updated("18:05"))
                FreshnessChip(
                    Freshness.Fallback(
                        stringResource(R.string.ski_planner_profile_sample_lifts),
                        stringResource(R.string.ski_planner_profile_sample_lifts_age),
                        "TouriSpo"
                    )
                )
                FreshnessChip(
                    Freshness.CouldChange(stringResource(R.string.ski_planner_profile_sample_forecast_changed))
                )
                FreshnessChip(
                    Freshness.Degraded(
                        stringResource(R.string.ski_planner_profile_sample_website_down),
                        stringResource(R.string.ski_planner_profile_sample_last_night)
                    )
                )
            }
            Text(
                stringResource(R.string.ski_planner_profile_attribution),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 10.dp)
            )
        }

        Spacer(Modifier.height(16.dp))
        TextButton(onClick = viewModel::restartOnboarding, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.ski_planner_profile_restart), color = PlannerColors.bad)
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

private fun SkillLevel.labelRes(): Int = when (this) {
    SkillLevel.BEGINNER -> R.string.ski_planner_profile_skill_beginner
    SkillLevel.INTERMEDIATE -> R.string.ski_planner_profile_skill_intermediate
    SkillLevel.ADVANCED -> R.string.ski_planner_profile_skill_advanced
    SkillLevel.EXPERT -> R.string.ski_planner_profile_skill_expert
}

@PreviewLightDarkGermanLocale
@Composable
private fun ProfileTabPreview() {
    PlannerPreview {
        ProfileTab(rememberPreviewViewModel(), onEditTrip = {}, onOpenResort = {}, onPlayGame = {})
    }
}

@PreviewLightDarkGermanLocale
@Composable
private fun ProfileTabWithoutTripPreview() {
    PlannerPreview {
        ProfileTab(
            rememberPreviewViewModel(PreviewSettings.copy(trip = null, group = null, favourites = emptySet())),
            onEditTrip = {},
            onOpenResort = {},
            onPlayGame = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun ToggleRowPreview() {
    PlannerPreview {
        Column(Modifier.padding(16.dp)) {
            ToggleRow("Abend-Briefing", "Schnee, Lifte und Wetter für morgen", checked = true, onChange = {})
            ToggleRow("Morgen-Update", "Was sich über Nacht geändert hat", checked = false, onChange = {})
        }
    }
}
