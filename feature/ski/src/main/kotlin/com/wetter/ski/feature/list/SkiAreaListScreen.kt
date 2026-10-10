@file:Suppress("TooManyFunctions")

package com.wetter.ski.feature.list

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.wetter.ski.core.network.model.SkiAreaReviewType
import com.wetter.ski.core.ui.icons.SkiGlyph
import com.wetter.ski.core.ui.icons.SkiIcon
import com.wetter.ski.core.ui.theme.SkiTheme
import com.wetter.ski.core.ui.theme.SlopeColors
import com.wetter.ski.feature.R
import com.wetter.ski.feature.data.SkiAreaListParams
import com.wetter.ski.feature.data.SkiAssets
import org.koin.androidx.compose.koinViewModel

/** Ski-area list (`app/(dach)/skiAreas/(index)/page.tsx` + `components/SkiAreaList`). */
@Composable
fun SkiAreaListScreen(
    onOpenSkiArea: (id: String, isSponsored: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SkiAreaListViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val params by viewModel.params.collectAsStateWithLifecycle()
    val location by viewModel.location.collectAsStateWithLifecycle()
    val filterOptions by viewModel.filterOptions.collectAsStateWithLifecycle()
    var filterOpen by remember { mutableStateOf(false) }

    SkiAreaListContent(
        state = state,
        params = params,
        location = location,
        onOpenSkiArea = onOpenSkiArea,
        onCardVisible = viewModel::onCardVisible,
        onPage = viewModel::goToPage,
        onToggleOnlyOpen = viewModel::toggleOnlyOpen,
        onSortBySlopes = viewModel::sortBySlopes,
        onSortByDistance = viewModel::sortByDistance,
        onOpenFilter = {
            filterOpen = true
            viewModel.onFilterOverlay(true)
        },
        onClearFilters = viewModel::clearFilters,
        onRetry = viewModel::retry,
        modifier = modifier,
    )

    if (filterOpen) {
        SkiAreaFilterSheet(
            params = params,
            options = filterOptions,
            onApply = { reviews, months, country ->
                viewModel.applyFilters(reviews, months, country)
                filterOpen = false
                viewModel.onFilterOverlay(false)
            },
            onDismiss = {
                filterOpen = false
                viewModel.onFilterOverlay(false)
            },
        )
    }
}

@Suppress("LongMethod", "LongParameterList")
@Composable
fun SkiAreaListContent(
    state: SkiAreaListUiState,
    params: SkiAreaListParams,
    location: LocationUiState,
    onOpenSkiArea: (id: String, isSponsored: Boolean) -> Unit,
    onCardVisible: (SkiAreaCardUi) -> Unit,
    onPage: (Int) -> Unit,
    onToggleOnlyOpen: () -> Unit,
    onSortBySlopes: (SkiAreaListParams.SortDirection) -> Unit,
    onSortByDistance: (SkiAreaListParams.SortDirection) -> Unit,
    onOpenFilter: () -> Unit,
    onClearFilters: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SkiTheme.colors
    Column(modifier = modifier.fillMaxSize().background(colors.featureBlue).statusBarsPadding()) {
        SkiAreaHeading(title = stringResource(R.string.ski_page_skiArea_home_heading))
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item(key = "count") {
                val total = (state as? SkiAreaListUiState.Content)?.totalResults
                // `.h3`: padding 10px, height 40px, 18px
                Box(
                    modifier = Modifier.fillMaxWidth().height(40.dp).padding(10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (total != null) {
                        Text(
                            text = pluralStringResource(R.plurals.ski_component_skiAreaList_resultsCount, total, total),
                            fontSize = 18.sp,
                            color = colors.onSurfaceContainer,
                        )
                    }
                }
            }
            item(key = "toolbar") {
                FilterAndSortBar(
                    params = params,
                    location = location,
                    onToggleOnlyOpen = onToggleOnlyOpen,
                    onSortBySlopes = onSortBySlopes,
                    onSortByDistance = onSortByDistance,
                    onOpenFilter = onOpenFilter,
                )
            }
            when (state) {
                SkiAreaListUiState.Loading -> item(key = "loading") {
                    Box(
                        Modifier.fillMaxWidth().padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) { CircularProgressIndicator() }
                }
                is SkiAreaListUiState.Error -> item(key = "error") {
                    Column(Modifier.padding(horizontal = 10.dp, vertical = 30.dp)) {
                        Text(
                            stringResource(R.string.ski_component_skiAreaList_locationError),
                            color = colors.onSurfaceContainer
                        )
                        SnowPrimaryButton(text = "Retry", onClick = onRetry, modifier = Modifier.padding(top = 10.dp))
                    }
                }
                is SkiAreaListUiState.Content -> {
                    if (state.items.isEmpty()) {
                        item(key = "empty") {
                            // `.noResultsContainer`: padding 30px 10px
                            Column(Modifier.padding(horizontal = 10.dp, vertical = 30.dp)) {
                                Text(
                                    stringResource(R.string.ski_component_skiAreaList_noResults),
                                    color = colors.onSurfaceContainer,
                                    fontSize = 15.sp
                                )
                                SnowPrimaryButton(
                                    text = stringResource(R.string.ski_component_skiAreaList_clearFilters),
                                    onClick = onClearFilters,
                                    modifier = Modifier.padding(top = 10.dp),
                                )
                            }
                        }
                    } else {
                        items(state.items, key = { it.id }) { card ->
                            LaunchedEffect(card.id) { onCardVisible(card) }
                            SkiAreaCard(
                                card = card,
                                weather = state.weather[card.id],
                                onClick = { onOpenSkiArea(card.id, card.isSponsored) },
                                modifier = Modifier.padding(start = 10.dp, end = 10.dp, bottom = 10.dp),
                            )
                        }
                        item(key = "pagination") {
                            PaginationBar(
                                totalCount = state.totalResults,
                                pageSize = SkiAreaListParams.ITEMS_PER_PAGE,
                                currentPage = state.page,
                                onPage = onPage,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** `components/SkiAreaHeading`: feature-blue h1 with the 52px ski icon. */
@Composable
fun SkiAreaHeading(title: String, modifier: Modifier = Modifier) {
    val colors = SkiTheme.colors
    Row(
        modifier = modifier.fillMaxWidth().background(colors.featureBlue).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = "file:///android_asset/ski/skiAreas.svg",
            contentDescription = stringResource(R.string.ski_component_skiAreaHeading_imageAlt),
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(2.dp, colors.primaryContainer, RoundedCornerShape(12.dp)),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = title,
            fontSize = 24.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.Normal,
            color = colors.onSurfaceContainer
        )
    }
}

/** `filterAndSortBar.tsx`: "now open" toggle plus the sort and filter triggers. */
@Suppress("LongMethod", "LongParameterList")
@Composable
private fun FilterAndSortBar(
    params: SkiAreaListParams,
    location: LocationUiState,
    onToggleOnlyOpen: () -> Unit,
    onSortBySlopes: (SkiAreaListParams.SortDirection) -> Unit,
    onSortByDistance: (SkiAreaListParams.SortDirection) -> Unit,
    onOpenFilter: () -> Unit,
) {
    val colors = SkiTheme.colors
    var sortOpen by remember { mutableStateOf(false) }
    val filterCount = params.reviews.size + params.seasonMonths.size + (if (params.country != null) 1 else 0)

    // `.bar`: column, gap 10, margin 10px 10px 8px
    Column(
        modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FilterChip(
            text = stringResource(R.string.ski_component_skiAreaList_nowOpen),
            active = params.onlyOpen,
            onClick = onToggleOnlyOpen
        )
        Box {
            Row {
                OverlayTrigger(
                    glyph = if (params.sortDirection == SkiAreaListParams.SortDirection.DESCENDING) {
                        SkiGlyph.WCOM_SORT_DESC
                    } else {
                        SkiGlyph.WCOM_SORT_ASC
                    },
                    text = stringResource(
                        if (params.sortType == SkiAreaListParams.SortType.SLOPES) {
                            R.string.ski_component_skiAreaList_sortBy_slopes
                        } else {
                            R.string.ski_component_skiAreaList_sortBy_distance
                        },
                    ),
                    open = sortOpen,
                    onClick = { sortOpen = !sortOpen },
                )
                OverlayTrigger(
                    glyph = SkiGlyph.WCOM_FILTER,
                    text = if (filterCount == 0) {
                        stringResource(R.string.ski_component_skiAreaList_filter_zero)
                    } else {
                        pluralStringResource(R.plurals.ski_component_skiAreaList_filter, filterCount, filterCount)
                    },
                    open = false,
                    badge = filterCount > 0,
                    onClick = onOpenFilter,
                )
            }
            SortOverlay(
                expanded = sortOpen,
                params = params,
                location = location,
                onDismiss = { sortOpen = false },
                onSortBySlopes = {
                    sortOpen = false
                    onSortBySlopes(it)
                },
                onSortByDistance = onSortByDistance,
            )
        }
    }
    if (location is LocationUiState.Idle && params.sortType == SkiAreaListParams.SortType.DISTANCE) Unit
    Spacer(Modifier.height(0.dp))
    @Suppress("UNUSED_EXPRESSION")
    colors
}

/** `.overlayTrigger`: primary, 600, 15px, padding 5, gap 4. */
@Composable
private fun OverlayTrigger(glyph: SkiGlyph, text: String, open: Boolean, onClick: () -> Unit, badge: Boolean = false) {
    val colors = SkiTheme.colors
    Row(
        modifier = Modifier
            .then(
                if (open) {
                    Modifier.border(
                        1.dp,
                        colors.outlineVariant,
                        RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                    )
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
            .padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box {
            SkiIcon(glyph, size = 15.sp, tint = colors.primary)
            if (badge) {
                Box(
                    Modifier.align(
                        Alignment.TopEnd
                    ).size(8.dp).clip(RoundedCornerShape(4.dp)).background(colors.primary)
                )
            }
        }
        Text(text, color = colors.primary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
    }
}

/** `.item` / `.itemActive` chip: 48px high, radius 8, 1px outline, primary container when active. */
@Composable
fun FilterChip(
    text: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null
) {
    val colors = SkiTheme.colors
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) colors.primaryContainer else Color.Transparent)
            .border(1.dp, if (active) colors.primary else colors.outlineVariant, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.invoke()
        Text(text, color = colors.onSurfaceContainer, fontSize = 15.sp, maxLines = 1)
    }
}

/** `StyledLink type="snowPrimary" fullWidth`. */
@Composable
fun SnowPrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = SkiTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(colors.primary)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = colors.onPrimarySecondary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
    }
}

/** `components/SkiAreaList/item.tsx` + `item.module.scss`. */
@Suppress("LongMethod")
@Composable
fun SkiAreaCard(card: SkiAreaCardUi, weather: CardWeatherState?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = SkiTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 275.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .clickable(onClick = onClick),
    ) {
        Box(Modifier.fillMaxWidth()) {
            AsyncImage(
                model = card.imageUrl,
                contentDescription = stringResource(R.string.ski_component_skiAreaList_thumbnail, card.name),
                contentScale = if (card.isSponsored) ContentScale.FillWidth else ContentScale.Crop,
                modifier = if (card.isSponsored) Modifier.fillMaxWidth() else Modifier.fillMaxWidth().height(100.dp),
            )
            // `.infoBadges`: absolute top 10 right 10, column, align end, gap 8
            Column(
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 10.dp, end = 10.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                card.avalancheLevel?.let { AvalancheBadge(level = it) }
                card.distanceLabel?.let {
                    Badge(background = colors.surfaceVariant, foreground = colors.onSurfaceContainer, bold = true) {
                        SkiIcon(SkiGlyph.WCOM_PIN, size = 12.sp, tint = colors.onSurfaceContainer)
                        Spacer(Modifier.width(4.dp))
                        Text(it, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.onSurfaceContainer)
                    }
                }
            }
        }
        // `.information`: padding 10
        Column(Modifier.padding(10.dp)) {
            // `.container`: space-between, margin-bottom 10; `.left` flex 4, `.right` flex 1
            Row(Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                Column(Modifier.weight(1f)) {
                    Text(
                        card.name,
                        fontSize = 18.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurfaceContainer,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                    Text(
                        card.region ?: "",
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                    card.isOpen?.let { OpeningBadge(isOpen = it) }
                }
                Row(
                    Modifier.padding(start = 8.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.Top
                ) { CardWeather(weather) }
            }
            InfoRow(glyph = SkiGlyph.CALENDAR, label = stringResource(R.string.ski_component_skiAreaList_season)) {
                val unavailable = stringResource(R.string.ski_component_skiAreaList_unavailable)
                BoldValue("${card.seasonStart ?: unavailable} - ${card.seasonEnd ?: unavailable}")
            }
            InfoRow(
                glyph = SkiGlyph.MOUNTAIN_HEIGHT,
                label = stringResource(R.string.ski_component_skiAreaList_heightMountain)
            ) {
                BoldValue(card.elevationLabel)
            }
            card.slopes?.let { slopes ->
                InfoRow(glyph = SkiGlyph.SKIAREA, label = stringResource(R.string.ski_component_skiAreaList_slopes)) {
                    // `.slopes`: width 100%, justify right; bar 60% with margin-right 5
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (slopes.showBar) {
                            SlopeBar(slopes, Modifier.fillMaxWidth(SLOPE_BAR_WIDTH))
                            Spacer(Modifier.width(5.dp))
                        }
                        BoldValue(slopes.totalLabel)
                    }
                }
            }
        }
        // `.reviewContainer`: gap 8, padding 0 10px 10px; `.reviewItem` 40x40 radius 4
        if (card.reviews.isNotEmpty()) {
            Row(
                Modifier.padding(start = 10.dp, end = 10.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                card.reviews.forEach { review ->
                    Box(
                        modifier = Modifier.size(
                            40.dp
                        ).clip(RoundedCornerShape(4.dp)).background(colors.surfaceVariant),
                        contentAlignment = Alignment.Center,
                    ) {
                        SkiIcon(
                            review.glyph,
                            size = 24.sp,
                            tint = colors.onSurfaceVariant,
                            contentDescription = review.name
                        )
                    }
                }
            }
        }
    }
}

/** `app/common/skiAreaReviewIconMapping.ts` */
val SkiAreaReviewType.glyph: SkiGlyph
    get() = when (this) {
        SkiAreaReviewType.APRES -> SkiGlyph.APRES_SKI
        SkiAreaReviewType.BEGINNER -> SkiGlyph.NEWBIE
        SkiAreaReviewType.FAMILIES -> SkiGlyph.FAMILY2
        SkiAreaReviewType.FREERIDE -> SkiGlyph.FREERIDE
        SkiAreaReviewType.FREESTYLE -> SkiGlyph.FREESTYLE
        SkiAreaReviewType.ON_MOUNTAIN_DINING -> SkiGlyph.HOUSE
        SkiAreaReviewType.SNOW -> SkiGlyph.SNOW
    }

@Composable
private fun CardWeather(weather: CardWeatherState?) {
    val colors = SkiTheme.colors
    when (weather) {
        null, CardWeatherState.Unavailable -> Unit
        CardWeatherState.Loading -> CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            strokeWidth = 2.dp,
            color = colors.tertiary
        )
        is CardWeatherState.Loaded -> Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = weather.iconUrl,
                contentDescription = weather.description,
                modifier = Modifier.size(40.dp)
            )
            Text(
                weather.max,
                fontSize = 18.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurfaceContainer
            )
            Text(
                "/",
                fontSize = 18.sp,
                lineHeight = 22.sp,
                color = colors.onSurfaceContainer,
                modifier = Modifier.padding(horizontal = 3.dp)
            )
            Text(weather.min, fontSize = 18.sp, lineHeight = 22.sp, color = colors.onSurfaceContainer)
        }
    }
}

/** `.informationRow`: radius 4, surface-variant, padding 5, 15px, margin-bottom 5; icon margin-right 5. */
@Composable
private fun InfoRow(glyph: SkiGlyph, label: String, value: @Composable () -> Unit) {
    val colors = SkiTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 5.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(colors.surfaceVariant)
            .padding(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SkiIcon(glyph, size = 15.sp, tint = colors.onSurfaceVariant)
            Spacer(Modifier.width(5.dp))
            Text(label, fontSize = 15.sp, color = colors.onSurfaceVariant, maxLines = 1)
        }
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) { value() }
    }
}

@Composable
private fun BoldValue(text: String) {
    Text(
        text,
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        color = SkiTheme.colors.onSurfaceContainer,
        maxLines = 1
    )
}

/** `.slopeLengthIndicator`: 4px high, radius 2; blue = secondary, red = extreme container, black = #27313f. */
@Composable
private fun SlopeBar(slopes: SlopeShareUi, modifier: Modifier = Modifier) {
    val colors = SkiTheme.colors
    Row(modifier = modifier.height(4.dp).clip(RoundedCornerShape(2.dp))) {
        if (slopes.blue > 0f) Box(Modifier.fillMaxSize().weight(slopes.blue).background(colors.secondary))
        if (slopes.red > 0f) Box(Modifier.fillMaxSize().weight(slopes.red).background(colors.extremeContainer))
        if (slopes.black > 0f) Box(Modifier.fillMaxSize().weight(slopes.black).background(SlopeColors.black))
    }
}

/** `components/SkiAreaOpeningBadge`. */
@Composable
fun OpeningBadge(isOpen: Boolean, modifier: Modifier = Modifier) {
    val colors = SkiTheme.colors
    Badge(
        background = if (isOpen) colors.successContainer else colors.onSurfaceVariant,
        foreground = if (isOpen) colors.onSurfaceContainer else colors.onPrimarySecondary,
        modifier = modifier,
    ) {
        Text(
            stringResource(
                if (isOpen) {
                    R.string.ski_component_skiAreaOpeningBadge_open
                } else {
                    R.string.ski_component_skiAreaOpeningBadge_closed
                }
            ),
            fontSize = 12.sp,
            color = if (isOpen) colors.onSurfaceContainer else colors.onPrimarySecondary,
        )
    }
}

/** `components/SkiAreaAvalancheInformation`. */
@Composable
fun AvalancheBadge(level: Int, modifier: Modifier = Modifier) {
    val colors = SkiTheme.colors
    val (background, foreground) = when (level) {
        1 -> colors.favourableContainer to colors.onFavourableContainer
        2 -> colors.tolerableContainer to colors.onTolerableContainer
        AVALANCHE_CONSIDERABLE -> colors.difficultContainer to colors.onDifficultContainer
        AVALANCHE_HIGH -> colors.dangerContainer to colors.onDangerContainer
        else -> colors.extremeContainer to colors.onSurfaceContainer
    }
    val text = when (level) {
        1 -> R.string.ski_component_skiAreaAvalancheInformation_warningLevel1
        2 -> R.string.ski_component_skiAreaAvalancheInformation_warningLevel2
        AVALANCHE_CONSIDERABLE -> R.string.ski_component_skiAreaAvalancheInformation_warningLevel3
        AVALANCHE_HIGH -> R.string.ski_component_skiAreaAvalancheInformation_warningLevel4
        else -> R.string.ski_component_skiAreaAvalancheInformation_warningLevel5
    }
    Badge(background = background, foreground = foreground, modifier = modifier) {
        SkiIcon(SkiGlyph.WARNINGS, size = 12.sp, tint = foreground)
        Spacer(Modifier.width(5.dp))
        Text(stringResource(text), fontSize = 12.sp, color = foreground)
    }
}

/** Shared badge shell: radius 8, padding 4px 8px, 12px. */
@Composable
private fun Badge(
    background: Color,
    foreground: Color,
    modifier: Modifier = Modifier,
    bold: Boolean = false,
    content: @Composable () -> Unit
) {
    Row(
        modifier = modifier.clip(
            RoundedCornerShape(8.dp)
        ).background(background).padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.material3.ProvideTextStyle(
            TextStyle(
                color = foreground,
                fontSize = 12.sp,
                fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal
            )
        ) {
            content()
        }
    }
}

/** `components/Pagination`: 40px pills, active = primary, arrows = rotated `icon-dropdown`. */
@Composable
fun PaginationBar(totalCount: Int, pageSize: Int, currentPage: Int, onPage: (Int) -> Unit) {
    val colors = SkiTheme.colors
    val range = SkiPagination.range(
        totalCount = totalCount,
        pageSize = pageSize,
        siblingCount = 2,
        currentPage = currentPage
    )
    val lastPage = (range.lastOrNull() as? SkiPagination.Item.Page)?.number ?: currentPage
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).padding(start = 10.dp, end = 10.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
    ) {
        PaginationPill(enabled = currentPage > 1, onClick = { onPage(currentPage - 1) }) {
            SkiIcon(
                SkiGlyph.WCOM_DROPDOWN,
                size = 8.sp,
                tint = if (currentPage > 1) colors.primary else colors.onSurfaceVariant,
                modifier = Modifier.rotate(degrees = 90f)
            )
        }
        range.forEach { item ->
            when (item) {
                SkiPagination.Item.Dots -> PaginationPill(
                    enabled = false,
                    onClick = {}
                ) { Text("…", color = colors.primary) }
                is SkiPagination.Item.Page -> {
                    val active = item.number == currentPage
                    PaginationPill(enabled = !active, active = active, onClick = { onPage(item.number) }) {
                        Text(
                            item.number.toString(),
                            color = if (active) colors.surface else colors.primary,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
        PaginationPill(enabled = currentPage < lastPage, onClick = { onPage(currentPage + 1) }) {
            SkiIcon(
                SkiGlyph.WCOM_DROPDOWN,
                size = 8.sp,
                tint = if (currentPage < lastPage) colors.primary else colors.onSurfaceVariant,
                modifier = Modifier.rotate(degrees = 270f)
            )
        }
    }
}

@Composable
private fun PaginationPill(
    enabled: Boolean,
    onClick: () -> Unit,
    active: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = SkiTheme.colors
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (active) colors.primary else colors.surface)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

private const val SLOPE_BAR_WIDTH = 0.6f

/** European avalanche danger scale: 3 considerable, 4 high. */
private const val AVALANCHE_CONSIDERABLE = 3
private const val AVALANCHE_HIGH = 4

private val PreviewCards = listOf(
    SkiAreaCardUi(
        id = "4105",
        name = "Portes du Soleil",
        region = "Portes du Soleil - Chablais",
        imageUrl = SkiAssets.listThumbnail(skiAreaId = "4105"),
        isSponsored = false,
        isOpen = false,
        avalancheLevel = 3,
        distanceLabel = "125 km",
        seasonStart = "17.12.",
        seasonEnd = "22.04.",
        elevationLabel = "2466 m",
        slopes = SlopeShareUi(blue = 0.26f, red = 0.58f, black = 0.16f, totalLabel = "650 km", showBar = true),
        reviews = SkiAreaCardMapper.REVIEW_ORDER,
        latitude = 46.19,
        longitude = 6.82,
    ),
    SkiAreaCardUi(
        id = "4316",
        name = "Via Lattea",
        region = "Turin",
        imageUrl = SkiAssets.listThumbnail(skiAreaId = "4316"),
        isSponsored = false,
        isOpen = true,
        avalancheLevel = 2,
        distanceLabel = null,
        seasonStart = "07.12.",
        seasonEnd = "09.04.",
        elevationLabel = "2823 m",
        slopes = SlopeShareUi(blue = 0.24f, red = 0.55f, black = 0.21f, totalLabel = "400 km", showBar = true),
        reviews = listOf(SkiAreaReviewType.FAMILIES, SkiAreaReviewType.SNOW),
        latitude = 44.95,
        longitude = 6.92,
    ),
    SkiAreaCardUi(
        id = "4590",
        name = "Hochzillertal - Hochfügen",
        region = null,
        imageUrl = SkiAssets.listThumbnail(skiAreaId = "4590"),
        isSponsored = false,
        isOpen = null,
        avalancheLevel = null,
        distanceLabel = "8 km",
        seasonStart = null,
        seasonEnd = null,
        elevationLabel = "2500 m",
        slopes = null,
        reviews = emptyList(),
        latitude = null,
        longitude = null,
    ),
)

private val PreviewWeather: Map<String, CardWeatherState> = mapOf(
    "4105" to CardWeatherState.Loaded(iconUrl = null, description = "Leichter Schneefall", max = "-2°", min = "-9°"),
    "4316" to CardWeatherState.Loading,
    "4590" to CardWeatherState.Unavailable,
)

private val PreviewContentState = SkiAreaListUiState.Content(
    items = PreviewCards,
    page = 1,
    totalPages = 6,
    totalResults = 78,
    weather = PreviewWeather,
)

@Composable
private fun SkiAreaListContentForPreview(
    state: SkiAreaListUiState,
    params: SkiAreaListParams = SkiAreaListParams(),
) {
    SkiTheme {
        SkiAreaListContent(
            state = state,
            params = params,
            location = LocationUiState.Idle,
            onOpenSkiArea = { _, _ -> },
            onCardVisible = {},
            onPage = {},
            onToggleOnlyOpen = {},
            onSortBySlopes = {},
            onSortByDistance = {},
            onOpenFilter = {},
            onClearFilters = {},
            onRetry = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun SkiAreaListContentPreview() {
    SkiAreaListContentForPreview(state = PreviewContentState)
}

@PreviewLightDark
@Composable
private fun SkiAreaListContentLoadingPreview() {
    SkiAreaListContentForPreview(
        state = SkiAreaListUiState.Loading,
        params = SkiAreaListParams(
            sortType = SkiAreaListParams.SortType.DISTANCE,
            sortDirection = SkiAreaListParams.SortDirection.ASCENDING,
            reviews = listOf(SkiAreaReviewType.FAMILIES, SkiAreaReviewType.SNOW),
            onlyOpen = true,
        ),
    )
}

@PreviewLightDark
@Composable
private fun SkiAreaListContentEmptyPreview() {
    SkiAreaListContentForPreview(
        state = PreviewContentState.copy(items = emptyList(), totalPages = 0, totalResults = 0),
        params = SkiAreaListParams(onlyOpen = true, country = "AT"),
    )
}

@PreviewLightDark
@Composable
private fun SkiAreaListContentErrorPreview() {
    SkiAreaListContentForPreview(state = SkiAreaListUiState.Error(cause = IllegalStateException("Preview")))
}

@PreviewLightDark
@Composable
private fun SkiAreaCardPreview() {
    SkiTheme {
        Column(
            modifier = Modifier.background(SkiTheme.colors.featureBlue).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PreviewCards.forEach { card ->
                SkiAreaCard(card = card, weather = PreviewWeather[card.id], onClick = {})
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun SkiAreaBadgesPreview() {
    SkiTheme {
        Column(
            modifier = Modifier.background(SkiTheme.colors.surface).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OpeningBadge(isOpen = true)
                OpeningBadge(isOpen = false)
            }
            AvalancheBadge(level = 1)
            AvalancheBadge(level = 2)
            AvalancheBadge(level = 3)
            AvalancheBadge(level = 4)
            AvalancheBadge(level = 5)
        }
    }
}

@PreviewLightDark
@Composable
private fun SkiAreaListControlsPreview() {
    SkiTheme {
        val colors = SkiTheme.colors
        Column(
            modifier = Modifier.background(colors.featureBlue),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SkiAreaHeading(title = stringResource(R.string.ski_page_skiArea_home_heading))
            Row(modifier = Modifier.padding(horizontal = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    text = stringResource(R.string.ski_component_skiAreaList_nowOpen),
                    active = false,
                    onClick = {},
                )
                FilterChip(
                    text = stringResource(R.string.ski_component_skiAreaList_snow),
                    active = true,
                    onClick = {},
                ) {
                    SkiIcon(glyph = SkiAreaReviewType.SNOW.glyph, size = 16.sp, tint = colors.primary)
                }
            }
            SnowPrimaryButton(
                text = stringResource(R.string.ski_component_skiAreaList_showSkiAreas),
                onClick = {},
                modifier = Modifier.padding(horizontal = 10.dp),
            )
            PaginationBar(totalCount = 78, pageSize = SkiAreaListParams.ITEMS_PER_PAGE, currentPage = 1, onPage = {})
            PaginationBar(totalCount = 300, pageSize = SkiAreaListParams.ITEMS_PER_PAGE, currentPage = 10, onPage = {})
        }
    }
}
