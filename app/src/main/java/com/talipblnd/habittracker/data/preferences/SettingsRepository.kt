package com.talipblnd.habittracker.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.talipblnd.habittracker.domain.FirstDayOfWeek
import com.talipblnd.habittracker.domain.StreakEvening
import com.talipblnd.habittracker.domain.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val firstDayOfWeek: FirstDayOfWeek = FirstDayOfWeek.MONDAY,
    val streakEveningEnabled: Boolean = true,
    val streakEveningMinuteOfDay: Int = StreakEvening.DEFAULT_MINUTE_OF_DAY
) {
    val streakEveningTime: LocalTime
        get() = LocalTime.ofSecondOfDay((streakEveningMinuteOfDay.coerceIn(0, 24 * 60 - 1)) * 60L)
}

@Singleton
class SettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private val themeKey = stringPreferencesKey("theme_mode")
    private val firstDayKey = stringPreferencesKey("first_day_of_week")
    private val eveningEnabledKey = booleanPreferencesKey("streak_evening_enabled")
    private val eveningMinuteKey = intPreferencesKey("streak_evening_minute_of_day")
    private val onboardingCompletedKey = booleanPreferencesKey("onboarding_completed")

    val settings: Flow<AppSettings> = dataStore.data.map { prefs ->
        AppSettings(
            themeMode = prefs[themeKey]?.let {
                runCatching { ThemeMode.valueOf(it) }.getOrDefault(ThemeMode.SYSTEM)
            } ?: ThemeMode.SYSTEM,
            firstDayOfWeek = prefs[firstDayKey]?.let {
                runCatching { FirstDayOfWeek.valueOf(it) }.getOrDefault(FirstDayOfWeek.MONDAY)
            } ?: FirstDayOfWeek.MONDAY,
            streakEveningEnabled = prefs[eveningEnabledKey] ?: true,
            streakEveningMinuteOfDay = prefs[eveningMinuteKey] ?: StreakEvening.DEFAULT_MINUTE_OF_DAY
        )
    }

    /** Device-local only; not part of SyncablePrefs / PrefsSyncBridge. */
    val onboardingCompleted: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[onboardingCompletedKey] ?: false
    }

    suspend fun currentSettings(): AppSettings = settings.first()

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { it[onboardingCompletedKey] = completed }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[themeKey] = mode.name }
    }

    suspend fun setFirstDayOfWeek(day: FirstDayOfWeek) {
        dataStore.edit { it[firstDayKey] = day.name }
    }

    suspend fun setStreakEveningEnabled(enabled: Boolean) {
        dataStore.edit { it[eveningEnabledKey] = enabled }
    }

    suspend fun setStreakEveningMinuteOfDay(minuteOfDay: Int) {
        dataStore.edit {
            it[eveningMinuteKey] = minuteOfDay.coerceIn(0, 24 * 60 - 1)
        }
    }

    suspend fun replaceAll(
        themeMode: ThemeMode,
        firstDayOfWeek: FirstDayOfWeek,
        streakEveningEnabled: Boolean,
        streakEveningMinuteOfDay: Int
    ) {
        dataStore.edit {
            it[themeKey] = themeMode.name
            it[firstDayKey] = firstDayOfWeek.name
            it[eveningEnabledKey] = streakEveningEnabled
            it[eveningMinuteKey] = streakEveningMinuteOfDay.coerceIn(0, 24 * 60 - 1)
        }
    }
}
