package com.talipblnd.habittracker.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.talipblnd.habittracker.domain.AdFrequencyPolicy
import com.talipblnd.habittracker.domain.AdFrequencyState
import com.talipblnd.habittracker.domain.AdPlacement
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdFrequencyRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {

    private val dayKey = stringPreferencesKey("ad_freq_day")
    private val appOpenKey = booleanPreferencesKey("ad_freq_app_open")
    private val rescueCountKey = intPreferencesKey("ad_freq_rescue_count")

    suspend fun snapshot(today: LocalDate): AdFrequencyState {
        val prefs = dataStore.data.first()
        val storedDay = prefs[dayKey]?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        val stored = AdFrequencyState(
            day = storedDay ?: today,
            appOpenShown = prefs[appOpenKey] ?: false,
            rescueShownCount = prefs[rescueCountKey] ?: 0
        )
        return AdFrequencyPolicy.normalize(stored, today)
    }

    suspend fun recordShown(placement: AdPlacement, today: LocalDate) {
        dataStore.edit { prefs ->
            val storedDay = prefs[dayKey]?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            val stored = AdFrequencyState(
                day = storedDay ?: today,
                appOpenShown = prefs[appOpenKey] ?: false,
                rescueShownCount = prefs[rescueCountKey] ?: 0
            )
            val next = AdFrequencyPolicy.recordShown(placement, today, stored)
            prefs[dayKey] = next.day.toString()
            prefs[appOpenKey] = next.appOpenShown
            prefs[rescueCountKey] = next.rescueShownCount
        }
    }
}
