package com.talipblnd.habittracker.ui.trophies

import android.content.Context
import com.talipblnd.habittracker.R
import com.talipblnd.habittracker.domain.GlobalTrophy
import com.talipblnd.habittracker.domain.TrophyUnlock

fun trophyMessage(context: Context, unlock: TrophyUnlock): String = when (unlock) {
    is TrophyUnlock.Global -> when (unlock.id) {
        GlobalTrophy.FIRST_CHECK_IN ->
            context.getString(R.string.snackbar_trophy_first_check_in)
        GlobalTrophy.FIVE_HABITS ->
            context.getString(R.string.snackbar_trophy_five_habits)
        GlobalTrophy.TEN_HABITS ->
            context.getString(R.string.snackbar_trophy_ten_habits)
        GlobalTrophy.PERFECT_DAY ->
            context.getString(R.string.snackbar_trophy_perfect_day)
        GlobalTrophy.DOUBLE_PERFECT ->
            context.getString(R.string.snackbar_trophy_double_perfect)
        GlobalTrophy.THREE_IN_ONE_DAY ->
            context.getString(R.string.snackbar_trophy_three_in_one_day)
        GlobalTrophy.ACTIVE_DAYS_7 ->
            context.getString(R.string.snackbar_trophy_active_days_7)
        GlobalTrophy.ACTIVE_DAYS_30 ->
            context.getString(R.string.snackbar_trophy_active_days_30)
        GlobalTrophy.WEEKLY_CHAMPION ->
            context.getString(R.string.snackbar_trophy_weekly_champion)
    }
}
