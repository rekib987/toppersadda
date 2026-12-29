package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Exams
    @Query("SELECT * FROM exams ORDER BY isPrimary DESC, targetEpochMillis ASC")
    fun observeExams(): Flow<List<ExamEntity>>

    @Query("SELECT * FROM exams ORDER BY isPrimary DESC, targetEpochMillis ASC")
    suspend fun getExamsSnapshot(): List<ExamEntity>

    @Query("SELECT * FROM exams WHERE remindersEnabled = 1")
    suspend fun getExamsWithReminders(): List<ExamEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExam(exam: ExamEntity): Long

    @Update
    suspend fun updateExam(exam: ExamEntity)

    @Query("UPDATE exams SET isPrimary = 0")
    suspend fun clearPrimaryExams()

    @Query("UPDATE exams SET isPrimary = 1 WHERE id = :examId")
    suspend fun setPrimaryExam(examId: Long)

    @Query("DELETE FROM exams WHERE id = :examId")
    suspend fun deleteExam(examId: Long)

    // Focus sessions
    @Query("SELECT * FROM focus_sessions ORDER BY completedAtMillis DESC")
    fun observeFocusSessions(): Flow<List<FocusSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFocusSession(session: FocusSessionEntity): Long

    @Query("DELETE FROM focus_sessions WHERE id = :sessionId")
    suspend fun deleteFocusSession(sessionId: Long)

    // Mock attempts
    @Query("SELECT * FROM mock_attempts ORDER BY attemptedAtMillis DESC")
    fun observeMockAttempts(): Flow<List<MockAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMockAttempt(attempt: MockAttemptEntity): Long

    // Chapter progress
    @Query("SELECT * FROM chapter_progress")
    fun observeChapterProgress(): Flow<List<ChapterProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChapterProgress(progress: ChapterProgressEntity)

    // Bookmarked channels
    @Query("SELECT * FROM bookmarked_channels")
    fun observeBookmarkedChannels(): Flow<List<BookmarkedChannelEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addBookmark(bookmark: BookmarkedChannelEntity)

    @Query("DELETE FROM bookmarked_channels WHERE channelId = :channelId")
    suspend fun removeBookmark(channelId: String)

    // Routine checklist
    @Query("SELECT * FROM routine_checks WHERE dateKey = :dateKey")
    fun observeRoutineChecks(dateKey: String): Flow<List<RoutineCheckEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoutineCheck(check: RoutineCheckEntity)

    // Mistake notebook
    @Query("SELECT * FROM mistake_notes ORDER BY isMastered ASC, lastMissedAtMillis DESC")
    fun observeMistakeNotes(): Flow<List<MistakeNoteEntity>>

    @Query("SELECT * FROM mistake_notes WHERE questionText = :questionText LIMIT 1")
    suspend fun findMistakeByQuestion(questionText: String): MistakeNoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMistakeNote(note: MistakeNoteEntity): Long

    @Update
    suspend fun updateMistakeNote(note: MistakeNoteEntity)

    @Query("UPDATE mistake_notes SET isMastered = :mastered WHERE id = :id")
    suspend fun setMistakeMastered(id: Long, mastered: Boolean)

    @Query("UPDATE mistake_notes SET personalNote = :personalNote WHERE id = :id")
    suspend fun updateMistakePersonalNote(id: Long, personalNote: String)

    @Query("DELETE FROM mistake_notes WHERE id = :id")
    suspend fun deleteMistakeNote(id: Long)

    @Query("DELETE FROM mistake_notes WHERE isMastered = 1")
    suspend fun clearMasteredMistakes()
}
