package com.example.data

import com.example.model.*
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AdminControlRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    companion object {
        const val INSTITUTE_ID = "stambh_goh"
        const val APP_CONFIG_COLLECTION = "appConfig"
        const val DOC_LIVE = "live"
        const val DOC_DRAFT = "draft"
    }

    private fun <T> Flow<T>.handleFlowError(path: String): Flow<T> = catch { error ->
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

    // --- Live & Draft AppConfig + Version History ---

    fun observeLiveAppConfig(): Flow<InstituteConfig> =
        db.collection(APP_CONFIG_COLLECTION).document(DOC_LIVE)
            .snapshots()
            .map { snap -> ConfigSerialization.applyFirestoreSnapshot(snap, DefaultSeedData.defaultConfig) }
            .handleFlowError("appConfig/live")

    fun observeDraftAppConfig(): Flow<InstituteConfig?> =
        db.collection(APP_CONFIG_COLLECTION).document(DOC_DRAFT)
            .snapshots()
            .map { snap ->
                if (!snap.exists()) null
                else ConfigSerialization.applyFirestoreSnapshot(snap, DefaultSeedData.defaultConfig)
            }
            .handleFlowError("appConfig/draft")

    private fun buildAppConfigPayload(config: InstituteConfig, json: String): Map<String, Any> = mapOf(
        "instituteId" to INSTITUTE_ID,
        "instituteName" to config.instituteName.take(100),
        "branding" to ConfigSerialization.toBrandingMap(config),
        "contactInfo" to ConfigSerialization.toContactInfoMap(config),
        "enabledSections" to ConfigSerialization.toEnabledSectionsMap(config),
        "maintenanceMode" to config.maintenanceMode,
        "minAppVersionCode" to config.minAppVersionCode,
        "configJson" to json,
        "updatedAt" to FieldValue.serverTimestamp()
    )

    suspend fun saveDraftConfig(config: InstituteConfig): Result<Unit> =
        safeCall(OperationType.WRITE, "appConfig/draft") {
            val json = ConfigSerialization.toJson(config)
            db.collection(APP_CONFIG_COLLECTION).document(DOC_DRAFT)
                .set(buildAppConfigPayload(config, json))
                .await()
        }

    suspend fun publishConfig(
        config: InstituteConfig,
        summary: String,
        actorEmail: String,
        actorRole: String
    ): Result<Unit> = safeCall(OperationType.WRITE, "appConfig/live") {
        val json = ConfigSerialization.toJson(config)
        val payload = buildAppConfigPayload(config, json)
        val liveRef = db.collection(APP_CONFIG_COLLECTION).document(DOC_LIVE)
        liveRef.set(payload).await()

        // Keep draft synced with published
        db.collection(APP_CONFIG_COLLECTION).document(DOC_DRAFT).set(payload).await()

        // Save Version History snapshot for Undo / Rollback
        liveRef.collection("history").document().set(
            mapOf(
                "instituteId" to INSTITUTE_ID,
                "summary" to summary.take(160).ifBlank { "Published config update" },
                "savedByEmail" to actorEmail.take(120),
                "configJson" to json,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()

        appendActivityLogInternal(actorEmail, actorRole, "Config", summary.ifBlank { "Published appConfig" })
    }

    suspend fun fetchConfigHistory(): Result<List<ConfigVersionSnapshot>> =
        safeCall(OperationType.LIST, "appConfig/live/history") {
            db.collection(APP_CONFIG_COLLECTION).document(DOC_LIVE).collection("history")
                .get().await()
                .toObjects(ConfigVersionSnapshot::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
                .take(25)
        }

    // --- Official NCERT Links (External Only - Copyright Safe) ---

    fun observeNcertLinks(): Flow<List<NcertOfficialLink>> =
        db.collection("ncert_links")
            .whereEqualTo("instituteId", INSTITUTE_ID)
            .snapshots()
            .map { snap ->
                val list = snap.toObjects(NcertOfficialLink::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                (if (list.isEmpty()) DefaultSeedData.defaultNcertLinks else list)
                    .sortedWith(compareBy<NcertOfficialLink> { it.studentClass }.thenBy { it.orderIndex })
            }
            .handleFlowError("ncert_links")

    suspend fun saveNcertLink(link: NcertOfficialLink): Result<Unit> {
        val docRef = if (link.id.isBlank()) db.collection("ncert_links").document()
        else db.collection("ncert_links").document(link.id)
        return safeCall(OperationType.WRITE, docRef.path) {
            val snap = docRef.get().await()
            val payload = mutableMapOf<String, Any>(
                "instituteId" to INSTITUTE_ID,
                "studentClass" to link.studentClass.coerceIn(7L, 12L),
                "subject" to link.subject.take(60),
                "chapterTitleHi" to link.chapterTitleHi.take(200),
                "chapterTitleEn" to link.chapterTitleEn.take(200),
                "officialUrl" to link.officialUrl.take(1000),
                "orderIndex" to link.orderIndex.coerceAtLeast(0L),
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

    suspend fun deleteNcertLink(id: String): Result<Unit> =
        safeCall(OperationType.DELETE, "ncert_links/$id") {
            db.collection("ncert_links").document(id).delete().await()
        }

    // --- Fees & Receipts ---

    fun observeMyFeeRecords(userId: String): Flow<List<FeeRecord>> =
        db.collection("fee_records")
            .whereEqualTo("studentUserId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(FeeRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .handleFlowError("fee_records")

    suspend fun fetchAdminFeeRecords(): Result<List<FeeRecord>> =
        safeCall(OperationType.LIST, "fee_records") {
            db.collection("fee_records").get().await()
                .toObjects(FeeRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    suspend fun saveFeeRecord(record: FeeRecord): Result<Unit> {
        val docRef = if (record.id.isBlank()) db.collection("fee_records").document()
        else db.collection("fee_records").document(record.id)
        return safeCall(OperationType.WRITE, docRef.path) {
            val snap = docRef.get().await()
            val due = (record.totalFee - record.paidAmount).coerceAtLeast(0L)
            val payload = mutableMapOf<String, Any>(
                "instituteId" to INSTITUTE_ID,
                "studentUserId" to record.studentUserId.take(128),
                "studentName" to record.studentName.take(100).ifBlank { "Student" },
                "studentClass" to record.studentClass.coerceIn(7L, 12L),
                "totalFee" to record.totalFee.coerceAtLeast(0L),
                "paidAmount" to record.paidAmount.coerceAtLeast(0L),
                "dueAmount" to due,
                "receiptNumber" to record.receiptNumber.take(60).ifBlank { "ST-${System.currentTimeMillis() % 100000}" },
                "lastPaidDate" to record.lastPaidDate.take(40),
                "remarks" to record.remarks.take(300),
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

    // --- Targeted Push Notifications ---

    fun observeTargetedNotifications(): Flow<List<TargetedNotification>> =
        db.collection("targeted_notifications")
            .whereEqualTo("instituteId", INSTITUTE_ID)
            .snapshots()
            .map { snap ->
                snap.toObjects(TargetedNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .handleFlowError("targeted_notifications")

    suspend fun sendTargetedNotification(n: TargetedNotification): Result<Unit> {
        val docRef = db.collection("targeted_notifications").document()
        return safeCall(OperationType.CREATE, docRef.path) {
            docRef.set(
                mapOf(
                    "instituteId" to INSTITUTE_ID,
                    "titleHi" to n.titleHi.take(200),
                    "titleEn" to n.titleEn.take(200),
                    "bodyHi" to n.bodyHi.take(2000),
                    "bodyEn" to n.bodyEn.take(2000),
                    "targetScope" to n.targetScope,
                    "targetValue" to n.targetValue.take(100),
                    "targetStudentUids" to n.targetStudentUids.take(100),
                    "templateName" to n.templateName.take(80),
                    "scheduledAtMillis" to n.scheduledAtMillis.coerceAtLeast(0L),
                    "sent" to n.sent,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    // --- Staff Accounts, Role Lookup & Activity Log ---

    fun observeMyStaffRole(uid: String): Flow<StaffAccount?> =
        db.collection("staff_accounts").document(uid)
            .snapshots()
            .map { snap ->
                if (snap.exists()) snap.toObject(StaffAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                else null
            }
            .handleFlowError("staff_accounts/$uid")

    suspend fun fetchStaffAccounts(): Result<List<StaffAccount>> =
        safeCall(OperationType.LIST, "staff_accounts") {
            db.collection("staff_accounts").get().await()
                .toObjects(StaffAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }

    suspend fun saveStaffAccount(staff: StaffAccount): Result<Unit> {
        val docId = staff.uid.ifBlank { staff.id.ifBlank { db.collection("staff_accounts").document().id } }
        val docRef = db.collection("staff_accounts").document(docId)
        return safeCall(OperationType.WRITE, docRef.path) {
            val snap = docRef.get().await()
            val payload = mutableMapOf<String, Any>(
                "instituteId" to INSTITUTE_ID,
                "uid" to docId,
                "name" to staff.name.take(100).ifBlank { "Staff" },
                "email" to staff.email.take(120),
                "username" to staff.username.take(60),
                "role" to staff.role,
                "allowedTabsCsv" to staff.allowedTabsCsv.take(80),
                "active" to staff.active,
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

    suspend fun deleteStaffAccount(id: String): Result<Unit> =
        safeCall(OperationType.DELETE, "staff_accounts/$id") {
            db.collection("staff_accounts").document(id).delete().await()
        }

    suspend fun fetchActivityLogs(): Result<List<ActivityLogEntry>> =
        safeCall(OperationType.LIST, "activity_logs") {
            db.collection("activity_logs").get().await()
                .toObjects(ActivityLogEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
                .take(80)
        }

    suspend fun appendActivityLog(actorEmail: String, actorRole: String, section: String, summary: String) {
        safeCall(OperationType.CREATE, "activity_logs") {
            appendActivityLogInternal(actorEmail, actorRole, section, summary)
        }
    }

    private suspend fun appendActivityLogInternal(
        actorEmail: String,
        actorRole: String,
        section: String,
        summary: String
    ) {
        db.collection("activity_logs").document().set(
            mapOf(
                "instituteId" to INSTITUTE_ID,
                "actorEmail" to actorEmail.take(120).ifBlank { "admin" },
                "actorRole" to actorRole.take(40),
                "section" to section.take(60),
                "actionSummary" to summary.take(300),
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    // --- Student Admin Control (Approval, Batch Assignment, Remote Logout, Device Registration) ---

    suspend fun updateStudentAdminControl(
        userId: String,
        approvalStatus: String,
        assignedBatch: String,
        forceLogoutIncrement: Boolean
    ): Result<Unit> = safeCall(OperationType.UPDATE, "users/$userId") {
        val updates = mutableMapOf<String, Any>(
            "approvalStatus" to approvalStatus,
            "assignedBatch" to assignedBatch.take(80),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (forceLogoutIncrement) {
            updates["sessionEpoch"] = FieldValue.increment(1L)
            updates["deviceIds"] = emptyList<String>()
        }
        db.collection("users").document(userId).update(updates).await()
    }

    suspend fun registerDeviceOnProfile(userId: String, deviceId: String, maxDevices: Int): Result<Boolean> =
        safeCall(OperationType.UPDATE, "users/$userId") {
            val docRef = db.collection("users").document(userId)
            val snap = docRef.get().await()
            if (!snap.exists()) return@safeCall true
            @Suppress("UNCHECKED_CAST")
            val currentDevices = (snap.get("deviceIds") as? List<String>) ?: emptyList()
            if (deviceId in currentDevices) return@safeCall true
            if (maxDevices > 0 && currentDevices.size >= maxDevices) {
                return@safeCall false
            }
            docRef.update(
                mapOf(
                    "deviceIds" to (currentDevices + deviceId).take(10),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            true
        }

    // --- CSV Exporters (Students, Marks/Reports, Attendance, Quiz Export) ---

    fun exportStudentsCsv(students: List<StudentProfile>): String {
        val sb = StringBuilder("UID,Name,Class,Board,Batch,Phone,Approval,Streak\n")
        students.forEach { st ->
            sb.append("${st.userId},${esc(st.name)},${st.studentClass},${esc(st.board)},${esc(st.assignedBatch)},${esc(st.phone)},${st.approvalStatus},${st.streakCount}\n")
        }
        return sb.toString()
    }

    fun exportQuizReportsCsv(reports: List<QuizReport>): String {
        val sb = StringBuilder("Student,QuizTitle,Subject,ScorePercent,TotalQuestions\n")
        reports.forEach { r ->
            sb.append("${esc(r.studentName)},${esc(r.quizTitle)},${esc(r.subject)},${r.score},${r.totalQuestions}\n")
        }
        return sb.toString()
    }

    fun exportAttendanceCsv(records: List<AttendanceRecord>): String {
        val sb = StringBuilder("Date,Student,Class,Present,TestTitle,MarksObtained,MaxMarks,Remarks\n")
        records.forEach { a ->
            sb.append("${esc(a.dateLabel)},${esc(a.studentName)},${a.studentClass},${a.present},${esc(a.testTitle)},${a.marksObtained},${a.maxMarks},${esc(a.remarks)}\n")
        }
        return sb.toString()
    }

    fun exportQuizQuestionsCsv(quiz: QuizItem): String {
        val sb = StringBuilder("questionHi,questionEn,opt1,opt2,opt3,opt4,correctIndex,explanationHi,explanationEn\n")
        quiz.questions.forEach { q ->
            val o = q.optionsHi
            sb.append(
                "${esc(q.questionHi)},${esc(q.questionEn)},${esc(o.getOrElse(0) { "" })},${esc(o.getOrElse(1) { "" })},${esc(o.getOrElse(2) { "" })},${esc(o.getOrElse(3) { "" })},${q.correctIndex},${esc(q.explanationHi)},${esc(q.explanationEn)}\n"
            )
        }
        return sb.toString()
    }

    private fun esc(v: String): String = "\"${v.replace("\"", "\"\"")}\""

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
}
