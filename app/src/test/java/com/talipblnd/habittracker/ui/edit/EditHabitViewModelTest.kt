package com.talipblnd.habittracker.ui.edit

import androidx.lifecycle.SavedStateHandle
import com.talipblnd.habittracker.data.FakeHabitDao
import com.talipblnd.habittracker.data.MemoryGameDifficultyStore
import com.talipblnd.habittracker.data.MemoryTokenWallet
import com.talipblnd.habittracker.data.MemoryTrophyUnlockStore
import com.talipblnd.habittracker.data.repository.HabitRepository
import com.talipblnd.habittracker.data.sync.SyncRequester
import com.talipblnd.habittracker.domain.FrequencyType
import com.talipblnd.habittracker.domain.Habit
import com.talipblnd.habittracker.domain.WeekdayMask
import com.talipblnd.habittracker.notifications.HabitReminderScheduler
import com.talipblnd.habittracker.notifications.ReminderPermissionChecker
import com.talipblnd.habittracker.notifications.ReminderPermissionStep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalTime
import javax.inject.Provider

@OptIn(ExperimentalCoroutinesApi::class)
class EditHabitViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var dao: FakeHabitDao
    private lateinit var repository: HabitRepository
    private lateinit var scheduler: FakeHabitReminderScheduler

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        dao = FakeHabitDao()
        repository = HabitRepository(
            dao = dao,
            trophyStore = MemoryTrophyUnlockStore(),
            tokenWallet = MemoryTokenWallet(),
            gameDifficultyStore = MemoryGameDifficultyStore(),
            syncRequester = Provider { SyncRequester { } }
        )
        scheduler = FakeHabitReminderScheduler()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        habitId: Long = -1L,
        permissionStep: ReminderPermissionStep = ReminderPermissionStep.Ready
    ): EditHabitViewModel {
        val handle = if (habitId > 0L) {
            SavedStateHandle(mapOf("habitId" to habitId))
        } else {
            SavedStateHandle()
        }
        return EditHabitViewModel(
            savedStateHandle = handle,
            repository = repository,
            reminderScheduler = scheduler,
            permissionChecker = ReminderPermissionChecker { permissionStep }
        )
    }

    @Test
    fun save_withReminderEnabledAndMissingNotificationPermission_clearsReminderAndSkipsSchedule() =
        runTest(testDispatcher) {
            val viewModel = createViewModel(
                permissionStep = ReminderPermissionStep.RequestNotifications
            )
            viewModel.onTitleChange("Su iç")
            viewModel.onReminderEnabled(true)

            viewModel.save(reminderHour = 8, reminderMinute = 30)

            assertTrue(viewModel.uiState.value.saved)
            assertFalse(viewModel.uiState.value.reminderEnabled)
            val saved = repository.observeAllHabits().first().single()
            assertEquals("Su iç", saved.title)
            assertNull(saved.reminderTime)
            assertTrue(scheduler.scheduled.isEmpty())
            assertEquals(listOf(saved.id), scheduler.cancelled)
        }

    @Test
    fun save_withReminderEnabledAndMissingExactAlarmPermission_clearsReminderAndSkipsSchedule() =
        runTest(testDispatcher) {
            val viewModel = createViewModel(
                permissionStep = ReminderPermissionStep.RequestExactAlarm
            )
            viewModel.onTitleChange("Kitap oku")
            viewModel.onReminderEnabled(true)

            viewModel.save(reminderHour = 21, reminderMinute = 15)

            assertTrue(viewModel.uiState.value.saved)
            assertFalse(viewModel.uiState.value.reminderEnabled)
            val saved = repository.observeAllHabits().first().single()
            assertNull(saved.reminderTime)
            assertTrue(scheduler.scheduled.isEmpty())
        }

    @Test
    fun save_withReminderEnabledAndPermissionsReady_savesReminderAndSchedules() =
        runTest(testDispatcher) {
            val viewModel = createViewModel(
                permissionStep = ReminderPermissionStep.Ready
            )
            viewModel.onTitleChange("Yürüyüş")
            viewModel.onReminderEnabled(true)

            viewModel.save(reminderHour = 7, reminderMinute = 45)

            assertTrue(viewModel.uiState.value.saved)
            val saved = repository.observeAllHabits().first().single()
            assertEquals(LocalTime.of(7, 45), saved.reminderTime)
            assertEquals(1, scheduler.scheduled.size)
            assertEquals(saved.id, scheduler.scheduled.single().id)
            assertEquals(LocalTime.of(7, 45), scheduler.scheduled.single().reminderTime)
        }

    @Test
    fun save_editingExistingHabitWithReminder_whenPermissionsRevoked_disablesReminderAndCancelsAlarm() =
        runTest(testDispatcher) {
            val existingId = repository.upsertHabit(
                Habit(
                    id = 0L,
                    title = "Meditasyon",
                    colorArgb = 0xFF112233,
                    iconKey = "check",
                    frequencyType = FrequencyType.DAILY,
                    weekdaysMask = WeekdayMask.allDays,
                    reminderTime = LocalTime.of(9, 0),
                    archived = false,
                    createdAtEpochMs = 1L
                )
            ).id

            val viewModel = createViewModel(
                habitId = existingId,
                permissionStep = ReminderPermissionStep.RequestNotifications
            )
            assertTrue(viewModel.uiState.value.reminderEnabled)

            viewModel.save(reminderHour = 9, reminderMinute = 0)

            assertTrue(viewModel.uiState.value.saved)
            val updated = repository.getHabit(existingId)!!
            assertNull(updated.reminderTime)
            assertEquals(listOf(existingId), scheduler.cancelled)
            assertTrue(scheduler.scheduled.isEmpty())
        }

    @Test
    fun save_withReminderDisabled_doesNotScheduleEvenWhenReady() = runTest(testDispatcher) {
        val viewModel = createViewModel(
            permissionStep = ReminderPermissionStep.Ready
        )
        viewModel.onTitleChange("Esne")
        viewModel.onReminderEnabled(false)

        viewModel.save(reminderHour = 9, reminderMinute = 0)

        assertTrue(viewModel.uiState.value.saved)
        val saved = repository.observeAllHabits().first().single()
        assertNull(saved.reminderTime)
        assertTrue(scheduler.scheduled.isEmpty())
    }

    private class FakeHabitReminderScheduler : HabitReminderScheduler {
        val scheduled = mutableListOf<Habit>()
        val cancelled = mutableListOf<Long>()

        override fun schedule(habit: Habit) {
            scheduled += habit
        }

        override fun cancel(habitId: Long) {
            cancelled += habitId
        }
    }
}
