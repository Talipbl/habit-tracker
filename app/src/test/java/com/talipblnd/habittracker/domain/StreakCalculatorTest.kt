package com.talipblnd.habittracker.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class StreakCalculatorTest {

    private val dailyHabit = Habit(
        id = 1,
        title = "Test",
        colorArgb = 0xFF000000,
        iconKey = "check",
        frequencyType = FrequencyType.DAILY,
        weekdaysMask = WeekdayMask.allDays,
        reminderTime = null,
        createdAtEpochMs = 0L
    )

    @Test
    fun currentStreak_countsConsecutiveCompletedDays_whenTodayDone() {
        val today = LocalDate.of(2026, 3, 12)
        val dates = setOf(
            today,
            today.minusDays(1),
            today.minusDays(2)
        )
        assertEquals(3, StreakCalculator.currentStreak(dailyHabit, dates, today))
    }

    @Test
    fun currentStreak_keepsYesterday_whenTodayNotDoneYet() {
        val today = LocalDate.of(2026, 3, 12)
        val dates = setOf(today.minusDays(1), today.minusDays(2))
        assertEquals(2, StreakCalculator.currentStreak(dailyHabit, dates, today))
    }

    @Test
    fun currentStreak_breaksOnGap() {
        val today = LocalDate.of(2026, 3, 12)
        val dates = setOf(today, today.minusDays(2))
        assertEquals(1, StreakCalculator.currentStreak(dailyHabit, dates, today))
    }

    @Test
    fun longestStreak_findsBestRun() {
        val dates = setOf(
            LocalDate.of(2026, 3, 1),
            LocalDate.of(2026, 3, 2),
            LocalDate.of(2026, 3, 3),
            LocalDate.of(2026, 3, 5),
            LocalDate.of(2026, 3, 6)
        )
        assertEquals(3, StreakCalculator.longestStreak(dailyHabit, dates))
    }

    @Test
    fun completionRate_countsOnlyScheduledDays() {
        val weekdaysOnly = dailyHabit.copy(
            frequencyType = FrequencyType.WEEKLY_CUSTOM,
            weekdaysMask = WeekdayMask.fromDay(java.time.DayOfWeek.MONDAY) or
                WeekdayMask.fromDay(java.time.DayOfWeek.WEDNESDAY) or
                WeekdayMask.fromDay(java.time.DayOfWeek.FRIDAY)
        )
        // 2026-03-09 Monday through 2026-03-15 Sunday = Mon/Wed/Fri scheduled (3 days)
        val end = LocalDate.of(2026, 3, 15)
        val completed = setOf(
            LocalDate.of(2026, 3, 9),
            LocalDate.of(2026, 3, 11)
        )
        val rate = StreakCalculator.completionRate(weekdaysOnly, completed, end, 7)
        assertEquals(2f / 3f, rate, 0.001f)
    }

    private val monWedFri = dailyHabit.copy(
        frequencyType = FrequencyType.WEEKLY_CUSTOM,
        weekdaysMask = WeekdayMask.fromDay(java.time.DayOfWeek.MONDAY) or
            WeekdayMask.fromDay(java.time.DayOfWeek.WEDNESDAY) or
            WeekdayMask.fromDay(java.time.DayOfWeek.FRIDAY)
    )

    @Test
    fun currentStreak_weeklyCustom_skipsUnscheduledDays() {
        // Fri 13 + Wed 11 + Mon 9 completed; today Fri 13 done → streak 3 (skip Tue/Thu)
        val today = LocalDate.of(2026, 3, 13) // Friday
        val dates = setOf(
            LocalDate.of(2026, 3, 9),  // Mon
            LocalDate.of(2026, 3, 11), // Wed
            today
        )
        assertEquals(3, StreakCalculator.currentStreak(monWedFri, dates, today))
    }

    @Test
    fun currentStreak_weeklyCustom_keepsPrevious_whenTodayScheduledIncomplete() {
        // Today Fri scheduled but not done; Wed+Mon completed → streak 2 (BR-2)
        val today = LocalDate.of(2026, 3, 13) // Friday
        val dates = setOf(
            LocalDate.of(2026, 3, 9),
            LocalDate.of(2026, 3, 11)
        )
        assertEquals(2, StreakCalculator.currentStreak(monWedFri, dates, today))
    }

    @Test
    fun longestStreak_weeklyCustom_andEmptyIsZero() {
        assertEquals(0, StreakCalculator.longestStreak(monWedFri, emptySet()))
        val dates = setOf(
            LocalDate.of(2026, 3, 2),  // Mon
            LocalDate.of(2026, 3, 4),  // Wed
            LocalDate.of(2026, 3, 6),  // Fri
            LocalDate.of(2026, 3, 11), // Wed (gap after Mon 9 missed)
            LocalDate.of(2026, 3, 13)  // Fri
        )
        assertEquals(3, StreakCalculator.longestStreak(monWedFri, dates))
    }
}
