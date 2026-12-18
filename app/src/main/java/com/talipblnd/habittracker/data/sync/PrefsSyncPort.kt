package com.talipblnd.habittracker.data.sync

import com.talipblnd.habittracker.domain.SyncablePrefs

interface PrefsSyncPort {
    suspend fun readLocal(updatedAtEpochMs: Long = System.currentTimeMillis()): SyncablePrefs
    suspend fun applyMerged(prefs: SyncablePrefs)
}
