package com.wetter.ski.feature.planner.data

/**
 * "Best match" ranking for the group (journey O1): suits everyone's skill range, then difficulty mix,
 * altitude (snow reliability) and sunny slopes. Returns a score and the reasons shown to the user.
 */
object BestMatch {

    data class Match(val resort: Resort, val score: Int, val reasons: List<String>)

    fun rank(resorts: List<Resort>, group: Group?): List<Match> =
        resorts.map { score(it, group) }.sortedWith(compareByDescending<Match> { it.score }.thenBy { it.resort.driveMinutes })

    fun score(resort: Resort, group: Group?): Match {
        var score = 0
        val reasons = mutableListOf<String>()
        val mix = resort.difficulty
        val skills = group?.skills.orEmpty()

        if (SkillLevel.BEGINNER in skills) {
            score += mix.easyPercent / 2
            if (mix.easyPercent >= 35) reasons += "${mix.easyPercent} % easy slopes for beginners"
        }
        if (SkillLevel.INTERMEDIATE in skills) score += mix.intermediatePercent / 3
        if (SkillLevel.ADVANCED in skills || SkillLevel.EXPERT in skills) {
            score += mix.difficultPercent / 2
            if (mix.difficultPercent >= 20) reasons += "${mix.difficultPercent} % black runs for the strong skiers"
        }
        if (skills.size >= 2 && mix.easyPercent >= 25 && mix.difficultPercent >= 15) {
            score += 15
            reasons += "Suits the whole group's skill range"
        }
        if (resort.topAltitude >= 2400) { score += 10; reasons += "Snow-sure up to ${resort.topAltitude} m" }
        if (ResortTag.SUNNY in resort.tags) { score += 8; reasons += resort.sunNote }
        score += resort.newSnowCm
        if (resort.isLive) score += 10 else score -= 20
        score -= resort.driveMinutes / 10
        return Match(resort, score, reasons.take(3))
    }
}
