@file:Suppress("TooManyFunctions") // stories, their parts, the privacy sheet, the game step and the area choice

package com.wetter.ski.feature.alpy.onboarding

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.core.host.ConsentProvider
import com.wetter.ski.core.host.ConsentPurpose
import com.wetter.ski.core.host.GameLeaderboard
import com.wetter.ski.core.host.LegalLinks
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.components.AlpyButton
import com.wetter.ski.feature.alpy.components.AlpyButtonSize
import com.wetter.ski.feature.alpy.components.AlpyButtonStyle
import com.wetter.ski.feature.alpy.components.AlpyIcon
import com.wetter.ski.feature.alpy.components.ArtBadge
import com.wetter.ski.feature.alpy.map.AlpyMapViewModel
import com.wetter.ski.feature.alpy.map.ScoreMap
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyStatusBar
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.alpy.theme.alpyShadow
import com.wetter.ski.feature.alpy.visual.Peek
import com.wetter.ski.feature.alpy.visual.Peeking
import com.wetter.ski.feature.alpy.visual.SnowPage
import com.wetter.ski.feature.alpy.visual.SnowPageTone
import com.wetter.ski.feature.game.GameMode
import com.wetter.ski.feature.game.GameRun
import com.wetter.ski.feature.game.SnowRushOverlay
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.getKoin
import org.koin.compose.koinInject

private const val STORIES = 3

private enum class OnboardingStep { STORIES, GAME, AREAS }

/**
 * The Alpy onboarding (design/alpy onboarding): stories 1 to 3 on a 3.5 s timer, "Let's go" opens the privacy
 * choices, then Snow Rush (the game in the lower half, not in the design yet), then "What's your favourite ski
 * area?". [onFinished] with skipped = no favourite picked.
 */
@Composable
fun AlpyOnboarding(onFinished: (skipped: Boolean) -> Unit) {
    val viewModel: AlpyOnboardingViewModel = koinViewModel()
    var step by rememberSaveable { mutableStateOf(OnboardingStep.STORIES) }
    LaunchedEffect(step) { viewModel.screen("onboarding_${step.name.lowercase()}") }
    when (step) {
        OnboardingStep.STORIES -> Stories(onPrivacyDone = { accepted ->
            if (accepted) viewModel.accept() else viewModel.deny()
            step = OnboardingStep.GAME
        })
        OnboardingStep.GAME -> GameStep(
            onBack = { step = OnboardingStep.STORIES },
            onContinue = { step = OnboardingStep.AREAS },
            onOpened = viewModel::gameOpened,
            onRunEnd = viewModel::gameRunEnded,
        )
        OnboardingStep.AREAS -> AreasStep(viewModel, onBack = { step = OnboardingStep.GAME }, onDone = onFinished)
    }
}

/**
 * Snow Rush between the privacy choice and the favourite areas: a short intro with Continue on top, the game's home
 * screen in a sheet in the lower half; a tap on it plays full screen, Back or the game's close button returns here.
 * Online leaderboard only with the consent just given.
 */
@Composable
private fun GameStep(
    onBack: () -> Unit,
    onContinue: () -> Unit,
    onOpened: () -> Unit,
    onRunEnd: (GameRun) -> Unit,
) {
    var full by rememberSaveable { mutableStateOf(false) }
    if (!full) AlpyStatusBar()
    val consent: ConsentProvider = koinInject()
    val allowed = consent.state.collectAsStateWithLifecycle().value.allows(ConsentPurpose.GAME_LEADERBOARD)
    val koin = getKoin()
    val leaderboard = remember { koin.getOrNull<GameLeaderboard>() }?.takeIf { it.configured && allowed }
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            Modifier.fillMaxWidth().fillMaxHeight(GAME_INTRO_FRACTION).statusBarsPadding()
                .padding(horizontal = AlpyDimens.space24),
            verticalArrangement = Arrangement.Center,
        ) {
            Image(
                painterResource(R.drawable.ski_alpy_spot_fresh_snow),
                contentDescription = null,
                modifier = Modifier.size(GAME_SPOT).align(Alignment.CenterHorizontally),
            )
            Text(
                stringResource(R.string.ski_game_onboarding_title),
                style = MaterialTheme.typography.headlineLarge,
                color = AlpyTheme.colors.title,
                modifier = Modifier.padding(top = AlpyDimens.space16),
            )
            Text(
                stringResource(R.string.ski_game_onboarding_text),
                style = MaterialTheme.typography.bodyLarge,
                color = AlpyTheme.colors.onSurfaceSecondary,
                modifier = Modifier.padding(top = AlpyDimens.space8, bottom = AlpyDimens.space16),
            )
            AlpyButton(
                stringResource(R.string.ski_alpy_continue),
                onContinue,
                size = AlpyButtonSize.M,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        SnowRushOverlay(
            mode = if (full) GameMode.FULL else GameMode.SHEET,
            leaderboard = leaderboard,
            sheetVisible = true,
            bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
            onExpand = {
                onOpened()
                full = true
            },
            onBack = { if (full) full = false else onBack() },
            // the sheet's close button carries on; the game's own close button returns to the sheet
            onClose = { if (full) full = false else onContinue() },
            onRunEnd = onRunEnd,
        )
    }
}

