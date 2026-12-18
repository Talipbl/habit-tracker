package com.talipblnd.habittracker.domain

import java.time.LocalDate

object StreakCalculator {

    fun currentStreak(
        habit: Habit,
        completedDates: Set<LocalDate>,
        today: LocalDate = LocalDate.now()
    ): Int {
        if (!habit.isScheduledOn(today) && !completedDates.contains(today)) {
            // Start counting from the most recent scheduled day before today
        }

        var cursor = today
        // If today is scheduled but not completed, streak still counts previous days
        if (habit.isScheduledOn(today) && !completedDates.contains(today)) {
            cursor = previousScheduledDay(habit, today) ?: return 0
        } else if (!habit.isScheduledOn(today)) {
            cursor = previousScheduledDay(habit, today) ?: return 0
            if (!completedDates.contains(cursor)) return 0
        }

        var streak = 0
        while (true) {
            if (!habit.isScheduledOn(cursor)) {
                cursor = previousScheduledDay(habit, cursor) ?: break
                continue
            }
            if (!completedDates.contains(cursor)) break
            streak++
            cursor = previousScheduledDay(habit, cursor) ?: break
        }
        return streak
    }

    fun longestStreak(
        habit: Habit,
        completedDates: Set<LocalDate>
    ): Int {
        if (completedDates.isEmpty()) return 0
        val ordered = completedDates
            .filter { habit.isScheduledOn(it) }
            .sorted()
        if (ordered.isEmpty()) return 0

        var best = 1
        var current = 1
        for (i in 1 until ordered.size) {
            val prev = ordered[i - 1]
            val curr = ordered[i]
            val expected = nextScheduledDay(habit, prev)
            if (expected == curr) {
                current++
                best = maxOf(best, current)
            } else {
                current = 1
            }
        }
        return best
    }

    fun completionRate(
        habit: Habit,
        completedDates: Set<LocalDate>,
        endInclusive: LocalDate,
        dayCount: Int
    ): Float {
        require(dayCount > 0)
        val start = endInclusive.minusDays((dayCount - 1).toLong())
        var scheduled = 0
        var completed = 0
        var day = start
        while (!day.isAfter(endInclusive)) {
            if (habit.isScheduledOn(day)) {
                scheduled++
                if (completedDates.contains(day)) completed++
            }
            day = day.plusDays(1)
        }
        if (scheduled == 0) return 0f
        return completed.toFloat() / scheduled.toFloat()
    }

    fun completedDaysInMonth(
        completedDates: Set<LocalDate>,
        yearMonthStart: LocalDate
    ): Set<LocalDate> {
        val end = yearMonthStart.withDayOfMonth(yearMonthStart.lengthOfMonth())
        return completedDates.filter { !it.isBefore(yearMonthStart) && !it.isAfter(end) }.toSet()
    }

    private fun previousScheduledDay(habit: Habit, from: LocalDate): LocalDate? {
        var day = from.minusDays(1)
        repeat(366) {
            if (habit.isScheduledOn(day)) return day
            day = day.minusDays(1)
        }
        return null
    }

    private fun nextScheduledDay(habit: Habit, from: LocalDate): LocalDate? {
        var day = from.plusDays(1)
        repeat(14) {
            if (habit.isScheduledOn(day)) return day
            day = day.plusDays(1)
        }
        return null
    }
}
