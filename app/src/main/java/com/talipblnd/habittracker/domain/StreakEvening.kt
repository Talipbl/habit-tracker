package com.talipblnd.habittracker.domain

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

object StreakEvening {
    val DEFAULT_TIME: LocalTime = LocalTime.of(21, 0)
    const val DEFAULT_MINUTE_OF_DAY: Int = 21 * 60
    const val SUMMARY_NAME_LIMIT: Int = 3

    fun habitsAtStreakRisk(
        habits: List<Habit>,
        completedDatesByHabit: Map<Long, Set<LocalDate>>,
        today: LocalDate
    ): List<Habit> = habits.filter { habit ->
        !habit.archived &&
            habit.isScheduledOn(today) &&
            !completedDatesByHabit[habit.id].orEmpty().contains(today) &&
            StreakCalculator.currentStreak(
                habit,
                completedDatesByHabit[habit.id].orEmpty(),
                today
            ) > 0
    }

    fun nextEveningTrigger(now: LocalDateTime, eveningTime: LocalTime): LocalDateTime {
        val todayAt = LocalDateTime.of(now.toLocalDate(), eveningTime)
        return if (todayAt.isAfter(now)) todayAt else todayAt.plusDays(1)
    }

    fun summaryTitles(titles: List<String>, limit: Int = SUMMARY_NAME_LIMIT): SummaryNames {
        if (titles.isEmpty()) return SummaryNames(emptyList(), 0)
        val shown = titles.take(limit)
        val remaining = (titles.size - shown.size).coerceAtLeast(0)
        return SummaryNames(shown, remaining)
    }

    data class SummaryNames(
        val names: List<String>,
        val remainingCount: Int
    )
}