@Suppress("LongMethod")
@Composable
private fun Stories(onPrivacyDone: (Boolean) -> Unit) {
    var story by rememberSaveable { mutableIntStateOf(0) }
    var privacy by rememberSaveable { mutableStateOf(false) }
    var paused by remember { mutableStateOf(false) }
    val progress = remember(story) { Animatable(0f) }
    LaunchedEffect(story, paused, privacy) {
        if (paused || privacy) return@LaunchedEffect
        progress.animateTo(1f, tween(((1f - progress.value) * STORY_MILLIS).toInt(), easing = LinearEasing))
        if (story < STORIES - 1) story++ // the last story stays at 100 % and waits for Let's go
    }
    AlpyStatusBar(darkIcons = false) // on the story veil
    // the privacy sheet cannot be dismissed: Back leaves the app as on any first screen
    BackHandler(enabled = story > 0 && !privacy) { story-- }
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // the art fills the space above the sheet and fades into it (bottom-anchored, cropped at the top)
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (story) {
                    0 -> StoryMapArt()
                    1 -> StorySunShadeArt()
                    else -> StoryLiftClosedArt()
                }
                Box(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(FADE)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, MaterialTheme.colorScheme.background.copy(alpha = FADE_ALPHA))
                            )
                        ),
                )
                // tap zones: left third back, right two thirds on
                Row(Modifier.fillMaxSize()) {
                    val previous = stringResource(R.string.ski_alpy_story_previous)
                    val next = stringResource(R.string.ski_alpy_story_next)
                    Box(
                        Modifier.weight(1f).fillMaxHeight().semantics { contentDescription = previous }
                            .clickable(
                                indication = null,
                                interactionSource = null
                            ) { if (story > 0) story-- else story = 0 },
                    )
                    Box(
                        Modifier.weight(2f).fillMaxHeight().semantics { contentDescription = next }
                            .clickable(
                                indication = null,
                                interactionSource = null
                            ) { if (story < STORIES - 1) story++ },
                    )
                }
            }
            if (!privacy) StorySheet(story) { privacy = true }
        }
        // the veil reaches behind the status bar: drawn over the bar's padding as well
        Box(Modifier.fillMaxWidth().background(StoryVeil).statusBarsPadding().height(VEIL_BELOW_STATUS))
        StoryBar(
            story,
            progress.value,
            Modifier.statusBarsPadding().padding(
                top = AlpyDimens.space8,
                start = AlpyDimens.space16,
                end = AlpyDimens.space16
            )
        )
        if (privacy) {
            Box(
                Modifier.fillMaxSize().background(
                    MaterialTheme.colorScheme.scrim
                ).clickable(indication = null, interactionSource = null) {}
            )
            PrivacySheet(
                Modifier.align(Alignment.BottomCenter),
                onDeny = { onPrivacyDone(false) },
                onAccept = { onPrivacyDone(true) }
            )
        }
    }
}

