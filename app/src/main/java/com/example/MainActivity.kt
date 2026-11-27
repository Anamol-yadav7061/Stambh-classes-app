package com.example

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil.compose.AsyncImage
import com.example.auth.LoginScreen
import com.example.auth.authStateFlow
import com.example.auth.signOutUser
import com.example.data.*
import com.example.i18n.stringsFor
import com.example.model.*
import com.example.ui.components.InstituteLogoImage
import com.example.ui.components.IntentActions
import com.example.ui.components.StambhSplashScreen
import com.example.ui.components.StambhTopBar
import com.example.ui.screens.*
import com.example.ui.theme.StambhClassesTheme
import com.example.ui.theme.parseColorOrNull
import com.example.ui.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.ensureChannel(this)
        setContent {
            AppRoot()
        }
    }
}

@Composable
fun AppRoot(auth: FirebaseAuth = Firebase.auth) {
    val context = LocalContext.current
    val prefs = remember(context) { LocalPreferencesManager(context.applicationContext) }
    val language by prefs.languageFlow.collectAsStateWithLifecycle(initialValue = AppLanguage.HINDI)
    val themeMode by prefs.themeModeFlow.collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
    val cachedRaw by prefs.cachedConfigFlow.collectAsStateWithLifecycle(initialValue = null)
    val cachedConfig = remember(cachedRaw) {
        if (!cachedRaw.isNullOrBlank()) ConfigSerialization.fromJson(cachedRaw!!, DefaultSeedData.defaultConfig)
        else DefaultSeedData.defaultConfig
    }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    var guestModeActive by rememberSaveable { mutableStateOf(false) }
    var showSplash by rememberSaveable { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        if (showSplash) {
            delay(cachedConfig.splashDurationMs.coerceIn(400L, 3500L))
            showSplash = false
        }
    }

    val scope = rememberCoroutineScope()
    val effectiveTheme = if (themeMode == ThemeMode.SYSTEM) {
        runCatching { ThemeMode.valueOf(cachedConfig.defaultThemeMode) }.getOrDefault(ThemeMode.SYSTEM)
    } else themeMode

    StambhClassesTheme(themeMode = effectiveTheme, config = cachedConfig) {
        if (showSplash) {
            StambhSplashScreen(language = language, config = cachedConfig)
        } else {
            val user = currentUser
            if (user == null && !guestModeActive) {
                LoginScreen(
                    language = language,
                    config = cachedConfig,
                    onToggleLanguage = {
                        scope.launch {
                            prefs.setLanguage(if (language == AppLanguage.HINDI) AppLanguage.ENGLISH else AppLanguage.HINDI)
                        }
                    },
                    onEnterGuestMode = { guestModeActive = true },
                    onAuthSuccess = { guestModeActive = false }
                )
            } else {
                val uid = user?.uid ?: "guest_user"
                val isGuest = user == null
                key(uid, isGuest) {
                    AuthenticatedAppShell(
                        currentUserId = uid,
                        userDisplayName = user?.displayName ?: "",
                        userEmail = user?.email ?: "",
                        isGuest = isGuest,
                        onExitGuest = { guestModeActive = false }
                    )
                }
            }
        }
    }
}

private sealed interface AppOverlay {
    data object None : AppOverlay
    data class SubScreen(val route: String) : AppOverlay
    data class PdfReader(val book: BookItem) : AppOverlay
    data class QuizPlayer(val quiz: QuizItem) : AppOverlay
    data object AdminPanel : AppOverlay
}

