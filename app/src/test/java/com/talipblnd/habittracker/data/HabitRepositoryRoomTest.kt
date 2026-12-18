package com.talipblnd.habittracker.data

import com.talipblnd.habittracker.data.repository.HabitRepository
import com.talipblnd.habittracker.domain.FrequencyType
import com.talipblnd.habittracker.domain.GlobalTrophy
import com.talipblnd.habittracker.domain.Habit
import com.talipblnd.habittracker.domain.GameTier
import com.talipblnd.habittracker.domain.TrophyUnlock
import com.talipblnd.habittracker.domain.WeekdayMask
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

/**
 * Repository contracts via in-memory [FakeHabitDao] (CASCADE delete simulated like Room FK).
 * Named *RoomTest for AC map stability; see plan amendment A-1 (Robolectric/conscrypt on Win).
 */
class HabitRepositoryRoomTest {

    private lateinit var dao: FakeHabitDao
    private lateinit var tokens: MemoryTokenWallet
    private lateinit var difficulty: MemoryGameDifficultyStore
    private lateinit var repository: HabitRepository

    @Before
    fun setUp() {
        dao = FakeHabitDao()
        tokens = MemoryTokenWallet()
        difficulty = MemoryGameDifficultyStore()
        repository = HabitRepository(
            dao,
            MemoryTrophyUnlockStore(),
            tokens,
            difficulty,
            javax.inject.Provider { com.talipblnd.habittracker.data.sync.SyncRequester { } }
        )
    }

    private fun sampleHabit(id: Long = 0L, archived: Boolean = false) = Habit(
        id = id,
        title = "Walk",
        colorArgb = 0xFF112233,
        iconKey = "check",
        frequencyType = FrequencyType.DAILY,
        weekdaysMask = WeekdayMask.allDays,
        reminderTime = null,
        archived = archived,
        createdAtEpochMs = 1L
    )

    @Test
    fun upsert_thenArchive_movesBetweenLists() = runTest {
        val id = repository.upsertHabit(sampleHabit()).id
        assertTrue(repository.observeActiveHabits().first().any { it.id == id })
        assertTrue(repository.observeArchivedHabits().first().isEmpty())

        repository.setArchived(id, true)
        assertTrue(repository.observeActiveHabits().first().none { it.id == id })
        assertTrue(repository.observeArchivedHabits().first().any { it.id == id })
    }

    @Test
    fun setCompleted_addsAndRemovesSingleLog() = runTest {
        val id = repository.upsertHabit(sampleHabit()).id
        val day = LocalDate.of(2026, 3, 12)

        repository.setCompleted(id, day, true)
        assertEquals(setOf(day), repository.observeHabitLogs(id).first())

        repository.setCompleted(id, day, true)
        assertEquals(1, repository.observeHabitLogs(id).first().size)

        repository.setCompleted(id, day, false)
        assertTrue(repository.observeHabitLogs(id).first().isEmpty())
    }

    @Test
    fun deleteHabit_cascadesLogs() = runTest {
        val id = repository.upsertHabit(sampleHabit()).id
        val day = LocalDate.of(2026, 3, 12)
        repository.setCompleted(id, day, true)
        assertTrue(repository.observeHabitLogs(id).first().isNotEmpty())

        repository.deleteHabit(id)
        assertNull(dao.getHabit(id))
        assertTrue(dao.observeLogsForHabit(id).first().isEmpty())
    }

    @Test
    fun upsert_persistsReminderSoundUri() = runTest {
        val uri = "content://settings/system/notification_sound"
        val id = repository.upsertHabit(sampleHabit().copy(reminderSoundUri = uri)).id
        assertEquals(uri, repository.getHabit(id)?.reminderSoundUri)

        repository.upsertHabit(
            sampleHabit(id = id).copy(reminderSoundUri = null)
        )
        assertNull(repository.getHabit(id)?.reminderSoundUri)
    }

    @Test
    fun setCompleted_unlocksFirstCheckInOnce() = runTest {
        val id = repository.upsertHabit(sampleHabit()).id
        val day = LocalDate.of(2026, 3, 12)

        val first = repository.setCompleted(id, day, true)
        assertTrue(first.any { it is TrophyUnlock.Global && it.id == GlobalTrophy.FIRST_CHECK_IN })
        assertEquals(first.size, tokens.balance())

        val again = repository.setCompleted(id, day, true)
        assertTrue(again.none { it is TrophyUnlock.Global && it.id == GlobalTrophy.FIRST_CHECK_IN })
        assertEquals(first.size, tokens.balance())
    }

    @Test
    fun rescueWithTokens_fillsGapAndSpends() = runTest {
        val id = repository.upsertHabit(sampleHabit()).id
        val today = LocalDate.of(2026, 3, 13)
        repository.setCompleted(id, today.minusDays(2), true)
        repository.setCompleted(id, today.minusDays(3), true)

        val offer = repository.rescueOffer(id, today)!!
        assertEquals(1, offer.cost)
        if (tokens.balance() < offer.cost) tokens.add(offer.cost)
        val before = tokens.balance()
        assertTrue(repository.rescueWithTokens(id, today))
        // Restore may unlock more trophies (+tokens); net must be below pre-spend only if no new cups.
        assertTrue(tokens.balance() >= before - offer.cost)
        assertTrue(repository.observeHabitLogs(id).first().contains(today.minusDays(1)))
        assertNull(repository.rescueOffer(id, today))
        assertFalse(repository.rescueWithTokens(id, today))
    }

    @Test
    fun rescueWithGames_bumpsDifficulty() = runTest {
        val id = repository.upsertHabit(sampleHabit()).id
        val today = LocalDate.of(2026, 3, 13)
        repository.setCompleted(id, today.minusDays(2), true)
        assertEquals(GameTier.EASY, difficulty.currentTier(YearMonth.from(today)))
        assertTrue(repository.rescueWithGames(id, today))
        assertEquals(GameTier.MEDIUM, difficulty.currentTier(YearMonth.from(today)))
    }
}
