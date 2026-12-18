package com.talipblnd.habittracker.ads

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Coordinates single-flight ad preloading with bounded waiting for callers that arrive
 * before SDK initialization or ad network load finishes.
 */
internal class PendingAdSlot<T : Any>(
    private val maxAgeMillis: Long = Long.MAX_VALUE,
    private val clockMillis: () -> Long = { System.currentTimeMillis() }
) {

    private val lock = Any()
    private var cached: T? = null
    private var loadedAtMillis: Long = 0L
    private var loading: Boolean = false
    private var pending: CompletableDeferred<T?>? = null

    /**
     * Marks a load as in-flight if no fresh ad is cached and no load is currently running.
     * Returns true when the caller should invoke the underlying ad SDK load.
     */
    fun beginLoad(): Boolean = synchronized(lock) {
        if (hasFreshAdLocked() || loading) return false
        cached = null
        loading = true
        if (pending == null || pending?.isCompleted == true) {
            pending = CompletableDeferred()
        }
        true
    }

    fun onLoaded(ad: T) {
        val deferred = synchronized(lock) {
            cached = ad
            loadedAtMillis = clockMillis()
            loading = false
            pending.also { pending = null }
        }
        deferred?.complete(ad)
    }

    fun onFailed() {
        val deferred = synchronized(lock) {
            cached = null
            loading = false
            pending.also { pending = null }
        }
        deferred?.complete(null)
    }

    /**
     * Returns a fresh cached ad immediately, or awaits an in-flight/upcoming load up to
     * [timeoutMillis]. Invokes [triggerLoadIfIdle] when no load is currently running.
     */
    suspend fun takeOrAwait(
        timeoutMillis: Long,
        triggerLoadIfIdle: (() -> Unit)? = null
    ): T? {
        val waitFor: CompletableDeferred<T?>
        val shouldTrigger: Boolean
        synchronized(lock) {
            if (hasFreshAdLocked()) {
                val ad = cached
                cached = null
                return ad
            }
            cached = null
            val existing = pending
            waitFor = if (existing != null && !existing.isCompleted) {
                existing
            } else {
                CompletableDeferred<T?>().also { pending = it }
            }
            shouldTrigger = !loading
        }

        if (shouldTrigger) {
            triggerLoadIfIdle?.invoke()
        }

        val loaded = withTimeoutOrNull(timeoutMillis) { waitFor.await() } ?: return null
        return synchronized(lock) {
            if (cached === loaded && hasFreshAdLocked()) {
                cached = null
                loaded
            } else {
                null
            }
        }
    }

    fun putBack(ad: T) {
        synchronized(lock) {
            if (cached == null) {
                cached = ad
                if (loadedAtMillis == 0L) {
                    loadedAtMillis = clockMillis()
                }
            }
        }
    }

    private fun hasFreshAdLocked(): Boolean {
        if (cached == null) return false
        if (maxAgeMillis == Long.MAX_VALUE) return true
        val age = clockMillis() - loadedAtMillis
        return age in 0 until maxAgeMillis
    }
}
