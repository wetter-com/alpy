@file:Suppress("MagicNumber")

package com.wetter.ski.feature.planner.data

import com.wetter.ski.feature.planner.data.LiftKind.CABLE_CAR
import com.wetter.ski.feature.planner.data.LiftKind.CHAIR
import com.wetter.ski.feature.planner.data.LiftKind.GONDOLA
import com.wetter.ski.feature.planner.data.LiftState.CLOSED
import com.wetter.ski.feature.planner.data.LiftState.COULD_CLOSE
import com.wetter.ski.feature.planner.data.LiftState.OPEN
import com.wetter.ski.feature.planner.data.LiftState.OPENS_LATER
import com.wetter.ski.feature.planner.data.WeatherState.CLOUDY
import com.wetter.ski.feature.planner.data.WeatherState.FOG
import com.wetter.ski.feature.planner.data.WeatherState.HEAVY_SNOW
import com.wetter.ski.feature.planner.data.WeatherState.LIGHT_SNOW
import com.wetter.ski.feature.planner.data.WeatherState.PARTLY_CLOUDY
import com.wetter.ski.feature.planner.data.WeatherState.SUNNY

/**
 * Hard-coded planner data until the API exists. Numbers follow the UX moodboard (Hochzillertal,
 * Zillertal Arena, Serfaus-Fiss-Ladis, Hintertux, Spieljoch); lift names are the real ones from the
 * bundled OpenStreetMap data, so brief, lift list and 3D map match.
 */
object MockSkiData {
    const val LIVE_RESORT_COUNT = 61

    /** Summit highs of the outlook relative to today's summit temperature, and the day's range (mock values). */
    private val DAY_HIGH_OFFSETS = listOf(-2, 0, -3, 1, 2, 0, -4)
    private const val DAY_RANGE = 6

