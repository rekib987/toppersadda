package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDao
import com.example.data.local.BookmarkedChannelEntity
import com.example.data.local.ChapterProgressEntity
import com.example.data.local.ExamEntity
import com.example.data.local.FocusSessionEntity
import com.example.data.local.MistakeNoteEntity
import com.example.data.local.MockAttemptEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.RoutineCheckEntity
import com.example.data.local.UserPreferences
import com.example.reminders.ExamReminderScheduler
import com.example.widgets.ExamCountdownWidgetProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StudyRepository(
    private val context: Context,
    private val dao: AppDao,
    private val preferencesManager: PreferencesManager,
) {
    val exams: Flow<List<ExamEntity>> = dao.observeExams()
    val focusSessions: Flow<List<FocusSessionEntity>> = dao.observeFocusSessions()
    val mockAttempts: Flow<List<MockAttemptEntity>> = dao.observeMockAttempts()
    val mistakeNotes: Flow<List<MistakeNoteEntity>> = dao.observeMistakeNotes()
    val completedChapterIds: Flow<Set<String>> = dao.observeChapterProgress().map { list ->
        list.filter { it.isCompleted }.map { it.chapterId }.toSet()
    }
    val bookmarkedChannelIds: Flow<Set<String>> = dao.observeBookmarkedChannels().map { list ->
        list.map { it.channelId }.toSet()
    }
    val preferences: Flow<UserPreferences> = preferencesManager.preferencesFlow

    fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun observeTodayRoutineChecks(): Flow<Set<String>> =
        dao.observeRoutineChecks(todayKey()).map { list ->
            list.filter { it.isChecked }.map { it.itemId }.toSet()
        }

    suspend fun saveExam(
        name: String,
        category: String,
        targetEpochMillis: Long,
        colorIndex: Int,
        remindersEnabled: Boolean,
        setAsPrimary: Boolean,
        existingId: Long = 0L,
    ): Long {
        if (setAsPrimary) {
            dao.clearPrimaryExams()
        }
        val entity = ExamEntity(
            id = existingId,
            name = name.trim(),
            category = category,
            targetEpochMillis = targetEpochMillis,
            colorIndex = colorIndex,
            remindersEnabled = remindersEnabled,
            isPrimary = setAsPrimary,
        )
        val savedId = if (existingId == 0L) {
            dao.insertExam(entity)
        } else {
            dao.updateExam(entity)
            existingId
        }
        val scheduledEntity = entity.copy(id = savedId)
        if (remindersEnabled) {
            ExamReminderScheduler.scheduleExamReminders(context, scheduledEntity)
        } else {
            ExamReminderScheduler.cancelExamReminders(context, savedId)
        }
        ExamCountdownWidgetProvider.refreshAll(context)
        return savedId
    }

    suspend fun setPrimaryExam(examId: Long) {
        dao.clearPrimaryExams()
        dao.setPrimaryExam(examId)
        ExamCountdownWidgetProvider.refreshAll(context)
    }

    suspend fun toggleExamReminder(exam: ExamEntity, enabled: Boolean) {
        val updated = exam.copy(remindersEnabled = enabled)
        dao.updateExam(updated)
        if (enabled) {
            ExamReminderScheduler.scheduleExamReminders(context, updated)
        } else {
            ExamReminderScheduler.cancelExamReminders(context, exam.id)
        }
    }

    suspend fun deleteExam(examId: Long) {
        ExamReminderScheduler.cancelExamReminders(context, examId)
        dao.deleteExam(examId)
        ExamCountdownWidgetProvider.refreshAll(context)
    }

    suspend fun logFocusSession(subject: String, durationMinutes: Int, modeLabel: String) {
        if (durationMinutes <= 0) return
        dao.insertFocusSession(
            FocusSessionEntity(
                subject = subject,
                durationMinutes = durationMinutes,
                modeLabel = modeLabel,
            )
        )
    }

    suspend fun saveMockAttempt(attempt: MockAttemptEntity) {
        dao.insertMockAttempt(attempt)
    }

    suspend fun saveMistakeNotes(notes: List<MistakeNoteEntity>) {
        val now = System.currentTimeMillis()
        notes.forEach { incoming ->
            val existing = dao.findMistakeByQuestion(incoming.questionText)
            if (existing != null) {
                dao.updateMistakeNote(
                    existing.copy(
                        testId = incoming.testId,
                        testTitle = incoming.testTitle,
                        subject = incoming.subject,
                        userAnswerText = incoming.userAnswerText,
                        correctAnswerText = incoming.correctAnswerText,
                        explanation = incoming.explanation,
                        isMastered = false,
                        wrongCount = existing.wrongCount + 1,
                        lastMissedAtMillis = now,
                    )
                )
            } else {
                dao.insertMistakeNote(incoming.copy(lastMissedAtMillis = now))
            }
        }
    }

    suspend fun setMistakeMastered(id: Long, mastered: Boolean) {
        dao.setMistakeMastered(id, mastered)
    }

    suspend fun updateMistakePersonalNote(id: Long, note: String) {
        dao.updateMistakePersonalNote(id, note.trim())
    }

    suspend fun deleteMistakeNote(id: Long) {
        dao.deleteMistakeNote(id)
    }

    suspend fun clearMasteredMistakes() {
        dao.clearMasteredMistakes()
    }

    suspend fun toggleChapterCompleted(chapterId: String, completed: Boolean) {
        dao.upsertChapterProgress(
            ChapterProgressEntity(
                chapterId = chapterId,
                isCompleted = completed,
            )
        )
    }

    suspend fun toggleChannelBookmark(channelId: String, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) {
            dao.removeBookmark(channelId)
        } else {
            dao.addBookmark(BookmarkedChannelEntity(channelId = channelId))
        }
    }

    suspend fun toggleRoutineCheck(itemId: String, isChecked: Boolean) {
        dao.upsertRoutineCheck(
            RoutineCheckEntity(
                itemId = itemId,
                dateKey = todayKey(),
                isChecked = isChecked,
            )
        )
    }

    suspend fun updateDailyReminder(enabled: Boolean, hour: Int, minute: Int) {
        preferencesManager.setDailyReminder(enabled, hour, minute)
        if (enabled) {
            ExamReminderScheduler.scheduleDailyStudyReminder(context, hour, minute)
        } else {
            ExamReminderScheduler.cancelDailyStudyReminder(context)
        }
    }

    suspend fun setFocusSound(enabled: Boolean) = preferencesManager.setFocusSound(enabled)
    suspend fun setFocusVibration(enabled: Boolean) = preferencesManager.setFocusVibration(enabled)
    suspend fun setDailyFocusGoal(minutes: Int) = preferencesManager.setDailyFocusGoal(minutes)
}
