package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.groups.GoogleSignInButton
import com.example.groups.GroupMessage
import com.example.groups.GroupsUiState
import com.example.groups.ShareLinkHelper
import com.example.groups.StudyGroup
import com.example.groups.StudyGroupsRepository
import com.example.groups.StudyGroupsViewModel
import com.example.groups.attemptAutoSignIn
import com.example.groups.signOutFromGroups
import com.example.ui.components.PillTag
import com.example.ui.theme.StudyPalette
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

fun sharePlainText(context: Context, chooserTitle: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }.onFailure {
        Toast.makeText(context, "No share app available", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun StudyGroupsScreen(
    studentName: String,
    studentClass: String,
    pendingJoinCode: String?,
    onConsumeJoinCode: () -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var authError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = { },
                scope = scope,
            )
        }
    }

    BackHandler { onClose() }

    val user = currentUser
    if (user == null) {
        StudyGroupsAuthGate(
            studentName = studentName,
            studentClass = studentClass,
            pendingJoinCode = pendingJoinCode,
            authError = authError,
            onAuthSuccess = {
                authError = null
                currentUser = Firebase.auth.currentUser
            },
            onAuthError = { authError = it },
            onShareApp = {
                sharePlainText(
                    context,
                    "Share EasyPass",
                    ShareLinkHelper.buildAppInviteMessage(studentName, studentClass),
                )
            },
            onCopyAppLink = {
                clipboard.setText(AnnotatedString(ShareLinkHelper.APP_WEB_URL))
                Toast.makeText(context, "App link copied!", Toast.LENGTH_SHORT).show()
            },
            onClose = onClose,
        )
    } else {
        val uid = user.uid
        key(uid) {
            val groupsViewModel: StudyGroupsViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                        StudyGroupsViewModel(StudyGroupsRepository(db), uid)
                    }
                },
            )
            StudyGroupsAuthenticatedContent(
                viewModel = groupsViewModel,
                currentUserId = uid,
                studentName = studentName.ifBlank { user.displayName ?: "Student" },
                studentClass = studentClass,
                pendingJoinCode = pendingJoinCode,
                onConsumeJoinCode = onConsumeJoinCode,
                onSignOut = {
                    signOutFromGroups(credentialManager, scope) {
                        currentUser = null
                    }
                },
                onClose = onClose,
            )
        }
    }
}

