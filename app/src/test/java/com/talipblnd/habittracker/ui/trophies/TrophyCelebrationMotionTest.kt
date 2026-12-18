package com.talipblnd.habittracker.ui.trophies

import com.talipblnd.habittracker.domain.GlobalTrophy
import com.talipblnd.habittracker.domain.TrophyUnlock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class TrophyCelebrationMotionTest {

    @Test
    fun generateConfetti_isDeterministicAndProducesTwoWaves() {
        val first = TrophyCelebrationMotion.generateConfetti(seed = 42, waveOneCount = 30, waveTwoCount = 15)
        val second = TrophyCelebrationMotion.generateConfetti(seed = 42, waveOneCount = 30, waveTwoCount = 15)

        assertEquals(45, first.size)
        assertEquals(first, second)
        assertTrue(first.all { it.colorIndex in 0 until TrophyCelebrationMotion.PALETTE_SIZE })
        assertTrue(first.take(30).all { it.launchDelaySec < 0.1f })
        assertTrue(first.drop(30).all { it.launchDelaySec >= 0.16f })
    }

    @Test
    fun evaluateParticle_respectsLaunchDelayLifetimeAndGravity() {
        val particle = ConfettiParticle(
            angleRad = -1.5707964f, // straight up
            speedDp = 200f,
            drag = 1.5f,
            gravityDp = 300f,
            swayAmpDp = 10f,
            swayFreq = 4f,
            swayPhase = 0f,
            sizeDp = 6f,
            shape = ConfettiShape.RIBBON,
            colorIndex = 0,
            initialSpinDeg = 15f,
            spinDegPerSec = 180f,
            tumbleFreq = 5f,
            tumblePhase = 0f,
            launchDelaySec = 0.2f,
            lifetimeSec = 2.0f
        )

        assertNull(TrophyCelebrationMotion.evaluateParticle(particle, elapsedSec = 0.1f))
        assertNull(TrophyCelebrationMotion.evaluateParticle(particle, elapsedSec = 2.3f))

        val early = TrophyCelebrationMotion.evaluateParticle(particle, elapsedSec = 0.35f)
        val late = TrophyCelebrationMotion.evaluateParticle(particle, elapsedSec = 1.8f)
        assertNotNull(early)
        assertNotNull(late)
        requireNotNull(early)
        requireNotNull(late)

        assertTrue(early.offsetYDp < 0f)
        assertTrue(late.offsetYDp > early.offsetYDp)
        assertTrue(early.alpha in 0f..1f)
        assertTrue(late.alpha in 0f..1f)
        assertTrue(late.alpha < early.alpha)
        assertTrue(early.scaleY in 0.25f..1f)
    }

    @Test
    fun medalFlip_swapsFacesAtNinetyDegreesAndHandlesSpringOvershoot() {
        assertFalse(TrophyCelebrationMotion.isMedalFrontVisible(0f))
        assertFalse(TrophyCelebrationMotion.isMedalFrontVisible(89.5f))
        assertEquals(0f, TrophyCelebrationMotion.medalContentCorrectionRotationY(45f), 0.001f)

        assertTrue(TrophyCelebrationMotion.isMedalFrontVisible(90.5f))
        assertTrue(TrophyCelebrationMotion.isMedalFrontVisible(180f))
        // Spring bounce overshoot past 180° stays on the unlocked front face
        assertTrue(TrophyCelebrationMotion.isMedalFrontVisible(198f))
        assertEquals(180f, TrophyCelebrationMotion.medalContentCorrectionRotationY(180f), 0.001f)

        assertFalse(TrophyCelebrationMotion.isMedalFrontVisible(275f))
        assertFalse(TrophyCelebrationMotion.isMedalFrontVisible(-15f))
    }

    @Test
    fun shakeCurves_settleAtRestBoundariesAndOscillateMidway() {
        assertEquals(0f, TrophyCelebrationMotion.lockShakeRotationDeg(0f), 0.001f)
        assertEquals(0f, TrophyCelebrationMotion.lockShakeRotationDeg(1f), 0.001f)
        val peakRattle = (1..20).maxOf { abs(TrophyCelebrationMotion.lockShakeRotationDeg(it / 21f)) }
        assertTrue(peakRattle > 5f)

        assertEquals(0f, TrophyCelebrationMotion.lockedRowShakeOffsetDp(0f), 0.001f)
        assertEquals(0f, TrophyCelebrationMotion.lockedRowShakeOffsetDp(1f), 0.001f)
        val earlyShake = abs(TrophyCelebrationMotion.lockedRowShakeOffsetDp(0.1f))
        val lateShake = abs(TrophyCelebrationMotion.lockedRowShakeOffsetDp(0.9f))
        assertTrue(earlyShake > lateShake)
    }

    @Test
    fun sheenSweepProgress_sweepsOnlyDuringActiveWindow() {
        val start = TrophyCelebrationMotion.sheenSweepProgress(0f)
        val mid = TrophyCelebrationMotion.sheenSweepProgress(0.17f)
        val end = TrophyCelebrationMotion.sheenSweepProgress(0.34f)
        val resting = TrophyCelebrationMotion.sheenSweepProgress(0.6f)

        assertNotNull(start)
        assertNotNull(mid)
        assertNotNull(end)
        assertNull(resting)
        assertTrue(start!! < mid!! && mid < end!!)
    }

    @Test
    fun celebrationViewModel_showsAndDismissesUnlock() {
        val vm = TrophyCelebrationViewModel()
        assertNull(vm.unlock.value)

        val unlock = TrophyUnlock.Global(GlobalTrophy.PERFECT_DAY)
        vm.show(unlock)
        assertEquals(unlock, vm.unlock.value)

        vm.dismiss()
        assertNull(vm.unlock.value)
    }

    @Test
    fun allGlobalTrophies_haveUniqueValidArtworkAndResources() {
        val artworkIds = mutableSetOf<Int>()
        GlobalTrophy.entries.forEach { trophy ->
            val unlock = TrophyUnlock.Global(trophy)
            val visual = trophyVisual(unlock)
            assertTrue(visual.artworkRes != 0)
            assertTrue("Duplicate artwork for $trophy", artworkIds.add(visual.artworkRes))
            assertTrue(trophyTitleRes(unlock) != 0)
            assertTrue(trophyUnlockedBodyRes(unlock) != 0)
        }
        assertEquals(GlobalTrophy.entries.size, artworkIds.size)
    }
}
