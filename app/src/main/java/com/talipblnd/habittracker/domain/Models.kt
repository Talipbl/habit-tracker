package com.talipblnd.habittracker.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

enum class FrequencyType {
    DAILY,
    WEEKLY_CUSTOM
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class AppLanguageMode {
    SYSTEM,
    TURKISH,
    ENGLISH
}

enum class FirstDayOfWeek {
    MONDAY,
    SUNDAY
}

data class Habit(
    val id: Long = 0L,
    val syncId: String = "",
    val title: String,
    val colorArgb: Long,
    val iconKey: String,
    val frequencyType: FrequencyType,
    val weekdaysMask: Int,
    val reminderTime: LocalTime?,
    val reminderSoundUri: String? = null,
    val archived: Boolean = false,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long = createdAtEpochMs,
    val isDeleted: Boolean = false
)

data class HabitLog(
    val id: Long = 0L,
    val syncId: String = "",
    val habitId: Long,
    val habitSyncId: String = "",
    val date: LocalDate,
    val completedAtEpochMs: Long,
    val updatedAtEpochMs: Long = completedAtEpochMs,
    val isDeleted: Boolean = false
)

data class HabitWithStatus(
    val habit: Habit,
    val completedToday: Boolean,
    val currentStreak: Int,
    val rescueGapDays: Int = 0
)

data class HabitStats(
    val currentStreak: Int,
    val longestStreak: Int,
    val rateLast7Days: Float,
    val rateLast30Days: Float
)

object HabitIcons {
    val keys = listOf(
        "check",
        "fitness",
        "book",
        "water",
        "meditation",
        "walk",
        "code",
        "music",
        "food",
        "sleep"
    )
}

object HabitColors {
    val palette = listOf(
        0xFF12B886,
        0xFF0B8F6A,
        0xFF2F6FED,
        0xFFD97706,
        0xFFDC2626,
        0xFF0891B2,
        0xFFDB2777,
        0xFF4B5563
    )
}

object WeekdayMask {
    fun fromDay(day: DayOfWeek): Int = 1 shl (day.value - 1)

    fun contains(mask: Int, day: DayOfWeek): Boolean =
        mask and fromDay(day) != 0

    fun toggle(mask: Int, day: DayOfWeek): Int = mask xor fromDay(day)

    val allDays: Int = DayOfWeek.entries.fold(0) { acc, day -> acc or fromDay(day) }
}

fun Habit.isScheduledOn(date: LocalDate): Boolean = when (frequencyType) {
    FrequencyType.DAILY -> true
    FrequencyType.WEEKLY_CUSTOM -> WeekdayMask.contains(weekdaysMask, date.dayOfWeek)
}
