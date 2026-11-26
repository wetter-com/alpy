package com.wetter.ski.feature.alpy.home

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.area.BarIcon
import com.wetter.ski.feature.alpy.components.AlpyButton
import com.wetter.ski.feature.alpy.components.AlpyButtonSize
import com.wetter.ski.feature.alpy.components.AlpyIcon
import com.wetter.ski.feature.alpy.components.DayScorePill
import com.wetter.ski.feature.alpy.components.HourStrip
import com.wetter.ski.feature.alpy.components.alpyLocale
import com.wetter.ski.feature.alpy.data.AreaDay
import com.wetter.ski.feature.alpy.data.BriefReasons
import com.wetter.ski.feature.alpy.data.ScoreBand
import com.wetter.ski.feature.alpy.data.liftsFrom
import com.wetter.ski.feature.alpy.data.liftsTo
import com.wetter.ski.feature.alpy.map.MapDay
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyStatusBar
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.alpy.visual.PageEnding
import com.wetter.ski.feature.alpy.visual.SnowPage
import com.wetter.ski.feature.alpy.visual.SnowPageTone
import com.wetter.ski.feature.share.SkiShareProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.androidx.compose.koinViewModel
import java.io.File
import java.time.LocalDate
import java.time.format.TextStyle

/**
 * Your ski brief (part-4 `brief`): where it is best tomorrow and why, the two map tiles right after the answer, the
 * official warnings, the user's other areas, what to skip, what to bring. No navigation bar: "Share with your group"
 * is sticky at the foot. The top bar scrolls away with the page.
 */
