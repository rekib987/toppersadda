package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exams")
data class ExamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val targetEpochMillis: Long,
    val colorIndex: Int = 0,
    val remindersEnabled: Boolean = true,
    val isPrimary: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String,
    val durationMinutes: Int,
    val modeLabel: String,
    val completedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "mock_attempts")
data class MockAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val testId: String,
    val testTitle: String,
    val subject: String,
    val score: Int,
    val maxScore: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val skippedCount: Int,
    val timeTakenSeconds: Int,
    val markingScheme: String,
    val attemptedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "chapter_progress")
data class ChapterProgressEntity(
    @PrimaryKey val chapterId: String,
    val isCompleted: Boolean,
    val updatedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "bookmarked_channels")
data class BookmarkedChannelEntity(
    @PrimaryKey val channelId: String,
    val bookmarkedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "routine_checks", primaryKeys = ["itemId", "dateKey"])
data class RoutineCheckEntity(
    val itemId: String,
    val dateKey: String,
    val isChecked: Boolean,
)

@Entity(tableName = "mistake_notes")
data class MistakeNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val testId: String,
    val testTitle: String,
    val subject: String,
    val questionText: String,
    val userAnswerText: String,
    val correctAnswerText: String,
    val explanation: String,
    val personalNote: String = "",
    val isMastered: Boolean = false,
    val wrongCount: Int = 1,
    val lastMissedAtMillis: Long = System.currentTimeMillis(),
)
