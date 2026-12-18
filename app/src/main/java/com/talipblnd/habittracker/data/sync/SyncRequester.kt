package com.talipblnd.habittracker.data.sync

/** Fire-and-forget request to push/reconcile after a local mutation. */
fun interface SyncRequester {
    fun requestSync()
}
