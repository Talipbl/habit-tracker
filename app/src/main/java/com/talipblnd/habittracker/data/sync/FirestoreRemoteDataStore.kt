package com.talipblnd.habittracker.data.sync

import com.talipblnd.habittracker.domain.FrequencyType
import com.talipblnd.habittracker.domain.SyncableHabit
import com.talipblnd.habittracker.domain.SyncableLog
import com.talipblnd.habittracker.domain.SyncablePrefs
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreRemoteDataStore @Inject constructor(
    private val firestore: FirebaseFirestore
) : RemoteDataStore {

    override suspend fun fetchHabits(uid: String): List<SyncableHabit> {
        val snap = userCol(uid).collection(COL_HABITS).get().await()
        return snap.documents.mapNotNull { doc ->
            val data = doc.data ?: return@mapNotNull null
            SyncableHabit(
                syncId = doc.id,
                title = data["title"] as? String ?: return@mapNotNull null,
                colorArgb = (data["colorArgb"] as? Number)?.toLong() ?: 0L,
                iconKey = data["iconKey"] as? String ?: "check",
                frequencyType = runCatching {
                    FrequencyType.valueOf(data["frequencyType"] as? String ?: "DAILY")
                }.getOrDefault(FrequencyType.DAILY),
                weekdaysMask = (data["weekdaysMask"] as? Number)?.toInt() ?: 0,
                reminderMinuteOfDay = (data["reminderMinuteOfDay"] as? Number)?.toInt(),
                reminderSoundUri = data["reminderSoundUri"] as? String,
                archived = data["archived"] as? Boolean ?: false,
                createdAtEpochMs = (data["createdAtEpochMs"] as? Number)?.toLong() ?: 0L,
                updatedAtEpochMs = (data["updatedAtEpochMs"] as? Number)?.toLong() ?: 0L,
                isDeleted = data["isDeleted"] as? Boolean ?: false
            )
        }
    }

    override suspend fun fetchLogs(uid: String): List<SyncableLog> {
        val snap = userCol(uid).collection(COL_LOGS).get().await()
        return snap.documents.mapNotNull { doc ->
            val data = doc.data ?: return@mapNotNull null
            SyncableLog(
                syncId = doc.id,
                habitSyncId = data["habitSyncId"] as? String ?: return@mapNotNull null,
                dateEpochDay = (data["dateEpochDay"] as? Number)?.toLong() ?: return@mapNotNull null,
                completedAtEpochMs = (data["completedAtEpochMs"] as? Number)?.toLong() ?: 0L,
                updatedAtEpochMs = (data["updatedAtEpochMs"] as? Number)?.toLong() ?: 0L,
                isDeleted = data["isDeleted"] as? Boolean ?: false
            )
        }
    }

    override suspend fun fetchPrefs(uid: String): SyncablePrefs? {
        val doc = userCol(uid).collection(COL_PREFS).document(DOC_APP).get().await()
        if (!doc.exists()) return null
        val data = doc.data ?: return null
        @Suppress("UNCHECKED_CAST")
        val trophies = (data["unlockedTrophies"] as? List<*>)?.mapNotNull { it as? String }?.toSet()
            .orEmpty()
        return SyncablePrefs(
            themeMode = data["themeMode"] as? String ?: "SYSTEM",
            firstDayOfWeek = data["firstDayOfWeek"] as? String ?: "MONDAY",
            streakEveningEnabled = data["streakEveningEnabled"] as? Boolean ?: true,
            streakEveningMinuteOfDay = (data["streakEveningMinuteOfDay"] as? Number)?.toInt()
                ?: (21 * 60),
            unlockedTrophies = trophies,
            tokenBalance = (data["tokenBalance"] as? Number)?.toInt() ?: 0,
            gameTierMonth = data["gameTierMonth"] as? String,
            gameTier = data["gameTier"] as? String,
            updatedAtEpochMs = (data["updatedAtEpochMs"] as? Number)?.toLong() ?: 0L
        )
    }

    override suspend fun upsertHabits(uid: String, habits: List<SyncableHabit>) {
        if (habits.isEmpty()) return
        val batch = firestore.batch()
        habits.forEach { habit ->
            val ref = userCol(uid).collection(COL_HABITS).document(habit.syncId)
            batch.set(
                ref,
                mapOf(
                    "title" to habit.title,
                    "colorArgb" to habit.colorArgb,
                    "iconKey" to habit.iconKey,
                    "frequencyType" to habit.frequencyType.name,
                    "weekdaysMask" to habit.weekdaysMask,
                    "reminderMinuteOfDay" to habit.reminderMinuteOfDay,
                    "reminderSoundUri" to habit.reminderSoundUri,
                    "archived" to habit.archived,
                    "createdAtEpochMs" to habit.createdAtEpochMs,
                    "updatedAtEpochMs" to habit.updatedAtEpochMs,
                    "isDeleted" to habit.isDeleted
                ),
                SetOptions.merge()
            )
        }
        batch.commit().await()
    }

    override suspend fun upsertLogs(uid: String, logs: List<SyncableLog>) {
        if (logs.isEmpty()) return
        val batch = firestore.batch()
        logs.forEach { log ->
            val ref = userCol(uid).collection(COL_LOGS).document(log.syncId)
            batch.set(
                ref,
                mapOf(
                    "habitSyncId" to log.habitSyncId,
                    "dateEpochDay" to log.dateEpochDay,
                    "completedAtEpochMs" to log.completedAtEpochMs,
                    "updatedAtEpochMs" to log.updatedAtEpochMs,
                    "isDeleted" to log.isDeleted
                ),
                SetOptions.merge()
            )
        }
        batch.commit().await()
    }

    override suspend fun upsertPrefs(uid: String, prefs: SyncablePrefs) {
        userCol(uid).collection(COL_PREFS).document(DOC_APP).set(
            mapOf(
                "themeMode" to prefs.themeMode,
                "firstDayOfWeek" to prefs.firstDayOfWeek,
                "streakEveningEnabled" to prefs.streakEveningEnabled,
                "streakEveningMinuteOfDay" to prefs.streakEveningMinuteOfDay,
                "unlockedTrophies" to prefs.unlockedTrophies.toList(),
                "tokenBalance" to prefs.tokenBalance,
                "gameTierMonth" to prefs.gameTierMonth,
                "gameTier" to prefs.gameTier,
                "updatedAtEpochMs" to prefs.updatedAtEpochMs
            ),
            SetOptions.merge()
        ).await()
    }

    private fun userCol(uid: String) = firestore.collection(COL_USERS).document(uid)

    private companion object {
        const val COL_USERS = "users"
        const val COL_HABITS = "habits"
        const val COL_LOGS = "logs"
        const val COL_PREFS = "prefs"
        const val DOC_APP = "app"
    }
}
