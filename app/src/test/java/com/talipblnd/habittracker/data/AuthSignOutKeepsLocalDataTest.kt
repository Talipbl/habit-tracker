package com.talipblnd.habittracker.data

import com.talipblnd.habittracker.data.auth.AuthUser
import com.talipblnd.habittracker.data.repository.HabitRepository
import com.talipblnd.habittracker.data.sync.SyncRequester
import com.talipblnd.habittracker.domain.FrequencyType
import com.talipblnd.habittracker.domain.Habit
import com.talipblnd.habittracker.domain.WeekdayMask
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AuthSignOutKeepsLocalDataTest {

    @Test
    fun signOut_doesNotDeleteLocalHabits() = runTest {
        val auth = FakeAuthRepository()
        val dao = FakeHabitDao()
        val repository = HabitRepository(
            dao,
            MemoryTrophyUnlockStore(),
            MemoryTokenWallet(),
            MemoryGameDifficultyStore(),
            javax.inject.Provider { SyncRequester { } }
        )
        val id = repository.upsertHabit(
            Habit(
                title = "Read",
                colorArgb = 1L,
                iconKey = "book",
                frequencyType = FrequencyType.DAILY,
                weekdaysMask = WeekdayMask.allDays,
                reminderTime = null,
                createdAtEpochMs = 1L
            )
        ).id

        auth.setUser(AuthUser("uid-1", "a@b.c", "A", null))
        auth.signOut()

        assertNull(auth.currentUser())
        assertNotNull(repository.getHabit(id))
    }
}