@Composable
private fun StudyGroupsAuthGate(
    studentName: String,
    studentClass: String,
    pendingJoinCode: String?,
    authError: String?,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onShareApp: () -> Unit,
    onCopyAppLink: () -> Unit,
    onClose: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("groups_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("Friends & Study Groups", style = MaterialTheme.typography.headlineSmall)
            }

            // Share App Link works immediately even before signing in!
            ShareAppBannerCard(
                onShareApp = onShareApp,
                onCopyAppLink = onCopyAppLink,
            )

            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Default.GroupAdd,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Text(
                        text = "Create & Join Study Groups",
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Sign in with Google to sync study groups across devices, add friends using invite codes or share links, and post daily focus check-ins.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    if (!pendingJoinCode.isNullOrBlank()) {
                        PillTag(
                            text = "Invite Ready: $pendingJoinCode",
                            containerColor = StudyPalette.ChemistrySoft,
                            contentColor = StudyPalette.ChemistryGreen,
                        )
                    }
                    if (!authError.isNullOrBlank()) {
                        Text(
                            text = authError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                        )
                    }
                    GoogleSignInButton(
                        onAuthSuccess = onAuthSuccess,
                        onAuthError = onAuthError,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun StudyGroupsAuthenticatedContent(
    viewModel: StudyGroupsViewModel,
    currentUserId: String,
    studentName: String,
    studentClass: String,
    pendingJoinCode: String?,
    onConsumeJoinCode: () -> Unit,
    onSignOut: () -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val groupsState by viewModel.groupsState.collectAsStateWithLifecycle()
    val selectedGroup by viewModel.selectedGroup.collectAsStateWithLifecycle()
    val messagesState by viewModel.messagesState.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    var showCreateDialog by remember { mutableStateOf(false) }
    var showJoinDialog by remember { mutableStateOf(false) }
    var joinInputPrefill by remember { mutableStateOf("") }

    // If opened from a topperfocus://join/CODE share link, open Join dialog pre-filled
    LaunchedEffect(pendingJoinCode) {
        if (!pendingJoinCode.isNullOrBlank()) {
            joinInputPrefill = pendingJoinCode
            showJoinDialog = true
            onConsumeJoinCode()
        }
    }

    LaunchedEffect(statusBanner) {
        statusBanner?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearBanner()
        }
    }

    val activeGroup = selectedGroup
    if (activeGroup != null) {
        BackHandler { viewModel.selectGroup(null) }
        // Keep active group refreshed from real-time groups list
        val syncedGroup = (groupsState as? GroupsUiState.Success)
            ?.data?.firstOrNull { it.inviteCode == activeGroup.inviteCode }
            ?: activeGroup
        GroupRoomView(
            group = syncedGroup,
            currentUserId = currentUserId,
            senderName = studentName,
            messagesState = messagesState,
            onBack = { viewModel.selectGroup(null) },
            onShareInvite = {
                sharePlainText(
                    context,
                    "Invite Friends to ${syncedGroup.name}",
                    ShareLinkHelper.buildGroupInviteMessage(syncedGroup, studentName),
                )
            },
            onCopyCode = {
                clipboard.setText(AnnotatedString(syncedGroup.inviteCode))
                Toast.makeText(context, "Invite code ${syncedGroup.inviteCode} copied!", Toast.LENGTH_SHORT).show()
            },
            onCopyLink = {
                clipboard.setText(AnnotatedString(ShareLinkHelper.groupDeepLink(syncedGroup.inviteCode)))
                Toast.makeText(context, "Group share link copied!", Toast.LENGTH_SHORT).show()
            },
            onSendMessage = { text -> viewModel.sendMessage(syncedGroup, text, studentName) },
            onLeaveGroup = { viewModel.leaveGroup(syncedGroup) },
            onDeleteGroup = { viewModel.deleteGroup(syncedGroup) },
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onClose, modifier = Modifier.testTag("groups_close_btn")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Home")
                        }
                        Column {
                            Text("Study Groups", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = "Invite friends & revise together",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    IconButton(onClick = onSignOut, modifier = Modifier.testTag("groups_sign_out_btn")) {
                        Icon(
                            Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Sign out of Study Groups",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item {
                ShareAppBannerCard(
                    onShareApp = {
                        sharePlainText(
                            context,
                            "Share EasyPass",
                            ShareLinkHelper.buildAppInviteMessage(studentName, studentClass),
                        )
                    },
                    onCopyAppLink = {
                        clipboard.setText(AnnotatedString(ShareLinkHelper.APP_WEB_URL))
                        Toast.makeText(context, "Share link copied!", Toast.LENGTH_SHORT).show()
                    },
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = { showCreateDialog = true },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("create_group_btn"),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Create Group", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            joinInputPrefill = ""
                            showJoinDialog = true
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("join_group_btn"),
                    ) {
                        Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Join by Link/Code", maxLines = 1)
                    }
                }
            }

            when (val state = groupsState) {
                is GroupsUiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }

                is GroupsUiState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    }
                }

                is GroupsUiState.Success -> {
                    if (state.data.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        Icons.Default.Group,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(36.dp),
                                    )
                                    Text("No study groups yet", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "Create your own group and share the invite link with classmates, or paste a friend's invite code to join.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    } else {
                        items(state.data, key = { it.inviteCode }) { group ->
                            GroupSummaryCard(
                                group = group,
                                onOpen = { viewModel.selectGroup(group) },
                                onShare = {
                                    sharePlainText(
                                        context,
                                        "Share ${group.name}",
                                        ShareLinkHelper.buildGroupInviteMessage(group, studentName),
                                    )
                                },
                                onCopyCode = {
                                    clipboard.setText(AnnotatedString(group.inviteCode))
                                    Toast.makeText(context, "Code ${group.inviteCode} copied!", Toast.LENGTH_SHORT).show()
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateGroupDialog(
            defaultClass = studentClass,
            isBusy = isBusy,
            onDismiss = { showCreateDialog = false },
            onCreate = { name, targetClass, desc ->
                viewModel.createGroup(name, targetClass, desc, studentName)
                showCreateDialog = false
            },
        )
    }

    if (showJoinDialog) {
        JoinGroupDialog(
            initialCodeOrLink = joinInputPrefill,
            isBusy = isBusy,
            onDismiss = { showJoinDialog = false },
            onJoin = { raw ->
                viewModel.joinGroup(raw, studentName)
                showJoinDialog = false
            },
        )
    }
}

@Composable
private fun ShareAppBannerCard(
    onShareApp: () -> Unit,
    onCopyAppLink: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF047857),
                        Color(0xFF0D9488),
                        Color(0xFF2563EB),
                    )
                )
            ),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PillTag(
                text = "INVITE FRIENDS",
                containerColor = Color.White.copy(alpha = 0.22f),
                contentColor = Color.White,
            )
            Text(
                text = "Share EasyPass with Classmates",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
            )
            Text(
                text = "Send this app link to your friends on WhatsApp, Telegram, or SMS so you can study distraction-free together.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.9f),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onShareApp,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudyPalette.SunGold,
                        contentColor = Color(0xFF1E1B4B),
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("share_app_link_btn"),
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share Link", fontWeight = FontWeight.ExtraBold)
                }
                OutlinedButton(
                    onClick = onCopyAppLink,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier.testTag("copy_app_link_btn"),
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy app link", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Copy")
                }
            }
        }
    }
}

