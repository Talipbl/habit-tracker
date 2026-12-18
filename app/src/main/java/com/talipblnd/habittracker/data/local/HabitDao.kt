package com.talipblnd.habittracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE archived = 0 AND isDeleted = 0 ORDER BY createdAtEpochMs ASC")
    fun observeActiveHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE archived = 1 AND isDeleted = 0 ORDER BY createdAtEpochMs DESC")
    fun observeArchivedHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE isDeleted = 0 ORDER BY createdAtEpochMs ASC")
    fun observeAllHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits ORDER BY createdAtEpochMs ASC")
    suspend fun getAllHabitsForSync(): List<HabitEntity>

    @Query("SELECT * FROM habits WHERE id = :id AND isDeleted = 0")
    fun observeHabit(id: Long): Flow<HabitEntity?>

    @Query("SELECT * FROM habits WHERE id = :id AND isDeleted = 0")
    suspend fun getHabit(id: Long): HabitEntity?

    @Query("SELECT * FROM habits WHERE syncId = :syncId LIMIT 1")
    suspend fun getHabitBySyncId(syncId: String): HabitEntity?

    @Query("SELECT * FROM habits WHERE reminderMinuteOfDay IS NOT NULL AND archived = 0 AND isDeleted = 0")
    suspend fun getHabitsWithReminders(): List<HabitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHabit(habit: HabitEntity): Long

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Query(
        "UPDATE habits SET archived = :archived, updatedAtEpochMs = :updatedAtEpochMs " +
            "WHERE id = :id AND isDeleted = 0"
    )
    suspend fun setArchived(id: Long, archived: Boolean, updatedAtEpochMs: Long)

    @Query(
        "UPDATE habits SET isDeleted = 1, updatedAtEpochMs = :updatedAtEpochMs WHERE id = :id"
    )
    suspend fun softDeleteHabit(id: Long, updatedAtEpochMs: Long)

    @Query(
        "UPDATE habit_logs SET isDeleted = 1, updatedAtEpochMs = :updatedAtEpochMs WHERE habitId = :habitId"
    )
    suspend fun softDeleteLogsForHabit(habitId: Long, updatedAtEpochMs: Long)

    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId AND isDeleted = 0")
    fun observeLogsForHabit(habitId: Long): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs WHERE isDeleted = 0")
    fun observeAllLogs(): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs")
    suspend fun getAllLogsForSync(): List<HabitLogEntity>

    @Query("SELECT * FROM habit_logs WHERE dateEpochDay = :epochDay AND isDeleted = 0")
    fun observeLogsForDate(epochDay: Long): Flow<List<HabitLogEntity>>

    @Query(
        "SELECT * FROM habit_logs WHERE habitId = :habitId AND dateEpochDay = :epochDay " +
            "AND isDeleted = 0 LIMIT 1"
    )
    suspend fun getLog(habitId: Long, epochDay: Long): HabitLogEntity?

    @Query(
        "SELECT * FROM habit_logs WHERE habitId = :habitId AND dateEpochDay = :epochDay LIMIT 1"
    )
    suspend fun getLogIncludingDeleted(habitId: Long, epochDay: Long): HabitLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: HabitLogEntity): Long

    @Query(
        "UPDATE habit_logs SET isDeleted = 1, updatedAtEpochMs = :updatedAtEpochMs " +
            "WHERE habitId = :habitId AND dateEpochDay = :epochDay"
    )
    suspend fun softDeleteLog(habitId: Long, epochDay: Long, updatedAtEpochMs: Long)
}
