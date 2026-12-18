package com.talipblnd.habittracker.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.talipblnd.habittracker.data.repository.HabitRepository
import com.talipblnd.habittracker.domain.HabitWithStatus
import com.talipblnd.habittracker.domain.TrophyAnnouncer
import com.talipblnd.habittracker.domain.TrophyUnlock
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class TodayViewModel @Inject constructor(
    private val repository: HabitRepository
) : ViewModel() {

    val habits: StateFlow<List<HabitWithStatus>> =
        repository.observeTodayWithStreaks(LocalDate.now())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _trophyUnlock = MutableSharedFlow<TrophyUnlock>(extraBufferCapacity = 1)
    val trophyUnlock: SharedFlow<TrophyUnlock> = _trophyUnlock.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.refreshTrophies(LocalDate.now())
        }
    }

    fun toggle(habitId: Long, currentlyCompleted: Boolean) {
        viewModelScope.launch {
            val newly = repository.setCompleted(habitId, LocalDate.now(), !currentlyCompleted)
            TrophyAnnouncer.focus(newly)?.let { _trophyUnlock.emit(it) }
        }
    }
}
