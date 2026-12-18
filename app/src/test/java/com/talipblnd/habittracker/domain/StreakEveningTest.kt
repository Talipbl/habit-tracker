package com.talipblnd.habittracker.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class StreakEveningTest {

    private val today = LocalDate.of(2026, 12, 14)

    private fun habit(
        id: Long,
        title: String = "H$id",
        archived: Boolean = false,
        frequencyType: FrequencyType = FrequencyType.DAILY,
        weekdaysMask: Int = WeekdayMask.allDays
    ) = Habit(
        id = id,
        title = title,
        colorArgb = 0L,
        iconKey = "check",
        frequencyType = frequencyType,
        weekdaysMask = weekdaysMask,
        reminderTime = null,
        archived = archived,
        createdAtEpochMs = id
    )

    @Test
    fun habitsAtStreakRisk_includesIncompleteWithStreak() {
        val h = habit(1, "Walk")
        val dates = setOf(today.minusDays(1), today.minusDays(2))
        val risk = StreakEvening.habitsAtStreakRisk(listOf(h), mapOf(1L to dates), today)
        assertEquals(listOf(h), risk)
    }

    @Test
    fun habitsAtStreakRisk_excludesZeroStreak_completed_unscheduled_archived() {
        val zero = habit(1)
        val done = habit(2, "Done")
        val sundayOnly = habit(
            3,
            frequencyType = FrequencyType.WEEKLY_CUSTOM,
            weekdaysMask = WeekdayMask.fromDay(DayOfWeek.SUNDAY)
        )
        val archived = habit(4, archived = true)
        val dates = mapOf(
            1L to emptySet(),
            2L to setOf(today, today.minusDays(1)),
            3L to setOf(today.minusDays(7)),
            4L to setOf(today.minusDays(1))
        )
        // today is Sunday 2026-12-13? Dec 14 2026 is Monday
        assertEquals(
            emptyList<Habit>(),
            StreakEvening.habitsAtStreakRisk(
                listOf(zero, done, sundayOnly, archived),
                dates,
                today
            )
        )
    }

    @Test
    fun nextEveningTrigger_sameDayIfStillAhead_elseTomorrow() {
        val evening = LocalTime.of(21, 0)
        val morning = LocalDateTime.of(today, LocalTime.of(10, 0))
        assertEquals(
            LocalDateTime.of(today, evening),
            StreakEvening.nextEveningTrigger(morning, evening)
        )
        val late = LocalDateTime.of(today, LocalTime.of(21, 30))
        assertEquals(
            LocalDateTime.of(today.plusDays(1), evening),
            StreakEvening.nextEveningTrigger(late, evening)
        )
    }

    @Test
    fun summaryTitles_capsNamesAndCountsRemainder() {
        val summary = StreakEvening.summaryTitles(listOf("A", "B", "C", "D", "E"))
        assertEquals(listOf("A", "B", "C"), summary.names)
        assertEquals(2, summary.remainingCount)
        assertTrue(StreakEvening.summaryTitles(emptyList()).names.isEmpty())
    }
}
