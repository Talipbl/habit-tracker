package com.talipblnd.habittracker.domain

import java.time.LocalDate
import java.time.YearMonth
import kotlin.random.Random

enum class GameTier {
    EASY,
    MEDIUM,
    HARD
}

enum class MiniGameType {
    RHYTHM,
    MEMORY,
    SWIPE
}

enum class SwipeDirection {
    UP,
    DOWN,
    LEFT,
    RIGHT
}

data class RescueOffer(
    val missingDates: List<LocalDate>,
    val cost: Int
) {
    init {
        require(cost in 1..3)
        require(missingDates.size == cost)
    }
}

object StreakRescueCalculator {
    const val MAX_GAP_DAYS: Int = 3

    fun offer(
        habit: Habit,
        completedDates: Set<LocalDate>,
        today: LocalDate = LocalDate.now()
    ): RescueOffer? {
        val missing = missedScheduledDates(habit, completedDates, today) ?: return null
        if (missing.isEmpty() || missing.size > MAX_GAP_DAYS) return null
        return RescueOffer(missingDates = missing, cost = missing.size)
    }

    fun costForGap(gapDays: Int): Int? = if (gapDays in 1..MAX_GAP_DAYS) gapDays else null

    /**
     * Consecutive incomplete scheduled days that broke the streak.
     * Today stays in grace when scheduled-but-incomplete (same as [StreakCalculator.currentStreak]).
     */
    fun missedScheduledDates(
        habit: Habit,
        completedDates: Set<LocalDate>,
        today: LocalDate
    ): List<LocalDate>? {
        if (StreakCalculator.currentStreak(habit, completedDates, today) > 0) return null

        var cursor = when {
            habit.isScheduledOn(today) && !completedDates.contains(today) ->
                previousScheduledDay(habit, today) ?: return null
            !habit.isScheduledOn(today) ->
                previousScheduledDay(habit, today) ?: return null
            else -> today
        }
        if (completedDates.contains(cursor)) return null

        val missing = mutableListOf<LocalDate>()
        while (habit.isScheduledOn(cursor) && !completedDates.contains(cursor)) {
            missing += cursor
            if (missing.size > MAX_GAP_DAYS) return null
            cursor = previousScheduledDay(habit, cursor) ?: return null
        }
        if (missing.isEmpty()) return null
        if (!habit.isScheduledOn(cursor) || !completedDates.contains(cursor)) return null
        return missing
    }

    private fun previousScheduledDay(habit: Habit, from: LocalDate): LocalDate? {
        var day = from.minusDays(1)
        repeat(366) {
            if (habit.isScheduledOn(day)) return day
            day = day.minusDays(1)
        }
        return null
    }
}

object GameDifficulty {
    fun resolve(storedMonth: YearMonth?, storedTier: GameTier, currentMonth: YearMonth): GameTier {
        if (storedMonth == null || storedMonth != currentMonth) return GameTier.EASY
        return storedTier
    }

    fun bump(tier: GameTier): GameTier = when (tier) {
        GameTier.EASY -> GameTier.MEDIUM
        GameTier.MEDIUM -> GameTier.HARD
        GameTier.HARD -> GameTier.HARD
    }
}

sealed interface MiniGameChallenge {
    val type: MiniGameType
    val tier: GameTier
    val timeLimitMs: Long

    data class Rhythm(
        override val tier: GameTier,
        override val timeLimitMs: Long,
        val pattern: List<Int>
    ) : MiniGameChallenge {
        override val type: MiniGameType = MiniGameType.RHYTHM
    }

    data class Memory(
        override val tier: GameTier,
        override val timeLimitMs: Long,
        val gridSize: Int,
        val sequence: List<Int>
    ) : MiniGameChallenge {
        override val type: MiniGameType = MiniGameType.MEMORY
    }

    data class Swipe(
        override val tier: GameTier,
        override val timeLimitMs: Long,
        val directions: List<SwipeDirection>
    ) : MiniGameChallenge {
        override val type: MiniGameType = MiniGameType.SWIPE
    }
}

object MiniGameFactory {
    fun randomType(random: Random = Random.Default): MiniGameType =
        MiniGameType.entries[random.nextInt(MiniGameType.entries.size)]

    fun create(
        type: MiniGameType,
        tier: GameTier,
        random: Random = Random.Default
    ): MiniGameChallenge = when (type) {
        MiniGameType.RHYTHM -> rhythm(tier, random)
        MiniGameType.MEMORY -> memory(tier, random)
        MiniGameType.SWIPE -> swipe(tier, random)
    }

    fun createRandom(tier: GameTier, random: Random = Random.Default): MiniGameChallenge =
        create(randomType(random), tier, random)

    private fun rhythm(tier: GameTier, random: Random): MiniGameChallenge.Rhythm {
        val length = when (tier) {
            GameTier.EASY -> 3
            GameTier.MEDIUM -> 4
            GameTier.HARD -> 5
        }
        val time = when (tier) {
            GameTier.EASY -> 12_000L
            GameTier.MEDIUM -> 9_000L
            GameTier.HARD -> 6_000L
        }
        val pattern = List(length) { random.nextInt(4) }
        return MiniGameChallenge.Rhythm(tier, time, pattern)
    }

    private fun memory(tier: GameTier, random: Random): MiniGameChallenge.Memory {
        val grid = when (tier) {
            GameTier.EASY -> 2
            GameTier.MEDIUM -> 3
            GameTier.HARD -> 3
        }
        val length = when (tier) {
            GameTier.EASY -> 3
            GameTier.MEDIUM -> 4
            GameTier.HARD -> 5
        }
        val time = when (tier) {
            GameTier.EASY -> 14_000L
            GameTier.MEDIUM -> 11_000L
            GameTier.HARD -> 8_000L
        }
        val cells = grid * grid
        val sequence = List(length) { random.nextInt(cells) }
        return MiniGameChallenge.Memory(tier, time, grid, sequence)
    }

    private fun swipe(tier: GameTier, random: Random): MiniGameChallenge.Swipe {
        val length = when (tier) {
            GameTier.EASY -> 3
            GameTier.MEDIUM -> 4
            GameTier.HARD -> 5
        }
        val time = when (tier) {
            GameTier.EASY -> 12_000L
            GameTier.MEDIUM -> 9_000L
            GameTier.HARD -> 6_000L
        }
        val directions = List(length) {
            SwipeDirection.entries[random.nextInt(SwipeDirection.entries.size)]
        }
        return MiniGameChallenge.Swipe(tier, time, directions)
    }
}

object MiniGameRules {
    fun matchesRhythm(challenge: MiniGameChallenge.Rhythm, input: List<Int>): Boolean =
        input == challenge.pattern

    fun matchesMemory(challenge: MiniGameChallenge.Memory, input: List<Int>): Boolean =
        input == challenge.sequence

    fun matchesSwipe(challenge: MiniGameChallenge.Swipe, input: List<SwipeDirection>): Boolean =
        input == challenge.directions
}

interface TokenWallet {
    fun observeBalance(): kotlinx.coroutines.flow.Flow<Int>
    suspend fun balance(): Int
    suspend fun add(amount: Int)
    suspend fun trySpend(amount: Int): Boolean
}

interface GameDifficultyStore {
    fun observeTier(currentMonth: YearMonth): kotlinx.coroutines.flow.Flow<GameTier>
    suspend fun currentTier(currentMonth: YearMonth): GameTier
    suspend fun bumpAfterSuccessfulGameRescue(currentMonth: YearMonth)
}