/** Story bar: three segments, the active one filling in `primary` behind a sun dot. */
@Composable
private fun StoryBar(story: Int, progress: Float, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.ski_alpy_story_progress, story + 1, STORIES)
    Row(
        modifier.fillMaxWidth().semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space6)
    ) {
        repeat(STORIES) { i ->
            val fill = when {
                i < story -> 1f
                i == story -> progress
                else -> 0f
            }
            BoxWithConstraints(
                Modifier.weight(1f).height(AlpyDimens.space12),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    Modifier.fillMaxWidth().height(
                        AlpyDimens.space4
                    ).clip(AlpyShapes.full).background(AlpyTheme.colors.surfaceFloat)
                        .border(AlpyDimens.strokeHairline, MaterialTheme.colorScheme.outlineVariant, AlpyShapes.full),
                )
                Box(
                    Modifier.width(
                        maxWidth * fill
                    ).height(AlpyDimens.space4).clip(AlpyShapes.full).background(MaterialTheme.colorScheme.primary)
                )
                if (i == story) {
                    Box(
                        Modifier.offset(x = (maxWidth - AlpyDimens.space12) * fill).size(AlpyDimens.space12)
                            .alpyShadow(AlpyTheme.elevation.level1, AlpyDimens.space6).clip(AlpyShapes.full)
                            .background(MaterialTheme.colorScheme.surfaceContainerLowest).padding(AlpyDimens.space2)
                            .clip(AlpyShapes.full).background(AlpyTheme.colors.sun),
                    )
                }
            }
        }
    }
}

