package com.example.ui

import android.app.Application
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.MockTest
import com.example.data.content.MockTestCatalog
import com.example.data.local.AppDatabase
import com.example.data.local.ExamEntity
import com.example.data.local.FocusSessionEntity
import com.example.data.local.MistakeNoteEntity
import com.example.data.local.MockAttemptEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.UserPreferences
import com.example.data.repository.StudyRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

enum class NavTab {
    HOME,
    FOCUS,
    TESTS,
    STUDY,
    CHANNELS,
}

enum class FocusPhase(val label: String) {
    FOCUS("Deep Focus"),
    SHORT_BREAK("Short Break"),
    LONG_BREAK("Long Break"),
}

data class FocusPreset(
    val id: String,
    val label: String,
    val focusMinutes: Int,
    val breakMinutes: Int,
)

val DEFAULT_FOCUS_PRESETS = listOf(
    FocusPreset("pomodoro", "Pomodoro", 25, 5),
    FocusPreset("deep", "Deep Block", 45, 10),
    FocusPreset("sprint", "Exam Sprint", 60, 10),
    FocusPreset("marathon", "Marathon", 90, 15),
)

enum class FocusLockMode(val label: String) {
    STRICT_LOCK("Lock Screen & Block All"),
    YOUTUBE_ONLY("YouTube Study Only"),
}

data class FocusTimerState(
    val phase: FocusPhase = FocusPhase.FOCUS,
    val selectedPreset: FocusPreset = DEFAULT_FOCUS_PRESETS.first(),
    val selectedSubject: String = "Physics",
    val totalSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val isZenMode: Boolean = false,
    val lockMode: FocusLockMode = FocusLockMode.STRICT_LOCK,
    val isLockActive: Boolean = false,
    val showLockModePicker: Boolean = false,
    val completedRoundsToday: Int = 0,
    val lastCompletionMessage: String? = null,
)

enum class MarkingScheme(val label: String, val correctMarks: Int, val wrongPenalty: Int) {
    BOARD("Board (+1 / 0)", 1, 0),
    COMPETITIVE("JEE/NEET (+4 / -1)", 4, 1),
}

data class ActiveMockSession(
    val test: MockTest,
    val currentIndex: Int = 0,
    val selectedAnswers: Map<Int, Int> = emptyMap(),
    val markedForReview: Set<Int> = emptySet(),
    val remainingSeconds: Int,
    val totalSeconds: Int,
    val markingScheme: MarkingScheme = MarkingScheme.COMPETITIVE,
)

