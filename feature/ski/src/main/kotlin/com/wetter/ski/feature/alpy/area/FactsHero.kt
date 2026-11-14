@file:Suppress("MatchingDeclarationName") // the header with its label type

package com.wetter.ski.feature.alpy.area

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.alpy.visual.cardLight
import com.wetter.ski.feature.planner.data.Freshness as ResortFreshness

/** A label on the sky: [value] (optional small [unit]) over [note]; leader at [x], foot at [bottom] from the top. */
data class SceneLabel(val value: String, val unit: String?, val note: String, val x: Float, val bottom: Float)

/**
 * The header of Lifts and Pistes (kv-hero --short + kv-pf1, kit/visual-facts.md 1b, 1c): the short clear sky behind
 * Back and the area name, the official scene (360 x 190, edge to edge) with its two labels, the open row and the
 * ribbon; the sheet's foot curved (28). Official data: the resort's source shows only when not fresh.
 */
@Suppress("LongParameterList", "LongMethod")
@Composable
fun FactsHero(
    name: String,
    onBack: () -> Unit,
    @DrawableRes scene: Int,
    @DrawableRes snowfall: Int,
    labels: List<SceneLabel>,
    openLabel: String,
    openValue: String,
    share: Float,
    freshness: ResortFreshness,
    description: String,
) {
    Column(
        Modifier.fillMaxWidth().cardLight(FOOT)
            .clip(RoundedCornerShape(bottomStart = FOOT, bottomEnd = FOOT))
            .background(MaterialTheme.colorScheme.surfaceContainerLowest),
    ) {
        Box(Modifier.fillMaxWidth()) {
            Image(
                painterResource(com.wetter.ski.feature.R.drawable.ski_alpy_head_clear),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxWidth().height(SKY),
            )
            Image(
                painterResource(snowfall),
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxWidth().height(SKY),
            )
            Column(Modifier.statusBarsPadding()) {
                TabTopBar(name, onBack)
                BoxWithConstraints(
                    Modifier.fillMaxWidth().aspectRatio(SCENE_W / SCENE_H)
                        .clearAndSetSemantics { contentDescription = description },
                ) {
                    val scale = maxWidth / SCENE_W
                    Image(
                        painterResource(scene),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                    )
                    labels.forEachIndexed { i, label ->
                        SceneLabelText(label, scale * label.x, scale * label.bottom, alignEnd = i > 0)
                    }
                }
            }
        }
        Column(
            Modifier.padding(start = AlpyDimens.space16, end = AlpyDimens.space16, bottom = AlpyDimens.space16),
            verticalArrangement = Arrangement.spacedBy(AlpyDimens.space12),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    openLabel,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Text(openValue, style = AlpyTheme.typography.dataSmall, color = MaterialTheme.colorScheme.onSurface)
            }
            Box(
                Modifier.fillMaxWidth().height(RIBBON).clip(AlpyShapes.full)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            ) {
                Box(
                    Modifier.fillMaxWidth(share.coerceIn(0f, 1f)).fillMaxHeight().clip(AlpyShapes.full)
                        .background(MaterialTheme.colorScheme.secondary),
                )
            }
            OfficialSource(freshness)
        }
    }
}

/** A label standing on its leader: the first starts at [x], the others end at it; its bottom at [bottom]. */
@Composable
private fun SceneLabelText(label: SceneLabel, x: Dp, bottom: Dp, alignEnd: Boolean) {
    Column(
        Modifier.layout { measurable, constraints ->
            val p = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
            layout(0, 0) {
                val left = if (alignEnd) x.roundToPx() - p.width else x.roundToPx() - LEADER_INSET.roundToPx()
                p.place(left, bottom.roundToPx() - p.height)
            }
        },
        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start,
    ) {
        Text(
            buildAnnotatedString {
                append(label.value)
                label.unit?.let {
                    withStyle(SpanStyle(fontSize = MaterialTheme.typography.titleSmall.fontSize)) { append(" $it") }
                }
            },
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            label.note,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** The tabs' top: Back and the area name, scrolling away with the page. */
@Composable
fun TabTopBar(name: String, onBack: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(AlpyDimens.space64).padding(horizontal = AlpyDimens.space4),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
    ) {
        BarIcon(
            com.wetter.ski.feature.R.drawable.ski_alpy_ic_arrow_back,
            androidx.compose.ui.res.stringResource(com.wetter.ski.feature.R.string.ski_alpy_back_to, name),
            onBack,
        )
        Text(name, style = MaterialTheme.typography.headlineSmall, color = AlpyTheme.colors.title)
    }
}

private const val SCENE_W = 360f
private const val SCENE_H = 190f
private val FOOT = 28.dp
private val SKY = 240.dp
private val RIBBON = 12.dp
private val LEADER_INSET = 2.dp
