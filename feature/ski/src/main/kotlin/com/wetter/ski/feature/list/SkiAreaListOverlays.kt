package com.wetter.ski.feature.list

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.wetter.ski.core.network.model.SkiAreaCountryDto
import com.wetter.ski.core.network.model.SkiAreaReviewType
import com.wetter.ski.core.ui.icons.SkiGlyph
import com.wetter.ski.core.ui.icons.SkiIcon
import com.wetter.ski.core.ui.theme.SkiTheme
import com.wetter.ski.feature.R
import com.wetter.ski.feature.data.SkiAreaListParams
import com.wetter.ski.feature.data.SkiAreaListParams.SortDirection
import com.wetter.ski.feature.data.SkiAreaListParams.SortType
import com.wetter.ski.feature.ui.SkiLocalized
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

/** `sort.tsx` overlay: two groups of chips (slope length, near me). */
@Suppress("LongParameterList")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortOverlay(
    expanded: Boolean,
    params: SkiAreaListParams,
    location: LocationUiState,
    onDismiss: () -> Unit,
    onSortBySlopes: (SortDirection) -> Unit,
    onSortByDistance: (SortDirection) -> Unit,
) {
    if (!expanded) return
    val yOffset = with(LocalDensity.current) { 32.dp.roundToPx() }
    Popup(onDismissRequest = onDismiss, offset = IntOffset(0, yOffset)) {
        SkiLocalized {
            SortOverlayContent(
                params = params,
                location = location,
                onSortBySlopes = onSortBySlopes,
                onSortByDistance = onSortByDistance,
            )
        }
    }
}

