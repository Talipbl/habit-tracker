package com.talipblnd.habittracker.notifications

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.talipblnd.habittracker.MainActivity
import com.talipblnd.habittracker.R
import com.talipblnd.habittracker.data.repository.HabitRepository
import com.talipblnd.habittracker.domain.isScheduledOn
import com.talipblnd.habittracker.ui.locale.AppLocale
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@AndroidEntryPoint
class HabitReminderReceiver : BroadcastReceiver() {

    @Inject lateinit var reminderScheduler: ReminderScheduler
    @Inject lateinit var habitRepository: HabitRepository

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_REMIND) return
        val habitId = intent.getLongExtra(EXTRA_HABIT_ID, -1L)
        val fallbackTitle = intent.getStringExtra(EXTRA_HABIT_TITLE).orEmpty()
        val extraSoundUri = intent.getStringExtra(EXTRA_SOUND_URI)
        if (habitId < 0L) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val habit = habitRepository.getHabit(habitId)
                if (habit == null || habit.archived || habit.reminderTime == null) {
                    reminderScheduler.cancel(habitId)
                    return@launch
                }
                if (habit.isScheduledOn(LocalDate.now())) {
                    showNotification(
                        context,
                        habitId,
                        habit.title.ifBlank { fallbackTitle },
                        habit.reminderSoundUri ?: extraSoundUri
                    )
                }
                val latest = habitRepository.getHabit(habitId)
                if (latest == null || latest.archived || latest.reminderTime == null) {
                    reminderScheduler.cancel(habitId)
                } else {
                    reminderScheduler.schedule(latest)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun showNotification(
        context: Context,
        habitId: Long,
        title: String,
        soundUri: String?
    ) {
        val openApp = PendingIntent.getActivity(
            context,
            habitId.toInt(),
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val localized = AppLocale.wrap(context)
        NotificationHelper.ensureHabitChannel(localized, habitId, soundUri)
        val notification = NotificationCompat.Builder(localized, NotificationHelper.channelId(habitId))
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(localized.getString(R.string.reminder_notification_title))
            .setContentText(localized.getString(R.string.reminder_notification_body, title))
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .setSound(NotificationHelper.resolveSoundUri(soundUri))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(habitId.toInt(), notification)
    }

    companion object {
        const val ACTION_REMIND = "com.talipblnd.habittracker.ACTION_REMIND"
        const val EXTRA_HABIT_ID = "habit_id"
        const val EXTRA_HABIT_TITLE = "habit_title"
        const val EXTRA_SOUND_URI = "sound_uri"
    }
}
