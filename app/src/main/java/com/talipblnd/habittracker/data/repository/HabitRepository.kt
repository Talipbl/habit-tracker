package com.talipblnd.habittracker.data.repository

import com.talipblnd.habittracker.data.local.HabitDao
import com.talipblnd.habittracker.data.local.HabitLogEntity
import com.talipblnd.habittracker.data.local.toDomain
import com.talipblnd.habittracker.data.local.toEntity
import com.talipblnd.habittracker.data.sync.SyncRequester
import com.talipblnd.habittracker.domain.GameDifficultyStore
import com.talipblnd.habittracker.domain.Habit
import com.talipblnd.habittracker.domain.HabitStats
import com.talipblnd.habittracker.domain.HabitWithStatus
import com.talipblnd.habittracker.domain.RescueOffer
import com.talipblnd.habittracker.domain.StreakCalculator
import com.talipblnd.habittracker.domain.StreakRescueCalculator
import com.talipblnd.habittracker.domain.TokenWallet
import com.talipblnd.habittracker.domain.TrophyEvaluator
import com.talipblnd.habittracker.domain.TrophySnapshot
import com.talipblnd.habittracker.domain.TrophyUnlock
import com.talipblnd.habittracker.domain.TrophyUnlockStore
import com.talipblnd.habittracker.domain.isScheduledOn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton

data class HabitSave(
    val id: Long,
    val newTrophies: List<TrophyUnlock>
)

