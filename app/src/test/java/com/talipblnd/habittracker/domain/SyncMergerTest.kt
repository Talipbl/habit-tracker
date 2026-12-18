package com.talipblnd.habittracker.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncMergerTest {

    private fun habit(
        syncId: String,
        title: String = "H",
        updatedAt: Long,
        deleted: Boolean = false,
        localId: Long = 0L
    ) = SyncableHabit(
        syncId = syncId,
        title = title,
        colorArgb = 1L,
        iconKey = "check",
        frequencyType = FrequencyType.DAILY,
        weekdaysMask = WeekdayMask.allDays,
        reminderMinuteOfDay = null,
        reminderSoundUri = null,
        archived = false,
        createdAtEpochMs = 1L,
        updatedAtEpochMs = updatedAt,
        isDeleted = deleted,
        localId = localId
    )

    private fun log(
        syncId: String,
        habitSyncId: String,
        day: Long,
        updatedAt: Long,
        deleted: Boolean = false
    ) = SyncableLog(
        syncId = syncId,
        habitSyncId = habitSyncId,
        dateEpochDay = day,
        completedAtEpochMs = updatedAt,
        updatedAtEpochMs = updatedAt,
        isDeleted = deleted
    )

    private fun prefs(updatedAt: Long, theme: String = "SYSTEM") = SyncablePrefs(
        themeMode = theme,
        firstDayOfWeek = "MONDAY",
        streakEveningEnabled = true,
        streakEveningMinuteOfDay = 21 * 60,
        unlockedTrophies = emptySet(),
        tokenBalance = 0,
        gameTierMonth = null,
        gameTier = null,
        updatedAtEpochMs = updatedAt
    )

    @Test
    fun emptyRemote_keepsAllLocal() {
        val local = listOf(habit("a", title = "Local", updatedAt = 10, localId = 1))
        val merged = SyncMerger.mergeHabits(local, emptyList())
        assertEquals(1, merged.size)
        assertEquals("Local", merged[0].title)
        assertEquals(1L, merged[0].localId)
    }

    @Test
    fun emptyLocal_keepsAllRemote() {
        val remote = listOf(habit("a", title = "Cloud", updatedAt = 10))
        val merged = SyncMerger.mergeHabits(emptyList(), remote)
        assertEquals("Cloud", merged.single().title)
    }

    @Test
    fun lww_prefersNewerHabit() {
        val local = listOf(habit("a", title = "Old", updatedAt = 5))
        val remote = listOf(habit("a", title = "New", updatedAt = 9))
        assertEquals("New", SyncMerger.mergeHabits(local, remote).single().title)

        val localNewer = listOf(habit("a", title = "LocalNew", updatedAt = 20))
        val remoteOlder = listOf(habit("a", title = "RemoteOld", updatedAt = 2))
        assertEquals("LocalNew", SyncMerger.mergeHabits(localNewer, remoteOlder).single().title)
    }

    @Test
    fun softDelete_winsOnTimestampTie() {
        val local = listOf(habit("a", title = "Alive", updatedAt = 10, deleted = false))
        val remote = listOf(habit("a", title = "Gone", updatedAt = 10, deleted = true))
        val merged = SyncMerger.mergeHabits(local, remote).single()
        assertTrue(merged.isDeleted)
    }

    @Test
    fun logs_mergeByHabitAndDay_evenWithDifferentSyncIds() {
        val local = listOf(log("l1", "h1", day = 100, updatedAt = 5, deleted = false))
        val remote = listOf(log("r1", "h1", day = 100, updatedAt = 8, deleted = false))
        val merged = SyncMerger.mergeLogs(local, remote)
        assertEquals(1, merged.size)
        assertEquals("r1", merged[0].syncId)
        assertEquals(8L, merged[0].updatedAtEpochMs)
    }

    @Test
    fun logs_softDelete_winsOnTie() {
        val local = listOf(log("l1", "h1", day = 1, updatedAt = 3, deleted = true))
        val remote = listOf(log("r1", "h1", day = 1, updatedAt = 3, deleted = false))
        assertTrue(SyncMerger.mergeLogs(local, remote).single().isDeleted)
    }

    @Test
    fun prefs_nullSides() {
        assertNull(SyncMerger.mergePrefs(null, null))
        assertEquals("DARK", SyncMerger.mergePrefs(null, prefs(1, "DARK"))!!.themeMode)
        assertEquals("LIGHT", SyncMerger.mergePrefs(prefs(1, "LIGHT"), null)!!.themeMode)
    }

    @Test
    fun prefs_lww() {
        val merged = SyncMerger.mergePrefs(prefs(5, "LIGHT"), prefs(9, "DARK"))
        assertEquals("DARK", merged!!.themeMode)
        assertFalse(SyncMerger.mergePrefs(prefs(10, "LIGHT"), prefs(9, "DARK"))!!.themeMode == "DARK")
    }

    @Test
    fun fullMerge_combinesAllCollections() {
        val result = SyncMerger.merge(
            localHabits = listOf(habit("h1", title = "A", updatedAt = 1)),
            remoteHabits = listOf(habit("h2", title = "B", updatedAt = 2)),
            localLogs = listOf(log("l1", "h1", 1, 1)),
            remoteLogs = listOf(log("l2", "h2", 2, 2)),
            localPrefs = prefs(1, "LIGHT"),
            remotePrefs = prefs(2, "DARK")
        )
        assertEquals(2, result.habits.size)
        assertEquals(2, result.logs.size)
        assertEquals("DARK", result.prefs!!.themeMode)
    }
}
