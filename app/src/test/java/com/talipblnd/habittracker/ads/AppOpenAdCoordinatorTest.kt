package com.talipblnd.habittracker.ads

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.talipblnd.habittracker.data.preferences.AdFrequencyRepository
import com.talipblnd.habittracker.domain.AdPlacement
import java.io.File
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class AppOpenAdCoordinatorTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher + Job())
    private lateinit var frequency: AdFrequencyRepository

    @Before
    fun setUp() {
        val dataStore: DataStore<Preferences> = PreferenceDataStoreFactory.create(
            scope = testScope,
            produceFile = { File(temporaryFolder.root, "ads.preferences_pb") }
        )
        frequency = AdFrequencyRepository(dataStore)
    }

    @After
    fun tearDown() {
        testScope.cancel()
    }

    @Test
    fun onColdStart_attemptsOncePerProcess() = runTest(testDispatcher) {
        val presenter = CountingPresenter(show = true)
        val coordinator = AppOpenAdCoordinator(AdImpressionController(frequency, presenter))

        coordinator.onColdStart()
        coordinator.onColdStart()
        assertEquals(1, presenter.calls)
    }

    @Test
    fun onColdStart_skipsWhenAlreadyShownToday() = runTest(testDispatcher) {
        frequency.recordShown(AdPlacement.APP_OPEN, LocalDate.now())
        val presenter = CountingPresenter(show = true)
        val coordinator = AppOpenAdCoordinator(AdImpressionController(frequency, presenter))

        coordinator.onColdStart()
        assertEquals(0, presenter.calls)
        assertTrue(frequency.snapshot(LocalDate.now()).appOpenShown)
    }

    @Test
    fun onColdStart_retriesIfCancelledWhileAwaitingAd() = runTest(testDispatcher) {
        val firstAttempt = CompletableDeferred<Boolean>()
        var attempts = 0
        val presenter = AdPresenter {
            attempts++
            if (attempts == 1) firstAttempt.await() else true
        }
        val coordinator = AppOpenAdCoordinator(AdImpressionController(frequency, presenter))

        val job = launch { coordinator.onColdStart() }
        assertEquals(1, attempts)
        job.cancel()
        job.join()

        coordinator.onColdStart()
        assertEquals(2, attempts)
        assertTrue(frequency.snapshot(LocalDate.now()).appOpenShown)
    }

    private class CountingPresenter(
        private val show: Boolean
    ) : AdPresenter {
        var calls: Int = 0
        override suspend fun show(placement: AdPlacement): Boolean {
            calls++
            return show
        }
    }
}