    val resorts: List<Resort> = listOf(
        Resort(
            id = "hochzillertal",
            seasonFrom = "12-05", seasonTo = "04-12",
            name = "Hochzillertal",
            countryCode = "AT",
            countryName = "Austria",
            region = "Zillertal",
            driveMinutes = 42,
            distanceKm = 81,
            latitude = 47.2694,
            longitude = 11.8157,
            mapArea = "zillertal",
            mapZoom = 12.4,
            isLive = true,
            freshness = Freshness.Live(4),
            weather = SUNNY, temperatureSummit = -3, temperatureValley = 2,
            newSnowCm = 11,
            snowSummitCm = 145,
            snowValleyCm = 60,
            liftsOpen = 38,
            liftsTotal = 41,
            pistesOpenKm = 81,
            pistesTotalKm = 91,
            openFrom = "08:30", openTo = "16:30", topAltitude = 2500, baseAltitude = 560,
            difficulty = DifficultyMix(
                35,
                45,
                20
            ),
            tags = setOf(ResortTag.FAMILY, ResortTag.SUNNY, ResortTag.SNOW_SURE),
            sunNote = "East side sunny from 08:40",
            hourlySummit = hours(SUNNY to -9, SUNNY to -7, PARTLY_CLOUDY to -5, CLOUDY to -6, LIGHT_SNOW to -8),
            lifts = listOf(
                LiftStatus("Hochzillertal I", GONDOLA, OPEN, "Open since 08:30", lastLiftHome = "16:15"),
                LiftStatus("Hochzillertal II", GONDOLA, OPEN, "Open since 08:30"),
                LiftStatus("8er Kristall-Express", CHAIR, COULD_CLOSE, "Could close after 14:00 · wind"),
                LiftStatus("8er Jet", CHAIR, OPEN, "Open since 08:45"),
                LiftStatus("Pfaffenbühel II", CHAIR, OPEN, "Open since 09:00"),
                LiftStatus("Hochzillertal III", GONDOLA, OPENS_LATER, "Opens 09:30"),
                LiftStatus("2er Pfaffenbühel", CHAIR, CLOSED, "Closed today · maintenance"),
            ),
            similarResortIds = listOf("arena", "mayrhofen"), isFavourite = true,
        ),
        Resort(
            id = "arena",
            seasonFrom = "12-05", seasonTo = "04-12",
            name = "Zillertal Arena", countryCode = "AT", countryName = "Austria", region = "Zillertal",
            driveMinutes = 55,
            distanceKm = 150,
            latitude = 47.2369,
            longitude = 11.9742,
            mapArea = "zillertal",
            mapZoom = 12.0,
            isLive = true,
            freshness = Freshness.Live(7),
            weather = PARTLY_CLOUDY, temperatureSummit = -4, temperatureValley = 1,
            newSnowCm = 9,
            snowSummitCm = 130,
            snowValleyCm = 55,
            liftsOpen = 44,
            liftsTotal = 52,
            pistesOpenKm = 150,
            pistesTotalKm = 150,
            openFrom = "08:30", openTo = "16:00", topAltitude = 2500, baseAltitude = 580,
            difficulty = DifficultyMix(30, 55, 15), tags = setOf(ResortTag.FAMILY, ResortTag.SNOW_SURE),
            sunNote = "South slopes sunny from 09:30",
            hourlySummit = hours(
                PARTLY_CLOUDY to -8,
                PARTLY_CLOUDY to -6,
                CLOUDY to -4,
                CLOUDY to -5,
                LIGHT_SNOW to -7
            ),
            lifts = listOf(
                LiftStatus("Rosenalmbahn 1", GONDOLA, OPEN, "Open since 08:30"),
                LiftStatus("Karspitz X-Press", CHAIR, OPEN, "Open since 08:45"),
                LiftStatus("Isskogelbahn", GONDOLA, OPEN, "Open since 08:30"),
                LiftStatus("Dorfbahn Gerlos I", GONDOLA, OPEN, "Open since 08:30"),
            ),
            similarResortIds = listOf("hochzillertal", "spieljoch"),
        ),
        Resort(
            id = "serfaus",
            seasonFrom = "12-10", seasonTo = "04-18",
            name = "Serfaus-Fiss-Ladis",
            countryCode = "AT",
            countryName = "Austria",
            region = "Tiroler Oberland",
            driveMinutes = 95, distanceKm = 214, latitude = 47.0400, longitude = 10.6070, mapArea = null,
            isLive = true,
            freshness = Freshness.Live(12),
            weather = SUNNY, temperatureSummit = -6, temperatureValley = -1,
            newSnowCm = 7,
            snowSummitCm = 160,
            snowValleyCm = 70,
            liftsOpen = 62,
            liftsTotal = 68,
            pistesOpenKm = 214,
            pistesTotalKm = 214,
            openFrom = "08:30", openTo = "16:30", topAltitude = 2820, baseAltitude = 1200,
            difficulty = DifficultyMix(
                40,
                45,
                15
            ),
            tags = setOf(ResortTag.FAMILY, ResortTag.SUNNY, ResortTag.SNOW_SURE),
            sunNote = "Sunny plateau all day",
            hourlySummit = hours(SUNNY to -11, SUNNY to -9, SUNNY to -7, PARTLY_CLOUDY to -6, PARTLY_CLOUDY to -8),
            lifts = listOf(
                LiftStatus("Komperdellbahn", GONDOLA, OPEN, "Open since 08:30"),
                LiftStatus("Schönjochbahn", GONDOLA, OPEN, "Open since 08:30"),
                LiftStatus("Lazidbahn", CHAIR, OPEN, "Open since 08:45"),
            ),
            similarResortIds = listOf("arena"), isFavourite = true,
        ),
        Resort(
            id = "hintertux", name = "Hintertux", countryCode = "AT", countryName = "Austria", region = "Zillertal",
            driveMinutes = 70,
            distanceKm = 60,
            latitude = 47.0848,
            longitude = 11.6716,
            mapArea = "zillertal",
            mapZoom = 12.9,
            isLive = true,
            freshness = Freshness.Fallback(
                "Lifts",
                "3 h old",
                "TouriSpo"
            ),
            weather = LIGHT_SNOW, temperatureSummit = -9,
            temperatureValley = -2,
            newSnowCm = 14,
            snowSummitCm = 210,
            snowValleyCm = 85,
            liftsOpen = 18,
            liftsTotal = 21,
            pistesOpenKm = 60,
            pistesTotalKm = 60,
            openFrom = "08:15",
            openTo = "16:30",
            topAltitude = 3250,
            baseAltitude = 1500,
            difficulty = DifficultyMix(
                20,
                50,
                30
            ),
            tags = setOf(ResortTag.GLACIER, ResortTag.SNOW_SURE, ResortTag.FREERIDE),
            sunNote = "Glacier in sun after 11:00",
            hourlySummit = hours(LIGHT_SNOW to -13, LIGHT_SNOW to -11, CLOUDY to -9, PARTLY_CLOUDY to -9, SUNNY to -10),
            lifts = listOf(
                LiftStatus("Gletscherbus 1", GONDOLA, OPEN, "Open since 08:15 · 3 h old"),
                LiftStatus("Gletscherbus 2", GONDOLA, OPEN, "Open since 08:15 · 3 h old"),
                LiftStatus("Gletscherbus 3", GONDOLA, OPEN, "Open since 08:30 · 3 h old"),
                LiftStatus("Gefrorene Wand", CHAIR, OPENS_LATER, "Opens 10:00 · 3 h old"),
            ),
            similarResortIds = listOf("mayrhofen"),
        ),
        Resort(
            id = "spieljoch",
            seasonFrom = "12-12", seasonTo = "04-06",
            name = "Spieljoch", countryCode = "AT", countryName = "Austria", region = "Zillertal",
            driveMinutes = 38,
            distanceKm = 22,
            latitude = 47.3355,
            longitude = 11.8192,
            mapArea = "zillertal",
            mapZoom = 13.1,
            isLive = true,
            freshness = Freshness.Live(9),
            weather = CLOUDY, temperatureSummit = -2, temperatureValley = 3,
            newSnowCm = 7,
            snowSummitCm = 85,
            snowValleyCm = 30,
            liftsOpen = 6,
            liftsTotal = 9,
            pistesOpenKm = 22,
            pistesTotalKm = 22,
            openFrom = "08:30", openTo = "16:00", topAltitude = 2050, baseAltitude = 560,
            difficulty = DifficultyMix(45, 45, 10), tags = setOf(ResortTag.FAMILY),
            sunNote = "West slopes sunny in the afternoon",
            hourlySummit = hours(CLOUDY to -4, CLOUDY to -3, FOG to -2, CLOUDY to -2, CLOUDY to -3),
            lifts = listOf(
                LiftStatus("Spieljochbahn I", GONDOLA, OPEN, "Open since 08:30"),
                LiftStatus("Spieljochbahn II", GONDOLA, OPEN, "Open since 08:45"),
                LiftStatus("Panoramabahn Geols", CHAIR, CLOSED, "Closed · too little snow"),
            ),
            similarResortIds = listOf("hochzillertal"),
        ),
        Resort(
            id = "mayrhofen",
            seasonFrom = "12-04", seasonTo = "04-12",
            name = "Mayrhofen", countryCode = "AT", countryName = "Austria", region = "Zillertal",
            driveMinutes = 50,
            distanceKm = 142,
            latitude = 47.1638,
            longitude = 11.8146,
            mapArea = "zillertal",
            mapZoom = 12.2,
            isLive = true,
            freshness = Freshness.Live(5),
            weather = PARTLY_CLOUDY, temperatureSummit = -5, temperatureValley = 1,
            newSnowCm = 10,
            snowSummitCm = 120,
            snowValleyCm = 40,
            liftsOpen = 54,
            liftsTotal = 57,
            pistesOpenKm = 142,
            pistesTotalKm = 142,
            openFrom = "08:15", openTo = "16:30", topAltitude = 2500, baseAltitude = 630,
            difficulty = DifficultyMix(25, 50, 25), tags = setOf(ResortTag.FREERIDE, ResortTag.SNOW_SURE),
            sunNote = "Penken sunny until 13:00",
            hourlySummit = hours(SUNNY to -9, PARTLY_CLOUDY to -7, PARTLY_CLOUDY to -5, CLOUDY to -5, CLOUDY to -6),
            lifts = listOf(
                LiftStatus("Penkenbahn", GONDOLA, OPEN, "Open since 08:15"),
                LiftStatus("Ahornbahn", CABLE_CAR, OPEN, "Open since 08:30"),
                LiftStatus("150er Tux", GONDOLA, OPEN, "Open since 08:30"),
                LiftStatus("8er Horbergjoch", CHAIR, OPEN, "Open since 08:45"),
            ),
            similarResortIds = listOf("hochzillertal", "hintertux"),
        ),
        Resort(
            id = "zermatt", name = "Zermatt", countryCode = "CH", countryName = "Switzerland", region = "Valais",
            driveMinutes = 280,
            distanceKm = 360,
            latitude = 46.01,
            longitude = 7.80,
            mapArea = "zermatt",
            mapZoom = 12.0,
            isLive = true,
            freshness = Freshness.Live(6),
            weather = SUNNY, temperatureSummit = -14, temperatureValley = -3,
            newSnowCm = 5,
            snowSummitCm = 240,
            snowValleyCm = 70,
            liftsOpen = 46,
            liftsTotal = 52,
            pistesOpenKm = 360,
            pistesTotalKm = 360,
            openFrom = "08:30", openTo = "16:30", topAltitude = 3883, baseAltitude = 1620,
            difficulty = DifficultyMix(
                20,
                55,
                25
            ),
            tags = setOf(ResortTag.GLACIER, ResortTag.SNOW_SURE, ResortTag.SUNNY),
            sunNote = "Gornergrat side sunny all day",
            hourlySummit = hours(SUNNY to -18, SUNNY to -16, SUNNY to -14, SUNNY to -14, PARTLY_CLOUDY to -16),
            lifts = listOf(
                LiftStatus("Matterhorn Glacier Ride", CABLE_CAR, OPEN, "Open since 08:30"),
                LiftStatus("Sunnegga", GONDOLA, OPEN, "Open since 08:30"),
            ),
        ),
        Resort(
            id = "portes-du-soleil",
            seasonFrom = "12-17", seasonTo = "04-22",
            name = "Portes du Soleil",
            // the wetter.com ski area (fixture ski_area_4105)
            skiAreaId = "4105",
            countryCode = "FR",
            countryName = "France · Switzerland",
            region = "Chablais",
            driveMinutes = 360,
            distanceKm = 600,
            latitude = 46.205,
            longitude = 6.772,
            mapArea = "portes-du-soleil",
            mapZoom = 11.8,
            isLive = false,
            freshness = Freshness.NoLiveStatus("TouriSpo"),
            weather = HEAVY_SNOW, temperatureSummit = -6,
            temperatureValley = 0,
            newSnowCm = 18,
            snowSummitCm = 150,
            snowValleyCm = 40,
            liftsOpen = 0,
            liftsTotal = 190,
            pistesOpenKm = 0,
            pistesTotalKm = 600,
            openFrom = "08:45",
            openTo = "16:45",
            topAltitude = 2466,
            baseAltitude = 900,
            difficulty = DifficultyMix(40, 40, 20), tags = setOf(ResortTag.FAMILY),
            sunNote = "Avoriaz side sunny in the morning",
            hourlySummit = hours(HEAVY_SNOW to -8, HEAVY_SNOW to -7, LIGHT_SNOW to -6, CLOUDY to -6, CLOUDY to -7),
            lifts = emptyList(),
        ),
    )

