package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ExamEntity::class,
        FocusSessionEntity::class,
        MockAttemptEntity::class,
        ChapterProgressEntity::class,
        BookmarkedChannelEntity::class,
        RoutineCheckEntity::class,
        MistakeNoteEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `mistake_notes` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `testId` TEXT NOT NULL,
                        `testTitle` TEXT NOT NULL,
                        `subject` TEXT NOT NULL,
                        `questionText` TEXT NOT NULL,
                        `userAnswerText` TEXT NOT NULL,
                        `correctAnswerText` TEXT NOT NULL,
                        `explanation` TEXT NOT NULL,
                        `personalNote` TEXT NOT NULL DEFAULT '',
                        `isMastered` INTEGER NOT NULL DEFAULT 0,
                        `wrongCount` INTEGER NOT NULL DEFAULT 1,
                        `lastMissedAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "topper_focus_db",
                ).addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
