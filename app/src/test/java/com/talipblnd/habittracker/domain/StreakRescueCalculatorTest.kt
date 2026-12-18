package com.talipblnd.habittracker.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import kotlin.random.Random

class StreakRescueCalculatorTest {

    private val today = LocalDate.of(2026, 3, 13)

    private val daily = Habit(
        id = 1,
        title = "Walk",
        colorArgb = 0L,
        iconKey = "check",
        frequencyType = FrequencyType.DAILY,
        weekdaysMask = WeekdayMask.allDays,
        reminderTime = null,
        createdAtEpochMs = 1L
    )

    @Test
    fun offer_null_whenNoGapOrTodayDone() {
        assertNull(StreakRescueCalculator.offer(daily, emptySet(), today))
        assertNull(
            StreakRescueCalculator.offer(
                daily,
                setOf(today, today.minusDays(1)),
                today
            )
        )
    }

    @Test
    fun offer_oneDayGap() {
        val dates = setOf(today.minusDays(2), today.minusDays(3))
        val offer = StreakRescueCalculator.offer(daily, dates, today)!!
        assertEquals(1, offer.cost)
        assertEquals(listOf(today.minusDays(1)), offer.missingDates)
    }

    @Test
    fun offer_twoAndThreeDayGaps() {
        val two = StreakRescueCalculator.offer(
            daily,
            setOf(today.minusDays(3)),
            today
        )!!
        assertEquals(2, two.cost)
        assertEquals(listOf(today.minusDays(1), today.minusDays(2)), two.missingDates)

        val three = StreakRescueCalculator.offer(
            daily,
            setOf(today.minusDays(4)),
            today
        )!!
        assertEquals(3, three.cost)
        assertEquals(
            listOf(today.minusDays(1), today.minusDays(2), today.minusDays(3)),
            three.missingDates
        )
    }

    @Test
    fun offer_null_whenGapOverThree() {
        assertNull(
            StreakRescueCalculator.offer(
                daily,
                setOf(today.minusDays(5)),
                today
            )
        )
    }

    @Test
    fun offer_null_whileStreakStillAliveInGrace() {
        val dates = setOf(today.minusDays(1), today.minusDays(2))
        assertNull(StreakRescueCalculator.offer(daily, dates, today))
    }

    @Test
    fun offer_null_whenNoHistoryBehindGap() {
        assertNull(StreakRescueCalculator.offer(daily, emptySet(), today))
        // only "today" missing with no prior completion
        assertNull(StreakRescueCalculator.offer(daily, emptySet(), today))
    }

    @Test
    fun costForGap_mapsOneToThree() {
        assertEquals(1, StreakRescueCalculator.costForGap(1))
        assertEquals(3, StreakRescueCalculator.costForGap(3))
        assertNull(StreakRescueCalculator.costForGap(0))
        assertNull(StreakRescueCalculator.costForGap(4))
    }

    @Test
    fun difficulty_resetsEachMonth_andBumpsWithinMonth() {
        val march = YearMonth.of(2026, 3)
        val april = YearMonth.of(2026, 4)
        assertEquals(GameTier.EASY, GameDifficulty.resolve(null, GameTier.HARD, march))
        assertEquals(GameTier.EASY, GameDifficulty.resolve(march, GameTier.HARD, april))
        assertEquals(GameTier.HARD, GameDifficulty.resolve(march, GameTier.HARD, march))
        assertEquals(GameTier.MEDIUM, GameDifficulty.bump(GameTier.EASY))
        assertEquals(GameTier.HARD, GameDifficulty.bump(GameTier.MEDIUM))
        assertEquals(GameTier.HARD, GameDifficulty.bump(GameTier.HARD))
    }

    @Test
    fun miniGames_validateExactSequences() {
        val random = Random(42)
        val rhythm = MiniGameFactory.create(MiniGameType.RHYTHM, GameTier.EASY, random) as MiniGameChallenge.Rhythm
        assertTrue(MiniGameRules.matchesRhythm(rhythm, rhythm.pattern))
        assertFalse(MiniGameRules.matchesRhythm(rhythm, rhythm.pattern.reversed()))

        val memory = MiniGameFactory.create(MiniGameType.MEMORY, GameTier.MEDIUM, Random(7)) as MiniGameChallenge.Memory
        assertTrue(MiniGameRules.matchesMemory(memory, memory.sequence))
        assertEquals(3, memory.gridSize)

        val swipe = MiniGameFactory.create(MiniGameType.SWIPE, GameTier.HARD, Random(9)) as MiniGameChallenge.Swipe
        assertTrue(MiniGameRules.matchesSwipe(swipe, swipe.directions))
        assertEquals(5, swipe.directions.size)
    }

    @Test
    fun restoreDates_reconnectCurrentStreak() {
        val prior = setOf(today.minusDays(2), today.minusDays(3), today.minusDays(4))
        val offer = StreakRescueCalculator.offer(daily, prior, today)!!
        val restored = prior + offer.missingDates
        assertEquals(4, StreakCalculator.currentStreak(daily, restored, today))
    }
}
