package com.talipblnd.habittracker.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.talipblnd.habittracker.data.local.HabitDao
import com.talipblnd.habittracker.data.local.HabitDatabase
import com.talipblnd.habittracker.data.local.HabitMigrations
import com.talipblnd.habittracker.notifications.AndroidReminderPermissionChecker
import com.talipblnd.habittracker.notifications.HabitReminderScheduler
import com.talipblnd.habittracker.notifications.ReminderPermissionChecker
import com.talipblnd.habittracker.notifications.ReminderScheduler
import com.talipblnd.habittracker.notifications.StreakEveningScheduler
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): HabitDatabase =
        Room.databaseBuilder(context, HabitDatabase::class.java, "habit_tracker.db")
            .addMigrations(*HabitMigrations.ALL)
            .build()

    @Provides
    fun provideHabitDao(db: HabitDatabase): HabitDao = db.habitDao()

    @Provides
    @Singleton
    fun provideSettingsDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> = context.settingsDataStore

    @Provides
    @Singleton
    fun provideReminderScheduler(
        @ApplicationContext context: Context
    ): ReminderScheduler = ReminderScheduler(context)

    @Provides
    @Singleton
    fun provideHabitReminderScheduler(
        scheduler: ReminderScheduler
    ): HabitReminderScheduler = scheduler

    @Provides
    @Singleton
    fun provideReminderPermissionChecker(
        @ApplicationContext context: Context
    ): ReminderPermissionChecker = AndroidReminderPermissionChecker(context)

    @Provides
    @Singleton
    fun provideStreakEveningScheduler(
        @ApplicationContext context: Context
    ): StreakEveningScheduler = StreakEveningScheduler(context)
}
