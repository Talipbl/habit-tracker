package com.talipblnd.habittracker.data.sync

import com.talipblnd.habittracker.domain.SyncableHabit
import com.talipblnd.habittracker.domain.SyncableLog
import com.talipblnd.habittracker.domain.SyncablePrefs

interface RemoteDataStore {
    suspend fun fetchHabits(uid: String): List<SyncableHabit>
    suspend fun fetchLogs(uid: String): List<SyncableLog>
    suspend fun fetchPrefs(uid: String): SyncablePrefs?
    suspend fun upsertHabits(uid: String, habits: List<SyncableHabit>)
    suspend fun upsertLogs(uid: String, logs: List<SyncableLog>)
    suspend fun upsertPrefs(uid: String, prefs: SyncablePrefs)
}
