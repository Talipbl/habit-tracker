package com.talipblnd.habittracker.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.talipblnd.habittracker.domain.FrequencyType
import com.talipblnd.habittracker.domain.Habit
import com.talipblnd.habittracker.domain.HabitLog
import com.talipblnd.habittracker.domain.SyncableHabit
import com.talipblnd.habittracker.domain.SyncableLog
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

@Entity(
    tableName = "habits",
    indices = [Index(value = ["syncId"], unique = true)]
)
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val syncId: String = UUID.randomUUID().toString(),
    val title: String,
    val colorArgb: Long,
    val iconKey: String,
    val frequencyType: FrequencyType,
    val weekdaysMask: Int,
    val reminderMinuteOfDay: Int?,
    val reminderSoundUri: String? = null,
    val archived: Boolean,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long = createdAtEpochMs,
    val isDeleted: Boolean = false
)

@Entity(
    tableName = "habit_logs",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["habitId", "dateEpochDay"], unique = true),
        Index(value = ["habitId"]),
        Index(value = ["syncId"], unique = true),
        Index(value = ["habitSyncId", "dateEpochDay"])
    ]
)
data class HabitLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val syncId: String = UUID.randomUUID().toString(),
    val habitId: Long,
    val habitSyncId: String,
    val dateEpochDay: Long,
    val completedAtEpochMs: Long,
    val updatedAtEpochMs: Long = completedAtEpochMs,
    val isDeleted: Boolean = false
)

fun HabitEntity.toDomain(): Habit = Habit(
    id = id,
    syncId = syncId,
    title = title,
    colorArgb = colorArgb,
    iconKey = iconKey,
    frequencyType = frequencyType,
    weekdaysMask = weekdaysMask,
    reminderTime = reminderMinuteOfDay?.let { LocalTime.ofSecondOfDay(it * 60L) },
    reminderSoundUri = reminderSoundUri,
    archived = archived,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
    isDeleted = isDeleted
)

fun Habit.toEntity(): HabitEntity = HabitEntity(
    id = id,
    syncId = syncId.ifBlank { UUID.randomUUID().toString() },
    title = title,
    colorArgb = colorArgb,
    iconKey = iconKey,
    frequencyType = frequencyType,
    weekdaysMask = weekdaysMask,
    reminderMinuteOfDay = reminderTime?.toSecondOfDay()?.div(60),
    reminderSoundUri = reminderSoundUri,
    archived = archived,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
    isDeleted = isDeleted
)

fun HabitLogEntity.toDomain(): HabitLog = HabitLog(
    id = id,
    syncId = syncId,
    habitId = habitId,
    habitSyncId = habitSyncId,
    date = LocalDate.ofEpochDay(dateEpochDay),
    completedAtEpochMs = completedAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
    isDeleted = isDeleted
)

fun HabitLog.toEntity(): HabitLogEntity = HabitLogEntity(
    id = id,
    syncId = syncId.ifBlank { UUID.randomUUID().toString() },
    habitId = habitId,
    habitSyncId = habitSyncId,
    dateEpochDay = date.toEpochDay(),
    completedAtEpochMs = completedAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
    isDeleted = isDeleted
)

fun HabitEntity.toSyncable(): SyncableHabit = SyncableHabit(
    syncId = syncId,
    title = title,
    colorArgb = colorArgb,
    iconKey = iconKey,
    frequencyType = frequencyType,
    weekdaysMask = weekdaysMask,
    reminderMinuteOfDay = reminderMinuteOfDay,
    reminderSoundUri = reminderSoundUri,
    archived = archived,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
    isDeleted = isDeleted,
    localId = id
)

fun SyncableHabit.toEntity(): HabitEntity = HabitEntity(
    id = localId,
    syncId = syncId,
    title = title,
    colorArgb = colorArgb,
    iconKey = iconKey,
    frequencyType = frequencyType,
    weekdaysMask = weekdaysMask,
    reminderMinuteOfDay = reminderMinuteOfDay,
    reminderSoundUri = reminderSoundUri,
    archived = archived,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
    isDeleted = isDeleted
)

fun HabitLogEntity.toSyncable(): SyncableLog = SyncableLog(
    syncId = syncId,
    habitSyncId = habitSyncId,
    dateEpochDay = dateEpochDay,
    completedAtEpochMs = completedAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
    isDeleted = isDeleted,
    localId = id,
    localHabitId = habitId
)

fun SyncableLog.toEntity(habitId: Long): HabitLogEntity = HabitLogEntity(
    id = localId,
    syncId = syncId,
    habitId = habitId,
    habitSyncId = habitSyncId,
    dateEpochDay = dateEpochDay,
    completedAtEpochMs = completedAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
    isDeleted = isDeleted
)
