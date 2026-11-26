package com.wetter.ski.feature.alpy.data

import kotlinx.serialization.Serializable

/** Where the user stays (the Home place button, the Ski areas tab's "Nearest to …"), kept with the settings. */
@Serializable
data class StayPlace(val name: String, val region: String = "", val latitude: Double, val longitude: Double)

fun Place.toStay(): StayPlace = StayPlace(name, region, latitude, longitude)

/**
 * Last evening's brief as Home Today compares it with the morning ("Changed since last night's brief"): the day the
 * scores are for (epoch day), the day score per area and the top pick.
 */
@Serializable
data class BriefSnapshot(val day: Long, val scores: Map<String, Double> = emptyMap(), val topPickId: String? = null)

/** The five pushes of Settings (part-7 `settings`); all on until the user turns one off. */
enum class AlpyNotification { EVENING_BRIEF, MORNING_UPDATE, LIFT_CLOSURES, LAST_LIFT, STREAK_REMINDER }
