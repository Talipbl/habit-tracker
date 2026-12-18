package com.talipblnd.habittracker.data

import com.talipblnd.habittracker.data.sync.CloudSyncGateway
import com.talipblnd.habittracker.data.sync.SyncStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeCloudSyncGateway : CloudSyncGateway {
    private val _status = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    override val status: StateFlow<SyncStatus> = _status.asStateFlow()

    var reconcileCalls: Int = 0
        private set

    var requestSyncCalls: Int = 0
        private set

    override suspend fun reconcile() {
        reconcileCalls++
    }

    override fun requestSync() {
        requestSyncCalls++
    }
}
