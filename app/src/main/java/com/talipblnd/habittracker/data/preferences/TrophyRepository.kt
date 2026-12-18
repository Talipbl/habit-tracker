package com.talipblnd.habittracker.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.talipblnd.habittracker.domain.TrophyUnlockStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TrophyRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : TrophyUnlockStore {

    private val unlockedKey = stringSetPreferencesKey("unlocked_trophies")

    override fun observeUnlocked(): Flow<Set<String>> =
        dataStore.data.map { prefs -> prefs[unlockedKey].orEmpty() }

    override suspend fun unlockedKeys(): Set<String> = observeUnlocked().first()

    override suspend fun addUnlocked(keys: Collection<String>) {
        if (keys.isEmpty()) return
        dataStore.edit { prefs ->
            prefs[unlockedKey] = prefs[unlockedKey].orEmpty() + keys.toSet()
        }
    }

    suspend fun replaceUnlocked(keys: Set<String>) {
        dataStore.edit { prefs ->
            prefs[unlockedKey] = keys
        }
    }
}
