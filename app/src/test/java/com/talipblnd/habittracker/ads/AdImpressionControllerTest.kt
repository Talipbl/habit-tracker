package com.talipblnd.habittracker.ads

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.talipblnd.habittracker.data.preferences.AdFrequencyRepository
import com.talipblnd.habittracker.domain.AdPlacement
import java.io.File
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class AdImpressionControllerTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher + Job())
    private lateinit var frequency: AdFrequencyRepository
    private val day = LocalDate.of(2026, 12, 14)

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
    fun showIfAllowed_recordsOnlyWhenPresenterShows() = runTest(testDispatcher) {
        val presenter = FakeAdPresenter(showResult = true)
        val controller = AdImpressionController(frequency, presenter)

        assertTrue(controller.showIfAllowed(AdPlacement.APP_OPEN, day))
        assertEquals(listOf(AdPlacement.APP_OPEN), presenter.shown)
        assertTrue(frequency.snapshot(day).appOpenShown)

        assertFalse(controller.showIfAllowed(AdPlacement.APP_OPEN, day))
        assertEquals(1, presenter.shown.size)
    }

    @Test
    fun showIfAllowed_doesNotRecordWhenPresenterFails() = runTest(testDispatcher) {
        val failing = AdImpressionController(frequency, FakeAdPresenter(showResult = false))
        assertFalse(failing.showIfAllowed(AdPlacement.RESCUE_INTERSTITIAL, day))
        assertEquals(0, frequency.snapshot(day).rescueShownCount)

        val succeeding = AdImpressionController(frequency, FakeAdPresenter(showResult = true))
        assertTrue(succeeding.showIfAllowed(AdPlacement.RESCUE_INTERSTITIAL, day))
        assertEquals(1, frequency.snapshot(day).rescueShownCount)
    }

    @Test
    fun rescue_capsAtTwoSuccessfulShows() = runTest(testDispatcher) {
        val controller = AdImpressionController(frequency, FakeAdPresenter(showResult = true))
        assertTrue(controller.showIfAllowed(AdPlacement.RESCUE_INTERSTITIAL, day))
        assertTrue(controller.showIfAllowed(AdPlacement.RESCUE_INTERSTITIAL, day))
        assertFalse(controller.showIfAllowed(AdPlacement.RESCUE_INTERSTITIAL, day))
        assertEquals(2, frequency.snapshot(day).rescueShownCount)
    }

    private class FakeAdPresenter(
        private val showResult: Boolean
    ) : AdPresenter {
        val shown = mutableListOf<AdPlacement>()
        override suspend fun show(placement: AdPlacement): Boolean {
            shown += placement
            return showResult
        }
    }
}
