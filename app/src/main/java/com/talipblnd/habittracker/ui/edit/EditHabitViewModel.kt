package com.talipblnd.habittracker.ui.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.talipblnd.habittracker.data.repository.HabitRepository
import com.talipblnd.habittracker.domain.FrequencyType
import com.talipblnd.habittracker.domain.Habit
import com.talipblnd.habittracker.domain.HabitColors
import com.talipblnd.habittracker.domain.HabitIcons
import com.talipblnd.habittracker.domain.TrophyAnnouncer
import com.talipblnd.habittracker.domain.TrophyUnlock
import com.talipblnd.habittracker.domain.WeekdayMask
import com.talipblnd.habittracker.notifications.HabitReminderScheduler
import com.talipblnd.habittracker.notifications.ReminderPermissionChecker
import com.talipblnd.habittracker.notifications.isReady
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalTime
import javax.inject.Inject

data class EditHabitUiState(
    val habitId: Long? = null,
    val title: String = "",
    val colorArgb: Long = HabitColors.palette.first(),
    val iconKey: String = HabitIcons.keys.first(),
    val frequencyType: FrequencyType = FrequencyType.DAILY,
    val weekdaysMask: Int = WeekdayMask.allDays,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0,
    val reminderSoundUri: String? = null,
    val titleError: Boolean = false,
    val daysError: Boolean = false,
    val isLoading: Boolean = true,
    val saved: Boolean = false,
    val announcement: TrophyUnlock? = null
)

@HiltViewModel
class EditHabitViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: HabitRepository,
    private val reminderScheduler: HabitReminderScheduler,
    private val permissionChecker: ReminderPermissionChecker
) : ViewModel() {

    private val rawId: Long = savedStateHandle["habitId"] ?: -1L
    private val _uiState = MutableStateFlow(EditHabitUiState())
    val uiState: StateFlow<EditHabitUiState> = _uiState.asStateFlow()

    init {
        if (rawId > 0) {
            viewModelScope.launch {
                val habit = repository.getHabit(rawId)
                if (habit != null) {
                    _uiState.value = EditHabitUiState(
                        habitId = habit.id,
                        title = habit.title,
                        colorArgb = habit.colorArgb,
                        iconKey = habit.iconKey,
                        frequencyType = habit.frequencyType,
                        weekdaysMask = habit.weekdaysMask,
                        reminderEnabled = habit.reminderTime != null,
                        reminderHour = habit.reminderTime?.hour ?: 9,
                        reminderMinute = habit.reminderTime?.minute ?: 0,
                        reminderSoundUri = habit.reminderSoundUri,
                        isLoading = false
                    )
                } else {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
        } else {
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun onTitleChange(value: String) = _uiState.update { it.copy(title = value, titleError = false) }
    fun onColorChange(value: Long) = _uiState.update { it.copy(colorArgb = value) }
    fun onIconChange(value: String) = _uiState.update { it.copy(iconKey = value) }
    fun onFrequencyChange(type: FrequencyType) = _uiState.update { it.copy(frequencyType = type, daysError = false) }
    fun onToggleDay(day: DayOfWeek) = _uiState.update {
        it.copy(weekdaysMask = WeekdayMask.toggle(it.weekdaysMask, day), daysError = false)
    }
    fun onReminderEnabled(enabled: Boolean) = _uiState.update { it.copy(reminderEnabled = enabled) }
    fun onReminderTime(hour: Int, minute: Int) =
        _uiState.update { it.copy(reminderHour = hour, reminderMinute = minute) }
    fun onReminderSoundUri(uri: String?) =
        _uiState.update { it.copy(reminderSoundUri = uri) }

    fun save(reminderHour: Int, reminderMinute: Int) {
        val state = _uiState.value
        val title = state.title.trim()
        var error = false
        if (title.isEmpty()) {
            _uiState.update { it.copy(titleError = true) }
            error = true
        }
        if (state.frequencyType == FrequencyType.WEEKLY_CUSTOM && state.weekdaysMask == 0) {
            _uiState.update { it.copy(daysError = true) }
            error = true
        }
        if (error) return

        viewModelScope.launch {
            val canScheduleReminder = state.reminderEnabled && permissionChecker.isReady()
            val reminder = if (canScheduleReminder) {
                LocalTime.of(reminderHour, reminderMinute)
            } else null
            val existing = state.habitId?.let { repository.getHabit(it) }
            val habit = Habit(
                id = state.habitId ?: 0L,
                syncId = existing?.syncId.orEmpty(),
                title = title,
                colorArgb = state.colorArgb,
                iconKey = state.iconKey,
                frequencyType = state.frequencyType,
                weekdaysMask = if (state.frequencyType == FrequencyType.DAILY) {
                    WeekdayMask.allDays
                } else state.weekdaysMask,
                reminderTime = reminder,
                reminderSoundUri = state.reminderSoundUri,
                archived = existing?.archived ?: false,
                createdAtEpochMs = existing?.createdAtEpochMs ?: System.currentTimeMillis()
            )
            val savedHabit = repository.upsertHabit(habit)
            val id = savedHabit.id
            val saved = habit.copy(id = if (habit.id == 0L) id else habit.id)
            reminderScheduler.cancel(saved.id)
            if (saved.reminderTime != null) {
                reminderScheduler.schedule(saved)
            }
            _uiState.update {
                it.copy(
                    reminderEnabled = canScheduleReminder,
                    saved = true,
                    announcement = TrophyAnnouncer.focus(savedHabit.newTrophies)
                )
            }
        }
    }
}
