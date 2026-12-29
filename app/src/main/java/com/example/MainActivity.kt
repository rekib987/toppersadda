package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.AiStudyViewModel
import com.example.ai.configureAppCheck
import com.example.reminders.ExamReminderScheduler
import com.example.ui.FocusLockMode
import com.example.ui.MainViewModel
import com.example.ui.MarkingScheme
import com.example.ui.NavTab
import com.example.data.local.ExamEntity
import com.example.data.local.PreferencesManager
import com.example.ui.components.CustomStudyVideo
import com.example.ui.components.PlayAnyVideoDialog
import com.example.ui.components.calculateCountdown
import com.example.ui.components.defaultTitleForVideoUrl
import com.example.ui.components.extractSafeWebUrl
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.ChannelsScreen
import com.example.ui.screens.DocumentViewerScreen
import com.example.ui.screens.ExamEditorDialog
import com.example.ui.screens.FocusLockHelper
import com.example.ui.screens.FocusScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InAppMediaRequest
import com.example.ui.screens.InAppVideoPlayerScreen
import com.example.groups.ShareLinkHelper
import com.example.ui.screens.MistakeNotebookScreen
import com.example.ui.screens.MockTestScreen
import com.example.ui.screens.OpenedDocumentRequest
import com.example.ui.screens.StudentLoginScreen
import com.example.ui.screens.StudyGroupsScreen
import com.example.ui.screens.StudyInitialTab
import com.example.ui.screens.StudyScreen
import com.example.ui.screens.StudyWebPickerDialog
import com.example.ui.screens.ThemePickerDialog
import com.example.ui.theme.GlassAmbientBackdrop
import com.example.ui.theme.LiveCornerClockBadge
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.TopperFocusTheme
import com.example.widgets.ExamCountdownWidgetProvider

