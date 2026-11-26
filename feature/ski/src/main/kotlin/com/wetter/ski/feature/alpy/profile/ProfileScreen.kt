@file:Suppress("TooManyFunctions") // the Profile's cards, one file

package com.wetter.ski.feature.alpy.profile

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.area.BarIcon
import com.wetter.ski.feature.alpy.area.Chevron
import com.wetter.ski.feature.alpy.area.SplashSurface
import com.wetter.ski.feature.alpy.components.AlpyButton
import com.wetter.ski.feature.alpy.components.AlpyButtonSize
import com.wetter.ski.feature.alpy.components.AlpyButtonStyle
import com.wetter.ski.feature.alpy.components.AlpyIcon
import com.wetter.ski.feature.alpy.components.NAV_HEIGHT
import com.wetter.ski.feature.alpy.components.alpyLocale
import com.wetter.ski.feature.alpy.data.GameMood
import com.wetter.ski.feature.alpy.data.GameStreak
import com.wetter.ski.feature.alpy.data.WeekDayState
import com.wetter.ski.feature.alpy.home.HomeSection
import com.wetter.ski.feature.alpy.home.ListCard
import com.wetter.ski.feature.alpy.home.RowDivider
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyStatusBar
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.alpy.visual.CapTier
import com.wetter.ski.feature.alpy.visual.PageEnding
import com.wetter.ski.feature.alpy.visual.SnowCapped
import com.wetter.ski.feature.alpy.visual.SnowPage
import com.wetter.ski.feature.alpy.visual.cardLight
import org.koin.androidx.compose.koinViewModel
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

/** Where the Profile leads: its gear to Settings, Play into Snow Rush, pages that are not designed yet. */
data class ProfileActions(
    val onSettings: () -> Unit,
    /** Opens Snow Rush (Play, Change and the leaderboard card: the game's own screens). */
    val onPlay: () -> Unit,
    /** A page of the design that comes later (Data sources), by its title. */
    val onPlanned: (String) -> Unit,
)

/**
 * The Profile tab (part-7 `profile`): the bridge into the Snow Rush game. Nussi in the mood of the streak with his
 * speech bubble and the one Play, "Your streak", the game's numbers, and "Privacy and data" at the bottom.
 */
@Suppress("LongMethod")
@Composable
fun ProfileScreen(actions: ProfileActions, viewModel: ProfileViewModel = koinViewModel()) {
    AlpyStatusBar()
    val state by viewModel.ui.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }
    var privacy by rememberSaveable { mutableStateOf(false) }
    val bottom = NAV_HEIGHT + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val dataSources = stringResource(R.string.ski_alpy_data_sources)
    SnowPage(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = bottom)) {
            Row(
                Modifier.statusBarsPadding().fillMaxWidth().height(AlpyDimens.sizeTopAppBar)
                    .padding(start = AlpyDimens.space20, end = AlpyDimens.space4),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(R.string.ski_alpy_nav_profile),
                    style = MaterialTheme.typography.headlineSmall,
                    color = AlpyTheme.colors.title,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                BarIcon(
                    R.drawable.ski_alpy_ic_settings,
                    stringResource(R.string.ski_alpy_settings),
                    actions.onSettings,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(
                Modifier.padding(horizontal = AlpyDimens.space16),
                verticalArrangement = Arrangement.spacedBy(AlpyDimens.space16),
            ) {
                GameHero(state, actions.onPlay)
                HomeSection(stringResource(R.string.ski_alpy_your_streak)) { StreakCard(state) }
                // before the first game there is nothing of Snow Rush to show yet
                if (state.mood != GameMood.FIRST_VISIT) GameSection(state, actions.onPlay)
                HomeSection(stringResource(R.string.ski_alpy_privacy_and_data)) {
                    ListCard {
                        PrivacyRow(state.measuring) { privacy = true }
                        RowDivider()
                        SettingsRow(
                            R.drawable.ski_alpy_ic_info,
                            dataSources,
                            stringResource(R.string.ski_alpy_data_sources_text),
                            onClick = { actions.onPlanned(dataSources) },
                        )
                    }
                }
            }
            PageEnding(Modifier.padding(top = AlpyDimens.space8))
        }
    }
    if (privacy) {
        PrivacySheet(
            measuring = state.measuring,
            onAccept = viewModel::acceptPrivacy,
            onDeny = viewModel::denyPrivacy,
            onClose = { privacy = false },
        )
    }
}

/**
 * The hero card (kv-game-hero): Nussi at the top right in the mood of the state, his speech bubble on the left, the
 * name with Change, and the one Filled "Play Snow Rush". The animals are PLACEHOLDER art until the game art.
 */
