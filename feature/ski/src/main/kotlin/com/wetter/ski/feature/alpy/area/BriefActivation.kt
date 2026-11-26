@file:Suppress("TooManyFunctions") // the two sheets of the activation and the card it turns on

package com.wetter.ski.feature.alpy.area

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.wetter.ski.core.host.LocateResult
import com.wetter.ski.core.host.LocationProvider
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.components.AlpyButton
import com.wetter.ski.feature.alpy.components.AlpyButtonSize
import com.wetter.ski.feature.alpy.components.AlpyButtonStyle
import com.wetter.ski.feature.alpy.components.AlpyIcon
import com.wetter.ski.feature.alpy.components.ArtBadge
import com.wetter.ski.feature.alpy.data.Place
import com.wetter.ski.feature.alpy.data.PlaceRepository
import com.wetter.ski.feature.alpy.data.REACH_KM
import com.wetter.ski.feature.alpy.data.distanceKm
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.alpy.theme.alpyShadow
import com.wetter.ski.feature.planner.data.Resort
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import java.time.LocalTime

enum class BriefStep { STAY, OPTIN }

/** The place step: nearby places of the area, search results, the place found by location, the pick. */
data class StayUiState(
    val query: String = "",
    val nearby: List<Place> = emptyList(),
    val results: List<Place>? = null,
    val located: Place? = null,
    val locationDenied: Boolean = false,
    val picked: Place? = null,
    /** False while [picked] is only the default (the nearest place). */
    val pickedByUser: Boolean = false,
)

class StayViewModel(
    private val resort: Resort,
    private val places: PlaceRepository,
    private val location: LocationProvider,
) : ViewModel() {
    private val state = MutableStateFlow(StayUiState())
    val ui: StateFlow<StayUiState> = state.asStateFlow()
    private var searching: Job? = null

    init {
        viewModelScope.launch {
            val nearby = places.nearby(resort.latitude, resort.longitude)
            state.update { it.copy(nearby = nearby, picked = it.picked ?: nearby.firstOrNull()) }
        }
    }

    fun query(text: String) {
        state.update { it.copy(query = text, results = if (text.isBlank()) null else it.results) }
        searching?.cancel()
        if (text.length < MIN_QUERY) return
        searching = viewModelScope.launch {
            delay(TYPING_MILLIS)
            val found = places.search(text)
            state.update { it.copy(results = found) }
        }
    }

    fun pick(place: Place) = state.update { it.copy(picked = place, pickedByUser = true) }

    fun useLocation() = viewModelScope.launch {
        when (val result = location.locate()) {
            is LocateResult.Success -> places.nearby(result.lat, result.lng, limit = 1).firstOrNull()?.let { place ->
                state.update { it.copy(located = place, picked = place, pickedByUser = true, locationDenied = false) }
            }
            else -> state.update { it.copy(locationDenied = true) }
        }
    }

    fun withinReach(place: Place) =
        distanceKm(place.latitude, place.longitude, resort.latitude, resort.longitude) <= REACH_KM

    private companion object {
        const val MIN_QUERY = 2
        const val TYPING_MILLIS = 300L
    }
}

