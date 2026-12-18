package com.talipblnd.habittracker.notifications

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.talipblnd.habittracker.MainActivity
import com.talipblnd.habittracker.R
import com.talipblnd.habittracker.data.preferences.SettingsRepository
import com.talipblnd.habittracker.data.repository.HabitRepository
import com.talipblnd.habittracker.domain.StreakEvening
import com.talipblnd.habittracker.ui.locale.AppLocale
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@AndroidEntryPoint
class StreakEveningReceiver : BroadcastReceiver() {

    @Inject lateinit var habitRepository: HabitRepository
    @Inject lateinit var settingsRepository: SettingsRepository
    @Inject lateinit var streakEveningScheduler: StreakEveningScheduler

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_STREAK_EVENING) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = settingsRepository.currentSettings()
                if (settings.streakEveningEnabled) {
                    val today = LocalDate.now()
                    val habits = habitRepository.observeActiveHabits().first()
                    val logs = habitRepository.observeCompletedDatesByHabit().first()
                    val atRisk = StreakEvening.habitsAtStreakRisk(habits, logs, today)
                    if (atRisk.isNotEmpty()) {
                        showNotification(context, atRisk.map { it.title })
                    }
                }
                val latest = settingsRepository.currentSettings()
                streakEveningScheduler.schedule(
                    latest.streakEveningEnabled,
                    latest.streakEveningTime
                )
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun showNotification(context: Context, titles: List<String>) {
        val localized = AppLocale.wrap(context)
        val summary = StreakEvening.summaryTitles(titles)
        val body = buildString {
            append(summary.names.joinToString(", "))
            if (summary.remainingCount > 0) {
                append(
                    localized.getString(
                        R.string.streak_evening_notification_more,
                        summary.remainingCount
                    )
                )
            }
        }
        val openApp = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        NotificationHelper.ensureStreakEveningChannel(localized)
        val notification = NotificationCompat.Builder(
            localized,
            NotificationHelper.STREAK_EVENING_CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(localized.getString(R.string.streak_evening_notification_title))
            .setContentText(
                localized.getString(R.string.streak_evening_notification_body, body)
            )
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    localized.getString(R.string.streak_evening_notification_body, body)
                )
            )
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, notification)
    }

    companion object {
        const val ACTION_STREAK_EVENING = "com.talipblnd.habittracker.ACTION_STREAK_EVENING"
        private const val NOTIFICATION_ID = 0x5E7E40
    }
}
