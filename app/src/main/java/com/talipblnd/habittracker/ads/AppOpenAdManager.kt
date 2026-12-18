package com.talipblnd.habittracker.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class AppOpenAdManager @Inject constructor(
    @ApplicationContext private val context: Context,
    @Named("appOpenAdUnitId") private val adUnitId: String
) {

    private val mainScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val slot = PendingAdSlot<AppOpenAd>(maxAgeMillis = APP_OPEN_MAX_AGE_MILLIS)

    @Volatile
    private var sdkInitialized: Boolean = false

    fun onSdkInitialized() {
        sdkInitialized = true
        preload()
    }

    fun onSdkInitFailed() {
        slot.onFailed()
    }

    fun preload() {
        if (!slot.beginLoad()) return
        mainScope.launch {
            Log.d(TAG, "Loading App Open ad")
            try {
                AppOpenAd.load(
                    context,
                    adUnitId,
                    AdRequest.Builder().build(),
                    object : AppOpenAd.AppOpenAdLoadCallback() {
                        override fun onAdLoaded(ad: AppOpenAd) {
                            Log.d(TAG, "App Open ad loaded")
                            slot.onLoaded(ad)
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            Log.w(
                                TAG,
                                "App Open ad failed to load: code=${error.code}, message=${error.message}"
                            )
                            slot.onFailed()
                        }
                    }
                )
            } catch (t: Throwable) {
                Log.w(TAG, "App Open ad load threw exception", t)
                slot.onFailed()
            }
        }
    }

    suspend fun show(
        activityProvider: () -> Activity?,
        loadTimeoutMillis: Long = DEFAULT_LOAD_TIMEOUT_MILLIS
    ): Boolean {
        val ad = slot.takeOrAwait(
            timeoutMillis = loadTimeoutMillis,
            triggerLoadIfIdle = { if (sdkInitialized) preload() }
        )
        if (ad == null) {
            Log.d(TAG, "App Open ad unavailable within ${loadTimeoutMillis}ms")
            return false
        }
        return withContext(Dispatchers.Main.immediate) {
            val activity = activityProvider()
            if (activity == null) {
                Log.d(TAG, "App Open ad loaded, but no foreground activity — keeping cached")
                slot.putBack(ad)
                return@withContext false
            }
            suspendCancellableCoroutine { cont ->
                ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                    override fun onAdShowedFullScreenContent() {
                        Log.d(TAG, "App Open ad showed")
                    }

                    override fun onAdDismissedFullScreenContent() {
                        Log.d(TAG, "App Open ad dismissed")
                        if (cont.isActive) cont.resume(true)
                        preload()
                    }

                    override fun onAdFailedToShowFullScreenContent(error: AdError) {
                        Log.w(
                            TAG,
                            "App Open ad failed to show: code=${error.code}, message=${error.message}"
                        )
                        if (cont.isActive) cont.resume(false)
                        preload()
                    }
                }
                ad.show(activity)
            }
        }
    }

    companion object {
        private const val TAG = "HabitAds"
        private const val APP_OPEN_MAX_AGE_MILLIS = 4L * 60 * 60 * 1_000
        const val DEFAULT_LOAD_TIMEOUT_MILLIS = 5_000L
    }
}
