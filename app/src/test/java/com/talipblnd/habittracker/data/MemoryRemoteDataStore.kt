package com.talipblnd.habittracker.data

import com.talipblnd.habittracker.data.sync.RemoteDataStore
import com.talipblnd.habittracker.domain.SyncableHabit
import com.talipblnd.habittracker.domain.SyncableLog
import com.talipblnd.habittracker.domain.SyncablePrefs

class MemoryRemoteDataStore : RemoteDataStore {
    val habits = mutableMapOf<String, MutableMap<String, SyncableHabit>>()
    val logs = mutableMapOf<String, MutableMap<String, SyncableLog>>()
    val prefs = mutableMapOf<String, SyncablePrefs>()

    override suspend fun fetchHabits(uid: String): List<SyncableHabit> =
        habits[uid]?.values?.toList().orEmpty()

    override suspend fun fetchLogs(uid: String): List<SyncableLog> =
        logs[uid]?.values?.toList().orEmpty()

    override suspend fun fetchPrefs(uid: String): SyncablePrefs? = prefs[uid]

    override suspend fun upsertHabits(uid: String, habits: List<SyncableHabit>) {
        val bucket = this.habits.getOrPut(uid) { mutableMapOf() }
        habits.forEach { bucket[it.syncId] = it }
    }

    override suspend fun upsertLogs(uid: String, logs: List<SyncableLog>) {
        val bucket = this.logs.getOrPut(uid) { mutableMapOf() }
        logs.forEach { bucket[it.syncId] = it }
    }

    override suspend fun upsertPrefs(uid: String, prefs: SyncablePrefs) {
        this.prefs[uid] = prefs
    }
}
