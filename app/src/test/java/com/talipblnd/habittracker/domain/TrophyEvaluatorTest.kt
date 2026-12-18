package com.talipblnd.habittracker.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class TrophyEvaluatorTest {

    private val today = LocalDate.of(2026, 3, 13)

    private fun habit(
        id: Long,
        archived: Boolean = false,
        frequencyType: FrequencyType = FrequencyType.DAILY,
        weekdaysMask: Int = WeekdayMask.allDays
    ) = Habit(
        id = id,
        title = "Habit $id",
        colorArgb = 0xFF000000,
        iconKey = "check",
        frequencyType = frequencyType,
        weekdaysMask = weekdaysMask,
        reminderTime = null,
        archived = archived,
        createdAtEpochMs = id
    )

    private fun snapshot(
        habits: List<Habit>,
        dates: Map<Long, Set<LocalDate>> = emptyMap(),
        already: Set<String> = emptySet(),
        day: LocalDate = today
    ) = TrophySnapshot(habits, dates, day, already)

    private fun globals(newly: List<TrophyUnlock>): Set<GlobalTrophy> =
        newly.filterIsInstance<TrophyUnlock.Global>().map { it.id }.toSet()

    @Test
    fun firstCheckIn_requiresAnyLog() {
        val empty = TrophyEvaluator.newlyUnlocked(snapshot(listOf(habit(1))))
        assertFalse(globals(empty).contains(GlobalTrophy.FIRST_CHECK_IN))

        val logged = TrophyEvaluator.newlyUnlocked(
            snapshot(listOf(habit(1)), mapOf(1L to setOf(today.minusDays(3))))
        )
        assertTrue(globals(logged).contains(GlobalTrophy.FIRST_CHECK_IN))
    }

    @Test
    fun fiveAndTenHabits_countArchived() {
        val four = (1L..4L).map { habit(it, archived = it == 4L) }
        assertFalse(globals(TrophyEvaluator.newlyUnlocked(snapshot(four))).contains(GlobalTrophy.FIVE_HABITS))

        val five = four + habit(5, archived = true)
        val fiveUnlocked = globals(TrophyEvaluator.newlyUnlocked(snapshot(five)))
        assertTrue(fiveUnlocked.contains(GlobalTrophy.FIVE_HABITS))
        assertFalse(fiveUnlocked.contains(GlobalTrophy.TEN_HABITS))

        val ten = (1L..10L).map { habit(it, archived = it > 7L) }
        assertTrue(
            globals(TrophyEvaluator.newlyUnlocked(snapshot(ten))).contains(GlobalTrophy.TEN_HABITS)
        )
    }

    @Test
    fun perfectDay_whenEveryActiveScheduledHabitIsDone() {
        val habits = listOf(habit(1), habit(2))
        val both = mapOf(1L to setOf(today), 2L to setOf(today))
        assertTrue(
            globals(TrophyEvaluator.newlyUnlocked(snapshot(habits, both)))
                .contains(GlobalTrophy.PERFECT_DAY)
        )
    }

    @Test
    fun perfectDay_absentWhenOneActiveHabitMissing_orNoneScheduled() {
        val missing = TrophyEvaluator.newlyUnlocked(
            snapshot(listOf(habit(1), habit(2)), mapOf(1L to setOf(today)))
        )
        assertFalse(globals(missing).contains(GlobalTrophy.PERFECT_DAY))

        val sundayOnly = habit(
            id = 1,
            frequencyType = FrequencyType.WEEKLY_CUSTOM,
            weekdaysMask = WeekdayMask.fromDay(DayOfWeek.SUNDAY)
        )
        val noneScheduled = TrophyEvaluator.newlyUnlocked(snapshot(listOf(sundayOnly), day = today))
        assertFalse(globals(noneScheduled).contains(GlobalTrophy.PERFECT_DAY))
    }

    @Test
    fun perfectDay_ignoresArchivedHabits() {
        val habits = listOf(habit(1), habit(2, archived = true))
        val newly = TrophyEvaluator.newlyUnlocked(snapshot(habits, mapOf(1L to setOf(today))))
        assertTrue(globals(newly).contains(GlobalTrophy.PERFECT_DAY))
    }

    @Test
    fun doublePerfect_requiresTwoDistinctPerfectDays() {
        val habits = listOf(habit(1), habit(2))
        val oneDay = mapOf(1L to setOf(today), 2L to setOf(today))
        assertFalse(
            globals(TrophyEvaluator.newlyUnlocked(snapshot(habits, oneDay)))
                .contains(GlobalTrophy.DOUBLE_PERFECT)
        )

        val yesterday = today.minusDays(1)
        val twoDays = mapOf(
            1L to setOf(yesterday, today),
            2L to setOf(yesterday, today)
        )
        assertTrue(
            globals(TrophyEvaluator.newlyUnlocked(snapshot(habits, twoDays)))
                .contains(GlobalTrophy.DOUBLE_PERFECT)
        )
    }

    @Test
    fun threeInOneDay_requiresThreeHabitsSameDay() {
        val habits = listOf(habit(1), habit(2), habit(3))
        val two = mapOf(1L to setOf(today), 2L to setOf(today))
        assertFalse(
            globals(TrophyEvaluator.newlyUnlocked(snapshot(habits, two)))
                .contains(GlobalTrophy.THREE_IN_ONE_DAY)
        )

        val three = two + (3L to setOf(today))
        assertTrue(
            globals(TrophyEvaluator.newlyUnlocked(snapshot(habits, three)))
                .contains(GlobalTrophy.THREE_IN_ONE_DAY)
        )
    }

    @Test
    fun activeDays_unlockAt7And30() {
        val sevenDays = mapOf(1L to (0 until 7).map { today.minusDays(it.toLong()) }.toSet())
        val atSeven = globals(TrophyEvaluator.newlyUnlocked(snapshot(listOf(habit(1)), sevenDays)))
        assertTrue(atSeven.contains(GlobalTrophy.ACTIVE_DAYS_7))
        assertFalse(atSeven.contains(GlobalTrophy.ACTIVE_DAYS_30))

        val thirtyDays = mapOf(1L to (0 until 30).map { today.minusDays(it.toLong()) }.toSet())
        assertTrue(
            globals(TrophyEvaluator.newlyUnlocked(snapshot(listOf(habit(1)), thirtyDays)))
                .contains(GlobalTrophy.ACTIVE_DAYS_30)
        )
    }

    @Test
    fun weeklyChampion_needsSevenConsecutiveCalendarDays() {
        val gap = mapOf(
            1L to setOf(
                today.minusDays(6),
                today.minusDays(5),
                today.minusDays(4),
                today.minusDays(3),
                today.minusDays(2),
                today // gap: missing minusDays(1)
            )
        )
        assertFalse(
            globals(TrophyEvaluator.newlyUnlocked(snapshot(listOf(habit(1)), gap)))
                .contains(GlobalTrophy.WEEKLY_CHAMPION)
        )

        val consecutive = mapOf(
            1L to (0 until 7).map { today.minusDays(it.toLong()) }.toSet()
        )
        assertTrue(
            globals(TrophyEvaluator.newlyUnlocked(snapshot(listOf(habit(1)), consecutive)))
                .contains(GlobalTrophy.WEEKLY_CHAMPION)
        )
    }

    @Test
    fun alreadyUnlocked_isNotReturnedAsNew() {
        val dates = mapOf(1L to setOf(today))
        val stored = setOf(
            TrophyUnlock.Global(GlobalTrophy.FIRST_CHECK_IN).key,
            TrophyUnlock.Global(GlobalTrophy.PERFECT_DAY).key
        )
        val newly = TrophyEvaluator.newlyUnlocked(
            snapshot(listOf(habit(1)), dates, already = stored)
        )
        assertTrue(newly.isEmpty())
    }

    @Test
    fun evaluator_doesNotEmitHabitStreakTrophies() {
        val dates = mapOf(1L to (0 until 14).map { today.minusDays(it.toLong()) }.toSet())
        val newly = TrophyEvaluator.newlyUnlocked(snapshot(listOf(habit(1)), dates))
        assertTrue(newly.all { it is TrophyUnlock.Global })
    }

    @Test
    fun announcer_prefersFirstGlobalInCatalogOrder() {
        val globals = listOf(
            TrophyUnlock.Global(GlobalTrophy.WEEKLY_CHAMPION),
            TrophyUnlock.Global(GlobalTrophy.FIRST_CHECK_IN),
            TrophyUnlock.Global(GlobalTrophy.TEN_HABITS)
        )
        assertEquals(
            TrophyUnlock.Global(GlobalTrophy.FIRST_CHECK_IN),
            TrophyAnnouncer.focus(globals)
        )
        assertNull(TrophyAnnouncer.focus(emptyList()))
    }

    @Test
    fun milestones_unlockFromLongestOnly() {
        val milestones = streakMilestones(longestStreak = 7)
        assertTrue(milestones.first { it.threshold == 3 }.unlocked)
        assertTrue(milestones.first { it.threshold == 7 }.unlocked)
        assertFalse(milestones.first { it.threshold == 14 }.unlocked)
        assertEquals(14, nextLockedThreshold(milestones))
        assertEquals(0.5f, streakGoalFraction(currentStreak = 2, nextThreshold = 4), 0.001f)
        assertEquals(1f, streakGoalFraction(currentStreak = 0, nextThreshold = null), 0.001f)
    }
}
