package com.talipblnd.habittracker.ui.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.talipblnd.habittracker.data.repository.HabitRepository
import com.talipblnd.habittracker.domain.Habit
import com.talipblnd.habittracker.notifications.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HabitsViewModel @Inject constructor(
    private val repository: HabitRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    val active: StateFlow<List<Habit>> =
        repository.observeActiveHabits()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val archived: StateFlow<List<Habit>> =
        repository.observeArchivedHabits()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun archive(id: Long) {
        viewModelScope.launch {
            repository.setArchived(id, true)
            reminderScheduler.cancel(id)
        }
    }

    fun unarchive(id: Long) {
        viewModelScope.launch {
            repository.setArchived(id, false)
            repository.getHabit(id)?.let { reminderScheduler.schedule(it) }
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            reminderScheduler.cancelAndRemoveChannel(id)
            repository.deleteHabit(id)
        }
    }
}
