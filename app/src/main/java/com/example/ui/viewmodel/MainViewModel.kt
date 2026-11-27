package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.model.*
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainViewModel(
    private val repository: StambhRepository,
    private val adminRepo: AdminControlRepository,
    private val prefs: LocalPreferencesManager,
    val pdfManager: PdfDownloadManager,
    private val storageManager: FirebaseStorageManager,
    val currentUserId: String,
    private val userDisplayName: String,
    private val userEmail: String,
    val isGuest: Boolean = false
) : ViewModel() {

    private companion object {
        const val TAG = "MainVM"
        const val STOP_TIMEOUT_MS = 5000L
    }

    val language: StateFlow<AppLanguage> = prefs.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AppLanguage.HINDI)

    val themeMode: StateFlow<ThemeMode> = prefs.themeModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), ThemeMode.SYSTEM)

    val localGoals: StateFlow<List<StudyGoal>> = prefs.localGoalsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    private fun <T> Flow<T>.toUiState(defaultFallback: T? = null): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val rootError = fsError ?: error
                Log.w(TAG, "Stream error", rootError)
                if (defaultFallback != null) {
                    emit(UiState.Success(defaultFallback))
                } else {
                    emit(UiState.Error(rootError.localizedMessage ?: "Failed to load data"))
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = if (defaultFallback != null) UiState.Success(defaultFallback) else UiState.Loading
            )

    private val cachedConfigState: StateFlow<InstituteConfig> = prefs.cachedConfigFlow
        .map { raw ->
            if (!raw.isNullOrBlank()) ConfigSerialization.fromJson(raw, DefaultSeedData.defaultConfig)
            else DefaultSeedData.defaultConfig
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, DefaultSeedData.defaultConfig)

    val liveConfigState: StateFlow<InstituteConfig> = (
        if (isGuest) cachedConfigState
        else combine(
            adminRepo.observeLiveAppConfig().catch { emit(cachedConfigState.value) },
            repository.observeInstituteConfig().catch { emit(cachedConfigState.value) }
        ) { liveAppCfg, legacyCfg ->
            // Prefer appConfig/live when present; fall back to legacy institute_config if live is default
            if (liveAppCfg != DefaultSeedData.defaultConfig) {
                liveAppCfg
            } else if (legacyCfg != DefaultSeedData.defaultConfig) {
                liveAppCfg.copy(
                    instituteName = legacyCfg.instituteName,
                    establishedYear = legacyCfg.establishedYear,
                    taglineHi = legacyCfg.taglineHi,
                    taglineEn = legacyCfg.taglineEn,
                    address = legacyCfg.address,
                    latitude = legacyCfg.latitude,
                    longitude = legacyCfg.longitude,
                    mapsUrl = legacyCfg.mapsUrl,
                    newBatchDate = legacyCfg.newBatchDate,
                    batch1Time = legacyCfg.batch1Time,
                    batch2Time = legacyCfg.batch2Time,
                    feeInfoHi = legacyCfg.feeInfoHi,
                    feeInfoEn = legacyCfg.feeInfoEn,
                    primaryPhone = legacyCfg.primaryPhone,
                    primaryName = legacyCfg.primaryName,
                    secondaryPhone = legacyCfg.secondaryPhone,
                    secondaryName = legacyCfg.secondaryName,
                    tertiaryPhone = legacyCfg.tertiaryPhone,
                    trustLineHi = legacyCfg.trustLineHi,
                    trustLineEn = legacyCfg.trustLineEn,
                    examTargetTitleHi = legacyCfg.examTargetTitleHi,
                    examTargetTitleEn = legacyCfg.examTargetTitleEn,
                    examDateMillis = legacyCfg.examDateMillis,
                    primaryColorHex = legacyCfg.primaryColorHex,
                    accentColorHex = legacyCfg.accentColorHex,
                    attendanceEnabled = legacyCfg.attendanceEnabled,
                    libraryEnabled = legacyCfg.libraryEnabled,
                    quizEnabled = legacyCfg.quizEnabled,
                    doubtsEnabled = legacyCfg.doubtsEnabled,
                    galleryEnabled = legacyCfg.galleryEnabled
                )
            } else {
                liveAppCfg
            }
        }
            .onEach { cfg ->
                prefs.cacheConfigJson(ConfigSerialization.toJson(cfg))
            }
        ).stateIn(viewModelScope, SharingStarted.Eagerly, DefaultSeedData.defaultConfig)

    private val _draftConfig = MutableStateFlow(DefaultSeedData.defaultConfig)
    val draftConfig: StateFlow<InstituteConfig> = _draftConfig.asStateFlow()

    private val _hasUnsavedDraftChanges = MutableStateFlow(false)
    val hasUnsavedDraftChanges: StateFlow<Boolean> = _hasUnsavedDraftChanges.asStateFlow()

    private val _isPreviewMode = MutableStateFlow(false)
    val isPreviewMode: StateFlow<Boolean> = _isPreviewMode.asStateFlow()

    val configState: StateFlow<InstituteConfig> = combine(
        liveConfigState,
        _draftConfig,
        _isPreviewMode
    ) { live, draft, preview ->
        if (preview) draft else live
    }.stateIn(viewModelScope, SharingStarted.Eagerly, DefaultSeedData.defaultConfig)

    val noticesState: StateFlow<UiState<List<Notice>>> =
        (if (isGuest) flowOf(DefaultSeedData.defaultNotices) else repository.observeNotices())
            .toUiState(DefaultSeedData.defaultNotices)

    val adminNoticesState: StateFlow<List<Notice>> =
        (if (isGuest) flowOf(DefaultSeedData.defaultNotices) else repository.observeAllNoticesAdmin())
            .catch { emit(DefaultSeedData.defaultNotices) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), DefaultSeedData.defaultNotices)

    val booksState: StateFlow<UiState<List<BookItem>>> =
        (if (isGuest) flowOf(DefaultSeedData.defaultBooks) else repository.observeBooks())
            .toUiState(DefaultSeedData.defaultBooks)

    val quizzesState: StateFlow<UiState<List<QuizItem>>> =
        (if (isGuest) flowOf(DefaultSeedData.defaultQuizzes) else repository.observeQuizzes())
            .toUiState(DefaultSeedData.defaultQuizzes)

    val teachersState: StateFlow<List<Teacher>> =
        (if (isGuest) flowOf(DefaultSeedData.defaultTeachers) else repository.observeTeachers())
            .catch { emit(DefaultSeedData.defaultTeachers) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), DefaultSeedData.defaultTeachers)

    val toppersState: StateFlow<List<Topper>> =
        (if (isGuest) flowOf(DefaultSeedData.defaultToppers) else repository.observeToppers())
            .catch { emit(DefaultSeedData.defaultToppers) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), DefaultSeedData.defaultToppers)

    val galleryState: StateFlow<List<GalleryItem>> =
        (if (isGuest) flowOf(DefaultSeedData.defaultGallery) else repository.observeGallery())
            .catch { emit(DefaultSeedData.defaultGallery) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), DefaultSeedData.defaultGallery)

    val quotesState: StateFlow<List<QuoteItem>> =
        (if (isGuest) flowOf(DefaultSeedData.defaultQuotes) else repository.observeQuotes())
            .catch { emit(DefaultSeedData.defaultQuotes) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), DefaultSeedData.defaultQuotes)

    val studyMaterialsState: StateFlow<List<StudyMaterial>> =
        (if (isGuest) flowOf(DefaultSeedData.defaultStudyMaterials) else repository.observeStudyMaterials())
            .catch { emit(DefaultSeedData.defaultStudyMaterials) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), DefaultSeedData.defaultStudyMaterials)

    val leaderboardState: StateFlow<List<LeaderboardEntry>> =
        (if (isGuest) flowOf(emptyList()) else repository.observeLeaderboard())
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val ncertLinksState: StateFlow<List<NcertOfficialLink>> =
        (if (isGuest) flowOf(DefaultSeedData.defaultNcertLinks) else adminRepo.observeNcertLinks())
            .catch { emit(DefaultSeedData.defaultNcertLinks) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), DefaultSeedData.defaultNcertLinks)

    val targetedNotificationsState: StateFlow<List<TargetedNotification>> =
        (if (isGuest) flowOf(emptyList()) else adminRepo.observeTargetedNotifications())
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val myFeeRecords: StateFlow<List<FeeRecord>> =
        (if (isGuest) flowOf(emptyList()) else adminRepo.observeMyFeeRecords(currentUserId))
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val myStaffAccount: StateFlow<StaffAccount?> =
        (if (isGuest) flowOf(null) else adminRepo.observeMyStaffRole(currentUserId))
            .catch { emit(null) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    // --- User-Scoped Streams ---

    val studentProfile: StateFlow<StudentProfile?> =
        (if (isGuest) flowOf(null) else repository.observeStudentProfile(currentUserId))
            .catch { emit(null) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    val quizAttempts: StateFlow<List<QuizAttempt>> =
        (if (isGuest) flowOf(emptyList()) else repository.observeQuizAttempts(currentUserId))
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val bookProgressMap: StateFlow<Map<String, BookProgress>> =
        (if (isGuest) flowOf(emptyMap()) else repository.observeBookProgress(currentUserId))
            .catch { emit(emptyMap()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyMap())

    val myInquiries: StateFlow<List<Inquiry>> =
        (if (isGuest) flowOf(emptyList()) else repository.observeMyInquiries(currentUserId))
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val myDoubts: StateFlow<List<Doubt>> =
        (if (isGuest) flowOf(emptyList()) else repository.observeMyDoubts(currentUserId))
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val myAttendance: StateFlow<List<AttendanceRecord>> =
        (if (isGuest) flowOf(emptyList()) else repository.observeMyAttendance(currentUserId))
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val downloadProgress = pdfManager.downloadProgress
    val downloadedBookIds = pdfManager.downloadedIds
    val uploadProgress: StateFlow<Float?> = storageManager.uploadProgress
    val uploadStatusLabel: StateFlow<String?> = storageManager.uploadLabel

    // --- Admin Panel Session State (NEVER persisted on disk!) ---
    private val _adminUnlocked = MutableStateFlow(false)
    val adminUnlocked: StateFlow<Boolean> = _adminUnlocked.asStateFlow()

    private val _mustChangeAdminCreds = MutableStateFlow(false)
    val mustChangeAdminCreds: StateFlow<Boolean> = _mustChangeAdminCreds.asStateFlow()

    private val _pinGatePending = MutableStateFlow(false)
    val pinGatePending: StateFlow<Boolean> = _pinGatePending.asStateFlow()

    private val _activeAdminRole = MutableStateFlow("ADMIN")
    val activeAdminRole: StateFlow<String> = _activeAdminRole.asStateFlow()

    private val _activeAllowedTabs = MutableStateFlow(setOf("A", "B", "C", "D", "E", "F", "G", "H", "I", "J"))
    val activeAllowedTabs: StateFlow<Set<String>> = _activeAllowedTabs.asStateFlow()

    private val _adminInquiries = MutableStateFlow<List<Inquiry>>(emptyList())
    val adminInquiries: StateFlow<List<Inquiry>> = _adminInquiries.asStateFlow()

    private val _adminDoubts = MutableStateFlow<List<Doubt>>(emptyList())
    val adminDoubts: StateFlow<List<Doubt>> = _adminDoubts.asStateFlow()

    private val _adminStudents = MutableStateFlow<List<StudentProfile>>(emptyList())
    val adminStudents: StateFlow<List<StudentProfile>> = _adminStudents.asStateFlow()

    private val _adminQuizReports = MutableStateFlow<List<QuizReport>>(emptyList())
    val adminQuizReports: StateFlow<List<QuizReport>> = _adminQuizReports.asStateFlow()

    private val _adminAttendance = MutableStateFlow<List<AttendanceRecord>>(emptyList())
    val adminAttendance: StateFlow<List<AttendanceRecord>> = _adminAttendance.asStateFlow()

    private val _adminFeeRecords = MutableStateFlow<List<FeeRecord>>(emptyList())
    val adminFeeRecords: StateFlow<List<FeeRecord>> = _adminFeeRecords.asStateFlow()

    private val _staffAccounts = MutableStateFlow<List<StaffAccount>>(emptyList())
    val staffAccounts: StateFlow<List<StaffAccount>> = _staffAccounts.asStateFlow()

    private val _activityLogs = MutableStateFlow<List<ActivityLogEntry>>(emptyList())
    val activityLogs: StateFlow<List<ActivityLogEntry>> = _activityLogs.asStateFlow()

    private val _configHistory = MutableStateFlow<List<ConfigVersionSnapshot>>(emptyList())
    val configHistory: StateFlow<List<ConfigVersionSnapshot>> = _configHistory.asStateFlow()

    private val _popupShouldShow = MutableStateFlow(false)
    val popupShouldShow: StateFlow<Boolean> = _popupShouldShow.asStateFlow()

    private val _deviceBlocked = MutableStateFlow(false)
    val deviceBlocked: StateFlow<Boolean> = _deviceBlocked.asStateFlow()

    private val _remoteSessionExpired = MutableStateFlow(false)
    val remoteSessionExpired: StateFlow<Boolean> = _remoteSessionExpired.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private var idleLogoutJob: Job? = null
    private var initialSessionEpoch: Long? = null
    @Volatile
    private var suppressStopLockUntilMs: Long = 0L

    fun markExternalPickerLaunched() {
        suppressStopLockUntilMs = System.currentTimeMillis() + 60_000L
    }

    fun consumePickerBypass(): Boolean {
        val active = System.currentTimeMillis() <= suppressStopLockUntilMs
        suppressStopLockUntilMs = 0L
        return active
    }

    fun clearPickerBypass() {
        suppressStopLockUntilMs = 0L
    }

    init {
        viewModelScope.launch {
            pdfManager.refreshOfflineBooks()
        }
        viewModelScope.launch {
            liveConfigState.collect { live ->
                if (!_hasUnsavedDraftChanges.value) {
                    _draftConfig.value = live
                }
            }
        }
        if (!isGuest) {
            viewModelScope.launch {
                adminRepo.observeDraftAppConfig()
                    .catch { }
                    .collect { cloudDraft ->
                        if (cloudDraft != null && !_hasUnsavedDraftChanges.value) {
                            _draftConfig.value = cloudDraft
                        }
                    }
            }
            viewModelScope.launch {
                studentProfile.filterNotNull().collect { prof ->
                    val prevEpoch = initialSessionEpoch
                    if (prevEpoch == null) {
                        initialSessionEpoch = prof.sessionEpoch
                        val devId = prefs.getOrCreateDeviceId()
                        val maxDev = liveConfigState.value.maxDevicesPerStudent.toInt()
                        adminRepo.registerDeviceOnProfile(currentUserId, devId, maxDev)
                            .onSuccess { ok ->
                                if (!ok && prof.userId == currentUserId && liveConfigState.value.maxDevicesPerStudent > 0) {
                                    _deviceBlocked.value = true
                                }
                            }
                    } else if (prof.sessionEpoch > prevEpoch) {
                        _remoteSessionExpired.value = true
                    }
                }
            }
        }
        viewModelScope.launch {
            delay(1200L)
            val cfg = configState.value
            val now = System.currentTimeMillis()
            val notExpired = cfg.popupExpiresMillis == 0L || cfg.popupExpiresMillis > now
            val count = prefs.getPopupShowCount()
            if (cfg.popupEnabled && notExpired && (cfg.popupMaxShows <= 0L || count < cfg.popupMaxShows)) {
                _popupShouldShow.value = true
            }
        }
    }

    fun dismissStartupPopup() {
        _popupShouldShow.value = false
        viewModelScope.launch { prefs.incrementPopupShowCount() }
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun showMessage(msg: String) {
        _statusBanner.value = msg
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val next = if (language.value == AppLanguage.HINDI) AppLanguage.ENGLISH else AppLanguage.HINDI
            prefs.setLanguage(next)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefs.setThemeMode(mode) }
    }

    // --- Study Goals ---
    fun toggleGoal(goalId: String) {
        viewModelScope.launch {
            val current = effectiveGoals()
            val updated = current.map { if (it.id == goalId) it.copy(done = !it.done) else it }
            saveGoals(updated)
        }
    }

    fun addGoal(title: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val current = effectiveGoals()
            val updated = current + StudyGoal("g_${System.currentTimeMillis()}", title.trim(), false)
            saveGoals(updated)
        }
    }

    fun deleteGoal(goalId: String) {
        viewModelScope.launch {
            val updated = effectiveGoals().filterNot { it.id == goalId }
            saveGoals(updated)
        }
    }

    private fun effectiveGoals(): List<StudyGoal> {
        val prof = studentProfile.value
        return if (prof != null && prof.studyGoals.isNotEmpty()) {
            prof.studyGoals.mapIndexed { idx, map ->
                StudyGoal(
                    id = map["id"] as? String ?: "g$idx",
                    title = map["title"] as? String ?: "",
                    done = map["done"] as? Boolean ?: false
                )
            }
        } else {
            localGoals.value
        }
    }

    private suspend fun saveGoals(goals: List<StudyGoal>) {
        prefs.saveLocalGoals(goals)
        if (isGuest) return
        val prof = studentProfile.value
        if (prof != null) {
            repository.upsertStudentProfile(
                name = prof.name,
                studentClass = prof.studentClass,
                phone = prof.phone,
                board = prof.board,
                hideFromLeaderboard = prof.hideFromLeaderboard,
                studyGoals = goals,
                streakCount = prof.streakCount,
                lastQuizDay = prof.lastQuizDay,
                dobLabel = prof.dobLabel
            )
        }
    }

    // --- Profile, Quiz, Books, Inquiries, Doubts ---

    fun saveStudentProfile(
        name: String,
        studentClass: Long,
        phone: String,
        board: String,
        hideFromLeaderboard: Boolean,
        dobLabel: String = ""
    ) {
        if (isGuest) {
            _statusBanner.value = "प्रोफ़ाइल सेव करने के लिए कृपया Google से साइन इन करें / Sign in with Google to save profile"
            return
        }
        viewModelScope.launch {
            val prof = studentProfile.value
            val result = repository.upsertStudentProfile(
                name = name.ifBlank { userDisplayName },
                studentClass = studentClass,
                phone = phone,
                board = board,
                hideFromLeaderboard = hideFromLeaderboard,
                studyGoals = effectiveGoals(),
                streakCount = prof?.streakCount ?: 0L,
                lastQuizDay = prof?.lastQuizDay ?: "",
                dobLabel = dobLabel.ifBlank { prof?.dobLabel ?: "" }
            )
            _statusBanner.value = result.fold(
                onSuccess = { "प्रोफ़ाइल सेव हो गया / Profile saved" },
                onFailure = { it.localizedMessage ?: "Failed to save profile" }
            )
        }
    }

    fun submitQuizAttempt(quiz: QuizItem, score: Long, correctCount: Long, wrongIndices: List<Long>, timeTakenSec: Long) {
        if (isGuest) return
        viewModelScope.launch {
            val prof = studentProfile.value
            val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val prevDay = prof?.lastQuizDay ?: ""
            val prevStreak = prof?.streakCount ?: 0L
            val newStreak = when {
                prevDay == todayKey -> prevStreak.coerceAtLeast(1L)
                else -> prevStreak + 1L
            }
            val result = repository.recordQuizAttempt(
                quiz = quiz,
                score = score,
                correctCount = correctCount,
                wrongQuestionIndices = wrongIndices,
                timeTakenSec = timeTakenSec,
                studentName = prof?.name?.ifBlank { userDisplayName } ?: userDisplayName.ifBlank { "Student" },
                studentClass = prof?.studentClass ?: quiz.studentClass,
                hideFromLeaderboard = prof?.hideFromLeaderboard ?: false,
                newStreak = newStreak,
                todayKey = todayKey
            )
            result.onFailure {
                _statusBanner.value = it.localizedMessage ?: "Could not sync quiz score"
            }
        }
    }

    fun downloadBook(book: BookItem) {
        if (!book.allowDownload || !configState.value.offlineDownloadEnabled) {
            _statusBanner.value = "एडमिन द्वारा इस किताब का डाउनलोड बंद है / Download disabled by Admin"
            return
        }
        viewModelScope.launch {
            val res = pdfManager.downloadBook(book.id, book.pdfUrl)
            res.onSuccess {
                if (!isGuest) repository.incrementBookDownloadCount(book.id)
            }.onFailure {
                _statusBanner.value = "Download error: ${it.localizedMessage}"
            }
        }
    }

    fun removeOfflineBook(bookId: String) {
        pdfManager.deleteOfflineBook(bookId)
    }

    fun onBookOpened(book: BookItem) {
        if (isGuest) return
        viewModelScope.launch {
            repository.incrementBookReadCount(book)
        }
    }

    fun addBookReadMinutes(bookId: String, minutes: Long) {
        if (isGuest || minutes <= 0L) return
        viewModelScope.launch {
            repository.addBookReadMinutes(bookId, minutes)
        }
    }

    fun saveBookProgress(bookId: String, lastPage: Long, totalPages: Long, bookmarks: List<Long>, notes: List<BookNote>) {
        if (isGuest) return
        viewModelScope.launch {
            repository.saveBookProgress(bookId, lastPage, totalPages, bookmarks, notes)
        }
    }

    fun submitInquiry(
        name: String,
        phone: String,
        studentClass: Long,
        message: String,
        extraAnswers: String = "",
        onSaved: () -> Unit
    ) {
        if (isGuest) {
            onSaved()
            _statusBanner.value = configState.value.inquirySuccessHi
            return
        }
        viewModelScope.launch {
            val res = repository.submitInquiry(name, phone, studentClass, message, extraAnswers)
            res.onSuccess {
                _statusBanner.value = if (language.value == AppLanguage.HINDI) {
                    configState.value.inquirySuccessHi
                } else {
                    configState.value.inquirySuccessEn
                }
                onSaved()
            }.onFailure {
                _statusBanner.value = it.localizedMessage ?: "Failed to submit inquiry"
            }
        }
    }

    fun submitDoubt(subject: String, questionText: String, onSaved: () -> Unit) {
        if (isGuest) {
            _statusBanner.value = "शंका भेजने के लिए कृपया Google से साइन इन करें / Sign in with Google"
            return
        }
        viewModelScope.launch {
            val prof = studentProfile.value
            val res = repository.submitDoubt(
                studentName = prof?.name?.ifBlank { userDisplayName } ?: userDisplayName.ifBlank { "Student" },
                studentClass = prof?.studentClass ?: 10L,
                subject = subject,
                questionText = questionText
            )
            res.onSuccess {
                _statusBanner.value = "शंका भेजी गई / Doubt submitted"
                onSaved()
            }.onFailure {
                _statusBanner.value = it.localizedMessage ?: "Failed to submit doubt"
            }
        }
    }

    fun generateReportCardPdfFile(
        context: Context,
        studentUid: String,
        studentName: String,
        studentClass: Long,
        board: String,
        batch: String,
        attendanceList: List<AttendanceRecord>,
        attemptsList: List<QuizAttempt>,
        feesList: List<FeeRecord>,
        onReady: (BookItem) -> Unit
    ) {
        viewModelScope.launch {
            val safeUid = studentUid.ifBlank { currentUserId }.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            val bookId = "report_card_$safeUid"
            val destFile = pdfManager.getLocalPdfFile(bookId)
            val res = ReportCardGenerator.generateReportCardPdf(
                context = context,
                destFile = destFile,
                config = configState.value,
                studentName = studentName,
                studentClass = studentClass,
                board = board,
                batch = batch,
                attendance = attendanceList,
                quizAttempts = attemptsList,
                feeRecords = feesList
            )
            res.onSuccess {
                onReady(
                    BookItem(
                        id = bookId,
                        titleHi = "$studentName — रिपोर्ट कार्ड PDF",
                        titleEn = "$studentName — Report Card PDF",
                        studentClass = studentClass,
                        subject = "Report Card",
                        pdfUrl = "local://$bookId.pdf",
                        allowDownload = false,
                        enableWatermark = false
                    )
                )
            }.onFailure {
                _statusBanner.value = "Report Card PDF Error: ${it.localizedMessage}"
            }
        }
    }

    // --- Hidden Admin Authentication & Lifecycle Security ---

    suspend fun getAdminLockoutRemainingSeconds(): Long = prefs.getLockoutRemainingSeconds()

    suspend fun attemptAdminLogin(username: String, password: String): AdminAuthResult {
        val cfg = liveConfigState.value
        val result = prefs.verifyAdminLogin(
            username = username,
            password = password,
            maxAttempts = cfg.maxFailedAttempts.toInt(),
            lockoutMinutes = cfg.lockoutMinutes
        )
        if (result is AdminAuthResult.Success) {
            val staff = myStaffAccount.value
            val role = when {
                isGuest -> "GUEST_LOCAL"
                staff != null && staff.active -> staff.role
                else -> "ADMIN"
            }
            val allowed = if (role == "ADMIN" || role == "GUEST_LOCAL") {
                setOf("A", "B", "C", "D", "E", "F", "G", "H", "I", "J")
            } else {
                staff?.allowedTabsCsv?.split(",")?.map { it.trim().uppercase() }?.filter { it.isNotBlank() }?.toSet()
                    ?: setOf("C", "E", "F", "G")
            }
            _activeAdminRole.value = role
            _activeAllowedTabs.value = allowed
            _adminUnlocked.value = true
            _mustChangeAdminCreds.value = result.mustChangeCredentials
            _pinGatePending.value = cfg.adminPinLockEnabled && prefs.hasAdminPin()
            resetAdminIdleTimer()
            if (isGuest) {
                _statusBanner.value = "Guest मोड: केवल लोकल पूर्वावलोकन उपलब्ध है। क्लाउड प्रकाशन हेतु Google से साइन इन करें।"
            } else if (!result.mustChangeCredentials && !_pinGatePending.value) {
                refreshAdminData()
            }
        }
        return result
    }

    fun verifyPinGate(pin: String, onError: (String) -> Unit) {
        viewModelScope.launch {
            if (prefs.verifyAdminPin(pin)) {
                _pinGatePending.value = false
                resetAdminIdleTimer()
                refreshAdminData()
            } else {
                onError("गलत PIN / Invalid PIN")
            }
        }
    }

    fun setAdminPinCode(pin: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val res = prefs.setAdminPin(pin)
            onResult(res)
        }
    }

    fun changeAdminCredentials(newUsername: String, newPassword: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val res = prefs.updateAdminCredentials(newUsername, newPassword)
            res.onSuccess {
                _mustChangeAdminCreds.value = false
                resetAdminIdleTimer()
                refreshAdminData()
                adminRepo.appendActivityLog(userEmail, _activeAdminRole.value, "Security", "Updated Admin credentials")
            }
            onResult(res)
        }
    }

    fun lockAdminPanel() {
        idleLogoutJob?.cancel()
        _adminUnlocked.value = false
        _mustChangeAdminCreds.value = false
        _pinGatePending.value = false
        _isPreviewMode.value = false
    }

    fun resetAdminIdleTimer() {
        if (!_adminUnlocked.value) return
        idleLogoutJob?.cancel()
        val timeoutMin = liveConfigState.value.adminIdleTimeoutMinutes.coerceIn(1L, 60L)
        idleLogoutJob = viewModelScope.launch {
            delay(timeoutMin * 60_000L)
            _adminUnlocked.value = false
            _isPreviewMode.value = false
            _statusBanner.value = "$timeoutMin मिनट निष्क्रियता के कारण एडमिन पैनल लॉक हो गया / Admin auto-locked"
        }
    }

    fun refreshAdminData() {
        if (!_adminUnlocked.value || isGuest) return
        resetAdminIdleTimer()
        viewModelScope.launch {
            repository.fetchAdminInquiries().onSuccess { _adminInquiries.value = it }
            repository.fetchAdminDoubts().onSuccess { _adminDoubts.value = it }
            repository.fetchAdminStudents().onSuccess { _adminStudents.value = it }
            repository.fetchAdminQuizReports().onSuccess { _adminQuizReports.value = it }
            repository.fetchAdminAttendance().onSuccess { _adminAttendance.value = it }
            adminRepo.fetchAdminFeeRecords().onSuccess { _adminFeeRecords.value = it }
            adminRepo.fetchStaffAccounts().onSuccess { _staffAccounts.value = it }
            adminRepo.fetchActivityLogs().onSuccess { _activityLogs.value = it }
            adminRepo.fetchConfigHistory().onSuccess { _configHistory.value = it }
        }
    }

    // --- Draft, Preview, Publish & Version History Actions ---

    fun updateDraftConfig(transform: (InstituteConfig) -> InstituteConfig) {
        resetAdminIdleTimer()
        _hasUnsavedDraftChanges.value = true
        _draftConfig.value = transform(_draftConfig.value)
    }

    fun setPreviewMode(enabled: Boolean) {
        resetAdminIdleTimer()
        _isPreviewMode.value = enabled
        if (enabled) {
            _statusBanner.value = "पूर्वावलोकन मोड चालू (Draft दिख रहा है) / Preview Mode Active"
        }
    }

    fun saveDraftToCloud(onDone: () -> Unit = {}) {
        if (isGuest) {
            _statusBanner.value = "Guest मोड में क्लाउड ड्राफ़्ट सेव नहीं हो सकता। कृपया Google से साइन इन करें।"
            return
        }
        viewModelScope.launch {
            resetAdminIdleTimer()
            val res = adminRepo.saveDraftConfig(_draftConfig.value)
            _statusBanner.value = res.fold(
                onSuccess = {
                    _hasUnsavedDraftChanges.value = false
                    onDone()
                    "ड्राफ़्ट क्लाउड में सेव हुआ / Draft saved"
                },
                onFailure = { it.localizedMessage ?: "Failed to save draft" }
            )
        }
    }

    fun publishDraftConfig(summary: String = "Published live customization", onDone: () -> Unit = {}) {
        if (isGuest) {
            _statusBanner.value = "Guest मोड में लाइव प्रकाशन संभव नहीं है। कृपया अधिकृत Google खाते से साइन इन करें।"
            return
        }
        viewModelScope.launch {
            resetAdminIdleTimer()
            val cfg = _draftConfig.value
            val res = adminRepo.publishConfig(
                config = cfg,
                summary = summary,
                actorEmail = userEmail.ifBlank { "admin" },
                actorRole = _activeAdminRole.value
            )
            if (res.isSuccess) {
                repository.saveInstituteConfig(cfg)
                prefs.cacheConfigJson(ConfigSerialization.toJson(cfg))
            }
            _statusBanner.value = res.fold(
                onSuccess = {
                    _hasUnsavedDraftChanges.value = false
                    _isPreviewMode.value = false
                    refreshAdminData()
                    onDone()
                    "बदलाव प्रकाशित हुए! सभी विद्यार्थियों तक लाइव सिंक हो गया / Published to all students ✓"
                },
                onFailure = { it.localizedMessage ?: "Publish failed (Admin role required in Firestore)" }
            )
        }
    }

    fun rollbackToSnapshot(snapshot: ConfigVersionSnapshot, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            val restored = ConfigSerialization.fromJson(snapshot.configJson, DefaultSeedData.defaultConfig)
            _draftConfig.value = restored
            _hasUnsavedDraftChanges.value = true
            publishDraftConfig("Undo / Rollback to: ${snapshot.summary}", onDone)
        }
    }

    fun resetDraftToDefaults(onDone: () -> Unit = {}) {
        resetAdminIdleTimer()
        _draftConfig.value = DefaultSeedData.defaultConfig
        _hasUnsavedDraftChanges.value = true
        _statusBanner.value = "मूल डिफ़ॉल्ट सेटिंग्स ड्राफ़्ट में लोड हुईं — लागू करने के लिए प्रकाशित करें दबाएँ।"
        onDone()
    }

    fun exportThemeJson(): String {
        val c = _draftConfig.value
        return JSONObject().apply {
            put("primaryColorHex", c.primaryColorHex)
            put("secondaryColorHex", c.secondaryColorHex)
            put("accentColorHex", c.accentColorHex)
            put("backgroundColorHex", c.backgroundColorHex)
            put("cardColorHex", c.cardColorHex)
            put("textColorHex", c.textColorHex)
            put("buttonColorHex", c.buttonColorHex)
            put("statusBarColorHex", c.statusBarColorHex)
            put("navBarColorHex", c.navBarColorHex)
            put("fontFamily", c.fontFamily)
            put("fontScaleMode", c.fontScaleMode)
            put("cornerRadiusDp", c.cornerRadiusDp)
            put("cardElevationDp", c.cardElevationDp)
            put("buttonStyle", c.buttonStyle)
            put("homeBgType", c.homeBgType)
            put("homeBgColor1Hex", c.homeBgColor1Hex)
            put("homeBgColor2Hex", c.homeBgColor2Hex)
        }.toString(2)
    }

    fun importThemeJson(jsonStr: String) {
        try {
            val o = JSONObject(jsonStr)
            updateDraftConfig { c ->
                c.copy(
                    primaryColorHex = o.optString("primaryColorHex", c.primaryColorHex),
                    secondaryColorHex = o.optString("secondaryColorHex", c.secondaryColorHex),
                    accentColorHex = o.optString("accentColorHex", c.accentColorHex),
                    backgroundColorHex = o.optString("backgroundColorHex", c.backgroundColorHex),
                    cardColorHex = o.optString("cardColorHex", c.cardColorHex),
                    textColorHex = o.optString("textColorHex", c.textColorHex),
                    buttonColorHex = o.optString("buttonColorHex", c.buttonColorHex),
                    statusBarColorHex = o.optString("statusBarColorHex", c.statusBarColorHex),
                    navBarColorHex = o.optString("navBarColorHex", c.navBarColorHex),
                    fontFamily = o.optString("fontFamily", c.fontFamily),
                    fontScaleMode = o.optString("fontScaleMode", c.fontScaleMode),
                    cornerRadiusDp = o.optLong("cornerRadiusDp", c.cornerRadiusDp),
                    cardElevationDp = o.optLong("cardElevationDp", c.cardElevationDp),
                    buttonStyle = o.optString("buttonStyle", c.buttonStyle),
                    homeBgType = o.optString("homeBgType", c.homeBgType),
                    homeBgColor1Hex = o.optString("homeBgColor1Hex", c.homeBgColor1Hex),
                    homeBgColor2Hex = o.optString("homeBgColor2Hex", c.homeBgColor2Hex)
                )
            }
            _statusBanner.value = "थीम JSON इम्पोर्ट हुई / Theme JSON imported into Draft"
        } catch (e: Exception) {
            _statusBanner.value = "Invalid Theme JSON: ${e.localizedMessage}"
        }
    }

    fun exportFullConfigJson(): String = ConfigSerialization.toJson(_draftConfig.value)

    fun importFullConfigJson(jsonStr: String) {
        try {
            val parsed = ConfigSerialization.fromJson(jsonStr, _draftConfig.value)
            _draftConfig.value = parsed
            _hasUnsavedDraftChanges.value = true
            _statusBanner.value = "पूरी ऐप सेटिंग JSON ड्राफ़्ट में लोड हुई / Config imported into Draft"
        } catch (e: Exception) {
            _statusBanner.value = "Import error: ${e.localizedMessage}"
        }
    }

    // --- Admin Actions (Content, Books, NCERT, Quizzes, Staff, Fees, Push) ---

    fun seedCloudDatabase() {
        if (isGuest) {
            _statusBanner.value = "Guest मोड में क्लाउड सिंक संभव नहीं है। कृपया Google से साइन इन करें।"
            return
        }
        viewModelScope.launch {
            resetAdminIdleTimer()
            val res = repository.seedInitialInstituteData()
            DefaultSeedData.defaultNcertLinks.forEach { adminRepo.saveNcertLink(it) }
            adminRepo.publishConfig(
                config = _draftConfig.value,
                summary = "Synced default institute data",
                actorEmail = userEmail,
                actorRole = _activeAdminRole.value
            )
            _statusBanner.value = res.fold(
                onSuccess = { "संस्था का डिफ़ॉल्ट डेटा क्लाउड में सेव हो गया / Default data synced to Firestore" },
                onFailure = { "Sync error (Signed in as $userEmail): ${it.localizedMessage}" }
            )
        }
    }

    fun saveConfig(config: InstituteConfig) {
        _draftConfig.value = config
        publishDraftConfig("Saved config settings")
    }

    fun uploadAdminImage(uri: Uri, folder: String, fileKey: String, onUploaded: (String) -> Unit) {
        if (isGuest) {
            _statusBanner.value = "Guest मोड में क्लाउड फोटो अपलोड संभव नहीं है। कृपया अधिकृत Google खाते से साइन इन करें।"
            return
        }
        viewModelScope.launch {
            resetAdminIdleTimer()
            val res = storageManager.uploadImage(uri, folder, fileKey)
            res.onSuccess { downloadUrl ->
                onUploaded(downloadUrl)
                _statusBanner.value = "फोटो क्लाउड पर अपलोड हो गई ✓ (अब सेव / प्रकाशित करें)"
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "फोटो क्लाउड अपलोड विफल"
            }
        }
    }

    fun uploadAdminPdfUrl(uri: Uri, fileKey: String, onUploaded: (UploadedPdfInfo) -> Unit) {
        if (isGuest) {
            _statusBanner.value = "Guest मोड में क्लाउड PDF अपलोड संभव नहीं है। कृपया अधिकृत Google खाते से साइन इन करें।"
            return
        }
        viewModelScope.launch {
            resetAdminIdleTimer()
            val res = storageManager.uploadPdf(uri, fileKey)
            res.onSuccess { info ->
                onUploaded(info)
                _statusBanner.value = "PDF क्लाउड पर अपलोड हो गई (${info.sizeLabel}) ✓"
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "PDF क्लाउड अपलोड विफल"
            }
        }
    }

    fun saveBookAdmin(book: BookItem, localPdfUri: Uri?, onDone: () -> Unit) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            var finalBook = book.copy(
                id = book.id.ifBlank { "book_${System.currentTimeMillis()}" },
                pdfUrl = pdfManager.normalizeDownloadUrl(book.pdfUrl)
            )
            if (localPdfUri != null) {
                val imported = pdfManager.importLocalPdfFromUri(finalBook.id, localPdfUri)
                if (imported.isFailure) {
                    _statusBanner.value = "PDF अमान्य या पढ़ने में विफल: ${imported.exceptionOrNull()?.localizedMessage}"
                    return@launch
                }
                if (isGuest) {
                    _statusBanner.value = "Guest मोड में क्लाउड PDF अपलोड संभव नहीं है। कृपया Google से साइन इन करें।"
                    return@launch
                }
                val uploaded = storageManager.uploadPdf(localPdfUri, finalBook.id)
                if (uploaded.isSuccess) {
                    val info = uploaded.getOrThrow()
                    finalBook = finalBook.copy(
                        pdfUrl = info.downloadUrl,
                        fileSizeLabel = info.sizeLabel,
                        fileSizeMb = info.sizeMb
                    )
                } else {
                    _statusBanner.value = uploaded.exceptionOrNull()?.localizedMessage ?: "PDF क्लाउड अपलोड विफल"
                    return@launch
                }
            }
            if (finalBook.pdfUrl.isBlank()) {
                _statusBanner.value = "कृपया फ़ोन से PDF चुनें या Google Drive / HTTPS लिंक दर्ज करें।"
                return@launch
            }
            val res = repository.saveBook(finalBook)
            _statusBanner.value = res.fold(
                onSuccess = {
                    viewModelScope.launch { adminRepo.appendActivityLog(userEmail, _activeAdminRole.value, "Library", "Saved book: ${finalBook.titleEn}") }
                    onDone()
                    "किताब क्लाउड पर सेव हुई ✓ — अब हर विद्यार्थी के फ़ोन में खुलेगी!"
                },
                onFailure = { it.localizedMessage ?: "Failed to save book" }
            )
        }
    }

    fun saveBatchBooksAdmin(uris: List<Uri>, studentClass: Long, subject: String, bookType: String, ncertOk: Boolean, onDone: () -> Unit) {
        if (isGuest) {
            _statusBanner.value = "Guest मोड में बैच क्लाउड अपलोड संभव नहीं है। कृपया Google से साइन इन करें।"
            return
        }
        viewModelScope.launch {
            resetAdminIdleTimer()
            var saved = 0
            var lastError: String? = null
            uris.forEachIndexed { idx, uri ->
                val bookId = "book_batch_${System.currentTimeMillis()}_$idx"
                val imported = pdfManager.importLocalPdfFromUri(bookId, uri)
                if (imported.isFailure) {
                    lastError = imported.exceptionOrNull()?.localizedMessage
                    return@forEachIndexed
                }
                val uploaded = storageManager.uploadPdf(uri, bookId)
                if (uploaded.isSuccess) {
                    val info = uploaded.getOrThrow()
                    val book = BookItem(
                        id = bookId,
                        titleHi = "$subject अध्याय ${idx + 1} (कक्षा $studentClass)",
                        titleEn = "$subject Chapter ${idx + 1} (Class $studentClass)",
                        studentClass = studentClass,
                        subject = subject,
                        bookType = bookType,
                        pdfUrl = info.downloadUrl,
                        fileSizeLabel = info.sizeLabel,
                        fileSizeMb = info.sizeMb,
                        ncertPermissionConfirmed = ncertOk
                    )
                    if (repository.saveBook(book).isSuccess) saved++
                } else {
                    lastError = uploaded.exceptionOrNull()?.localizedMessage
                }
            }
            _statusBanner.value = if (saved == uris.size) {
                "$saved/${uris.size} PDF क्लाउड पर अपलोड व प्रकाशित हुए ✓"
            } else {
                "$saved/${uris.size} PDF अपलोड हुए। ${lastError ?: ""}".trim()
            }
            onDone()
        }
    }

    fun moveBookStatusAdmin(book: BookItem, newStatus: String) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            repository.saveBook(book.copy(status = newStatus)).onFailure {
                _statusBanner.value = it.localizedMessage ?: "Failed to update book status"
            }
        }
    }

    fun deleteBookAdmin(bookId: String) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            repository.deleteBook(bookId).onFailure {
                _statusBanner.value = it.localizedMessage ?: "Failed to delete book"
            }
        }
    }

    fun saveNcertLinkAdmin(link: NcertOfficialLink, onDone: () -> Unit) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            val res = adminRepo.saveNcertLink(link)
            _statusBanner.value = res.fold(
                onSuccess = { onDone(); "आधिकारिक NCERT लिंक सेव हुआ / NCERT link saved" },
                onFailure = { it.localizedMessage ?: "Failed to save NCERT link" }
            )
        }
    }

    fun deleteNcertLinkAdmin(id: String) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            adminRepo.deleteNcertLink(id).onFailure {
                _statusBanner.value = it.localizedMessage ?: "Failed to delete NCERT link"
            }
        }
    }

    fun saveQuizAdmin(quiz: QuizItem, onDone: () -> Unit) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            val res = repository.saveQuiz(quiz)
            _statusBanner.value = res.fold(
                onSuccess = {
                    viewModelScope.launch { adminRepo.appendActivityLog(userEmail, _activeAdminRole.value, "Quiz", "Saved quiz: ${quiz.titleEn}") }
                    onDone()
                    "क्विज़ सेव हो गया / Quiz saved"
                },
                onFailure = { it.localizedMessage ?: "Failed to save quiz" }
            )
        }
    }

    fun duplicateQuizAdmin(quiz: QuizItem, onDone: () -> Unit = {}) {
        val copyQuiz = quiz.copy(
            id = "",
            titleHi = "${quiz.titleHi} (प्रतिलिपि)",
            titleEn = "${quiz.titleEn} (Copy)",
            dailyChallenge = false
        )
        saveQuizAdmin(copyQuiz, onDone)
    }

    fun generateAutoQuizFromBank(
        titleHi: String,
        titleEn: String,
        studentClass: Long,
        subject: String,
        questionCount: Int,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            val allQuizzes = ((quizzesState.value as? UiState.Success)?.data ?: DefaultSeedData.defaultQuizzes)
            val matching = allQuizzes.filter {
                subject.equals("All", ignoreCase = true) || it.subject.equals(subject, ignoreCase = true)
            }.flatMap { it.questions }
            val fallbackPool = allQuizzes.flatMap { it.questions }
            val picked = (matching.ifEmpty { fallbackPool }).shuffled().take(questionCount.coerceIn(1, 50))
            if (picked.isEmpty()) {
                _statusBanner.value = "Question bank empty"
                return@launch
            }
            val newQuiz = QuizItem(
                titleHi = titleHi.ifBlank { "$subject ऑटो-क्विज़ (कक्षा $studentClass)" },
                titleEn = titleEn.ifBlank { "$subject Auto Quiz (Class $studentClass)" },
                studentClass = studentClass,
                subject = if (subject == "All") "Mixed" else subject,
                durationMinutes = picked.size.toLong().coerceIn(5L, 60L),
                questions = picked
            )
            saveQuizAdmin(newQuiz, onDone)
        }
    }

    fun importQuizCsvAdmin(
        titleHi: String,
        titleEn: String,
        studentClass: Long,
        subject: String,
        difficulty: String,
        csvText: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            val questions = repository.parseQuizCsv(csvText)
            if (questions.isEmpty()) {
                _statusBanner.value = "CSV प्रारूप सही नहीं है / Invalid CSV rows"
                return@launch
            }
            val quiz = QuizItem(
                titleHi = titleHi.ifBlank { titleEn },
                titleEn = titleEn.ifBlank { titleHi },
                studentClass = studentClass,
                subject = subject,
                difficulty = difficulty,
                durationMinutes = (questions.size * 1L).coerceIn(5L, 60L),
                questions = questions
            )
            val res = repository.saveQuiz(quiz)
            _statusBanner.value = res.fold(
                onSuccess = { onDone(); "${questions.size} प्रश्न इम्पोर्ट हुए / Imported ${questions.size} questions" },
                onFailure = { it.localizedMessage ?: "Import failed" }
            )
        }
    }

    fun deleteQuizAdmin(quizId: String) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            repository.deleteQuiz(quizId).onFailure {
                _statusBanner.value = it.localizedMessage ?: "Failed to delete quiz"
            }
        }
    }

    fun saveNoticeAdmin(notice: Notice, onDone: () -> Unit) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            val res = repository.saveNotice(notice)
            _statusBanner.value = res.fold(
                onSuccess = { onDone(); "सूचना प्रकाशित हुई / Notice published" },
                onFailure = { it.localizedMessage ?: "Failed to publish notice" }
            )
        }
    }

    fun deleteNoticeAdmin(noticeId: String) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            repository.deleteNotice(noticeId).onFailure {
                _statusBanner.value = it.localizedMessage ?: "Failed to delete notice"
            }
        }
    }

    fun saveTeacherAdmin(teacher: Teacher, onDone: () -> Unit) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            val res = repository.saveTeacher(teacher)
            _statusBanner.value = res.fold(
                onSuccess = { onDone(); "शिक्षक जोड़े गए / Teacher saved" },
                onFailure = { it.localizedMessage ?: "Failed to save teacher" }
            )
        }
    }

    fun deleteTeacherAdmin(id: String) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            repository.deleteTeacher(id).onFailure {
                _statusBanner.value = it.localizedMessage ?: "Failed to delete teacher"
            }
        }
    }

    fun saveTopperAdmin(topper: Topper, onDone: () -> Unit) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            val res = repository.saveTopper(topper)
            _statusBanner.value = res.fold(
                onSuccess = { onDone(); "टॉपर जोड़े गए / Topper saved" },
                onFailure = { it.localizedMessage ?: "Failed to save topper" }
            )
        }
    }

    fun deleteTopperAdmin(id: String) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            repository.deleteTopper(id).onFailure {
                _statusBanner.value = it.localizedMessage ?: "Failed to delete topper"
            }
        }
    }

    fun saveGalleryAdmin(item: GalleryItem, onDone: () -> Unit) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            val res = repository.saveGalleryItem(item)
            _statusBanner.value = res.fold(
                onSuccess = { onDone(); "गैलरी आइटम जोड़ा गया / Gallery item saved" },
                onFailure = { it.localizedMessage ?: "Failed to save gallery" }
            )
        }
    }

    fun deleteGalleryAdmin(id: String) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            repository.deleteGalleryItem(id).onFailure {
                _statusBanner.value = it.localizedMessage ?: "Failed to delete gallery item"
            }
        }
    }

    fun saveQuoteAdmin(quote: QuoteItem, onDone: () -> Unit) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            val res = repository.saveQuote(quote)
            _statusBanner.value = res.fold(
                onSuccess = { onDone(); "प्रेरक विचार जोड़ा गया / Quote saved" },
                onFailure = { it.localizedMessage ?: "Failed to save quote" }
            )
        }
    }

    fun saveStudyMaterialAdmin(material: StudyMaterial, onDone: () -> Unit) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            val res = repository.saveStudyMaterial(material)
            _statusBanner.value = res.fold(
                onSuccess = { onDone(); "अध्ययन सामग्री सेव हुई / Study material saved" },
                onFailure = { it.localizedMessage ?: "Failed to save study material" }
            )
        }
    }

    fun markInquiryReadAdmin(inquiryId: String) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            repository.markInquiryRead(inquiryId)
                .onSuccess { refreshAdminData() }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to update inquiry" }
        }
    }

    fun replyDoubtAdmin(doubtId: String, reply: String) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            repository.replyToDoubt(doubtId, reply, userDisplayName.ifBlank { "STAMBH Faculty" })
                .onSuccess { refreshAdminData() }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to reply doubt" }
        }
    }

    fun recordAttendanceAdmin(record: AttendanceRecord, onDone: () -> Unit) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            val res = repository.saveAttendanceRecord(record)
            _statusBanner.value = res.fold(
                onSuccess = {
                    refreshAdminData()
                    onDone()
                    "उपस्थिति व अंक दर्ज हुए / Attendance & marks recorded"
                },
                onFailure = { it.localizedMessage ?: "Failed to save attendance" }
            )
        }
    }

    fun updateStudentControlAdmin(userId: String, approvalStatus: String, assignedBatch: String, forceLogout: Boolean) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            val res = adminRepo.updateStudentAdminControl(userId, approvalStatus, assignedBatch, forceLogout)
            _statusBanner.value = res.fold(
                onSuccess = {
                    refreshAdminData()
                    if (forceLogout) "रिमोट लॉगआउट लागू हुआ / Remote logout triggered"
                    else "विद्यार्थी विवरण अपडेट हुआ / Student updated"
                },
                onFailure = { it.localizedMessage ?: "Failed to update student" }
            )
        }
    }

    fun saveFeeRecordAdmin(record: FeeRecord, onDone: () -> Unit) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            val res = adminRepo.saveFeeRecord(record)
            _statusBanner.value = res.fold(
                onSuccess = {
                    refreshAdminData()
                    onDone()
                    "फीस रसीद सेव हुई / Fee record saved"
                },
                onFailure = { it.localizedMessage ?: "Failed to save fee record" }
            )
        }
    }

    fun sendTargetedNotificationAdmin(notif: TargetedNotification, onDone: () -> Unit) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            val res = adminRepo.sendTargetedNotification(notif)
            _statusBanner.value = res.fold(
                onSuccess = {
                    adminRepo.appendActivityLog(userEmail, _activeAdminRole.value, "Notification", "Sent notification: ${notif.titleEn} (${notif.targetScope})")
                    onDone()
                    "नोटिफिकेशन भेजा गया / Targeted notification dispatched"
                },
                onFailure = { it.localizedMessage ?: "Failed to send notification" }
            )
        }
    }

    fun saveStaffAccountAdmin(staff: StaffAccount, onDone: () -> Unit) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            val res = adminRepo.saveStaffAccount(staff)
            _statusBanner.value = res.fold(
                onSuccess = {
                    refreshAdminData()
                    onDone()
                    "स्टाफ़ खाता सेव हुआ / Staff account saved"
                },
                onFailure = { it.localizedMessage ?: "Failed to save staff account" }
            )
        }
    }

    fun deleteStaffAccountAdmin(id: String) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            adminRepo.deleteStaffAccount(id)
                .onSuccess { refreshAdminData() }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to delete staff" }
        }
    }

    fun exportStudentsCsv(): String = adminRepo.exportStudentsCsv(_adminStudents.value)
    fun exportQuizReportsCsv(): String = adminRepo.exportQuizReportsCsv(_adminQuizReports.value)
    fun exportAttendanceCsv(): String = adminRepo.exportAttendanceCsv(_adminAttendance.value)
    fun exportQuizQuestionsCsv(quiz: QuizItem): String = adminRepo.exportQuizQuestionsCsv(quiz)

    fun exportBackupJson(): String {
        resetAdminIdleTimer()
        val notices = (noticesState.value as? UiState.Success)?.data ?: emptyList()
        val books = (booksState.value as? UiState.Success)?.data ?: emptyList()
        val quizzes = (quizzesState.value as? UiState.Success)?.data ?: emptyList()
        return repository.exportBackupJson(
            config = configState.value,
            notices = notices,
            books = books,
            quizzes = quizzes,
            teachers = teachersState.value,
            quotes = quotesState.value
        )
    }

    fun restoreBackupJson(json: String) {
        viewModelScope.launch {
            resetAdminIdleTimer()
            val res = repository.restoreFromBackupJson(json)
            _statusBanner.value = res.fold(
                onSuccess = { count -> "$count आइटम सफलतापूर्वक रिस्टोर हुए / Restored $count items" },
                onFailure = { "Restore failed: ${it.localizedMessage}" }
            )
        }
    }
}
