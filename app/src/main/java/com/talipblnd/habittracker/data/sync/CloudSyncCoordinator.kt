package com.talipblnd.habittracker.data.sync

import com.talipblnd.habittracker.data.auth.AuthRepository
import com.talipblnd.habittracker.data.local.HabitDao
import com.talipblnd.habittracker.data.local.toEntity
import com.talipblnd.habittracker.data.local.toSyncable
import com.talipblnd.habittracker.domain.SyncMerger
import com.talipblnd.habittracker.domain.SyncableHabit
import com.talipblnd.habittracker.domain.SyncableLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CloudSyncCoordinator @Inject constructor(
    private val authRepository: AuthRepository,
    private val dao: HabitDao,
    private val remote: RemoteDataStore,
    private val prefsBridge: PrefsSyncPort
) : CloudSyncGateway {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutex = Mutex()

    private val _status = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    override val status: StateFlow<SyncStatus> = _status.asStateFlow()

    init {
        scope.launch {
            authRepository.observeUser()
                .map { it?.uid }
                .distinctUntilChanged()
                .collect { uid ->
                    if (uid != null) reconcile()
                }
        }
    }

    override fun requestSync() {
        scope.launch { reconcile() }
    }

    override suspend fun reconcile() {
        val user = authRepository.currentUser() ?: return
        mutex.withLock {
            _status.value = SyncStatus.Syncing
            runCatching {
                val localHabits = dao.getAllHabitsForSync().map { it.toSyncable() }
                val localLogs = dao.getAllLogsForSync().map { it.toSyncable() }
                val localPrefs = prefsBridge.readLocal()

                val remoteHabits = remote.fetchHabits(user.uid)
                val remoteLogs = remote.fetchLogs(user.uid)
                val remotePrefs = remote.fetchPrefs(user.uid)

                val merged = SyncMerger.merge(
                    localHabits = localHabits,
                    remoteHabits = remoteHabits,
                    localLogs = localLogs,
                    remoteLogs = remoteLogs,
                    localPrefs = localPrefs,
                    remotePrefs = remotePrefs
                )

                applyHabits(merged.habits)
                applyLogs(merged.logs, merged.habits)
                merged.prefs?.let { prefsBridge.applyMerged(it) }

                remote.upsertHabits(user.uid, merged.habits)
                remote.upsertLogs(user.uid, merged.logs)
                merged.prefs?.let { remote.upsertPrefs(user.uid, it) }

                _status.value = SyncStatus.Success(System.currentTimeMillis())
            }.onFailure { error ->
                _status.value = SyncStatus.Error(error.message ?: "Sync failed")
            }
        }
    }

    private suspend fun applyHabits(habits: List<SyncableHabit>) {
        habits.forEach { syncable ->
            val existing = dao.getHabitBySyncId(syncable.syncId)
            val entity = syncable.toEntity().copy(id = existing?.id ?: 0L)
            dao.upsertHabit(entity)
        }
    }

    private suspend fun applyLogs(logs: List<SyncableLog>, habits: List<SyncableHabit>) {
        val habitIdBySync = buildMap {
            habits.forEach { habit ->
                val local = dao.getHabitBySyncId(habit.syncId)
                if (local != null) put(habit.syncId, local.id)
            }
            dao.getAllHabitsForSync().forEach { put(it.syncId, it.id) }
        }
        logs.forEach { syncable ->
            val habitId = habitIdBySync[syncable.habitSyncId] ?: return@forEach
            val existing = dao.getLogIncludingDeleted(habitId, syncable.dateEpochDay)
            dao.upsertLog(syncable.toEntity(habitId).copy(id = existing?.id ?: 0L))
        }
    }
}
