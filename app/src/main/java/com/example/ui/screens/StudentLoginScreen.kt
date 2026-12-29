package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.content.RevisionVideosCatalog
import com.example.ui.components.LocalArtworkImage
import com.example.ui.components.PillTag
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.deleteLocalProfilePhoto
import com.example.ui.components.saveProfilePhotoLocally
import com.example.ui.theme.StudyPalette
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentLoginScreen(
    initialName: String = "",
    initialClass: String = "AHSEC Board",
    initialPhotoPath: String = "",
    verifiedPhoneNumber: String = "",
    isPhoneVerified: Boolean = false,
    isEditingProfile: Boolean = false,
    currentThemePresetId: String = "indigo",
    currentThemeMode: String = "system",
    onSelectThemePreset: (String) -> Unit = {},
    onSelectThemeMode: (String) -> Unit = {},
    onPhotoChanged: (String) -> Unit = {},
    onPhoneVerified: (String) -> Unit = {},
    onClearVerifiedPhone: () -> Unit = {},
    onContinue: (name: String, studentClass: String) -> Unit,
    onCancelEdit: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var studentName by remember(initialName) { mutableStateOf(initialName) }
    var selectedClass by remember(initialClass) {
        mutableStateOf(RevisionVideosCatalog.normalizeStudentClass(initialClass))
    }
    var photoPath by remember(initialPhotoPath) { mutableStateOf(initialPhotoPath) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var showAppreciationDialog by remember { mutableStateOf(false) }
    var showThemePicker by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = saveProfilePhotoLocally(context, uri)
                if (savedPath != null) {
                    photoPath = savedPath
                    onPhotoChanged(savedPath)
                    Toast.makeText(context, "Profile picture updated!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Could not load that image. Please try another.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val trimmedName = studentName.trim()
    val firstName = trimmedName.substringBefore(" ").ifBlank { "" }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top subtle theme button row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { showThemePicker = true }
                        .testTag("login_theme_btn"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            Icons.Default.Palette,
                            contentDescription = "Change app theme and dark mode",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Theme",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }

            // Colorful Hero Welcome Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(StudyPalette.HeroAuroraBrush),
            ) {
                LocalArtworkImage(
                    drawableRes = R.drawable.img_hero_study,
                    contentDescription = stringResource(R.string.cd_hero_banner),
                    modifier = Modifier.matchParentSize(),
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xDD2E1B73),
                                    Color(0xCC5B21B6),
                                    Color(0xAA0F766E),
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Default.School,
                            contentDescription = null,
                            tint = StudyPalette.SunGold,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Text(
                        text = "EasyPass",
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White,
                    )
                    Text(
                        text = if (isEditingProfile) "Update Your Student Profile"
                        else "Your distraction-free focus timer, mock tests, PDF reader & class-only Revision and One-Shot videos.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center,
                    )
                    PillTag(
                        text = "Developed by REKIB",
                        containerColor = StudyPalette.SunGold,
                        contentColor = Color(0xFF1E1B4B),
                    )
                }
            }

            // Form Card
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isEditingProfile) "Edit Your Details" else "Quick Student Login",
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Text(
                            text = "We show only videos and study content matched to your selected class.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    // Profile Picture Picker (Zero-Permission Android Photo Picker)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("profile_avatar_picker"),
                            contentAlignment = Alignment.Center,
                        ) {
                            ProfileAvatar(
                                photoPath = photoPath,
                                displayName = studentName,
                                size = 94.dp,
                                borderWidth = 3.dp,
                            )
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(32.dp)
                                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.PhotoCamera,
                                        contentDescription = "Choose profile picture",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.testTag("profile_add_photo_btn"),
                            ) {
                                Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (photoPath.isBlank()) "Add Profile Photo" else "Change Photo")
                            }
                            if (photoPath.isNotBlank()) {
                                TextButton(
                                    onClick = {
                                        deleteLocalProfilePhoto(photoPath)
                                        photoPath = ""
                                        onPhotoChanged("")
                                        Toast.makeText(context, "Profile picture removed", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.testTag("profile_remove_photo_btn"),
                                ) {
                                    Icon(
                                        Icons.Default.DeleteOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("Remove", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = studentName,
                        onValueChange = {
                            studentName = it
                            nameError = null
                        },
                        label = { Text("Your Name") },
                        placeholder = { Text("Enter your full name") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        },
                        singleLine = true,
                        isError = nameError != null,
                        supportingText = nameError?.let { err -> { Text(err) } },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_name_input"),
                    )

                    // Live warm appreciation preview as soon as the student enters their name
                    AnimatedVisibility(
                        visible = firstName.isNotEmpty(),
                        enter = fadeIn() + scaleIn(initialScale = 0.95f),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("live_appreciation_banner"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    tint = StudyPalette.EnglishAmber,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = "Awesome energy, $firstName! Proud to see you focused on your $selectedClass goals.",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }
                    }

                    Text(
                        text = "Select Your Class / Target Exam",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        RevisionVideosCatalog.allClasses.forEachIndexed { idx, cls ->
                            val selected = selectedClass == cls
                            val accent = StudyPalette.ExamCardPalette[idx.mod(StudyPalette.ExamCardPalette.size)]
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) accent else MaterialTheme.colorScheme.surfaceVariant,
                                shadowElevation = if (selected) 3.dp else 0.dp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .then(
                                        if (selected) Modifier.border(2.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                                        else Modifier
                                    )
                                    .clickable { selectedClass = cls }
                                    .testTag("login_class_${cls.replace(" ", "_").lowercase()}"),
                            ) {
                                Text(
                                    text = cls,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                )
                            }
                        }
                    }

                    PhoneOtpVerificationCard(
                        verifiedPhoneNumber = verifiedPhoneNumber,
                        isPhoneVerified = isPhoneVerified,
                        onPhoneVerified = onPhoneVerified,
                        onClearVerifiedPhone = onClearVerifiedPhone,
                    )

                    Spacer(Modifier.height(4.dp))

                    Button(
                        onClick = {
                            if (trimmedName.isBlank()) {
                                nameError = "Please enter your name to continue"
                                return@Button
                            }
                            showAppreciationDialog = true
                        },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                        ),
                        contentPadding = PaddingValues(vertical = 15.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_continue_btn"),
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isEditingProfile) "Save Profile" else "Start Preparing",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }

                    if (isEditingProfile && onCancelEdit != null) {
                        TextButton(
                            onClick = onCancelEdit,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                        ) {
                            Text("Cancel")
                        }
                    }
                }
            }

            // Creator credit footer
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
            ) {
                Text(
                    text = "DEVELOPED BY REKIB",
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.6.sp),
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("developer_credit_login"),
                )
                Text(
                    text = "Built with focus for every student preparing for their dream exam",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }

    // Celebratory Appreciation Dialog after student enters their name
    if (showAppreciationDialog) {
        AppreciationDialog(
            studentName = trimmedName,
            studentClass = selectedClass,
            photoPath = photoPath,
            isEditing = isEditingProfile,
            onProceed = {
                showAppreciationDialog = false
                onContinue(trimmedName, selectedClass)
            },
        )
    }

    if (showThemePicker) {
        ThemePickerDialog(
            currentPresetId = currentThemePresetId,
            currentThemeMode = currentThemeMode,
            onSelectPreset = onSelectThemePreset,
            onSelectMode = onSelectThemeMode,
            onDismiss = { showThemePicker = false },
        )
    }
}

