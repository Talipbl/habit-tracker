package com.talipblnd.habittracker.ads

import com.talipblnd.habittracker.domain.AdPlacement
import kotlinx.coroutines.CancellationException
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Attempts at most one App Open ad per process lifetime (cold start / process recreate).
 * Daily cap is enforced by [AdImpressionController].
 */
@Singleton
class AppOpenAdCoordinator @Inject constructor(
    private val impressions: AdImpressionController
) {

    private val triedThisProcess = AtomicBoolean(false)

    suspend fun onColdStart() {
        if (!triedThisProcess.compareAndSet(false, true)) return
        try {
            impressions.showIfAllowed(AdPlacement.APP_OPEN)
        } catch (ce: CancellationException) {
            triedThisProcess.set(false)
            throw ce
        }
    }

    /** Test seam */
    internal fun resetProcessFlagForTests() {
        triedThisProcess.set(false)
    }
}