@Suppress("LongMethod")
@Composable
private fun SortOverlayContent(
    params: SkiAreaListParams,
    location: LocationUiState,
    onSortBySlopes: (SortDirection) -> Unit,
    onSortByDistance: (SortDirection) -> Unit,
) {
    val colors = SkiTheme.colors
    Column(
        modifier = Modifier
            .padding(4.dp)
            .shadow(6.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, colors.outlineVariant, RoundedCornerShape(16.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column {
            Text(
                stringResource(R.string.ski_component_skiAreaList_slopeLength),
                color = colors.onSurfaceContainer,
                fontSize = 15.sp,
                modifier = Modifier.padding(bottom = 5.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SortChip(
                    text = stringResource(R.string.ski_component_skiAreaList_largestFirst),
                    glyph = SkiGlyph.WCOM_SORT_DESC,
                    active = params.sortType == SortType.SLOPES &&
                        params.sortDirection == SortDirection.DESCENDING,
                    onClick = { onSortBySlopes(SortDirection.DESCENDING) },
                )
                SortChip(
                    text = stringResource(R.string.ski_component_skiAreaList_smallestFirst),
                    glyph = SkiGlyph.WCOM_SORT_ASC,
                    active = params.sortType == SortType.SLOPES &&
                        params.sortDirection == SortDirection.ASCENDING,
                    onClick = { onSortBySlopes(SortDirection.ASCENDING) },
                )
            }
        }
        Column {
            Text(
                stringResource(R.string.ski_component_skiAreaList_nearby),
                color = colors.onSurfaceContainer,
                fontSize = 15.sp,
                modifier = Modifier.padding(bottom = 5.dp)
            )
            when (location) {
                LocationUiState.PermissionDenied -> Text(
                    stringResource(R.string.ski_component_skiAreaList_locationPermission),
                    color = colors.outline,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 8.dp).width(260.dp)
                )
                LocationUiState.Error -> Text(
                    stringResource(R.string.ski_component_skiAreaList_locationError),
                    color = colors.outline,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 8.dp).width(260.dp)
                )
                else -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SortChip(
                        text = stringResource(R.string.ski_component_skiAreaList_closestFirst),
                        glyph = SkiGlyph.WCOM_SORT_ASC,
                        active = params.sortType == SortType.DISTANCE &&
                            params.sortDirection == SortDirection.ASCENDING,
                        loading = (location as? LocationUiState.Loading)?.direction == SortDirection.ASCENDING,
                        onClick = { onSortByDistance(SortDirection.ASCENDING) },
                    )
                    SortChip(
                        text = stringResource(R.string.ski_component_skiAreaList_farthestFirst),
                        glyph = SkiGlyph.WCOM_SORT_DESC,
                        active = params.sortType == SortType.DISTANCE &&
                            params.sortDirection == SortDirection.DESCENDING,
                        loading = (location as? LocationUiState.Loading)?.direction == SortDirection.DESCENDING,
                        onClick = { onSortByDistance(SortDirection.DESCENDING) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SortChip(text: String, glyph: SkiGlyph, active: Boolean, onClick: () -> Unit, loading: Boolean = false) {
    val colors = SkiTheme.colors
    FilterChip(text = text, active = active, onClick = onClick) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = colors.tertiary)
        } else {
            SkiIcon(glyph, size = 14.sp, tint = colors.primary)
        }
    }
}

/** `filterLightbox.tsx`: review types, season months, country; apply / reset. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkiAreaFilterSheet(
    params: SkiAreaListParams,
    options: FilterOptions,
    onApply: (reviews: List<SkiAreaReviewType>, months: List<Int>, country: String?) -> Unit,
    onDismiss: () -> Unit,
) {
    val locale = LocalConfiguration.current.locales[0]
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = SkiTheme.colors.surface) {
        SkiLocalized {
            SkiAreaFilterContent(params = params, options = options, locale = locale, onApply = onApply)
        }
    }
}

@Suppress("LongMethod")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun SkiAreaFilterContent(
    params: SkiAreaListParams,
    options: FilterOptions,
    locale: Locale,
    onApply: (reviews: List<SkiAreaReviewType>, months: List<Int>, country: String?) -> Unit,
) {
    val colors = SkiTheme.colors
    var reviews by remember { mutableStateOf(params.reviews.toSet()) }
    var months by remember { mutableStateOf(params.seasonMonths.toSet()) }
    var country by remember { mutableStateOf(params.country) }
    Column(
        Modifier.padding(horizontal = 16.dp).padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            stringResource(R.string.ski_component_skiAreaList_search),
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurfaceContainer
        )

        Text(
            stringResource(R.string.ski_component_skiAreaList_searchBy),
            fontSize = 15.sp,
            color = colors.onSurfaceContainer
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SkiAreaReviewType.entries.forEach { type ->
                FilterChip(
                    text = stringResource(type.labelRes),
                    active = type in reviews,
                    onClick = { reviews = if (type in reviews) reviews - type else reviews + type },
                ) { SkiIcon(type.glyph, size = 16.sp, tint = colors.primary) }
            }
        }

        Text(
            stringResource(R.string.ski_component_skiAreaList_travelDate),
            fontSize = 15.sp,
            color = colors.onSurfaceContainer
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Month.entries.map { it.value }.forEach { month ->
                FilterChip(
                    text = Month.of(month).getDisplayName(TextStyle.SHORT, locale),
                    active = month in months,
                    onClick = { months = if (month in months) months - month else months + month },
                )
            }
        }

        Text(
            stringResource(R.string.ski_component_skiAreaList_country),
            fontSize = 15.sp,
            color = colors.onSurfaceContainer
        )
        var countryOpen by remember { mutableStateOf(false) }
        val allCountries = stringResource(R.string.ski_component_skiAreaList_allCountries)
        ExposedDropdownMenuBox(expanded = countryOpen, onExpandedChange = { countryOpen = it }) {
            OutlinedTextField(
                value = options.countries.firstOrNull { it.code == country }?.name ?: allCountries,
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = countryOpen) },
                modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            )
            ExposedDropdownMenu(expanded = countryOpen, onDismissRequest = { countryOpen = false }) {
                DropdownMenuItem(text = { Text(allCountries) }, onClick = {
                    country = null
                    countryOpen = false
                })
                options.countries.forEach { c ->
                    DropdownMenuItem(text = { Text(c.name) }, onClick = {
                        country = c.code
                        countryOpen = false
                    })
                }
            }
        }

        SnowPrimaryButton(
            text = stringResource(R.string.ski_component_skiAreaList_showSkiAreas),
            onClick = { onApply(reviews.sortedBy { it.ordinal }, months.sorted(), country) },
        )
        TextButton(onClick = {
            reviews = emptySet()
            months = emptySet()
            country = null
        }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text(stringResource(R.string.ski_component_skiAreaList_reset), color = colors.primary)
        }
        Spacer(Modifier.height(8.dp))
    }
}

private val SkiAreaReviewType.labelRes: Int
    get() = when (this) {
        SkiAreaReviewType.APRES -> R.string.ski_component_skiAreaList_apres
        SkiAreaReviewType.BEGINNER -> R.string.ski_component_skiAreaList_beginner
        SkiAreaReviewType.FAMILIES -> R.string.ski_component_skiAreaList_families
        SkiAreaReviewType.FREERIDE -> R.string.ski_component_skiAreaList_freeride
        SkiAreaReviewType.FREESTYLE -> R.string.ski_component_skiAreaList_freestyle
        SkiAreaReviewType.ON_MOUNTAIN_DINING -> R.string.ski_component_skiAreaList_onMountainDining
        SkiAreaReviewType.SNOW -> R.string.ski_component_skiAreaList_snow
    }

@PreviewLightDark
@Composable
private fun SortOverlayContentPreview() {
    SkiTheme {
        Column(
            modifier = Modifier.background(SkiTheme.colors.featureBlue).padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SortOverlayContent(
                params = SkiAreaListParams(),
                location = LocationUiState.Idle,
                onSortBySlopes = {},
                onSortByDistance = {},
            )
            SortOverlayContent(
                params = SkiAreaListParams(sortType = SortType.DISTANCE, sortDirection = SortDirection.ASCENDING),
                location = LocationUiState.Loading(direction = SortDirection.DESCENDING),
                onSortBySlopes = {},
                onSortByDistance = {},
            )
            SortOverlayContent(
                params = SkiAreaListParams(),
                location = LocationUiState.PermissionDenied,
                onSortBySlopes = {},
                onSortByDistance = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun SkiAreaFilterContentPreview() {
    SkiTheme {
        Column(modifier = Modifier.background(SkiTheme.colors.surface).padding(top = 16.dp)) {
            SkiAreaFilterContent(
                params = SkiAreaListParams(
                    reviews = listOf(SkiAreaReviewType.FAMILIES, SkiAreaReviewType.SNOW),
                    seasonMonths = listOf(Month.DECEMBER.value, Month.JANUARY.value),
                    country = "AT",
                ),
                options = FilterOptions(
                    countries = listOf(
                        SkiAreaCountryDto(code = "DE", name = "Deutschland"),
                        SkiAreaCountryDto(code = "AT", name = "Österreich"),
                        SkiAreaCountryDto(code = "CH", name = "Schweiz"),
                    ),
                ),
                locale = Locale.GERMANY,
                onApply = { _, _, _ -> },
            )
        }
    }
}
