@file:Suppress("TooManyFunctions") // the kit parts Home, the brief and the Ski areas tab share

package com.wetter.ski.feature.alpy.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.area.Chevron
import com.wetter.ski.feature.alpy.components.AlpyIcon
import com.wetter.ski.feature.alpy.components.DayScoreRowPill
import com.wetter.ski.feature.alpy.components.hourLabel
import com.wetter.ski.feature.alpy.data.AreaDay
import com.wetter.ski.feature.alpy.data.PackItem
import com.wetter.ski.feature.alpy.data.Reason
import com.wetter.ski.feature.alpy.data.ReasonKind
import com.wetter.ski.feature.alpy.data.ReasonTime
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.alpy.theme.alpyShadow
import com.wetter.ski.feature.alpy.visual.cardLight
import com.wetter.ski.feature.planner.ShortDateFormat
import com.wetter.ski.feature.planner.conditions.WeatherWarning
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/*
 * Kit parts of parts 4 to 8 (design/alpy, the specs in each part's `kit` folder, CSS `kit.css` rows 4 to 8 and
 * `kit-visual.css`): the band hero, the place chip, reason rows, official warning cards, area rows, the map tiles.
 */

/**
 * The band hero (kv-hero --band): the blue-hour art edge to edge over the dawn light, melting into the white sheet the
 * answer stands on; curved foot 28. [bar] sits in the top app bar's place over the art and scrolls away with the page.
 */
@Composable
fun BandHero(
    modifier: Modifier = Modifier,
    bar: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val sheet = MaterialTheme.colorScheme.surfaceContainerLowest
    val wash = lerp(MaterialTheme.colorScheme.background, DawnHorizon, DAWN_SHARE)
    Box(
        modifier.fillMaxWidth().cardLight(FOOT).clip(RoundedCornerShape(bottomStart = FOOT, bottomEnd = FOOT))
            .drawBehind {
                val washEnd = (WASH_UNTIL.toPx() / size.height).coerceAtMost(1f)
                val sheetFrom = (SHEET_FROM.toPx() / size.height).coerceIn(washEnd, 1f)
                drawRect(Brush.verticalGradient(0f to wash, washEnd to wash, sheetFrom to sheet, 1f to sheet))
            },
    ) {
        Image(
            painterResource(R.drawable.ski_alpy_band_home_bluehour),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter,
            modifier = Modifier.fillMaxWidth().height(statusBar + BAND),
        )
        Box(
            Modifier.padding(top = statusBar).fillMaxWidth().height(AlpyDimens.sizeTopAppBar)
                .padding(horizontal = AlpyDimens.space16),
            contentAlignment = Alignment.CenterStart,
        ) { bar() }
        Column(
            Modifier.padding(
                start = AlpyDimens.space16,
                end = AlpyDimens.space16,
                top = statusBar + CONTENT_TOP,
                bottom = AlpyDimens.space24,
            ),
            content = content,
        )
    }
}

/** The place button as a white chip on the art (kit-place-button + kv-place-chip): 40 high in a 48 dp target. */
@Composable
fun PlaceChip(text: String, description: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.heightIn(min = AlpyDimens.sizeTouchTarget)
            .clickable(onClickLabel = description, role = Role.Button, onClick = onClick)
            .clearAndSetSemantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier.height(AlpyDimens.sizeContainerS).alpyShadow(AlpyTheme.elevation.level1, AlpyDimens.space20)
                .clip(AlpyShapes.full).background(MaterialTheme.colorScheme.surfaceContainerLowest)
                .padding(start = AlpyDimens.space8, end = AlpyDimens.space12),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space6),
        ) {
            AlpyIcon(R.drawable.ski_alpy_ic_location_on, tint = AlpyTheme.colors.title)
            Text(text, style = MaterialTheme.typography.titleMedium, color = AlpyTheme.colors.title, maxLines = 1)
            AlpyIcon(R.drawable.ski_alpy_ic_arrow_drop_down, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** A quiet line under the bars ("Your ski brief comes at 19:00"): a 20 dp icon and Body/Medium. */
@Composable
fun QuietLine(@DrawableRes icon: Int, text: String, modifier: Modifier = Modifier) {
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
    ) {
        AlpyIcon(icon, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = AlpyDimens.sizeIconSm)
        Text(text, style = MaterialTheme.typography.bodyMedium, color = AlpyTheme.colors.onSurfaceSecondary)
    }
}

/** A section on the snow page: its head (Title/Small, title ink) 8 dp over its cards. */
@Composable
fun HomeSection(
    title: String,
    modifier: Modifier = Modifier,
    trailing: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(AlpyDimens.space8)) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = AlpyDimens.space20).padding(horizontal = AlpyDimens.space4),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = AlpyTheme.colors.title,
                modifier = Modifier.weight(1f),
            )
            trailing?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.labelMedium,
                    color = AlpyTheme.colors.onSurfaceSecondary,
                    modifier = Modifier.padding(end = AlpyDimens.space12),
                )
            }
        }
        content()
    }
}