/** Story sheet: white, top corners 28, the art fading into it above; lead, title, body and Let's go. */
@Composable
private fun StorySheet(story: Int, modifier: Modifier = Modifier, onGo: () -> Unit) {
    Column(modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = SHEET_CORNER, topEnd = SHEET_CORNER))
                .background(MaterialTheme.colorScheme.surfaceContainerLowest).navigationBarsPadding()
                .padding(
                    start = AlpyDimens.space24,
                    end = AlpyDimens.space24,
                    top = AlpyDimens.space32,
                    bottom = AlpyDimens.space24
                ),
        ) {
            if (story == 1) {
                Text(
                    stringResource(R.string.ski_alpy_story2_lead),
                    style = MaterialTheme.typography.titleSmall,
                    color = AlpyTheme.colors.title,
                    modifier = Modifier.background(
                        MaterialTheme.colorScheme.tertiaryContainer
                    ).padding(horizontal = 2.dp),
                )
                Spacer(Modifier.height(AlpyDimens.space8))
            }
            Text(
                stringResource(
                    listOf(
                        R.string.ski_alpy_story1_title,
                        R.string.ski_alpy_story2_title,
                        R.string.ski_alpy_story3_title
                    )[story]
                ),
                style = MaterialTheme.typography.headlineLarge,
                color = AlpyTheme.colors.title,
            )
            Text(
                stringResource(
                    listOf(
                        R.string.ski_alpy_story1_text,
                        R.string.ski_alpy_story2_text,
                        R.string.ski_alpy_story3_text
                    )[story]
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = AlpyTheme.colors.onSurfaceSecondary,
                modifier = Modifier.padding(top = AlpyDimens.space12),
            )
            Spacer(Modifier.height(AlpyDimens.space32))
            AlpyButton(
                stringResource(R.string.ski_alpy_lets_go),
                onGo,
                size = AlpyButtonSize.M,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/** Story 1: the score map for tomorrow (not interactive); no notification over it (D327 #6). */
@Composable
private fun StoryMapArt() {
    val map: AlpyMapViewModel = koinViewModel()
    val state by map.ui.collectAsStateWithLifecycle()
    ScoreMap(
        areas = state.areas,
        topPickId = state.topPick?.resort?.id,
        selectedId = null,
        favourites = state.favourites,
        focusTop = 200.dp,
        focusBottom = 520.dp,
        modifier = Modifier.fillMaxSize(),
    )
}

/** Story 2: the sun and shade scene with its two labels. */
@Composable
private fun StorySunShadeArt() {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // cover the space above the sheet, bottom-anchored: the art's top and sides are cut by what does not fit
        val scale = maxOf(maxWidth.value / ART_WIDTH, maxHeight.value / ART_HEIGHT)
        val left = (maxWidth.value - ART_WIDTH * scale) / 2
        val top = maxHeight.value - ART_HEIGHT * scale
        Image(
            painterResource(R.drawable.ski_alpy_story_sunshade),
            null,
            Modifier.offset(left.dp, top.dp).wrapContentSize(Alignment.TopStart, unbounded = true)
                .requiredSize((ART_WIDTH * scale).dp, (ART_HEIGHT * scale).dp),
            contentScale = ContentScale.FillBounds,
        )
        ArtBadge(
            "11:00",
            Modifier.offset((left + BADGE_SUN_X * scale).dp, (top + BADGE_SUN_Y * scale).dp),
            image = R.drawable.ski_alpy_badge_sun
        )
        ArtBadge(
            stringResource(R.string.ski_alpy_story2_shade),
            Modifier.offset((left + BADGE_SHADE_X * scale).dp, (top + BADGE_SHADE_Y * scale).dp),
            icon = R.drawable.ski_alpy_ic_shade,
        )
    }
}

/** Story 3: the valley station at its closed gate (drawn for the frame, D358) and the closure notification. */
@Composable
private fun StoryLiftClosedArt() {
    Image(
        painterResource(R.drawable.ski_alpy_story_lift_gate),
        null,
        Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop,
        alignment = Alignment.BottomCenter,
    )
    NotificationPreview(
        time = "10:42",
        title = stringResource(R.string.ski_alpy_story3_notification_title),
        text = stringResource(R.string.ski_alpy_story3_notification_text),
    )
}

/** An Android notification as a picture inside the story art (not interactive). */
@Composable
private fun NotificationPreview(time: String, title: String, text: String) {
    val app = stringResource(R.string.ski_alpy_app_name_short)
    Column(
        Modifier.statusBarsPadding().padding(
            top = NOTIFICATION_TOP,
            start = AlpyDimens.space24,
            end = AlpyDimens.space24
        ).fillMaxWidth()
            .alpyShadow(AlpyTheme.elevation.level4, SHEET_CORNER).clip(RoundedCornerShape(SHEET_CORNER))
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .padding(
                start = AlpyDimens.space16,
                end = AlpyDimens.space16,
                top = AlpyDimens.space12,
                bottom = AlpyDimens.space16
            )
            .semantics { contentDescription = "$app $time: $title. $text" },
        verticalArrangement = Arrangement.spacedBy(AlpyDimens.space4),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8)
        ) {
            Box(
                Modifier.size(AlpyDimens.space20).clip(AlpyShapes.full).background(AlpyTheme.colors.title),
                contentAlignment = Alignment.Center
            ) {
                AlpyIcon(
                    R.drawable.ski_alpy_ic_resorts_filled,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    size = AlpyDimens.space12
                )
            }
            Text(
                "$app · $time",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = AlpyTheme.colors.onSurfaceSecondary,
            maxLines = 1
        )
    }
}

/** The required privacy sheet: Erfan's copy, the policy link, Deny and Accept as equal Filled buttons. */
@Composable
private fun PrivacySheet(modifier: Modifier = Modifier, onDeny: () -> Unit, onAccept: () -> Unit) {
    val context = LocalContext.current
    val legal: LegalLinks = koinInject()
    val policy = stringResource(R.string.ski_alpy_privacy_policy)
    val primary = MaterialTheme.colorScheme.primary
    Column(
        modifier.fillMaxWidth().alpyShadow(AlpyTheme.elevation.level4, SHEET_CORNER)
            .clip(RoundedCornerShape(topStart = SHEET_CORNER, topEnd = SHEET_CORNER))
            .background(MaterialTheme.colorScheme.surfaceContainerLowest).navigationBarsPadding()
            .padding(
                start = AlpyDimens.space24,
                end = AlpyDimens.space24,
                top = AlpyDimens.space32,
                bottom = AlpyDimens.space24
            ),
    ) {
        Text(
            stringResource(R.string.ski_alpy_privacy_title),
            style = MaterialTheme.typography.headlineSmall,
            color = AlpyTheme.colors.title
        )
        Text(
            buildAnnotatedString {
                append(stringResource(R.string.ski_alpy_privacy_text))
                append(" ")
                withStyle(
                    SpanStyle(color = primary, fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline)
                ) { append(policy) }
            },
            style = MaterialTheme.typography.bodyLarge,
            color = AlpyTheme.colors.onSurfaceSecondary,
            modifier = Modifier.padding(top = AlpyDimens.space12).clickable(onClickLabel = policy) {
                runCatching {
                    context.startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            legal.privacyPolicyUrl.toUri()
                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            },
        )
        Spacer(Modifier.height(AlpyDimens.space32))
        Row(horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space12)) {
            AlpyButton(
                stringResource(R.string.ski_alpy_privacy_deny),
                onDeny,
                size = AlpyButtonSize.M,
                modifier = Modifier.weight(1f)
            )
            AlpyButton(
                stringResource(R.string.ski_alpy_privacy_accept),
                onAccept,
                size = AlpyButtonSize.M,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/** "What's your favourite ski area?": hero, title, search, popular areas as heart rows, the count action. */
@Suppress("LongMethod")
@Composable
private fun AreasStep(viewModel: AlpyOnboardingViewModel, onBack: () -> Unit, onDone: (Boolean) -> Unit) {
    val state by viewModel.areas.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    AlpyStatusBar()
    BackHandler(onBack = onBack)
    SnowPage(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = ACTION_SPACE)) {
            // Home's band art at blue hour (D327 #7), bottom-anchored, fading into the page; the body starts under 168
            Box(Modifier.fillMaxWidth().height(BAND_H)) {
                Image(
                    painterResource(R.drawable.ski_alpy_band_home_bluehour),
                    null,
                    Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.BottomCenter,
                )
                Box(
                    Modifier.fillMaxWidth().height(BAND_FADE).align(Alignment.BottomCenter)
                        .background(Brush.verticalGradient(0f to Color.Transparent, BAND_FADE_END to SnowPageTone)),
                )
            }
            Column(Modifier.padding(horizontal = AlpyDimens.space16).offset(y = BODY_TOP - BAND_H)) {
                Text(
                    stringResource(R.string.ski_alpy_areas_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = AlpyTheme.colors.title,
                    modifier = Modifier.padding(horizontal = AlpyDimens.space4)
                )
                Text(
                    stringResource(R.string.ski_alpy_areas_text),
                    style = MaterialTheme.typography.bodyLarge,
                    color = AlpyTheme.colors.onSurfaceSecondary,
                    modifier = Modifier.padding(start = AlpyDimens.space4, end = AlpyDimens.space4, top = 6.dp),
                )
                Spacer(Modifier.height(AlpyDimens.space20))
                AreaSearchBar(state.query, viewModel::query)
                Text(
                    stringResource(
                        if (state.results != null) R.string.ski_alpy_areas_results else R.string.ski_alpy_areas_popular
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    // the head keeps the room for the character beside it (kv-headroom)
                    modifier = Modifier.padding(
                        start = AlpyDimens.space4,
                        top = POPULAR_TOP,
                        bottom = AlpyDimens.space12
                    ),
                )
                val rows = state.results ?: state.popular.map { r ->
                    val meta = stringResource(R.string.ski_alpy_areas_meta, r.region, r.countryName, r.pistesTotalKm)
                    AreaChoice(r.id, r.name, meta)
                }
                // the player's character with binoculars over Popular, behind the first row's top edge (D337)
                Peeking(Peek.CHOOSING, headroom = false) {
                    Column(verticalArrangement = Arrangement.spacedBy(AlpyDimens.space8)) {
                        rows.forEach { row -> AreaCard(row, row.id in state.picked) { viewModel.toggle(row.id) } }
                    }
                }
            }
        }
        Row(
            Modifier.statusBarsPadding().fillMaxWidth().height(
                AlpyDimens.space64
            ).padding(horizontal = AlpyDimens.space4),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(AlpyDimens.sizeTouchTarget).clip(AlpyShapes.full).clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                AlpyIcon(R.drawable.ski_alpy_ic_arrow_back, contentDescription = stringResource(R.string.ski_alpy_back))
            }
            Spacer(Modifier.weight(1f))
            // Skip only while nothing is picked; then the main action takes over
            if (state.picked.isEmpty()) {
                AlpyButton(
                    stringResource(R.string.ski_alpy_areas_skip),
                    { viewModel.finish { onDone(true) } },
                    style = AlpyButtonStyle.TEXT
                )
            }
        }
        if (state.picked.isNotEmpty()) {
            Box(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                MaterialTheme.colorScheme.background,
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
                    .navigationBarsPadding().padding(
                        start = AlpyDimens.space16,
                        end = AlpyDimens.space16,
                        top = AlpyDimens.space32,
                        bottom = AlpyDimens.space16
                    ),
            ) {
                AlpyButton(
                    pluralStringResource(R.plurals.ski_alpy_areas_show, state.picked.size, state.picked.size),
                    { scope.launch { viewModel.finish { onDone(false) } } },
                    size = AlpyButtonSize.M,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun AreaSearchBar(value: String, onValue: (String) -> Unit) {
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
                    stringResource(R.string.ski_alpy_areas_search),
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

/** Area select card: neutral glyph, name and fact line, heart; selected = 2 dp secondary ring + filled heart. */
@Composable
private fun AreaCard(row: AreaChoice, selected: Boolean, onToggle: () -> Unit) {
    val state = stringResource(
        if (selected) R.string.ski_alpy_favourite_state_on else R.string.ski_alpy_favourite_state_off
    )
    Row(
        Modifier.fillMaxWidth().heightIn(
            min = TILE
        ).alpyShadow(AlpyTheme.elevation.level1, AlpyDimens.space16).clip(AlpyShapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .then(
                if (selected) {
                    Modifier.border(
                        AlpyDimens.strokeControl,
                        MaterialTheme.colorScheme.secondary,
                        AlpyShapes.large
                    )
                } else {
                    Modifier
                }
            )
            .toggleable(selected, role = Role.Checkbox) { onToggle() }
            .semantics { stateDescription = state }
            .padding(horizontal = AlpyDimens.space16, vertical = AlpyDimens.space12),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space16),
    ) {
        Box(
            Modifier.size(
                AlpyDimens.sizeContainerS
            ).clip(AlpyShapes.full).background(MaterialTheme.colorScheme.surfaceContainerLow),
            contentAlignment = Alignment.Center
        ) {
            AlpyIcon(
                R.drawable.ski_alpy_ic_resorts,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                size = AlpyDimens.sizeIconSm
            )
        }
        Column(Modifier.weight(1f)) {
            Text(row.name, style = MaterialTheme.typography.titleMedium, color = AlpyTheme.colors.title, maxLines = 1)
            if (row.meta.isNotBlank()) {
                Text(
                    row.meta,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AlpyTheme.colors.onSurfaceSecondary,
                    maxLines = 1
                )
            }
        }
        AlpyIcon(
            if (selected) R.drawable.ski_alpy_ic_favorite_filled else R.drawable.ski_alpy_ic_favorite,
            tint = if (selected) AlpyTheme.colors.favourite else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private const val STORY_MILLIS = 3500
private val FADE = 128.dp
private val VEIL_BELOW_STATUS = 88.dp

/** The story veil (kit-visual.css `.kit-story-veil`): the night blue fading out under the status and story bars. */
@Suppress("MagicNumber") // the stops of kit-visual.css, at 0, 24, 46, 68 and 86 of 112 dp
private val StoryVeil = Brush.verticalGradient(
    0f to Color(NIGHT_A).copy(alpha = 0.62f),
    0.21f to Color(NIGHT_A).copy(alpha = 0.6f),
    0.41f to Color(NIGHT_A).copy(alpha = 0.38f),
    0.61f to Color(NIGHT_A).copy(alpha = 0.14f),
    0.77f to Color(NIGHT_A).copy(alpha = 0.04f),
    1f to Color.Transparent,
)
private const val NIGHT_A = 0xFF1D4373
private const val FADE_ALPHA = 0.7f
private val SHEET_CORNER = 28.dp
private const val GAME_INTRO_FRACTION = 0.5f
private val GAME_SPOT = 120.dp
private val NOTIFICATION_TOP = 28.dp
private const val ART_WIDTH = 360f
private const val ART_HEIGHT = 517f
private const val BADGE_SUN_X = 64f
private const val BADGE_SUN_Y = 214f
private const val BADGE_SHADE_X = 266f
private const val BADGE_SHADE_Y = 258f
private val BAND_H = 186.dp
private val BAND_FADE = 96.dp
private const val BAND_FADE_END = 0.88f
private val BODY_TOP = 168.dp
private val POPULAR_TOP = 46.8.dp
private val TILE = 72.dp
private val ACTION_SPACE = 120.dp
