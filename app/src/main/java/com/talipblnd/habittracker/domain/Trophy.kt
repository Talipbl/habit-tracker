package com.talipblnd.habittracker.domain

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

enum class GlobalTrophy {
    FIRST_CHECK_IN,
    FIVE_HABITS,
    TEN_HABITS,
    PERFECT_DAY,
    DOUBLE_PERFECT,
    THREE_IN_ONE_DAY,
    ACTIVE_DAYS_7,
    ACTIVE_DAYS_30,
    WEEKLY_CHAMPION
}

object TrophyCatalog {
    val streakThresholds: List<Int> = listOf(3, 7, 14, 30, 60, 100)
    const val HABIT_COUNT_GOAL: Int = 5
    const val HABIT_COUNT_TEN: Int = 10
    const val SAME_DAY_HABIT_GOAL: Int = 3
    const val ACTIVE_DAYS_SHORT: Int = 7
    const val ACTIVE_DAYS_LONG: Int = 30
    const val PERFECT_DAYS_DOUBLE: Int = 2
    const val CONSECUTIVE_ACTIVE_DAYS: Int = 7
}

sealed interface TrophyUnlock {
    val key: String

    data class Global(val id: GlobalTrophy) : TrophyUnlock {
        override val key: String = "global:${id.name}"
    }
}

data class TrophySnapshot(
    val habits: List<Habit>,
    val completedDatesByHabit: Map<Long, Set<LocalDate>>,
    val today: LocalDate,
    val alreadyUnlocked: Set<String> = emptySet()
)

data class StreakMilestone(
    val threshold: Int,
    val unlocked: Boolean
)

object TrophyEvaluator {

    fun earned(snapshot: TrophySnapshot): List<TrophyUnlock> {
        val result = mutableListOf<TrophyUnlock>()
        val activeDates = activeDates(snapshot.completedDatesByHabit)
        val perfectDays = perfectDayCount(snapshot.habits, snapshot.completedDatesByHabit, snapshot.today)

        if (snapshot.completedDatesByHabit.values.any { it.isNotEmpty() }) {
            result += TrophyUnlock.Global(GlobalTrophy.FIRST_CHECK_IN)
        }
        if (snapshot.habits.size >= TrophyCatalog.HABIT_COUNT_GOAL) {
            result += TrophyUnlock.Global(GlobalTrophy.FIVE_HABITS)
        }
        if (snapshot.habits.size >= TrophyCatalog.HABIT_COUNT_TEN) {
            result += TrophyUnlock.Global(GlobalTrophy.TEN_HABITS)
        }
        if (perfectDays >= 1) {
            result += TrophyUnlock.Global(GlobalTrophy.PERFECT_DAY)
        }
        if (perfectDays >= TrophyCatalog.PERFECT_DAYS_DOUBLE) {
            result += TrophyUnlock.Global(GlobalTrophy.DOUBLE_PERFECT)
        }
        if (maxCompletionsOnSingleDay(snapshot.completedDatesByHabit) >= TrophyCatalog.SAME_DAY_HABIT_GOAL) {
            result += TrophyUnlock.Global(GlobalTrophy.THREE_IN_ONE_DAY)
        }
        if (activeDates.size >= TrophyCatalog.ACTIVE_DAYS_SHORT) {
            result += TrophyUnlock.Global(GlobalTrophy.ACTIVE_DAYS_7)
        }
        if (activeDates.size >= TrophyCatalog.ACTIVE_DAYS_LONG) {
            result += TrophyUnlock.Global(GlobalTrophy.ACTIVE_DAYS_30)
        }
        if (hasConsecutiveActiveDays(activeDates, TrophyCatalog.CONSECUTIVE_ACTIVE_DAYS)) {
            result += TrophyUnlock.Global(GlobalTrophy.WEEKLY_CHAMPION)
        }
        return result
    }

    fun newlyUnlocked(snapshot: TrophySnapshot): List<TrophyUnlock> =
        earned(snapshot).filter { it.key !in snapshot.alreadyUnlocked }

    fun perfectDayCount(
        habits: List<Habit>,
        completedDatesByHabit: Map<Long, Set<LocalDate>>,
        upTo: LocalDate
    ): Int {
        val active = habits.filter { !it.archived }
        if (active.isEmpty()) return 0
        val candidateDays = completedDatesByHabit.values
            .flatten()
            .filter { !it.isAfter(upTo) }
            .toSet()
        return candidateDays.count { day -> isPerfectDay(active, completedDatesByHabit, day) }
    }

    fun isPerfectDay(
        activeHabits: List<Habit>,
        completedDatesByHabit: Map<Long, Set<LocalDate>>,
        day: LocalDate
    ): Boolean {
        val scheduled = activeHabits.filter { it.isScheduledOn(day) }
        return scheduled.isNotEmpty() &&
            scheduled.all { completedDatesByHabit[it.id].orEmpty().contains(day) }
    }

    fun maxCompletionsOnSingleDay(completedDatesByHabit: Map<Long, Set<LocalDate>>): Int {
        val counts = mutableMapOf<LocalDate, Int>()
        completedDatesByHabit.values.forEach { dates ->
            dates.forEach { day -> counts[day] = (counts[day] ?: 0) + 1 }
        }
        return counts.values.maxOrNull() ?: 0
    }

    fun activeDates(completedDatesByHabit: Map<Long, Set<LocalDate>>): Set<LocalDate> =
        completedDatesByHabit.values.flatten().toSet()

    fun hasConsecutiveActiveDays(dates: Set<LocalDate>, length: Int): Boolean {
        if (length <= 0) return true
        if (dates.isEmpty()) return false
        val ordered = dates.sorted()
        var run = 1
        for (i in 1 until ordered.size) {
            run = if (ordered[i] == ordered[i - 1].plusDays(1)) run + 1 else 1
            if (run >= length) return true
        }
        return run >= length
    }
}

object TrophyAnnouncer {
    fun focus(newly: List<TrophyUnlock>): TrophyUnlock? =
        GlobalTrophy.entries.firstNotNullOfOrNull { id ->
            newly.filterIsInstance<TrophyUnlock.Global>().firstOrNull { it.id == id }
        }
}

fun streakMilestones(longestStreak: Int): List<StreakMilestone> =
    TrophyCatalog.streakThresholds.map { threshold ->
        StreakMilestone(threshold, unlocked = longestStreak >= threshold)
    }

fun nextLockedThreshold(milestones: List<StreakMilestone>): Int? =
    milestones.firstOrNull { !it.unlocked }?.threshold

fun streakGoalFraction(currentStreak: Int, nextThreshold: Int?): Float {
    if (nextThreshold == null) return 1f
    return (currentStreak.toFloat() / nextThreshold.toFloat()).coerceIn(0f, 1f)
}

interface TrophyUnlockStore {
    fun observeUnlocked(): Flow<Set<String>>
    suspend fun unlockedKeys(): Set<String>
    suspend fun addUnlocked(keys: Collection<String>)
}