@Composable
private fun AppreciationDialog(
    studentName: String,
    studentClass: String,
    photoPath: String,
    isEditing: Boolean,
    onProceed: () -> Unit,
) {
    val firstName = studentName.substringBefore(" ").ifBlank { studentName }
    Dialog(
        onDismissRequest = onProceed,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF4338CA),
                                    Color(0xFF7C3AED),
                                    Color(0xFFEC4899),
                                )
                            )
                        )
                        .padding(vertical = 28.dp, horizontal = 20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (photoPath.isNotBlank()) {
                            ProfileAvatar(
                                photoPath = photoPath,
                                displayName = studentName,
                                size = 76.dp,
                                borderColor = StudyPalette.SunGold,
                                borderWidth = 3.dp,
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Default.Celebration,
                                    contentDescription = "Celebration badge",
                                    tint = StudyPalette.SunGold,
                                    modifier = Modifier.size(36.dp),
                                )
                            }
                        }
                        PillTag(
                            text = if (isEditing) "PROFILE UPDATED" else "FUTURE TOPPER",
                            containerColor = StudyPalette.SunGold,
                            contentColor = Color(0xFF1E1B4B),
                        )
                        Text(
                            text = "You're Incredible, $firstName!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = if (isEditing) {
                            "Thank you for keeping your study space sharp, $studentName! We've updated your feed to show only $studentClass revision videos."
                        } else {
                            "We truly appreciate you choosing to invest in yourself today, $studentName! Every great $studentClass result begins with one focused decision — and you just made it."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Your Study Mode now shows only $studentClass revision videos so nothing distracts you.",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                    Button(
                        onClick = onProceed,
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("appreciation_proceed_btn"),
                    ) {
                        Text(
                            text = if (isEditing) "Back to Studying" else "Let's Go, $firstName!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}
