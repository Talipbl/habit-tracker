package com.talipblnd.habittracker.ui.trophies

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.talipblnd.habittracker.R
import com.talipblnd.habittracker.domain.GlobalTrophy
import com.talipblnd.habittracker.domain.TrophyUnlock

data class TrophyVisual(
    @DrawableRes val artworkRes: Int,
    val accent: Color,
    val accentDeep: Color
)

fun trophyVisual(unlock: TrophyUnlock): TrophyVisual = when (unlock) {
    is TrophyUnlock.Global -> trophyVisual(unlock.id)
}

fun trophyVisual(id: GlobalTrophy): TrophyVisual = when (id) {
    GlobalTrophy.FIRST_CHECK_IN -> TrophyVisual(
        artworkRes = R.drawable.trophy_first_check_in,
        accent = Color(0xFF2DD4BF),
        accentDeep = Color(0xFF0B8F6A)
    )
    GlobalTrophy.FIVE_HABITS -> TrophyVisual(
        artworkRes = R.drawable.trophy_five_habits,
        accent = Color(0xFF4ADE80),
        accentDeep = Color(0xFF15803D)
    )
    GlobalTrophy.TEN_HABITS -> TrophyVisual(
        artworkRes = R.drawable.trophy_ten_habits,
        accent = Color(0xFF10B981),
        accentDeep = Color(0xFF065F46)
    )
    GlobalTrophy.PERFECT_DAY -> TrophyVisual(
        artworkRes = R.drawable.trophy_perfect_day,
        accent = Color(0xFFFFB300),
        accentDeep = Color(0xFFEA580C)
    )
    GlobalTrophy.DOUBLE_PERFECT -> TrophyVisual(
        artworkRes = R.drawable.trophy_double_perfect,
        accent = Color(0xFFFF9F43),
        accentDeep = Color(0xFFD94626)
    )
    GlobalTrophy.THREE_IN_ONE_DAY -> TrophyVisual(
        artworkRes = R.drawable.trophy_three_in_one_day,
        accent = Color(0xFF38BDF8),
        accentDeep = Color(0xFF1D4ED8)
    )
    GlobalTrophy.ACTIVE_DAYS_7 -> TrophyVisual(
        artworkRes = R.drawable.trophy_active_days_7,
        accent = Color(0xFFC084FC),
        accentDeep = Color(0xFF6B21A8)
    )
    GlobalTrophy.ACTIVE_DAYS_30 -> TrophyVisual(
        artworkRes = R.drawable.trophy_active_days_30,
        accent = Color(0xFF818CF8),
        accentDeep = Color(0xFF4338CA)
    )
    GlobalTrophy.WEEKLY_CHAMPION -> TrophyVisual(
        artworkRes = R.drawable.trophy_weekly_champion,
        accent = Color(0xFFF59E0B),
        accentDeep = Color(0xFFB45309)
    )
}
