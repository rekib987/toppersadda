package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.QuizGenUiState
import com.example.ai.TutorMessage
import com.example.ai.TutorUiState
import com.example.data.content.MockTest
import com.example.ui.components.PillTag
import com.example.ui.theme.StudyPalette

@Composable
fun AiTutorScreen(
    messages: List<TutorMessage>,
    tutorState: TutorUiState,
    quizGenState: QuizGenUiState,
    activeExamName: String?,
    daysRemaining: Long?,
    onSendDoubt: (String, Bitmap?) -> Unit,
    onGenerateQuiz: (String, String, Int) -> Unit,
    onQuizReady: (MockTest) -> Unit,
    onClearChat: () -> Unit,
    onDismissError: () -> Unit,
    onClose: () -> Unit,
    openQuizInitially: Boolean = false,
    onWarmUp: () -> Unit = {},
) {
    BackHandler { onClose() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var inputText by remember { mutableStateOf("") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var quizTopic by remember { mutableStateOf("") }
    var quizCategory by remember { mutableStateOf("JEE Main") }
    var quizQuestionCount by remember { mutableIntStateOf(5) }
    var showQuizPanel by remember(openQuizInitially) { mutableStateOf(openQuizInitially) }

    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        onWarmUp()
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val decoded = withContext(Dispatchers.IO) {
                    decodeScaledBitmap(context.contentResolver, uri, maxDimension = 896)
                }
                if (decoded != null) {
                    attachedBitmap = decoded
                }
            }
        }
    }

    LaunchedEffect(quizGenState) {
        if (quizGenState is QuizGenUiState.Ready) {
            onQuizReady(quizGenState.test)
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    LaunchedEffect((tutorState as? TutorUiState.Streaming)?.partialText?.length) {
        if (tutorState is TutorUiState.Streaming) {
            listState.scrollToItem(messages.size)
        }
    }

    val isBusy = tutorState is TutorUiState.Loading || tutorState is TutorUiState.Streaming

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
        ) {
            // Vivid Header Bar
            Surface(
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF312E81),
                                Color(0xFF6D28D9),
                                Color(0xFFDB2777),
                            )
                        )
                    ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("ai_tutor_back_btn"),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = StudyPalette.SunGold,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Gemini AI Tutor",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                            )
                        }
                        Text(
                            text = if (activeExamName != null && daysRemaining != null) {
                                "Preparing for $activeExamName ($daysRemaining days left)"
                            } else {
                                "Instant doubt solving & custom mock quizzes"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                        )
                    }
                    IconButton(
                        onClick = onClearChat,
                        modifier = Modifier.testTag("ai_tutor_clear_btn"),
                    ) {
                        Icon(
                            Icons.Default.DeleteSweep,
                            contentDescription = "Clear conversation",
                            tint = Color.White.copy(alpha = 0.9f),
                        )
                    }
                }
            }

            // Segmented mode row: Chat Tutor vs AI Quiz Generator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                listOf(false to "Doubt Tutor", true to "AI Quiz Maker").forEach { (isQuiz, label) ->
                    val selected = showQuizPanel == isQuiz
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .clickable { showQuizPanel = isQuiz }
                            .padding(vertical = 10.dp)
                            .testTag(if (isQuiz) "ai_tab_quiz" else "ai_tab_chat"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (showQuizPanel) {
                AiQuizMakerPanel(
                    topic = quizTopic,
                    onTopicChange = { quizTopic = it },
                    selectedCategory = quizCategory,
                    onCategoryChange = { quizCategory = it },
                    questionCount = quizQuestionCount,
                    onQuestionCountChange = { quizQuestionCount = it },
                    quizGenState = quizGenState,
                    onGenerate = { onGenerateQuiz(quizTopic, quizCategory, quizQuestionCount) },
                )
            } else {
                // Messages Area
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (messages.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = "Ask any exam doubt or attach a photo",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        )
                                        Text(
                                            text = "Get step-by-step solutions, memory mnemonics, formula derivations, or a custom study plan powered by Gemini.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                        )
                                    }
                                }

                                val quickPrompts = remember(activeExamName, daysRemaining) {
                                    listOf(
                                        if (activeExamName != null && daysRemaining != null) {
                                            "Make a daily revision plan for $activeExamName with $daysRemaining days left"
                                        } else {
                                            "Make a 7-day distraction-free revision plan for board exams"
                                        },
                                        "Explain Gauss's Law with a simple real-life example",
                                        "Give me a quick mnemonic for the spectrochemical series",
                                        "Explain King's property in definite integration with 1 solved example",
                                    )
                                }

                                Text(
                                    text = "Quick Prompts",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                quickPrompts.forEach { prompt ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        tonalElevation = 1.dp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable(enabled = !isBusy) { onSendDoubt(prompt, null) },
                                    ) {
                                        Text(
                                            text = prompt,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(14.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    items(messages, key = { it.id }) { msg ->
                        ChatBubble(isUser = msg.isUser, text = msg.text, hasImage = msg.hasImage)
                    }

                    if (tutorState is TutorUiState.Streaming) {
                        item(key = "streaming_bubble") {
                            ChatBubble(isUser = false, text = tutorState.partialText, hasImage = false)
                        }
                    }

                    if (tutorState is TutorUiState.Loading) {
                        item(key = "loading_indicator") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(vertical = 8.dp),
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.5.dp,
                                )
                                Text(
                                    text = "Getting instant answer...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                // Error Banner
                AnimatedVisibility(visible = tutorState is TutorUiState.Error) {
                    val errorMsg = (tutorState as? TutorUiState.Error)?.message.orEmpty()
                    Surface(
                        color = StudyPalette.BiologySoft,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = StudyPalette.BiologyRose)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = errorMsg,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF881337),
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = onDismissError) {
                                Icon(Icons.Default.Close, contentDescription = "Dismiss error", tint = Color(0xFF881337))
                            }
                        }
                    }
                }

                // Attached image preview
                AnimatedVisibility(visible = attachedBitmap != null) {
                    attachedBitmap?.let { bmp ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Attached question photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(2.dp)
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.7f))
                                        .clickable { attachedBitmap = null },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Remove image",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Photo ready to analyze",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }

                // Input Bar
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        IconButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = !isBusy,
                            modifier = Modifier.testTag("ai_attach_photo_btn"),
                        ) {
                            Icon(
                                Icons.Default.AddPhotoAlternate,
                                contentDescription = "Attach question image",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }

                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = { Text("Ask any doubt or formula...") },
                            maxLines = 3,
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_doubt_input"),
                        )

                        Surface(
                            shape = CircleShape,
                            color = if (!isBusy && (inputText.isNotBlank() || attachedBitmap != null)) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier.size(48.dp),
                        ) {
                            IconButton(
                                onClick = {
                                    val textToSend = inputText
                                    val imgToSend = attachedBitmap
                                    inputText = ""
                                    attachedBitmap = null
                                    onSendDoubt(textToSend, imgToSend)
                                },
                                enabled = !isBusy && (inputText.isNotBlank() || attachedBitmap != null),
                                modifier = Modifier.testTag("ai_send_btn"),
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send doubt to Gemini",
                                    tint = if (!isBusy && (inputText.isNotBlank() || attachedBitmap != null)) {
                                        Color.White
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiQuizMakerPanel(
    topic: String,
    onTopicChange: (String) -> Unit,
    selectedCategory: String,
    onCategoryChange: (String) -> Unit,
    questionCount: Int,
    onQuestionCountChange: (Int) -> Unit,
    quizGenState: QuizGenUiState,
    onGenerate: () -> Unit,
) {
    val categories = listOf("JEE Main", "NEET UG", "AHSEC Board", "Class 10 CBSE")
    val countOptions = listOf(3 to "3 Qs • Fast", 5 to "5 Qs", 8 to "8 Qs")
    val suggestedTopics = listOf("Electrostatics", "Aldol Condensation", "Definite Integrals", "Genetics", "Trigonometry", "Light & Lenses")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PillTag(
                    text = "FAST AI QUIZ MAKER",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = "Generate a Custom $questionCount-Question Mock Test",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = "Pick any chapter or concept and Gemini builds a fresh timed quiz with step-by-step explanations straight inside the test player.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                OutlinedTextField(
                    value = topic,
                    onValueChange = onTopicChange,
                    label = { Text("Chapter or Topic") },
                    placeholder = { Text("e.g., Rotational Motion, Organic Amines") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_quiz_topic_input"),
                )

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    suggestedTopics.forEach { sug ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onTopicChange(sug) },
                        ) {
                            Text(
                                text = sug,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }

                Text("Exam Level", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    categories.forEach { cat ->
                        val selected = selectedCategory == cat
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onCategoryChange(cat) },
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            )
                        }
                    }
                }

                Text("Questions", style = MaterialTheme.typography.labelLarge)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    countOptions.forEach { (count, label) ->
                        val selected = questionCount == count
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onQuestionCountChange(count) }
                                .testTag("ai_quiz_count_$count"),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            )
                        }
                    }
                }

                if (quizGenState is QuizGenUiState.Error) {
                    Surface(
                        color = StudyPalette.BiologySoft,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = quizGenState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF881337),
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                Button(
                    onClick = onGenerate,
                    enabled = quizGenState !is QuizGenUiState.Loading,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("generate_ai_quiz_btn"),
                ) {
                    if (quizGenState is QuizGenUiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White,
                        )
                        Spacer(Modifier.width(10.dp))
                        val progressLabel = if (quizGenState.generatedCount > 0) {
                            "Writing question ${quizGenState.generatedCount} of ${quizGenState.totalCount}..."
                        } else {
                            "Creating ${quizGenState.totalCount} fast MCQs..."
                        }
                        Text(progressLabel)
                    } else {
                        Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Create & Start Mock Quiz", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    isUser: Boolean,
    text: String,
    hasImage: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (isUser) 20.dp else 6.dp,
                bottomEnd = if (isUser) 6.dp else 20.dp,
            ),
            color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            tonalElevation = if (isUser) 0.dp else 2.dp,
            modifier = Modifier.widthIn(max = 310.dp),
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                if (hasImage) {
                    PillTag(
                        text = "Photo attached",
                        containerColor = Color.White.copy(alpha = 0.22f),
                        contentColor = Color.White,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

private fun decodeScaledBitmap(
    resolver: android.content.ContentResolver,
    uri: Uri,
    maxDimension: Int,
): Bitmap? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, bounds)
    }
    var sampleSize = 1
    while (bounds.outWidth / sampleSize > maxDimension * 2 || bounds.outHeight / sampleSize > maxDimension * 2) {
        sampleSize *= 2
    }
    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    val decoded = resolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, decodeOpts)
    } ?: return@runCatching null
    scaleDownBitmap(decoded, maxDimension)
}.getOrNull()

private fun scaleDownBitmap(source: Bitmap, maxDimension: Int): Bitmap {
    val maxSide = maxOf(source.width, source.height)
    if (maxSide <= maxDimension) return source
    val scale = maxDimension.toFloat() / maxSide
    val width = (source.width * scale).toInt().coerceAtLeast(1)
    val height = (source.height * scale).toInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(source, width, height, true)
}
