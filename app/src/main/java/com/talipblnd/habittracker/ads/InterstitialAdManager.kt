package com.talipblnd.habittracker.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class InterstitialAdManager @Inject constructor(
    @ApplicationContext private val context: Context,
    @Named("interstitialAdUnitId") private val adUnitId: String
) {

    private val mainScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    @Volatile
    private var sdkInitialized: Boolean = false

    @Volatile
    private var loaded: InterstitialAd? = null

    private val loading = AtomicBoolean(false)

    fun onSdkInitialized() {
        sdkInitialized = true
        preload()
    }

    fun preload() {
        if (loaded != null || !loading.compareAndSet(false, true)) return
        mainScope.launch {
            Log.d(TAG, "Loading interstitial ad")
            try {
                InterstitialAd.load(
                    context,
                    adUnitId,
                    AdRequest.Builder().build(),
                    object : InterstitialAdLoadCallback() {
                        override fun onAdLoaded(ad: InterstitialAd) {
                            Log.d(TAG, "Interstitial ad loaded")
                            loaded = ad
                            loading.set(false)
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            Log.w(
                                TAG,
                                "Interstitial ad failed to load: code=${error.code}, message=${error.message}"
                            )
                            loaded = null
                            loading.set(false)
                        }
                    }
                )
            } catch (t: Throwable) {
                Log.w(TAG, "Interstitial ad load threw exception", t)
                loaded = null
                loading.set(false)
            }
        }
    }

    suspend fun show(activity: Activity): Boolean {
        val ad = loaded
        if (ad == null) {
            Log.d(TAG, "Interstitial ad not ready; requesting preload for next attempt")
            if (sdkInitialized) preload()
            return false
        }
        loaded = null
        return withContext(Dispatchers.Main.immediate) {
            suspendCancellableCoroutine { cont ->
                ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                    override fun onAdShowedFullScreenContent() {
                        Log.d(TAG, "Interstitial ad showed")
                    }

                    override fun onAdDismissedFullScreenContent() {
                        Log.d(TAG, "Interstitial ad dismissed")
                        if (cont.isActive) cont.resume(true)
                        preload()
                    }

                    override fun onAdFailedToShowFullScreenContent(error: AdError) {
                        Log.w(
                            TAG,
                            "Interstitial ad failed to show: code=${error.code}, message=${error.message}"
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
    }
}