@Composable
private fun GameHero(state: ProfileUiState, onPlay: () -> Unit) {
    val (bold, small) = bubble(state)
    val art = when (state.mood) {
        GameMood.PLAYED_TODAY -> R.drawable.ski_alpy_profile_hero_happy
        GameMood.STREAK_BROKEN -> R.drawable.ski_alpy_profile_hero_frozen
        GameMood.FIRST_VISIT -> R.drawable.ski_alpy_profile_hero_hello
        else -> R.drawable.ski_alpy_profile_hero_neutral
    }
    SplashSurface {
        Box(Modifier.fillMaxWidth().height(STAGE)) {
            Image(
                painterResource(art),
                contentDescription = null,
                modifier = Modifier.align(Alignment.TopEnd).size(ART_W, ART_H),
            )
            SpeechBubble(bold, small, Modifier.offset(y = BUBBLE_TOP))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.ski_alpy_game_animal),
                style = MaterialTheme.typography.titleLarge,
                color = AlpyTheme.colors.title,
                modifier = Modifier.weight(1f),
            )
            AlpyButton(stringResource(R.string.ski_alpy_game_change), onPlay, style = AlpyButtonStyle.TEXT)
        }
        AlpyButton(
            stringResource(
                if (state.mood == GameMood.FIRST_VISIT) {
                    R.string.ski_alpy_game_play_first
                } else {
                    R.string.ski_alpy_game_play
                },
            ),
            onPlay,
            size = AlpyButtonSize.M,
            icon = R.drawable.ski_alpy_ic_play_arrow,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** What Nussi says: one bold line and one small line per state (kit/game-profile.md, the copy per state). */
@Composable
private fun bubble(state: ProfileUiState): Pair<String, String> = when (state.mood) {
    GameMood.PLAYED_TODAY -> stringResource(R.string.ski_alpy_say_played) to
        stringResource(R.string.ski_alpy_say_played_next, state.game.streak + 1)
    GameMood.NOT_PLAYED_YET -> stringResource(R.string.ski_alpy_say_play) to (
        state.timeLeft?.let { left ->
            if (left.hours > 0) {
                stringResource(R.string.ski_alpy_say_hours_left, left.hours)
            } else {
                stringResource(R.string.ski_alpy_say_minutes_left, left.minutes)
            }
        }.orEmpty()
        )
    GameMood.STREAK_BROKEN -> stringResource(R.string.ski_alpy_say_missed) to
        stringResource(R.string.ski_alpy_say_start_again)
    GameMood.SKIP_JUST_USED -> stringResource(R.string.ski_alpy_say_skip_saved) to
        stringResource(R.string.ski_alpy_say_play_now)
    GameMood.FIRST_VISIT -> stringResource(R.string.ski_alpy_say_hello) to
        stringResource(R.string.ski_alpy_say_start_streak)
}

/** The speech bubble (kv-say): a white card 168 wide with its tail pointing at Nussi. */
@Composable
private fun SpeechBubble(bold: String, small: String, modifier: Modifier = Modifier) {
    val white = MaterialTheme.colorScheme.surfaceContainerLowest
    Column(
        modifier.width(BUBBLE_W).cardLight(AlpyDimens.space16)
            .drawBehind {
                val top = TAIL_TOP.toPx()
                val tail = TAIL.toPx()
                drawPath(
                    Path().apply {
                        moveTo(size.width - 1f, top)
                        lineTo(size.width + tail, top + tail * TAIL_TIP)
                        lineTo(size.width - 1f, top + tail)
                        close()
                    },
                    white,
                )
            }
            .clip(AlpyShapes.large).background(white)
            .padding(horizontal = BUBBLE_PAD, vertical = AlpyDimens.space12)
            .semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(AlpyDimens.space2),
    ) {
        Text(bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        if (small.isNotEmpty()) {
            Text(small, style = MaterialTheme.typography.bodyMedium, color = AlpyTheme.colors.onSurfaceSecondary)
        }
    }
}

/** "Your streak": the count (or what happened to it), the week, and the skip. Not interactive. */
@Suppress("LongMethod")
@Composable
private fun StreakCard(state: ProfileUiState) {
    val game = state.game
    ListCard(Modifier.semantics(mergeDescendants = true) {}) {
        Column(Modifier.padding(AlpyDimens.space16), verticalArrangement = Arrangement.spacedBy(AlpyDimens.space12)) {
            when (state.mood) {
                GameMood.FIRST_VISIT -> StreakWords(
                    stringResource(R.string.ski_alpy_streak_start),
                    stringResource(R.string.ski_alpy_streak_start_text),
                )
                GameMood.STREAK_BROKEN -> StreakWords(
                    stringResource(R.string.ski_alpy_streak_broken),
                    game.endedOn?.let { ended ->
                        val weekday = LocalDate.ofEpochDay(ended).dayOfWeek.getDisplayName(TextStyle.FULL, alpyLocale())
                        pluralStringResource(
                            R.plurals.ski_alpy_streak_ended,
                            game.endedStreak ?: 0,
                            game.endedStreak ?: 0,
                            weekday,
                        )
                    }.orEmpty(),
                )
                else -> Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
                ) {
                    Text(
                        game.streak.toString(),
                        style = MaterialTheme.typography.displayLarge,
                        color = AlpyTheme.colors.title,
                        modifier = Modifier.alignByBaseline(),
                    )
                    Text(
                        // the number stands beside it in its own size, so the words are picked here, not by a plural
                        stringResource(
                            if (game.streak == 1) R.string.ski_alpy_streak_day else R.string.ski_alpy_streak_days,
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        color = AlpyTheme.colors.title,
                        modifier = Modifier.alignByBaseline(),
                    )
                }
            }
            WeekRow(state.week, state.today, alpyLocale())
            RowDivider(inset = AlpyDimens.space0)
            SkipLine(state)
        }
    }
}

@Composable
private fun StreakWords(title: String, line: String) {
    Column(verticalArrangement = Arrangement.spacedBy(AlpyDimens.space4)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, color = AlpyTheme.colors.title)
        if (line.isNotEmpty()) {
            Text(line, style = MaterialTheme.typography.bodyMedium, color = AlpyTheme.colors.onSurfaceSecondary)
        }
    }
}

/**
 * The week, Monday to Sunday. PLACEHOLDER for the Carving line (kv-week): its art is one drawing per state for one
 * example week, so the days stand as the kit's earlier day marks until the line can be drawn for any week
 * (design/alpy/QUESTIONS.md). Today is the letter on the sun disc; a played day is filled with the check.
 */
@Composable
private fun WeekRow(week: List<WeekDayState>, today: LocalDate, locale: Locale) {
    Row(Modifier.fillMaxWidth()) {
        week.forEachIndexed { i, day ->
            val weekday = DayOfWeek.entries[i]
            val isToday = weekday == today.dayOfWeek
            val description = stringResource(
                R.string.ski_alpy_week_day,
                weekday.getDisplayName(TextStyle.FULL, locale),
                stringResource(day.words()),
            )
            Column(
                Modifier.weight(1f).clearAndSetSemantics { contentDescription = description },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AlpyDimens.space6),
            ) {
                DayMark(day)
                Text(
                    weekday.getDisplayName(TextStyle.NARROW, locale),
                    style = if (isToday) {
                        AlpyTheme.typography.labelSmallProminent
                    } else {
                        MaterialTheme.typography.labelSmall
                    },
                    color = if (isToday) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.clip(AlpyShapes.full)
                        .background(
                            if (isToday) {
                                MaterialTheme.colorScheme.tertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLowest
                            },
                        )
                        .padding(horizontal = AlpyDimens.space6, vertical = AlpyDimens.space2),
                )
            }
        }
    }
}