/** A white list card on the snow page (kit-card--page list): corner 16, the card light, rows edge to edge. */
@Composable
fun ListCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxWidth().cardLight(AlpyDimens.space16).clip(AlpyShapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest),
        content = content,
    )
}

/** The hairline between the rows of a list card, inset by the row's padding. */
@Composable
fun RowDivider(modifier: Modifier = Modifier, inset: Dp = AlpyDimens.space16) {
    Box(
        modifier.padding(start = inset).fillMaxWidth().height(AlpyDimens.strokeHairline)
            .background(MaterialTheme.colorScheme.outlineVariant),
    )
}

/**
 * An area row (kit-area-row): the name over an optional line, then what stands in the pill's place ([trailing]: the
 * row pill, an opening date or "Can't judge yet") and the chevron. The whole row opens the ski area; with [onClick]
 * null the card around it is the target.
 */
@Composable
fun AreaRow(
    name: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    line: String? = null,
    trailing: @Composable () -> Unit,
) {
    Row(
        modifier.fillMaxWidth().heightIn(min = if (line == null) AlpyDimens.sizeContainerM else ROW_TWO_LINE)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick, role = Role.Button) else Modifier)
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = AlpyDimens.space16, vertical = AlpyDimens.space12),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space12),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AlpyDimens.space2)) {
            Text(name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            line?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        trailing()
        Chevron()
    }
}

/** What stands in the pill's place: the row pill, or "Can't judge yet" in words (no number, no bar). */
@Composable
fun ScoreOrWords(day: AreaDay) {
    val score = day.score
    if (score != null) {
        DayScoreRowPill(score.value)
    } else {
        Text(
            stringResource(R.string.ski_alpy_cant_judge_yet),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
    }
}

/** "Opens **Fri 20 Nov**" (kit-opening-date): plain text in the pill's place, never a pill. */
@Composable
fun OpeningDate(opens: LocalDate, modifier: Modifier = Modifier) {
    val date = ShortDateFormat.format(opens)
    Text(
        buildAnnotatedString {
            append(stringResource(R.string.ski_alpy_opens))
            append(" ")
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(date) }
        },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        modifier = modifier,
    )
}

/** The picture and the two lines of a reason row (kv-reasons): the value in Title/Medium over its meaning. */
data class ReasonText(@param:DrawableRes val picture: Int, val value: String, val meaning: String)

