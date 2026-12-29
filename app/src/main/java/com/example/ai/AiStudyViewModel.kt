package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.MockQuestion
import com.example.data.content.MockTest
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

private const val TAG = "AiStudyViewModel"
// Tight failover budgets keep perceived latency low while leaving ample room for backup model.
private const val PRIMARY_TIMEOUT_MS = 12_000L
private const val FALLBACK_TIMEOUT_MS = 25_000L
private const val MAX_HISTORY_MESSAGES = 8
private const val TUTOR_MAX_OUTPUT_TOKENS = 1024
private const val QUIZ_MAX_OUTPUT_TOKENS = 2048

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class TutorMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val hasImage: Boolean = false,
)

sealed interface TutorUiState {
    data object Idle : TutorUiState
    data object Loading : TutorUiState
    data class Streaming(val partialText: String) : TutorUiState
    data class Error(val message: String) : TutorUiState
}

sealed interface QuizGenUiState {
    data object Idle : QuizGenUiState
    data class Loading(val generatedCount: Int = 0, val totalCount: Int = 5) : QuizGenUiState
    data class Ready(val test: MockTest) : QuizGenUiState
    data class Error(val message: String) : QuizGenUiState
}

class AiStudyViewModel : ViewModel() {
    private val tutorSystemInstruction = content {
        text(
            "You are EasyPass AI Tutor, a fast, calm, exam-focused mentor for Indian students " +
                "(AHSEC Board, Class 10 CBSE, JEE Main/Advanced, NEET UG, CUET). " +
                "Give direct, crisp, step-by-step answers using short bullet points and clean formulas. " +
                "Skip fluff intros/outros so students get the solution instantly. Mention common traps briefly only when useful."
        )
    }

    private fun createTutorModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = tutorSystemInstruction,
            generationConfig = generationConfig {
                maxOutputTokens = TUTOR_MAX_OUTPUT_TOKENS
                temperature = 0.4f
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
        )

