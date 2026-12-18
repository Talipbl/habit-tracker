package com.talipblnd.habittracker.ads

import android.util.Log
import com.talipblnd.habittracker.domain.AdPlacement
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdMobAdPresenter @Inject constructor(
    private val activityTracker: ForegroundActivityTracker,
    private val appOpenAdManager: AppOpenAdManager,
    private val interstitialAdManager: InterstitialAdManager
) : AdPresenter {

    override suspend fun show(placement: AdPlacement): Boolean {
        return when (placement) {
            AdPlacement.APP_OPEN -> appOpenAdManager.show(
                activityProvider = { activityTracker.currentActivity() }
            )
            AdPlacement.RESCUE_INTERSTITIAL -> {
                val activity = activityTracker.currentActivity()
                if (activity == null) {
                    Log.d(TAG, "Skipping interstitial ad: no foreground activity")
                    return false
                }
                interstitialAdManager.show(activity)
            }
        }
    }

    companion object {
        private const val TAG = "HabitAds"
    }
}
