package com.talipblnd.habittracker.data.sync

import com.talipblnd.habittracker.data.preferences.RewardRepository
import com.talipblnd.habittracker.data.preferences.SettingsRepository
import com.talipblnd.habittracker.data.preferences.TrophyRepository
import com.talipblnd.habittracker.domain.FirstDayOfWeek
import com.talipblnd.habittracker.domain.GameTier
import com.talipblnd.habittracker.domain.SyncablePrefs
import com.talipblnd.habittracker.domain.ThemeMode
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PrefsSyncBridge @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val trophyRepository: TrophyRepository,
    private val rewardRepository: RewardRepository
) : PrefsSyncPort {
    override suspend fun readLocal(updatedAtEpochMs: Long): SyncablePrefs {
        val settings = settingsRepository.currentSettings()
        val trophies = trophyRepository.unlockedKeys()
        val balance = rewardRepository.balance()
        val (month, tier) = rewardRepository.rawTier()
        return SyncablePrefs(
            themeMode = settings.themeMode.name,
            firstDayOfWeek = settings.firstDayOfWeek.name,
            streakEveningEnabled = settings.streakEveningEnabled,
            streakEveningMinuteOfDay = settings.streakEveningMinuteOfDay,
            unlockedTrophies = trophies,
            tokenBalance = balance,
            gameTierMonth = month,
            gameTier = tier,
            updatedAtEpochMs = updatedAtEpochMs
        )
    }

    override suspend fun applyMerged(prefs: SyncablePrefs) {
        val theme = runCatching { ThemeMode.valueOf(prefs.themeMode) }.getOrDefault(ThemeMode.SYSTEM)
        val firstDay = runCatching { FirstDayOfWeek.valueOf(prefs.firstDayOfWeek) }
            .getOrDefault(FirstDayOfWeek.MONDAY)
        settingsRepository.replaceAll(
            themeMode = theme,
            firstDayOfWeek = firstDay,
            streakEveningEnabled = prefs.streakEveningEnabled,
            streakEveningMinuteOfDay = prefs.streakEveningMinuteOfDay
        )
        trophyRepository.replaceUnlocked(prefs.unlockedTrophies)
        rewardRepository.replaceRewards(
            balance = prefs.tokenBalance,
            tierMonth = prefs.gameTierMonth,
            tier = prefs.gameTier?.let { runCatching { GameTier.valueOf(it) }.getOrNull() }
        )
    }
}
