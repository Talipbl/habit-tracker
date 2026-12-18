package com.talipblnd.habittracker.data

import com.talipblnd.habittracker.domain.GameDifficulty
import com.talipblnd.habittracker.domain.GameDifficultyStore
import com.talipblnd.habittracker.domain.GameTier
import com.talipblnd.habittracker.domain.TokenWallet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.time.YearMonth

class MemoryTokenWallet(initial: Int = 0) : TokenWallet {
    private val balance = MutableStateFlow(initial)

    override fun observeBalance(): Flow<Int> = balance

    override suspend fun balance(): Int = balance.value

    override suspend fun add(amount: Int) {
        if (amount > 0) balance.value += amount
    }

    override suspend fun trySpend(amount: Int): Boolean {
        if (amount <= 0) return true
        if (balance.value < amount) return false
        balance.value -= amount
        return true
    }
}

class MemoryGameDifficultyStore : GameDifficultyStore {
    private val month = MutableStateFlow<YearMonth?>(null)
    private val tier = MutableStateFlow(GameTier.EASY)

    override fun observeTier(currentMonth: YearMonth): Flow<GameTier> =
        month.map { GameDifficulty.resolve(it, tier.value, currentMonth) }

    override suspend fun currentTier(currentMonth: YearMonth): GameTier =
        GameDifficulty.resolve(month.value, tier.value, currentMonth)

    override suspend fun bumpAfterSuccessfulGameRescue(currentMonth: YearMonth) {
        val active = GameDifficulty.resolve(month.value, tier.value, currentMonth)
        month.value = currentMonth
        tier.value = GameDifficulty.bump(active)
    }
}
