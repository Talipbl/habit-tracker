package com.talipblnd.habittracker.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.talipblnd.habittracker.domain.GameDifficultyStore
import com.talipblnd.habittracker.domain.GameTier
import com.talipblnd.habittracker.domain.TokenWallet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RewardRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : TokenWallet, GameDifficultyStore {

    private val balanceKey = intPreferencesKey("token_balance")
    private val tierMonthKey = stringPreferencesKey("game_tier_month")
    private val tierKey = stringPreferencesKey("game_tier")

    override fun observeBalance(): Flow<Int> =
        dataStore.data.map { prefs -> prefs[balanceKey] ?: 0 }

    override suspend fun balance(): Int = observeBalance().first()

    override suspend fun add(amount: Int) {
        if (amount <= 0) return
        dataStore.edit { prefs ->
            prefs[balanceKey] = (prefs[balanceKey] ?: 0) + amount
        }
    }

    override suspend fun trySpend(amount: Int): Boolean {
        if (amount <= 0) return true
        var spent = false
        dataStore.edit { prefs ->
            val current = prefs[balanceKey] ?: 0
            if (current >= amount) {
                prefs[balanceKey] = current - amount
                spent = true
            }
        }
        return spent
    }

    override fun observeTier(currentMonth: YearMonth): Flow<GameTier> =
        dataStore.data.map { prefs ->
            val storedMonth = prefs[tierMonthKey]?.let { runCatching { YearMonth.parse(it) }.getOrNull() }
            val storedTier = prefs[tierKey]?.let {
                runCatching { GameTier.valueOf(it) }.getOrDefault(GameTier.EASY)
            } ?: GameTier.EASY
            com.talipblnd.habittracker.domain.GameDifficulty.resolve(storedMonth, storedTier, currentMonth)
        }

    override suspend fun currentTier(currentMonth: YearMonth): GameTier =
        observeTier(currentMonth).first()

    override suspend fun bumpAfterSuccessfulGameRescue(currentMonth: YearMonth) {
        dataStore.edit { prefs ->
            val storedMonth = prefs[tierMonthKey]?.let { runCatching { YearMonth.parse(it) }.getOrNull() }
            val storedTier = prefs[tierKey]?.let {
                runCatching { GameTier.valueOf(it) }.getOrDefault(GameTier.EASY)
            } ?: GameTier.EASY
            val active = com.talipblnd.habittracker.domain.GameDifficulty.resolve(
                storedMonth,
                storedTier,
                currentMonth
            )
            val next = com.talipblnd.habittracker.domain.GameDifficulty.bump(active)
            prefs[tierMonthKey] = currentMonth.toString()
            prefs[tierKey] = next.name
        }
    }

    suspend fun rawTier(): Pair<String?, String?> {
        val prefs = dataStore.data.first()
        return prefs[tierMonthKey] to prefs[tierKey]
    }

    suspend fun replaceRewards(balance: Int, tierMonth: String?, tier: GameTier?) {
        dataStore.edit { prefs ->
            prefs[balanceKey] = balance.coerceAtLeast(0)
            if (tierMonth != null) {
                prefs[tierMonthKey] = tierMonth
            } else {
                prefs.remove(tierMonthKey)
            }
            if (tier != null) {
                prefs[tierKey] = tier.name
            } else {
                prefs.remove(tierKey)
            }
        }
    }
}
