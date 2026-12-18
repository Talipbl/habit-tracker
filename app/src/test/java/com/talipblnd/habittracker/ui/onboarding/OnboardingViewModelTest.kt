package com.talipblnd.habittracker.ui.onboarding

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.talipblnd.habittracker.data.FakeAuthRepository
import com.talipblnd.habittracker.data.FakeCloudSyncGateway
import com.talipblnd.habittracker.data.auth.AuthUser
import com.talipblnd.habittracker.data.preferences.AppLanguageStore
import com.talipblnd.habittracker.data.preferences.SettingsRepository
import com.talipblnd.habittracker.domain.AppLanguageMode
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher + Job())

    private lateinit var dataStore: DataStore<Preferences>
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var languageStore: AppLanguageStore
    private lateinit var authRepository: FakeAuthRepository
    private lateinit var cloudSync: FakeCloudSyncGateway
    private lateinit var viewModel: OnboardingViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        dataStore = PreferenceDataStoreFactory.create(
            scope = testScope,
            produceFile = { File(temporaryFolder.root, "settings.preferences_pb") }
        )
        settingsRepository = SettingsRepository(dataStore)
        languageStore = AppLanguageStore.inMemory()
        authRepository = FakeAuthRepository()
        cloudSync = FakeCloudSyncGateway()
        viewModel = OnboardingViewModel(settingsRepository, languageStore, authRepository, cloudSync)
    }

    @After
    fun tearDown() {
        testScope.cancel()
        Dispatchers.resetMain()
    }

    @Test
    fun continueWithoutAccount_setsFlagAndFinishes() = runTest(testDispatcher) {
        viewModel.continueWithoutAccount()

        assertTrue(settingsRepository.onboardingCompleted.first())
        assertTrue(viewModel.finished.value)
        assertEquals(0, cloudSync.reconcileCalls)
    }

    @Test
    fun signInWithGoogle_success_setsFlagReconcilesAndFinishes() = runTest(testDispatcher) {
        viewModel.handleGoogleSignInResult(
            Result.success(
                AuthUser("uid-1", "user@example.com", "User", null)
            )
        )

        assertTrue(settingsRepository.onboardingCompleted.first())
        assertTrue(viewModel.finished.value)
        assertEquals(1, cloudSync.reconcileCalls)
        assertNull(viewModel.authMessage.value)
    }

    @Test
    fun signInWithGoogle_failure_keepsFlagFalseAndShowsMessage() = runTest(testDispatcher) {
        viewModel.handleGoogleSignInResult(Result.failure(IllegalStateException("sign-in failed")))

        assertFalse(settingsRepository.onboardingCompleted.first())
        assertFalse(viewModel.finished.value)
        assertEquals(0, cloudSync.reconcileCalls)
        assertEquals("sign-in failed", viewModel.authMessage.value)
    }

    @Test
    fun nextPage_advancesUntilLast() = runTest(testDispatcher) {
        assertEquals(0, viewModel.pageIndex.value)
        viewModel.nextPage()
        assertEquals(1, viewModel.pageIndex.value)
        viewModel.nextPage()
        assertEquals(2, viewModel.pageIndex.value)
        viewModel.nextPage()
        assertEquals(2, viewModel.pageIndex.value)
    }

    @Test
    fun previousPage_goesBackUntilFirst() = runTest(testDispatcher) {
        viewModel.nextPage()
        viewModel.nextPage()
        assertEquals(2, viewModel.pageIndex.value)
        viewModel.previousPage()
        assertEquals(1, viewModel.pageIndex.value)
        viewModel.previousPage()
        assertEquals(0, viewModel.pageIndex.value)
        viewModel.previousPage()
        assertEquals(0, viewModel.pageIndex.value)
    }

    @Test
    fun setLanguageMode_persistsExplicitChoiceWithoutFinishingOnboarding() = runTest(testDispatcher) {
        viewModel.setLanguageMode(AppLanguageMode.ENGLISH)

        assertEquals(AppLanguageMode.ENGLISH, languageStore.current())
        assertFalse(settingsRepository.onboardingCompleted.first())
        assertFalse(viewModel.finished.value)
    }

    @Test
    fun setLanguageMode_togglesRepeatedlyAndPreservesCurrentPage() = runTest(testDispatcher) {
        viewModel.nextPage()
        assertEquals(1, viewModel.pageIndex.value)

        viewModel.setLanguageMode(AppLanguageMode.ENGLISH)
        assertEquals(AppLanguageMode.ENGLISH, viewModel.languageMode.value)
        assertEquals(AppLanguageMode.ENGLISH, languageStore.current())

        viewModel.setLanguageMode(AppLanguageMode.TURKISH)
        assertEquals(AppLanguageMode.TURKISH, viewModel.languageMode.value)
        assertEquals(AppLanguageMode.TURKISH, languageStore.current())

        viewModel.setLanguageMode(AppLanguageMode.ENGLISH)
        assertEquals(AppLanguageMode.ENGLISH, viewModel.languageMode.value)
        assertEquals(1, viewModel.pageIndex.value)
        assertFalse(viewModel.finished.value)
    }
}
