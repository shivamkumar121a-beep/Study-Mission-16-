package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.LectureItem
import com.example.data.PdfNoteExporter
import com.example.data.PreferencesRepository
import com.example.data.SavedLearningItem
import com.example.data.StudyRepository
import com.example.data.SuperAppRepository
import com.example.data.UiState
import com.example.data.YouTubeFeedService
import com.example.firebase.authStateFlow
import com.example.firebase.signOutGoogle
import com.example.ui.components.openExternalUrl
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AiStudyOsScreen
import com.example.ui.screens.AiStudyUniverseScreen
import com.example.ui.screens.AnswerEvaluationScreen
import com.example.ui.screens.StudyOsModuleId
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ClassesScreen
import com.example.ui.screens.CurrentAffairsScreen
import com.example.ui.screens.DiscoverAndCommunityScreen
import com.example.ui.screens.FocusModeScreen
import com.example.ui.screens.GeographyLabScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.NeverForgetSystemScreen
import com.example.ui.screens.NewspapersGhatnaChakraScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.PdfLibraryScreen
import com.example.ui.screens.PlannerAndAnalyticsScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.StudyCalendarScreen
import com.example.ui.screens.StudyTrackerScreen
import com.example.ui.screens.TestsScreen
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StudyMissionTheme
import com.example.ui.theme.WhatsAppGreen
import com.example.viewmodel.AiAssistantViewModel
import com.example.viewmodel.StudyMissionViewModel
import com.example.viewmodel.SuperAppViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private const val INSTAGRAM_PROFILE_URL = "https://www.instagram.com/dakshshiivam/"
private const val WHATSAPP_CONTACT_URL =
    "https://wa.me/916392438263?text=Namaste%2C%20Study%20Mission%2016%2B%20App%20se%20sahayata%20chahiye."

enum class AppDestination(val titleHindi: String) {
    HOME("Study Mission 16+"),
    CLASSES("लाइव व रिकॉर्डेड कक्षाएँ"),
    TESTS("टेस्ट सीरीज़ व PYQ बैंक"),
    NOTES("व्यक्तिगत नोटपैड"),
    PROFILE("प्रोफ़ाइल व सेटिंग्स"),
    CURRENT_AFFAIRS("हिंदी करेंट अफेयर्स"),
    NEWSPAPERS_GHATNA("दैनिक अख़बार व घटना चक्र"),
    AI_STUDY_OS("AI Study OS (लर्निंग सिस्टम)"),
    AI_UNIVERSE("AI Study Universe"),
    NEVER_FORGET("AI Never Forget System"),
    CALENDAR("स्मार्ट स्टडी कैलेंडर"),
    TRACKER("16-घंटे स्टडी ट्रैकर"),
    AI_ASSISTANT("सुपर हिंदी AI शिक्षक व वॉइस"),
    PDF_LIBRARY("PDF लाइब्रेरी व रीडर"),
    GEO_LAB("भूगोल मानचित्र व आरेख लैब"),
    ANSWER_EVAL("मुख्य परीक्षा उत्तर मूल्यांकन"),
    PLANNER_ANALYTICS("स्टडी प्लानर, रिवीजन व विश्लेषण"),
    COMMUNITY_SCHOLARSHIPS("छात्रवृत्ति व अध्ययन समुदाय"),
    ADMIN_STATUS("एडमिन व फीचर स्थिति"),
    FOCUS_MODE("फोकस मोड")
}

