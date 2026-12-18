package com.talipblnd.habittracker.domain

/**
 * Cloud-syncable habit snapshot (identity = [syncId]).
 */
data class SyncableHabit(
    val syncId: String,
    val title: String,
    val colorArgb: Long,
    val iconKey: String,
    val frequencyType: FrequencyType,
    val weekdaysMask: Int,
    val reminderMinuteOfDay: Int?,
    val reminderSoundUri: String?,
    val archived: Boolean,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
    val isDeleted: Boolean,
    val localId: Long = 0L
)

/**
 * Cloud-syncable completion log (identity = [syncId];
 * uniqueness also by [habitSyncId] + [dateEpochDay]).
 */
data class SyncableLog(
    val syncId: String,
    val habitSyncId: String,
    val dateEpochDay: Long,
    val completedAtEpochMs: Long,
    val updatedAtEpochMs: Long,
    val isDeleted: Boolean,
    val localId: Long = 0L,
    val localHabitId: Long = 0L
)

/** Cloud-syncable preferences / rewards snapshot. */
data class SyncablePrefs(
    val themeMode: String,
    val firstDayOfWeek: String,
    val streakEveningEnabled: Boolean,
    val streakEveningMinuteOfDay: Int,
    val unlockedTrophies: Set<String>,
    val tokenBalance: Int,
    val gameTierMonth: String?,
    val gameTier: String?,
    val updatedAtEpochMs: Long
)

data class SyncMergeResult(
    val habits: List<SyncableHabit>,
    val logs: List<SyncableLog>,
    val prefs: SyncablePrefs?
)
