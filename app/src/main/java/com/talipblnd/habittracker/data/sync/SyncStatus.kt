package com.talipblnd.habittracker.data.sync

sealed class SyncStatus {
    data object Idle : SyncStatus()
    data object Syncing : SyncStatus()
    data class Success(val atEpochMs: Long) : SyncStatus()
    data class Error(val message: String) : SyncStatus()
}