private data class BottomNavTab(
    val destination: AppDestination,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun StudyMissionRoot(auth: FirebaseAuth = Firebase.auth) {
    val context = LocalContext.current
    val preferencesRepository = remember(context) { PreferencesRepository(context.applicationContext) }
    val localThemeMode by preferencesRepository.themeModeFlow.collectAsStateWithLifecycle(initialValue = "light")
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var isGuestMode by remember { mutableStateOf(false) }

    StudyMissionTheme(themeMode = localThemeMode) {
        val user = currentUser
        if (user == null && !isGuestMode) {
            AuthScreen(
                onAuthSuccess = { isGuestMode = false },
                onContinueAsGuest = { isGuestMode = true }
            )
        } else {
            key(user?.uid ?: "guest_session") {
                StudyMissionShell(
                    user = user,
                    preferencesRepository = preferencesRepository,
                    onExitGuestToAuth = { isGuestMode = false }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudyMissionShell(
    user: FirebaseUser?,
    preferencesRepository: PreferencesRepository,
    onExitGuestToAuth: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val isGuest = user == null
    val sessionKey = user?.uid ?: "guest_session"

    val mainViewModel: StudyMissionViewModel = viewModel(
        key = "main_$sessionKey",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val studyRepo = if (user != null) {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(databaseId)
                    StudyRepository(db)
                } else {
                    null
                }
                StudyMissionViewModel(
                    repository = studyRepo,
                    preferencesRepository = preferencesRepository,
                    youtubeFeedService = YouTubeFeedService(),
                    currentUserId = user?.uid,
                    initialDisplayName = user?.displayName ?: "अतिथि विद्यार्थी",
                    initialEmail = user?.email ?: "",
                    initialPhotoUrl = user?.photoUrl?.toString()
                )
            }
        }
    )

    val superAppViewModel: SuperAppViewModel = viewModel(
        key = "super_$sessionKey",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val superRepo = if (user != null) {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(databaseId)
                    SuperAppRepository(db)
                } else {
                    null
                }
                SuperAppViewModel(
                    repository = superRepo,
                    preferencesRepository = preferencesRepository,
                    currentUserId = user?.uid,
                    currentUserName = user?.displayName ?: "विद्यार्थी",
                    currentUserEmail = user?.email ?: ""
                )
            }
        }
    )

    val aiViewModel: AiAssistantViewModel = viewModel(key = "ai_$sessionKey")

    val profileState by mainViewModel.profileState.collectAsStateWithLifecycle()
    val notesState by mainViewModel.notesState.collectAsStateWithLifecycle()
    val sessionsState by mainViewModel.sessionsState.collectAsStateWithLifecycle()
    val testAttemptsState by mainViewModel.testAttemptsState.collectAsStateWithLifecycle()
    val calendarTasksState by mainViewModel.calendarTasksState.collectAsStateWithLifecycle()
    val savedItemsState by mainViewModel.savedItemsState.collectAsStateWithLifecycle()
    val liveLectures by mainViewModel.liveLectures.collectAsStateWithLifecycle()
    val liveCurrentAffairs by mainViewModel.liveCurrentAffairs.collectAsStateWithLifecycle()
    val liveNewspaperItems by mainViewModel.liveNewspaperItems.collectAsStateWithLifecycle()
    val lastSyncLabel by mainViewModel.lastSyncLabel.collectAsStateWithLifecycle()
    val isFetchingFeeds by mainViewModel.isFetchingFeeds.collectAsStateWithLifecycle()
    val timerState by mainViewModel.timerState.collectAsStateWithLifecycle()
    val aiGeneratedTests by mainViewModel.aiGeneratedTests.collectAsStateWithLifecycle()
    val themeMode by mainViewModel.themeMode.collectAsStateWithLifecycle()
    val statusMessage by mainViewModel.statusMessage.collectAsStateWithLifecycle()

    val aiUiState by aiViewModel.uiState.collectAsStateWithLifecycle()
    val revisionCards by superAppViewModel.revisionCards.collectAsStateWithLifecycle()
    val questionBookmarks by superAppViewModel.questionBookmarks.collectAsStateWithLifecycle()
    val pdfLibraryDocs by superAppViewModel.pdfLibraryDocs.collectAsStateWithLifecycle()
    val communityPosts by superAppViewModel.communityPosts.collectAsStateWithLifecycle()
    val contentReports by superAppViewModel.contentReports.collectAsStateWithLifecycle()
    val curatedResources by superAppViewModel.curatedResources.collectAsStateWithLifecycle()
    val subscriptionConfig by superAppViewModel.subscriptionConfig.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val notes = (notesState as? UiState.Success)?.data.orEmpty()
    val sessions = (sessionsState as? UiState.Success)?.data.orEmpty()
    val attempts = (testAttemptsState as? UiState.Success)?.data.orEmpty()
    val tasks = (calendarTasksState as? UiState.Success)?.data.orEmpty()
    val savedItems = (savedItemsState as? UiState.Success)?.data.orEmpty()
    val todayDateKey = remember { mainViewModel.todayDateKey() }

    var currentDestination by remember { mutableStateOf(AppDestination.HOME) }
    var classesInitialFilter by remember { mutableStateOf("सभी") }
    var selectedLecture by remember { mutableStateOf<LectureItem?>(null) }
    var communityInitialTab by remember { mutableIntStateOf(0) }
    var studyOsInitialModule by remember { mutableStateOf<StudyOsModuleId?>(null) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Automatic daily refresh whenever the student resumes the app
    DisposableEffect(lifecycleOwner, mainViewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                mainViewModel.checkAndAutoSyncDaily()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            mainViewModel.clearStatusMessage()
        }
    }

    // Back handling for drawer & non-home destinations
    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }
    BackHandler(enabled = !drawerState.isOpen && currentDestination != AppDestination.HOME) {
        currentDestination = AppDestination.HOME
    }

    // Full-screen distraction-free Focus Mode bypasses navigation chrome completely
    if (currentDestination == AppDestination.FOCUS_MODE) {
        FocusModeScreen(
            timerState = timerState,
            savedNotes = notes,
            onExitFocusMode = { currentDestination = AppDestination.HOME },
            onSelectSubject = mainViewModel::selectTimerSubject,
            onStartFocus = { mainViewModel.startFocusTimer(focusMode = true) },
            onStartBreak = mainViewModel::startBreakTimer,
            onPause = mainViewModel::pauseTimer,
            onStopAndSave = { mainViewModel.stopAndSaveStudySession("फोकस मोड सत्र") },
            onDismissBreakReminder = mainViewModel::dismissBreakReminder,
            onSetBreakInterval = mainViewModel::setBreakInterval,
            onStatusMessage = mainViewModel::showStatus
        )
        return
    }

    val bottomTabs = remember {
        listOf(
            BottomNavTab(AppDestination.HOME, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            BottomNavTab(AppDestination.CLASSES, R.string.nav_classes, Icons.Filled.PlayCircle, Icons.Outlined.PlayCircle, "nav_classes"),
            BottomNavTab(AppDestination.TESTS, R.string.nav_tests, Icons.Filled.Quiz, Icons.Outlined.Quiz, "nav_tests"),
            BottomNavTab(AppDestination.NOTES, R.string.nav_notes, Icons.Filled.EditNote, Icons.Outlined.EditNote, "nav_notes"),
            BottomNavTab(AppDestination.PROFILE, R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
        )
    }

    fun navigateFromDrawer(dest: AppDestination, classFilter: String? = null, discoverTab: Int? = null) {
        if (classFilter != null) classesInitialFilter = classFilter
        if (discoverTab != null) communityInitialTab = discoverTab
        selectedLecture = null
        currentDestination = dest
        scope.launch { drawerState.close() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier
                    .width(308.dp)
                    .testTag("side_navigation_drawer")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Drawer Brand Header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(NavyDeep)
                            .padding(horizontal = 18.dp, vertical = 22.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                modifier = Modifier.size(46.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_study_mission_emblem),
                                    contentDescription = stringResource(R.string.cd_app_logo),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "STUDY MISSION 16+",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isGuest) "अतिथि मोड (निःशुल्क)" else (profile?.displayName ?: user?.displayName ?: "विद्यार्थी"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GoldBright
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Flagship AI Study OS, Student SOS, AI Study Universe, Never Forget & Daily Newspapers
                    NavigationDrawerItem(
                        label = { Text(stringResource(R.string.drawer_ai_study_os), fontWeight = FontWeight.Bold) },
                        selected = currentDestination == AppDestination.AI_STUDY_OS && studyOsInitialModule != StudyOsModuleId.STUDENT_SOS,
                        onClick = {
                            studyOsInitialModule = null
                            navigateFromDrawer(AppDestination.AI_STUDY_OS)
                        },
                        icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                        modifier = Modifier.padding(horizontal = 10.dp).testTag("drawer_ai_study_os_item")
                    )
                    NavigationDrawerItem(
                        label = { Text(stringResource(R.string.drawer_student_sos), fontWeight = FontWeight.Bold) },
                        selected = currentDestination == AppDestination.AI_STUDY_OS && studyOsInitialModule == StudyOsModuleId.STUDENT_SOS,
                        onClick = {
                            studyOsInitialModule = StudyOsModuleId.STUDENT_SOS
                            navigateFromDrawer(AppDestination.AI_STUDY_OS)
                        },
                        icon = { Icon(Icons.Default.SupportAgent, contentDescription = null, tint = Color(0xFFD32F2F)) },
                        modifier = Modifier.padding(horizontal = 10.dp).testTag("drawer_student_sos_item")
                    )
                    NavigationDrawerItem(
                        label = { Text(stringResource(R.string.drawer_ai_universe), fontWeight = FontWeight.Bold) },
                        selected = currentDestination == AppDestination.AI_UNIVERSE,
                        onClick = { navigateFromDrawer(AppDestination.AI_UNIVERSE) },
                        icon = { Icon(Icons.Default.RocketLaunch, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                        modifier = Modifier.padding(horizontal = 10.dp).testTag("drawer_ai_universe_item")
                    )
                    NavigationDrawerItem(
                        label = { Text(stringResource(R.string.drawer_never_forget), fontWeight = FontWeight.SemiBold) },
                        selected = currentDestination == AppDestination.NEVER_FORGET,
                        onClick = { navigateFromDrawer(AppDestination.NEVER_FORGET) },
                        icon = { Icon(Icons.Default.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.secondary) },
                        modifier = Modifier.padding(horizontal = 10.dp).testTag("drawer_never_forget_item")
                    )
                    NavigationDrawerItem(
                        label = { Text(stringResource(R.string.drawer_newspapers_ghatna)) },
                        selected = currentDestination == AppDestination.NEWSPAPERS_GHATNA,
                        onClick = { navigateFromDrawer(AppDestination.NEWSPAPERS_GHATNA) },
                        icon = { Icon(Icons.Default.Newspaper, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 10.dp).testTag("drawer_newspapers_item")
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp, horizontal = 14.dp))

                    // Exam Categories
                    NavigationDrawerItem(
                        label = { Text(stringResource(R.string.drawer_current_affairs)) },
                        selected = currentDestination == AppDestination.CURRENT_AFFAIRS,
                        onClick = { navigateFromDrawer(AppDestination.CURRENT_AFFAIRS) },
                        icon = { Icon(Icons.Default.Newspaper, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text(stringResource(R.string.drawer_geography)) },
                        selected = currentDestination == AppDestination.CLASSES && classesInitialFilter == "भूगोल (Geography)",
                        onClick = { navigateFromDrawer(AppDestination.CLASSES, "भूगोल (Geography)") },
                        icon = { Icon(Icons.Default.Public, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text(stringResource(R.string.drawer_upsc)) },
                        selected = currentDestination == AppDestination.CLASSES && classesInitialFilter == "UPSC",
                        onClick = { navigateFromDrawer(AppDestination.CLASSES, "UPSC") },
                        icon = { Icon(Icons.Default.AccountBalance, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text(stringResource(R.string.drawer_net_jrf)) },
                        selected = currentDestination == AppDestination.CLASSES && classesInitialFilter == "UGC NET/JRF",
                        onClick = { navigateFromDrawer(AppDestination.CLASSES, "UGC NET/JRF") },
                        icon = { Icon(Icons.Default.School, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text(stringResource(R.string.drawer_pcs)) },
                        selected = currentDestination == AppDestination.CLASSES && classesInitialFilter == "UPPCS / PCS",
                        onClick = { navigateFromDrawer(AppDestination.CLASSES, "UPPCS / PCS") },
                        icon = { Icon(Icons.Default.AccountBalance, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text(stringResource(R.string.drawer_rrb)) },
                        selected = currentDestination == AppDestination.CLASSES && classesInitialFilter == "RRB",
                        onClick = { navigateFromDrawer(AppDestination.CLASSES, "RRB") },
                        icon = { Icon(Icons.Default.Train, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp, horizontal = 14.dp))

                    // Digital University Super Modules
                    NavigationDrawerItem(
                        label = { Text(stringResource(R.string.drawer_pdf_library)) },
                        selected = currentDestination == AppDestination.PDF_LIBRARY,
                        onClick = { navigateFromDrawer(AppDestination.PDF_LIBRARY) },
                        icon = { Icon(Icons.Default.PictureAsPdf, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text(stringResource(R.string.drawer_geo_lab)) },
                        selected = currentDestination == AppDestination.GEO_LAB,
                        onClick = { navigateFromDrawer(AppDestination.GEO_LAB) },
                        icon = { Icon(Icons.Default.Map, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text(stringResource(R.string.drawer_answer_eval)) },
                        selected = currentDestination == AppDestination.ANSWER_EVAL,
                        onClick = { navigateFromDrawer(AppDestination.ANSWER_EVAL) },
                        icon = { Icon(Icons.Default.RateReview, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text(stringResource(R.string.drawer_planner_analytics)) },
                        selected = currentDestination == AppDestination.PLANNER_ANALYTICS,
                        onClick = { navigateFromDrawer(AppDestination.PLANNER_ANALYTICS) },
                        icon = { Icon(Icons.Default.Analytics, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text(stringResource(R.string.drawer_ai_assistant)) },
                        selected = currentDestination == AppDestination.AI_ASSISTANT,
                        onClick = { navigateFromDrawer(AppDestination.AI_ASSISTANT) },
                        icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp, horizontal = 14.dp))

                    // Productivity, Community & Admin
                    NavigationDrawerItem(
                        label = { Text(stringResource(R.string.drawer_calendar)) },
                        selected = currentDestination == AppDestination.CALENDAR,
                        onClick = { navigateFromDrawer(AppDestination.CALENDAR) },
                        icon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text(stringResource(R.string.drawer_tracker)) },
                        selected = currentDestination == AppDestination.TRACKER,
                        onClick = { navigateFromDrawer(AppDestination.TRACKER) },
                        icon = { Icon(Icons.Default.Timer, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text(stringResource(R.string.drawer_focus_mode)) },
                        selected = false,
                        onClick = { navigateFromDrawer(AppDestination.FOCUS_MODE) },
                        icon = { Icon(Icons.Default.DoNotDisturbOn, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text(stringResource(R.string.drawer_scholarships_community)) },
                        selected = currentDestination == AppDestination.COMMUNITY_SCHOLARSHIPS,
                        onClick = { navigateFromDrawer(AppDestination.COMMUNITY_SCHOLARSHIPS, discoverTab = 0) },
                        icon = { Icon(Icons.Default.Groups, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text(stringResource(R.string.drawer_admin_status)) },
                        selected = currentDestination == AppDestination.ADMIN_STATUS,
                        onClick = { navigateFromDrawer(AppDestination.ADMIN_STATUS, discoverTab = 2) },
                        icon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp, horizontal = 14.dp))

                    // Official Instagram Profile Link (@dakshshiivam)
                    NavigationDrawerItem(
                        label = {
                            Column {
                                Text(
                                    text = stringResource(R.string.drawer_my_instagram),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(R.string.drawer_instagram_handle),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            openExternalUrl(context, INSTAGRAM_PROFILE_URL)
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "My Instagram @dakshshiivam",
                                tint = Color(0xFFE1306C)
                            )
                        },
                        modifier = Modifier
                            .padding(horizontal = 10.dp)
                            .testTag("drawer_my_instagram_button")
                    )

                    // Official WhatsApp Support (+91 6392438263)
                    NavigationDrawerItem(
                        label = {
                            Column {
                                Text(
                                    text = stringResource(R.string.drawer_whatsapp_contact),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(R.string.drawer_whatsapp_number),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WhatsAppGreen
                                )
                            }
                        },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            openExternalUrl(context, WHATSAPP_CONTACT_URL)
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Chat,
                                contentDescription = "WhatsApp +91 6392438263",
                                tint = WhatsAppGreen
                            )
                        },
                        modifier = Modifier
                            .padding(horizontal = 10.dp)
                            .testTag("drawer_whatsapp_button")
                    )

                    NavigationDrawerItem(
                        label = { Text(stringResource(R.string.drawer_settings)) },
                        selected = currentDestination == AppDestination.PROFILE,
                        onClick = { navigateFromDrawer(AppDestination.PROFILE) },
                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 720.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = currentDestination.titleHindi,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier.testTag("open_drawer_button")
                            ) {
                                Icon(
                                    Icons.Default.Menu,
                                    contentDescription = stringResource(R.string.cd_open_menu)
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { currentDestination = AppDestination.FOCUS_MODE },
                                modifier = Modifier.testTag("topbar_focus_mode_button")
                            ) {
                                Icon(
                                    Icons.Default.DoNotDisturbOn,
                                    contentDescription = stringResource(R.string.cd_focus_mode)
                                )
                            }
                            IconButton(
                                onClick = { currentDestination = AppDestination.AI_ASSISTANT },
                                modifier = Modifier.testTag("topbar_ai_button")
                            ) {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    contentDescription = stringResource(R.string.drawer_ai_assistant)
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = NavyDeep,
                            titleContentColor = Color.White,
                            navigationIconContentColor = Color.White,
                            actionIconContentColor = GoldBright
                        )
                    )
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar {
                            bottomTabs.forEach { tab ->
                                val selected = currentDestination == tab.destination
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        selectedLecture = null
                                        currentDestination = tab.destination
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(tab.labelRes)) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        NavigationRail {
                            bottomTabs.forEach { tab ->
                                val selected = currentDestination == tab.destination
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        selectedLecture = null
                                        currentDestination = tab.destination
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(tab.labelRes)) }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (currentDestination) {
                            AppDestination.HOME -> HomeDashboardScreen(
                                profile = profile,
                                isGuest = isGuest,
                                sessions = sessions,
                                tasks = tasks,
                                savedItems = savedItems,
                                liveLectures = liveLectures,
                                liveCurrentAffairs = liveCurrentAffairs,
                                lastSyncLabel = lastSyncLabel,
                                attempts = attempts,
                                revisionCards = revisionCards,
                                subscriptionConfig = subscriptionConfig,
                                timerState = timerState,
                                todayDateKey = todayDateKey,
                                onOpenAiAssistant = { currentDestination = AppDestination.AI_ASSISTANT },
                                onOpenAiStudyOs = {
                                    studyOsInitialModule = null
                                    currentDestination = AppDestination.AI_STUDY_OS
                                },
                                onOpenStudentSos = {
                                    studyOsInitialModule = StudyOsModuleId.STUDENT_SOS
                                    currentDestination = AppDestination.AI_STUDY_OS
                                },
                                onOpenAiUniverse = { currentDestination = AppDestination.AI_UNIVERSE },
                                onOpenNeverForget = { currentDestination = AppDestination.NEVER_FORGET },
                                onOpenNewspapersGhatna = { currentDestination = AppDestination.NEWSPAPERS_GHATNA },
                                onOpenFocusMode = { currentDestination = AppDestination.FOCUS_MODE },
                                onOpenStudyTracker = { currentDestination = AppDestination.TRACKER },
                                onOpenDailyTest = { currentDestination = AppDestination.TESTS },
                                onOpenClasses = { currentDestination = AppDestination.CLASSES },
                                onOpenExamClasses = { filter ->
                                    classesInitialFilter = filter
                                    selectedLecture = null
                                    currentDestination = AppDestination.CLASSES
                                },
                                onOpenCurrentAffairs = { currentDestination = AppDestination.CURRENT_AFFAIRS },
                                onOpenCalendar = { currentDestination = AppDestination.CALENDAR },
                                onOpenPdfLibrary = { currentDestination = AppDestination.PDF_LIBRARY },
                                onOpenGeoLab = { currentDestination = AppDestination.GEO_LAB },
                                onOpenAnswerEval = { currentDestination = AppDestination.ANSWER_EVAL },
                                onOpenPlannerAnalytics = { currentDestination = AppDestination.PLANNER_ANALYTICS },
                                onOpenCommunityScholarships = {
                                    communityInitialTab = 0
                                    currentDestination = AppDestination.COMMUNITY_SCHOLARSHIPS
                                },
                                onRequestGoogleSignIn = onExitGuestToAuth,
                                onSelectLecture = { lec ->
                                    selectedLecture = lec
                                    currentDestination = AppDestination.CLASSES
                                },
                                onToggleCalendarTask = mainViewModel::toggleCalendarTask
                            )

                            AppDestination.CLASSES -> ClassesScreen(
                                initialCategoryFilter = classesInitialFilter,
                                liveLectures = liveLectures,
                                isFetchingFeeds = isFetchingFeeds,
                                lastSyncLabel = lastSyncLabel,
                                savedItems = savedItems,
                                selectedLecture = selectedLecture,
                                onSelectLecture = { selectedLecture = it },
                                onRefreshFeeds = mainViewModel::refreshOfficialYouTubeFeeds,
                                onSaveLearningItem = { item ->
                                    mainViewModel.saveOrUpdateLearningItem(item)
                                    mainViewModel.showStatus("प्रगति व बुकमार्क सेव किया गया।")
                                },
                                onSaveVideoNoteToNotepad = { note ->
                                    mainViewModel.saveNote(note) {
                                        mainViewModel.showStatus("वीडियो नोट्स नोटपैड में सेव हुए!")
                                    }
                                },
                                onAskAiAboutLecture = { prompt ->
                                    currentDestination = AppDestination.AI_ASSISTANT
                                    aiViewModel.askHindiAssistant(prompt)
                                },
                                onReportBrokenLink = { ref, reason ->
                                    superAppViewModel.submitReport("BROKEN_LINK", ref, reason, mainViewModel::showStatus)
                                }
                            )

                            AppDestination.TESTS -> TestsScreen(
                                aiGeneratedTests = aiGeneratedTests,
                                testAttempts = attempts,
                                questionBookmarks = questionBookmarks,
                                isGeneratingAiTest = aiUiState.isGeneratingQuiz,
                                todayDateKey = todayDateKey,
                                onGenerateAiTest = { subject, level, onReady ->
                                    aiViewModel.generateCustomQuiz(
                                        subject = subject,
                                        examLevel = level,
                                        onTestReady = { generated ->
                                            mainViewModel.addAiGeneratedTest(generated)
                                            onReady(generated)
                                        },
                                        onError = mainViewModel::showStatus
                                    )
                                },
                                onSaveAttempt = mainViewModel::saveTestAttempt,
                                onSaveQuestionBookmark = { q, examTag, wrong, bookmarked ->
                                    superAppViewModel.saveQuestionToNotebook(q, examTag, wrong, bookmarked) { msg ->
                                        if (bookmarked && !wrong) mainViewModel.showStatus(msg)
                                    }
                                },
                                onAskAiForWeakTopics = { prompt ->
                                    currentDestination = AppDestination.AI_ASSISTANT
                                    aiViewModel.askHindiAssistant(prompt)
                                },
                                onStatusMessage = mainViewModel::showStatus
                            )

                            AppDestination.NOTES -> NotesScreen(
                                notes = notes,
                                todayDateKey = todayDateKey,
                                onSaveNote = mainViewModel::saveNote,
                                onDeleteNote = mainViewModel::deleteNote,
                                onStatusMessage = mainViewModel::showStatus,
                                onSendNoteToAi = { note ->
                                    aiViewModel.attachStudyContext(
                                        label = "नोट: ${note.title.take(35)}",
                                        textContext = "शीर्षक: ${note.title}\nविषय: ${note.topic}\n${note.content}"
                                    )
                                    currentDestination = AppDestination.AI_ASSISTANT
                                }
                            )

                            AppDestination.CURRENT_AFFAIRS -> CurrentAffairsScreen(
                                liveCurrentAffairs = liveCurrentAffairs,
                                lastSyncLabel = lastSyncLabel,
                                isFetchingFeeds = isFetchingFeeds,
                                savedItems = savedItems,
                                onRefreshDailyContent = {
                                    mainViewModel.refreshDailyLiveContent(manualTrigger = true)
                                },
                                onOpenNewspapers = { currentDestination = AppDestination.NEWSPAPERS_GHATNA },
                                onToggleSaveAffair = { affair, isFav ->
                                    mainViewModel.saveOrUpdateLearningItem(
                                        SavedLearningItem(
                                            refId = affair.id,
                                            itemType = "CURRENT_AFFAIRS",
                                            title = affair.title,
                                            subtitle = affair.sourceName,
                                            category = affair.category,
                                            externalUrl = affair.sourceUrl,
                                            favorite = isFav,
                                            progressPercent = 100L,
                                            videoNote = affair.summary
                                        )
                                    )
                                    mainViewModel.showStatus(if (isFav) "समाचार सेव किया गया।" else "बुकमार्क हटाया गया।")
                                },
                                onCreateRevisionNote = { note ->
                                    mainViewModel.saveNote(note) {
                                        mainViewModel.showStatus("करेंट अफेयर्स रिवीजन नोट सेव हुआ!")
                                    }
                                },
                                onAskAiEditorial = { prompt ->
                                    currentDestination = AppDestination.AI_ASSISTANT
                                    aiViewModel.askHindiAssistant(prompt)
                                }
                            )

                            AppDestination.NEWSPAPERS_GHATNA -> NewspapersGhatnaChakraScreen(
                                liveNewspaperItems = liveNewspaperItems,
                                lastSyncLabel = lastSyncLabel,
                                isFetchingFeeds = isFetchingFeeds,
                                savedItems = savedItems,
                                onRefreshDailyFeeds = {
                                    mainViewModel.refreshDailyLiveContent(manualTrigger = true)
                                },
                                onToggleSaveArticle = { article, isFav ->
                                    val type = if (article.paperName == "घटना चक्र हिंदी") "GHATNA_CHAKRA" else "NEWSPAPER"
                                    mainViewModel.saveOrUpdateLearningItem(
                                        SavedLearningItem(
                                            refId = article.id,
                                            itemType = type,
                                            title = article.title,
                                            subtitle = "${article.paperName} • ${article.dateTimeLabel}",
                                            category = article.category,
                                            externalUrl = article.sourceUrl,
                                            favorite = isFav,
                                            progressPercent = 100L,
                                            videoNote = article.summary
                                        )
                                    )
                                    mainViewModel.showStatus(if (isFav) "${article.paperName} लेख सेव हो गया!" else "सेव सूची से हटाया गया।")
                                },
                                onSaveArticleToNotes = { note ->
                                    mainViewModel.saveNote(note) {
                                        mainViewModel.showStatus("समाचार / घटना चक्र नोटपैड में सेव हुआ!")
                                    }
                                },
                                onGenerateAiHindiNotes = { prompt ->
                                    currentDestination = AppDestination.AI_ASSISTANT
                                    aiViewModel.askHindiAssistant(prompt)
                                }
                            )

                            AppDestination.NEVER_FORGET -> NeverForgetSystemScreen(
                                revisionCards = revisionCards,
                                testAttempts = attempts,
                                aiFlashcards = aiUiState.flashcards,
                                isGeneratingFlashcards = aiUiState.isGeneratingFlashcards,
                                todayDateKey = todayDateKey,
                                onGenerateFlashcards = aiViewModel::generateFlashcards,
                                onAddRevisionCard = { title, content, subject ->
                                    superAppViewModel.addRevisionCard(title, content, subject, "NEVER_FORGET", mainViewModel::showStatus)
                                },
                                onReviewCard = { card, quality ->
                                    superAppViewModel.markRevisionReviewed(card, quality, mainViewModel::showStatus)
                                },
                                onDeleteRevisionCard = superAppViewModel::deleteRevisionCard,
                                onAddReminderToCalendar = mainViewModel::addCalendarTask,
                                onPracticeWeakTopicWithAi = { prompt ->
                                    currentDestination = AppDestination.AI_ASSISTANT
                                    aiViewModel.askHindiAssistant(prompt)
                                },
                                onStatusMessage = mainViewModel::showStatus
                            )

                            AppDestination.AI_STUDY_OS -> AiStudyOsScreen(
                                initialModule = studyOsInitialModule,
                                profile = profile,
                                aiUiState = aiUiState,
                                sessions = sessions,
                                tasks = tasks,
                                attempts = attempts,
                                revisionCards = revisionCards,
                                notes = notes,
                                savedItems = savedItems,
                                todayDateKey = todayDateKey,
                                onRunAiOsTool = aiViewModel::runUniverseAiTool,
                                onClearAiOutput = aiViewModel::clearUniverseToolOutput,
                                onAddTaskToCalendar = mainViewModel::addCalendarTask,
                                onAddRevisionCard = { title, content, subject ->
                                    superAppViewModel.addRevisionCard(title, content, subject, "MANUAL", mainViewModel::showStatus)
                                },
                                onSaveNote = { note -> mainViewModel.saveNote(note) },
                                onStatusMessage = mainViewModel::showStatus
                            )

                            AppDestination.AI_UNIVERSE -> AiStudyUniverseScreen(
                                profile = profile,
                                aiUiState = aiUiState,
                                sessions = sessions,
                                attempts = attempts,
                                notes = notes,
                                savedItems = savedItems,
                                revisionCards = revisionCards,
                                pdfDocs = pdfLibraryDocs,
                                tasks = tasks,
                                todayDateKey = todayDateKey,
                                onRunUniverseTool = aiViewModel::runUniverseAiTool,
                                onClearUniverseOutput = aiViewModel::clearUniverseToolOutput,
                                onGenerateMindMap = aiViewModel::generateVisualMindMap,
                                onStartDebate = aiViewModel::startOrResetDebate,
                                onSubmitDebateTurn = aiViewModel::submitDebateArgument,
                                onSaveNote = { note -> mainViewModel.saveNote(note) },
                                onExportOfflineBackup = {
                                    val offlineDump = buildString {
                                        append("STUDY MISSION 16+ — OFFLINE LIBRARY BACKUP ($todayDateKey)\n\n")
                                        notes.forEach { append("[नोट] ${it.title}\n${it.content}\n\n") }
                                        savedItems.forEach { append("[सेव सामग्री] ${it.title} (${it.subtitle})\n${it.videoNote}\n\n") }
                                    }
                                    PdfNoteExporter.exportTextBackupFile(context, "offline_library_$todayDateKey.txt", offlineDump)
                                        .onSuccess { mainViewModel.showStatus("ऑफ़लाइन लाइब्रेरी बैकअप तैयार है!") }
                                        .onFailure { mainViewModel.showStatus("निर्यात त्रुटि: ${it.localizedMessage}") }
                                },
                                onOpenNeverForget = { currentDestination = AppDestination.NEVER_FORGET },
                                onOpenAiStudyOs = {
                                    studyOsInitialModule = null
                                    currentDestination = AppDestination.AI_STUDY_OS
                                },
                                onOpenPersonalTeacher = { currentDestination = AppDestination.AI_ASSISTANT },
                                onOpenPdfLibrary = { currentDestination = AppDestination.PDF_LIBRARY },
                                onOpenAnswerWriting = { currentDestination = AppDestination.ANSWER_EVAL },
                                onOpenExamSimulator = { currentDestination = AppDestination.TESTS },
                                onOpenMapPractice = { currentDestination = AppDestination.GEO_LAB },
                                onOpenStudyLock = { currentDestination = AppDestination.FOCUS_MODE },
                                onOpenNewspapers = { currentDestination = AppDestination.NEWSPAPERS_GHATNA },
                                onOpenLanguageSettings = { currentDestination = AppDestination.PROFILE },
                                onStatusMessage = mainViewModel::showStatus
                            )

                            AppDestination.TRACKER -> StudyTrackerScreen(
                                timerState = timerState,
                                sessions = sessions,
                                dailyTargetHours = profile?.dailyTargetHours ?: 16L,
                                streakDays = profile?.streakDays ?: 0L,
                                todayDateKey = todayDateKey,
                                onSelectSubject = mainViewModel::selectTimerSubject,
                                onStartFocus = { mainViewModel.startFocusTimer(focusMode = false) },
                                onStartBreak = mainViewModel::startBreakTimer,
                                onPause = mainViewModel::pauseTimer,
                                onStopAndSave = mainViewModel::stopAndSaveStudySession,
                                onManualLog = mainViewModel::logManualStudySession
                            )

                            AppDestination.CALENDAR -> StudyCalendarScreen(
                                tasks = tasks,
                                sessions = sessions,
                                todayDateKey = todayDateKey,
                                onAddTask = mainViewModel::addCalendarTask,
                                onToggleTask = mainViewModel::toggleCalendarTask,
                                onDeleteTask = mainViewModel::deleteCalendarTask
                            )

                            AppDestination.AI_ASSISTANT -> AiAssistantScreen(
                                uiState = aiUiState,
                                savedNotes = notes,
                                testAttempts = attempts,
                                onAskPrompt = { prompt -> aiViewModel.askHindiAssistant(prompt) },
                                onSelectTeachingMode = aiViewModel::selectTeachingMode,
                                onToggle11PointStructure = aiViewModel::toggle11PointStructure,
                                onToggleSlowSpeech = aiViewModel::toggleSlowSpeechMode,
                                onAttachContext = aiViewModel::attachStudyContext,
                                onClearAttachment = aiViewModel::clearAttachment,
                                onGenerateFlashcards = aiViewModel::generateFlashcards,
                                onSaveAiAnswerToNotes = { note -> mainViewModel.saveNote(note) },
                                onAddToRevision = { title, content, subject ->
                                    superAppViewModel.addRevisionCard(title, content, subject, "AI", mainViewModel::showStatus)
                                },
                                onStatusMessage = mainViewModel::showStatus
                            )

                            AppDestination.PDF_LIBRARY -> PdfLibraryScreen(
                                savedPdfDocs = pdfLibraryDocs,
                                onSavePdfDoc = superAppViewModel::savePdfDoc,
                                onDeletePdfDoc = superAppViewModel::deletePdfDoc,
                                onAskAiFromPdfPage = { label, prompt, bitmap ->
                                    aiViewModel.attachStudyContext(label = label, textContext = null, bitmap = bitmap)
                                    currentDestination = AppDestination.AI_ASSISTANT
                                    aiViewModel.askHindiAssistant(prompt)
                                },
                                onSaveAnnotationsToNotes = { note ->
                                    mainViewModel.saveNote(note) {
                                        mainViewModel.showStatus("PDF एनोटेशन नोटपैड में सेव किए गए!")
                                    }
                                },
                                onAddPageToRevision = { title, content, subject ->
                                    superAppViewModel.addRevisionCard(title, content, subject, "PDF", mainViewModel::showStatus)
                                },
                                onStatusMessage = mainViewModel::showStatus
                            )

                            AppDestination.GEO_LAB -> GeographyLabScreen(
                                onAskAi = { prompt ->
                                    currentDestination = AppDestination.AI_ASSISTANT
                                    aiViewModel.askHindiAssistant(prompt)
                                },
                                onAddToRevision = { title, content, subject ->
                                    superAppViewModel.addRevisionCard(title, content, subject, "GEO_LAB", mainViewModel::showStatus)
                                }
                            )

                            AppDestination.ANSWER_EVAL -> AnswerEvaluationScreen(
                                isEvaluating = aiUiState.isEvaluatingAnswer,
                                evaluationResult = aiUiState.answerEvalResult,
                                evaluatedHistory = aiUiState.evaluatedAnswersHistory,
                                isGeneratingQuestion = aiUiState.isGeneratingMainsQuestion,
                                generatedQuestions = aiUiState.generatedMainsQuestions,
                                errorMessage = aiUiState.answerEvalError,
                                onEvaluate = aiViewModel::evaluateAnswerWriting,
                                onGenerateAiQuestion = { exam, topic, limit, onReady ->
                                    aiViewModel.generateAiMainsQuestion(exam, topic, limit, onReady, mainViewModel::showStatus)
                                },
                                onSaveFeedbackToNotes = { note ->
                                    mainViewModel.saveNote(note) {
                                        mainViewModel.showStatus("उत्तर मूल्यांकन फीडबैक नोटपैड में सेव हुआ!")
                                    }
                                },
                                onStatusMessage = mainViewModel::showStatus
                            )

                            AppDestination.PLANNER_ANALYTICS -> PlannerAndAnalyticsScreen(
                                sessions = sessions,
                                attempts = attempts,
                                tasks = tasks,
                                revisionCards = revisionCards,
                                streakDays = profile?.streakDays ?: 0L,
                                todayDateKey = todayDateKey,
                                isGeneratingPlan = aiUiState.isGeneratingPlan,
                                generatedPlan = aiUiState.generatedStudyPlan,
                                planError = aiUiState.studyPlanError,
                                onGeneratePlan = aiViewModel::generateStudyPlan,
                                onRescheduleMissedTasks = mainViewModel::rescheduleMissedTasksToToday,
                                onAddPlanTaskToCalendar = mainViewModel::addCalendarTask,
                                onAddRevisionCard = { title, content, subject ->
                                    superAppViewModel.addRevisionCard(title, content, subject, "MANUAL", mainViewModel::showStatus)
                                },
                                onReviewCard = { card, quality ->
                                    superAppViewModel.markRevisionReviewed(card, quality, mainViewModel::showStatus)
                                },
                                onDeleteRevisionCard = superAppViewModel::deleteRevisionCard,
                                onAskAiCoach = { prompt ->
                                    currentDestination = AppDestination.AI_ASSISTANT
                                    aiViewModel.askHindiAssistant(prompt)
                                }
                            )

                            AppDestination.COMMUNITY_SCHOLARSHIPS,
                            AppDestination.ADMIN_STATUS -> DiscoverAndCommunityScreen(
                                initialTab = if (currentDestination == AppDestination.ADMIN_STATUS) 2 else communityInitialTab,
                                isGuest = isGuest,
                                isAdmin = superAppViewModel.isAdmin,
                                currentUserId = user?.uid,
                                communityPosts = communityPosts,
                                contentReports = contentReports,
                                curatedResources = curatedResources,
                                subscriptionConfig = subscriptionConfig,
                                onRequestGoogleSignIn = onExitGuestToAuth,
                                onCreatePost = { group, title, body ->
                                    superAppViewModel.createCommunityPost(group, title, body, mainViewModel::showStatus)
                                },
                                onLikePost = superAppViewModel::likeCommunityPost,
                                onDeletePost = { id ->
                                    superAppViewModel.deleteCommunityPost(id, mainViewModel::showStatus)
                                },
                                onReportPost = { postId, reason ->
                                    superAppViewModel.submitReport("COMMUNITY_POST", postId, reason, mainViewModel::showStatus)
                                },
                                onAddAdminResource = { res ->
                                    superAppViewModel.addCuratedResource(res, mainViewModel::showStatus)
                                },
                                onResolveReport = { id, status ->
                                    superAppViewModel.resolveReport(id, status, mainViewModel::showStatus)
                                },
                                onSaveSubscriptionConfig = { cfg ->
                                    superAppViewModel.saveAdminSubscriptionConfig(cfg, mainViewModel::showStatus)
                                }
                            )

                            AppDestination.PROFILE -> ProfileSettingsScreen(
                                profile = profile,
                                isGuest = isGuest,
                                currentThemeMode = themeMode,
                                notesCount = notes.size,
                                sessionsCount = sessions.size,
                                testsCount = attempts.size,
                                onUpdateProfile = mainViewModel::updateProfileSettings,
                                onUpdateThemeMode = mainViewModel::updateThemeMode,
                                onRequestGoogleSignIn = onExitGuestToAuth,
                                onExportPersonalBackup = {
                                    val backupText = buildString {
                                        append("STUDY MISSION 16+ — व्यक्तिगत डेटा बैकअप ($todayDateKey)\n")
                                        append("नाम: ${profile?.displayName ?: "विद्यार्थी"} | लक्ष्य: ${profile?.examGoal ?: ""}\n")
                                        append("कुल नोट्स: ${notes.size} | स्टडी सत्र: ${sessions.size} | टेस्ट: ${attempts.size} | रिवीजन कार्ड: ${revisionCards.size}\n\n")
                                        append("=== नोट्स ===\n")
                                        notes.forEach { n ->
                                            append("- [${n.folder}] ${n.title} (${n.dateKey})\n${n.content}\n\n")
                                        }
                                        append("=== टेस्ट इतिहास ===\n")
                                        attempts.forEach { a ->
                                            append("- ${a.testTitle}: ${a.score}/${a.totalQuestions} (${a.accuracyPercent}%) • ${a.dateKey}\n")
                                        }
                                        append("\n=== स्पैस्ड रिवीजन कार्ड ===\n")
                                        revisionCards.forEach { r ->
                                            append("- [${r.subject}] ${r.title} (अगली तिथि: ${r.nextReviewDateKey})\n${r.content}\n\n")
                                        }
                                    }
                                    PdfNoteExporter.exportTextBackupFile(
                                        context = context,
                                        fileName = "study_mission_16_backup_$todayDateKey.txt",
                                        content = backupText
                                    ).onSuccess {
                                        mainViewModel.showStatus("डेटा बैकअप फ़ाइल निर्यात हेतु तैयार है!")
                                    }.onFailure {
                                        mainViewModel.showStatus("निर्यात त्रुटि: ${it.localizedMessage}")
                                    }
                                },
                                onDeleteAccountAndData = {
                                    superAppViewModel.deleteAccountAndData(
                                        onSuccess = {
                                            mainViewModel.showStatus("आपका खाता और क्लाउड डेटा हटा दिया गया।")
                                            signOutGoogle(credentialManager, scope)
                                            onExitGuestToAuth()
                                        },
                                        onError = mainViewModel::showStatus
                                    )
                                },
                                onLogout = {
                                    if (isGuest) {
                                        onExitGuestToAuth()
                                    } else {
                                        signOutGoogle(credentialManager, scope)
                                    }
                                },
                                onStatusMessage = mainViewModel::showStatus
                            )

                            AppDestination.FOCUS_MODE -> Unit
                        }
                    }
                }
            }
        }
    }
}
