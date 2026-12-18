package com.talipblnd.habittracker.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class AdFrequencyPolicyTest {

    private val day = LocalDate.of(2026, 12, 14)
    private val nextDay = day.plusDays(1)

    @Test
    fun appOpen_allowedOncePerDay() {
        val empty = AdFrequencyState(day = day)
        assertTrue(AdFrequencyPolicy.canShow(AdPlacement.APP_OPEN, day, empty))

        val after = AdFrequencyPolicy.recordShown(AdPlacement.APP_OPEN, day, empty)
        assertTrue(after.appOpenShown)
        assertFalse(AdFrequencyPolicy.canShow(AdPlacement.APP_OPEN, day, after))
    }

    @Test
    fun rescue_allowedTwicePerDay() {
        var state = AdFrequencyState(day = day)
        assertTrue(AdFrequencyPolicy.canShow(AdPlacement.RESCUE_INTERSTITIAL, day, state))

        state = AdFrequencyPolicy.recordShown(AdPlacement.RESCUE_INTERSTITIAL, day, state)
        assertEquals(1, state.rescueShownCount)
        assertTrue(AdFrequencyPolicy.canShow(AdPlacement.RESCUE_INTERSTITIAL, day, state))

        state = AdFrequencyPolicy.recordShown(AdPlacement.RESCUE_INTERSTITIAL, day, state)
        assertEquals(2, state.rescueShownCount)
        assertFalse(AdFrequencyPolicy.canShow(AdPlacement.RESCUE_INTERSTITIAL, day, state))
    }

    @Test
    fun dayChange_resetsCounters() {
        var state = AdFrequencyState(day = day, appOpenShown = true, rescueShownCount = 2)
        assertFalse(AdFrequencyPolicy.canShow(AdPlacement.APP_OPEN, day, state))
        assertFalse(AdFrequencyPolicy.canShow(AdPlacement.RESCUE_INTERSTITIAL, day, state))

        assertTrue(AdFrequencyPolicy.canShow(AdPlacement.APP_OPEN, nextDay, state))
        assertTrue(AdFrequencyPolicy.canShow(AdPlacement.RESCUE_INTERSTITIAL, nextDay, state))

        state = AdFrequencyPolicy.recordShown(AdPlacement.APP_OPEN, nextDay, state)
        assertEquals(nextDay, state.day)
        assertTrue(state.appOpenShown)
        assertEquals(0, state.rescueShownCount)
    }

    @Test
    fun placements_areIndependent() {
        var state = AdFrequencyState(day = day)
        state = AdFrequencyPolicy.recordShown(AdPlacement.APP_OPEN, day, state)
        assertFalse(AdFrequencyPolicy.canShow(AdPlacement.APP_OPEN, day, state))
        assertTrue(AdFrequencyPolicy.canShow(AdPlacement.RESCUE_INTERSTITIAL, day, state))

        state = AdFrequencyPolicy.recordShown(AdPlacement.RESCUE_INTERSTITIAL, day, state)
        assertTrue(state.appOpenShown)
        assertEquals(1, state.rescueShownCount)
    }
}