    // Primary uses ultra-fast gemini-3.5-flash-lite with MINIMAL thinking for sub-second TTFT.
    private val primaryTutorModel by lazy {
        createTutorModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    // Automatic fallback on transient timeout / 429 / 503 uses gemini-4-hydrogen (LOW — never MINIMAL).
    private val fallbackTutorModel by lazy {
        createTutorModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short quiz title (max 6 words)"),
            "subjectTag" to Schema.string(description = "One of: Physics, Chemistry, Mathematics, Biology, Science, English"),
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "question" to Schema.string(description = "Clear, concise MCQ question"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Exactly 4 short answer options",
                        ),
                        "correctIndex" to Schema.integer(description = "0-based index (0, 1, 2, or 3)"),
                        "explanation" to Schema.string(description = "Brief 1-2 sentence explanation"),
                    )
                ),
                description = "High-yield multiple choice questions",
            ),
        )
    )

    private fun createQuizModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = quizSchema
                maxOutputTokens = QUIZ_MAX_OUTPUT_TOKENS
                temperature = 0.5f
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
        )

    private val primaryQuizModel by lazy {
        createQuizModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val fallbackQuizModel by lazy {
        createQuizModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val _messages = MutableStateFlow<List<TutorMessage>>(emptyList())
    val messages: StateFlow<List<TutorMessage>> = _messages.asStateFlow()

    private val _tutorState = MutableStateFlow<TutorUiState>(TutorUiState.Idle)
    val tutorState: StateFlow<TutorUiState> = _tutorState.asStateFlow()

    private val _quizGenState = MutableStateFlow<QuizGenUiState>(QuizGenUiState.Idle)
    val quizGenState: StateFlow<QuizGenUiState> = _quizGenState.asStateFlow()

    private val chatHistory = mutableListOf<Content>()

    /** Pre-initializes lazy Firebase AI clients off the main thread when the AI screen opens. */
    fun warmUp() {
        viewModelScope.launch(Dispatchers.Default) {
            runCatching {
                primaryTutorModel
                primaryQuizModel
            }
        }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun sendDoubt(questionText: String, attachedImage: Bitmap? = null) {
        val trimmed = questionText.trim()
        if (trimmed.isEmpty() && attachedImage == null) return
        if (_tutorState.value is TutorUiState.Loading || _tutorState.value is TutorUiState.Streaming) return

        val promptDisplay = if (trimmed.isNotEmpty()) trimmed else "Solve this question from the image step-by-step."
        _messages.update {
            it + TutorMessage(isUser = true, text = promptDisplay, hasImage = attachedImage != null)
        }
        _tutorState.value = TutorUiState.Loading

        viewModelScope.launch {
            try {
                val userContent = content("user") {
                    if (attachedImage != null) {
                        image(attachedImage)
                    }
                    text(promptDisplay)
                }

                val historySnapshot = chatHistory.toList()
                val replyText = runWithFallback(primaryTutorModel, fallbackTutorModel) { model ->
                    _tutorState.value = TutorUiState.Loading
                    val buffer = StringBuilder()
                    val stream = if (attachedImage != null) {
                        model.generateContentStream(userContent)
                    } else {
                        val chat = model.startChat(history = historySnapshot)
                        chat.sendMessageStream(promptDisplay)
                    }
                    stream.collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            _tutorState.value = TutorUiState.Streaming(buffer.toString())
                        }
                    }
                    buffer.toString()
                }

                if (replyText.isNotBlank()) {
                    chatHistory.add(content("user") { text(promptDisplay) })
                    chatHistory.add(content("model") { text(replyText) })
                    while (chatHistory.size > MAX_HISTORY_MESSAGES) {
                        chatHistory.removeAt(0)
                    }
                    _messages.update { it + TutorMessage(isUser = false, text = replyText) }
                    _tutorState.value = TutorUiState.Idle
                } else {
                    _tutorState.value = TutorUiState.Error("Gemini returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Tutor generation timed out after fallback attempt", e)
                _tutorState.value = TutorUiState.Error("Request timed out. Please check your connection and try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Tutor generation failed", e)
                _tutorState.value = TutorUiState.Error(e.localizedMessage ?: "Could not reach Gemini AI. Please try again.")
            }
        }
    }

    fun generateAiMockTest(topic: String, category: String, questionCount: Int = 5) {
        val cleanTopic = topic.trim()
        val safeCount = questionCount.coerceIn(3, 8)
        if (cleanTopic.isEmpty()) {
            _quizGenState.value = QuizGenUiState.Error("Please enter a chapter or topic name.")
            return
        }
        _quizGenState.value = QuizGenUiState.Loading(generatedCount = 0, totalCount = safeCount)

        viewModelScope.launch {
            try {
                val prompt = "Generate exactly $safeCount high-yield MCQ exam questions on \"$cleanTopic\" " +
                    "for \"$category\". Keep each question, all 4 options, and the 1-2 sentence explanation concise."

                val jsonText = runWithFallback(primaryQuizModel, fallbackQuizModel) { model ->
                    val buffer = StringBuilder()
                    var lastReportedCount = 0
                    _quizGenState.value = QuizGenUiState.Loading(generatedCount = 0, totalCount = safeCount)
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            val count = countOccurrences(buffer, "\"question\"").coerceAtMost(safeCount)
                            if (count > lastReportedCount) {
                                lastReportedCount = count
                                _quizGenState.value = QuizGenUiState.Loading(
                                    generatedCount = count,
                                    totalCount = safeCount,
                                )
                            }
                        }
                    }
                    buffer.toString()
                }

                if (jsonText.isBlank()) {
                    _quizGenState.value = QuizGenUiState.Error("Gemini returned an empty quiz. Please try again.")
                    return@launch
                }

                val generatedTest = withContext(Dispatchers.Default) {
                    parseQuizJson(jsonText = jsonText, cleanTopic = cleanTopic, category = category)
                }

                if (generatedTest == null) {
                    _quizGenState.value = QuizGenUiState.Error("Could not build valid questions. Try a more specific topic.")
                    return@launch
                }
                _quizGenState.value = QuizGenUiState.Ready(generatedTest)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI quiz generation timed out after fallback attempt", e)
                _quizGenState.value = QuizGenUiState.Error("Quiz generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI quiz generation failed", e)
                _quizGenState.value = QuizGenUiState.Error(e.localizedMessage ?: "Failed to generate AI quiz.")
            }
        }
    }

    private fun parseQuizJson(jsonText: String, cleanTopic: String, category: String): MockTest? {
        val root = JSONObject(jsonText)
        val title = root.optString("title", "AI Quiz: $cleanTopic").ifBlank { "AI Quiz: $cleanTopic" }
        val subjectTag = root.optString("subjectTag", "Mixed").ifBlank { "Mixed" }
        val qArray = root.getJSONArray("questions")
        val questions = mutableListOf<MockQuestion>()
        for (i in 0 until qArray.length()) {
            val obj = qArray.getJSONObject(i)
            val optArr = obj.getJSONArray("options")
            val options = (0 until optArr.length()).map { optArr.getString(it) }
            if (options.size < 4) continue
            questions.add(
                MockQuestion(
                    id = "ai_${UUID.randomUUID().toString().take(8)}",
                    subject = subjectTag,
                    question = obj.getString("question"),
                    options = options.take(4),
                    correctIndex = obj.getInt("correctIndex").coerceIn(0, 3),
                    explanation = obj.getString("explanation"),
                )
            )
        }
        if (questions.isEmpty()) return null
        return MockTest(
            id = "ai_mock_${UUID.randomUUID().toString().take(8)}",
            title = title,
            category = category,
            subjectTag = subjectTag,
            durationMinutes = (questions.size * 2).coerceAtLeast(6),
            difficulty = "AI Generated",
            description = "Custom Gemini mock quiz on $cleanTopic for $category.",
            questions = questions,
        )
    }

    private fun countOccurrences(haystack: CharSequence, needle: String): Int {
        var count = 0
        var index = 0
        while (index <= haystack.length - needle.length) {
            var matched = true
            for (j in needle.indices) {
                if (haystack[index + j] != needle[j]) {
                    matched = false
                    break
                }
            }
            if (matched) {
                count++
                index += needle.length
            } else {
                index++
            }
        }
        return count
    }

    fun consumeGeneratedQuiz() {
        _quizGenState.value = QuizGenUiState.Idle
    }

    fun clearChat() {
        chatHistory.clear()
        _messages.value = emptyList()
        _tutorState.value = TutorUiState.Idle
    }

    fun dismissTutorError() {
        if (_tutorState.value is TutorUiState.Error) {
            _tutorState.value = TutorUiState.Idle
        }
    }
}