@Composable
fun BriefScreen(onBack: () -> Unit, actions: HomeActions, viewModel: HomeViewModel = koinViewModel()) {
    AlpyStatusBar()
    val live by viewModel.ui.collectAsStateWithLifecycle()
    // the brief is tomorrow's, whatever day Home shows
    val state = live.copy(day = MapDay.TOMORROW)
    var share by rememberSaveable { mutableStateOf(false) }
    val pick = state.topPick
    Box(Modifier.fillMaxSize()) {
        SnowPage(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding()) {
                BandHero(bar = { BriefBar(onBack) }) {
                    if (pick != null) {
                        PickAnswer(pick, stringResource(R.string.ski_alpy_top_pick_tomorrow), day = null, onDay = {})
                        BriefWhy(pick, state.date)
                    } else {
                        Text(
                            stringResource(R.string.ski_alpy_no_forecast_tomorrow),
                            style = MaterialTheme.typography.bodyLarge,
                            color = AlpyTheme.colors.onSurfaceSecondary,
                        )
                    }
                }
                Column(
                    Modifier.padding(horizontal = AlpyDimens.space16).padding(top = AlpyDimens.space16),
                    verticalArrangement = Arrangement.spacedBy(AlpyDimens.space16),
                ) {
                    MapTiles(
                        onScores = actions.onScoreMap,
                        onSun = { pick?.let { actions.onSunMap(it.resort.id) } ?: actions.onScoreMap() },
                    )
                    WarningsSection(state, onWeather = actions.onWeather)
                    BriefAreas(state, actions.onOpenArea)
                    if (pick != null) BeforeYouGo(pick, state.date)
                }
                PageEnding(Modifier.padding(top = AlpyDimens.space8, bottom = ACTION_SPACE))
            }
        }
        if (pick != null) {
            ActionBar(Modifier.align(Alignment.BottomCenter)) {
                AlpyButton(
                    stringResource(R.string.ski_alpy_share_title),
                    { share = true },
                    size = AlpyButtonSize.M,
                    icon = R.drawable.ski_alpy_ic_share,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
    if (share && pick != null) {
        ShareSheet(
            pick = pick,
            alsoGreat = state.others.filter { it.score?.band == ScoreBand.GREAT },
            date = state.date,
            onShared = viewModel::briefShared,
            onClose = { share = false },
        )
    }
}

/** The brief's top bar on the art: Back and "Your ski brief". */
@Composable
private fun BriefBar(onBack: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space4),
    ) {
        BarIcon(R.drawable.ski_alpy_ic_arrow_back, stringResource(R.string.ski_alpy_back), onBack)
        Text(
            stringResource(R.string.ski_alpy_brief_title),
            style = MaterialTheme.typography.headlineSmall,
            color = AlpyTheme.colors.title,
        )
    }
}

/** The pick's why under the perforation of the hero (kv-why-stub): "Why" and one reason per row. */
@Composable
private fun BriefWhy(pick: AreaDay, date: LocalDate) {
    val forecast = pick.forecast ?: return
    val reasons = BriefReasons.reasons(forecast, date, pick.resort.liftsFrom, pick.resort.liftsTo)
    if (reasons.isEmpty()) return
    val rows = reasons.map { it.text() }
    val good = stringResource(R.string.ski_alpy_tone_good)
    val caution = stringResource(R.string.ski_alpy_tone_caution)
    // screen readers hear the tone as a word; it is never a colour
    val spoken = reasons.zip(rows).joinToString(". ") { (reason, row) ->
        "${if (reason.good) good else caution} ${row.value} ${row.meaning}"
    }
    val dash = MaterialTheme.colorScheme.outline
    Column(
        Modifier.padding(top = AlpyDimens.space24).fillMaxWidth()
            .drawWithContent {
                drawContent()
                drawLine(
                    dash,
                    Offset(0f, 0f),
                    Offset(size.width, 0f),
                    strokeWidth = DASH_HEIGHT.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(DASH.toPx(), DASH_GAP.toPx())),
                )
            }
            .padding(top = AlpyDimens.space16)
            .clearAndSetSemantics { contentDescription = spoken },
    ) {
        Text(
            stringResource(R.string.ski_alpy_why),
            style = AlpyTheme.typography.labelSmallProminent,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ReasonRows(rows)
    }
}

/** "Tomorrow in your areas" as on Home, then "Skip tomorrow": the user's areas with a poor day, and why. */
@Composable
private fun BriefAreas(state: HomeUiState, onOpenArea: (String) -> Unit) {
    val skip = state.skip
    val worth = state.others - skip.toSet()
    if (worth.isNotEmpty()) {
        HomeSection(stringResource(R.string.ski_alpy_your_areas_tomorrow)) { AreaCards(worth, state.date, onOpenArea) }
    }
    if (skip.isNotEmpty()) {
        HomeSection(stringResource(R.string.ski_alpy_skip_tomorrow)) {
            ListCard {
                skip.forEachIndexed { i, day ->
                    if (i > 0) RowDivider()
                    val why = day.forecast
                        ?.let { BriefReasons.main(it, state.date, day.resort.liftsFrom, day.resort.liftsTo) }?.text()
                    AreaRow(
                        day.resort.name,
                        onClick = { onOpenArea(day.resort.id) },
                        line = why?.let { stringResource(R.string.ski_alpy_reason_line, it.value, it.meaning) },
                    ) { ScoreOrWords(day) }
                }
            }
        }
    }
}

/** The sticky action bar (kit-action-bar): the page colour fading in over 32 dp, the action 16 dp over the inset. */
@Composable
private fun ActionBar(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier.fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0f to SnowPageTone.copy(alpha = 0f),
                    FADE_END to SnowPageTone,
                    1f to SnowPageTone,
                ),
            )
            .navigationBarsPadding()
            .padding(
                start = AlpyDimens.space16,
                end = AlpyDimens.space16,
                top = AlpyDimens.space32,
                bottom = AlpyDimens.space16,
            ),
    ) { content() }
}

/**
 * Share with your group (part-4 `share`): the picture that gets shared, where only (top pick, score, best hours, the
 * other great areas), and "Share picture", which opens Android's share menu with the image.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShareSheet(
    pick: AreaDay,
    alsoGreat: List<AreaDay>,
    date: LocalDate,
    onShared: () -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val picture = rememberGraphicsLayer()
    val chooser = stringResource(R.string.ski_alpy_share_picture)
    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Column(
            Modifier.padding(horizontal = AlpyDimens.space24).navigationBarsPadding()
                .padding(bottom = AlpyDimens.space24).verticalScroll(rememberScrollState()),
        ) {
            Text(
                stringResource(R.string.ski_alpy_share_title),
                style = MaterialTheme.typography.headlineSmall,
                color = AlpyTheme.colors.title,
            )
            Text(
                stringResource(R.string.ski_alpy_share_text),
                style = MaterialTheme.typography.bodyLarge,
                color = AlpyTheme.colors.onSurfaceSecondary,
                modifier = Modifier.padding(top = AlpyDimens.space8, bottom = AlpyDimens.space24),
            )
            SharePicture(
                pick,
                alsoGreat,
                date,
                Modifier.drawWithContent {
                    // the picture is recorded as it is drawn, so what is shared is what the sheet shows
                    picture.record { this@drawWithContent.drawContent() }
                    drawLayer(picture)
                },
            )
            AlpyButton(
                chooser,
                {
                    scope.launch {
                        if (sharePicture(context, picture, chooser)) onShared()
                    }
                },
                size = AlpyButtonSize.M,
                icon = R.drawable.ski_alpy_ic_share,
                modifier = Modifier.fillMaxWidth().padding(top = AlpyDimens.space24),
            )
        }
    }
}

/**
 * The picture (kit-share-card + kv-share): the band art, "Alpy · ski brief for Saturday", the top pick with its pill
 * and bars, and under the hairline the other great areas. It is read without the app, so it names the app and the day.
 */
