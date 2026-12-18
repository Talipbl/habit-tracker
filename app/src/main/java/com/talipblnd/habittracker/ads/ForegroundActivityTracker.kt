package com.talipblnd.habittracker.ads

import android.app.Activity
import android.app.Application
import android.os.Bundle
import java.lang.ref.WeakReference
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ForegroundActivityTracker @Inject constructor() : Application.ActivityLifecycleCallbacks {

    @Volatile
    private var current: WeakReference<Activity>? = null

    fun currentActivity(): Activity? {
        val activity = current?.get() ?: return null
        return activity.takeIf { !it.isFinishing && !it.isDestroyed }
    }

    fun register(application: Application) {
        application.registerActivityLifecycleCallbacks(this)
    }

    override fun onActivityResumed(activity: Activity) {
        current = WeakReference(activity)
    }

    override fun onActivityPaused(activity: Activity) {
        if (current?.get() === activity) {
            current = null
        }
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
    override fun onActivityDestroyed(activity: Activity) {
        if (current?.get() === activity) {
            current = null
        }
    }
}
