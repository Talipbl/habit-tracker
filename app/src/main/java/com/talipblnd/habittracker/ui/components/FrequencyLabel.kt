package com.talipblnd.habittracker.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.talipblnd.habittracker.R
import com.talipblnd.habittracker.domain.FrequencyType
import com.talipblnd.habittracker.domain.Habit
import com.talipblnd.habittracker.domain.WeekdayMask
import java.time.DayOfWeek

@Composable
fun habitFrequencyLabel(habit: Habit): String {
    if (habit.frequencyType == FrequencyType.DAILY) {
        return stringResource(R.string.frequency_daily)
    }
    val labels = listOf(
        DayOfWeek.MONDAY to stringResource(R.string.weekday_mon),
        DayOfWeek.TUESDAY to stringResource(R.string.weekday_tue),
        DayOfWeek.WEDNESDAY to stringResource(R.string.weekday_wed),
        DayOfWeek.THURSDAY to stringResource(R.string.weekday_thu),
        DayOfWeek.FRIDAY to stringResource(R.string.weekday_fri),
        DayOfWeek.SATURDAY to stringResource(R.string.weekday_sat),
        DayOfWeek.SUNDAY to stringResource(R.string.weekday_sun)
    )
    return labels
        .filter { (day, _) -> WeekdayMask.contains(habit.weekdaysMask, day) }
        .joinToString("-") { it.second }
        .ifEmpty { stringResource(R.string.frequency_custom) }
}
