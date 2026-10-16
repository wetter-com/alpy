@file:Suppress("MagicNumber") // sample data

package com.wetter.ski.feature.planner.conditions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.planner.data.MockSkiData
import com.wetter.ski.feature.planner.preview.PlannerPreview
import com.wetter.ski.feature.planner.preview.PreviewLightDarkGermanLocale
import java.time.LocalDate
import java.time.OffsetDateTime

/** A stormy powder day for previews: 24 cm in 48 h, strong gusts in the afternoon, avalanche danger 3. */
internal fun previewForecast(today: LocalDate = LocalDate.now()): MountainForecast {
    val snow = listOf(14, 10, 0, 0, 3, 0, 0)
    val sun = listOf(0.5, 2.0, 8.0, 7.5, 4.0, 6.0, 5.5)
    val days = snow.indices.map { i ->
        MountainDay(
            date = today.plusDays(i.toLong()),
            freshSnowCm = snow[i],
            sunHours = sun[i],
            cloudsEighths = if (sun[i] < 3) 8 else 2,
            gustsKmh = if (i == 0) 85 else 35,
            tempMin = -12,
            tempMax = -4 + i,
            snowLineM = 900,
            uvMax = if (sun[i] > 5) 6 else 2,
            windchillMin = -19,
            precProbability = if (snow[i] > 0) 90 else 10,
        )
    }
    val gusts = listOf(35, 40, 48, 55, 62, 70, 84, 78, 60)
    val hours = (8..16).map { hour ->
        MountainHour(today.atTime(hour, 0), temperature = -6 + hour / 4, gustsKmh = gusts[hour - 8], windKmh = 30)
    }
    return MountainForecast(days, hours)
}

internal val PreviewSafety = Safety(
    avalancheLevel = 3,
    warnings = listOf(
        WeatherWarning("1", "Amtliche WARNUNG vor STURMBÖEN", 2, OffsetDateTime.now().plusHours(10)),
    ),
)

internal val PreviewClimate = ResortClimate(
    station = "Mayrhofen",
    months = listOf(2.8, 3.9, 4.6, 5.4, 6.0, 6.2, 6.8, 6.4, 5.5, 4.4, 2.9, 2.4).mapIndexed { i, sun ->
        ClimateMonth(i + 1, sun, tempMax = listOf(0, 3, 8, 13, 18, 21, 23, 22, 18, 13, 6, 1)[i], tempMin = null)
    },
)

internal fun previewConditionsState(resortId: String): ConditionsUiState {
    val resort = MockSkiData.resorts.firstOrNull { it.id == resortId } ?: MockSkiData.resorts.first()
    return ConditionsUiState.Ready(
        resort,
        ResortConditions(
            forecast = previewForecast(),
            safety = PreviewSafety,
            forecastText = "Am Vormittag fällt im Zillertal kräftiger Schnee, am Nachmittag lockert es auf. " +
                "Auf den Bergen weht stürmischer Westwind mit Böen bis 85 km/h.",
            climate = PreviewClimate,
        ),
        LocalDate.now(),
    )
}

internal fun previewBestDay(): BestDayUiState {
    val resort = MockSkiData.resorts.first { it.id == "hintertux" }
    return BestDayUiState(resort, BestDay(resort.id, LocalDate.now().plusDays(2), 24, 8.0, 15))
}

@PreviewLightDarkGermanLocale
@Composable
private fun ResortConditionsSectionPreview() {
    PlannerPreview {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
            val state = previewConditionsState("hochzillertal")
            ResortConditionsSection(state, (state as ConditionsUiState.Ready).resort)
        }
    }
}

@PreviewLightDarkGermanLocale
@Composable
private fun BestDayAndQuietCardsPreview() {
    PlannerPreview {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            BestDayCard(previewBestDay(), onOpen = {})
            val calm = previewForecast().copy(days = previewForecast().days.map { it.copy(freshSnowCm = 0) })
            SnowForecastCard(calm, LocalDate.now())
            SafetyCard(Safety(avalancheLevel = 1))
        }
    }
}
