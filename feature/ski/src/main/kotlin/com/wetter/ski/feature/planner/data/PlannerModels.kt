package com.wetter.ski.feature.planner.data

import java.time.LocalDate

/** Models of the ski planner (alpy design). Shapes mirror what the planner API is expected to deliver. */

enum class ResortTag { FAMILY, SUNNY, SNOW_SURE, FREERIDE, GLACIER, NIGHT_SKIING }

enum class WeatherState { SUNNY, PARTLY_CLOUDY, CLOUDY, FOG, LIGHT_SNOW, HEAVY_SNOW, RAIN, SLEET, THUNDER, CLEAR_NIGHT }

/** How fresh and trustworthy a piece of data is (journey row "Data risk"). */
sealed interface Freshness {
    /** Live source, e.g. "Live · 4 min ago". */
    data class Live(val minutesAgo: Int) : Freshness

    /** Timestamped forecast or brief, e.g. "Updated 18:05". */
    data class Updated(val time: String) : Freshness

    /** Backup source with its age, e.g. "Lifts 3 h old · via TouriSpo". */
    data class Fallback(val what: String, val age: String, val source: String) : Freshness

    /** Not one of the live resorts: only basic static data. */
    data class NoLiveStatus(val source: String) : Freshness

    /** Forecast still uncertain, e.g. "Could change: summit wind may close the Gipfelbahn". */
    data class CouldChange(val reason: String) : Freshness

    /** Source down, last known data shown. */
    data class Degraded(val reason: String, val age: String) : Freshness
}

data class DifficultyMix(val easyPercent: Int, val intermediatePercent: Int, val difficultPercent: Int)

data class HourWeather(val hour: Int, val state: WeatherState, val temperature: Int)

enum class LiftKind { GONDOLA, CABLE_CAR, CHAIR, DRAG, CARPET }

enum class LiftState { OPEN, CLOSED, OPENS_LATER, COULD_CLOSE }

data class LiftStatus(
    val name: String,
    val kind: LiftKind,
    val state: LiftState,
    /** e.g. "Open since 08:30", "Could close after 14:00" */
    val note: String,
    val lastLiftHome: String? = null,
)

data class Resort(
    val id: String,
    val name: String,
    val countryCode: String,
    val countryName: String,
    val region: String,
    val driveMinutes: Int,
    val distanceKm: Int,
    val latitude: Double,
    val longitude: Double,
    /** Area of the bundled 3D map (`assets/map/data/<area>.geojson`), null when no 3D map exists. */
    val mapArea: String?,
    val mapZoom: Double = 13.0,
    val isLive: Boolean,
    val freshness: Freshness,
    val weather: WeatherState,
    val temperatureSummit: Int,
    val temperatureValley: Int,
    val newSnowCm: Int,
    val snowSummitCm: Int,
    val snowValleyCm: Int,
    val liftsOpen: Int,
    val liftsTotal: Int,
    val pistesOpenKm: Int,
    val pistesTotalKm: Int,
    val openFrom: String,
    val openTo: String,
    val topAltitude: Int,
    val baseAltitude: Int,
    val difficulty: DifficultyMix,
    val tags: Set<ResortTag>,
    /** e.g. "East side sunny from 08:40" */
    val sunNote: String,
    val hourlySummit: List<HourWeather>,
    val lifts: List<LiftStatus>,
    val similarResortIds: List<String> = emptyList(),
    val isFavourite: Boolean = false,
    /** The wetter.com ski area (matlocq id), for the avalanche level; null when the area is not known there. */
    val skiAreaId: String? = null,
    /** The winter season as month and day ("12-05" to "04-12"); null for areas open all year or without dates. */
    val seasonFrom: String? = null,
    val seasonTo: String? = null,
    /** The resort's official piste map (image), null when the resort gives none. */
    val pisteMapUrl: String? = null,
)

data class PlanStep(val time: String, val title: String, val detail: String? = null, val couldChange: Boolean = false)

enum class HighlightKind { SNOW, SUN, WIND, CLOUD, LIFT }

data class Highlight(val kind: HighlightKind, val text: String)

data class EveningBrief(
    val resortId: String,
    val updatedAt: String,
    val firstLift: String,
    val driveMinutes: Int,
    val leaveBy: String,
    /** Hours of the "best" window on the timeline, e.g. 9..12 */
    val bestFrom: Int,
    val bestTo: Int,
    val timelineFrom: Int = 8,
    val timelineTo: Int = 16,
    val steps: List<PlanStep>,
    val highlights: List<Highlight>,
    val risks: List<Freshness>,
    val sources: List<Freshness>,
)

enum class ChangeVerdict { BETTER, LATER, WORSE, WATCH }

enum class ChangeKind { SNOW, LIFT, WIND, TEMPERATURE }

data class OvernightChange(
    val kind: ChangeKind,
    val title: String,
    val from: String,
    val to: String,
    val verdict: ChangeVerdict,
    val note: String? = null,
)

data class MorningUpdate(
    val resortId: String,
    val updatedAt: String,
    val planStillHolds: Boolean,
    val summary: String,
    val changes: List<OvernightChange>,
    val leaveBy: String,
)

/** One day of the outlook; [high] and [low] are the summit temperatures in °C when known. */
data class DayForecast(
    val date: java.time.LocalDate,
    val label: String,
    val state: WeatherState,
    val newSnowCm: Int,
    val high: Int? = null,
    val low: Int? = null,
)

/** Sun or shade in a zone, with one entry per hour of [Insights.hours] in [sun] (true = sun). */
data class ZoneSun(val zone: String, val sun: List<Boolean>)

data class Insights(
    val resortId: String,
    val days: List<DayForecast>,
    val hours: List<Int>,
    val temperatureSummit: List<Int>,
    val temperatureValley: List<Int>,
    val windSummit: List<Int>,
    val windLimit: Int,
    val windNote: String,
    val sunAndShade: List<ZoneSun>,
    val freshness: Freshness,
)

/** Snow overview shown before a trip is set (general mode, journey O4). */
data class NearbySnow(val resortId: String, val newSnowCm: Int, val weather: WeatherState, val driveMinutes: Int)
