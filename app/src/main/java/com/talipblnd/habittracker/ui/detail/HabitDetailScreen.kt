package com.talipblnd.habittracker.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.talipblnd.habittracker.R
import com.talipblnd.habittracker.domain.FirstDayOfWeek
import com.talipblnd.habittracker.domain.Habit
import com.talipblnd.habittracker.domain.HabitStats
import com.talipblnd.habittracker.domain.StreakMilestone
import com.talipblnd.habittracker.ui.components.HabitIcon
import com.talipblnd.habittracker.ui.components.HabitTopBar
import com.talipblnd.habittracker.ui.components.habitFrequencyLabel
import com.talipblnd.habittracker.ui.locale.AppLanguage
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HabitDetailScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onRescue: (Long) -> Unit = {},
    viewModel: HabitDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val habit = state.habit
    val accent = Color(habit?.colorArgb ?: 0xFF12B886)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HabitTopBar(
                title = habit?.title ?: stringResource(R.string.detail_title),
                onBack = onBack,
                actions = {
                    if (habit != null) {
                        IconButton(onClick = { onEdit(habit.id) }) {
                            Icon(
                                Icons.Outlined.Edit,
                                contentDescription = stringResource(R.string.edit),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (habit == null) return@Scaffold

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            HabitHeaderCard(habit = habit, accent = accent)

            if (state.rescueGapDays > 0) {
                Button(
                    onClick = { onRescue(habit.id) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        pluralStringResource(
                            R.plurals.rescue_cta,
                            state.rescueGapDays,
                            state.rescueGapDays
                        )
                    )
                }
            }

            DetailSection(title = stringResource(R.string.detail_section_stats)) {
                StatsGrid(stats = state.stats)
                if (state.stats.currentStreak == 0 && state.stats.longestStreak == 0) {
                    Text(
                        text = stringResource(R.string.detail_streak_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }

            DetailSection(title = stringResource(R.string.streak_goals_title)) {
                StreakGoalsBlock(
                    progress = state.streakGoalProgress,
                    nextGoal = state.nextStreakGoal,
                    milestones = state.milestones,
                    accent = accent
                )
            }

            DetailSection(title = stringResource(R.string.calendar_title)) {
                CalendarBlock(
                    month = state.month,
                    completedDates = state.completedDates,
                    firstDayOfWeek = state.firstDayOfWeek,
                    accent = accent,
                    onPrevious = viewModel::previousMonth,
                    onNext = viewModel::nextMonth
                )
            }
        }
    }
}

@Composable
private fun HabitHeaderCard(habit: Habit, accent: Color) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                HabitIcon(habit.iconKey, accent, Modifier.size(26.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    habitFrequencyLabel(habit),
                    style = MaterialTheme.typography.titleMedium
                )
                val reminder = habit.reminderTime
                if (reminder != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Notifications,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            stringResource(R.string.detail_reminder_at, formatTime(reminder)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Text(
                        stringResource(R.string.detail_reminder_off),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp,
            content = { Column(content = content) }
        )
    }
}

@Composable
private fun StatsGrid(stats: HabitStats) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniStat(
                label = stringResource(R.string.current_streak),
                value = pluralStringResource(
                    R.plurals.days_count,
                    stats.currentStreak,
                    stats.currentStreak
                ),
                modifier = Modifier.weight(1f)
            )
            MiniStat(
                label = stringResource(R.string.longest_streak),
                value = pluralStringResource(
                    R.plurals.days_count,
                    stats.longestStreak,
                    stats.longestStreak
                ),
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniStat(
                label = stringResource(R.string.rate_7_days),
                value = stringResource(
                    R.string.completion_rate,
                    (stats.rateLast7Days * 100).roundToInt()
                ),
                modifier = Modifier.weight(1f)
            )
            MiniStat(
                label = stringResource(R.string.rate_30_days),
                value = stringResource(
                    R.string.completion_rate,
                    (stats.rateLast30Days * 100).roundToInt()
                ),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MiniStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(value, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StreakGoalsBlock(
    progress: Float,
    nextGoal: Int?,
    milestones: List<StreakMilestone>,
    accent: Color
) {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape),
            color = accent,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Text(
            text = nextGoal?.let { pluralStringResource(R.plurals.streak_goal_next, it, it) }
                ?: stringResource(R.string.streak_goal_all_done),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            milestones.forEach { milestone ->
                Surface(
                    shape = CircleShape,
                    color = if (milestone.unlocked) accent.copy(alpha = 0.18f)
                    else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = pluralStringResource(
                            R.plurals.streak_goal_day,
                            milestone.threshold,
                            milestone.threshold
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (milestone.unlocked) accent
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarBlock(
    month: YearMonth,
    completedDates: Set<LocalDate>,
    firstDayOfWeek: FirstDayOfWeek,
    accent: Color,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPrevious) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.previous_month)
                )
            }
            Text(
                text = AppLanguage.monthDisplayName(
                    month.monthValue,
                    LocalConfiguration.current.locales[0]
                ) + " ${month.year}",
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium
            )
            IconButton(onClick = onNext) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.next_month)
                )
            }
        }

        val monthStart = month.atDay(1)
        val monthEnd = month.atEndOfMonth()
        val completedInMonth = completedDates.any {
            !it.isBefore(monthStart) && !it.isAfter(monthEnd)
        }
        if (!completedInMonth) {
            Text(
                text = stringResource(R.string.detail_calendar_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }

        MonthCalendar(
            month = month,
            completedDates = completedDates,
            firstDayOfWeek = firstDayOfWeek,
            accent = accent
        )
    }
}

@Composable
private fun MonthCalendar(
    month: YearMonth,
    completedDates: Set<LocalDate>,
    firstDayOfWeek: FirstDayOfWeek,
    accent: Color
) {
    val days = orderedDays(firstDayOfWeek)
    val systemLocale = LocalConfiguration.current.locales[0]
    val firstOfMonth = month.atDay(1)
    val offset = days.indexOf(firstOfMonth.dayOfWeek).coerceAtLeast(0)
    val totalDays = month.lengthOfMonth()
    val cells = offset + totalDays
    val rows = (cells + 6) / 7

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            days.forEach { day ->
                Text(
                    text = AppLanguage.weekdayNarrowName(day, systemLocale),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        repeat(rows) { row ->
            Row(modifier = Modifier.fillMaxWidth()) {
                repeat(7) { col ->
                    val index = row * 7 + col
                    val dayNumber = index - offset + 1
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (dayNumber in 1..totalDays) {
                            val date = month.atDay(dayNumber)
                            val completed = completedDates.contains(date)
                            val today = date == LocalDate.now()
                            Box(
                                modifier = Modifier
                                    .fillMaxSize(0.85f)
                                    .clip(CircleShape)
                                    .background(if (completed) accent else Color.Transparent)
                                    .then(
                                        if (today) {
                                            Modifier.border(
                                                1.5.dp,
                                                MaterialTheme.colorScheme.onSurface,
                                                CircleShape
                                            )
                                        } else {
                                            Modifier
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dayNumber.toString(),
                                    color = if (completed) Color.White
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun orderedDays(first: FirstDayOfWeek): List<DayOfWeek> {
    val start = if (first == FirstDayOfWeek.MONDAY) DayOfWeek.MONDAY else DayOfWeek.SUNDAY
    return List(7) { start.plus(it.toLong()) }
}

private fun formatTime(time: LocalTime): String =
    String.format(Locale.getDefault(), "%02d:%02d", time.hour, time.minute)