    private fun hours(vararg v: Pair<WeatherState, Int>) = v.mapIndexed { i, (s, t) -> HourWeather(8 + i * 2, s, t) }

    /** The forecast range narrows as the trip gets closer. */
    fun snowBeforeTrip(daysOut: Long) = if (daysOut <= 2) "8 – 14 cm" else "10 – 25 cm"

    fun eveningBrief(resort: Resort): EveningBrief {
        val start = resort.lifts.firstOrNull()?.name ?: "the valley station"
        val risky = resort.lifts.firstOrNull { it.state == LiftState.COULD_CLOSE }
        val leaveBy = minus(resort.openFrom, resort.driveMinutes + 8)
        return EveningBrief(
            resortId = resort.id,
            updatedAt = "18:05",
            firstLift = resort.openFrom,
            driveMinutes = resort.driveMinutes,
            leaveBy = leaveBy,
            bestFrom = 9, bestTo = 12,
            steps = listOfNotNull(
                PlanStep(
                    resort.openFrom,
                    "Start at the $start",
                    "Groomed runs and ${resort.newSnowCm} cm fresh snow before the crowds"
                ),
                PlanStep("11:00", "Move to the west side", "It gets the sun from late morning"),
                PlanStep("13:00", "Lunch; clouds arrive", "Light snow later, visibility drops on top"),
                risky?.let {
                    PlanStep(
                        "14:00",
                        "Last runs before the ${it.name} may close",
                        "Summit wind is close to the limit",
                        couldChange = true
                    )
                },
            ),
            highlights = listOf(
                Highlight(HighlightKind.SNOW, "${resort.newSnowCm} cm fresh snow overnight"),
                Highlight(HighlightKind.SUN, resort.sunNote),
            ),
            risks = listOfNotNull(
                risky?.let { Freshness.CouldChange("summit wind may close the ${it.name} after 14:00") }
            ),
            sources = listOf(
                if (resort.isLive) Freshness.Live(4) else Freshness.NoLiveStatus("TouriSpo"),
                Freshness.Fallback("Snow report", "2 h old", "TouriSpo"),
                Freshness.Updated("18:40"),
            ),
        )
    }

