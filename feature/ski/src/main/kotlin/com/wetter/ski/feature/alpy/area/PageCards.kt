@file:Suppress("TooManyFunctions") // the ski area page's cards, one file

package com.wetter.ski.feature.alpy.area

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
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
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.components.AlpyButton
import com.wetter.ski.feature.alpy.components.AlpyIcon
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.alpy.visual.cardLight
import com.wetter.ski.feature.planner.data.Resort

/*
 * The ski area page's cards in the r6 look of delivery 2 (part-1 `page`, part-3 `pageon`): kit/visual-brief-card.md,
 * kit/visual-avalanche.md, kit/official-status.md, kit/spot-sun-shade.md.
 */

/** White page card: corner 16, the card light, padding 16. */
@Composable
fun WhiteCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    gap: androidx.compose.ui.unit.Dp = AlpyDimens.space16,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier.fillMaxWidth().cardLight(AlpyDimens.space16).clip(AlpyShapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(AlpyDimens.space16),
        verticalArrangement = Arrangement.spacedBy(gap),
        content = content,
    )
}

/** "Get your ski brief" (kv-brief, Get): title, one line, the page's one Filled action (S, full width). */
@Composable
fun BriefGetCard(onStart: () -> Unit, modifier: Modifier = Modifier) {
    WhiteCard(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(AlpyDimens.space4)) {
            Text(
                stringResource(R.string.ski_alpy_brief_cta_title),
                style = MaterialTheme.typography.headlineSmall,
                color = AlpyTheme.colors.title,
            )
            Text(
                stringResource(R.string.ski_alpy_brief_cta_text),
                style = MaterialTheme.typography.bodyMedium,
                color = AlpyTheme.colors.onSurfaceSecondary,
            )
        }
        AlpyButton(stringResource(R.string.ski_alpy_brief_cta_button), onStart, modifier = Modifier.fillMaxWidth())
    }
}

/** The official avalanche danger (kit warning card, kv-aval): the library icon, the official word, never a number. */
@Suppress("LongMethod")
@Composable
fun AvalancheCard(
    avalanche: Avalanche,
    areaName: String,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    /** Home and the brief name the area in the card's line ("Hintertux · Latest official bulletin"). */
    showArea: Boolean = false,
) {
    val level = (avalanche as? Avalanche.Level)?.level
    val severe = level != null && level >= SEVERE_FROM
    val title = when {
        level != null -> stringResource(avalancheWord(level))
        avalanche == Avalanche.Broken -> stringResource(R.string.ski_alpy_aval_broken)
        else -> stringResource(R.string.ski_alpy_aval_none_title)
    }
    val words = if (level != null) {
        stringResource(R.string.ski_alpy_aval_latest)
    } else {
        stringResource(R.string.ski_alpy_aval_none_text)
    }
    val line = if (showArea) stringResource(R.string.ski_alpy_warning_line, areaName, words) else words
    val description = level?.let { stringResource(R.string.ski_alpy_aval_description, areaName, it, title) }
        ?: "$title. $line"
    val shape = AlpyShapes.large
    val glow = with(LocalDensity.current) { AlpyDimens.space16.toPx() }
    Row(
        modifier.fillMaxWidth().clip(shape)
            .background(
                if (severe) {
                    Brush.verticalGradient(listOf(SEVERE_TOP, MaterialTheme.colorScheme.errorContainer), endY = glow)
                } else {
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.surfaceContainerLowest,
                            MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                    )
                },
            )
            .border(
                AlpyDimens.strokeHairline,
                if (severe) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant,
                shape,
            )
            .then(if (level != null) Modifier.clickable(onClick = onOpen, role = Role.Button) else Modifier)
            .clearAndSetSemantics { contentDescription = description }
            .padding(AlpyDimens.space16),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space16),
    ) {
        Image(painterResource(avalancheIcon(level)), null, Modifier.size(AlpyDimens.space32))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AlpyDimens.space4)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = if (severe) AlpyTheme.colors.errorText else MaterialTheme.colorScheme.onSurface,
            )
            Text(line, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        }
        if (level != null) Chevron()
    }
}

@Suppress("MagicNumber") // the European scale, 1 to 5
@DrawableRes
internal fun avalancheIcon(level: Int?): Int = when (level) {
    null -> R.drawable.ski_alpy_avalanches_no_level
    1, 2 -> R.drawable.ski_alpy_avalanches_tolerable
    3 -> R.drawable.ski_alpy_avalanches_difficult
    4 -> R.drawable.ski_alpy_avalanches_danger
    else -> R.drawable.ski_alpy_avalanches_extreme
}

/**
 * "Today on the mountain" (one official card, D254): "18 of 21 lifts open ›" and "52 of 60 km pistes open ›", each
 * with the open share as a ribbon; the resort's source only when not fresh.
 */