/** A day's mark (kit-streak-week mark, 28 dp): played filled with the check, covered by the skip pale, else a ring. */
@Composable
private fun DayMark(day: WeekDayState) {
    val colors = MaterialTheme.colorScheme
    val (fill, edge) = when (day) {
        WeekDayState.PLAYED -> AlpyTheme.colors.title to AlpyTheme.colors.title
        WeekDayState.COVERED -> colors.secondaryContainer to colors.secondaryContainer
        WeekDayState.TODAY_OPEN, WeekDayState.MISSED -> colors.surfaceContainerLowest to colors.outline
        else -> colors.surfaceContainerLowest to colors.outlineVariant
    }
    Box(
        Modifier.size(MARK).clip(AlpyShapes.full).background(fill)
            .border(AlpyDimens.strokeIndicator, edge, AlpyShapes.full),
        contentAlignment = Alignment.Center,
    ) {
        when (day) {
            WeekDayState.PLAYED -> AlpyIcon(R.drawable.ski_alpy_ic_check, tint = colors.onPrimary, size = 16.dp)
            WeekDayState.COVERED -> AlpyIcon(R.drawable.ski_alpy_ic_check, tint = AlpyTheme.colors.title, size = 16.dp)
            WeekDayState.MISSED -> AlpyIcon(R.drawable.ski_alpy_ic_close, tint = colors.onSurfaceVariant, size = 16.dp)
            else -> Unit
        }
    }
}