    fun morningUpdate(resort: Resort): MorningUpdate {
        val first = resort.lifts.firstOrNull()?.name ?: "First lift"
        val risky = resort.lifts.firstOrNull { it.state == LiftState.COULD_CLOSE }?.name ?: "Summit lift"
        return MorningUpdate(
            resortId = resort.id,
            updatedAt = "06:30",
            planStillHolds = true,
            summary = "Three small changes, one to watch",
            changes = listOf(
                OvernightChange(
                    ChangeKind.SNOW,
                    "Fresh snow",
                    "${resort.newSnowCm} cm",
                    "${resort.newSnowCm + 4} cm",
                    ChangeVerdict.BETTER
                ),
                OvernightChange(
                    ChangeKind.LIFT,
                    "$first opens",
                    resort.openFrom,
                    plus(resort.openFrom, 15),
                    ChangeVerdict.LATER
                ),
                OvernightChange(ChangeKind.WIND, "Summit wind", "62 km/h", "38 km/h", ChangeVerdict.BETTER),
                OvernightChange(
                    ChangeKind.LIFT,
                    "$risky after 14:00",
                    "",
                    "",
                    ChangeVerdict.WATCH,
                    "Could still close"
                ),
            ),
            leaveBy = minus(plus(resort.openFrom, 15), resort.driveMinutes + 8),
        )
    }