@Composable
private fun SharePicture(pick: AreaDay, alsoGreat: List<AreaDay>, date: LocalDate, modifier: Modifier = Modifier) {
    val weekday = date.dayOfWeek.getDisplayName(TextStyle.FULL, alpyLocale())
    Column(
        modifier.fillMaxWidth().clip(AlpyShapes.large).background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(AlpyDimens.strokeHairline, MaterialTheme.colorScheme.outlineVariant, AlpyShapes.large),
    ) {
        Image(
            painterResource(R.drawable.ski_alpy_band_home_bluehour),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter,
            modifier = Modifier.fillMaxWidth().height(SHARE_ART),
        )
        Column(Modifier.padding(AlpyDimens.space16), verticalArrangement = Arrangement.spacedBy(AlpyDimens.space12)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
            ) {
                Box(
                    Modifier.size(AlpyDimens.sizeIconSm).clip(AlpyShapes.full).background(AlpyTheme.colors.title),
                    contentAlignment = Alignment.Center,
                ) {
                    AlpyIcon(
                        R.drawable.ski_alpy_ic_resorts_filled,
                        tint = MaterialTheme.colorScheme.surfaceContainerLowest,
                        size = BRAND_GLYPH,
                    )
                }
                Text(
                    stringResource(R.string.ski_alpy_share_brand, weekday),
                    style = AlpyTheme.typography.labelSmallProminent,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(AlpyDimens.space6)) {
                Text(
                    stringResource(R.string.ski_alpy_top_pick),
                    style = AlpyTheme.typography.labelSmallProminent,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(pick.resort.name, style = MaterialTheme.typography.headlineMedium, color = AlpyTheme.colors.title)
                DayScorePill(pick.score, stringResource(R.string.ski_alpy_no_day_score))
            }
            pick.score?.let { HourStrip(it, pick.resort.liftsFrom, pick.resort.liftsTo) }
            Text(
                stringResource(
                    R.string.ski_alpy_lifts_from_to,
                    pick.resort.liftsFrom.toString(),
                    pick.resort.liftsTo.toString(),
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (alsoGreat.isNotEmpty()) {
                RowDivider(inset = AlpyDimens.space0)
                Text(
                    stringResource(R.string.ski_alpy_share_also, alsoGreat.joinToString { it.resort.name }),
                    style = MaterialTheme.typography.bodySmall,
                    color = AlpyTheme.colors.onSurfaceSecondary,
                )
            }
        }
    }
}

/** Writes the recorded picture as a PNG into the app's cache and hands it to Android's share menu. */
private suspend fun sharePicture(context: Context, picture: GraphicsLayer, chooser: String): Boolean {
    val bitmap = picture.toImageBitmap().asAndroidBitmap()
    val file = withContext(Dispatchers.IO) {
        runCatching {
            File(context.cacheDir, SkiShareProvider.FOLDER).apply { mkdirs() }.resolve(SHARE_FILE).also { target ->
                target.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, it) }
            }
        }.getOrNull()
    }
    val uri = file?.let { FileProvider.getUriForFile(context, SkiShareProvider.authority(context), it) }
    val send = uri?.let {
        Intent(Intent.ACTION_SEND).setType("image/png").putExtra(Intent.EXTRA_STREAM, it)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    return send != null && runCatching { context.startActivity(Intent.createChooser(send, chooser)) }.isSuccess
}

private val ACTION_SPACE = 104.dp
private const val FADE_END = 0.3f
private val SHARE_ART = 64.dp
private val BRAND_GLYPH = 14.dp
private val DASH = 6.dp
private val DASH_GAP = 5.dp
private val DASH_HEIGHT = 2.dp
private const val SHARE_FILE = "alpy-ski-brief.png"
private const val PNG_QUALITY = 100
