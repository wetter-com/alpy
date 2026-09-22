package com.wetter.ski.feature.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.wetter.ski.core.ui.theme.SkiTheme
import com.wetter.ski.feature.R
import org.koin.androidx.compose.koinViewModel

@Composable
fun SkiAreaListScreen(
    onOpenSkiArea: (id: String, isSponsored: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SkiAreaListViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SkiAreaListContent(
        state = state,
        onOpenSkiArea = onOpenSkiArea,
        onCardVisible = viewModel::onCardVisible,
        onPreviousPage = viewModel::previousPage,
        onNextPage = viewModel::nextPage,
        onRetry = viewModel::retry,
        modifier = modifier,
    )
}

@Composable
fun SkiAreaListContent(
    state: SkiAreaListUiState,
    onOpenSkiArea: (id: String, isSponsored: Boolean) -> Unit,
    onCardVisible: (SkiAreaCardUi) -> Unit,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize().background(SkiTheme.colors.surface).statusBarsPadding()) {
        when (state) {
            SkiAreaListUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            is SkiAreaListUiState.Error -> ErrorState(onRetry, Modifier.align(Alignment.Center))
            is SkiAreaListUiState.Content -> LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item(key = "heading") {
                    Column {
                        Text(
                            text = stringResource(R.string.ski_page_skiArea_home_heading),
                            style = MaterialTheme.typography.headlineSmall,
                            color = SkiTheme.colors.onSurfaceContainer,
                        )
                        Text(
                            text = pluralStringResource(
                                R.plurals.ski_component_skiAreaList_resultsCount,
                                state.totalResults,
                                state.totalResults,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = SkiTheme.colors.onSurfaceVariant,
                        )
                    }
                }
                items(state.items, key = { it.id }) { card ->
                    LaunchedEffect(card.id) { onCardVisible(card) }
                    SkiAreaCard(
                        card = card,
                        weather = state.weather[card.id],
                        onClick = { onOpenSkiArea(card.id, card.isSponsored) },
                    )
                }
                if (state.totalPages > 1) {
                    item(key = "pagination") {
                        PaginationRow(state.page, state.totalPages, onPreviousPage, onNextPage)
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorState(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(stringResource(R.string.ski_component_skiAreaList_unavailable), color = SkiTheme.colors.onSurfaceContainer)
        Spacer(Modifier.height(12.dp))
        Button(onClick = onRetry) { Text("Retry") }
    }
}

@Composable
private fun PaginationRow(page: Int, totalPages: Int, onPrevious: () -> Unit, onNext: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedButton(onClick = onPrevious, enabled = page > 1) { Text("‹") }
        Text("$page / $totalPages", color = SkiTheme.colors.onSurfaceContainer)
        OutlinedButton(onClick = onNext, enabled = page < totalPages) { Text("›") }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkiAreaCard(
    card: SkiAreaCardUi,
    weather: CardWeatherState?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SkiTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surfaceVariant)
            .clickable(onClick = onClick),
    ) {
        Box {
            AsyncImage(
                model = card.imageUrl,
                contentDescription = stringResource(R.string.ski_component_skiAreaList_thumbnail, card.name),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(100.dp),
            )
            Row(modifier = Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                card.avalancheLevel?.let { AvalancheBadge(level = it) }
                card.distanceLabel?.let { Badge(text = "⌖ $it", background = colors.surface, foreground = colors.onSurfaceContainer) }
            }
        }
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(card.name, style = MaterialTheme.typography.titleLarge, color = colors.onSurfaceContainer)
                    card.region?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant) }
                    card.isOpen?.let { OpeningBadge(isOpen = it, modifier = Modifier.padding(top = 4.dp)) }
                }
                CardWeather(weather)
            }
            InfoRow(
                label = stringResource(R.string.ski_component_skiAreaList_season),
                value = "${card.seasonStart ?: stringResource(R.string.ski_component_skiAreaList_unavailable)} - " +
                    (card.seasonEnd ?: stringResource(R.string.ski_component_skiAreaList_unavailable)),
            )
            InfoRow(label = stringResource(R.string.ski_component_skiAreaList_heightMountain), value = card.elevationLabel)
            card.slopes?.let { slopes ->
                InfoRow(label = stringResource(R.string.ski_component_skiAreaList_slopes), value = slopes.totalLabel) {
                    if (slopes.showBar) SlopeBar(slopes, Modifier.fillMaxWidth(0.6f))
                }
            }
            if (card.reviews.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    card.reviews.forEach { review ->
                        Badge(text = review.name.lowercase().replace('_', ' '), background = colors.surface, foreground = colors.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun CardWeather(weather: CardWeatherState?) {
    when (weather) {
        null, CardWeatherState.Unavailable -> Unit
        CardWeatherState.Loading -> CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        is CardWeatherState.Loaded -> Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = weather.iconUrl,
                contentDescription = weather.description,
                modifier = Modifier.size(36.dp),
            )
            Text(weather.max, style = MaterialTheme.typography.titleLarge, color = SkiTheme.colors.onSurfaceContainer)
            Text(" / ${weather.min}", style = MaterialTheme.typography.titleLarge, color = SkiTheme.colors.onSurfaceVariant)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String, extra: (@Composable () -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(SkiTheme.colors.surface)
            .padding(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = SkiTheme.colors.onSurfaceVariant, modifier = Modifier.weight(1f))
        extra?.let { Box(Modifier.weight(1f)) { it() }; Spacer(Modifier.width(8.dp)) }
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = SkiTheme.colors.onSurfaceContainer)
    }
}

@Composable
private fun SlopeBar(slopes: SlopeShareUi, modifier: Modifier = Modifier) {
    Row(modifier = modifier.height(4.dp).clip(RoundedCornerShape(2.dp))) {
        if (slopes.blue > 0f) Box(Modifier.fillMaxSize().weight(slopes.blue).background(SkiTheme.colors.slopeBlue))
        if (slopes.red > 0f) Box(Modifier.fillMaxSize().weight(slopes.red).background(SkiTheme.colors.slopeRed))
        if (slopes.black > 0f) Box(Modifier.fillMaxSize().weight(slopes.black).background(SkiTheme.colors.slopeBlack))
    }
}

@Composable
private fun OpeningBadge(isOpen: Boolean, modifier: Modifier = Modifier) {
    val colors = SkiTheme.colors
    Badge(
        text = stringResource(if (isOpen) R.string.ski_component_skiAreaOpeningBadge_open else R.string.ski_component_skiAreaOpeningBadge_closed),
        background = if (isOpen) colors.successContainer else colors.errorContainer,
        foreground = if (isOpen) colors.success else colors.error,
        modifier = modifier,
    )
}

@Composable
private fun AvalancheBadge(level: Int) {
    val colors = SkiTheme.colors
    val (background, foreground) = when (level) {
        2 -> colors.tolerableContainer to colors.onTolerableContainer
        3 -> colors.difficultContainer to colors.onDifficultContainer
        4 -> colors.dangerContainer to colors.onDangerContainer
        else -> colors.extremeContainer to Color.White
    }
    val text = when (level) {
        2 -> R.string.ski_component_skiAreaAvalancheInformation_warningLevel2
        3 -> R.string.ski_component_skiAreaAvalancheInformation_warningLevel3
        4 -> R.string.ski_component_skiAreaAvalancheInformation_warningLevel4
        else -> R.string.ski_component_skiAreaAvalancheInformation_warningLevel5
    }
    Badge(text = "⚠ ${stringResource(text)}", background = background, foreground = foreground)
}

@Composable
private fun Badge(text: String, background: Color, foreground: Color, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = foreground,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(background)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    )
}
