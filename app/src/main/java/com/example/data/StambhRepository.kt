package com.example.data

import android.content.Context
import com.example.R
import com.example.model.*
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

class StambhRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )


    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun <T> Flow<T>.handleSnapshotError(path: String): Flow<T> = catch { error ->
        val fsErr = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        val toLog = fsErr ?: (error as? Exception)
        if (toLog != null && auth.currentUser != null) {
            handleFirestoreError(toLog, OperationType.LIST, path)
        }
        throw error
    }

    // --- Real-time Institute Streams (Filtered by instituteId matching firestore.rules) ---

    fun observeInstituteConfig(): Flow<InstituteConfig> =
        db.collection("institute_config").document(CONFIG_DOC)
            .snapshots()
            .map { snap ->
                snap.toObject(InstituteConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: DefaultSeedData.defaultConfig
            }
            .handleSnapshotError("institute_config/main")

    fun observeNotices(): Flow<List<Notice>> =
        db.collection("notices")
            .whereEqualTo("instituteId", INSTITUTE_ID)
            .snapshots()
            .map { snap ->
                val list = snap.toObjects(Notice::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                val now = System.currentTimeMillis()
                (if (list.isEmpty()) DefaultSeedData.defaultNotices else list)
                    .filter { it.expiresAtMillis == 0L || it.expiresAtMillis > now }
                    .sortedWith(compareByDescending<Notice> { it.pinned }.thenByDescending { it.createdAt?.seconds ?: 0L })
            }
            .handleSnapshotError("notices")

    fun observeAllNoticesAdmin(): Flow<List<Notice>> =
        db.collection("notices")
            .whereEqualTo("instituteId", INSTITUTE_ID)
            .snapshots()
            .map { snap ->
                val list = snap.toObjects(Notice::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                (if (list.isEmpty()) DefaultSeedData.defaultNotices else list)
                    .sortedWith(compareByDescending<Notice> { it.pinned }.thenByDescending { it.createdAt?.seconds ?: 0L })
            }
            .handleSnapshotError("notices")

    fun observeBooks(): Flow<List<BookItem>> =
        db.collection("books")
            .whereEqualTo("instituteId", INSTITUTE_ID)
            .snapshots()
            .map { snap ->
                val list = snap.toObjects(BookItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                (if (list.isEmpty()) DefaultSeedData.defaultBooks else list)
                    .sortedWith(compareByDescending<BookItem> { it.pinned }.thenBy { it.studentClass })
            }
            .handleSnapshotError("books")

    fun observeQuizzes(): Flow<List<QuizItem>> =
        db.collection("quizzes")
            .whereEqualTo("instituteId", INSTITUTE_ID)
            .snapshots()
            .map { snap ->
                val list = snap.toObjects(QuizItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                (if (list.isEmpty()) DefaultSeedData.defaultQuizzes else list)
                    .sortedWith(compareByDescending<QuizItem> { it.dailyChallenge }.thenBy { it.studentClass })
            }
            .handleSnapshotError("quizzes")

    fun observeTeachers(): Flow<List<Teacher>> =
        db.collection("teachers")
            .whereEqualTo("instituteId", INSTITUTE_ID)
            .snapshots()
            .map { snap ->
                val list = snap.toObjects(Teacher::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                (if (list.isEmpty()) DefaultSeedData.defaultTeachers else list).sortedBy { it.orderIndex }
            }
            .handleSnapshotError("teachers")

    fun observeToppers(): Flow<List<Topper>> =
        db.collection("toppers")
            .whereEqualTo("instituteId", INSTITUTE_ID)
            .snapshots()
            .map { snap ->
                val list = snap.toObjects(Topper::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (list.isEmpty()) DefaultSeedData.defaultToppers else list
            }
            .handleSnapshotError("toppers")

    fun observeGallery(): Flow<List<GalleryItem>> =
        db.collection("gallery")
            .whereEqualTo("instituteId", INSTITUTE_ID)
            .snapshots()
            .map { snap ->
                val list = snap.toObjects(GalleryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (list.isEmpty()) DefaultSeedData.defaultGallery else list
            }
            .handleSnapshotError("gallery")

    fun observeQuotes(): Flow<List<QuoteItem>> =
        db.collection("quotes")
            .whereEqualTo("instituteId", INSTITUTE_ID)
            .snapshots()
            .map { snap ->
                val list = snap.toObjects(QuoteItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (list.isEmpty()) DefaultSeedData.defaultQuotes else list
            }
            .handleSnapshotError("quotes")

    fun observeStudyMaterials(): Flow<List<StudyMaterial>> =
        db.collection("study_materials")
            .whereEqualTo("instituteId", INSTITUTE_ID)
            .snapshots()
            .map { snap ->
                val list = snap.toObjects(StudyMaterial::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (list.isEmpty()) DefaultSeedData.defaultStudyMaterials else list
            }
            .handleSnapshotError("study_materials")

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> =
        db.collection("leaderboard")
            .whereEqualTo("instituteId", INSTITUTE_ID)
            .snapshots()
            .map { snap ->
                snap.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.totalScore }
            }
            .handleSnapshotError("leaderboard")

    // --- User-Scoped Streams ---

    fun observeStudentProfile(userId: String): Flow<StudentProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(StudentProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else null
            }
            .handleSnapshotError("users/$userId")

    fun observeQuizAttempts(userId: String): Flow<List<QuizAttempt>> =
        db.collection("users").document(userId).collection("quiz_attempts")
            .snapshots()
            .map { snap ->
                snap.toObjects(QuizAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .handleSnapshotError("users/$userId/quiz_attempts")

    fun observeBookProgress(userId: String): Flow<Map<String, BookProgress>> =
        db.collection("users").document(userId).collection("book_progress")
            .snapshots()
            .map { snap ->
                snap.toObjects(BookProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .associateBy { it.bookId }
            }
            .handleSnapshotError("users/$userId/book_progress")

    fun observeMyInquiries(userId: String): Flow<List<Inquiry>> =
        db.collection("inquiries")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(Inquiry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .handleSnapshotError("inquiries")

    fun observeMyDoubts(userId: String): Flow<List<Doubt>> =
        db.collection("doubts")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(Doubt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .handleSnapshotError("doubts")

    fun observeMyAttendance(userId: String): Flow<List<AttendanceRecord>> =
        db.collection("attendance")
            .whereEqualTo("studentUserId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(AttendanceRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .handleSnapshotError("attendance")

    // --- Admin-Only Queries (called only after Admin Panel unlocks) ---

    suspend fun fetchAdminInquiries(): Result<List<Inquiry>> = safeCall(OperationType.LIST, "inquiries") {
        db.collection("inquiries").get().await()
            .toObjects(Inquiry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
    }

    suspend fun fetchAdminDoubts(): Result<List<Doubt>> = safeCall(OperationType.LIST, "doubts") {
        db.collection("doubts").get().await()
            .toObjects(Doubt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
    }

    suspend fun fetchAdminStudents(): Result<List<StudentProfile>> = safeCall(OperationType.LIST, "users") {
        db.collection("users").get().await()
            .toObjects(StudentProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
    }

    suspend fun fetchAdminQuizReports(): Result<List<QuizReport>> = safeCall(OperationType.LIST, "quiz_reports") {
        db.collection("quiz_reports").get().await()
            .toObjects(QuizReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
    }

    suspend fun fetchAdminAttendance(): Result<List<AttendanceRecord>> = safeCall(OperationType.LIST, "attendance") {
        db.collection("attendance").get().await()
            .toObjects(AttendanceRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
    }

    // --- Student Mutations ---

    suspend fun upsertStudentProfile(
        name: String,
        studentClass: Long,
        phone: String,
        board: String,
        hideFromLeaderboard: Boolean,
        studyGoals: List<StudyGoal>,
        streakCount: Long,
        lastQuizDay: String,
        dobLabel: String = ""
    ): Result<Unit> {
        val uid = requireUserId()
        val path = "users/$uid"
        return safeCall(OperationType.WRITE, path) {
            val existing = db.document(path).get().await()
            val goalsMapList = studyGoals.take(30).map { g ->
                mapOf("id" to g.id, "title" to g.title, "done" to g.done)
            }
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "name" to name.trim().take(100).ifBlank {
                        auth.currentUser?.displayName?.trim()?.takeIf { it.isNotBlank() } ?: "Student"
                    },
                    "studentClass" to studentClass.coerceIn(7L, 12L),
                    "phone" to phone.trim().take(20),
                    "board" to board.trim().take(30).ifBlank { "BSEB" },
                    "dobLabel" to dobLabel.trim().take(16),
                    "assignedBatch" to "Morning 7 AM",
                    "approvalStatus" to "APPROVED",
                    "sessionEpoch" to 1L,
                    "studyGoals" to goalsMapList,
                    "streakCount" to streakCount.coerceAtLeast(0L),
                    "lastQuizDay" to lastQuizDay.take(20),
                    "hideFromLeaderboard" to hideFromLeaderboard,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                db.document(path).set(payload).await()
            } else {
                val updatePayload = mutableMapOf<String, Any>(
                    "name" to name.trim().take(100).ifBlank { "Student" },
                    "studentClass" to studentClass.coerceIn(7L, 12L),
                    "phone" to phone.trim().take(20),
                    "board" to board.trim().take(30).ifBlank { "BSEB" },
                    "studyGoals" to goalsMapList,
                    "streakCount" to streakCount.coerceAtLeast(0L),
                    "lastQuizDay" to lastQuizDay.take(20),
                    "hideFromLeaderboard" to hideFromLeaderboard,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (dobLabel.isNotBlank()) updatePayload["dobLabel"] = dobLabel.trim().take(16)
                db.document(path).update(updatePayload).await()
            }
            // Update non-PII leaderboard entry
            val lbDoc = db.collection("leaderboard").document(uid)
            val existingLb = lbDoc.get().await()
            val prevScore = existingLb.getLong("totalScore") ?: 0L
            val prevTaken = existingLb.getLong("quizzesTaken") ?: 0L
            lbDoc.set(
                mapOf(
                    "instituteId" to INSTITUTE_ID,
                    "userId" to uid,
                    "displayName" to if (hideFromLeaderboard) "Hidden Student" else name.trim().take(60).ifBlank { "Student" },
                    "studentClass" to studentClass.coerceIn(7L, 12L),
                    "totalScore" to prevScore,
                    "quizzesTaken" to prevTaken,
                    "streakCount" to streakCount.coerceAtLeast(0L),
                    "hidden" to hideFromLeaderboard,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun recordQuizAttempt(
        quiz: QuizItem,
        score: Long,
        correctCount: Long,
        wrongQuestionIndices: List<Long>,
        timeTakenSec: Long,
        studentName: String,
        studentClass: Long,
        hideFromLeaderboard: Boolean,
        newStreak: Long,
        todayKey: String
    ): Result<Unit> {
        val uid = requireUserId()
        val attemptRef = db.collection("users").document(uid).collection("quiz_attempts").document()
        return safeCall(OperationType.CREATE, attemptRef.path) {
            val totalQ = quiz.questions.size.toLong().coerceAtLeast(1L)
            attemptRef.set(
                mapOf(
                    "userId" to uid,
                    "quizId" to quiz.id,
                    "quizTitle" to quiz.titleEn.take(200),
                    "subject" to quiz.subject.take(60),
                    "studentClass" to quiz.studentClass.coerceIn(7L, 12L),
                    "score" to score.coerceIn(0L, 100L),
                    "totalQuestions" to totalQ,
                    "correctCount" to correctCount.coerceIn(0L, totalQ),
                    "wrongQuestionIndices" to wrongQuestionIndices.take(100),
                    "timeTakenSec" to timeTakenSec.coerceAtLeast(0L),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val reportRef = db.collection("quiz_reports").document()
            reportRef.set(
                mapOf(
                    "instituteId" to INSTITUTE_ID,
                    "userId" to uid,
                    "studentName" to studentName.take(100).ifBlank { "Student" },
                    "quizId" to quiz.id,
                    "quizTitle" to quiz.titleEn.take(200),
                    "subject" to quiz.subject.take(60),
                    "score" to score.coerceIn(0L, 100L),
                    "totalQuestions" to totalQ,
                    "wrongQuestionIndices" to wrongQuestionIndices.take(100),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // Update leaderboard
            val lbRef = db.collection("leaderboard").document(uid)
            val lbSnap = lbRef.get().await()
            val prevTotal = lbSnap.getLong("totalScore") ?: 0L
            val prevCount = lbSnap.getLong("quizzesTaken") ?: 0L
            lbRef.set(
                mapOf(
                    "instituteId" to INSTITUTE_ID,
                    "userId" to uid,
                    "displayName" to if (hideFromLeaderboard) "Hidden Student" else studentName.take(60).ifBlank { "Student" },
                    "studentClass" to studentClass.coerceIn(7L, 12L),
                    "totalScore" to (prevTotal + score.coerceIn(0L, 100L)),
                    "quizzesTaken" to (prevCount + 1L),
                    "streakCount" to newStreak.coerceAtLeast(0L),
                    "hidden" to hideFromLeaderboard,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // Update user streak if profile exists
            val userRef = db.collection("users").document(uid)
            if (userRef.get().await().exists()) {
                userRef.update(
                    mapOf(
                        "streakCount" to newStreak,
                        "lastQuizDay" to todayKey,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
    }

    suspend fun saveBookProgress(
        bookId: String,
        lastPage: Long,
        totalPages: Long,
        bookmarkedPages: List<Long>,
        notes: List<BookNote>
    ): Result<Unit> {
        val uid = requireUserId()
        val safeBookId = bookId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        val ref = db.collection("users").document(uid).collection("book_progress").document(safeBookId)
        return safeCall(OperationType.WRITE, ref.path) {
            ref.set(
                mapOf(
                    "userId" to uid,
                    "bookId" to safeBookId,
                    "lastPage" to lastPage.coerceAtLeast(0L),
                    "totalPages" to totalPages.coerceAtLeast(0L),
                    "bookmarkedPages" to bookmarkedPages.distinct().take(200),
                    "notes" to notes.take(200).map { n ->
                        mapOf("page" to n.page, "text" to n.text, "highlightColor" to n.highlightColor)
                    },
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
        }
    }

    suspend fun incrementBookReadCount(book: BookItem): Result<Unit> {
        val docRef = db.collection("books").document(book.id)
        return safeCall(OperationType.UPDATE, docRef.path) {
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "readCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
    }

    suspend fun incrementBookDownloadCount(bookId: String): Result<Unit> {
        val docRef = db.collection("books").document(bookId)
        return safeCall(OperationType.UPDATE, docRef.path) {
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "downloadCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
    }

    suspend fun addBookReadMinutes(bookId: String, minutes: Long): Result<Unit> {
        if (minutes <= 0L) return Result.success(Unit)
        val docRef = db.collection("books").document(bookId)
        return safeCall(OperationType.UPDATE, docRef.path) {
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "totalReadMinutes" to FieldValue.increment(minutes.coerceAtMost(240L)),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
    }

    suspend fun submitInquiry(
        name: String,
        phone: String,
        studentClass: Long,
        message: String,
        extraAnswers: String = ""
    ): Result<Unit> {
        val uid = requireUserId()
        val ref = db.collection("inquiries").document()
        return safeCall(OperationType.CREATE, ref.path) {
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "studentName" to name.trim().take(100),
                "phone" to phone.trim().take(20),
                "studentClass" to studentClass.coerceIn(7L, 12L),
                "message" to message.trim().take(1000),
                "readMarked" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (extraAnswers.isNotBlank()) payload["extraAnswers"] = extraAnswers.trim().take(1000)
            ref.set(payload).await()
        }
    }

    suspend fun submitDoubt(studentName: String, studentClass: Long, subject: String, questionText: String): Result<Unit> {
        val uid = requireUserId()
        val ref = db.collection("doubts").document()
        return safeCall(OperationType.CREATE, ref.path) {
            ref.set(
                mapOf(
                    "userId" to uid,
                    "studentName" to studentName.trim().take(100).ifBlank { "Student" },
                    "studentClass" to studentClass.coerceIn(7L, 12L),
                    "subject" to subject.trim().take(60),
                    "questionText" to questionText.trim().take(1500),
                    "readMarked" to false,
                    "status" to "OPEN",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    // --- Admin Mutations ---

    suspend fun saveInstituteConfig(config: InstituteConfig): Result<Unit> =
        safeCall(OperationType.WRITE, "institute_config/main") {
            db.collection("institute_config").document(CONFIG_DOC).set(
                mapOf(
                    "instituteName" to config.instituteName.take(100),
                    "establishedYear" to config.establishedYear.take(20),
                    "taglineHi" to config.taglineHi.take(240),
                    "taglineEn" to config.taglineEn.take(240),
                    "address" to config.address.take(300),
                    "latitude" to config.latitude,
                    "longitude" to config.longitude,
                    "mapsUrl" to config.mapsUrl.take(300),
                    "newBatchDate" to config.newBatchDate.take(40),
                    "batch1Time" to config.batch1Time.take(80),
                    "batch2Time" to config.batch2Time.take(120),
                    "feeInfoHi" to config.feeInfoHi.take(240),
                    "feeInfoEn" to config.feeInfoEn.take(240),
                    "primaryPhone" to config.primaryPhone.take(30),
                    "primaryName" to config.primaryName.take(60),
                    "secondaryPhone" to config.secondaryPhone.take(30),
                    "secondaryName" to config.secondaryName.take(60),
                    "tertiaryPhone" to config.tertiaryPhone.take(30),
                    "trustLineHi" to config.trustLineHi.take(300),
                    "trustLineEn" to config.trustLineEn.take(300),
                    "examTargetTitleHi" to config.examTargetTitleHi.take(120),
                    "examTargetTitleEn" to config.examTargetTitleEn.take(120),
                    "examDateMillis" to config.examDateMillis,
                    "primaryColorHex" to config.primaryColorHex.take(16),
                    "accentColorHex" to config.accentColorHex.take(16),
                    "attendanceEnabled" to config.attendanceEnabled,
                    "libraryEnabled" to config.libraryEnabled,
                    "quizEnabled" to config.quizEnabled,
                    "doubtsEnabled" to config.doubtsEnabled,
                    "galleryEnabled" to config.galleryEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun saveBook(book: BookItem): Result<Unit> {
        if (book.bookType.equals("NCERT", ignoreCase = true) && !book.ncertPermissionConfirmed) {
            return Result.failure(IllegalArgumentException("NCERT की अनुमति के बिना PDF अपलोड वर्जित है।"))
        }
        val docRef = if (book.id.isBlank()) db.collection("books").document()
        else db.collection("books").document(book.id)
        return safeCall(OperationType.WRITE, docRef.path) {
            val snap = docRef.get().await()
            val payload = mutableMapOf<String, Any>(
                "instituteId" to INSTITUTE_ID,
                "titleHi" to book.titleHi.take(200),
                "titleEn" to book.titleEn.take(200),
                "studentClass" to book.studentClass.coerceIn(7L, 12L),
                "subject" to book.subject.take(60),
                "chapter" to book.chapter.take(120),
                "authorSource" to book.authorSource.take(120),
                "bookType" to book.bookType,
                "bookLanguage" to book.bookLanguage.take(40),
                "board" to book.board.take(40),
                "tagsCsv" to book.tagsCsv.take(240),
                "pdfUrl" to book.pdfUrl.take(1000),
                "mediaType" to book.mediaType,
                "mediaUrl" to book.mediaUrl.take(1000),
                "allowRead" to book.allowRead,
                "allowDownload" to book.allowDownload,
                "visibilityScope" to book.visibilityScope,
                "accessPasscode" to book.accessPasscode.take(40),
                "allowedBatch" to book.allowedBatch.take(80),
                "allowedStudentUids" to book.allowedStudentUids.take(200),
                "status" to book.status,
                "publishAtMillis" to book.publishAtMillis.coerceAtLeast(0L),
                "expiresAtMillis" to book.expiresAtMillis.coerceAtLeast(0L),
                "enableWatermark" to book.enableWatermark,
                "blockScreenshots" to book.blockScreenshots,
                "blockCopy" to book.blockCopy,
                "pinned" to book.pinned,
                "newBadge" to book.newBadge,
                "orderIndex" to book.orderIndex.coerceAtLeast(0L),
                "versionNumber" to book.versionNumber.coerceAtLeast(1L),
                "readCount" to book.readCount.coerceAtLeast(0L),
                "downloadCount" to book.downloadCount.coerceAtLeast(0L),
                "totalReadMinutes" to book.totalReadMinutes.coerceAtLeast(0L),
                "fileSizeMb" to book.fileSizeMb.coerceAtLeast(0.0),
                "ncertPermissionConfirmed" to book.ncertPermissionConfirmed,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (book.coverUrl.isNotBlank()) payload["coverUrl"] = book.coverUrl.take(1000)
            if (book.descriptionHi.isNotBlank()) payload["descriptionHi"] = book.descriptionHi.take(1000)
            if (book.descriptionEn.isNotBlank()) payload["descriptionEn"] = book.descriptionEn.take(1000)
            if (book.linkedQuizId.isNotBlank()) payload["linkedQuizId"] = book.linkedQuizId.take(128)
            if (book.fileSizeLabel.isNotBlank()) payload["fileSizeLabel"] = book.fileSizeLabel.take(40)

            if (!snap.exists()) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                docRef.update(payload).await()
            }
        }
    }

    suspend fun deleteBook(bookId: String): Result<Unit> =
        safeCall(OperationType.DELETE, "books/$bookId") {
            db.collection("books").document(bookId).delete().await()
        }

    suspend fun saveQuiz(quiz: QuizItem): Result<Unit> {
        val docRef = if (quiz.id.isBlank()) db.collection("quizzes").document()
        else db.collection("quizzes").document(quiz.id)
        return safeCall(OperationType.WRITE, docRef.path) {
            val snap = docRef.get().await()
            val qMaps = quiz.questions.take(100).map { q ->
                mapOf(
                    "questionHi" to q.questionHi,
                    "questionEn" to q.questionEn,
                    "optionsHi" to q.optionsHi,
                    "optionsEn" to q.optionsEn,
                    "correctIndex" to q.correctIndex,
                    "correctIndices" to q.correctIndices,
                    "multiSelect" to q.multiSelect,
                    "difficulty" to q.difficulty,
                    "explanationHi" to q.explanationHi,
                    "explanationEn" to q.explanationEn,
                    "imageUrl" to q.imageUrl
                )
            }
            val payload = mutableMapOf<String, Any>(
                "instituteId" to INSTITUTE_ID,
                "titleHi" to quiz.titleHi.take(200),
                "titleEn" to quiz.titleEn.take(200),
                "studentClass" to quiz.studentClass.coerceIn(7L, 12L),
                "subject" to quiz.subject.take(60),
                "chapter" to quiz.chapter.take(120),
                "difficulty" to quiz.difficulty,
                "durationMinutes" to quiz.durationMinutes.coerceIn(1L, 180L),
                "perQuestionSeconds" to quiz.perQuestionSeconds.coerceAtLeast(0L),
                "marksPerCorrect" to quiz.marksPerCorrect.coerceIn(1L, 20L),
                "negativeMarks" to quiz.negativeMarks.coerceIn(0.0, 10.0),
                "shuffleQuestions" to quiz.shuffleQuestions,
                "shuffleOptions" to quiz.shuffleOptions,
                "maxAttempts" to quiz.maxAttempts.coerceAtLeast(0L),
                "passMarksPercent" to quiz.passMarksPercent.coerceIn(0L, 100L),
                "startAtMillis" to quiz.startAtMillis.coerceAtLeast(0L),
                "endAtMillis" to quiz.endAtMillis.coerceAtLeast(0L),
                "liveTest" to quiz.liveTest,
                "targetBatch" to quiz.targetBatch.take(80),
                "showResultImmediately" to quiz.showResultImmediately,
                "showCorrectAnswers" to quiz.showCorrectAnswers,
                "leaderboardEnabled" to quiz.leaderboardEnabled,
                "certificateEnabled" to quiz.certificateEnabled,
                "dailyChallenge" to quiz.dailyChallenge,
                "questions" to qMaps,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (quiz.linkedBookId.isNotBlank()) payload["linkedBookId"] = quiz.linkedBookId.take(128)

            if (!snap.exists()) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                docRef.update(payload).await()
            }
        }
    }

    suspend fun deleteQuiz(quizId: String): Result<Unit> =
        safeCall(OperationType.DELETE, "quizzes/$quizId") {
            db.collection("quizzes").document(quizId).delete().await()
        }

    suspend fun saveNotice(notice: Notice): Result<Unit> {
        val docRef = if (notice.id.isBlank()) db.collection("notices").document()
        else db.collection("notices").document(notice.id)
        return safeCall(OperationType.WRITE, docRef.path) {
            val snap = docRef.get().await()
            val payload = mutableMapOf<String, Any>(
                "instituteId" to INSTITUTE_ID,
                "titleHi" to notice.titleHi.take(200),
                "titleEn" to notice.titleEn.take(200),
                "bodyHi" to notice.bodyHi.take(2000),
                "bodyEn" to notice.bodyEn.take(2000),
                "category" to notice.category.take(40),
                "targetClass" to notice.targetClass.take(40),
                "pinned" to notice.pinned,
                "expiresAtMillis" to notice.expiresAtMillis.coerceAtLeast(0L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!snap.exists()) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                docRef.update(payload).await()
            }
        }
    }

    suspend fun deleteNotice(noticeId: String): Result<Unit> =
        safeCall(OperationType.DELETE, "notices/$noticeId") {
            db.collection("notices").document(noticeId).delete().await()
        }

    suspend fun saveTeacher(teacher: Teacher): Result<Unit> {
        val docRef = if (teacher.id.isBlank()) db.collection("teachers").document()
        else db.collection("teachers").document(teacher.id)
        return safeCall(OperationType.WRITE, docRef.path) {
            val snap = docRef.get().await()
            val payload = mutableMapOf<String, Any>(
                "instituteId" to INSTITUTE_ID,
                "name" to teacher.name.take(100),
                "roleHi" to teacher.roleHi.take(120),
                "roleEn" to teacher.roleEn.take(120),
                "subjectsHi" to teacher.subjectsHi.take(160),
                "subjectsEn" to teacher.subjectsEn.take(160),
                "qualification" to teacher.qualification.take(120),
                "experienceYears" to teacher.experienceYears.take(40),
                "bioHi" to teacher.bioHi.take(500),
                "bioEn" to teacher.bioEn.take(500),
                "showPhoneToStudents" to teacher.showPhoneToStudents,
                "orderIndex" to teacher.orderIndex.coerceAtLeast(0L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (teacher.phone.isNotBlank()) payload["phone"] = teacher.phone.take(30)
            if (teacher.photoUrl.isNotBlank()) payload["photoUrl"] = teacher.photoUrl.take(1000)

            if (!snap.exists()) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                docRef.update(payload).await()
            }
        }
    }

    suspend fun deleteTeacher(id: String): Result<Unit> =
        safeCall(OperationType.DELETE, "teachers/$id") {
            db.collection("teachers").document(id).delete().await()
        }

    suspend fun saveTopper(topper: Topper): Result<Unit> {
        val docRef = if (topper.id.isBlank()) db.collection("toppers").document()
        else db.collection("toppers").document(topper.id)
        return safeCall(OperationType.WRITE, docRef.path) {
            val snap = docRef.get().await()
            val payload = mutableMapOf<String, Any>(
                "instituteId" to INSTITUTE_ID,
                "studentName" to topper.studentName.take(100),
                "studentClass" to topper.studentClass.coerceIn(7L, 12L),
                "board" to topper.board.take(30),
                "percentage" to topper.percentage.take(30),
                "year" to topper.year.take(16),
                "rankTitleHi" to topper.rankTitleHi.take(100),
                "rankTitleEn" to topper.rankTitleEn.take(100),
                "studentConsentVerified" to topper.studentConsentVerified,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (topper.photoUrl.isNotBlank()) payload["photoUrl"] = topper.photoUrl.take(1000)
            if (!snap.exists()) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                docRef.update(payload).await()
            }
        }
    }

    suspend fun deleteTopper(id: String): Result<Unit> =
        safeCall(OperationType.DELETE, "toppers/$id") {
            db.collection("toppers").document(id).delete().await()
        }

    suspend fun saveGalleryItem(item: GalleryItem): Result<Unit> {
        val docRef = if (item.id.isBlank()) db.collection("gallery").document()
        else db.collection("gallery").document(item.id)
        return safeCall(OperationType.WRITE, docRef.path) {
            val snap = docRef.get().await()
            val payload = mutableMapOf<String, Any>(
                "instituteId" to INSTITUTE_ID,
                "titleHi" to item.titleHi.take(160),
                "titleEn" to item.titleEn.take(160),
                "category" to item.category.take(60),
                "mediaType" to item.mediaType,
                "imageUrl" to item.imageUrl.take(1000),
                "videoUrl" to item.videoUrl.take(1000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!snap.exists()) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                docRef.update(payload).await()
            }
        }
    }

    suspend fun deleteGalleryItem(id: String): Result<Unit> =
        safeCall(OperationType.DELETE, "gallery/$id") {
            db.collection("gallery").document(id).delete().await()
        }

    suspend fun saveQuote(quote: QuoteItem): Result<Unit> {
        val docRef = if (quote.id.isBlank()) db.collection("quotes").document()
        else db.collection("quotes").document(quote.id)
        return safeCall(OperationType.WRITE, docRef.path) {
            val snap = docRef.get().await()
            val payload = mutableMapOf<String, Any>(
                "instituteId" to INSTITUTE_ID,
                "textHi" to quote.textHi.take(400),
                "textEn" to quote.textEn.take(400),
                "author" to quote.author.take(100),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!snap.exists()) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                docRef.update(payload).await()
            }
        }
    }

    suspend fun saveStudyMaterial(material: StudyMaterial): Result<Unit> {
        val docRef = if (material.id.isBlank()) db.collection("study_materials").document()
        else db.collection("study_materials").document(material.id)
        return safeCall(OperationType.WRITE, docRef.path) {
            val snap = docRef.get().await()
            val payload = mutableMapOf<String, Any>(
                "instituteId" to INSTITUTE_ID,
                "titleHi" to material.titleHi.take(200),
                "titleEn" to material.titleEn.take(200),
                "materialType" to material.materialType,
                "studentClass" to material.studentClass.coerceIn(7L, 12L),
                "subject" to material.subject.take(60),
                "contentHi" to material.contentHi.take(4000),
                "contentEn" to material.contentEn.take(4000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (material.pdfUrl.isNotBlank()) payload["pdfUrl"] = material.pdfUrl.take(1000)
            if (material.dueDateLabel.isNotBlank()) payload["dueDateLabel"] = material.dueDateLabel.take(60)
            if (!snap.exists()) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                docRef.update(payload).await()
            }
        }
    }

    suspend fun markInquiryRead(inquiryId: String): Result<Unit> =
        safeCall(OperationType.UPDATE, "inquiries/$inquiryId") {
            db.collection("inquiries").document(inquiryId).update(
                mapOf("readMarked" to true, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        }

    suspend fun replyToDoubt(doubtId: String, replyText: String, teacherName: String): Result<Unit> =
        safeCall(OperationType.UPDATE, "doubts/$doubtId") {
            db.collection("doubts").document(doubtId).update(
                mapOf(
                    "replyText" to replyText.take(2000),
                    "repliedBy" to teacherName.take(100),
                    "readMarked" to true,
                    "status" to "ANSWERED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun saveAttendanceRecord(record: AttendanceRecord): Result<Unit> {
        val docRef = db.collection("attendance").document()
        return safeCall(OperationType.CREATE, docRef.path) {
            val payload = mutableMapOf<String, Any>(
                "instituteId" to INSTITUTE_ID,
                "studentUserId" to record.studentUserId.take(128),
                "studentName" to record.studentName.take(100),
                "studentClass" to record.studentClass.coerceIn(7L, 12L),
                "dateLabel" to record.dateLabel.take(40),
                "present" to record.present,
                "marksObtained" to record.marksObtained.coerceAtLeast(0L),
                "maxMarks" to record.maxMarks.coerceAtLeast(0L),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (record.remarks.isNotBlank()) payload["remarks"] = record.remarks.take(300)
            if (record.testTitle.isNotBlank()) payload["testTitle"] = record.testTitle.take(120)
            docRef.set(payload).await()
        }
    }

    suspend fun seedInitialInstituteData(): Result<Unit> =
        safeCall(OperationType.WRITE, "seed") {
            val cfgSnap = db.collection("institute_config").document(CONFIG_DOC).get().await()
            if (!cfgSnap.exists()) {
                saveInstituteConfig(DefaultSeedData.defaultConfig).getOrThrow()
            }
            DefaultSeedData.defaultTeachers.forEach { saveTeacher(it).getOrThrow() }
            DefaultSeedData.defaultNotices.forEach { saveNotice(it).getOrThrow() }
            DefaultSeedData.defaultBooks.forEach { saveBook(it).getOrThrow() }
            DefaultSeedData.defaultQuizzes.forEach { saveQuiz(it).getOrThrow() }
            DefaultSeedData.defaultQuotes.forEach { saveQuote(it).getOrThrow() }
            DefaultSeedData.defaultToppers.forEach { saveTopper(it).getOrThrow() }
            DefaultSeedData.defaultGallery.forEach { saveGalleryItem(it).getOrThrow() }
            DefaultSeedData.defaultStudyMaterials.forEach { saveStudyMaterial(it).getOrThrow() }
        }

    // --- JSON Backup Export & Restore ---

    fun exportBackupJson(
        config: InstituteConfig,
        notices: List<Notice>,
        books: List<BookItem>,
        quizzes: List<QuizItem>,
        teachers: List<Teacher>,
        quotes: List<QuoteItem>
    ): String {
        val root = JSONObject()
        root.put("instituteName", config.instituteName)
        root.put("address", config.address)
        root.put("newBatchDate", config.newBatchDate)
        root.put("batch1Time", config.batch1Time)
        root.put("batch2Time", config.batch2Time)
        root.put("primaryPhone", config.primaryPhone)

        val noticesArr = JSONArray()
        notices.forEach { n ->
            noticesArr.put(JSONObject().apply {
                put("id", n.id)
                put("titleHi", n.titleHi)
                put("titleEn", n.titleEn)
                put("bodyHi", n.bodyHi)
                put("bodyEn", n.bodyEn)
                put("category", n.category)
                put("pinned", n.pinned)
            })
        }
        root.put("notices", noticesArr)

        val booksArr = JSONArray()
        books.forEach { b ->
            booksArr.put(JSONObject().apply {
                put("id", b.id)
                put("titleHi", b.titleHi)
                put("titleEn", b.titleEn)
                put("studentClass", b.studentClass)
                put("subject", b.subject)
                put("bookType", b.bookType)
                put("pdfUrl", b.pdfUrl)
                put("allowDownload", b.allowDownload)
                put("pinned", b.pinned)
            })
        }
        root.put("books", booksArr)

        val quizzesArr = JSONArray()
        quizzes.forEach { qz ->
            quizzesArr.put(JSONObject().apply {
                put("id", qz.id)
                put("titleHi", qz.titleHi)
                put("titleEn", qz.titleEn)
                put("studentClass", qz.studentClass)
                put("subject", qz.subject)
                put("difficulty", qz.difficulty)
                put("durationMinutes", qz.durationMinutes)
            })
        }
        root.put("quizzes", quizzesArr)

        val teachersArr = JSONArray()
        teachers.forEach { t ->
            teachersArr.put(JSONObject().apply {
                put("id", t.id)
                put("name", t.name)
                put("subjectsHi", t.subjectsHi)
                put("subjectsEn", t.subjectsEn)
                put("phone", t.phone)
            })
        }
        root.put("teachers", teachersArr)

        val quotesArr = JSONArray()
        quotes.forEach { qt ->
            quotesArr.put(JSONObject().apply {
                put("id", qt.id)
                put("textHi", qt.textHi)
                put("textEn", qt.textEn)
                put("author", qt.author)
            })
        }
        root.put("quotes", quotesArr)
        return root.toString(2)
    }

    suspend fun restoreFromBackupJson(jsonStr: String): Result<Int> =
        safeCall(OperationType.WRITE, "restore") {
            val root = JSONObject(jsonStr)
            var count = 0
            val noticesArr = root.optJSONArray("notices")
            if (noticesArr != null) {
                for (i in 0 until noticesArr.length()) {
                    val o = noticesArr.optJSONObject(i) ?: continue
                    saveNotice(
                        Notice(
                            id = o.optString("id"),
                            titleHi = o.optString("titleHi"),
                            titleEn = o.optString("titleEn"),
                            bodyHi = o.optString("bodyHi"),
                            bodyEn = o.optString("bodyEn"),
                            category = o.optString("category", "GENERAL"),
                            pinned = o.optBoolean("pinned", false)
                        )
                    ).getOrThrow()
                    count++
                }
            }
            val booksArr = root.optJSONArray("books")
            if (booksArr != null) {
                for (i in 0 until booksArr.length()) {
                    val o = booksArr.optJSONObject(i) ?: continue
                    saveBook(
                        BookItem(
                            id = o.optString("id"),
                            titleHi = o.optString("titleHi"),
                            titleEn = o.optString("titleEn"),
                            studentClass = o.optLong("studentClass", 10L),
                            subject = o.optString("subject", "Mathematics"),
                            bookType = o.optString("bookType", "NOTES"),
                            pdfUrl = o.optString("pdfUrl"),
                            allowDownload = o.optBoolean("allowDownload", true),
                            pinned = o.optBoolean("pinned", false)
                        )
                    ).getOrThrow()
                    count++
                }
            }
            count
        }

    // CSV/Pipe Bulk Quiz Import Parser:
    // Format per line: questionHi|questionEn|optA|optB|optC|optD|correctIndex(0-3)|explanationHi|explanationEn
    // (or comma-separated with optional RFC-4180 quotes)
    fun parseQuizCsv(csvText: String): List<QuizQuestion> = parseQuizQuestionsCsv(csvText)

    private suspend inline fun <T> safeCall(
        operationType: OperationType,
        path: String,
        crossinline block: suspend () -> T
    ): Result<T> {
        return try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, operationType, path)
            Result.failure(e)
        }
    }

    companion object {
        const val INSTITUTE_ID = "stambh_goh"
        private const val CONFIG_DOC = "main"

        fun parseQuizQuestionsCsv(csvText: String): List<QuizQuestion> {
            val normalized = csvText.removePrefix("\uFEFF")
            return normalized.lines()
                .map { it.trim().removePrefix("\uFEFF") }
                .filter { it.isNotBlank() }
                .mapNotNull { line ->
                    val cols = splitQuizCsvColumns(line)
                    if (cols.isEmpty()) return@mapNotNull null
                    if (cols[0].equals("questionHi", ignoreCase = true) || cols[0].equals("question", ignoreCase = true)) {
                        return@mapNotNull null
                    }
                    if (cols.size >= 7 && cols[0].isNotBlank() && cols[2].isNotBlank() && cols[3].isNotBlank()) {
                        val options = listOf(
                            cols[2],
                            cols[3],
                            cols[4].ifBlank { "None" },
                            cols[5].ifBlank { "All" }
                        )
                        val ans = (cols[6].toLongOrNull() ?: 0L).coerceIn(0L, 3L)
                        val expHi = cols.getOrElse(7) { "" }
                        val expEn = cols.getOrElse(8) { expHi }
                        QuizQuestion(
                            questionHi = cols[0],
                            questionEn = cols[1].ifBlank { cols[0] },
                            optionsHi = options,
                            optionsEn = options,
                            correctIndex = ans,
                            correctIndices = listOf(ans),
                            explanationHi = expHi,
                            explanationEn = expEn.ifBlank { expHi }
                        )
                    } else null
                }
        }

        private fun splitQuizCsvColumns(line: String): List<String> {
            if (line.contains('|')) {
                return line.split("|").map { it.trim() }
            }
            val result = mutableListOf<String>()
            val current = StringBuilder()
            var inQuotes = false
            var i = 0
            while (i < line.length) {
                val ch = line[i]
                when {
                    ch == '"' -> {
                        if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                            current.append('"')
                            i++
                        } else {
                            inQuotes = !inQuotes
                        }
                    }
                    ch == ',' && !inQuotes -> {
                        result.add(current.toString().trim())
                        current.setLength(0)
                    }
                    else -> current.append(ch)
                }
                i++
            }
            result.add(current.toString().trim())
            return result
        }
    }
}