/**
 * The activation (row 3) as one modal sheet over the page: step 1 where you stay, step 2 the opt-in; "Turn on my
 * ski brief" asks Android for notifications (13+) and turns the brief on.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BriefActivation(
    step: BriefStep?,
    resort: Resort,
    onStep: (BriefStep?) -> Unit,
    onTurnOn: (Place) -> Unit,
) {
    if (step == null) return
    val viewModel: StayViewModel = koinViewModel(key = "stay-${resort.id}") { parametersOf(resort) }
    val state by viewModel.ui.collectAsStateWithLifecycle()
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        state.picked?.let(onTurnOn)
        onStep(null)
    }
    ModalBottomSheet(
        onDismissRequest = { if (step == BriefStep.OPTIN) onStep(BriefStep.STAY) else onStep(null) },
        sheetState = sheet,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        dragHandle = if (step == BriefStep.STAY) {
            { SheetHandle() }
        } else {
            null
        },
    ) {
        Column(
            Modifier.padding(
                horizontal = AlpyDimens.space24
            ).navigationBarsPadding().padding(bottom = AlpyDimens.space24)
        ) {
            when (step) {
                BriefStep.STAY -> StayStep(
                    state = state,
                    resort = resort,
                    viewModel = viewModel,
                    nearLabel = stringResource(R.string.ski_alpy_stay_near, resort.name),
                    action = stringResource(R.string.ski_alpy_continue),
                    actionEnabled = state.picked?.let(viewModel::withinReach) == true,
                    onAction = { onStep(BriefStep.OPTIN) },
                )
                BriefStep.OPTIN -> OptInStep(
                    stay = state.picked?.name.orEmpty(),
                    onTurnOn = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            state.picked?.let(onTurnOn)
                            onStep(null)
                        }
                    },
                    onNotNow = { onStep(null) },
                )
            }
        }
    }
}

@Composable
private fun SheetHandle() {
    Box(Modifier.fillMaxWidth().height(AlpyDimens.sizeTouchTarget), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(
                width = AlpyDimens.space32,
                height = AlpyDimens.space4
            ).clip(AlpyShapes.full).background(MaterialTheme.colorScheme.onSurfaceVariant)
        )
    }
}

/**
 * The place switcher (part-4 `place`): the stay sheet reused over Home and Settings. The places around [resort], the
 * stay of now marked "Your stay now"; Save is on once another place is picked, and closes the sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceSwitcher(resort: Resort, currentStay: String?, onSave: (Place) -> Unit, onDismiss: () -> Unit) {
    val viewModel: StayViewModel = koinViewModel(key = "place-${resort.id}") { parametersOf(resort) }
    val state by viewModel.ui.collectAsStateWithLifecycle()
    // the sheet opens on the stay of now, not on the nearest place
    val current = state.nearby.firstOrNull { it.name == currentStay }
    val picked = state.picked?.takeIf { state.pickedByUser || currentStay == null } ?: current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        dragHandle = { SheetHandle() },
    ) {
        Column(
            Modifier.padding(horizontal = AlpyDimens.space24).navigationBarsPadding()
                .padding(bottom = AlpyDimens.space24),
        ) {
            StayStep(
                state = state.copy(picked = picked),
                resort = resort,
                viewModel = viewModel,
                nearLabel = stringResource(R.string.ski_alpy_stay_near_areas),
                action = stringResource(R.string.ski_alpy_save),
                actionEnabled = picked != null && picked.name != currentStay && viewModel.withinReach(picked),
                currentStay = currentStay,
                onAction = { picked?.let(onSave) },
            )
        }
    }
}

@Suppress("LongMethod", "LongParameterList", "CyclomaticComplexMethod")
@Composable
private fun StayStep(
    state: StayUiState,
    resort: Resort,
    viewModel: StayViewModel,
    nearLabel: String,
    action: String,
    actionEnabled: Boolean,
    currentStay: String? = null,
    onAction: () -> Unit,
) {
    Text(
        stringResource(R.string.ski_alpy_stay_title),
        style = MaterialTheme.typography.headlineSmall,
        color = AlpyTheme.colors.title
    )
    Text(
        stringResource(R.string.ski_alpy_stay_text),
        style = MaterialTheme.typography.bodyLarge,
        color = AlpyTheme.colors.onSurfaceSecondary,
        modifier = Modifier.padding(top = AlpyDimens.space8),
    )
    Spacer(Modifier.height(AlpyDimens.space24))
    SearchBar(state.query, stringResource(R.string.ski_alpy_stay_search), viewModel::query)
    Spacer(Modifier.height(AlpyDimens.space16))
    AlpyButton(
        stringResource(R.string.ski_alpy_stay_use_location),
        { viewModel.useLocation() },
        icon = R.drawable.ski_alpy_ic_my_location
    )
    if (state.locationDenied) {
        Text(
            stringResource(R.string.ski_alpy_stay_location_denied),
            style = MaterialTheme.typography.bodySmall,
            color = AlpyTheme.colors.onSurfaceSecondary,
            modifier = Modifier.padding(top = AlpyDimens.space8),
        )
    }
    Spacer(Modifier.height(AlpyDimens.space32))
    val results = state.results
    val list = when {
        results != null -> results
        state.located != null -> listOf(state.located) + state.nearby.filter { it.code != state.located.code }
        else -> state.nearby
    }
    Text(
        if (results != null) stringResource(R.string.ski_alpy_stay_results) else nearLabel,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = AlpyDimens.space4, bottom = AlpyDimens.space8),
    )
    if (results != null && results.none(viewModel::withinReach)) {
        Text(
            results.firstOrNull()?.let { stringResource(R.string.ski_alpy_stay_none_title, it.name, resort.name) }
                ?: stringResource(R.string.ski_alpy_stay_no_results, state.query),
            style = MaterialTheme.typography.bodyLarge,
            color = AlpyTheme.colors.onSurfaceSecondary,
            modifier = Modifier.padding(vertical = AlpyDimens.space16),
        )
    } else {
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(AlpyDimens.space8)) {
            list.take(MAX_TILES).forEach { place ->
                val inReach = viewModel.withinReach(place)
                PlaceTile(
                    place = place,
                    meta = when {
                        !inReach -> stringResource(R.string.ski_alpy_stay_too_far, resort.name)
                        place == state.located -> listOf(
                            stringResource(R.string.ski_alpy_stay_your_location),
                            place.region
                        ).filter { it.isNotBlank() }.joinToString(" · ")
                        place.name == currentStay -> listOf(
                            stringResource(R.string.ski_alpy_stay_now),
                            place.region
                        ).filter { it.isNotBlank() }.joinToString(" · ")
                        else -> place.region
                    },
                    selected = place == state.picked,
                    enabled = inReach,
                ) { viewModel.pick(place) }
            }
        }
    }
    Spacer(Modifier.height(AlpyDimens.space32))
    AlpyButton(
        action,
        onAction,
        size = AlpyButtonSize.M,
        enabled = actionEnabled,
        modifier = Modifier.fillMaxWidth(),
    )
}

/** The library Search bar: white, Elevation/2, full pill, 56 (the one raised element on the sheet). */
@Composable
internal fun SearchBar(value: String, placeholder: String, onValue: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(
            AlpyDimens.sizeContainerM
        ).alpyShadow(AlpyTheme.elevation.level2, AlpyDimens.sizeContainerM / 2)
            .clip(
                AlpyShapes.full
            ).background(MaterialTheme.colorScheme.surfaceContainerLowest).padding(horizontal = AlpyDimens.space16),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space16),
    ) {
        AlpyIcon(R.drawable.ski_alpy_ic_search)
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(
                    placeholder,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            BasicTextField(
                value,
                onValue,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** Place tile: outlined, glyph disc, name and meta; selected = 2 dp secondary outline, filled disc and the check. */
@Suppress("LongMethod")
@Composable
private fun PlaceTile(place: Place, meta: String, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val alpha = if (enabled) 1f else DISABLED
    Row(
        Modifier.fillMaxWidth().heightIn(min = TILE).clip(AlpyShapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(
                if (selected) AlpyDimens.strokeControl else AlpyDimens.strokeHairline,
                if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
                AlpyShapes.large,
            )
            .selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = AlpyDimens.space16, vertical = AlpyDimens.space12),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space16),
    ) {
        Box(
            Modifier.size(AlpyDimens.sizeContainerS).clip(AlpyShapes.full)
                .background(
                    if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceContainerLow
                ),
            contentAlignment = Alignment.Center,
        ) {
            val colors = MaterialTheme.colorScheme
            val iconTint = if (selected) colors.onSecondary else colors.onSurfaceVariant
            AlpyIcon(
                R.drawable.ski_alpy_ic_location_on,
                tint = iconTint.copy(alpha = alpha),
                size = AlpyDimens.sizeIconSm,
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                place.name,
                style = MaterialTheme.typography.titleMedium,
                color = AlpyTheme.colors.title.copy(alpha = alpha),
                maxLines = 1
            )
            if (meta.isNotBlank()) {
                Text(
                    meta,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AlpyTheme.colors.onSurfaceSecondary.copy(alpha = alpha),
                    maxLines = 1
                )
            }
        }
        if (selected) {
            Box(
                Modifier.size(
                    AlpyDimens.sizeIcon
                ).clip(AlpyShapes.full).background(MaterialTheme.colorScheme.secondary),
                contentAlignment = Alignment.Center
            ) {
                AlpyIcon(R.drawable.ski_alpy_ic_check, tint = MaterialTheme.colorScheme.onSecondary, size = 18.dp)
            }
        }
    }
}

@Composable
private fun OptInStep(stay: String, onTurnOn: () -> Unit, onNotNow: () -> Unit) {
    Spacer(Modifier.height(AlpyDimens.space32))
    Box(Modifier.fillMaxWidth().height(OPTIN_HERO)) {
        Image(
            painterResource(R.drawable.ski_alpy_spot_evening_brief),
            null,
            Modifier.size(OPTIN_SPOT_W, OPTIN_HERO).align(Alignment.TopCenter)
        )
        ArtBadge(
            "19:00",
            Modifier.offset(y = AlpyDimens.space64),
            icon = R.drawable.ski_alpy_ic_dark_mode,
            words = stringResource(R.string.ski_alpy_optin_evening)
        )
    }
    // one label on the art, "19:00 every evening" (D332 #1); the text starts 32 under it (D327 #3)
    Spacer(Modifier.height(AlpyDimens.space32))
    Text(
        stringResource(R.string.ski_alpy_optin_title),
        style = MaterialTheme.typography.headlineSmall,
        color = AlpyTheme.colors.title
    )
    Text(
        stringResource(R.string.ski_alpy_optin_text, stay),
        style = MaterialTheme.typography.bodyLarge,
        color = AlpyTheme.colors.onSurfaceSecondary,
        modifier = Modifier.padding(top = AlpyDimens.space8),
    )
    Spacer(Modifier.height(AlpyDimens.space24))
    AlpyButton(
        stringResource(R.string.ski_alpy_optin_turn_on),
        onTurnOn,
        size = AlpyButtonSize.M,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(AlpyDimens.space4))
    AlpyButton(
        stringResource(R.string.ski_alpy_not_now),
        onNotNow,
        style = AlpyButtonStyle.TEXT,
        size = AlpyButtonSize.M,
        modifier = Modifier.fillMaxWidth()
    )
}

/**
 * The brief card after activation (kit/visual-brief-card.md section 2, the white card): on (after 19:00 with "Open
 * tomorrow's brief ›", before 19:00 without), or notifications denied with the way to turn them on. The peek over the
 * card is the page's (not when denied: a caution state is calm).
 */
@Suppress("LongMethod")
@Composable
fun BriefOnCard(onOpenBrief: () -> Unit, notifications: Boolean, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val beforeBrief = LocalTime.now().isBefore(BRIEF_TIME)
    WhiteCard(modifier, gap = if (notifications && !beforeBrief) AlpyDimens.space12 else AlpyDimens.space16) {
        Column(verticalArrangement = Arrangement.spacedBy(AlpyDimens.space8)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space12),
            ) {
                StatusDisc(on = notifications)
                Text(
                    stringResource(
                        if (notifications) R.string.ski_alpy_brief_on_title else R.string.ski_alpy_brief_denied_title
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    color = AlpyTheme.colors.title,
                )
            }
            Text(
                if (!notifications) {
                    AnnotatedString(stringResource(R.string.ski_alpy_brief_denied_text))
                } else {
                    boldTimes(
                        stringResource(
                            if (beforeBrief) R.string.ski_alpy_brief_on_before else R.string.ski_alpy_brief_on_text,
                            BRIEF_EVENING,
                            BRIEF_MORNING,
                        ),
                    )
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        when {
            !notifications -> AlpyButton(
                stringResource(R.string.ski_alpy_brief_turn_on_notifications),
                {
                    context.startActivity(
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            )
            !beforeBrief -> Row(
                Modifier.heightIn(
                    min = AlpyDimens.sizeTouchTarget
                ).clickable(onClick = onOpenBrief, role = Role.Button),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
            ) {
                Text(
                    stringResource(R.string.ski_alpy_brief_open),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                AlpyIcon(R.drawable.ski_alpy_ic_chevron_right, size = AlpyDimens.sizeIconSm)
            }
        }
    }
}

/** The brief's two times in bold ("**19:00** every evening, **06:30** and ..."). */
private fun boldTimes(text: String) = buildAnnotatedString {
    append(text)
    listOf(BRIEF_EVENING, BRIEF_MORNING).forEach { time ->
        val at = text.indexOf(time)
        if (at >= 0) addStyle(SpanStyle(fontWeight = FontWeight.Bold), at, at + time.length)
    }
}

/** Whether the app may post notifications (the brief's push); checked again on every resume (back from Settings). */
@Composable
fun notificationsAllowed(): Boolean {
    val manager = NotificationManagerCompat.from(LocalContext.current)
    var allowed by remember(manager) { mutableStateOf(manager.areNotificationsEnabled()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { allowed = manager.areNotificationsEnabled() }
    return allowed
}

/** Flat status disc (variant A, D228): on = success + check; alert = amber + exclamation. */
@Composable
private fun StatusDisc(on: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier.size(AlpyDimens.sizeIcon).clip(AlpyShapes.full)
            .background(if (on) AlpyTheme.colors.success else AlpyTheme.colors.cautionContainer),
        contentAlignment = Alignment.Center,
    ) {
        AlpyIcon(
            if (on) R.drawable.ski_alpy_ic_check else R.drawable.ski_alpy_ic_priority_high,
            tint = if (on) AlpyTheme.colors.onSuccess else AlpyTheme.colors.caution,
            size = 18.dp,
        )
    }
}

/** When the brief for tomorrow is ready (19:00), and the morning update (06:30). */
val BRIEF_TIME: LocalTime = LocalTime.parse("19:00")
private const val BRIEF_EVENING = "19:00"
private const val BRIEF_MORNING = "06:30"

private val TILE = 72.dp
private val OPTIN_SPOT_W = 168.dp
private val OPTIN_HERO = 126.dp
private const val MAX_TILES = 5
private const val DISABLED = 0.38f
