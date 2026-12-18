package com.talipblnd.habittracker.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import java.util.UUID

/**
 * Versioned Room migrations. Never use fallbackToDestructiveMigration on the
 * production database.
 */
object HabitMigrations {
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE habits ADD COLUMN reminderSoundUri TEXT")
        }
    }

    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE habits ADD COLUMN syncId TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE habits ADD COLUMN updatedAtEpochMs INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE habits ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0")

            db.execSQL("ALTER TABLE habit_logs ADD COLUMN syncId TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE habit_logs ADD COLUMN habitSyncId TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE habit_logs ADD COLUMN updatedAtEpochMs INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE habit_logs ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0")

            val habitIds = mutableListOf<Pair<Long, String>>()
            db.query("SELECT id, createdAtEpochMs FROM habits").use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow("id")
                val createdIdx = cursor.getColumnIndexOrThrow("createdAtEpochMs")
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idIdx)
                    val created = cursor.getLong(createdIdx)
                    val syncId = UUID.randomUUID().toString()
                    habitIds += id to syncId
                    db.execSQL(
                        "UPDATE habits SET syncId = ?, updatedAtEpochMs = ? WHERE id = ?",
                        arrayOf<Any?>(syncId, created, id)
                    )
                }
            }

            val habitSyncById = habitIds.toMap()
            db.query("SELECT id, habitId, completedAtEpochMs FROM habit_logs").use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow("id")
                val habitIdIdx = cursor.getColumnIndexOrThrow("habitId")
                val completedIdx = cursor.getColumnIndexOrThrow("completedAtEpochMs")
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idIdx)
                    val habitId = cursor.getLong(habitIdIdx)
                    val completed = cursor.getLong(completedIdx)
                    val syncId = UUID.randomUUID().toString()
                    val habitSyncId = habitSyncById[habitId] ?: UUID.randomUUID().toString()
                    db.execSQL(
                        "UPDATE habit_logs SET syncId = ?, habitSyncId = ?, updatedAtEpochMs = ? WHERE id = ?",
                        arrayOf<Any?>(syncId, habitSyncId, completed, id)
                    )
                }
            }

            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS index_habits_syncId ON habits(syncId)"
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS index_habit_logs_syncId ON habit_logs(syncId)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS index_habit_logs_habitSyncId_dateEpochDay " +
                    "ON habit_logs(habitSyncId, dateEpochDay)"
            )
        }
    }

    val ALL: Array<Migration> = arrayOf(MIGRATION_1_2, MIGRATION_2_3)
}