@Composable
private fun GroupSummaryCard(
    group: StudyGroup,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onCopyCode: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen() }
            .testTag("group_card_${group.inviteCode}"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = group.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (group.description.isNotBlank()) {
                        Text(
                            text = group.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                IconButton(onClick = onShare) {
                    Icon(
                        Icons.Default.Share,
                        contentDescription = "Share invite link for ${group.name}",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PillTag(
                    text = group.targetClass,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                PillTag(
                    text = "${group.memberUids.size} members",
                    containerColor = StudyPalette.ChemistrySoft,
                    contentColor = StudyPalette.ChemistryGreen,
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onCopyCode() },
                ) {
                    Text(
                        text = "Code: ${group.inviteCode}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun GroupRoomView(
    group: StudyGroup,
    currentUserId: String,
    senderName: String,
    messagesState: GroupsUiState<List<GroupMessage>>,
    onBack: () -> Unit,
    onShareInvite: () -> Unit,
    onCopyCode: () -> Unit,
    onCopyLink: () -> Unit,
    onSendMessage: (String) -> Unit,
    onLeaveGroup: () -> Unit,
    onDeleteGroup: () -> Unit,
) {
    var messageText by remember { mutableStateOf("") }
    var showConfirmDelete by remember { mutableStateOf(false) }
    val isOwner = group.ownerId == currentUserId

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Group header bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to groups")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = group.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${group.targetClass} • ${group.memberUids.size} members • ${group.inviteCode}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onShareInvite, modifier = Modifier.testTag("group_room_share_btn")) {
                        Icon(Icons.Default.Share, contentDescription = "Share invite link", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { showConfirmDelete = true }) {
                        Icon(
                            if (isOwner) Icons.Default.Delete else Icons.AutoMirrored.Filled.Logout,
                            contentDescription = if (isOwner) "Delete group" else "Leave group",
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                // Member strip + copy invite actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onCopyCode() },
                    ) {
                        Text(
                            text = "Copy Code: ${group.inviteCode}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onCopyLink() },
                    ) {
                        Text(
                            text = "Copy Share Link",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                    group.memberNames.values.forEach { memberName ->
                        PillTag(
                            text = memberName,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Messages list
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            when (messagesState) {
                is GroupsUiState.Loading -> {
                    item {
                        Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is GroupsUiState.Error -> {
                    item {
                        Text(messagesState.message, color = MaterialTheme.colorScheme.error)
                    }
                }
                is GroupsUiState.Success -> {
                    if (messagesState.data.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "Say hi, share today's focus goal, or tap Share to invite friends with code ${group.inviteCode}!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                    } else {
                        items(messagesState.data, key = { it.id.ifBlank { "${it.senderId}_${it.text.hashCode()}" } }) { msg ->
                            val isMe = msg.senderId == currentUserId
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(
                                        topStart = 18.dp,
                                        topEnd = 18.dp,
                                        bottomStart = if (isMe) 18.dp else 4.dp,
                                        bottomEnd = if (isMe) 4.dp else 18.dp,
                                    ),
                                    color = if (isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    tonalElevation = if (isMe) 0.dp else 2.dp,
                                    modifier = Modifier.widthIn(max = 280.dp),
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                        Text(
                                            text = if (isMe) "You ($senderName)" else msg.senderName,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isMe) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                            else MaterialTheme.colorScheme.primary,
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = msg.text,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (isMe) MaterialTheme.colorScheme.onPrimary
                                            else MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Composer bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { if (it.length <= 500) messageText = it },
                    placeholder = { Text("Share your study target or cheer...") },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("group_message_input"),
                )
                IconButton(
                    onClick = {
                        val text = messageText.trim()
                        if (text.isNotEmpty()) {
                            onSendMessage(text)
                            messageText = ""
                        }
                    },
                    enabled = messageText.isNotBlank(),
                    modifier = Modifier.testTag("group_send_btn"),
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send message",
                        tint = if (messageText.isNotBlank()) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    if (showConfirmDelete) {
        AlertDialog(
            onDismissRequest = { showConfirmDelete = false },
            title = { Text(if (isOwner) "Delete Group?" else "Leave Group?") },
            text = {
                Text(
                    if (isOwner) "This removes \"${group.name}\" for you and stops new check-ins."
                    else "You can rejoin later with invite code ${group.inviteCode}."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDelete = false
                        if (isOwner) onDeleteGroup() else onLeaveGroup()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) {
                    Text(if (isOwner) "Delete" else "Leave")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDelete = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun CreateGroupDialog(
    defaultClass: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onCreate: (name: String, targetClass: String, description: String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var targetClass by remember { mutableStateOf(defaultClass) }
    var description by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Study Group") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it.take(60)
                        error = null
                    },
                    label = { Text("Group Name") },
                    placeholder = { Text("e.g., Mission 98% Physics") },
                    singleLine = true,
                    isError = error != null,
                    supportingText = error?.let { msg -> { Text(msg) } },
                    modifier = Modifier.fillMaxWidth().testTag("create_group_name_input"),
                )
                OutlinedTextField(
                    value = targetClass,
                    onValueChange = { targetClass = it.take(30) },
                    label = { Text("Class / Exam") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(200) },
                    label = { Text("Goal (Optional)") },
                    placeholder = { Text("Daily 2h focus check-ins") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                enabled = !isBusy,
                onClick = {
                    if (name.trim().length < 2) {
                        error = "Enter at least 2 characters"
                        return@Button
                    }
                    onCreate(name, targetClass, description)
                },
                modifier = Modifier.testTag("confirm_create_group_btn"),
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
private fun JoinGroupDialog(
    initialCodeOrLink: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onJoin: (String) -> Unit,
) {
    var codeOrLink by remember(initialCodeOrLink) { mutableStateOf(initialCodeOrLink) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Join Study Group") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Paste your friend's invite code or topperfocus://join/... share link.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = codeOrLink,
                    onValueChange = {
                        codeOrLink = it
                        error = null
                    },
                    label = { Text("Invite Code or Link") },
                    placeholder = { Text("e.g., TF7K9M2P") },
                    singleLine = true,
                    isError = error != null,
                    supportingText = error?.let { msg -> { Text(msg) } },
                    modifier = Modifier.fillMaxWidth().testTag("join_group_code_input"),
                )
            }
        },
        confirmButton = {
            Button(
                enabled = !isBusy,
                onClick = {
                    if (ShareLinkHelper.extractInviteCodeFromLink(codeOrLink) == null) {
                        error = "Enter a valid 6–16 character code or link"
                        return@Button
                    }
                    onJoin(codeOrLink)
                },
                modifier = Modifier.testTag("confirm_join_group_btn"),
            ) {
                Text("Join Group")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