private data class NavDestination(
    val tab: NavTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val NAV_DESTINATIONS = listOf(
    NavDestination(
        tab = NavTab.HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home",
    ),
    NavDestination(
        tab = NavTab.FOCUS,
        labelRes = R.string.nav_focus,
        selectedIcon = Icons.Filled.Timer,
        unselectedIcon = Icons.Outlined.Timer,
        testTag = "nav_focus",
    ),
    NavDestination(
        tab = NavTab.TESTS,
        labelRes = R.string.nav_tests,
        selectedIcon = Icons.Filled.Quiz,
        unselectedIcon = Icons.Outlined.Quiz,
        testTag = "nav_tests",
    ),
    NavDestination(
        tab = NavTab.STUDY,
        labelRes = R.string.nav_study,
        selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
        testTag = "nav_study",
    ),
    NavDestination(
        tab = NavTab.CHANNELS,
        labelRes = R.string.nav_channels,
        selectedIcon = Icons.Filled.PlayCircleFilled,
        unselectedIcon = Icons.Outlined.PlayCircleOutline,
        testTag = "nav_channels",
    ),
)

class MainActivity : ComponentActivity() {
    private var deepLinkInviteCode by mutableStateOf<String?>(null)
    private var incomingSharedVideo by mutableStateOf<InAppMediaRequest?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure App Check with launch intent before setContent, ViewModels, or Firebase operations.
        configureAppCheck(this, intent)
        deepLinkInviteCode = extractInviteFromIntent(intent)
        incomingSharedVideo = extractSharedVideoFromIntent(intent)
        enableEdgeToEdge()
        ExamReminderScheduler.ensureNotificationChannel(this)
        setContent {
            val mainViewModel: MainViewModel = viewModel()
            val prefs by mainViewModel.preferences.collectAsStateWithLifecycle()
            TopperFocusTheme(
                themePresetId = prefs.themePresetId,
                themeMode = prefs.themeMode,
            ) {
                GlassAmbientBackdrop {
                    TopperFocusApp(
                        viewModel = mainViewModel,
                        incomingInviteCode = deepLinkInviteCode,
                        onConsumeInviteCode = { deepLinkInviteCode = null },
                        incomingSharedVideo = incomingSharedVideo,
                        onConsumeSharedVideo = { incomingSharedVideo = null },
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        ExamCountdownWidgetProvider.refreshAll(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        extractInviteFromIntent(intent)?.let { code ->
            deepLinkInviteCode = code
        }
        extractSharedVideoFromIntent(intent)?.let { video ->
            incomingSharedVideo = video
        }
    }

    private fun extractInviteFromIntent(intent: Intent?): String? {
        val data = intent?.data ?: return null
        return ShareLinkHelper.extractInviteCodeFromLink(data.toString())
    }

    private fun extractSharedVideoFromIntent(intent: Intent?): InAppMediaRequest? {
        if (intent?.action != Intent.ACTION_SEND) return null
        val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT) ?: return null
        if (ShareLinkHelper.extractInviteCodeFromLink(sharedText) != null) return null
        val safeUrl = extractSafeWebUrl(sharedText) ?: return null
        return InAppMediaRequest(
            title = defaultTitleForVideoUrl(safeUrl),
            subtitle = "Shared Study Video",
            url = safeUrl,
            forceWebMode = true,
        )
    }
}

@Composable
fun TopperFocusApp(
    viewModel: MainViewModel = viewModel(),
    aiViewModel: AiStudyViewModel = viewModel(),
    incomingInviteCode: String? = null,
    onConsumeInviteCode: () -> Unit = {},
    incomingSharedVideo: InAppMediaRequest? = null,
    onConsumeSharedVideo: () -> Unit = {},
) {
    val context = LocalContext.current
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val exams by viewModel.exams.collectAsStateWithLifecycle()
    val focusSessions by viewModel.focusSessions.collectAsStateWithLifecycle()
    val mockAttempts by viewModel.mockAttempts.collectAsStateWithLifecycle()
    val mistakeNotes by viewModel.mistakeNotes.collectAsStateWithLifecycle()
    val pendingMistakesCount = remember(mistakeNotes) { mistakeNotes.count { !it.isMastered } }
    val completedChapters by viewModel.completedChapterIds.collectAsStateWithLifecycle()
    val bookmarkedChannels by viewModel.bookmarkedChannelIds.collectAsStateWithLifecycle()
    val routineChecks by viewModel.routineCheckedIds.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val recentCustomVideos = remember(preferences.recentCustomVideosRaw) {
        PreferencesManager.parseRecentCustomVideos(preferences.recentCustomVideosRaw)
            .map { (title, url) -> CustomStudyVideo(title = title, url = url) }
    }
    val recentDocuments = remember(preferences.recentDocumentsRaw) {
        PreferencesManager.parseRecentDocuments(preferences.recentDocumentsRaw)
    }
    val focusState by viewModel.focusState.collectAsStateWithLifecycle()
    val activeMock by viewModel.activeMock.collectAsStateWithLifecycle()
    val mockResult by viewModel.mockResult.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val aiMessages by aiViewModel.messages.collectAsStateWithLifecycle()
    val tutorState by aiViewModel.tutorState.collectAsStateWithLifecycle()
    val quizGenState by aiViewModel.quizGenState.collectAsStateWithLifecycle()

    var studyInitialTab by remember { mutableStateOf(StudyInitialTab.VIDEOS) }
    var showAiTutor by remember { mutableStateOf(false) }
    var showMistakeNotebook by remember { mutableStateOf(false) }
    var openAiQuizTab by remember { mutableStateOf(false) }
    var showProfileEditor by remember { mutableStateOf(false) }
    var showThemePicker by remember { mutableStateOf(false) }
    var showStudyGroups by remember { mutableStateOf(false) }
    var showPlayAnyVideoDialog by remember { mutableStateOf(false) }
    var showStudyWebPicker by remember { mutableStateOf(false) }
    var pendingGroupInvite by remember { mutableStateOf<String?>(null) }
    var activeMediaRequest by remember { mutableStateOf<InAppMediaRequest?>(null) }
    var activeDocument by remember { mutableStateOf<OpenedDocumentRequest?>(null) }
    var showExamEditor by remember { mutableStateOf(false) }
    var editingExam by remember { mutableStateOf<ExamEntity?>(null) }
    var prefillExamName by remember { mutableStateOf("") }
    var prefillExamCategory by remember { mutableStateOf("AHSEC Board") }
    var prefillExamTargetMillis by remember { mutableStateOf<Long?>(null) }

    // Open Study Groups automatically when user taps a topperfocus://join/CODE share link
    androidx.compose.runtime.LaunchedEffect(incomingInviteCode) {
        if (!incomingInviteCode.isNullOrBlank()) {
            pendingGroupInvite = incomingInviteCode
            showStudyGroups = true
            onConsumeInviteCode()
        }
    }

    // Play any video/lecture link shared from YouTube, Chrome, WhatsApp, etc. distraction-free
    androidx.compose.runtime.LaunchedEffect(incomingSharedVideo) {
        if (incomingSharedVideo != null) {
            viewModel.addRecentCustomVideo(incomingSharedVideo.title, incomingSharedVideo.url)
            activeMediaRequest = incomingSharedVideo
            onConsumeSharedVideo()
        }
    }

    // Wait briefly until DataStore loads so returning students never see a login flash.
    if (!preferences.isLoaded) {
        Box(modifier = Modifier.fillMaxSize())
        return
    }

    // Manage Screen Pinning & Do Not Disturb across both Focus Screen and locked In-App YouTube Player
    LaunchedEffect(focusState.isLockActive) {
        if (focusState.isLockActive) {
            FocusLockHelper.startScreenLock(context)
            FocusLockHelper.enableDndIfPermitted(context)
        } else {
            FocusLockHelper.stopScreenLock(context)
            FocusLockHelper.restoreDndIfChanged(context)
        }
    }

    DisposableEffect(context) {
        onDispose {
            FocusLockHelper.stopScreenLock(context)
            FocusLockHelper.restoreDndIfChanged(context)
        }
    }

    // Active In-App Video Player / Study Web Mode takes over full viewport (handles half/full screen internally)
    activeMediaRequest?.let { req ->
        val ytFocusLocked = focusState.isLockActive && focusState.lockMode == FocusLockMode.YOUTUBE_ONLY
        InAppVideoPlayerScreen(
            request = req,
            onClose = { activeMediaRequest = null },
            lockedTimerSeconds = if (ytFocusLocked) focusState.remainingSeconds else null,
            isFocusLocked = ytFocusLocked,
        )
        return
    }

    // Active In-App PDF / Document Viewer takes over full viewport
    activeDocument?.let { doc ->
        DocumentViewerScreen(
            document = doc,
            onClose = { activeDocument = null },
        )
        return
    }

    if (!preferences.isOnboarded || showProfileEditor) {
        StudentLoginScreen(
            initialName = preferences.studentName,
            initialClass = preferences.studentClass,
            initialPhotoPath = preferences.profilePhotoPath,
            verifiedPhoneNumber = preferences.verifiedPhoneNumber,
            isPhoneVerified = preferences.isPhoneVerified,
            isEditingProfile = showProfileEditor,
            currentThemePresetId = preferences.themePresetId,
            currentThemeMode = preferences.themeMode,
            onSelectThemePreset = viewModel::setThemePreset,
            onSelectThemeMode = viewModel::setThemeMode,
            onPhotoChanged = viewModel::setProfilePhotoPath,
            onPhoneVerified = viewModel::saveVerifiedPhone,
            onClearVerifiedPhone = viewModel::clearVerifiedPhone,
            onContinue = { name, cls ->
                viewModel.saveStudentProfile(name, cls)
                showProfileEditor = false
            },
            onCancelEdit = if (showProfileEditor) {
                { showProfileEditor = false }
            } else null,
        )
        return
    }

    val todayFocusMinutes = remember(focusSessions, nowMillis) {
        viewModel.computeTodayFocusMinutes(focusSessions)
    }
    val streakDays = remember(focusSessions, nowMillis) {
        viewModel.computeStudyStreakDays(focusSessions)
    }
    val primaryExam = remember(exams) {
        exams.firstOrNull { it.isPrimary } ?: exams.firstOrNull()
    }
    val daysRemaining = primaryExam?.let {
        calculateCountdown(it.targetEpochMillis, nowMillis).days
    }

    val isDistractionFreeOverlay =
        showAiTutor ||
            showStudyGroups ||
            showMistakeNotebook ||
            focusState.isLockActive ||
            (selectedTab == NavTab.FOCUS && focusState.isZenMode) ||
            (selectedTab == NavTab.TESTS && activeMock != null)

    if (selectedTab != NavTab.HOME && !isDistractionFreeOverlay) {
        BackHandler { viewModel.selectTab(NavTab.HOME) }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp
        val glass = LocalGlassTokens.current

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = Color.Transparent,
            topBar = {
                if (!isDistractionFreeOverlay) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "EasyPass",
                            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 0.6.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        LiveCornerClockBadge(nowMillis = nowMillis)
                    }
                }
            },
            bottomBar = {
                if (!useRail && !isDistractionFreeOverlay) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(glass.navBorderColor)
                        )
                        NavigationBar(
                            containerColor = glass.navFill,
                            tonalElevation = 0.dp,
                        ) {
                            NAV_DESTINATIONS.forEach { dest ->
                                val selected = selectedTab == dest.tab
                                val label = stringResource(dest.labelRes)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
                                    ),
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail && !isDistractionFreeOverlay) {
                    NavigationRail(
                        containerColor = glass.navFill,
                    ) {
                        NAV_DESTINATIONS.forEach { dest ->
                            val selected = selectedTab == dest.tab
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(1.dp)
                            .background(glass.navBorderColor)
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    if (showMistakeNotebook) {
                        MistakeNotebookScreen(
                            mistakes = mistakeNotes,
                            onToggleMastered = viewModel::setMistakeMastered,
                            onSavePersonalNote = viewModel::updateMistakePersonalNote,
                            onDeleteMistake = viewModel::deleteMistakeNote,
                            onClearMastered = viewModel::clearMasteredMistakes,
                            onClose = { showMistakeNotebook = false },
                        )
                    } else if (showStudyGroups) {
                        StudyGroupsScreen(
                            studentName = preferences.studentName,
                            studentClass = preferences.studentClass,
                            pendingJoinCode = pendingGroupInvite,
                            onConsumeJoinCode = { pendingGroupInvite = null },
                            onClose = { showStudyGroups = false },
                        )
                    } else if (showAiTutor) {
                        AiTutorScreen(
                            messages = aiMessages,
                            tutorState = tutorState,
                            quizGenState = quizGenState,
                            activeExamName = primaryExam?.name ?: preferences.studentClass,
                            daysRemaining = daysRemaining,
                            onSendDoubt = aiViewModel::sendDoubt,
                            onGenerateQuiz = aiViewModel::generateAiMockTest,
                            onQuizReady = { generatedTest ->
                                aiViewModel.consumeGeneratedQuiz()
                                showAiTutor = false
                                viewModel.selectTab(NavTab.TESTS)
                                viewModel.startMockTest(generatedTest, MarkingScheme.COMPETITIVE)
                            },
                            onClearChat = aiViewModel::clearChat,
                            onDismissError = aiViewModel::dismissTutorError,
                            onClose = { showAiTutor = false },
                            openQuizInitially = openAiQuizTab,
                            onWarmUp = aiViewModel::warmUp,
                        )
                    } else {
                        when (selectedTab) {
                            NavTab.HOME -> HomeScreen(
                                exams = exams,
                                nowMillis = nowMillis,
                                focusSessions = focusSessions,
                                mockAttempts = mockAttempts,
                                pendingMistakesCount = pendingMistakesCount,
                                recentDocsCount = recentDocuments.size,
                                todayFocusMinutes = todayFocusMinutes,
                                streakDays = streakDays,
                                mockAttemptsCount = mockAttempts.size,
                                preferences = preferences,
                                onMoveCountdownSlot = viewModel::setCountdownHomeSlot,
                                onSelectPrimaryExam = viewModel::setPrimaryExam,
                                onAddExam = {
                                    editingExam = null
                                    prefillExamName = ""
                                    prefillExamCategory = preferences.studentClass
                                    prefillExamTargetMillis = null
                                    showExamEditor = true
                                },
                                onEditExam = { exam ->
                                    editingExam = exam
                                    prefillExamName = exam.name
                                    prefillExamCategory = exam.category
                                    prefillExamTargetMillis = exam.targetEpochMillis
                                    showExamEditor = true
                                },
                                onQuickAddPresetExam = { preset, suggestedMillis, existing ->
                                    editingExam = existing
                                    prefillExamName = existing?.name ?: preset.name
                                    prefillExamCategory = existing?.category ?: preset.category
                                    prefillExamTargetMillis = existing?.targetEpochMillis ?: suggestedMillis
                                    showExamEditor = true
                                },
                                onNavigate = { viewModel.selectTab(it) },
                                onOpenStudyVideos = {
                                    studyInitialTab = StudyInitialTab.VIDEOS
                                    viewModel.selectTab(NavTab.STUDY)
                                },
                                onOpenDocuments = {
                                    studyInitialTab = StudyInitialTab.DOCS
                                    viewModel.selectTab(NavTab.STUDY)
                                },
                                onOpenFlashcards = {
                                    studyInitialTab = StudyInitialTab.CARDS
                                    viewModel.selectTab(NavTab.STUDY)
                                },
                                onOpenAiTutor = {
                                    openAiQuizTab = false
                                    showAiTutor = true
                                },
                                onOpenMistakeNotebook = { showMistakeNotebook = true },
                                onEditProfile = { showProfileEditor = true },
                                onOpenThemePicker = { showThemePicker = true },
                                onOpenWebMode = { showStudyWebPicker = true },
                                onOpenPlayAnyVideo = { showPlayAnyVideoDialog = true },
                                onOpenGroups = { showStudyGroups = true },
                                onUpdateDailyReminder = viewModel::updateDailyReminder,
                            )

                            NavTab.FOCUS -> FocusScreen(
                                state = focusState,
                                sessions = focusSessions,
                                todayFocusMinutes = todayFocusMinutes,
                                preferences = preferences,
                                onSelectPreset = viewModel::selectFocusPreset,
                                onCustomMinutes = viewModel::setCustomFocusMinutes,
                                onSelectPhase = viewModel::selectFocusPhase,
                                onSelectSubject = viewModel::selectFocusSubject,
                                onToggleRunning = viewModel::toggleFocusRunning,
                                onRequestStartFocus = viewModel::requestStartFocus,
                                onSelectLockMode = viewModel::selectFocusLockMode,
                                onConfirmLockModeAndStart = viewModel::confirmFocusLockModeAndStart,
                                onDismissLockModePicker = viewModel::dismissLockModePicker,
                                onExitFocusLock = viewModel::exitFocusLock,
                                onReset = viewModel::resetFocusTimer,
                                onFinishAndSave = viewModel::finishFocusEarlyAndSave,
                                onToggleZenMode = viewModel::toggleZenMode,
                                onToggleSound = viewModel::setFocusSound,
                                onToggleVibration = viewModel::setFocusVibration,
                                onDismissMessage = viewModel::dismissFocusMessage,
                                onOpenInAppMedia = { activeMediaRequest = it },
                                onOpenPlayAnyVideo = { showPlayAnyVideoDialog = true },
                            )

                            NavTab.TESTS -> MockTestScreen(
                                activeMock = activeMock,
                                mockResult = mockResult,
                                attempts = mockAttempts,
                                pendingMistakesCount = pendingMistakesCount,
                                onStartTest = viewModel::startMockTest,
                                onOpenAiQuizMaker = {
                                    openAiQuizTab = true
                                    showAiTutor = true
                                },
                                onOpenMistakeNotebook = { showMistakeNotebook = true },
                                onSelectOption = viewModel::selectMockOption,
                                onClearOption = viewModel::clearMockOption,
                                onToggleReview = viewModel::toggleMarkForReview,
                                onNavigateQuestion = viewModel::navigateMockQuestion,
                                onSubmitTest = viewModel::submitMockTest,
                                onExitTest = viewModel::exitMockTest,
                                onDismissResult = viewModel::dismissMockResult,
                                onRetakeLast = viewModel::retakeLastMock,
                            )

                            NavTab.STUDY -> StudyScreen(
                                studentClass = preferences.studentClass,
                                initialTab = studyInitialTab,
                                onResetInitialFlag = {
                                    studyInitialTab = StudyInitialTab.VIDEOS
                                },
                                routineCheckedIds = routineChecks,
                                masteredFlashcardIds = preferences.masteredFlashcardIds,
                                recentCustomVideos = recentCustomVideos,
                                recentDocuments = recentDocuments,
                                onToggleRoutine = viewModel::toggleRoutineCheck,
                                onToggleFlashcardMastered = viewModel::toggleFlashcardMastered,
                                onResetFlashcardsMastery = viewModel::resetFlashcardsMastery,
                                onAddRecentCustomVideo = viewModel::addRecentCustomVideo,
                                onRemoveRecentCustomVideo = viewModel::removeRecentCustomVideo,
                                onOpenDocument = { doc ->
                                    viewModel.addRecentDocument(doc.name, doc.uri, doc.mimeType, doc.sizeBytes)
                                    activeDocument = doc
                                },
                                onRemoveRecentDocument = viewModel::removeRecentDocument,
                                onEditProfile = { showProfileEditor = true },
                                onOpenInAppMedia = { activeMediaRequest = it },
                            )

                            NavTab.CHANNELS -> ChannelsScreen(
                                bookmarkedIds = bookmarkedChannels,
                                studentClass = preferences.studentClass,
                                onToggleBookmark = viewModel::toggleChannelBookmark,
                                onOpenInAppMedia = { activeMediaRequest = it },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showThemePicker) {
        ThemePickerDialog(
            currentPresetId = preferences.themePresetId,
            currentThemeMode = preferences.themeMode,
            onSelectPreset = viewModel::setThemePreset,
            onSelectMode = viewModel::setThemeMode,
            onDismiss = { showThemePicker = false },
        )
    }

    if (showPlayAnyVideoDialog) {
        PlayAnyVideoDialog(
            studentClass = preferences.studentClass,
            onDismiss = { showPlayAnyVideoDialog = false },
            onPlay = { request, saveEntry ->
                showPlayAnyVideoDialog = false
                viewModel.addRecentCustomVideo(saveEntry.title, saveEntry.url)
                activeMediaRequest = request
            },
        )
    }

    if (showStudyWebPicker) {
        StudyWebPickerDialog(
            studentClass = preferences.studentClass,
            onDismiss = { showStudyWebPicker = false },
            onOpenInAppMedia = { req -> activeMediaRequest = req },
        )
    }

    if (showExamEditor) {
        ExamEditorDialog(
            initialExam = editingExam,
            prefillName = prefillExamName,
            prefillCategory = prefillExamCategory,
            prefillTargetMillis = prefillExamTargetMillis,
            onDismiss = { showExamEditor = false },
            onSave = { name, category, targetMillis, colorIndex, remindersEnabled, setAsPrimary, existingId ->
                viewModel.saveExam(
                    name = name,
                    category = category,
                    targetEpochMillis = targetMillis,
                    colorIndex = colorIndex,
                    remindersEnabled = remindersEnabled,
                    setAsPrimary = setAsPrimary,
                    existingId = existingId,
                )
                showExamEditor = false
            },
            onDelete = if (editingExam != null) {
                { examId ->
                    viewModel.deleteExam(examId)
                    showExamEditor = false
                }
            } else null,
        )
    }
}
