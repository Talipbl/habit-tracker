package com.talipblnd.habittracker.domain

import java.time.LocalDate

enum class AdPlacement {
    APP_OPEN,
    RESCUE_INTERSTITIAL
}

data class AdFrequencyState(
    val day: LocalDate,
    val appOpenShown: Boolean = false,
    val rescueShownCount: Int = 0
)

object AdFrequencyPolicy {

    const val RESCUE_DAILY_CAP = 2

    fun normalize(state: AdFrequencyState, today: LocalDate): AdFrequencyState =
        if (state.day == today) state else AdFrequencyState(day = today)

    fun canShow(placement: AdPlacement, today: LocalDate, state: AdFrequencyState): Boolean {
        val current = normalize(state, today)
        return when (placement) {
            AdPlacement.APP_OPEN -> !current.appOpenShown
            AdPlacement.RESCUE_INTERSTITIAL -> current.rescueShownCount < RESCUE_DAILY_CAP
        }
    }

    fun recordShown(
        placement: AdPlacement,
        today: LocalDate,
        state: AdFrequencyState
    ): AdFrequencyState {
        val current = normalize(state, today)
        return when (placement) {
            AdPlacement.APP_OPEN -> current.copy(appOpenShown = true)
            AdPlacement.RESCUE_INTERSTITIAL ->
                current.copy(rescueShownCount = current.rescueShownCount + 1)
        }
    }
}
