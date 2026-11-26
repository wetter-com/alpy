package com.wetter.ski.feature.alpy.data

import kotlinx.serialization.Serializable
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

/**
 * What the app knows of the Snow Rush game for the Profile (part-7 `profile`): the streak of days played, the skip,
 * the best run and the flakes collected. Days are epoch days of the local calendar.
 */
@Serializable
data class GameProgress(
    /** Days in a row; 0 before the first game and after a broken streak. */
    val streak: Int = 0,
    val lastPlayed: Long? = null,
    /** Skips ready (0 or 1): one is earned after [GameStreak.SKIP_EVERY] days in a row. */
    val skips: Int = 0,
    /** The missed day the skip covered; it keeps the streak alive and adds no day. */
    val coveredDay: Long? = null,
    /** The streak that broke and the missed day it ended on, until the next game. */
    val endedStreak: Int? = null,
    val endedOn: Long? = null,
    val record: Int = 0,
    val flakes: Int = 0,
)

/** Nussi's mood on the Profile: the state of the streak today (kit/game-profile.md, the state rule). */
enum class GameMood { FIRST_VISIT, PLAYED_TODAY, NOT_PLAYED_YET, SKIP_JUST_USED, STREAK_BROKEN }

/** One day of the Profile's week. */
enum class WeekDayState { PLAYED, COVERED, MISSED, TODAY_OPEN, TO_COME, NONE }

/** Time left to play today: whole hours rounded down, minutes in the last hour (final QA M8). */
data class TimeLeft(val hours: Int, val minutes: Int)

/**
 * The streak rules (placeholders until the game details, kit/game-profile.md "Rules"): a day counts when Snow Rush
 * was played at least once; a skip is earned after ten days in a row, one at a time, and is used by itself on the
 * first missed day; a second missed day breaks the streak. Pure, so the rules can change with their tests.
 */
object GameStreak {
    const val SKIP_EVERY = 10
    private const val MINUTES_PER_HOUR = 60

    /** [progress] as it stands on [today]: missed days use the skip or break the streak. */
    fun settle(progress: GameProgress, today: LocalDate): GameProgress {
        var p = progress
        val day = today.toEpochDay()
        while (true) {
            val alive = listOfNotNull(p.lastPlayed, p.coveredDay).maxOrNull() ?: return p
            if (p.streak == 0 || day - alive < 2) return p
            p = if (p.skips > 0) {
                p.copy(skips = p.skips - 1, coveredDay = alive + 1)
            } else {
                p.copy(streak = 0, coveredDay = null, endedStreak = p.streak, endedOn = alive + 1)
            }
        }
    }

    /** A run ended on [today]: the first run of a day counts for the streak; every run counts for record and flakes. */
    fun played(progress: GameProgress, today: LocalDate, score: Int, flakes: Int): GameProgress {
        val p = settle(progress, today)
        val day = today.toEpochDay()
        val counted = if (p.lastPlayed == day) {
            p
        } else {
            val streak = p.streak + 1
            p.copy(
                streak = streak,
                lastPlayed = day,
                skips = if (streak % SKIP_EVERY == 0) 1 else p.skips,
                endedStreak = null,
                endedOn = null,
            )
        }
        return counted.copy(
            record = maxOf(counted.record, score),
            flakes = counted.flakes + flakes.coerceAtLeast(0),
        )
    }

    fun mood(progress: GameProgress, today: LocalDate): GameMood {
        val p = settle(progress, today)
        val day = today.toEpochDay()
        return when {
            p.lastPlayed == day -> GameMood.PLAYED_TODAY
            p.lastPlayed == null -> GameMood.FIRST_VISIT
            p.streak == 0 -> GameMood.STREAK_BROKEN
            p.coveredDay == day - 1 -> GameMood.SKIP_JUST_USED
            else -> GameMood.NOT_PLAYED_YET
        }
    }

    /** Monday to Sunday of [today]'s week. */
    fun week(progress: GameProgress, today: LocalDate): List<WeekDayState> {
        val p = settle(progress, today)
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        return DayOfWeek.entries.indices.map { i ->
            dayState(p, monday.plusDays(i.toLong()).toEpochDay(), today.toEpochDay())
        }
    }

    /** Until midnight; null once today's game is played. */
    fun timeLeft(progress: GameProgress, now: LocalDateTime): TimeLeft? {
        if (progress.lastPlayed == now.toLocalDate().toEpochDay()) return null
        val minutes = ChronoUnit.MINUTES.between(now, now.toLocalDate().plusDays(1).atStartOfDay()).toInt()
        return TimeLeft(minutes / MINUTES_PER_HOUR, minutes % MINUTES_PER_HOUR)
    }

    private fun dayState(p: GameProgress, day: Long, today: Long): WeekDayState {
        val last = p.lastPlayed
        // the days of the running streak end at the last game; a covered day in between adds none
        val covered = if (p.coveredDay != null && last != null && p.coveredDay < last) 1 else 0
        val firstPlayed = last?.let { it - p.streak - covered + 1 }
        return when {
            day > today -> WeekDayState.TO_COME
            day == p.coveredDay -> WeekDayState.COVERED
            day == p.endedOn -> WeekDayState.MISSED
            last != null && firstPlayed != null && p.streak > 0 && day in firstPlayed..last -> WeekDayState.PLAYED
            day == today -> WeekDayState.TODAY_OPEN
            else -> WeekDayState.NONE
        }
    }
}