/** One reason per 64 dp row: its picture (40 dp at 65 %), the value over its meaning, both in ink. */
@Composable
fun ReasonRow(reason: ReasonText, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().heightIn(min = AlpyDimens.space64).padding(vertical = AlpyDimens.space12)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space16),
    ) {
        Image(
            painterResource(reason.picture),
            contentDescription = null,
            modifier = Modifier.size(AlpyDimens.space40).alpha(PICTURE_ALPHA),
        )
        Column {
            Text(
                reason.value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                reason.meaning,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/** Reason rows with full-width hairlines between them. */
@Composable
fun ReasonRows(reasons: List<ReasonText>, modifier: Modifier = Modifier) {
    Column(modifier) {
        reasons.forEachIndexed { i, reason ->
            if (i > 0) RowDivider(inset = AlpyDimens.space0)
            ReasonRow(reason)
        }
    }
}

/** The words of a forecast reason: "From 13:00" over "wind at the top", "15 cm" over "fresh snow". */
@Composable
fun Reason.text(): ReasonText {
    val clock = hour?.let { "${hourLabel(it)}:00" }.orEmpty()
    val value = when {
        kind == ReasonKind.SNOW -> stringResource(R.string.ski_alpy_snow_cm, amount ?: 0)
        time == ReasonTime.UNTIL -> stringResource(R.string.ski_alpy_reason_until, clock)
        time == ReasonTime.FROM -> stringResource(R.string.ski_alpy_reason_from, clock)
        else -> stringResource(R.string.ski_alpy_reason_all_day)
    }
    val (picture, meaning) = when (kind) {
        ReasonKind.SNOW -> R.drawable.ski_alpy_why_snow to R.string.ski_alpy_reason_snow
        ReasonKind.SUN -> R.drawable.ski_alpy_why_sun to R.string.ski_alpy_reason_sun
        ReasonKind.WIND -> R.drawable.ski_alpy_why_wind to R.string.ski_alpy_reason_wind
        ReasonKind.CLOUD -> R.drawable.ski_alpy_why_cloud to R.string.ski_alpy_reason_cloud
        ReasonKind.RAIN -> R.drawable.ski_alpy_why_cloud to R.string.ski_alpy_reason_rain
    }
    return ReasonText(picture, value, stringResource(meaning))
}

/** "Before you go": "Buff and goggles" over "feels −12° up top", "Sun cream" over "bright sun at Hintertux". */
@Composable
fun PackItem.text(areaName: String): ReasonText = when (this) {
    is PackItem.Cold -> ReasonText(
        R.drawable.ski_alpy_why_cold,
        stringResource(R.string.ski_alpy_pack_cold),
        stringResource(R.string.ski_alpy_pack_cold_why, "$feelsLike°".replace('-', '−')),
    )
    PackItem.Sun -> ReasonText(
        R.drawable.ski_alpy_why_sun,
        stringResource(R.string.ski_alpy_pack_sun),
        stringResource(R.string.ski_alpy_pack_sun_why, areaName),
    )
}

/**
 * An official warning (kit-warning-card): white with a hairline, the library warning icon 32, the title and one line;
 * the same card as the avalanche danger. Official data stays apart from Alpy's own cards (no light, no shadow).
 */
@Composable
fun WarningCard(@DrawableRes icon: Int, title: String, line: String, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().clip(AlpyShapes.large).background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(AlpyDimens.strokeHairline, MaterialTheme.colorScheme.outlineVariant, AlpyShapes.large)
            .semantics(mergeDescendants = true) {}
            .padding(AlpyDimens.space16),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space12),
    ) {
        Image(painterResource(icon), contentDescription = null, modifier = Modifier.size(AlpyDimens.space32))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AlpyDimens.space4)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(line, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

/** An official weather warning for [areaName]: "Level 2 wind warning" over "Hintertux · Sat 16:00 to 22:00". */
@Composable
fun WeatherWarningCard(warning: WeatherWarning, areaName: String, modifier: Modifier = Modifier) {
    val kind = WarningKind.of(warning.group)
    val title = kind.word?.let { stringResource(R.string.ski_alpy_warning_title, warning.severity, stringResource(it)) }
        ?: warning.headline
    val from = warning.from
    val until = warning.until
    val whenText = when {
        from != null && until != null && from.toLocalDate() == until.toLocalDate() ->
            stringResource(R.string.ski_alpy_hours_range, from.format(dayTime()), until.format(TIME))
        from != null && until != null ->
            stringResource(R.string.ski_alpy_hours_range, from.format(dayTime()), until.format(dayTime()))
        until != null -> stringResource(R.string.ski_alpy_reason_until, until.format(dayTime()))
        else -> null
    }
    val line = whenText?.let { stringResource(R.string.ski_alpy_warning_line, areaName, it) } ?: areaName
    WarningCard(kind.icon(warning.severity), title, line, modifier)
}

/** The two map tiles (kit-map-tiles + kv-tiles): each one whole card, the picture, then the opener row. */
@Composable
fun MapTiles(onScores: () -> Unit, onSun: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space12)) {
        MapTile(
            picture = R.drawable.ski_alpy_basemap_tyrol,
            focus = BiasAlignment(horizontalBias = 0f, verticalBias = MAP_FOCUS),
            icon = R.drawable.ski_alpy_ic_day_score,
            title = stringResource(R.string.ski_alpy_tile_scores),
            description = stringResource(R.string.ski_alpy_tile_scores_description),
            onClick = onScores,
            modifier = Modifier.weight(1f),
        )
        MapTile(
            picture = R.drawable.ski_alpy_first_sun_scene,
            focus = BiasAlignment(horizontalBias = SUN_FOCUS_X, verticalBias = SUN_FOCUS_Y),
            icon = R.drawable.ski_alpy_ic_sun,
            title = stringResource(R.string.ski_alpy_layer_sun),
            description = stringResource(R.string.ski_alpy_tile_sun_description),
            onClick = onSun,
            modifier = Modifier.weight(1f),
        )
    }
}

@Suppress("LongParameterList")
@Composable
private fun MapTile(
    @DrawableRes picture: Int,
    focus: Alignment,
    @DrawableRes icon: Int,
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.cardLight(AlpyDimens.space16).clip(AlpyShapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .clickable(onClickLabel = description, role = Role.Button, onClick = onClick)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        Image(
            painterResource(picture),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = focus,
            modifier = Modifier.fillMaxWidth().aspectRatio(TILE_RATIO),
        )
        Row(
            Modifier.fillMaxWidth().height(AlpyDimens.sizeTouchTarget).padding(horizontal = AlpyDimens.space8),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space6),
        ) {
            AlpyIcon(icon, tint = AlpyTheme.colors.title, size = AlpyDimens.sizeIconXs)
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = AlpyTheme.colors.title,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
            Chevron()
        }
    }
}

/** "Sat 16:00" in the app's language. */
private fun dayTime(): DateTimeFormatter = DateTimeFormatter.ofPattern("EEE HH:mm", java.util.Locale.getDefault())

private val TIME: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

/** dawn-horizon (`--kv-dawn-horizon`): 55 % of it over the page colour is the dawn light under the band. */
private val DawnHorizon = Color(DAWN_HORIZON)
private const val DAWN_HORIZON = 0xFFF1D8D2
private const val DAWN_SHARE = 0.55f
private val WASH_UNTIL = 160.dp
private val SHEET_FROM = 420.dp
private val FOOT = 28.dp

/** The frame's 186 dp band and 180 dp content top, less its 24 dp status bar (the device's is added). */
private val BAND = 162.dp
private val CONTENT_TOP = 156.dp
private val ROW_TWO_LINE = 72.dp
private const val PICTURE_ALPHA = 0.65f
private const val TILE_RATIO = 16f / 9f
private const val MAP_FOCUS = -0.45f
private const val SUN_FOCUS_X = -0.4f
private const val SUN_FOCUS_Y = -0.24f
