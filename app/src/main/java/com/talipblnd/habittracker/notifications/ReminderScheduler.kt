package com.talipblnd.habittracker.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.talipblnd.habittracker.MainActivity
import com.talipblnd.habittracker.domain.Habit
import com.talipblnd.habittracker.domain.NextReminder
import com.talipblnd.habittracker.domain.isScheduledOn
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

interface HabitReminderScheduler {
    fun schedule(habit: Habit)
    fun cancel(habitId: Long)
}

class ReminderScheduler(private val context: Context) : HabitReminderScheduler {

    private val alarmManager =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    override fun schedule(habit: Habit) {
        val time = habit.reminderTime ?: run {
            cancel(habit.id)
            return
        }
        if (habit.archived) {
            cancel(habit.id)
            return
        }

        NotificationHelper.ensureHabitChannel(context, habit.id, habit.reminderSoundUri)
        cancel(habit.id)

        val triggerAt = nextTriggerMillis(habit, time)
        val pending = createPendingIntent(habit.id, habit.title, habit.reminderSoundUri)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            } else {
                val show = showAppPendingIntent(habit.id)
                alarmManager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(triggerAt, show),
                    pending
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }

    override fun cancel(habitId: Long) {
        val intent = Intent(context, HabitReminderReceiver::class.java).apply {
            action = HabitReminderReceiver.ACTION_REMIND
        }
        val pending = PendingIntent.getBroadcast(
            context,
            habitId.toInt(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE
        ) ?: return
        alarmManager.cancel(pending)
        pending.cancel()
    }

    fun cancelAndRemoveChannel(habitId: Long) {
        cancel(habitId)
        NotificationHelper.deleteHabitChannel(context, habitId)
    }

    fun rescheduleAll(habits: List<Habit>) {
        habits.forEach { schedule(it) }
    }

    private fun nextTriggerMillis(habit: Habit, time: LocalTime): Long {
        val dateTime = NextReminder.nextDateTime(LocalDateTime.now(), time, habit::isScheduledOn)
        return dateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    private fun createPendingIntent(
        habitId: Long,
        title: String,
        soundUri: String?
    ): PendingIntent {
        val intent = Intent(context, HabitReminderReceiver::class.java).apply {
            action = HabitReminderReceiver.ACTION_REMIND
            putExtra(HabitReminderReceiver.EXTRA_HABIT_ID, habitId)
            putExtra(HabitReminderReceiver.EXTRA_HABIT_TITLE, title)
            putExtra(HabitReminderReceiver.EXTRA_SOUND_URI, soundUri)
        }
        return PendingIntent.getBroadcast(
            context,
            habitId.toInt(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun showAppPendingIntent(habitId: Long): PendingIntent {
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?: Intent(context, MainActivity::class.java)
        return PendingIntent.getActivity(
            context,
            (habitId xor SHOW_REQUEST_XOR).toInt(),
            launch,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    companion object {
        private const val SHOW_REQUEST_XOR = 0x5A170000L
    }
}
