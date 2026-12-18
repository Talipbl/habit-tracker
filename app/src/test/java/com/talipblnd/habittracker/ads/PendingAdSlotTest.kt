package com.talipblnd.habittracker.ads

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PendingAdSlotTest {

    @Test
    fun takeOrAwait_returnsImmediatelyWhenFreshAdAlreadyLoaded() = runTest {
        val slot = PendingAdSlot<String>()
        assertTrue(slot.beginLoad())
        slot.onLoaded("ad-1")

        val result = slot.takeOrAwait(timeoutMillis = 5_000L)
        assertEquals("ad-1", result)
    }

    @Test
    fun takeOrAwait_waitsForInFlightLoadAndReturnsAd() = runTest {
        val slot = PendingAdSlot<String>()
        assertTrue(slot.beginLoad())

        val deferred = async { slot.takeOrAwait(timeoutMillis = 5_000L) }
        launch {
            delay(2_500L)
            slot.onLoaded("ad-delayed")
        }

        advanceTimeBy(2_500L)
        advanceUntilIdle()
        assertEquals("ad-delayed", deferred.await())
    }

    @Test
    fun takeOrAwait_waitsWhenCalledBeforeSdkInitBeginsLoad() = runTest {
        val slot = PendingAdSlot<String>()
        var sdkInitialized = false
        var triggerCalls = 0

        val deferred = async {
            slot.takeOrAwait(timeoutMillis = 5_000L) {
                triggerCalls++
                if (sdkInitialized) slot.beginLoad()
            }
        }
        launch {
            delay(1_500L)
            sdkInitialized = true
            assertTrue(slot.beginLoad())
            delay(1_000L)
            slot.onLoaded("ad-after-init")
        }

        advanceTimeBy(2_500L)
        advanceUntilIdle()
        assertEquals(1, triggerCalls)
        assertEquals("ad-after-init", deferred.await())
    }

    @Test
    fun takeOrAwait_returnsNullImmediatelyWhenLoadFails() = runTest {
        val slot = PendingAdSlot<String>()
        assertTrue(slot.beginLoad())

        val deferred = async { slot.takeOrAwait(timeoutMillis = 5_000L) }
        launch {
            delay(800L)
            slot.onFailed()
        }

        advanceTimeBy(800L)
        advanceUntilIdle()
        assertNull(deferred.await())
        assertEquals(800L, testScheduler.currentTime)
    }

    @Test
    fun takeOrAwait_returnsNullOnTimeout() = runTest {
        val slot = PendingAdSlot<String>()
        assertTrue(slot.beginLoad())

        val deferred = async { slot.takeOrAwait(timeoutMillis = 5_000L) }
        advanceTimeBy(5_000L)
        advanceUntilIdle()

        assertNull(deferred.await())
    }

    @Test
    fun takeOrAwait_triggersRetryWhenIdleAfterPreviousFailure() = runTest {
        val slot = PendingAdSlot<String>()
        assertTrue(slot.beginLoad())
        slot.onFailed()

        var retried = false
        val deferred = async {
            slot.takeOrAwait(timeoutMillis = 5_000L) {
                retried = true
                assertTrue(slot.beginLoad())
            }
        }
        launch {
            delay(500L)
            slot.onLoaded("ad-retry")
        }

        advanceTimeBy(500L)
        advanceUntilIdle()
        assertTrue(retried)
        assertEquals("ad-retry", deferred.await())
    }

    @Test
    fun takeOrAwait_discardsExpiredAdAndAwaitsFreshLoad() = runTest {
        var now = 1_000L
        val slot = PendingAdSlot<String>(maxAgeMillis = 10_000L, clockMillis = { now })
        assertTrue(slot.beginLoad())
        slot.onLoaded("stale-ad")

        now += 15_000L
        var reloaded = false
        val deferred = async {
            slot.takeOrAwait(timeoutMillis = 5_000L) {
                reloaded = true
                assertTrue(slot.beginLoad())
            }
        }
        launch {
            delay(300L)
            slot.onLoaded("fresh-ad")
        }

        advanceTimeBy(300L)
        advanceUntilIdle()
        assertTrue(reloaded)
        assertEquals("fresh-ad", deferred.await())
    }

    @Test
    fun putBack_restoresUnshownAdForNextCaller() = runTest {
        val slot = PendingAdSlot<String>()
        assertTrue(slot.beginLoad())
        slot.onLoaded("ad-cached")

        val taken = slot.takeOrAwait(timeoutMillis = 1_000L)
        assertEquals("ad-cached", taken)
        slot.putBack(taken!!)

        assertFalse(slot.beginLoad())
        assertEquals("ad-cached", slot.takeOrAwait(timeoutMillis = 1_000L))
    }
}
