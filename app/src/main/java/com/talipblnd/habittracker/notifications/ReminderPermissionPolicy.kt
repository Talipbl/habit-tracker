package com.talipblnd.habittracker.notifications

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat

enum class ReminderPermissionStep {
    RequestNotifications,
    RequestExactAlarm,
    Ready
}

object ReminderPermissionPolicy {
    const val ANDROID_12_S = 31
    const val ANDROID_13_TIRAMISU = 33

    fun nextStep(
        sdkInt: Int,
        notificationsGranted: Boolean,
        exactAlarmsGranted: Boolean
    ): ReminderPermissionStep {
        if (sdkInt >= ANDROID_13_TIRAMISU && !notificationsGranted) {
            return ReminderPermissionStep.RequestNotifications
        }
        if (sdkInt >= ANDROID_12_S && !exactAlarmsGranted) {
            return ReminderPermissionStep.RequestExactAlarm
        }
        return ReminderPermissionStep.Ready
    }

    fun isReady(
        sdkInt: Int,
        notificationsGranted: Boolean,
        exactAlarmsGranted: Boolean
    ): Boolean = nextStep(sdkInt, notificationsGranted, exactAlarmsGranted) == ReminderPermissionStep.Ready
}

fun interface ReminderPermissionChecker {
    fun nextStep(): ReminderPermissionStep
}

fun ReminderPermissionChecker.isReady(): Boolean =
    nextStep() == ReminderPermissionStep.Ready

class AndroidReminderPermissionChecker(
    private val context: Context
) : ReminderPermissionChecker {
    override fun nextStep(): ReminderPermissionStep = ReminderPermissionPolicy.nextStep(
        sdkInt = Build.VERSION.SDK_INT,
        notificationsGranted = hasNotificationPermission(context),
        exactAlarmsGranted = hasExactAlarmPermission(context)
    )
}

fun hasNotificationPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

fun hasExactAlarmPermission(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
    return alarmManager?.canScheduleExactAlarms() ?: false
}

fun appNotificationSettingsIntent(context: Context): Intent =
    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
    }

@RequiresApi(Build.VERSION_CODES.S)
fun exactAlarmSettingsIntent(context: Context): Intent =
    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
        data = Uri.parse("package:${context.packageName}")
    }
