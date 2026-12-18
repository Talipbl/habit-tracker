package com.talipblnd.habittracker.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.talipblnd.habittracker.data.preferences.SettingsRepository
import com.talipblnd.habittracker.data.repository.HabitRepository
import com.talipblnd.habittracker.domain.FirstDayOfWeek
import com.talipblnd.habittracker.domain.Habit
import com.talipblnd.habittracker.domain.HabitStats
import com.talipblnd.habittracker.domain.StreakMilestone
import com.talipblnd.habittracker.domain.StreakRescueCalculator
import com.talipblnd.habittracker.domain.nextLockedThreshold
import com.talipblnd.habittracker.domain.streakGoalFraction
import com.talipblnd.habittracker.domain.streakMilestones
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

data class HabitDetailUiState(
    val habit: Habit? = null,
    val stats: HabitStats = HabitStats(0, 0, 0f, 0f),
    val completedDates: Set<LocalDate> = emptySet(),
    val month: YearMonth = YearMonth.now(),
    val firstDayOfWeek: FirstDayOfWeek = FirstDayOfWeek.MONDAY,
    val milestones: List<StreakMilestone> = emptyList(),
    val nextStreakGoal: Int? = null,
    val streakGoalProgress: Float = 0f,
    val rescueGapDays: Int = 0
)

@HiltViewModel
class HabitDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    repository: HabitRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val habitId: Long = checkNotNull(savedStateHandle["habitId"])
    private val month = MutableStateFlow(YearMonth.now())

    val uiState: StateFlow<HabitDetailUiState> = combine(
        repository.observeHabitDetail(habitId),
        repository.observeHabitLogs(habitId),
        month,
        settingsRepository.settings
    ) { detail, logs, currentMonth, settings ->
        val habit = detail.first
        val stats = detail.second
        val milestones = habit?.let { streakMilestones(stats.longestStreak) }.orEmpty()
        val nextGoal = nextLockedThreshold(milestones)
        val rescueGap = habit?.let {
            StreakRescueCalculator.offer(it, logs, LocalDate.now())?.cost ?: 0
        } ?: 0
        HabitDetailUiState(
            habit = habit,
            stats = stats,
            completedDates = logs,
            month = currentMonth,
            firstDayOfWeek = settings.firstDayOfWeek,
            milestones = milestones,
            nextStreakGoal = nextGoal,
            streakGoalProgress = if (habit == null) 0f else streakGoalFraction(stats.currentStreak, nextGoal),
            rescueGapDays = rescueGap
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HabitDetailUiState())

    fun previousMonth() = month.update { it.minusMonths(1) }
    fun nextMonth() = month.update { it.plusMonths(1) }
}
