package com.talipblnd.habittracker.ads

import com.talipblnd.habittracker.domain.AdPlacement

/**
 * Shows a fullscreen ad when one is loaded. Returns true only if the user saw the ad.
 * Failures and missing inventory return false (fail-open for callers).
 */
fun interface AdPresenter {
    suspend fun show(placement: AdPlacement): Boolean
}
