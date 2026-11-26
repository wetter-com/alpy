package com.wetter.ski.feature.alpy

import com.wetter.ski.feature.alpy.data.GameMood
import com.wetter.ski.feature.alpy.data.GameProgress
import com.wetter.ski.feature.alpy.data.GameStreak
import com.wetter.ski.feature.alpy.data.TimeLeft
import com.wetter.ski.feature.alpy.data.WeekDayState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

/** The Snow Rush streak of the Profile: days in a row, the skip, a broken streak, the week. */
class GameStreakTest {
    /** A Monday. */
    private val monday = LocalDate.of(2026, 12, 7)

    private fun playedDays(days: Int, from: LocalDate = monday): GameProgress =
        (0 until days).fold(GameProgress()) { progress, i ->
            GameStreak.played(progress, from.plusDays(i.toLong()), score = 100, flakes = 1)
        }

    @Test
    fun `the first run of a day counts for the streak, every run for record and flakes`() {
        val first = GameStreak.played(GameProgress(), monday, score = 100, flakes = 5)
        val second = GameStreak.played(first, monday, score = 80, flakes = 3)

        assertEquals(1, second.streak)
        assertEquals(100, second.record)
        assertEquals(8, second.flakes)
        assertEquals(GameMood.PLAYED_TODAY, GameStreak.mood(second, monday))
        assertEquals(GameMood.FIRST_VISIT, GameStreak.mood(GameProgress(), monday))
    }

    @Test
    fun `playing day after day grows the streak, and it waits for today's game`() {
        val twoDays = playedDays(2)

        assertEquals(2, twoDays.streak)
        assertEquals(GameMood.NOT_PLAYED_YET, GameStreak.mood(twoDays, monday.plusDays(2)))
    }

    @Test
    fun `a missed day without a skip breaks the streak until the next game`() {
        val thursday = monday.plusDays(3)
        val broken = GameStreak.settle(playedDays(2), thursday)

        assertEquals(0, broken.streak)
        assertEquals(2, broken.endedStreak)
        assertEquals(monday.plusDays(2).toEpochDay(), broken.endedOn)
        assertEquals(GameMood.STREAK_BROKEN, GameStreak.mood(broken, thursday))

        val again = GameStreak.played(broken, thursday, score = 10, flakes = 0)

        assertEquals(1, again.streak)
        assertNull(again.endedStreak)
    }

    @Test
    fun `ten days in a row earn a skip, and it covers the first missed day by itself`() {
        val tenDays = playedDays(GameStreak.SKIP_EVERY)
        val dayAfterMissed = monday.plusDays(11)

        assertEquals(1, tenDays.skips)

        val covered = GameStreak.settle(tenDays, dayAfterMissed)

        assertEquals(10, covered.streak)
        assertEquals(0, covered.skips)
        assertEquals(monday.plusDays(10).toEpochDay(), covered.coveredDay)
        assertEquals(GameMood.SKIP_JUST_USED, GameStreak.mood(covered, dayAfterMissed))
        assertEquals(11, GameStreak.played(covered, dayAfterMissed, score = 1, flakes = 0).streak)
    }

    @Test
    fun `the week shows what was played, today and what is to come`() {
        val wednesday = monday.plusDays(2)

        val week = GameStreak.week(playedDays(2), wednesday)

        assertEquals(
            listOf(WeekDayState.PLAYED, WeekDayState.PLAYED, WeekDayState.TODAY_OPEN) +
                List(4) { WeekDayState.TO_COME },
            week,
        )
    }

    @Test
    fun `the time left today counts down to midnight, until today's game is played`() {
        val evening = monday.atTime(19, 2)

        assertEquals(TimeLeft(hours = 4, minutes = 58), GameStreak.timeLeft(GameProgress(), evening))
        assertNull(GameStreak.timeLeft(playedDays(1), evening))
    }
}
