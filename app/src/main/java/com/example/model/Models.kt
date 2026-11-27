package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage { HINDI, ENGLISH }

enum class ThemeMode { LIGHT, DARK, SYSTEM }

enum class BookType(val labelHi: String, val labelEn: String) {
    NCERT("NCERT किताब", "NCERT Book"),
    NOTES("नोट्स", "Notes"),
    QUESTION_BANK("प्रश्न बैंक", "Question Bank"),
    PREVIOUS_YEAR("पिछले वर्ष के प्रश्न", "Previous Year")
}

enum class QuizDifficulty(val labelHi: String, val labelEn: String) {
    EASY("आसान", "Easy"),
    MEDIUM("मध्यम", "Medium"),
    HARD("कठिन", "Hard")
}

enum class StudyMaterialType(val labelHi: String, val labelEn: String) {
    FORMULA_SHEET("महत्वपूर्ण सूत्र", "Formula Sheet"),
    TIMETABLE("समय-सारिणी", "Timetable"),
    HOMEWORK("होमवर्क / असाइनमेंट", "Homework / Assignment"),
    PREVIOUS_PAPER("पिछले प्रश्न-पत्र", "Previous Paper")
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class InstituteConfig(
    @DocumentId val id: String = "live",
    // A. Branding, Logos, Splash, Colors, Typography, Shapes, Background
    val instituteName: String = "STAMBH CLASSES",
    val establishedYear: String = "Estd-2017",
    val taglineHi: String = "रटें नहीं—समझें, आगे बढ़ें।",
    val taglineEn: String = "Learn with understanding. Move forward with confidence.",
    val splashLogoUrl: String = "",
    val headerLogoUrl: String = "",
    val loginLogoUrl: String = "",
    val reportCardLogoUrl: String = "",
    val watermarkLogoUrl: String = "",
    val splashMessageHi: String = "रटें नहीं—समझें, आगे बढ़ें।",
    val splashMessageEn: String = "Learn with understanding. Move forward with confidence.",
    val splashDurationMs: Long = 900L,
    val splashAnimation: String = "SCALE",
    val primaryColorHex: String = "#0E4DA4",
    val secondaryColorHex: String = "#00796B",
    val accentColorHex: String = "#E65100",
    val backgroundColorHex: String = "",
    val cardColorHex: String = "",
    val textColorHex: String = "",
    val buttonColorHex: String = "",
    val statusBarColorHex: String = "",
    val navBarColorHex: String = "",
    val fontFamily: String = "NOTO_DEVANAGARI",
    val fontScaleMode: String = "NORMAL",
    val cornerRadiusDp: Long = 16L,
    val cardElevationDp: Long = 2L,
    val buttonStyle: String = "FILLED",
    val defaultThemeMode: String = "SYSTEM",
    val showThemeToggleToStudent: Boolean = true,
    val homeBgType: String = "DEFAULT", // DEFAULT, SOLID, GRADIENT, IMAGE
    val homeBgColor1Hex: String = "#0E4DA4",
    val homeBgColor2Hex: String = "#00796B",
    val homeBgImageUrl: String = "",

    // B. Navigation, Drawer, Home Layout, Carousel, FAB, Popup, Marquee
    val navTabs: List<NavTabConfig> = emptyList(),
    val drawerEnabled: Boolean = true,
    val drawerItemsCsv: String = "about,inquiry,toppers,doubts,attendance,materials,fees,custom",
    val homeBlocks: List<HomeBlockConfig> = emptyList(),
    val bannerSlides: List<BannerSlide> = emptyList(),
    val fabEnabled: Boolean = true,
    val fabMode: String = "WHATSAPP", // WHATSAPP, CALL, BOTH
    val fabPosition: String = "END", // END, START
    val fabColorHex: String = "#E65100",
    val popupEnabled: Boolean = false,
    val popupTitleHi: String = "नया बैच प्रारंभ!",
    val popupTitleEn: String = "New Batch Starting!",
    val popupBodyHi: String = "STAMBH CLASSES, New Area Goh में कक्षा 7–12 का नया बैच 09/03/2026 से शुरू हो रहा है।",
    val popupBodyEn: String = "New batch for Classes 7–12 starting 09/03/2026 at STAMBH CLASSES, New Area Goh.",
    val popupImageUrl: String = "",
    val popupBtnTextHi: String = "पूछताछ करें",
    val popupBtnTextEn: String = "Inquire Now",
    val popupActionUrl: String = "route://inquiry",
    val popupMaxShows: Long = 2L,
    val popupExpiresMillis: Long = 0L,
    val marqueeEnabled: Boolean = true,
    val marqueeTextHi: String = "📢 नया बैच 09/03/2026 से शुरू • केवल New Area, Goh में • कोई अन्य शाखा नहीं • संपर्क: +91 92102 11249",
    val marqueeTextEn: String = "📢 New Batch starts 09/03/2026 • Only at New Area, Goh • No other branch • Call: +91 92102 11249",

    // C. Content, Batches, Fees, Holidays, FAQs, Testimonials, Custom Pages/Buttons, Legal
    val customLabels: Map<String, String> = emptyMap(),
    val aboutHi: String = "STAMBH CLASSES (स्थापना 2017), न्यू एरिया गोह, बिहार में कक्षा 7 से 12 (BSEB एवं CBSE) के विद्यार्थियों को अवधारणात्मक समझ और परीक्षा सफलता के लिए समर्पित संस्थान है।",
    val aboutEn: String = "STAMBH CLASSES (Estd-2017), New Area, Goh, Bihar is dedicated to conceptual clarity and board excellence for Classes 7–12 (BSEB & CBSE).",
    val classesRangeText: String = "7 से 12 (BSEB & CBSE)",
    val subjectsCsv: String = "Mathematics,Science,Physics,Chemistry,Biology,Social Science,Hindi,English",
    val newBatchDate: String = "09/03/2026",
    val batch1Time: String = "07:00 AM – 11:00 AM",
    val batch2Time: String = "10:00 AM से (समाप्ति का समय संस्था से पूछें)",
    val batches: List<BatchInfo> = emptyList(),
    val feeInfoHi: String = "फीस की जानकारी के लिए संपर्क करें",
    val feeInfoEn: String = "Contact institute for fee details",
    val showContactForFeeOnly: Boolean = true,
    val feeTable: List<FeeRow> = emptyList(),
    val holidays: List<HolidayItem> = emptyList(),
    val faqs: List<FaqItem> = emptyList(),
    val testimonials: List<TestimonialItem> = emptyList(),
    val customPages: List<CustomPage> = emptyList(),
    val customButtons: List<CustomActionCard> = emptyList(),
    val privacyPolicyHi: String = "STAMBH CLASSES विद्यार्थी के नाम, कक्षा, फोन नंबर और क्विज़ स्कोर का उपयोग केवल शैक्षणिक प्रगति और संस्थान संवाद के लिए करता है। डेटा सुरक्षित रखा जाता है और किसी तीसरे पक्ष को नहीं बेचा जाता।",
    val privacyPolicyEn: String = "STAMBH CLASSES uses student name, class, phone, and quiz progress strictly for academic tracking and institute communication. Data is never sold to third parties.",
    val termsHi: String = "यह ऐप केवल STAMBH CLASSES, New Area, Goh के विद्यार्थियों के शैक्षणिक उपयोग हेतु है। शिक्षक सामग्री को व्यावसायिक रूप से पुनः वितरित करना वर्जित है।",
    val termsEn: String = "This app is exclusively for STAMBH CLASSES, New Area, Goh students. Commercial redistribution of teacher material is prohibited.",
    val aboutAppHi: String = "STAMBH CLASSES आधिकारिक स्टडी एवं टेस्ट ऐप • न्यू एरिया, गोह (बिहार) • स्थापना 2017",
    val aboutAppEn: String = "STAMBH CLASSES Official Study & Test App • New Area, Goh (Bihar) • Estd-2017",

    // D. Contact, Social Links, Maps & Dynamic Inquiry Form
    val address: String = "Block Colony Road, New Area, Goh, Bihar 824203, India",
    val latitude: Double = 24.9812101,
    val longitude: Double = 84.6580840,
    val mapsUrl: String = "https://goo.gl/maps/xtNNhWDVaj5vq6UT9",
    val mapZoom: Long = 16L,
    val showDirectionsBtn: Boolean = true,
    val primaryPhone: String = "+91 92102 11249",
    val primaryName: String = "Dinkar Sir (Director)",
    val secondaryPhone: String = "+91 88094 58111",
    val secondaryName: String = "Sujeet Sir",
    val tertiaryPhone: String = "+91 96937 68226",
    val instituteEmail: String = "anamolsir7061@gmail.com",
    val contacts: List<ContactPerson> = emptyList(),
    val youtubeUrl: String = "",
    val instagramUrl: String = "",
    val facebookUrl: String = "",
    val telegramUrl: String = "",
    val whatsappChannelUrl: String = "",
    val websiteUrl: String = "",
    val openingHoursHi: String = "सोमवार – शनिवार: सुबह 06:30 AM – शाम 05:00 PM",
    val openingHoursEn: String = "Mon – Sat: 06:30 AM – 05:00 PM",
    val temporaryClosedNoticeHi: String = "",
    val temporaryClosedNoticeEn: String = "",
    val inquiryWhatsappPhone: String = "+91 92102 11249",
    val inquiryExtraFieldsCsv: String = "अभिभावक का नाम,पिछली कक्षा",
    val inquirySuccessHi: String = "आपकी प्रवेश पूछताछ सफलतापूर्वक सेव हो गई है!",
    val inquirySuccessEn: String = "Your admission inquiry has been submitted!",
    val trustLineHi: String = "STAMBH CLASSES के नाम से कोई दूसरी शाखा नहीं है। केवल New Area, Goh centre हमारा है।",
    val trustLineEn: String = "There is no other branch of STAMBH CLASSES. Only New Area, Goh centre is ours.",

    // E. Exam Countdown & Library Categories/Quota
    val examTargetTitleHi: String = "बोर्ड एवं वार्षिक परीक्षा 2027",
    val examTargetTitleEn: String = "Board & Annual Exam 2027",
    val examDateMillis: Long = 1802649600000L,
    val customBookCategoriesCsv: String = "NCERT,NOTES,QUESTION_BANK,PREVIOUS_YEAR",
    val customClassesCsv: String = "7,8,9,10,11,12",
    val storageQuotaMb: Long = 1024L,

    // G. Student Registration & Birthday Automation
    val registrationFieldsCsv: String = "नाम,मोबाइल,कक्षा,बोर्ड,जन्मतिथि",
    val requireStudentApproval: Boolean = false,
    val autoBirthdayWishEnabled: Boolean = true,
    val birthdayWishTemplateHi: String = "जन्मदिन की हार्दिक शुभकामनाएँ! STAMBH CLASSES आपके उज्ज्वल भविष्य की कामना करता है।",
    val birthdayWishTemplateEn: String = "Happy Birthday! STAMBH CLASSES wishes you bright success ahead.",

    // H. Feature Toggles & Guest Mode
    val libraryEnabled: Boolean = true,
    val quizEnabled: Boolean = true,
    val noticesEnabled: Boolean = true,
    val teachersEnabled: Boolean = true,
    val faqEnabled: Boolean = true,
    val quotesEnabled: Boolean = true,
    val calculatorEnabled: Boolean = true,
    val countdownEnabled: Boolean = true,
    val galleryEnabled: Boolean = true,
    val toppersEnabled: Boolean = true,
    val attendanceEnabled: Boolean = true,
    val homeworkEnabled: Boolean = true,
    val doubtsEnabled: Boolean = true,
    val feesEnabled: Boolean = true,
    val offlineDownloadEnabled: Boolean = true,
    val shareAppEnabled: Boolean = true,
    val rateAppEnabled: Boolean = true,
    val languageToggleEnabled: Boolean = true,
    val allowGuestMode: Boolean = true,

    // I. Security, Devices, Maintenance & Force Update
    val adminIdleTimeoutMinutes: Long = 10L,
    val maxFailedAttempts: Long = 5L,
    val lockoutMinutes: Long = 3L,
    val adminPinLockEnabled: Boolean = false,
    val maxDevicesPerStudent: Long = 2L,
    val maintenanceMode: Boolean = false,
    val maintenanceMessageHi: String = "ऐप अभी अपडेट हो रहा है। कृपया कुछ देर बाद प्रयास करें।",
    val maintenanceMessageEn: String = "App is currently under maintenance. Please check back shortly.",
    val minAppVersionCode: Long = 1L,
    val forceUpdateMessageHi: String = "नया संस्करण उपलब्ध है। कृपया ऐप अपडेट करें।",
    val forceUpdateMessageEn: String = "A newer version is required. Please update the app.",

    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Notice(
    @DocumentId val id: String = "",
    val instituteId: String = "stambh_goh",
    val titleHi: String = "",
    val titleEn: String = "",
    val bodyHi: String = "",
    val bodyEn: String = "",
    val category: String = "GENERAL",
    val targetClass: String = "ALL",
    val pinned: Boolean = false,
    val expiresAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BookItem(
    @DocumentId val id: String = "",
    val instituteId: String = "stambh_goh",
    val titleHi: String = "",
    val titleEn: String = "",
    val studentClass: Long = 10L,
    val subject: String = "Mathematics",
    val chapter: String = "",
    val authorSource: String = "STAMBH Faculty",
    val bookType: String = "NOTES",
    val bookLanguage: String = "Hindi & English",
    val board: String = "BSEB & CBSE",
    val tagsCsv: String = "",
    val pdfUrl: String = "",
    val mediaType: String = "PDF", // PDF, VIDEO, AUDIO
    val mediaUrl: String = "",
    val coverUrl: String = "",
    val descriptionHi: String = "",
    val descriptionEn: String = "",
    val allowRead: Boolean = true,
    val allowDownload: Boolean = true,
    val visibilityScope: String = "ALL", // ALL, CLASS, BATCH, PASSCODE, SELECTED_STUDENTS
    val accessPasscode: String = "",
    val allowedBatch: String = "",
    val allowedStudentUids: List<String> = emptyList(),
    val status: String = "PUBLISHED", // PUBLISHED, DRAFT, TRASH
    val publishAtMillis: Long = 0L,
    val expiresAtMillis: Long = 0L,
    val enableWatermark: Boolean = true,
    val blockScreenshots: Boolean = false,
    val blockCopy: Boolean = false,
    val pinned: Boolean = false,
    val newBadge: Boolean = false,
    val orderIndex: Long = 0L,
    val versionNumber: Long = 1L,
    val linkedQuizId: String = "",
    val readCount: Long = 0L,
    val downloadCount: Long = 0L,
    val totalReadMinutes: Long = 0L,
    val fileSizeMb: Double = 0.0,
    val fileSizeLabel: String = "",
    val ncertPermissionConfirmed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizQuestion(
    val questionHi: String = "",
    val questionEn: String = "",
    val optionsHi: List<String> = emptyList(),
    val optionsEn: List<String> = emptyList(),
    val correctIndex: Long = 0L,
    val correctIndices: List<Long> = emptyList(),
    val multiSelect: Boolean = false,
    val difficulty: String = "MEDIUM",
    val explanationHi: String = "",
    val explanationEn: String = "",
    val imageUrl: String = ""
)

@Keep
@IgnoreExtraProperties
data class QuizItem(
    @DocumentId val id: String = "",
    val instituteId: String = "stambh_goh",
    val titleHi: String = "",
    val titleEn: String = "",
    val studentClass: Long = 10L,
    val subject: String = "Mathematics",
    val chapter: String = "",
    val difficulty: String = "MEDIUM",
    val durationMinutes: Long = 10L,
    val perQuestionSeconds: Long = 0L,
    val marksPerCorrect: Long = 1L,
    val negativeMarks: Double = 0.0,
    val shuffleQuestions: Boolean = true,
    val shuffleOptions: Boolean = true,
    val maxAttempts: Long = 0L, // 0 = unlimited
    val passMarksPercent: Long = 33L,
    val startAtMillis: Long = 0L,
    val endAtMillis: Long = 0L,
    val liveTest: Boolean = false,
    val targetBatch: String = "ALL",
    val showResultImmediately: Boolean = true,
    val showCorrectAnswers: Boolean = true,
    val leaderboardEnabled: Boolean = true,
    val certificateEnabled: Boolean = true,
    val linkedBookId: String = "",
    val dailyChallenge: Boolean = false,
    val questions: List<QuizQuestion> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Teacher(
    @DocumentId val id: String = "",
    val instituteId: String = "stambh_goh",
    val name: String = "",
    val roleHi: String = "",
    val roleEn: String = "",
    val subjectsHi: String = "",
    val subjectsEn: String = "",
    val qualification: String = "",
    val experienceYears: String = "",
    val bioHi: String = "",
    val bioEn: String = "",
    val phone: String = "",
    val showPhoneToStudents: Boolean = true,
    val photoUrl: String = "",
    val orderIndex: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Topper(
    @DocumentId val id: String = "",
    val instituteId: String = "stambh_goh",
    val studentName: String = "",
    val studentClass: Long = 10L,
    val board: String = "BSEB",
    val percentage: String = "",
    val year: String = "2026",
    val rankTitleHi: String = "",
    val rankTitleEn: String = "",
    val studentConsentVerified: Boolean = true,
    val photoUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GalleryItem(
    @DocumentId val id: String = "",
    val instituteId: String = "stambh_goh",
    val titleHi: String = "",
    val titleEn: String = "",
    val category: String = "Classroom",
    val mediaType: String = "PHOTO", // PHOTO, VIDEO, YOUTUBE
    val imageUrl: String = "",
    val videoUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuoteItem(
    @DocumentId val id: String = "",
    val instituteId: String = "stambh_goh",
    val textHi: String = "",
    val textEn: String = "",
    val author: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyMaterial(
    @DocumentId val id: String = "",
    val instituteId: String = "stambh_goh",
    val titleHi: String = "",
    val titleEn: String = "",
    val materialType: String = "FORMULA_SHEET",
    val studentClass: Long = 10L,
    val subject: String = "Mathematics",
    val contentHi: String = "",
    val contentEn: String = "",
    val pdfUrl: String = "",
    val dueDateLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyGoal(
    val id: String = "",
    val title: String = "",
    val done: Boolean = false
)

@Keep
@IgnoreExtraProperties
data class StudentProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val studentClass: Long = 10L,
    val phone: String = "",
    val board: String = "BSEB",
    val assignedBatch: String = "Morning 7 AM",
    val approvalStatus: String = "APPROVED", // APPROVED, PENDING, REJECTED
    val dobLabel: String = "", // DD/MM
    val sessionEpoch: Long = 1L,
    val deviceIds: List<String> = emptyList(),
    val studyGoals: List<Map<String, Any>> = emptyList(),
    val streakCount: Long = 0L,
    val lastQuizDay: String = "",
    val hideFromLeaderboard: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val quizId: String = "",
    val quizTitle: String = "",
    val subject: String = "",
    val studentClass: Long = 10L,
    val score: Long = 0L,
    val totalQuestions: Long = 0L,
    val correctCount: Long = 0L,
    val wrongQuestionIndices: List<Long> = emptyList(),
    val timeTakenSec: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BookNote(
    val page: Long = 0L,
    val text: String = "",
    val highlightColor: String = "YELLOW"
)

@Keep
@IgnoreExtraProperties
data class BookProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val bookId: String = "",
    val lastPage: Long = 0L,
    val totalPages: Long = 0L,
    val bookmarkedPages: List<Long> = emptyList(),
    val notes: List<Map<String, Any>> = emptyList(),
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val instituteId: String = "stambh_goh",
    val userId: String = "",
    val displayName: String = "",
    val studentClass: Long = 10L,
    val totalScore: Long = 0L,
    val quizzesTaken: Long = 0L,
    val streakCount: Long = 0L,
    val hidden: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Inquiry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val phone: String = "",
    val studentClass: Long = 10L,
    val message: String = "",
    val extraAnswers: String = "",
    val readMarked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Doubt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val studentClass: Long = 10L,
    val subject: String = "",
    val questionText: String = "",
    val replyText: String = "",
    val repliedBy: String = "",
    val readMarked: Boolean = false,
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AttendanceRecord(
    @DocumentId val id: String = "",
    val instituteId: String = "stambh_goh",
    val studentUserId: String = "",
    val studentName: String = "",
    val studentClass: Long = 10L,
    val dateLabel: String = "",
    val present: Boolean = true,
    val remarks: String = "",
    val testTitle: String = "",
    val marksObtained: Long = 0L,
    val maxMarks: Long = 100L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizReport(
    @DocumentId val id: String = "",
    val instituteId: String = "stambh_goh",
    val userId: String = "",
    val studentName: String = "",
    val quizId: String = "",
    val quizTitle: String = "",
    val subject: String = "",
    val score: Long = 0L,
    val totalQuestions: Long = 0L,
    val wrongQuestionIndices: List<Long> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)
