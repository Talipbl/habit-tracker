package com.talipblnd.habittracker.data

import com.talipblnd.habittracker.data.local.HabitDao
import com.talipblnd.habittracker.data.local.HabitEntity
import com.talipblnd.habittracker.data.local.HabitLogEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * In-memory [HabitDao] for JVM repository tests (Room/Robolectric avoided:
 * conscrypt native load fails on Windows JDK 21 with Robolectric 4.14).
 */
class FakeHabitDao : HabitDao {
    private val habits = MutableStateFlow<List<HabitEntity>>(emptyList())
    private val logs = MutableStateFlow<List<HabitLogEntity>>(emptyList())
    private var nextHabitId = 1L
    private var nextLogId = 1L

    override fun observeActiveHabits(): Flow<List<HabitEntity>> =
        habits.map { list ->
            list.filter { !it.archived && !it.isDeleted }.sortedBy { it.createdAtEpochMs }
        }

    override fun observeArchivedHabits(): Flow<List<HabitEntity>> =
        habits.map { list ->
            list.filter { it.archived && !it.isDeleted }.sortedByDescending { it.createdAtEpochMs }
        }

    override fun observeAllHabits(): Flow<List<HabitEntity>> =
        habits.map { list -> list.filter { !it.isDeleted }.sortedBy { it.createdAtEpochMs } }

    override suspend fun getAllHabitsForSync(): List<HabitEntity> =
        habits.value.sortedBy { it.createdAtEpochMs }

    override fun observeHabit(id: Long): Flow<HabitEntity?> =
        habits.map { list -> list.find { it.id == id && !it.isDeleted } }

    override suspend fun getHabit(id: Long): HabitEntity? =
        habits.value.find { it.id == id && !it.isDeleted }

    override suspend fun getHabitBySyncId(syncId: String): HabitEntity? =
        habits.value.find { it.syncId == syncId }

    override suspend fun getHabitsWithReminders(): List<HabitEntity> =
        habits.value.filter { !it.archived && !it.isDeleted && it.reminderMinuteOfDay != null }

    override suspend fun upsertHabit(habit: HabitEntity): Long {
        val id = if (habit.id == 0L) nextHabitId++ else habit.id
        val stored = habit.copy(id = id)
        habits.value = habits.value.filterNot { it.id == id } + stored
        return id
    }

    override suspend fun updateHabit(habit: HabitEntity) {
        habits.value = habits.value.map { if (it.id == habit.id) habit else it }
    }

    override suspend fun setArchived(id: Long, archived: Boolean, updatedAtEpochMs: Long) {
        habits.value = habits.value.map {
            if (it.id == id && !it.isDeleted) {
                it.copy(archived = archived, updatedAtEpochMs = updatedAtEpochMs)
            } else {
                it
            }
        }
    }

    override suspend fun softDeleteHabit(id: Long, updatedAtEpochMs: Long) {
        habits.value = habits.value.map {
            if (it.id == id) it.copy(isDeleted = true, updatedAtEpochMs = updatedAtEpochMs) else it
        }
    }

    override suspend fun softDeleteLogsForHabit(habitId: Long, updatedAtEpochMs: Long) {
        logs.value = logs.value.map {
            if (it.habitId == habitId) {
                it.copy(isDeleted = true, updatedAtEpochMs = updatedAtEpochMs)
            } else {
                it
            }
        }
    }

    override fun observeLogsForHabit(habitId: Long): Flow<List<HabitLogEntity>> =
        logs.map { list -> list.filter { it.habitId == habitId && !it.isDeleted } }

    override fun observeAllLogs(): Flow<List<HabitLogEntity>> =
        logs.map { list -> list.filter { !it.isDeleted } }

    override suspend fun getAllLogsForSync(): List<HabitLogEntity> = logs.value

    override fun observeLogsForDate(epochDay: Long): Flow<List<HabitLogEntity>> =
        logs.map { list -> list.filter { it.dateEpochDay == epochDay && !it.isDeleted } }

    override suspend fun getLog(habitId: Long, epochDay: Long): HabitLogEntity? =
        logs.value.find {
            it.habitId == habitId && it.dateEpochDay == epochDay && !it.isDeleted
        }

    override suspend fun getLogIncludingDeleted(habitId: Long, epochDay: Long): HabitLogEntity? =
        logs.value.find { it.habitId == habitId && it.dateEpochDay == epochDay }

    override suspend fun upsertLog(log: HabitLogEntity): Long {
        val existing = logs.value.find {
            it.habitId == log.habitId && it.dateEpochDay == log.dateEpochDay
        }
        val id = existing?.id ?: if (log.id == 0L) nextLogId++ else log.id
        val stored = log.copy(id = id)
        logs.value = logs.value.filterNot {
            it.habitId == log.habitId && it.dateEpochDay == log.dateEpochDay
        } + stored
        return id
    }

    override suspend fun softDeleteLog(habitId: Long, epochDay: Long, updatedAtEpochMs: Long) {
        logs.value = logs.value.map {
            if (it.habitId == habitId && it.dateEpochDay == epochDay) {
                it.copy(isDeleted = true, updatedAtEpochMs = updatedAtEpochMs)
            } else {
                it
            }
        }
    }
}
