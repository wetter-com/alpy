package com.wetter.ski.feature.planner.data

/**
 * "Best match" ranking for the group (journey O1): suits everyone's skill range, then difficulty mix,
 * altitude (snow reliability) and sunny slopes. Returns a score and the reasons shown to the user.
 */
object BestMatch {

    data class Match(val resort: Resort, val score: Int, val reasons: List<MatchReason>)

    fun rank(resorts: List<Resort>, group: Group?): List<Match> =
        resorts.map {
            score(
                it,
                group
            )
        }.sortedWith(compareByDescending<Match> { it.score }.thenBy { it.resort.driveMinutes })

    fun score(resort: Resort, group: Group?): Match {
        var score = 0
        val reasons = mutableListOf<MatchReason>()
        val mix = resort.difficulty
        val skills = group?.skills.orEmpty()

        if (SkillLevel.BEGINNER in skills) {
            score += mix.easyPercent / Weights.EASY_DIVISOR
            if (mix.easyPercent >= Weights.EASY_REASON_PERCENT) {
                reasons += MatchReason.EasySlopes(mix.easyPercent)
            }
        }
        if (SkillLevel.INTERMEDIATE in skills) score += mix.intermediatePercent / Weights.INTERMEDIATE_DIVISOR
        if (SkillLevel.ADVANCED in skills || SkillLevel.EXPERT in skills) {
            score += mix.difficultPercent / Weights.DIFFICULT_DIVISOR
            if (mix.difficultPercent >= Weights.DIFFICULT_REASON_PERCENT) {
                reasons += MatchReason.BlackRuns(mix.difficultPercent)
            }
        }
        val mixedGroup = skills.size >= 2 &&
            mix.easyPercent >= Weights.MIXED_EASY_PERCENT &&
            mix.difficultPercent >= Weights.MIXED_DIFFICULT_PERCENT
        if (mixedGroup) {
            score += Weights.MIXED_GROUP_BONUS
            reasons += MatchReason.WholeGroup
        }
        if (resort.topAltitude >= Weights.SNOW_SURE_ALTITUDE) {
            score += Weights.SNOW_SURE_BONUS
            reasons += MatchReason.SnowSure(resort.topAltitude)
        }
        if (ResortTag.SUNNY in resort.tags) {
            score += Weights.SUNNY_BONUS
            reasons += MatchReason.Sunny(resort.sunNote)
        }
        score += resort.newSnowCm
        score += if (resort.isLive) Weights.LIVE_BONUS else -Weights.NOT_LIVE_PENALTY
        score -= resort.driveMinutes / Weights.DRIVE_MINUTES_PER_POINT
        return Match(resort, score, reasons.take(Weights.MAX_REASONS))
    }
}

/** Why a resort suits the group; the screens turn these into text in the user's language. */
sealed interface MatchReason {
    data class EasySlopes(val percent: Int) : MatchReason
    data class BlackRuns(val percent: Int) : MatchReason
    data object WholeGroup : MatchReason
    data class SnowSure(val topAltitude: Int) : MatchReason

    /** The resort's own sun note (from the resort data). */
    data class Sunny(val note: String) : MatchReason
}

/** Scoring of the best match: points per criterion and the thresholds for a reason to be shown. */
private object Weights {
    const val EASY_DIVISOR = 2
    const val EASY_REASON_PERCENT = 35
    const val INTERMEDIATE_DIVISOR = 3
    const val DIFFICULT_DIVISOR = 2
    const val DIFFICULT_REASON_PERCENT = 20
    const val MIXED_EASY_PERCENT = 25
    const val MIXED_DIFFICULT_PERCENT = 15
    const val MIXED_GROUP_BONUS = 15
    const val SNOW_SURE_ALTITUDE = 2400
    const val SNOW_SURE_BONUS = 10
    const val SUNNY_BONUS = 8
    const val LIVE_BONUS = 10
    const val NOT_LIVE_PENALTY = 20
    const val DRIVE_MINUTES_PER_POINT = 10
    const val MAX_REASONS = 3
}
