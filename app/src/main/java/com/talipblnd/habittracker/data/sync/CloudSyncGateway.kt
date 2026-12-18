package com.talipblnd.habittracker.data.sync

import kotlinx.coroutines.flow.StateFlow

interface CloudSyncGateway : SyncRequester {
    val status: StateFlow<SyncStatus>
    suspend fun reconcile()
}
