package com.talipblnd.habittracker.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.talipblnd.habittracker.MainActivity
import com.talipblnd.habittracker.domain.StreakEvening
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class StreakEveningScheduler(private val context: Context) {

    private val alarmManager =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun schedule(enabled: Boolean, eveningTime: LocalTime) {
        cancel()
        if (!enabled) return
        NotificationHelper.ensureStreakEveningChannel(context)
        val triggerAt = StreakEvening.nextEveningTrigger(LocalDateTime.now(), eveningTime)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        val pending = createPendingIntent()
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            } else {
                val show = PendingIntent.getActivity(
                    context,
                    SHOW_REQUEST_CODE,
                    context.packageManager.getLaunchIntentForPackage(context.packageName)
                        ?: Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
                alarmManager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(triggerAt, show),
                    pending
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }

    fun cancel() {
        val pending = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            Intent(context, StreakEveningReceiver::class.java).apply {
                action = StreakEveningReceiver.ACTION_STREAK_EVENING
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE
        ) ?: return
        alarmManager.cancel(pending)
        pending.cancel()
    }

    private fun createPendingIntent(): PendingIntent {
        val intent = Intent(context, StreakEveningReceiver::class.java).apply {
            action = StreakEveningReceiver.ACTION_STREAK_EVENING
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    companion object {
        private const val REQUEST_CODE = 0x5E7E41
        private const val SHOW_REQUEST_CODE = 0x5E7E42
    }
}
