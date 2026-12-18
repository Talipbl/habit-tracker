package com.talipblnd.habittracker.ui.achievements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.talipblnd.habittracker.data.repository.HabitRepository
import com.talipblnd.habittracker.domain.GlobalTrophy
import com.talipblnd.habittracker.domain.TrophyEvaluator
import com.talipblnd.habittracker.domain.TrophySnapshot
import com.talipblnd.habittracker.domain.TrophyUnlock
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class GlobalTrophyStatus(
    val id: GlobalTrophy,
    val unlocked: Boolean
)

data class AchievementsUiState(
    val globals: List<GlobalTrophyStatus> = GlobalTrophy.entries.map { GlobalTrophyStatus(it, false) },
    val tokenBalance: Int = 0
)

@HiltViewModel
class AchievementsViewModel @Inject constructor(
    repository: HabitRepository
) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.refreshTrophies(LocalDate.now())
        }
    }

    val uiState: StateFlow<AchievementsUiState> = combine(
        repository.observeAllHabits(),
        repository.observeCompletedDatesByHabit(),
        repository.observeUnlockedTrophies(),
        repository.observeTokenBalance()
    ) { habits, dates, unlocked, tokens ->
        val today = LocalDate.now()
        val earned = TrophyEvaluator.earned(
            TrophySnapshot(habits, dates, today, unlocked)
        ).map { it.key }.toSet()
        AchievementsUiState(
            globals = GlobalTrophy.entries.map { id ->
                GlobalTrophyStatus(
                    id = id,
                    unlocked = TrophyUnlock.Global(id).key in unlocked ||
                        TrophyUnlock.Global(id).key in earned
                )
            },
            tokenBalance = tokens
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AchievementsUiState())
}
