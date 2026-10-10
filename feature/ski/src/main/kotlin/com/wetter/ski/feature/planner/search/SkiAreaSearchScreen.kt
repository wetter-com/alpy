package com.wetter.ski.feature.planner.search

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.data.PickedSkiArea
import com.wetter.ski.feature.planner.data.SkiAreaHit
import com.wetter.ski.feature.planner.designsystem.BackButton
import com.wetter.ski.feature.planner.designsystem.Eyebrow
import com.wetter.ski.feature.planner.designsystem.GondolaLoader
import com.wetter.ski.feature.planner.designsystem.PhotoHeaderScreen
import com.wetter.ski.feature.planner.designsystem.PlannerCard
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.RiskNote
import com.wetter.ski.feature.planner.designsystem.SecondaryButton
import com.wetter.ski.feature.planner.designsystem.glass
import com.wetter.ski.feature.planner.designsystem.staggeredAppear
import org.koin.androidx.compose.koinViewModel

/**
 * Search for any ski area wetter.com knows (search as you type) and, with the user's permission, the ski areas near
 * them. Opening it asks for the approximate location.
 */
@Composable
fun SkiAreaSearchScreen(
    onPicked: (resortId: String, area: PickedSkiArea?) -> Unit,
    onClose: () -> Unit,
    viewModel: SkiAreaSearchViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val focus = remember { FocusRequester() }
    // precise and approximate together: Android 12+ lets the user choose, either one is enough for "near you"
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        viewModel.onLocationPermission(result.values.any { it })
        focus.requestFocus()
    }
    BackHandler(onBack = onClose)
    LaunchedEffect(Unit) {
        if (state.nearbyState != NearbyState.WAITING_FOR_PERMISSION) return@LaunchedEffect
        val granted = LocationPermissions.any {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
        if (granted) {
            viewModel.onLocationPermission(true)
            focus.requestFocus()
        } else {
            permission.launch(LocationPermissions)
        }
    }

    PhotoHeaderScreen(
        photo = R.drawable.ski_planner_bg_resorts,
        topBar = {
            BackButton(onClose)
            Spacer(Modifier.width(10.dp))
            SearchField(state.query, viewModel::onQueryChange, Modifier.weight(1f).focusRequester(focus))
        },
    ) {
        Eyebrow(stringResource(R.string.ski_planner_search_eyebrow))
        Text(
            stringResource(R.string.ski_planner_search_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 2.dp)
        )
        Text(
            stringResource(R.string.ski_planner_search_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = PlannerColors.inkMuted,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
        )
        val pick = { hit: SkiAreaHit -> viewModel.pick(hit, onPicked) }
        if (state.query.trim().length >= 2) {
            Results(state, pick)
        } else {
            Nearby(
                state,
                onAllowLocation = { permission.launch(LocationPermissions) },
                onPick = pick
            )
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit, modifier: Modifier) {
    Row(
        modifier.height(52.dp).glass(RoundedCornerShape(26.dp)).padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Outlined.Search, null, tint = PlannerColors.ink, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    stringResource(R.string.ski_planner_search_hint),
                    style = MaterialTheme.typography.bodyLarge,
                    color = PlannerColors.inkMuted
                )
            }
            BasicTextField(
                query,
                onQueryChange,
                Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = TextStyle(fontSize = 16.sp, color = PlannerColors.ink),
                cursorBrush = SolidColor(PlannerColors.ink),
            )
        }
        if (query.isNotEmpty()) {
            IconButton(onClick = { onQueryChange("") }) {
                Icon(
                    Icons.Outlined.Close,
                    stringResource(R.string.ski_planner_search_clear),
                    tint = PlannerColors.inkMuted
                )
            }
        }
    }
}

@Composable
private fun Results(state: SkiAreaSearchUiState, onPick: (SkiAreaHit) -> Unit) {
    when {
        state.searching && state.results.isEmpty() -> Box(
            Modifier.fillMaxWidth().padding(top = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            GondolaLoader()
        }
        state.results.isEmpty() -> RiskNote(stringResource(R.string.ski_planner_search_no_results))
        else -> HitList(state.results, state.pickingId, onPick)
    }
}

@Composable
private fun Nearby(state: SkiAreaSearchUiState, onAllowLocation: () -> Unit, onPick: (SkiAreaHit) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 10.dp)) {
        Icon(Icons.Outlined.MyLocation, null, tint = PlannerColors.ink, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.ski_planner_search_near_you), style = MaterialTheme.typography.titleLarge)
    }
    when (state.nearbyState) {
        NearbyState.WAITING_FOR_PERMISSION, NearbyState.LOCATING ->
            Box(Modifier.fillMaxWidth().padding(top = 12.dp), contentAlignment = Alignment.Center) { GondolaLoader() }
        NearbyState.FOUND -> HitList(state.nearby, state.pickingId, onPick)
        NearbyState.UNAVAILABLE -> RiskNote(stringResource(R.string.ski_planner_search_nearby_unavailable))
        NearbyState.DENIED -> PlannerCard(Modifier.fillMaxWidth()) {
            Text(
                stringResource(R.string.ski_planner_search_location_rationale),
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(12.dp))
            SecondaryButton(
                stringResource(R.string.ski_planner_search_allow_location),
                onAllowLocation,
                leading = Icons.Outlined.MyLocation
            )
        }
    }
}

@Composable
private fun HitList(hits: List<SkiAreaHit>, pickingId: String?, onPick: (SkiAreaHit) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        hits.forEachIndexed { i, hit ->
            key(
                hit.id
            ) { HitRow(hit, picking = hit.id == pickingId, Modifier.staggeredAppear(index = i)) { onPick(hit) } }
        }
    }
}

@Composable
private fun HitRow(hit: SkiAreaHit, picking: Boolean, modifier: Modifier, onClick: () -> Unit) {
    PlannerCard(modifier.fillMaxWidth(), onClick = onClick, contentPadding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(PlannerColors.primaryContainer),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Outlined.Landscape, null, tint = PlannerColors.ink, modifier = Modifier.size(22.dp)) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(hit.name, style = MaterialTheme.typography.titleMedium)
                val line = hit.distanceKm?.let {
                    stringResource(R.string.ski_planner_search_country_distance, hit.country, it)
                }
                Text(line ?: hit.country, style = MaterialTheme.typography.bodySmall)
            }
            when {
                picking -> Text(
                    stringResource(R.string.ski_planner_search_loading),
                    style = MaterialTheme.typography.labelMedium,
                    color = PlannerColors.inkMuted
                )
                hit.live -> Text(
                    stringResource(R.string.ski_planner_search_live),
                    style = MaterialTheme.typography.labelMedium,
                    color = PlannerColors.ink,
                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(PlannerColors.sunSoft)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        }
    }
}

private val LocationPermissions = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION,
)
