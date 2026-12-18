package com.talipblnd.habittracker.domain

/**
 * Pure last-write-wins merger for cloud sync.
 * Soft-delete wins when [updatedAtEpochMs] ties.
 */
object SyncMerger {

    fun merge(
        localHabits: List<SyncableHabit>,
        remoteHabits: List<SyncableHabit>,
        localLogs: List<SyncableLog>,
        remoteLogs: List<SyncableLog>,
        localPrefs: SyncablePrefs?,
        remotePrefs: SyncablePrefs?
    ): SyncMergeResult = SyncMergeResult(
        habits = mergeHabits(localHabits, remoteHabits),
        logs = mergeLogs(localLogs, remoteLogs),
        prefs = mergePrefs(localPrefs, remotePrefs)
    )

    fun mergeHabits(
        local: List<SyncableHabit>,
        remote: List<SyncableHabit>
    ): List<SyncableHabit> {
        val byId = linkedMapOf<String, SyncableHabit>()
        (local + remote).forEach { item ->
            val existing = byId[item.syncId]
            byId[item.syncId] = if (existing == null) item else pickHabit(existing, item)
        }
        return byId.values.toList()
    }

    fun mergeLogs(
        local: List<SyncableLog>,
        remote: List<SyncableLog>
    ): List<SyncableLog> {
        val bySyncId = linkedMapOf<String, SyncableLog>()
        (local + remote).forEach { item ->
            val existing = bySyncId[item.syncId]
            bySyncId[item.syncId] = if (existing == null) item else pickLog(existing, item)
        }
        val byKey = linkedMapOf<String, SyncableLog>()
        bySyncId.values.forEach { item ->
            val key = "${item.habitSyncId}:${item.dateEpochDay}"
            val existing = byKey[key]
            byKey[key] = if (existing == null) item else pickLog(existing, item)
        }
        return byKey.values.toList()
    }

    fun mergePrefs(
        local: SyncablePrefs?,
        remote: SyncablePrefs?
    ): SyncablePrefs? = when {
        local == null -> remote
        remote == null -> local
        else -> pickPrefs(local, remote)
    }

    private fun pickHabit(a: SyncableHabit, b: SyncableHabit): SyncableHabit =
        when {
            a.updatedAtEpochMs > b.updatedAtEpochMs -> a
            b.updatedAtEpochMs > a.updatedAtEpochMs -> b
            a.isDeleted != b.isDeleted -> if (a.isDeleted) a else b
            else -> b
        }

    private fun pickLog(a: SyncableLog, b: SyncableLog): SyncableLog =
        when {
            a.updatedAtEpochMs > b.updatedAtEpochMs -> a
            b.updatedAtEpochMs > a.updatedAtEpochMs -> b
            a.isDeleted != b.isDeleted -> if (a.isDeleted) a else b
            else -> b
        }

    private fun pickPrefs(a: SyncablePrefs, b: SyncablePrefs): SyncablePrefs =
        if (a.updatedAtEpochMs >= b.updatedAtEpochMs) a else b
}
