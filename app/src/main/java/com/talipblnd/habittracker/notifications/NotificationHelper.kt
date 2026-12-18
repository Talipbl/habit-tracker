package com.talipblnd.habittracker.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import com.talipblnd.habittracker.R
import com.talipblnd.habittracker.ui.locale.AppLocale

object NotificationHelper {
    const val STREAK_EVENING_CHANNEL_ID = "streak_evening"

    fun channelId(habitId: Long): String = "habit_reminders_$habitId"

    fun resolveSoundUri(raw: String?): Uri {
        val defaultUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        if (raw.isNullOrBlank()) return defaultUri
        return runCatching {
            val uri = Uri.parse(raw)
            if (uri.scheme.isNullOrBlank()) defaultUri else uri
        }.getOrDefault(defaultUri)
    }

    fun ensureHabitChannel(context: Context, habitId: Long, soundUri: String?) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val id = channelId(habitId)
        val uri = resolveSoundUri(soundUri)
        val localized = AppLocale.wrap(context)
        val name = localized.getString(R.string.notification_channel_name)
        val description = localized.getString(R.string.notification_channel_desc)
        val existing = manager.getNotificationChannel(id)
        if (existing != null && (
                existing.sound?.toString() != uri.toString() ||
                    NotificationChannelLabels.needsRefresh(
                        existing.name,
                        existing.description,
                        name,
                        description
                    )
                )
        ) {
            manager.deleteNotificationChannel(id)
        }
        val channel = NotificationChannel(
            id,
            name,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            this.description = description
            setSound(
                uri,
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
        }
        manager.createNotificationChannel(channel)
    }

    fun deleteHabitChannel(context: Context, habitId: Long) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.deleteNotificationChannel(channelId(habitId))
    }

    fun ensureStreakEveningChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val localized = AppLocale.wrap(context)
        val name = localized.getString(R.string.streak_evening_channel_name)
        val description = localized.getString(R.string.streak_evening_channel_desc)
        val existing = manager.getNotificationChannel(STREAK_EVENING_CHANNEL_ID)
        if (existing != null && NotificationChannelLabels.needsRefresh(
                existing.name,
                existing.description,
                name,
                description
            )
        ) {
            manager.deleteNotificationChannel(STREAK_EVENING_CHANNEL_ID)
        }
        val channel = NotificationChannel(
            STREAK_EVENING_CHANNEL_ID,
            name,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            this.description = description
        }
        manager.createNotificationChannel(channel)
    }
}