@Composable
fun TodayOnMountainCard(resort: Resort, onLifts: () -> Unit, onPistes: () -> Unit, modifier: Modifier = Modifier) {
    val shape = AlpyShapes.large
    Column(
        modifier.fillMaxWidth().clip(shape).background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(AlpyDimens.strokeHairline, MaterialTheme.colorScheme.outlineVariant, shape)
            .padding(top = AlpyDimens.space16),
    ) {
        Text(
            stringResource(R.string.ski_alpy_today_mountain),
            style = AlpyTheme.typography.labelSmallProminent,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = AlpyDimens.space16),
        )
        MountainRow(
            R.drawable.ski_alpy_ic_gondola,
            stringResource(R.string.ski_alpy_of_total, resort.liftsOpen, resort.liftsTotal),
            stringResource(R.string.ski_alpy_lifts_open_short),
            resort.liftsOpen.toFloat() / resort.liftsTotal.coerceAtLeast(1),
            onLifts,
        )
        Box(
            Modifier.padding(start = AlpyDimens.space16).fillMaxWidth().height(AlpyDimens.strokeHairline)
                .background(MaterialTheme.colorScheme.outlineVariant),
        )
        MountainRow(
            R.drawable.ski_alpy_ic_piste,
            stringResource(R.string.ski_alpy_of_total_km, resort.pistesOpenKm, resort.pistesTotalKm),
            stringResource(R.string.ski_alpy_pistes_open_short),
            resort.pistesOpenKm.toFloat() / resort.pistesTotalKm.coerceAtLeast(1),
            onPistes,
        )
        Box(Modifier.padding(start = AlpyDimens.space16, end = AlpyDimens.space16, bottom = AlpyDimens.space8)) {
            OfficialSource(resort.freshness)
        }
    }
}

@Composable
private fun MountainRow(@DrawableRes icon: Int, count: String, what: String, share: Float, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = AlpyDimens.space64).clickable(onClick = onClick, role = Role.Button)
            .padding(horizontal = AlpyDimens.space16, vertical = AlpyDimens.space12),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space16),
    ) {
        AlpyIcon(icon, tint = AlpyTheme.colors.title)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AlpyDimens.space8)) {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(count) }
                    append(" ")
                    append(what)
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Ribbon(share)
        }
        Chevron()
    }
}

/** The open share (kv-ribbon): 6 dp high, at most 200 dp wide, `secondary` on `surface-container-high`. */
@Composable
private fun Ribbon(share: Float) {
    Box(
        Modifier.widthIn(max = RIBBON_MAX).fillMaxWidth().height(RIBBON_H).clip(AlpyShapes.full)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Box(
            Modifier.fillMaxWidth(share.coerceIn(0f, 1f)).fillMaxHeight().clip(AlpyShapes.full)
                .background(MaterialTheme.colorScheme.secondary),
        )
    }
}

/** A list row card in the Follow the sun family (white or splash): art 48, title, one line, chevron. */
@Suppress("LongParameterList")
@Composable
fun FeatureRowCard(
    @DrawableRes art: Int,
    title: String,
    line: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    splash: Boolean = false,
) {
    Row(
        modifier.fillMaxWidth().cardLight(AlpyDimens.space16).clip(AlpyShapes.large)
            .background(
                if (splash) {
                    Brush.linearGradient(listOf(MaterialTheme.colorScheme.tertiaryContainer, AlpyTheme.colors.ice))
                } else {
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.surfaceContainerLowest,
                            MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                    )
                },
            )
            .clickable(onClick = onClick, role = Role.Button)
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = AlpyDimens.space16, vertical = AlpyDimens.space16),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space16),
    ) {
        Image(painterResource(art), null, Modifier.size(ART))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AlpyDimens.space4)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = AlpyTheme.colors.title)
            Text(line, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        }
        Chevron()
    }
}

/** One fact cell: icon and label, the value, an optional note under it ("07 to 12"). */
data class Fact(@param:DrawableRes val icon: Int, val label: String, val value: String, val note: String? = null)

/** Three equal fact cells with hairlines between them (kv-facts): icon and label over the value and its note. */
@Composable
fun FactCells(facts: List<Fact>, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        facts.forEachIndexed { i, fact ->
            val (icon, label, value) = fact
            val note = fact.note
            if (i > 0) {
                Box(
                    Modifier.width(AlpyDimens.strokeHairline).fillMaxHeight()
                        .background(MaterialTheme.colorScheme.outlineVariant),
                )
            }
            Column(
                Modifier.weight(1f).semantics(mergeDescendants = true) {},
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space6),
                ) {
                    AlpyIcon(icon, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = AlpyDimens.sizeIconSm)
                    Text(
                        label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                note?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
internal fun Chevron() {
    AlpyIcon(R.drawable.ski_alpy_ic_chevron_right, tint = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** The official word for an avalanche [level] (1 to 5): "High avalanche danger", or [short] "High" under a heading. */
@Suppress("MagicNumber") // the European scale, 1 to 5
@StringRes
internal fun avalancheWord(level: Int, short: Boolean = false): Int = when (level.coerceIn(1, MAX_LEVEL)) {
    1 -> if (short) R.string.ski_alpy_aval_word_1 else R.string.ski_alpy_aval_1
    2 -> if (short) R.string.ski_alpy_aval_word_2 else R.string.ski_alpy_aval_2
    3 -> if (short) R.string.ski_alpy_aval_word_3 else R.string.ski_alpy_aval_3
    4 -> if (short) R.string.ski_alpy_aval_word_4 else R.string.ski_alpy_aval_4
    else -> if (short) R.string.ski_alpy_aval_word_5 else R.string.ski_alpy_aval_5
}

private const val SEVERE_FROM = 4
private const val MAX_LEVEL = 5

/**
 * The severe card's glow (levels 4 and 5, kv-aval--severe `--kv-sev-top`): primitive red-100 at the top edge, to the
 * error container (red-50) by 16 dp. No colour role carries red-100 in Light (the generated theme has roles only).
 */
private val SEVERE_TOP = Color(KV_SEV_TOP)
private const val KV_SEV_TOP = 0xFFFFDAD6
private val RIBBON_MAX = 200.dp
private val RIBBON_H = 6.dp
private val ART = 48.dp
