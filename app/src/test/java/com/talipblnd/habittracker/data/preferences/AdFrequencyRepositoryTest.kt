package com.talipblnd.habittracker.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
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
class AdFrequencyRepositoryTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher + Job())
    private lateinit var dataStore: DataStore<Preferences>
    private lateinit var repository: AdFrequencyRepository

    private val day = LocalDate.of(2026, 12, 14)

    @Before
    fun setUp() {
        dataStore = PreferenceDataStoreFactory.create(
            scope = testScope,
            produceFile = { File(temporaryFolder.root, "ads.preferences_pb") }
        )
        repository = AdFrequencyRepository(dataStore)
    }

    @After
    fun tearDown() {
        testScope.cancel()
    }

    @Test
    fun snapshot_defaultsEmptyForToday() = runTest(testDispatcher) {
        val state = repository.snapshot(day)
        assertEquals(day, state.day)
        assertFalse(state.appOpenShown)
        assertEquals(0, state.rescueShownCount)
    }

    @Test
    fun recordShown_persistsAndCaps() = runTest(testDispatcher) {
        repository.recordShown(AdPlacement.APP_OPEN, day)
        repository.recordShown(AdPlacement.RESCUE_INTERSTITIAL, day)
        repository.recordShown(AdPlacement.RESCUE_INTERSTITIAL, day)

        val state = repository.snapshot(day)
        assertTrue(state.appOpenShown)
        assertEquals(2, state.rescueShownCount)
    }

    @Test
    fun snapshot_resetsWhenDayChanges() = runTest(testDispatcher) {
        repository.recordShown(AdPlacement.APP_OPEN, day)
        repository.recordShown(AdPlacement.RESCUE_INTERSTITIAL, day)

        val next = repository.snapshot(day.plusDays(1))
        assertEquals(day.plusDays(1), next.day)
        assertFalse(next.appOpenShown)
        assertEquals(0, next.rescueShownCount)
    }
}