@StringRes
private fun WeekDayState.words(): Int = when (this) {
    WeekDayState.PLAYED -> R.string.ski_alpy_week_played
    WeekDayState.COVERED -> R.string.ski_alpy_week_covered
    WeekDayState.MISSED -> R.string.ski_alpy_week_missed
    WeekDayState.TODAY_OPEN -> R.string.ski_alpy_week_today
    WeekDayState.TO_COME -> R.string.ski_alpy_week_to_come
    WeekDayState.NONE -> R.string.ski_alpy_week_none
}

/** The skip (kv-skip): the jump, "**1 skip ready** · covers one missed day"; frosted while there is none. */
@Composable
private fun SkipLine(state: ProfileUiState) {
    val ready = state.game.skips > 0
    val bold = stringResource(
        when {
            ready -> R.string.ski_alpy_skip_ready
            state.game.streak >= GameStreak.SKIP_EVERY || state.game.coveredDay != null ->
                R.string.ski_alpy_skip_left_none
            else -> R.string.ski_alpy_skip_none_yet
        },
    )
    val words = when {
        !ready -> stringResource(R.string.ski_alpy_skip_earn, GameStreak.SKIP_EVERY)
        state.mood == GameMood.PLAYED_TODAY -> stringResource(R.string.ski_alpy_skip_covers_one)
        else -> stringResource(R.string.ski_alpy_skip_covers_today)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
    ) {
        Image(
            painterResource(if (ready) R.drawable.ski_alpy_profile_skip else R.drawable.ski_alpy_profile_skip_none),
            contentDescription = null,
            modifier = Modifier.size(SKIP_W, AlpyDimens.space32),
        )
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(bold) }
                append(" · ")
                append(words)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** "Snow Rush": the two number tiles and the leaderboard card, which opens the game. */
@Composable
private fun GameSection(state: ProfileUiState, onPlay: () -> Unit) {
    HomeSection(stringResource(R.string.ski_alpy_snow_rush)) {
        Row(horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space12)) {
            StatTile(
                R.drawable.ski_alpy_profile_record,
                state.game.record,
                stringResource(R.string.ski_alpy_game_record),
                Modifier.weight(1f),
            )
            StatTile(
                R.drawable.ski_alpy_profile_flakes,
                state.game.flakes,
                stringResource(R.string.ski_alpy_game_flakes),
                Modifier.weight(1f),
            )
        }
        SnowCapped(CapTier.SETTLED) {
            ListCard(
                Modifier.clickable(
                    onClickLabel = stringResource(R.string.ski_alpy_leaderboard_open),
                    role = Role.Button,
                    onClick = onPlay,
                ),
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(AlpyDimens.space16),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
                ) {
                    AlpyIcon(R.drawable.ski_alpy_ic_group, tint = AlpyTheme.colors.title, size = AlpyDimens.sizeIconSm)
                    Text(
                        stringResource(R.string.ski_alpy_leaderboard_today),
                        style = MaterialTheme.typography.titleMedium,
                        color = AlpyTheme.colors.title,
                        modifier = Modifier.weight(1f),
                    )
                    Chevron()
                }
            }
        }
    }
}

/** A number tile (kv-stat-tile): its picture, the number in Data/Medium, what it is. */
@Composable
private fun StatTile(@DrawableRes art: Int, number: Int, label: String, modifier: Modifier = Modifier) {
    ListCard(modifier.semantics(mergeDescendants = true) {}) {
        Column(Modifier.padding(AlpyDimens.space16)) {
            Image(painterResource(art), contentDescription = null, modifier = Modifier.size(AlpyDimens.space48))
            Text(
                "%,d".format(alpyLocale(), number),
                style = AlpyTheme.typography.dataMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = AlpyDimens.space4),
            )
            Text(label, style = MaterialTheme.typography.bodyMedium, color = AlpyTheme.colors.onSurfaceSecondary)
        }
    }
}

private val STAGE = 140.dp
private val ART_W = 136.dp
private val ART_H = 139.dp
private val BUBBLE_W = 168.dp
private val BUBBLE_TOP = 17.dp
private val BUBBLE_PAD = 14.dp
private val TAIL = 16.dp
private val TAIL_TOP = 32.dp
private const val TAIL_TIP = 0.58f
private val MARK = 28.dp
private val SKIP_W = 44.dp
