package com.talipblnd.habittracker.ui.settings

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.talipblnd.habittracker.data.auth.AuthRepository
import com.talipblnd.habittracker.data.auth.AuthUser
import com.talipblnd.habittracker.data.preferences.AppLanguageStore
import com.talipblnd.habittracker.data.preferences.AppSettings
import com.talipblnd.habittracker.data.preferences.SettingsRepository
import com.talipblnd.habittracker.data.sync.CloudSyncGateway
import com.talipblnd.habittracker.data.sync.SyncStatus
import com.talipblnd.habittracker.domain.AppLanguageMode
import com.talipblnd.habittracker.domain.FirstDayOfWeek
import com.talipblnd.habittracker.domain.ThemeMode
import com.talipblnd.habittracker.notifications.StreakEveningScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val languageStore: AppLanguageStore,
    private val streakEveningScheduler: StreakEveningScheduler,
    private val authRepository: AuthRepository,
    private val cloudSyncCoordinator: CloudSyncGateway
) : ViewModel() {

    val settings: StateFlow<AppSettings> =
        settingsRepository.settings
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    val languageMode: StateFlow<AppLanguageMode> = languageStore.mode

    /** null until first DataStore emission — used to pick NavHost startDestination. */
    val onboardingCompleted: StateFlow<Boolean?> =
        settingsRepository.onboardingCompleted
            .map<Boolean, Boolean?> { it }
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val authUser: StateFlow<AuthUser?> =
        authRepository.observeUser()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val syncStatus: StateFlow<SyncStatus> = cloudSyncCoordinator.status

    private val _authBusy = MutableStateFlow(false)
    val authBusy: StateFlow<Boolean> = _authBusy.asStateFlow()

    private val _authMessage = MutableStateFlow<String?>(null)
    val authMessage: StateFlow<String?> = _authMessage.asStateFlow()

    fun setLanguage(mode: AppLanguageMode) {
        languageStore.setLanguageMode(mode)
    }

    fun setTheme(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
            cloudSyncCoordinator.requestSync()
        }
    }

    fun setFirstDay(day: FirstDayOfWeek) {
        viewModelScope.launch {
            settingsRepository.setFirstDayOfWeek(day)
            cloudSyncCoordinator.requestSync()
        }
    }

    fun setStreakEveningEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setStreakEveningEnabled(enabled)
            rescheduleEvening()
            cloudSyncCoordinator.requestSync()
        }
    }

    fun setStreakEveningTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            settingsRepository.setStreakEveningMinuteOfDay(hour * 60 + minute)
            rescheduleEvening()
            cloudSyncCoordinator.requestSync()
        }
    }

    fun signIn(activity: Activity) {
        viewModelScope.launch {
            _authBusy.value = true
            _authMessage.value = null
            authRepository.signInWithGoogle(activity)
                .onSuccess {
                    cloudSyncCoordinator.reconcile()
                }
                .onFailure { error ->
                    _authMessage.value = error.message
                }
            _authBusy.value = false
        }
    }

    fun signOut() {
        viewModelScope.launch {
            _authBusy.value = true
            _authMessage.value = null
            authRepository.signOut()
            _authBusy.value = false
        }
    }

    fun clearAuthMessage() {
        _authMessage.value = null
    }

    private suspend fun rescheduleEvening() {
        val settings = settingsRepository.currentSettings()
        streakEveningScheduler.schedule(
            settings.streakEveningEnabled,
            settings.streakEveningTime
        )
    }
}
