package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.attemptAutoSignIn
import com.example.auth.signOutFromGoogle
import com.example.data.ClubConstants
import com.example.data.ClubRepository
import com.example.data.MemberProfile
import com.example.data.ThemePreferences
import com.example.data.UiState
import com.example.ui.AppTab
import com.example.ui.ClubSubTab
import com.example.ui.MainViewModel
import com.example.ui.components.ClubLogo
import com.example.ui.components.MemberAvatar
import com.example.ui.screens.AboutDeveloperDialog
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.ClubHubScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DirectoryScreen
import com.example.ui.screens.PendingApprovalScreen
import com.example.ui.screens.ProfileDialog
import com.example.ui.theme.SpiGold
import com.example.ui.theme.SpiItClubTheme
import com.example.ui.theme.SpiNavy
import com.example.ui.theme.SpiNavyDeep
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    trySend(currentUser)
    awaitClose { removeAuthStateListener(listener) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val themePrefs = remember(context) { ThemePreferences(context.applicationContext) }
            val darkOverride by themePrefs.darkModeOverride.collectAsStateWithLifecycle(initialValue = null)
            val isDark = darkOverride ?: isSystemInDarkTheme()
            val scope = rememberCoroutineScope()

            SpiItClubTheme(darkTheme = isDark) {
                SpiClubAppRoot(
                    isDark = isDark,
                    onToggleTheme = {
                        scope.launch { themePrefs.setDarkMode(!isDark) }
                    },
                )
            }
        }
    }
}