@Singleton
class HabitRepository @Inject constructor(
    private val dao: HabitDao,
    private val trophyStore: TrophyUnlockStore,
    private val tokenWallet: TokenWallet,
    private val gameDifficultyStore: GameDifficultyStore,
    private val syncRequester: Provider<SyncRequester>
) {
    fun observeActiveHabits(): Flow<List<Habit>> =
        dao.observeActiveHabits().map { list -> list.map { it.toDomain() } }

    fun observeAllHabits(): Flow<List<Habit>> =
        dao.observeAllHabits().map { list -> list.map { it.toDomain() } }

    fun observeCompletedDatesByHabit(): Flow<Map<Long, Set<LocalDate>>> =
        dao.observeAllLogs().map { logs ->
            logs.groupBy { it.habitId }.mapValues { (_, rows) ->
                rows.map { LocalDate.ofEpochDay(it.dateEpochDay) }.toSet()
            }
        }

    fun observeUnlockedTrophies(): Flow<Set<String>> = trophyStore.observeUnlocked()

    fun observeTokenBalance(): Flow<Int> = tokenWallet.observeBalance()

    fun observeGameTier(month: YearMonth = YearMonth.now()) =
        gameDifficultyStore.observeTier(month)

    fun observeArchivedHabits(): Flow<List<Habit>> =
        dao.observeArchivedHabits().map { list -> list.map { it.toDomain() } }

    fun observeHabit(id: Long): Flow<Habit?> =
        dao.observeHabit(id).map { it?.toDomain() }

    fun observeTodayWithStreaks(today: LocalDate = LocalDate.now()): Flow<List<HabitWithStatus>> {
        return combine(
            dao.observeActiveHabits(),
            dao.observeAllLogs()
        ) { habitEntities, allLogs ->
            val logsByHabit = allLogs.groupBy { it.habitId }
            habitEntities.map { it.toDomain() }
                .filter { it.isScheduledOn(today) }
                .map { habit ->
                    val dates = logsByHabit[habit.id]
                        ?.map { LocalDate.ofEpochDay(it.dateEpochDay) }
                        ?.toSet()
                        .orEmpty()
                    HabitWithStatus(
                        habit = habit,
                        completedToday = dates.contains(today),
                        currentStreak = StreakCalculator.currentStreak(habit, dates, today),
                        rescueGapDays = StreakRescueCalculator.offer(habit, dates, today)?.cost ?: 0
                    )
                }
        }
    }

    fun observeHabitLogs(habitId: Long): Flow<Set<LocalDate>> =
        dao.observeLogsForHabit(habitId).map { logs ->
            logs.map { LocalDate.ofEpochDay(it.dateEpochDay) }.toSet()
        }

    fun observeHabitDetail(
        habitId: Long,
        today: LocalDate = LocalDate.now()
    ): Flow<Pair<Habit?, HabitStats>> {
        return combine(
            dao.observeHabit(habitId),
            dao.observeLogsForHabit(habitId)
        ) { entity, logs ->
            val habit = entity?.toDomain()
            if (habit == null) {
                Pair(null, HabitStats(0, 0, 0f, 0f))
            } else {
                val dates = logs.map { LocalDate.ofEpochDay(it.dateEpochDay) }.toSet()
                val stats = HabitStats(
                    currentStreak = StreakCalculator.currentStreak(habit, dates, today),
                    longestStreak = StreakCalculator.longestStreak(habit, dates),
                    rateLast7Days = StreakCalculator.completionRate(habit, dates, today, 7),
                    rateLast30Days = StreakCalculator.completionRate(habit, dates, today, 30)
                )
                Pair(habit, stats)
            }
        }
    }

    suspend fun upsertHabit(habit: Habit): HabitSave {
        val now = System.currentTimeMillis()
        val withMeta = habit.copy(
            syncId = habit.syncId.ifBlank { UUID.randomUUID().toString() },
            updatedAtEpochMs = now
        )
        val id = dao.upsertHabit(withMeta.toEntity())
        requestSync()
        return HabitSave(id, persistNewTrophies(LocalDate.now()))
    }

    suspend fun setArchived(id: Long, archived: Boolean) {
        dao.setArchived(id, archived, System.currentTimeMillis())
        requestSync()
    }

    suspend fun deleteHabit(id: Long) {
        val now = System.currentTimeMillis()
        dao.softDeleteHabit(id, now)
        dao.softDeleteLogsForHabit(id, now)
        requestSync()
    }

    suspend fun setCompleted(
        habitId: Long,
        date: LocalDate,
        completed: Boolean
    ): List<TrophyUnlock> {
        val now = System.currentTimeMillis()
        val habit = dao.getHabit(habitId) ?: return emptyList()
        if (completed) {
            val existing = dao.getLogIncludingDeleted(habitId, date.toEpochDay())
            dao.upsertLog(
                HabitLogEntity(
                    id = existing?.id ?: 0L,
                    syncId = existing?.syncId ?: UUID.randomUUID().toString(),
                    habitId = habitId,
                    habitSyncId = habit.syncId,
                    dateEpochDay = date.toEpochDay(),
                    completedAtEpochMs = now,
                    updatedAtEpochMs = now,
                    isDeleted = false
                )
            )
        } else {
            dao.softDeleteLog(habitId, date.toEpochDay(), now)
        }
        requestSync()
        return persistNewTrophies(date)
    }

    suspend fun refreshTrophies(today: LocalDate = LocalDate.now()): List<TrophyUnlock> =
        persistNewTrophies(today)

    private suspend fun persistNewTrophies(today: LocalDate): List<TrophyUnlock> {
        val habits = dao.observeAllHabits().first().map { it.toDomain() }
        val logs = dao.observeAllLogs().first()
        val byHabit = logs.groupBy { it.habitId }.mapValues { (_, rows) ->
            rows.map { LocalDate.ofEpochDay(it.dateEpochDay) }.toSet()
        }
        val newly = TrophyEvaluator.newlyUnlocked(
            TrophySnapshot(
                habits = habits,
                completedDatesByHabit = byHabit,
                today = today,
                alreadyUnlocked = trophyStore.unlockedKeys()
            )
        )
        if (newly.isNotEmpty()) {
            trophyStore.addUnlocked(newly.map { it.key })
            tokenWallet.add(newly.size)
            requestSync()
        }
        return newly
    }

    suspend fun rescueOffer(
        habitId: Long,
        today: LocalDate = LocalDate.now()
    ): RescueOffer? {
        val habit = getHabit(habitId) ?: return null
        val dates = observeHabitLogs(habitId).first()
        return StreakRescueCalculator.offer(habit, dates, today)
    }

    suspend fun rescueWithTokens(
        habitId: Long,
        today: LocalDate = LocalDate.now()
    ): Boolean {
        val offer = rescueOffer(habitId, today) ?: return false
        if (!tokenWallet.trySpend(offer.cost)) return false
        fillMissingDates(habitId, offer.missingDates)
        persistNewTrophies(today)
        requestSync()
        return true
    }

    suspend fun rescueWithGames(
        habitId: Long,
        today: LocalDate = LocalDate.now()
    ): Boolean {
        val offer = rescueOffer(habitId, today) ?: return false
        fillMissingDates(habitId, offer.missingDates)
        gameDifficultyStore.bumpAfterSuccessfulGameRescue(YearMonth.from(today))
        persistNewTrophies(today)
        requestSync()
        return true
    }

    private suspend fun fillMissingDates(habitId: Long, dates: List<LocalDate>) {
        val now = System.currentTimeMillis()
        val habit = dao.getHabit(habitId) ?: return
        dates.forEach { day ->
            val existing = dao.getLogIncludingDeleted(habitId, day.toEpochDay())
            dao.upsertLog(
                HabitLogEntity(
                    id = existing?.id ?: 0L,
                    syncId = existing?.syncId ?: UUID.randomUUID().toString(),
                    habitId = habitId,
                    habitSyncId = habit.syncId,
                    dateEpochDay = day.toEpochDay(),
                    completedAtEpochMs = now,
                    updatedAtEpochMs = now,
                    isDeleted = false
                )
            )
        }
    }

    suspend fun getHabitsWithReminders(): List<Habit> =
        dao.getHabitsWithReminders().map { it.toDomain() }

    suspend fun getHabit(id: Long): Habit? = dao.getHabit(id)?.toDomain()

    private fun requestSync() {
        runCatching { syncRequester.get().requestSync() }
    }
}
