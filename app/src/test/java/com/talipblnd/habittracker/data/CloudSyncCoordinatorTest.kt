package com.talipblnd.habittracker.data

import com.talipblnd.habittracker.data.auth.AuthUser
import com.talipblnd.habittracker.data.local.HabitEntity
import com.talipblnd.habittracker.data.sync.CloudSyncCoordinator
import com.talipblnd.habittracker.data.sync.PrefsSyncPort
import com.talipblnd.habittracker.data.sync.SyncStatus
import com.talipblnd.habittracker.domain.FrequencyType
import com.talipblnd.habittracker.domain.SyncableHabit
import com.talipblnd.habittracker.domain.SyncablePrefs
import com.talipblnd.habittracker.domain.WeekdayMask
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CloudSyncCoordinatorTest {

    private class MemoryPrefsPort : PrefsSyncPort {
        var local = SyncablePrefs(
            themeMode = "SYSTEM",
            firstDayOfWeek = "MONDAY",
            streakEveningEnabled = true,
            streakEveningMinuteOfDay = 21 * 60,
            unlockedTrophies = emptySet(),
            tokenBalance = 0,
            gameTierMonth = null,
            gameTier = null,
            updatedAtEpochMs = 1L
        )
        var applied: SyncablePrefs? = null

        override suspend fun readLocal(updatedAtEpochMs: Long): SyncablePrefs =
            local.copy(updatedAtEpochMs = updatedAtEpochMs)

        override suspend fun applyMerged(prefs: SyncablePrefs) {
            applied = prefs
            local = prefs
        }
    }

    @Test
    fun reconcile_uploadsLocalWhenRemoteEmpty() = runTest {
        val auth = FakeAuthRepository().apply {
            setUser(AuthUser("uid-1", "a@b.c", "A", null))
        }
        val dao = FakeHabitDao()
        dao.upsertHabit(
            HabitEntity(
                syncId = "sync-h1",
                title = "Walk",
                colorArgb = 1L,
                iconKey = "check",
                frequencyType = FrequencyType.DAILY,
                weekdaysMask = WeekdayMask.allDays,
                reminderMinuteOfDay = null,
                archived = false,
                createdAtEpochMs = 10L,
                updatedAtEpochMs = 10L
            )
        )
        val remote = MemoryRemoteDataStore()
        val prefs = MemoryPrefsPort()
        val coordinator = CloudSyncCoordinator(auth, dao, remote, prefs)

        coordinator.reconcile()

        assertTrue(coordinator.status.value is SyncStatus.Success)
        assertEquals("Walk", remote.habits["uid-1"]?.get("sync-h1")?.title)
        assertEquals("SYSTEM", remote.prefs["uid-1"]?.themeMode)
    }

    @Test
    fun reconcile_appliesNewerRemoteHabit() = runTest {
        val auth = FakeAuthRepository().apply {
            setUser(AuthUser("uid-1", "a@b.c", "A", null))
        }
        val dao = FakeHabitDao()
        dao.upsertHabit(
            HabitEntity(
                syncId = "sync-h1",
                title = "Local",
                colorArgb = 1L,
                iconKey = "check",
                frequencyType = FrequencyType.DAILY,
                weekdaysMask = WeekdayMask.allDays,
                reminderMinuteOfDay = null,
                archived = false,
                createdAtEpochMs = 10L,
                updatedAtEpochMs = 5L
            )
        )
        val remote = MemoryRemoteDataStore()
        remote.habits["uid-1"] = mutableMapOf(
            "sync-h1" to SyncableHabit(
                syncId = "sync-h1",
                title = "Remote",
                colorArgb = 2L,
                iconKey = "walk",
                frequencyType = FrequencyType.DAILY,
                weekdaysMask = WeekdayMask.allDays,
                reminderMinuteOfDay = null,
                reminderSoundUri = null,
                archived = false,
                createdAtEpochMs = 10L,
                updatedAtEpochMs = 50L,
                isDeleted = false
            )
        )
        val prefs = MemoryPrefsPort()
        val coordinator = CloudSyncCoordinator(auth, dao, remote, prefs)

        coordinator.reconcile()

        assertEquals("Remote", dao.getHabitBySyncId("sync-h1")?.title)
    }

    @Test
    fun reconcile_noopWhenSignedOut() = runTest {
        val auth = FakeAuthRepository()
        val dao = FakeHabitDao()
        val remote = MemoryRemoteDataStore()
        val coordinator = CloudSyncCoordinator(auth, dao, remote, MemoryPrefsPort())
        coordinator.reconcile()
        assertTrue(remote.habits.isEmpty())
        assertEquals(SyncStatus.Idle, coordinator.status.value)
    }
}
