package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Public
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.auth.performSignOut
import com.example.data.LanguagePreferences
import com.example.data.SarkariRepository
import com.example.ui.SarkariViewModel
import com.example.ui.UiState
import com.example.ui.components.HelplineBottomSheet
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.VideoConnectDialog
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.EnglishStrings
import com.example.ui.i18n.HindiStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ComplaintDetailSheet
import com.example.ui.screens.DashboardsScreen
import com.example.ui.screens.MinistersScreen
import com.example.ui.screens.PublicFeedScreen
import com.example.ui.screens.ReportComplaintScreen
import com.example.ui.screens.RewardsProfileScreen
import com.example.ui.theme.CivicNavy
import com.example.ui.theme.SarkariKaamTheme
import com.example.util.NotificationHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private const val ROUTE_PUBLIC = "public_dashboard"
private const val ROUTE_REPORT = "report_complaint"
private const val ROUTE_DASHBOARDS = "control_dashboards"
private const val ROUTE_MINISTERS = "ministers_directory"
private const val ROUTE_REWARDS = "rewards_profile"

private data class NavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.ensureChannel(this)
        setContent {
            val context = this
            val languagePrefs = remember { LanguagePreferences(context) }
            val currentLanguage by languagePrefs.languageFlow.collectAsStateWithLifecycle(initialValue = AppLanguage.EN)
            val scope = rememberCoroutineScope()
            val strings = if (currentLanguage == AppLanguage.HI) HindiStrings else EnglishStrings

            CompositionLocalProvider(LocalAppStrings provides strings) {
                SarkariKaamTheme(useHindi = currentLanguage == AppLanguage.HI) {
                    AppRoot(
                        currentLanguage = currentLanguage,
                        onSelectLanguage = { lang ->
                            scope.launch { languagePrefs.setLanguage(lang) }
                        },
                        onToggleLanguage = {
                            val next = if (currentLanguage == AppLanguage.EN) AppLanguage.HI else AppLanguage.EN
                            scope.launch { languagePrefs.setLanguage(next) }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun AppRoot(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleLanguage: () -> Unit,
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            currentLanguage = currentLanguage,
            onToggleLanguage = onToggleLanguage,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
        )
    } else {
        key(user.uid) {
            SarkariMainShell(
                currentUserId = user.uid,
                userEmail = user.email.orEmpty(),
                userDisplayName = user.displayName.orEmpty(),
                currentLanguage = currentLanguage,
                onSelectLanguage = onSelectLanguage,
                onToggleLanguage = onToggleLanguage,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SarkariMainShell(
    currentUserId: String,
    userEmail: String,
    userDisplayName: String,
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleLanguage: () -> Unit,
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: SarkariViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                SarkariViewModel(
                    repository = SarkariRepository(db),
                    currentUserId = currentUserId,
                    initialLanguageCode = currentLanguage.code,
                )
            }
        },
    )

    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val publicComplaintsState by viewModel.publicComplaints.collectAsStateWithLifecycle()
    val myComplaintsState by viewModel.myComplaints.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notifications.collectAsStateWithLifecycle()
    val messagesState by viewModel.ministerMessages.collectAsStateWithLifecycle()
    val selectedComplaintId by viewModel.selectedComplaintId.collectAsStateWithLifecycle()
    val selectedTimelineState by viewModel.selectedTimeline.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showHelplineSheet by remember { mutableStateOf(false) }
    var showQuickVideoDialog by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.pushNotificationEvent.collect { evt ->
            if (userProfile?.pushAlertsEnabled != false) {
                NotificationHelper.showStatusNotification(
                    context = context,
                    notificationId = evt.id,
                    title = evt.title,
                    body = evt.body,
                )
            }
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_PUBLIC

    val destinations = remember(strings) {
        listOf(
            NavDestination(ROUTE_PUBLIC, strings.navPublic, Icons.Filled.Public, Icons.Outlined.Public),
            NavDestination(ROUTE_REPORT, strings.navReport, Icons.Filled.AddCircle, Icons.Outlined.AddCircleOutline),
            NavDestination(ROUTE_DASHBOARDS, strings.navDashboards, Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
            NavDestination(ROUTE_MINISTERS, strings.navMinisters, Icons.Filled.AccountBalance, Icons.Outlined.AccountBalance),
            NavDestination(ROUTE_REWARDS, strings.navProfile, Icons.Filled.CardGiftcard, Icons.Outlined.CardGiftcard),
        )
    }

    val navigateTo: (String) -> Unit = { route ->
        if (route != currentRoute) {
            navController.navigate(route) {
                popUpTo(ROUTE_PUBLIC) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val allComplaints = (publicComplaintsState as? UiState.Success)?.data.orEmpty()
    val myComplaints = (myComplaintsState as? UiState.Success)?.data.orEmpty()
    val selectedComplaint = remember(selectedComplaintId, allComplaints, myComplaints) {
        if (selectedComplaintId == null) null
        else allComplaints.firstOrNull { it.id == selectedComplaintId }
            ?: myComplaints.firstOrNull { it.id == selectedComplaintId }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CivicNavy),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = strings.appName,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showHelplineSheet = true },
                            modifier = Modifier.testTag("topbar_helpline_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = strings.helpline,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        LanguageToggleChip(
                            currentLanguage = currentLanguage,
                            onToggle = onToggleLanguage,
                            modifier = Modifier.padding(end = 8.dp),
                        )
                    },
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${dest.route}"),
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
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_PUBLIC,
                    modifier = Modifier.weight(1f),
                ) {
                    composable(ROUTE_PUBLIC) {
                        PublicFeedScreen(
                            complaintsState = publicComplaintsState,
                            onComplaintClick = { viewModel.selectComplaint(it.id) },
                            onNavigateToReport = { navigateTo(ROUTE_REPORT) },
                            onOpenHelpline = { showHelplineSheet = true },
                            onOpenVideoConnect = { showQuickVideoDialog = true },
                        )
                    }
                    composable(ROUTE_REPORT) {
                        ReportComplaintScreen(
                            defaultPhone = userProfile?.phone.orEmpty(),
                            isSubmitting = isSubmitting,
                            onSubmit = { sector, state, dept, company, title, desc, loc, priority, esc, photo, video, phone, sms, onSuccess ->
                                viewModel.submitComplaint(
                                    sector = sector,
                                    state = state,
                                    department = dept,
                                    companyName = company,
                                    title = title,
                                    description = desc,
                                    location = loc,
                                    priority = priority,
                                    escalationLevel = esc,
                                    photoThumbnailBase64 = photo,
                                    videoEvidenceLabel = video,
                                    phoneForSms = phone,
                                    smsOptIn = sms,
                                    onSuccess = onSuccess,
                                )
                            },
                            onSubmittedNavigate = { navigateTo(ROUTE_PUBLIC) },
                        )
                    }
                    composable(ROUTE_DASHBOARDS) {
                        DashboardsScreen(
                            currentUserId = currentUserId,
                            isAdmin = viewModel.isAdmin,
                            publicComplaintsState = publicComplaintsState,
                            myComplaintsState = myComplaintsState,
                            messagesState = messagesState,
                            onComplaintClick = { viewModel.selectComplaint(it.id) },
                            onQuickStatus = { c, status, remark ->
                                viewModel.updateComplaintStatus(c, status, c.escalationEnum, remark)
                            },
                            onQuickEscalate = { c ->
                                viewModel.escalateComplaint(c, "")
                            },
                            onReplyMessage = { msgId, reply ->
                                viewModel.replyToMessage(msgId, reply)
                            },
                        )
                    }
                    composable(ROUTE_MINISTERS) {
                        MinistersScreen(
                            isSubmitting = isSubmitting,
                            onSendMessage = { minister, subject, body, priority, onSuccess ->
                                viewModel.sendMinisterMessage(minister, subject, body, priority, onSuccess)
                            },
                        )
                    }
                    composable(ROUTE_REWARDS) {
                        RewardsProfileScreen(
                            userEmail = userEmail,
                            userDisplayName = userDisplayName,
                            profile = userProfile,
                            myComplaintsState = myComplaintsState,
                            notificationsState = notificationsState,
                            currentLanguage = currentLanguage,
                            onSelectLanguage = onSelectLanguage,
                            onSavePreferences = { phone, state, push, sms, rewardTotal ->
                                viewModel.savePreferences(phone, state, currentLanguage.code, push, sms, rewardTotal)
                            },
                            onSignOut = {
                                performSignOut(credentialManager, scope)
                            },
                        )
                    }
                }
            }
        }
    }

    selectedComplaint?.let { complaint ->
        ComplaintDetailSheet(
            complaint = complaint,
            timelineState = selectedTimelineState,
            canManage = viewModel.isAdmin || complaint.userId == currentUserId,
            isOwner = complaint.userId == currentUserId,
            defaultPhone = userProfile?.phone.orEmpty(),
            onDismiss = { viewModel.selectComplaint(null) },
            onStatusAction = { status, remark ->
                viewModel.updateComplaintStatus(complaint, status, complaint.escalationEnum, remark)
            },
            onEscalate = { remark -> viewModel.escalateComplaint(complaint, remark) },
            onLogVideoCall = { viewModel.logVideoCallLaunch(complaint) },
            onDelete = { viewModel.deleteComplaint(complaint.id) },
        )
    }

    if (showHelplineSheet) {
        HelplineBottomSheet(onDismiss = { showHelplineSheet = false })
    }

    if (showQuickVideoDialog) {
        VideoConnectDialog(
            officerLabel = "Sarkari Kaam Live Video Helpdesk",
            videoUrl = "https://pgportal.gov.in",
            onLaunchVideo = {},
            onDismiss = { showQuickVideoDialog = false },
        )
    }
}
