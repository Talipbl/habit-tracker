package com.talipblnd.habittracker

import android.app.Application
import android.content.Context
import android.util.Log
import com.talipblnd.habittracker.ui.locale.AppLocale
import com.google.android.gms.ads.MobileAds
import com.google.firebase.FirebaseApp
import com.talipblnd.habittracker.ads.AppOpenAdManager
import com.talipblnd.habittracker.ads.ForegroundActivityTracker
import com.talipblnd.habittracker.ads.InterstitialAdManager
import com.talipblnd.habittracker.data.preferences.SettingsRepository
import com.talipblnd.habittracker.data.repository.HabitRepository
import com.talipblnd.habittracker.data.sync.CloudSyncGateway
import com.talipblnd.habittracker.notifications.ReminderScheduler
import com.talipblnd.habittracker.notifications.StreakEveningScheduler
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class HabitTrackerApp : Application() {

    @Inject lateinit var habitRepository: HabitRepository
    @Inject lateinit var reminderScheduler: ReminderScheduler
    @Inject lateinit var settingsRepository: SettingsRepository
    @Inject lateinit var streakEveningScheduler: StreakEveningScheduler
    @Inject lateinit var cloudSyncCoordinator: CloudSyncGateway
    @Inject lateinit var foregroundActivityTracker: ForegroundActivityTracker
    @Inject lateinit var appOpenAdManager: AppOpenAdManager
    @Inject lateinit var interstitialAdManager: InterstitialAdManager

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(AppLocale.wrap(base))
    }

    override fun onCreate() {
        super.onCreate()
        runCatching { FirebaseApp.initializeApp(this) }
        foregroundActivityTracker.register(this)
        val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        appScope.launch {
            runCatching {
                MobileAds.initialize(this@HabitTrackerApp) {
                    Log.d(TAG, "MobileAds initialized")
                    appOpenAdManager.onSdkInitialized()
                    interstitialAdManager.onSdkInitialized()
                }
            }.onFailure { error ->
                Log.w(TAG, "MobileAds.initialize failed", error)
                appOpenAdManager.onSdkInitFailed()
            }
        }
        appScope.launch {
            reminderScheduler.rescheduleAll(habitRepository.getHabitsWithReminders())
            val settings = settingsRepository.currentSettings()
            streakEveningScheduler.schedule(
                settings.streakEveningEnabled,
                settings.streakEveningTime
            )
            cloudSyncCoordinator.requestSync()
        }
    }

    companion object {
        private const val TAG = "HabitAds"
    }
}
