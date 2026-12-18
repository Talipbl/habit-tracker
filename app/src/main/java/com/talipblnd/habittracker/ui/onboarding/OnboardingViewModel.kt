package com.talipblnd.habittracker.ui.onboarding

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.talipblnd.habittracker.data.auth.AuthRepository
import com.talipblnd.habittracker.data.auth.AuthUser
import com.talipblnd.habittracker.data.preferences.AppLanguageStore
import com.talipblnd.habittracker.data.preferences.SettingsRepository
import com.talipblnd.habittracker.data.sync.CloudSyncGateway
import com.talipblnd.habittracker.domain.AppLanguageMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val languageStore: AppLanguageStore,
    private val authRepository: AuthRepository,
    private val cloudSyncCoordinator: CloudSyncGateway
) : ViewModel() {

    private val _pageIndex = MutableStateFlow(0)
    val pageIndex: StateFlow<Int> = _pageIndex.asStateFlow()

    private val _authBusy = MutableStateFlow(false)
    val authBusy: StateFlow<Boolean> = _authBusy.asStateFlow()

    private val _authMessage = MutableStateFlow<String?>(null)
    val authMessage: StateFlow<String?> = _authMessage.asStateFlow()

    private val _finished = MutableStateFlow(false)
    val finished: StateFlow<Boolean> = _finished.asStateFlow()

    val languageMode: StateFlow<AppLanguageMode> = languageStore.mode

    fun setLanguageMode(mode: AppLanguageMode) {
        languageStore.setLanguageMode(mode)
    }

    fun onPageChanged(index: Int) {
        _pageIndex.value = index.coerceIn(0, PAGE_COUNT - 1)
    }

    fun nextPage() {
        if (_pageIndex.value < PAGE_COUNT - 1) {
            _pageIndex.value = _pageIndex.value + 1
        }
    }

    fun previousPage() {
        if (_pageIndex.value > 0) {
            _pageIndex.value = _pageIndex.value - 1
        }
    }

    fun continueWithoutAccount() {
        viewModelScope.launch {
            settingsRepository.setOnboardingCompleted(true)
            _finished.value = true
        }
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            _authBusy.value = true
            _authMessage.value = null
            handleGoogleSignInResult(authRepository.signInWithGoogle(activity))
            _authBusy.value = false
        }
    }

    /** Testable entry for Google sign-in outcomes without an Activity. */
    suspend fun handleGoogleSignInResult(result: Result<AuthUser>) {
        result
            .onSuccess {
                cloudSyncCoordinator.reconcile()
                settingsRepository.setOnboardingCompleted(true)
                _finished.value = true
            }
            .onFailure { error ->
                _authMessage.value = error.message
            }
    }

    fun clearAuthMessage() {
        _authMessage.value = null
    }

    companion object {
        const val PAGE_COUNT = 3
    }
}