data class MockResultSummary(
    val test: MockTest,
    val selectedAnswers: Map<Int, Int>,
    val score: Int,
    val maxScore: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val skippedCount: Int,
    val timeTakenSeconds: Int,
    val markingScheme: MarkingScheme,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val preferencesManager = PreferencesManager(application)
    private val repository = StudyRepository(
        context = application,
        dao = AppDatabase.getInstance(application).appDao(),
        preferencesManager = preferencesManager,
    )

    val exams: StateFlow<List<ExamEntity>> = repository.exams.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val focusSessions: StateFlow<List<FocusSessionEntity>> = repository.focusSessions.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val mockAttempts: StateFlow<List<MockAttemptEntity>> = repository.mockAttempts.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val mistakeNotes: StateFlow<List<MistakeNoteEntity>> = repository.mistakeNotes.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val completedChapterIds: StateFlow<Set<String>> = repository.completedChapterIds.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet()
    )

    val bookmarkedChannelIds: StateFlow<Set<String>> = repository.bookmarkedChannelIds.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet()
    )

    val routineCheckedIds: StateFlow<Set<String>> = repository.observeTodayRoutineChecks().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet()
    )

    val preferences: StateFlow<UserPreferences> = repository.preferences.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences()
    )

    private val _selectedTab = MutableStateFlow(NavTab.HOME)
    val selectedTab: StateFlow<NavTab> = _selectedTab.asStateFlow()

    private val _focusState = MutableStateFlow(FocusTimerState())
    val focusState: StateFlow<FocusTimerState> = _focusState.asStateFlow()

    private val _activeMock = MutableStateFlow<ActiveMockSession?>(null)
    val activeMock: StateFlow<ActiveMockSession?> = _activeMock.asStateFlow()

    private val _mockResult = MutableStateFlow<MockResultSummary?>(null)
    val mockResult: StateFlow<MockResultSummary?> = _mockResult.asStateFlow()

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    private var focusTimerJob: Job? = null
    private var mockTimerJob: Job? = null

    init {
        // Global 1-second clock ticker for crisp live countdown displays
        viewModelScope.launch {
            while (true) {
                _nowMillis.value = System.currentTimeMillis()
                delay(1000L)
            }
        }
    }

    fun selectTab(tab: NavTab) {
        _selectedTab.value = tab
    }

    // --- Exam Management & Reminders ---
    fun saveExam(
        name: String,
        category: String,
        targetEpochMillis: Long,
        colorIndex: Int,
        remindersEnabled: Boolean,
        setAsPrimary: Boolean,
        existingId: Long = 0L,
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.saveExam(
                name = name,
                category = category,
                targetEpochMillis = targetEpochMillis,
                colorIndex = colorIndex,
                remindersEnabled = remindersEnabled,
                setAsPrimary = setAsPrimary,
                existingId = existingId,
            )
        }
    }

    fun setPrimaryExam(examId: Long) {
        viewModelScope.launch { repository.setPrimaryExam(examId) }
    }

    fun toggleExamReminder(exam: ExamEntity, enabled: Boolean) {
        viewModelScope.launch { repository.toggleExamReminder(exam, enabled) }
    }

    fun deleteExam(examId: Long) {
        viewModelScope.launch { repository.deleteExam(examId) }
    }

    fun setCountdownHomeSlot(slot: Int) {
        viewModelScope.launch { preferencesManager.setCountdownHomeSlot(slot) }
    }

    fun saveStudentProfile(name: String, studentClass: String, photoPath: String? = null) {
        viewModelScope.launch {
            preferencesManager.saveStudentProfile(name, studentClass)
            if (photoPath != null) {
                preferencesManager.setProfilePhotoPath(photoPath)
            }
            com.example.widgets.ExamCountdownWidgetProvider.refreshAll(getApplication())
        }
    }

    fun setProfilePhotoPath(path: String) {
        viewModelScope.launch {
            preferencesManager.setProfilePhotoPath(path)
        }
    }

    fun saveVerifiedPhone(e164Phone: String) {
        viewModelScope.launch {
            preferencesManager.saveVerifiedPhone(e164Phone)
        }
    }

    fun clearVerifiedPhone() {
        viewModelScope.launch {
            preferencesManager.clearVerifiedPhone()
        }
    }

    fun updateDailyReminder(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch { repository.updateDailyReminder(enabled, hour, minute) }
    }

    fun setFocusSound(enabled: Boolean) {
        viewModelScope.launch { repository.setFocusSound(enabled) }
    }

    fun setFocusVibration(enabled: Boolean) {
        viewModelScope.launch { repository.setFocusVibration(enabled) }
    }

    fun setDailyFocusGoal(minutes: Int) {
        viewModelScope.launch { repository.setDailyFocusGoal(minutes) }
    }

    fun setThemePreset(presetId: String) {
        viewModelScope.launch { preferencesManager.setThemePreset(presetId) }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch { preferencesManager.setThemeMode(mode) }
    }

    fun toggleFlashcardMastered(cardId: String) {
        viewModelScope.launch { preferencesManager.toggleFlashcardMastered(cardId) }
    }

    fun resetFlashcardsMastery(cardIds: Set<String>) {
        viewModelScope.launch { preferencesManager.resetFlashcardsMastery(cardIds) }
    }

    fun addRecentCustomVideo(title: String, url: String) {
        viewModelScope.launch { preferencesManager.addRecentCustomVideo(title, url) }
    }

    fun removeRecentCustomVideo(url: String) {
        viewModelScope.launch { preferencesManager.removeRecentCustomVideo(url) }
    }

    fun addRecentDocument(name: String, uri: String, mimeType: String, sizeBytes: Long) {
        viewModelScope.launch { preferencesManager.addRecentDocument(name, uri, mimeType, sizeBytes) }
    }

    fun removeRecentDocument(uri: String) {
        viewModelScope.launch { preferencesManager.removeRecentDocument(uri) }
    }

    // --- Focus Timer Engine ---
    fun selectFocusPreset(preset: FocusPreset) {
        focusTimerJob?.cancel()
        val secs = preset.focusMinutes * 60
        _focusState.update {
            it.copy(
                phase = FocusPhase.FOCUS,
                selectedPreset = preset,
                totalSeconds = secs,
                remainingSeconds = secs,
                isRunning = false,
                lastCompletionMessage = null,
            )
        }
    }

    fun setCustomFocusMinutes(minutes: Int) {
        focusTimerJob?.cancel()
        val clamped = minutes.coerceIn(5, 180)
        val preset = FocusPreset("custom", "Custom", clamped, 5)
        _focusState.update {
            it.copy(
                phase = FocusPhase.FOCUS,
                selectedPreset = preset,
                totalSeconds = clamped * 60,
                remainingSeconds = clamped * 60,
                isRunning = false,
                lastCompletionMessage = null,
            )
        }
    }

    fun selectFocusPhase(phase: FocusPhase) {
        focusTimerJob?.cancel()
        val current = _focusState.value
        val mins = when (phase) {
            FocusPhase.FOCUS -> current.selectedPreset.focusMinutes
            FocusPhase.SHORT_BREAK -> current.selectedPreset.breakMinutes
            FocusPhase.LONG_BREAK -> 15
        }
        _focusState.update {
            it.copy(
                phase = phase,
                totalSeconds = mins * 60,
                remainingSeconds = mins * 60,
                isRunning = false,
                lastCompletionMessage = null,
            )
        }
    }

    fun selectFocusSubject(subject: String) {
        _focusState.update { it.copy(selectedSubject = subject) }
    }

    fun toggleZenMode(enabled: Boolean) {
        _focusState.update { it.copy(isZenMode = enabled) }
    }

    fun selectFocusLockMode(mode: FocusLockMode) {
        _focusState.update { it.copy(lockMode = mode) }
    }

    fun requestStartFocus() {
        val current = _focusState.value
        if (current.isRunning) {
            pauseFocusTimer()
        } else if (current.phase == FocusPhase.FOCUS && !current.isLockActive) {
            // Show the 2-option lock mode picker when starting a focus block
            _focusState.update { it.copy(showLockModePicker = true) }
        } else {
            startFocusTimer()
        }
    }

    fun dismissLockModePicker() {
        _focusState.update { it.copy(showLockModePicker = false) }
    }

    fun confirmFocusLockModeAndStart(mode: FocusLockMode) {
        _focusState.update {
            it.copy(
                lockMode = mode,
                showLockModePicker = false,
                isLockActive = true,
                isZenMode = mode == FocusLockMode.STRICT_LOCK,
            )
        }
        startFocusTimer()
    }

    fun exitFocusLock() {
        focusTimerJob?.cancel()
        _focusState.update {
            it.copy(
                isRunning = false,
                isLockActive = false,
                isZenMode = false,
            )
        }
    }

    fun toggleFocusRunning() {
        val current = _focusState.value
        if (current.isRunning) {
            pauseFocusTimer()
        } else {
            startFocusTimer()
        }
    }

    private fun startFocusTimer() {
        if (_focusState.value.remainingSeconds <= 0) {
            resetFocusTimer()
        }
        focusTimerJob?.cancel()
        _focusState.update { it.copy(isRunning = true, lastCompletionMessage = null) }
        focusTimerJob = viewModelScope.launch {
            while (_focusState.value.isRunning && _focusState.value.remainingSeconds > 0) {
                delay(1000L)
                _focusState.update { state ->
                    if (!state.isRunning) state
                    else state.copy(remainingSeconds = (state.remainingSeconds - 1).coerceAtLeast(0))
                }
            }
            if (_focusState.value.isRunning && _focusState.value.remainingSeconds == 0) {
                handleFocusCompleted()
            }
        }
    }

    private fun pauseFocusTimer() {
        focusTimerJob?.cancel()
        _focusState.update { it.copy(isRunning = false) }
    }

    fun resetFocusTimer() {
        focusTimerJob?.cancel()
        _focusState.update {
            it.copy(
                remainingSeconds = it.totalSeconds,
                isRunning = false,
                lastCompletionMessage = null,
            )
        }
    }

    fun finishFocusEarlyAndSave() {
        val state = _focusState.value
        focusTimerJob?.cancel()
        val elapsedMinutes = ((state.totalSeconds - state.remainingSeconds) / 60).coerceAtLeast(0)
        if (state.phase == FocusPhase.FOCUS && elapsedMinutes >= 1) {
            viewModelScope.launch {
                repository.logFocusSession(
                    subject = state.selectedSubject,
                    durationMinutes = elapsedMinutes,
                    modeLabel = state.selectedPreset.label,
                )
            }
            _focusState.update {
                it.copy(
                    isRunning = false,
                    isLockActive = false,
                    isZenMode = false,
                    remainingSeconds = it.totalSeconds,
                    completedRoundsToday = it.completedRoundsToday + 1,
                    lastCompletionMessage = "Saved $elapsedMinutes min of ${state.selectedSubject} focus!",
                )
            }
        } else {
            _focusState.update {
                it.copy(
                    isRunning = false,
                    isLockActive = false,
                    isZenMode = false,
                    remainingSeconds = it.totalSeconds,
                    lastCompletionMessage = null,
                )
            }
        }
    }

    fun dismissFocusMessage() {
        _focusState.update { it.copy(lastCompletionMessage = null) }
    }

    private fun handleFocusCompleted() {
        val state = _focusState.value
        val prefs = preferences.value
        if (prefs.focusSoundEnabled) playCompletionChime()
        if (prefs.focusVibrationEnabled) triggerCompletionVibration()

        if (state.phase == FocusPhase.FOCUS) {
            val mins = (state.totalSeconds / 60).coerceAtLeast(1)
            viewModelScope.launch {
                repository.logFocusSession(
                    subject = state.selectedSubject,
                    durationMinutes = mins,
                    modeLabel = state.selectedPreset.label,
                )
            }
            _focusState.update {
                it.copy(
                    isRunning = false,
                    isLockActive = false,
                    isZenMode = false,
                    completedRoundsToday = it.completedRoundsToday + 1,
                    lastCompletionMessage = "Awesome! Completed $mins min of ${state.selectedSubject}. Take a short recharge break.",
                )
            }
        } else {
            _focusState.update {
                it.copy(
                    isRunning = false,
                    lastCompletionMessage = "Break over! Ready for your next deep focus block?",
                )
            }
        }
    }

    private fun playCompletionChime() {
        runCatching {
            val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
            tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 380)
        }
    }

    private fun triggerCompletionVibration() {
        runCatching {
            val app = getApplication<Application>()
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                app.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                app.getSystemService(Vibrator::class.java)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(250, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(250)
            }
        }
    }

    // --- Mock Test Engine ---
    fun startMockTest(test: MockTest, scheme: MarkingScheme) {
        mockTimerJob?.cancel()
        val totalSecs = test.durationMinutes * 60
        _mockResult.value = null
        _activeMock.value = ActiveMockSession(
            test = test,
            currentIndex = 0,
            remainingSeconds = totalSecs,
            totalSeconds = totalSecs,
            markingScheme = scheme,
        )
        mockTimerJob = viewModelScope.launch {
            while (_activeMock.value != null) {
                delay(1000L)
                val session = _activeMock.value ?: break
                if (session.remainingSeconds <= 1) {
                    submitMockTest()
                    break
                } else {
                    _activeMock.value = session.copy(remainingSeconds = session.remainingSeconds - 1)
                }
            }
        }
    }

    fun selectMockOption(questionIndex: Int, optionIndex: Int) {
        _activeMock.update { session ->
            session?.copy(
                selectedAnswers = session.selectedAnswers + (questionIndex to optionIndex)
            )
        }
    }

    fun clearMockOption(questionIndex: Int) {
        _activeMock.update { session ->
            session?.copy(
                selectedAnswers = session.selectedAnswers - questionIndex
            )
        }
    }

    fun toggleMarkForReview(questionIndex: Int) {
        _activeMock.update { session ->
            if (session == null) null
            else {
                val updated = if (questionIndex in session.markedForReview) {
                    session.markedForReview - questionIndex
                } else {
                    session.markedForReview + questionIndex
                }
                session.copy(markedForReview = updated)
            }
        }
    }

    fun navigateMockQuestion(index: Int) {
        _activeMock.update { session ->
            if (session == null) null
            else session.copy(currentIndex = index.coerceIn(0, session.test.questions.lastIndex))
        }
    }

    fun exitMockTest() {
        mockTimerJob?.cancel()
        _activeMock.value = null
    }

    fun submitMockTest() {
        val session = _activeMock.value ?: return
        mockTimerJob?.cancel()
        var correct = 0
        var wrong = 0
        var skipped = 0
        session.test.questions.forEachIndexed { idx, q ->
            val picked = session.selectedAnswers[idx]
            when {
                picked == null -> skipped++
                picked == q.correctIndex -> correct++
                else -> wrong++
            }
        }
        val scheme = session.markingScheme
        val score = (correct * scheme.correctMarks) - (wrong * scheme.wrongPenalty)
        val maxScore = session.test.questions.size * scheme.correctMarks
        val timeTaken = (session.totalSeconds - session.remainingSeconds).coerceAtLeast(1)

        val summary = MockResultSummary(
            test = session.test,
            selectedAnswers = session.selectedAnswers,
            score = score,
            maxScore = maxScore,
            correctCount = correct,
            wrongCount = wrong,
            skippedCount = skipped,
            timeTakenSeconds = timeTaken,
            markingScheme = scheme,
        )
        _activeMock.value = null
        _mockResult.value = summary

        val mistakesToSave = mutableListOf<MistakeNoteEntity>()
        session.test.questions.forEachIndexed { idx, q ->
            val picked = session.selectedAnswers[idx]
            if (picked != null && picked != q.correctIndex) {
                val userAnswer = "${('A' + picked)}. ${q.options.getOrNull(picked).orEmpty()}"
                val correctAnswer = "${('A' + q.correctIndex)}. ${q.options.getOrNull(q.correctIndex).orEmpty()}"
                mistakesToSave.add(
                    MistakeNoteEntity(
                        testId = session.test.id,
                        testTitle = session.test.title,
                        subject = q.subject.ifBlank { session.test.subjectTag },
                        questionText = q.question,
                        userAnswerText = userAnswer,
                        correctAnswerText = correctAnswer,
                        explanation = q.explanation,
                    )
                )
            }
        }

        viewModelScope.launch {
            repository.saveMockAttempt(
                MockAttemptEntity(
                    testId = session.test.id,
                    testTitle = session.test.title,
                    subject = session.test.subjectTag,
                    score = score,
                    maxScore = maxScore,
                    correctCount = correct,
                    wrongCount = wrong,
                    skippedCount = skipped,
                    timeTakenSeconds = timeTaken,
                    markingScheme = scheme.label,
                )
            )
            if (mistakesToSave.isNotEmpty()) {
                repository.saveMistakeNotes(mistakesToSave)
            }
        }
    }

    fun setMistakeMastered(id: Long, mastered: Boolean) {
        viewModelScope.launch { repository.setMistakeMastered(id, mastered) }
    }

    fun updateMistakePersonalNote(id: Long, note: String) {
        viewModelScope.launch { repository.updateMistakePersonalNote(id, note) }
    }

    fun deleteMistakeNote(id: Long) {
        viewModelScope.launch { repository.deleteMistakeNote(id) }
    }

    fun clearMasteredMistakes() {
        viewModelScope.launch { repository.clearMasteredMistakes() }
    }

    fun dismissMockResult() {
        _mockResult.value = null
    }

    fun retakeLastMock() {
        val result = _mockResult.value ?: return
        val test = MockTestCatalog.findById(result.test.id) ?: result.test
        startMockTest(test, result.markingScheme)
    }

    // --- Study Progress, Routine & Channel Bookmarks ---
    fun toggleChapterCompleted(chapterId: String, completed: Boolean) {
        viewModelScope.launch { repository.toggleChapterCompleted(chapterId, completed) }
    }

    fun toggleRoutineCheck(itemId: String, checked: Boolean) {
        viewModelScope.launch { repository.toggleRoutineCheck(itemId, checked) }
    }

    fun toggleChannelBookmark(channelId: String, isCurrentlyBookmarked: Boolean) {
        viewModelScope.launch { repository.toggleChannelBookmark(channelId, isCurrentlyBookmarked) }
    }

    // --- Helpers ---
    fun computeTodayFocusMinutes(sessions: List<FocusSessionEntity>): Int {
        val startOfDay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        return sessions.filter { it.completedAtMillis >= startOfDay }.sumOf { it.durationMinutes }
    }

    fun computeStudyStreakDays(sessions: List<FocusSessionEntity>): Int {
        if (sessions.isEmpty()) return 0
        val dayMillis = 24L * 60 * 60 * 1000
        val uniqueDays = sessions.map { millis ->
            val cal = Calendar.getInstance().apply {
                timeInMillis = millis.completedAtMillis
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            cal.timeInMillis
        }.toSet()

        val todayStart = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        var cursor = if (todayStart in uniqueDays) todayStart else todayStart - dayMillis
        var streak = 0
        while (cursor in uniqueDays) {
            streak++
            cursor -= dayMillis
        }
        return streak
    }

    override fun onCleared() {
        focusTimerJob?.cancel()
        mockTimerJob?.cancel()
        super.onCleared()
    }
}