@Composable
private fun SpiClubAppRoot(
    isDark: Boolean,
    onToggleTheme: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val authFlow = remember { Firebase.auth.authStateFlow() }
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)
    var autoSignInAttempted by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!autoSignInAttempted) {
            autoSignInAttempted = true
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                scope = scope,
                onAuthSuccess = {},
                onUnauthenticated = {},
            )
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            val vm: MainViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val dbId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(dbId)
                        MainViewModel(
                            repository = ClubRepository(db),
                            currentUserId = user.uid,
                        )
                    }
                },
            )
            AuthenticatedAppShell(
                viewModel = vm,
                isDark = isDark,
                onToggleTheme = onToggleTheme,
                onSignOut = {
                    signOutFromGoogle(
                        credentialManager = credentialManager,
                        scope = scope,
                    )
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedAppShell(
    viewModel: MainViewModel,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onSignOut: () -> Unit,
) {
    val bootstrapping by viewModel.bootstrapping.collectAsStateWithLifecycle()
    val bootstrapError by viewModel.bootstrapError.collectAsStateWithLifecycle()
    val profileState by viewModel.myProfile.collectAsStateWithLifecycle()
    val privateInfo by viewModel.myPrivateInfo.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val members by viewModel.members.collectAsStateWithLifecycle()
    val notices by viewModel.notices.collectAsStateWithLifecycle()
    val resources by viewModel.resources.collectAsStateWithLifecycle()
    val attendance by viewModel.attendance.collectAsStateWithLifecycle()
    val finance by viewModel.finance.collectAsStateWithLifecycle()
    val slides by viewModel.slides.collectAsStateWithLifecycle()
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val selectedRoom by viewModel.selectedRoom.collectAsStateWithLifecycle()
    val messagesState by viewModel.activeMessages.collectAsStateWithLifecycle()
    val reports by viewModel.reports.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()

    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val clubSubTab by viewModel.clubSubTab.collectAsStateWithLifecycle()
    val adminSubTab by viewModel.adminSubTab.collectAsStateWithLifecycle()
    val viewIdMember by viewModel.viewIdMember.collectAsStateWithLifecycle()

    var showProfileDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.toastEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val profile: MemberProfile? = (profileState as? UiState.Success)?.data
    if (bootstrapping || profileState is UiState.Loading || (profile == null && bootstrapError == null && profileState !is UiState.Error)) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(listOf(SpiNavyDeep, SpiNavy))),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                ClubLogo(size = 84.dp, borderWidth = 3.dp, borderColor = SpiGold)
                Spacer(modifier = Modifier.height(18.dp))
                CircularProgressIndicator(color = SpiGold)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Syncing SPI IT Club...",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                )
            }
        }
        return
    }

    val errorMsg = bootstrapError ?: (profileState as? UiState.Error)?.message
    if (profile == null && errorMsg != null) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(24.dp),
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(24.dp),
                ) {
                    ClubLogo(size = 68.dp)
                    Text("Connection Issue", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = errorMsg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { viewModel.bootstrap() }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retry")
                        }
                        Button(onClick = onSignOut) {
                            Text("Sign Out")
                        }
                    }
                }
            }
        }
        return
    }

    val me = profile ?: return
    if (me.status == "pending") {
        PendingApprovalScreen(
            member = me,
            onRefresh = { viewModel.bootstrap() },
            onSignOut = onSignOut,
        )
        return
    }

    val pendingCount = remember(members) { members.count { it.status == "pending" } }
    val visibleTabs = remember(me.admin) {
        if (me.admin) AppTab.entries else AppTab.entries.filter { it != AppTab.ADMIN }
    }
    val effectiveTab = if (activeTab == AppTab.ADMIN && !me.admin) AppTab.HOME else activeTab

    if (effectiveTab != AppTab.HOME) {
        BackHandler {
            viewModel.selectTab(AppTab.HOME)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    navigationIcon = {
                        Box(modifier = Modifier.padding(start = 12.dp, end = 6.dp)) {
                            ClubLogo(size = 38.dp, borderWidth = 1.5.dp, borderColor = SpiGold)
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = settings.clubName.ifBlank { ClubConstants.CLUB_NAME },
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${settings.department} • ${settings.currentSession}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("theme_toggle_button"),
                        ) {
                            Icon(
                                imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = if (isDark) "Switch to light mode" else "Switch to dark mode",
                            )
                        }
                        IconButton(
                            onClick = { showAboutDialog = true },
                            modifier = Modifier.testTag("about_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = "About SPI IT Club",
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { showProfileDialog = true }
                                .testTag("profile_avatar_button"),
                        ) {
                            MemberAvatar(
                                name = me.name,
                                photoUrl = me.photoUrl,
                                size = 34.dp,
                                ringColor = if (me.superAdmin) SpiGold else null,
                            )
                        }
                    },
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        visibleTabs.forEach { tab ->
                            val badgeCount = if (tab == AppTab.ADMIN) pendingCount + reports.size else 0
                            NavigationBarItem(
                                selected = effectiveTab == tab,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (badgeCount > 0) {
                                                Badge { Text("$badgeCount") }
                                            }
                                        },
                                    ) {
                                        Icon(tab.icon(), contentDescription = tab.label)
                                    }
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                            )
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
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        visibleTabs.forEach { tab ->
                            val badgeCount = if (tab == AppTab.ADMIN) pendingCount + reports.size else 0
                            NavigationRailItem(
                                selected = effectiveTab == tab,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (badgeCount > 0) {
                                                Badge { Text("$badgeCount") }
                                            }
                                        },
                                    ) {
                                        Icon(tab.icon(), contentDescription = tab.label)
                                    }
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}"),
                            )
                        }
                    }
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (effectiveTab) {
                        AppTab.HOME -> DashboardScreen(
                            me = me,
                            settings = settings,
                            members = members,
                            notices = notices,
                            attendance = attendance,
                            finance = finance,
                            customSlides = slides,
                            roomCount = conversations.size,
                            onNavigateTab = viewModel::selectTab,
                            onOpenClubSub = { sub -> viewModel.openClubSub(sub) },
                            onOpenAdminSub = viewModel::openAdminSub,
                            onOpenAbout = { showAboutDialog = true },
                        )
                        AppTab.DIRECTORY -> DirectoryScreen(
                            me = me,
                            members = members,
                            onOpenDm = viewModel::openDirectMessage,
                            onViewId = { m -> viewModel.openClubSub(ClubSubTab.ID_CARD, m) },
                            onAdminUpdateMember = viewModel::adminUpdateMember,
                        )
                        AppTab.CHAT -> ChatScreen(
                            me = me,
                            settings = settings,
                            members = members,
                            rooms = conversations,
                            selectedRoom = selectedRoom,
                            messagesState = messagesState,
                            onSelectRoom = viewModel::selectRoom,
                            onOpenDm = viewModel::openDirectMessage,
                            onSendMessage = viewModel::sendMessage,
                            onToggleReaction = viewModel::toggleReaction,
                            onDeleteMessage = viewModel::deleteMessage,
                            onReportMessage = viewModel::reportMessage,
                        )
                        AppTab.CLUB -> ClubHubScreen(
                            me = me,
                            settings = settings,
                            members = members,
                            subTab = clubSubTab,
                            viewIdMember = viewIdMember,
                            notices = notices,
                            resources = resources,
                            attendance = attendance,
                            finance = finance,
                            onSelectSubTab = { sub -> viewModel.openClubSub(sub) },
                            onSaveAttendance = { course, dateLabel, records ->
                                viewModel.saveAttendance(course, dateLabel, records)
                            },
                            onAddNotice = { title, cat, pinned, body ->
                                viewModel.addNotice(title, cat, pinned, body)
                            },
                            onDeleteNotice = viewModel::deleteNotice,
                            onAddResource = { course, title, type, url ->
                                viewModel.addResource(course, title, type, url)
                            },
                            onDeleteResource = viewModel::deleteResource,
                            onAddFund = { txType, category, amount, note ->
                                viewModel.addFund(txType, category, amount, note)
                            },
                            onDeleteFund = viewModel::deleteFund,
                            onToast = viewModel::emitToast,
                        )
                        AppTab.ADMIN -> AdminScreen(
                            me = me,
                            subTab = adminSubTab,
                            settings = settings,
                            members = members,
                            slides = slides,
                            reports = reports,
                            auditLogs = auditLogs,
                            onSelectSubTab = viewModel::openAdminSub,
                            onApproveMember = viewModel::approveMember,
                            onRejectMember = viewModel::rejectPendingMember,
                            onAdminUpdateMember = viewModel::adminUpdateMember,
                            onViewId = { m -> viewModel.openClubSub(ClubSubTab.ID_CARD, m) },
                            onAddSlide = { tag, theme, title, body, cta, action ->
                                viewModel.addSlide(tag, theme, title, body, cta, action)
                            },
                            onToggleSlide = viewModel::toggleSlide,
                            onDeleteSlide = viewModel::deleteSlide,
                            onResolveReport = viewModel::resolveReport,
                            onSaveSettings = viewModel::saveSettings,
                        )
                    }
                }
            }
        }
    }

    if (showProfileDialog) {
        ProfileDialog(
            member = me,
            privateInfo = privateInfo,
            onDismiss = { showProfileDialog = false },
            onSave = { name, nameBn, semester, bio, phone, boardRoll, email ->
                viewModel.saveOwnProfile(name, nameBn, semester, bio, phone, boardRoll, email) {
                    showProfileDialog = false
                }
            },
            onSignOut = {
                showProfileDialog = false
                onSignOut()
            },
        )
    }

    if (showAboutDialog) {
        AboutDeveloperDialog(onDismiss = { showAboutDialog = false })
    }
}

private fun AppTab.icon(): ImageVector = when (this) {
    AppTab.HOME -> Icons.Rounded.Home
    AppTab.DIRECTORY -> Icons.Rounded.Groups
    AppTab.CHAT -> Icons.Rounded.ChatBubble
    AppTab.CLUB -> Icons.Rounded.Badge
    AppTab.ADMIN -> Icons.Rounded.AdminPanelSettings
}
