package com.talipblnd.habittracker.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class NextReminderTest {

    private val nine = LocalTime.of(9, 0)

    @Test
    fun daily_usesToday_whenTimeIsStillAhead() {
        val now = LocalDateTime.of(2026, 3, 12, 8, 0)
        val next = NextReminder.nextDateTime(now, nine) { true }
        assertEquals(LocalDateTime.of(2026, 3, 12, 9, 0), next)
    }

    @Test
    fun daily_usesTomorrow_whenTimeHasPassed() {
        val now = LocalDateTime.of(2026, 3, 12, 9, 0)
        val next = NextReminder.nextDateTime(now, nine) { true }
        assertEquals(LocalDateTime.of(2026, 3, 13, 9, 0), next)
    }

    @Test
    fun weekly_skipsUnscheduledDays() {
        val mondayAndWednesday = WeekdayMask.fromDay(DayOfWeek.MONDAY) or
            WeekdayMask.fromDay(DayOfWeek.WEDNESDAY)
        val habit = Habit(
            id = 1,
            title = "Test",
            colorArgb = 0L,
            iconKey = "check",
            frequencyType = FrequencyType.WEEKLY_CUSTOM,
            weekdaysMask = mondayAndWednesday,
            reminderTime = nine,
            createdAtEpochMs = 0L
        )
        val tuesday = LocalDate.of(2026, 3, 1).with(java.time.temporal.TemporalAdjusters.nextOrSame(DayOfWeek.TUESDAY))
        val now = LocalDateTime.of(tuesday, LocalTime.of(8, 0))
        val next = NextReminder.nextDateTime(now, nine, habit::isScheduledOn)
        assertEquals(DayOfWeek.WEDNESDAY, next.dayOfWeek)
        assertEquals(nine, next.toLocalTime())
        assertEquals(tuesday.plusDays(1), next.toLocalDate())
    }
}