    fun insights(resort: Resort): Insights = Insights(
        resortId = resort.id,
        // yesterday, today and the next five days (index 1 = today)
        days = listOf(
            SUNNY to 0,
            PARTLY_CLOUDY to 2,
            LIGHT_SNOW to resort.newSnowCm,
            SUNNY to 4,
            SUNNY to 0,
            CLOUDY to 0,
            HEAVY_SNOW to 6
        )
            .mapIndexed { i, (state, cm) ->
                val date = java.time.LocalDate.now().plusDays(i - 1L)
                val high = resort.temperatureSummit + DAY_HIGH_OFFSETS[i]
                DayForecast(
                    date,
                    date.format(java.time.format.DateTimeFormatter.ofPattern("EEE", java.util.Locale.ENGLISH)),
                    state,
                    cm,
                    high = high,
                    low = high - DAY_RANGE,
                )
            },
        hours = (8..16).toList(),
        temperatureSummit = listOf(-9, -8, -7, -6, -5, -5, -6, -7, -8).map { it + resort.temperatureSummit + 3 },
        temperatureValley = listOf(-3, -2, 0, 1, 2, 3, 2, 1, 0).map { it + resort.temperatureValley - 2 },
        windSummit = listOf(30, 32, 38, 45, 52, 58, 66, 70, 62),
        windLimit = 60,
        windNote = resort.lifts.firstOrNull { it.state == LiftState.COULD_CLOSE }
            ?.let { "${it.name} may close after 14:00" }
            ?: "Wind stays below the lift limit",
        sunAndShade = listOf(
            ZoneSun("East side", listOf(true, true, true, true, true, true, false, false, false)),
            ZoneSun("West side", listOf(false, false, false, true, true, true, true, true, true)),
            ZoneSun("Summit", listOf(true, true, true, true, false, false, false, false, false)),
        ),
        freshness = Freshness.Live(4),
    )

    private fun plus(time: String, minutes: Int): String {
        val (h, m) = time.split(":").map(String::toInt)
        val total = (h * 60 + m + minutes).mod(24 * 60)
        return "%02d:%02d".format(total / 60, total % 60)
    }

    private fun minus(time: String, minutes: Int) = plus(time, -minutes)
}