@Composable
fun AuthenticatedAppShell(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String,
    isGuest: Boolean = false,
    onExitGuest: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: MainViewModel = viewModel(
        key = "${currentUserId}_$isGuest",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MainViewModel(
                    repository = StambhRepository(db),
                    adminRepo = AdminControlRepository(db),
                    prefs = LocalPreferencesManager(app),
                    pdfManager = PdfDownloadManager(app),
                    storageManager = FirebaseStorageManager(app),
                    currentUserId = currentUserId,
                    userDisplayName = userDisplayName,
                    userEmail = userEmail,
                    isGuest = isGuest
                )
            }
        }
    )

    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                delay(400L)
                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val hostActivity = context as? Activity
    DisposableEffect(lifecycleOwner, hostActivity) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    val isConfigChange = hostActivity?.isChangingConfigurations == true
                    val isPickerFlow = vm.consumePickerBypass()
                    if (!isConfigChange && !isPickerFlow) {
                        vm.lockAdminPanel()
                    }
                }
                Lifecycle.Event.ON_RESUME -> vm.clearPickerBypass()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val language by vm.language.collectAsStateWithLifecycle()
    val themeMode by vm.themeMode.collectAsStateWithLifecycle()
    val config by vm.configState.collectAsStateWithLifecycle()
    val isPreviewMode by vm.isPreviewMode.collectAsStateWithLifecycle()
    val noticesState by vm.noticesState.collectAsStateWithLifecycle()
    val adminNotices by vm.adminNoticesState.collectAsStateWithLifecycle()
    val booksState by vm.booksState.collectAsStateWithLifecycle()
    val quizzesState by vm.quizzesState.collectAsStateWithLifecycle()
    val teachers by vm.teachersState.collectAsStateWithLifecycle()
    val toppers by vm.toppersState.collectAsStateWithLifecycle()
    val gallery by vm.galleryState.collectAsStateWithLifecycle()
    val quotes by vm.quotesState.collectAsStateWithLifecycle()
    val studyMaterials by vm.studyMaterialsState.collectAsStateWithLifecycle()
    val leaderboard by vm.leaderboardState.collectAsStateWithLifecycle()
    val ncertLinks by vm.ncertLinksState.collectAsStateWithLifecycle()
    val targetedNotifications by vm.targetedNotificationsState.collectAsStateWithLifecycle()
    val myFeeRecords by vm.myFeeRecords.collectAsStateWithLifecycle()
    val studentProfile by vm.studentProfile.collectAsStateWithLifecycle()
    val quizAttempts by vm.quizAttempts.collectAsStateWithLifecycle()
    val bookProgressMap by vm.bookProgressMap.collectAsStateWithLifecycle()
    val myInquiries by vm.myInquiries.collectAsStateWithLifecycle()
    val myDoubts by vm.myDoubts.collectAsStateWithLifecycle()
    val myAttendance by vm.myAttendance.collectAsStateWithLifecycle()
    val localGoals by vm.localGoals.collectAsStateWithLifecycle()
    val downloadedIds by vm.downloadedBookIds.collectAsStateWithLifecycle()
    val downloadProgress by vm.downloadProgress.collectAsStateWithLifecycle()
    val statusBanner by vm.statusBanner.collectAsStateWithLifecycle()
    val popupShouldShow by vm.popupShouldShow.collectAsStateWithLifecycle()
    val deviceBlocked by vm.deviceBlocked.collectAsStateWithLifecycle()
    val remoteSessionExpired by vm.remoteSessionExpired.collectAsStateWithLifecycle()

    val notices = (noticesState as? UiState.Success)?.data ?: emptyList()
    val books = (booksState as? UiState.Success)?.data ?: emptyList()
    val quizzes = (quizzesState as? UiState.Success)?.data ?: emptyList()
    val goals = remember(studentProfile, localGoals) {
        val prof = studentProfile
        if (prof != null && prof.studyGoals.isNotEmpty()) {
            prof.studyGoals.mapIndexed { idx, map ->
                StudyGoal(
                    id = map["id"] as? String ?: "g$idx",
                    title = map["title"] as? String ?: "",
                    done = map["done"] as? Boolean ?: false
                )
            }
        } else localGoals
    }

    val s = stringsFor(language, config.customLabels)
    val isHindi = language == AppLanguage.HINDI

    val activeTabs = remember(config.navTabs, config.libraryEnabled, config.quizEnabled, config.noticesEnabled) {
        config.navTabs.ifEmpty { DefaultSeedData.defaultNavTabs }
            .filter { tab ->
                tab.enabled && when (tab.id) {
                    "books" -> config.libraryEnabled
                    "quiz" -> config.quizEnabled
                    "notices" -> config.noticesEnabled
                    else -> true
                }
            }
            .sortedBy { it.orderIndex }
            .ifEmpty { DefaultSeedData.defaultNavTabs }
    }

    var selectedTabId by rememberSaveable { mutableStateOf("home") }
    if (activeTabs.none { it.id == selectedTabId }) {
        selectedTabId = activeTabs.first().id
    }

    var overlayKind by rememberSaveable { mutableStateOf("none") }
    var overlaySubRoute by rememberSaveable { mutableStateOf("") }
    var overlayItemId by rememberSaveable { mutableStateOf("") }
    var fallbackPdfTitleHi by rememberSaveable { mutableStateOf("") }
    var fallbackPdfTitleEn by rememberSaveable { mutableStateOf("") }
    var fallbackPdfUrl by rememberSaveable { mutableStateOf("") }
    var fallbackPdfAllowDownload by rememberSaveable { mutableStateOf(false) }
    var fallbackPdfWatermark by rememberSaveable { mutableStateOf(false) }

    fun setOverlay(next: AppOverlay) {
        when (next) {
            AppOverlay.None -> {
                overlayKind = "none"
                overlaySubRoute = ""
                overlayItemId = ""
            }
            is AppOverlay.SubScreen -> {
                overlayKind = "sub"
                overlaySubRoute = next.route
            }
            is AppOverlay.PdfReader -> {
                overlayKind = "pdf"
                overlayItemId = next.book.id
                fallbackPdfTitleHi = next.book.titleHi
                fallbackPdfTitleEn = next.book.titleEn
                fallbackPdfUrl = next.book.pdfUrl
                fallbackPdfAllowDownload = next.book.allowDownload
                fallbackPdfWatermark = next.book.enableWatermark
            }
            is AppOverlay.QuizPlayer -> {
                overlayKind = "quiz"
                overlayItemId = next.quiz.id
            }
            AppOverlay.AdminPanel -> {
                overlayKind = "admin"
            }
        }
    }

    val overlay: AppOverlay = when (overlayKind) {
        "sub" -> AppOverlay.SubScreen(overlaySubRoute)
        "pdf" -> {
            val resolvedBook = books.firstOrNull { it.id == overlayItemId } ?: BookItem(
                id = overlayItemId,
                titleHi = fallbackPdfTitleHi,
                titleEn = fallbackPdfTitleEn,
                pdfUrl = fallbackPdfUrl,
                allowDownload = fallbackPdfAllowDownload,
                enableWatermark = fallbackPdfWatermark
            )
            AppOverlay.PdfReader(resolvedBook)
        }
        "quiz" -> {
            val resolvedQuiz = quizzes.firstOrNull { it.id == overlayItemId }
                ?: DefaultSeedData.defaultQuizzes.firstOrNull { it.id == overlayItemId }
            if (resolvedQuiz != null) AppOverlay.QuizPlayer(resolvedQuiz) else AppOverlay.None
        }
        "admin" -> AppOverlay.AdminPanel
        else -> AppOverlay.None
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.clearStatusBanner()
        }
    }

    fun cycleTheme() {
        val next = when (themeMode) {
            ThemeMode.SYSTEM -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.SYSTEM
        }
        vm.setThemeMode(next)
    }

    fun handleSignOutOrExitGuest() {
        vm.lockAdminPanel()
        if (isGuest) onExitGuest()
        else signOutUser(credentialManager, scope)
    }

    val effectiveTheme = if (themeMode == ThemeMode.SYSTEM) {
        runCatching { ThemeMode.valueOf(config.defaultThemeMode) }.getOrDefault(ThemeMode.SYSTEM)
    } else themeMode

    val appVersionCode = remember(context) {
        runCatching {
            @Suppress("DEPRECATION")
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode else info.versionCode.toLong()
        }.getOrDefault(1L)
    }

    StambhClassesTheme(themeMode = effectiveTheme, config = config) {
        // Security / Maintenance / Force Update / Approval Gates (AdminPanel bypasses so Admin can manage them)
        val forceUpdateNeeded = config.minAppVersionCode > appVersionCode
        val approvalPending = !isGuest && config.requireStudentApproval && studentProfile?.approvalStatus == "PENDING"
        val approvalRejected = !isGuest && studentProfile?.approvalStatus == "REJECTED"

        if (overlay !is AppOverlay.AdminPanel && (config.maintenanceMode || forceUpdateNeeded || remoteSessionExpired || deviceBlocked || approvalPending || approvalRejected)) {
            BlockingStatusGateScreen(
                title = when {
                    config.maintenanceMode -> if (isHindi) "ऐप मेंटेनेंस मोड में है" else "App Under Maintenance"
                    forceUpdateNeeded -> if (isHindi) "ऐप अपडेट आवश्यक है" else "App Update Required"
                    remoteSessionExpired -> if (isHindi) "सत्र समाप्त (Remote Logout)" else "Session Expired"
                    deviceBlocked -> if (isHindi) "अधिकतम डिवाइस सीमा पूर्ण" else "Device Limit Reached"
                    approvalRejected -> if (isHindi) "प्रवेश अस्वीकृत" else "Access Declined"
                    else -> if (isHindi) "एडमिन स्वीकृति प्रतीक्षारत" else "Pending Admin Approval"
                },
                message = when {
                    config.maintenanceMode -> if (isHindi) config.maintenanceMessageHi else config.maintenanceMessageEn
                    forceUpdateNeeded -> if (isHindi) config.forceUpdateMessageHi else config.forceUpdateMessageEn
                    remoteSessionExpired -> if (isHindi) "एडमिन द्वारा आपका सत्र लॉगआउट कर दिया गया है। कृपया पुनः साइन इन करें।" else "Your session was logged out remotely by Admin."
                    deviceBlocked -> if (isHindi) "यह खाता अधिकतम ${config.maxDevicesPerStudent} डिवाइस पर ही उपयोग किया जा सकता है।" else "This account is limited to ${config.maxDevicesPerStudent} devices."
                    approvalRejected -> if (isHindi) "कृपया संस्था कार्यालय से संपर्क करें: ${config.primaryPhone}" else "Please contact institute office: ${config.primaryPhone}"
                    else -> if (isHindi) "आपका पंजीकरण सत्यापन के लिए प्रतीक्षारत है। स्वीकृति के बाद सामग्री स्वतः खुल जाएगी।" else "Your account is awaiting admin approval."
                },
                config = config,
                onSignOut = { handleSignOutOrExitGuest() },
                onOpenAdmin = { setOverlay(AppOverlay.AdminPanel) }
            )
            return@StambhClassesTheme
        }

        when (val active = overlay) {
            is AppOverlay.PdfReader -> {
                InAppPdfReaderScreen(
                    book = active.book,
                    config = config,
                    studentProfile = studentProfile,
                    language = language,
                    pdfManager = vm.pdfManager,
                    downloadProgress = downloadProgress[active.book.id],
                    existingProgress = bookProgressMap[active.book.id],
                    onDownloadClick = { vm.downloadBook(active.book) },
                    onSaveProgress = { lastPage, totalPages, bms, notes -> vm.saveBookProgress(active.book.id, lastPage, totalPages, bms, notes) },
                    onAddReadMinutes = { mins -> vm.addBookReadMinutes(active.book.id, mins) },
                    onOpenLinkedQuiz = { quizId ->
                        val found = quizzes.firstOrNull { it.id == quizId } ?: quizzes.firstOrNull()
                        if (found != null) setOverlay(AppOverlay.QuizPlayer(found))
                    },
                    onBack = { setOverlay(AppOverlay.None) }
                )
            }
            is AppOverlay.QuizPlayer -> {
                QuizPlayerScreen(
                    quiz = active.quiz,
                    config = config,
                    studentName = studentProfile?.name?.ifBlank { userDisplayName } ?: userDisplayName,
                    language = language,
                    onSubmitScore = { score, correct, wrong, timeSec -> vm.submitQuizAttempt(active.quiz, score, correct, wrong, timeSec) },
                    onExit = { setOverlay(AppOverlay.None) }
                )
            }
            is AppOverlay.AdminPanel -> {
                AdminScreen(
                    vm = vm,
                    config = config,
                    books = books,
                    quizzes = quizzes,
                    notices = adminNotices,
                    teachers = teachers,
                    toppers = toppers,
                    gallery = gallery,
                    quotes = quotes,
                    language = language,
                    themeMode = effectiveTheme,
                    onToggleLanguage = { vm.toggleLanguage() },
                    onCycleTheme = { cycleTheme() },
                    onPreviewInStudentShell = { setOverlay(AppOverlay.None) },
                    onOpenReportCardPdf = { pdfBook -> setOverlay(AppOverlay.PdfReader(pdfBook)) },
                    onExit = {
                        vm.lockAdminPanel()
                        setOverlay(AppOverlay.None)
                    }
                )
            }
            is AppOverlay.SubScreen -> {
                val route = active.route
                when {
                    route == "about" -> AboutFacultyScreen(config, teachers, language, effectiveTheme, { vm.toggleLanguage() }, { cycleTheme() }) { setOverlay(AppOverlay.None) }
                    route == "inquiry" -> InquiryFormScreen(config, language, effectiveTheme, myInquiries, { vm.toggleLanguage() }, { cycleTheme() }, { n, p, c, m, extra, cb -> vm.submitInquiry(n, p, c, m, extra, cb) }) { setOverlay(AppOverlay.None) }
                    route == "toppers" -> ToppersGalleryScreen(config, toppers, gallery, language, effectiveTheme, { vm.toggleLanguage() }, { cycleTheme() }) { setOverlay(AppOverlay.None) }
                    route == "doubts" -> DoubtsScreen(config, myDoubts, language, effectiveTheme, { vm.toggleLanguage() }, { cycleTheme() }, { sub, q, cb -> vm.submitDoubt(sub, q, cb) }) { setOverlay(AppOverlay.None) }
                    route == "attendance" -> AttendanceScreen(
                        config = config,
                        records = myAttendance,
                        language = language,
                        themeMode = effectiveTheme,
                        onToggleLanguage = { vm.toggleLanguage() },
                        onCycleTheme = { cycleTheme() },
                        onGenerateReportCard = {
                            vm.generateReportCardPdfFile(
                                context = context,
                                studentUid = currentUserId,
                                studentName = studentProfile?.name?.ifBlank { userDisplayName } ?: userDisplayName.ifBlank { "Student" },
                                studentClass = studentProfile?.studentClass ?: 10L,
                                board = studentProfile?.board ?: "BSEB",
                                batch = studentProfile?.assignedBatch ?: "Morning",
                                attendanceList = myAttendance,
                                attemptsList = quizAttempts,
                                feesList = myFeeRecords
                            ) { pdfBook -> setOverlay(AppOverlay.PdfReader(pdfBook)) }
                        },
                        onBack = { setOverlay(AppOverlay.None) }
                    )
                    route == "fees" -> FeeRecordsScreen(config, myFeeRecords, language, effectiveTheme, { vm.toggleLanguage() }, { cycleTheme() }) { setOverlay(AppOverlay.None) }
                    route == "holidays" -> HolidaysScreen(config, language, effectiveTheme, { vm.toggleLanguage() }, { cycleTheme() }) { setOverlay(AppOverlay.None) }
                    route == "privacy" || route == "terms" || route == "aboutApp" -> LegalInfoScreen(route, config, language, effectiveTheme, { vm.toggleLanguage() }, { cycleTheme() }) { setOverlay(AppOverlay.None) }
                    route.startsWith("page:") -> {
                        val pageId = route.removePrefix("page:")
                        val foundPage = config.customPages.firstOrNull { it.id == pageId }
                        if (foundPage != null) {
                            CustomPageScreen(foundPage, config, language, effectiveTheme, { vm.toggleLanguage() }, { cycleTheme() }) { setOverlay(AppOverlay.None) }
                        } else {
                            setOverlay(AppOverlay.None)
                        }
                    }
                    route == "materials" -> {
                        setOverlay(AppOverlay.None)
                        selectedTabId = "notices"
                    }
                    else -> setOverlay(AppOverlay.None)
                }
            }
            AppOverlay.None -> {
                ModalNavigationDrawer(
                    drawerState = drawerState,
                    gesturesEnabled = config.drawerEnabled,
                    drawerContent = {
                        if (config.drawerEnabled) {
                            ModalDrawerSheet {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        InstituteLogoImage(logoUrl = config.headerLogoUrl, size = 48.dp)
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(config.instituteName, fontWeight = FontWeight.Bold)
                                            Text(config.establishedYear, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                    val drawerItems = config.drawerItemsCsv.split(",").map { it.trim() }
                                    fun navDrawer(route: String) {
                                        scope.launch { drawerState.close() }
                                        setOverlay(AppOverlay.SubScreen(route))
                                    }
                                    if ("about" in drawerItems) NavigationDrawerItem(label = { Text(s.aboutFaculty) }, selected = false, onClick = { navDrawer("about") }, icon = { Icon(Icons.Default.School, null) })
                                    if ("inquiry" in drawerItems) NavigationDrawerItem(label = { Text(s.inquiryForm) }, selected = false, onClick = { navDrawer("inquiry") }, icon = { Icon(Icons.Default.EditNote, null) })
                                    if ("toppers" in drawerItems && (config.toppersEnabled || config.galleryEnabled)) NavigationDrawerItem(label = { Text(s.toppersGallery) }, selected = false, onClick = { navDrawer("toppers") }, icon = { Icon(Icons.Default.EmojiEvents, null) })
                                    if ("doubts" in drawerItems && config.doubtsEnabled) NavigationDrawerItem(label = { Text(s.askDoubt) }, selected = false, onClick = { navDrawer("doubts") }, icon = { Icon(Icons.Default.HelpOutline, null) })
                                    if ("attendance" in drawerItems && config.attendanceEnabled) NavigationDrawerItem(label = { Text(s.attendanceMarks) }, selected = false, onClick = { navDrawer("attendance") }, icon = { Icon(Icons.Default.FactCheck, null) })
                                    if ("fees" in drawerItems && config.feesEnabled) NavigationDrawerItem(label = { Text(if (isHindi) "फीस व रसीद" else "Fees & Receipts") }, selected = false, onClick = { navDrawer("fees") }, icon = { Icon(Icons.Default.ReceiptLong, null) })
                                    NavigationDrawerItem(label = { Text(if (isHindi) "छुट्टियाँ व कैलेंडर" else "Holidays & Events") }, selected = false, onClick = { navDrawer("holidays") }, icon = { Icon(Icons.Default.CalendarMonth, null) })
                                    config.customPages.filter { it.showInMenu }.forEach { cp ->
                                        NavigationDrawerItem(
                                            label = { Text(if (isHindi) cp.titleHi else cp.titleEn) },
                                            selected = false,
                                            onClick = { navDrawer("page:${cp.id}") },
                                            icon = { Icon(Icons.Default.Article, null) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                ) {
                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            Column {
                                StambhTopBar(
                                    config = config,
                                    language = language,
                                    themeMode = effectiveTheme,
                                    onToggleLanguage = { vm.toggleLanguage() },
                                    onCycleTheme = { cycleTheme() },
                                    onOpenDrawer = { scope.launch { drawerState.open() } }
                                )
                                if (isPreviewMode) {
                                    Surface(color = MaterialTheme.colorScheme.tertiary, modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                "पूर्वावलोकन मोड (Draft Preview)",
                                                color = MaterialTheme.colorScheme.onTertiary,
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                            Row {
                                                TextButton(onClick = { setOverlay(AppOverlay.AdminPanel) }) {
                                                    Text("Admin पैनल", color = MaterialTheme.colorScheme.onTertiary)
                                                }
                                                TextButton(onClick = { vm.setPreviewMode(false) }) {
                                                    Text("बंद करें", color = MaterialTheme.colorScheme.onTertiary)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        floatingActionButton = {
                            if (config.fabEnabled) {
                                val fabBg = parseColorOrNull(config.fabColorHex) ?: MaterialTheme.colorScheme.tertiary
                                FloatingActionButton(
                                    onClick = {
                                        when (config.fabMode) {
                                            "CALL" -> IntentActions.dialPhone(context, config.primaryPhone)
                                            else -> IntentActions.openWhatsApp(context, config.primaryPhone, "नमस्ते ${config.instituteName}!")
                                        }
                                    },
                                    containerColor = fabBg
                                ) {
                                    Icon(
                                        imageVector = if (config.fabMode == "CALL") Icons.Default.Call else Icons.Default.Chat,
                                        contentDescription = "Quick Contact"
                                    )
                                }
                            }
                        },
                        floatingActionButtonPosition = if (config.fabPosition == "START") FabPosition.Start else FabPosition.End,
                        bottomBar = {
                            NavigationBar(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
                                activeTabs.forEachIndexed { idx, tab ->
                                    val label = when (tab.id) {
                                        "home" -> config.customLabels["navHome_${if (isHindi) "hi" else "en"}"]?.takeIf { it.isNotBlank() }
                                            ?: if (isHindi) tab.titleHi else tab.titleEn
                                        "books" -> config.customLabels["navBooks_${if (isHindi) "hi" else "en"}"]?.takeIf { it.isNotBlank() }
                                            ?: if (isHindi) tab.titleHi else tab.titleEn
                                        "quiz" -> config.customLabels["navQuiz_${if (isHindi) "hi" else "en"}"]?.takeIf { it.isNotBlank() }
                                            ?: if (isHindi) tab.titleHi else tab.titleEn
                                        "notices" -> config.customLabels["navNotices_${if (isHindi) "hi" else "en"}"]?.takeIf { it.isNotBlank() }
                                            ?: if (isHindi) tab.titleHi else tab.titleEn
                                        else -> config.customLabels["navProfile_${if (isHindi) "hi" else "en"}"]?.takeIf { it.isNotBlank() }
                                            ?: if (isHindi) tab.titleHi else tab.titleEn
                                    }
                                    val (filled, outlined) = navIconPair(tab.iconName)
                                    val selected = selectedTabId == tab.id
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { selectedTabId = tab.id },
                                        icon = { Icon(if (selected) filled else outlined, contentDescription = label) },
                                        label = { Text(label, maxLines = 1) },
                                        modifier = Modifier.testTag("bottom_tab_$idx")
                                    )
                                }
                            }
                        }
                    ) { padding ->
                        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
                            when (selectedTabId) {
                                "home" -> HomeScreen(
                                    config = config,
                                    language = language,
                                    quotes = quotes,
                                    goals = goals,
                                    notices = notices,
                                    teachers = teachers,
                                    toppers = toppers,
                                    targetedNotifications = targetedNotifications,
                                    studentProfile = studentProfile,
                                    studentName = studentProfile?.name?.ifBlank { userDisplayName } ?: userDisplayName,
                                    onToggleGoal = { vm.toggleGoal(it) },
                                    onAddGoal = { vm.addGoal(it) },
                                    onDeleteGoal = { vm.deleteGoal(it) },
                                    onNavigateToSubScreen = { route ->
                                        if (route == "materials") selectedTabId = "notices"
                                        else setOverlay(AppOverlay.SubScreen(route))
                                    },
                                    onOpenNoticesTab = { selectedTabId = "notices" }
                                )
                                "books" -> LibraryScreen(
                                    books = books,
                                    config = config,
                                    studentProfile = studentProfile,
                                    ncertLinks = ncertLinks,
                                    language = language,
                                    downloadedIds = downloadedIds,
                                    downloadProgress = downloadProgress,
                                    bookProgressMap = bookProgressMap,
                                    onOpenBook = { book -> vm.onBookOpened(book); setOverlay(AppOverlay.PdfReader(book)) },
                                    onDownloadBook = { vm.downloadBook(it) },
                                    onRemoveOffline = { vm.removeOfflineBook(it) },
                                    onOpenLinkedQuiz = { quizId ->
                                        val found = quizzes.firstOrNull { it.id == quizId } ?: quizzes.firstOrNull()
                                        if (found != null) setOverlay(AppOverlay.QuizPlayer(found))
                                    }
                                )
                                "quiz" -> QuizScreen(
                                    quizzes = quizzes,
                                    attempts = quizAttempts,
                                    leaderboard = leaderboard,
                                    studentProfile = studentProfile,
                                    config = config,
                                    language = language,
                                    onStartQuiz = { quiz -> setOverlay(AppOverlay.QuizPlayer(quiz)) },
                                    onToggleHideLeaderboard = { hide ->
                                        val prof = studentProfile
                                        vm.saveStudentProfile(
                                            name = prof?.name ?: userDisplayName,
                                            studentClass = prof?.studentClass ?: 10L,
                                            phone = prof?.phone ?: "",
                                            board = prof?.board ?: "BSEB",
                                            hideFromLeaderboard = hide
                                        )
                                    }
                                )
                                "notices" -> NoticesScreen(
                                    notices = notices,
                                    studyMaterials = studyMaterials,
                                    config = config,
                                    language = language
                                )
                                else -> ProfileAndContactScreen(
                                    config = config,
                                    studentProfile = studentProfile,
                                    userEmail = userEmail,
                                    userDisplayName = userDisplayName,
                                    isGuest = isGuest,
                                    language = language,
                                    themeMode = effectiveTheme,
                                    onSetThemeMode = { vm.setThemeMode(it) },
                                    onSaveProfile = { name, cls, phone, board, hide, dob ->
                                        if (isGuest) onExitGuest()
                                        else vm.saveStudentProfile(name, cls, phone, board, hide, dob)
                                    },
                                    onNavigateToSubScreen = { route -> setOverlay(AppOverlay.SubScreen(route)) },
                                    onOpenAdminPanel = { setOverlay(AppOverlay.AdminPanel) },
                                    onSignOut = { handleSignOutOrExitGuest() }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (popupShouldShow && overlay == AppOverlay.None) {
            AlertDialog(
                onDismissRequest = { vm.dismissStartupPopup() },
                title = { Text(if (isHindi) config.popupTitleHi else config.popupTitleEn, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (config.popupImageUrl.isNotBlank()) {
                            AsyncImage(
                                model = config.popupImageUrl,
                                contentDescription = config.popupTitleHi,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(140.dp).clip(MaterialTheme.shapes.medium)
                            )
                        }
                        Text(if (isHindi) config.popupBodyHi else config.popupBodyEn)
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        vm.dismissStartupPopup()
                        val act = config.popupActionUrl
                        when {
                            act.startsWith("route://") -> setOverlay(AppOverlay.SubScreen(act.removePrefix("route://")))
                            act.startsWith("http") -> IntentActions.openUrl(context, act)
                        }
                    }) { Text(if (isHindi) config.popupBtnTextHi else config.popupBtnTextEn) }
                },
                dismissButton = {
                    TextButton(onClick = { vm.dismissStartupPopup() }) { Text(if (isHindi) "बंद करें" else "Close") }
                }
            )
        }
    }
}

private fun navIconPair(iconName: String): Pair<androidx.compose.ui.graphics.vector.ImageVector, androidx.compose.ui.graphics.vector.ImageVector> =
    when (iconName.uppercase()) {
        "BOOK" -> Icons.Filled.MenuBook to Icons.Outlined.MenuBook
        "QUIZ" -> Icons.Filled.Quiz to Icons.Outlined.Quiz
        "NOTICES" -> Icons.Filled.Notifications to Icons.Outlined.Notifications
        "PROFILE" -> Icons.Filled.Person to Icons.Outlined.Person
        "STAR" -> Icons.Filled.Star to Icons.Outlined.StarBorder
        "SCHOOL" -> Icons.Filled.School to Icons.Outlined.School
        else -> Icons.Filled.Home to Icons.Outlined.Home
    }

@Composable
private fun BlockingStatusGateScreen(
    title: String,
    message: String,
    config: InstituteConfig,
    onSignOut: () -> Unit,
    onOpenAdmin: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        InstituteLogoImage(logoUrl = config.headerLogoUrl, size = 96.dp)
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(message, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(20.dp))
        Button(onClick = onSignOut, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Text("Sign Out / पुनः प्रयास करें")
        }
        Spacer(Modifier.height(10.dp))
        TextButton(onClick = onOpenAdmin) {
            Text("Admin Unlock")
        }
    }
}
