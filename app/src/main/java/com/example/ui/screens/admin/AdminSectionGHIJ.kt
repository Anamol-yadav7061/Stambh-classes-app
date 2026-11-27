package com.example.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminSectionG(
    draft: InstituteConfig,
    vm: MainViewModel,
    students: List<StudentProfile>,
    inquiries: List<Inquiry>,
    doubts: List<Doubt>,
    attendance: List<AttendanceRecord>,
    feeRecords: List<FeeRecord>,
    onOpenReportCardPdf: (BookItem) -> Unit
) {
    val context = LocalContext.current

    val todayFormatted = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date()) }

    // Attendance & Report Card state
    var attStudentUid by remember { mutableStateOf("") }
    var attStudentName by remember { mutableStateOf("") }
    var attStudentClass by remember { mutableLongStateOf(10L) }
    var attDate by remember { mutableStateOf(todayFormatted) }
    var attTestTitle by remember { mutableStateOf("") }
    var attMarks by remember { mutableStateOf("85") }
    var attMaxMarks by remember { mutableStateOf("100") }
    var attPresent by remember { mutableStateOf(true) }

    // Fee record state
    var feeStudentUid by remember { mutableStateOf("") }
    var feeStudentName by remember { mutableStateOf("") }
    var feeTotal by remember { mutableStateOf("6000") }
    var feePaid by remember { mutableStateOf("3000") }
    var feeReceipt by remember { mutableStateOf("STAMBH-${System.currentTimeMillis() % 10000}") }
    var feeDate by remember { mutableStateOf(todayFormatted) }

    // Push Notification state
    var pushTitleHi by remember { mutableStateOf("") }
    var pushTitleEn by remember { mutableStateOf("") }
    var pushBodyHi by remember { mutableStateOf("") }
    var pushBodyEn by remember { mutableStateOf("") }
    var pushScope by remember { mutableStateOf("ALL") }
    var pushTargetValue by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AdminSectionCard(
            title = "G1. विद्यार्थी पंजीकरण, अनुमोदन, बैच व रिमोट लॉगआउट",
            subtitle = "नए विद्यार्थियों को स्वीकृति दें, बैच बदलें, रिपोर्ट कार्ड PDF बनाएँ या सभी डिवाइस से लॉगआउट करें।"
        ) {
            AdminSettingSwitch(
                title = "नए विद्यार्थी के लिए एडमिन स्वीकृति अनिवार्य करें",
                description = "चालू होने पर नए विद्यार्थी अनुमोदन मिलने के बाद ही सामग्री देख सकेंगे।",
                checked = draft.requireStudentApproval,
                onCheckedChange = { v -> vm.updateDraftConfig { it.copy(requireStudentApproval = v) } }
            )
            AdminField(draft.registrationFieldsCsv, { v -> vm.updateDraftConfig { it.copy(registrationFieldsCsv = v) } }, "पंजीकरण फॉर्म फ़ील्ड्स (comma-separated)")

            students.forEach { st ->
                var batchDraft by remember(st.userId, st.assignedBatch) { mutableStateOf(st.assignedBatch) }
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${st.name.ifBlank { "Student" }} • Class ${st.studentClass} (${st.board}) • ${st.phone}", fontWeight = FontWeight.Bold)
                        Text("Status: ${st.approvalStatus} • Batch: ${st.assignedBatch} • UID: ${st.userId.take(10)}...", style = MaterialTheme.typography.labelSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(value = batchDraft, onValueChange = { batchDraft = it }, label = { Text("Batch") }, singleLine = true, modifier = Modifier.weight(1f))
                            FilledTonalButton(onClick = { vm.updateStudentControlAdmin(st.userId, st.approvalStatus, batchDraft, false) }) { Text("बैच सेव") }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = st.approvalStatus == "APPROVED",
                                    onClick = { vm.updateStudentControlAdmin(st.userId, "APPROVED", batchDraft, false) },
                                    label = { Text("स्वीकृत (Approve)") }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = st.approvalStatus == "PENDING",
                                    onClick = { vm.updateStudentControlAdmin(st.userId, "PENDING", batchDraft, false) },
                                    label = { Text("Pending") }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = st.approvalStatus == "REJECTED",
                                    onClick = { vm.updateStudentControlAdmin(st.userId, "REJECTED", batchDraft, false) },
                                    label = { Text("अस्वीकार (Block)") }
                                )
                            }
                            item {
                                OutlinedButton(onClick = { vm.updateStudentControlAdmin(st.userId, st.approvalStatus, batchDraft, true) }) {
                                    Text("रिमोट लॉगआउट")
                                }
                            }
                            item {
                                Button(onClick = {
                                    val stAtt = attendance.filter { it.studentUserId == st.userId }
                                    val stFees = feeRecords.filter { it.studentUserId == st.userId }
                                    vm.generateReportCardPdfFile(
                                        context = context,
                                        studentUid = st.userId,
                                        studentName = st.name.ifBlank { "Student" },
                                        studentClass = st.studentClass,
                                        board = st.board,
                                        batch = st.assignedBatch,
                                        attendanceList = stAtt,
                                        attemptsList = emptyList(),
                                        feesList = stFees,
                                        onReady = onOpenReportCardPdf
                                    )
                                }) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("रिपोर्ट कार्ड PDF")
                                }
                            }
                            item {
                                TextButton(onClick = {
                                    attStudentUid = st.userId; attStudentName = st.name; attStudentClass = st.studentClass
                                    feeStudentUid = st.userId; feeStudentName = st.name
                                }) { Text("चुनें") }
                            }
                        }
                    }
                }
            }
        }

        AdminSectionCard(
            title = "G2. उपस्थिति, टेस्ट अंक एवं PDF रिपोर्ट कार्ड",
            subtitle = "उपस्थिति व टेस्ट के नंबर दर्ज करें।",
            initiallyExpanded = false
        ) {
            AdminField(attStudentUid, { attStudentUid = it }, "Student UID (ऊपर विद्यार्थी कार्ड से 'चुनें' दबाएँ)")
            AdminField(attStudentName, { attStudentName = it }, "विद्यार्थी का नाम")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = attDate, onValueChange = { attDate = it }, label = { Text("तिथि") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = attTestTitle, onValueChange = { attTestTitle = it }, label = { Text("टेस्ट नाम") }, modifier = Modifier.weight(1.3f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = attMarks, onValueChange = { attMarks = it.filter { c -> c.isDigit() } }, label = { Text("प्राप्तांक") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = attMaxMarks, onValueChange = { attMaxMarks = it.filter { c -> c.isDigit() } }, label = { Text("पूर्णांक") }, modifier = Modifier.weight(1f))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = attPresent, onCheckedChange = { attPresent = it })
                Text("उपस्थित (Present)")
            }
            Button(
                onClick = {
                    if (attStudentUid.isNotBlank()) {
                        vm.recordAttendanceAdmin(
                            AttendanceRecord(
                                studentUserId = attStudentUid,
                                studentName = attStudentName.ifBlank { "Student" },
                                studentClass = attStudentClass,
                                dateLabel = attDate,
                                present = attPresent,
                                testTitle = attTestTitle,
                                marksObtained = attMarks.toLongOrNull() ?: 0L,
                                maxMarks = attMaxMarks.toLongOrNull() ?: 100L
                            )
                        ) { attTestTitle = "" }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("उपस्थिति व अंक सेव करें") }
        }

        AdminSectionCard(
            title = "G3. फीस रिकॉर्ड और रसीद प्रबंधन",
            subtitle = "विद्यार्थियों की कुल फीस, जमा राशि, बकाया व रसीद संख्या सेव करें।",
            initiallyExpanded = false
        ) {
            AdminField(feeStudentUid, { feeStudentUid = it }, "Student UID")
            AdminField(feeStudentName, { feeStudentName = it }, "विद्यार्थी नाम")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = feeTotal, onValueChange = { feeTotal = it.filter { c -> c.isDigit() } }, label = { Text("कुल फीस ₹") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = feePaid, onValueChange = { feePaid = it.filter { c -> c.isDigit() } }, label = { Text("जमा राशि ₹") }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = feeReceipt, onValueChange = { feeReceipt = it }, label = { Text("रसीद नं.") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = feeDate, onValueChange = { feeDate = it }, label = { Text("अंतिम तिथि") }, modifier = Modifier.weight(1f))
            }
            Button(
                onClick = {
                    val tot = feeTotal.toLongOrNull() ?: 0L
                    val paid = feePaid.toLongOrNull() ?: 0L
                    if (feeStudentUid.isNotBlank()) {
                        vm.saveFeeRecordAdmin(
                            FeeRecord(
                                studentUserId = feeStudentUid,
                                studentName = feeStudentName.ifBlank { "Student" },
                                totalFee = tot,
                                paidAmount = paid,
                                dueAmount = (tot - paid).coerceAtLeast(0L),
                                receiptNumber = feeReceipt,
                                lastPaidDate = feeDate
                            )
                        ) { feeReceipt = "STAMBH-${System.currentTimeMillis() % 10000}" }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("फीस रसीद सेव करें") }
            feeRecords.take(10).forEach { fr ->
                Text("${fr.studentName} • रसीद #${fr.receiptNumber} • जमा: ₹${fr.paidAmount} / बकाया: ₹${fr.dueAmount}", style = MaterialTheme.typography.bodySmall)
            }
        }

        AdminSectionCard(
            title = "G4. लक्षित पुश नोटिफिकेशन, जन्मदिन शुभकामना, पूछताछ व शंकाएँ",
            subtitle = "सभी या किसी कक्षा/बैच को तुरंत अलर्ट भेजें; जन्मदिन संदेश व विद्यार्थी शंका उत्तर।",
            initiallyExpanded = false
        ) {
            Text("त्वरित टेम्पलेट (Templates)", fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val templates = listOf(
                    "कल टेस्ट" to "कल सुबह आपका साप्ताहिक टेस्ट है। समय पर उपस्थित रहें।",
                    "छुट्टी सूचना" to "कल आवश्यक कारणवश कोचिंग बंद रहेगी।",
                    "फीस रिमाइंडर" to "कृपया इस माह की कोचिंग फीस समय पर जमा करें।"
                )
                items(templates) { (t, b) ->
                    AssistChip(onClick = { pushTitleHi = t; pushTitleEn = t; pushBodyHi = b; pushBodyEn = b }, label = { Text(t) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("ALL", "CLASS", "BATCH").forEach { sc ->
                    FilterChip(selected = pushScope == sc, onClick = { pushScope = sc }, label = { Text(sc) })
                }
            }
            if (pushScope != "ALL") {
                AdminField(pushTargetValue, { pushTargetValue = it }, if (pushScope == "CLASS") "Class (e.g. 10)" else "Batch Name")
            }
            AdminField(pushTitleHi, { pushTitleHi = it }, "नोटिफिकेशन शीर्षक (हिंदी)")
            AdminField(pushBodyHi, { pushBodyHi = it }, "संदेश (हिंदी)", minLines = 2)
            Button(
                onClick = {
                    if (pushTitleHi.isNotBlank() && pushBodyHi.isNotBlank()) {
                        vm.sendTargetedNotificationAdmin(
                            TargetedNotification(
                                titleHi = pushTitleHi,
                                titleEn = pushTitleEn.ifBlank { pushTitleHi },
                                bodyHi = pushBodyHi,
                                bodyEn = pushBodyEn.ifBlank { pushBodyHi },
                                targetScope = pushScope,
                                targetValue = pushTargetValue
                            )
                        ) { pushTitleHi = ""; pushBodyHi = "" }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("नोटिफिकेशन भेजें") }

            HorizontalDivider()
            AdminSettingSwitch("जन्मदिन पर स्वतः शुभकामना (Auto Birthday Wish)", checked = draft.autoBirthdayWishEnabled, onCheckedChange = { v -> vm.updateDraftConfig { it.copy(autoBirthdayWishEnabled = v) } })
            AdminField(draft.birthdayWishTemplateHi, { v -> vm.updateDraftConfig { it.copy(birthdayWishTemplateHi = v) } }, "जन्मदिन संदेश (हिंदी)")
            AdminField(draft.birthdayWishTemplateEn, { v -> vm.updateDraftConfig { it.copy(birthdayWishTemplateEn = v) } }, "Birthday Wish (English)")

            HorizontalDivider()
            Text("प्रवेश पूछताछ (${inquiries.size})", fontWeight = FontWeight.Bold)
            inquiries.forEach { inq ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${inq.studentName} • ${inq.phone} (Class ${inq.studentClass})", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                        Text("${inq.message} ${inq.extraAnswers}", style = MaterialTheme.typography.labelSmall)
                    }
                    if (!inq.readMarked) {
                        TextButton(onClick = { vm.markInquiryReadAdmin(inq.id) }) { Text("पढ़ा गया") }
                    } else Text("✓", color = MaterialTheme.colorScheme.primary)
                }
            }

            HorizontalDivider()
            Text("विद्यार्थी शंकाएँ (${doubts.size})", fontWeight = FontWeight.Bold)
            doubts.forEach { d ->
                var replyDraft by remember(d.id, d.replyText) { mutableStateOf(d.replyText) }
                Text("${d.studentName} (${d.subject}): ${d.questionText}", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(value = replyDraft, onValueChange = { replyDraft = it }, label = { Text("उत्तर लिखें") }, modifier = Modifier.fillMaxWidth())
                FilledTonalButton(onClick = { vm.replyDoubtAdmin(d.id, replyDraft) }) { Text("उत्तर भेजें") }
            }
        }
    }
}

@Composable
fun AdminSectionH(
    draft: InstituteConfig,
    vm: MainViewModel
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AdminSectionCard(
            title = "H. फ़ीचर नियंत्रण (19 प्रमुख स्विच + गेस्ट मोड)",
            subtitle = "किसी भी मॉड्यूल को 1 टैप में विद्यार्थियों के लिए चालू या बंद करें (ड्राफ़्ट में बदलाव कर प्रकाशित करें)।"
        ) {
            AdminSettingSwitch("1. लाइब्रेरी / किताब अनुभाग (Library)", checked = draft.libraryEnabled, onCheckedChange = { v -> vm.updateDraftConfig { it.copy(libraryEnabled = v) } })
            AdminSettingSwitch("2. क्विज़ और प्रैक्टिस टेस्ट (Quiz)", checked = draft.quizEnabled, onCheckedChange = { v -> vm.updateDraftConfig { it.copy(quizEnabled = v) } })
            AdminSettingSwitch("3. सूचना पट्ट (Notices)", checked = draft.noticesEnabled, onCheckedChange = { v -> vm.updateDraftConfig { it.copy(noticesEnabled = v) } })
            AdminSettingSwitch("4. शिक्षक मंडल (Teachers)", checked = draft.teachersEnabled, onCheckedChange = { v -> vm.updateDraftConfig { it.copy(teachersEnabled = v) } })
            AdminSettingSwitch("5. FAQ अनुभाग", checked = draft.faqEnabled, onCheckedChange = { v -> vm.updateDraftConfig { it.copy(faqEnabled = v) } })
            AdminSettingSwitch("6. आज का प्रेरक विचार (Quotes)", checked = draft.quotesEnabled, onCheckedChange = { v -> vm.updateDraftConfig { it.copy(quotesEnabled = v) } })
            AdminSettingSwitch("7. प्रतिशत कैलकुलेटर (Calculator)", checked = draft.calculatorEnabled, onCheckedChange = { v -> vm.updateDraftConfig { it.copy(calculatorEnabled = v) } })
            AdminSettingSwitch("8. परीक्षा काउंटडाउन (Countdown)", checked = draft.countdownEnabled, onCheckedChange = { v -> vm.updateDraftConfig { it.copy(countdownEnabled = v) } })
            AdminSettingSwitch("9. फोटो/वीडियो गैलरी (Gallery)", checked = draft.galleryEnabled, onCheckedChange = { v -> vm.updateDraftConfig { it.copy(galleryEnabled = v) } })
            AdminSettingSwitch("10. टॉपर सूची (Toppers)", checked = draft.toppersEnabled, onCheckedChange = { v -> vm.updateDraftConfig { it.copy(toppersEnabled = v) } })
            AdminSettingSwitch("11. उपस्थिति व टेस्ट अंक (Attendance)", checked = draft.attendanceEnabled, onCheckedChange = { v -> vm.updateDraftConfig { it.copy(attendanceEnabled = v) } })
            AdminSettingSwitch("12. होमवर्क / असाइनमेंट (Homework)", checked = draft.homeworkEnabled, onCheckedChange = { v -> vm.updateDraftConfig { it.copy(homeworkEnabled = v) } })
            AdminSettingSwitch("13. शंका पूछें (Ask a Doubt)", checked = draft.doubtsEnabled, onCheckedChange = { v -> vm.updateDraftConfig { it.copy(doubtsEnabled = v) } })
            AdminSettingSwitch("14. फीस व रसीद विवरण (Fees)", checked = draft.feesEnabled, onCheckedChange = { v -> vm.updateDraftConfig { it.copy(feesEnabled = v) } })
            AdminSettingSwitch("15. ऑफ़लाइन PDF डाउनलोड (Offline Download)", checked = draft.offlineDownloadEnabled, onCheckedChange = { v -> vm.updateDraftConfig { it.copy(offlineDownloadEnabled = v) } })
            AdminSettingSwitch("16. ऐप शेयर करें (Share App)", checked = draft.shareAppEnabled, onCheckedChange = { v -> vm.updateDraftConfig { it.copy(shareAppEnabled = v) } })
            AdminSettingSwitch("17. रेटिंग दें (Rate App)", checked = draft.rateAppEnabled, onCheckedChange = { v -> vm.updateDraftConfig { it.copy(rateAppEnabled = v) } })
            AdminSettingSwitch("18. भाषा टॉगल (हिंदी / English Toggle)", checked = draft.languageToggleEnabled, onCheckedChange = { v -> vm.updateDraftConfig { it.copy(languageToggleEnabled = v) } })
            AdminSettingSwitch("19. बिना लॉगिन देखें (Guest Mode)", checked = draft.allowGuestMode, onCheckedChange = { v -> vm.updateDraftConfig { it.copy(allowGuestMode = v) } })
        }
    }
}

@Composable
fun AdminSectionI(
    draft: InstituteConfig,
    vm: MainViewModel,
    staffAccounts: List<StaffAccount>,
    activityLogs: List<ActivityLogEntry>
) {
    var newAdminUser by remember { mutableStateOf("") }
    var newAdminPass by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }

    var staffUid by remember { mutableStateOf("") }
    var staffName by remember { mutableStateOf("") }
    var staffEmail by remember { mutableStateOf("") }
    var staffRole by remember { mutableStateOf("TEACHER") }
    var staffTabs by remember { mutableStateOf("C,E,F,G") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AdminSectionCard(
            title = "I1. एडमिन पासवर्ड, PIN लॉक व निष्क्रियता समय",
            subtitle = "लॉगिन क्रेडेंशियल, 4-अंकीय PIN लॉक, प्रयास सीमा व ऑटो-लॉक समय बदलें।"
        ) {
            AdminField(newAdminUser, { newAdminUser = it }, "नया Admin Username (min 4 chars)")
            OutlinedTextField(
                value = newAdminPass,
                onValueChange = { newAdminPass = it },
                label = { Text("नया Admin Password (min 10 chars)") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = {
                vm.changeAdminCredentials(newAdminUser, newAdminPass) { res ->
                    res.onSuccess { newAdminUser = ""; newAdminPass = ""; vm.showMessage("एडमिन पासवर्ड बदल गया ✓") }
                        .onFailure { vm.showMessage(it.localizedMessage ?: "Failed") }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("क्रेडेंशियल अपडेट करें") }

            HorizontalDivider()
            AdminSettingSwitch("एडमिन PIN लॉक चालू करें", checked = draft.adminPinLockEnabled, onCheckedChange = { v -> vm.updateDraftConfig { it.copy(adminPinLockEnabled = v) } })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = newPin, onValueChange = { newPin = it.filter { c -> c.isDigit() }.take(6) }, label = { Text("4–6 अंक PIN") }, modifier = Modifier.weight(1f))
                FilledTonalButton(onClick = {
                    vm.setAdminPinCode(newPin) { res ->
                        res.onSuccess { newPin = ""; vm.showMessage("Admin PIN सेट हो गया ✓") }
                            .onFailure { vm.showMessage(it.localizedMessage ?: "Invalid PIN") }
                    }
                }) { Text("PIN सेव करें") }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = draft.adminIdleTimeoutMinutes.toString(), onValueChange = { v -> vm.updateDraftConfig { it.copy(adminIdleTimeoutMinutes = v.toLongOrNull() ?: 10L) } }, label = { Text("Idle Lock (min)") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = draft.maxFailedAttempts.toString(), onValueChange = { v -> vm.updateDraftConfig { it.copy(maxFailedAttempts = v.toLongOrNull() ?: 5L) } }, label = { Text("Max Attempts") }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = draft.lockoutMinutes.toString(), onValueChange = { v -> vm.updateDraftConfig { it.copy(lockoutMinutes = v.toLongOrNull() ?: 3L) } }, label = { Text("Lockout (min)") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = draft.maxDevicesPerStudent.toString(), onValueChange = { v -> vm.updateDraftConfig { it.copy(maxDevicesPerStudent = v.toLongOrNull() ?: 2L) } }, label = { Text("Max Devices/Student") }, modifier = Modifier.weight(1f))
            }
        }

        AdminSectionCard(
            title = "I2. मल्टी-स्टाफ़ भूमिका व अनुमतियाँ (Teacher / Staff / Admin)",
            subtitle = "अन्य शिक्षकों या कार्यालय स्टाफ़ के Google UID/Email को सीमित टैब अनुमति दें।",
            initiallyExpanded = false
        ) {
            AdminField(staffUid, { staffUid = it }, "Firebase User UID")
            AdminField(staffName, { staffName = it }, "नाम")
            AdminField(staffEmail, { staffEmail = it }, "Google Email")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StaffRole.entries.forEach { r ->
                    FilterChip(
                        selected = staffRole == r.name,
                        onClick = {
                            staffRole = r.name
                            staffTabs = when (r) {
                                StaffRole.ADMIN -> "A,B,C,D,E,F,G,H,I,J"
                                StaffRole.TEACHER -> "C,E,F,G"
                                StaffRole.STAFF -> "C,D,G"
                            }
                        },
                        label = { Text(r.name) }
                    )
                }
            }
            AdminField(staffTabs, { staffTabs = it }, "Allowed Sections (e.g. C,E,F,G)")
            Button(onClick = {
                if (staffUid.isNotBlank() && staffName.isNotBlank()) {
                    vm.saveStaffAccountAdmin(
                        StaffAccount(uid = staffUid.trim(), name = staffName, email = staffEmail, username = staffName, role = staffRole, allowedTabsCsv = staffTabs, active = true)
                    ) { staffUid = ""; staffName = ""; staffEmail = "" }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("स्टाफ़ खाता जोड़ें / अपडेट करें") }
            staffAccounts.forEach { st ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${st.name} [${st.role}] • Tabs: ${st.allowedTabsCsv}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    IconButton(onClick = { vm.deleteStaffAccountAdmin(st.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        AdminSectionCard(
            title = "I3. मेंटेनेंस मोड, फ़ोर्स अपडेट व गतिविधि लॉग (Activity Log)",
            subtitle = "मेंटेनेंस स्क्रीन चालू करें, न्यूनतम वर्शन लागू करें और बदलाव इतिहास देखें।",
            initiallyExpanded = false
        ) {
            AdminSettingSwitch("मेंटेनेंस मोड चालू करें (Maintenance Mode)", "विद्यार्थियों को 'ऐप अपडेट हो रहा है' संदेश दिखेगा।", draft.maintenanceMode) { v ->
                vm.updateDraftConfig { it.copy(maintenanceMode = v) }
            }
            AdminField(draft.maintenanceMessageHi, { v -> vm.updateDraftConfig { it.copy(maintenanceMessageHi = v) } }, "मेंटेनेंस संदेश (हिंदी)")
            AdminField(draft.maintenanceMessageEn, { v -> vm.updateDraftConfig { it.copy(maintenanceMessageEn = v) } }, "Maintenance Message (English)")
            HorizontalDivider()
            AdminField(draft.minAppVersionCode.toString(), { v -> vm.updateDraftConfig { it.copy(minAppVersionCode = v.toLongOrNull() ?: 1L) } }, "न्यूनतम आवश्यक App Version Code (वर्तमान = 1)")
            AdminField(draft.forceUpdateMessageHi, { v -> vm.updateDraftConfig { it.copy(forceUpdateMessageHi = v) } }, "फ़ोर्स अपडेट संदेश (हिंदी)")

            HorizontalDivider()
            Text("हाल की एडमिन गतिविधि (Activity Logs: ${activityLogs.size})", fontWeight = FontWeight.Bold)
            activityLogs.take(15).forEach { log ->
                Text("• [${log.actorRole}] ${log.section}: ${log.actionSummary}", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
fun AdminSectionJ(
    draft: InstituteConfig,
    vm: MainViewModel,
    books: List<BookItem>,
    quizzes: List<QuizItem>,
    students: List<StudentProfile>,
    inquiries: List<Inquiry>,
    reports: List<QuizReport>,
    attendance: List<AttendanceRecord>
) {
    val clipboard = LocalClipboardManager.current
    var backupJson by remember { mutableStateOf("") }
    var restoreJson by remember { mutableStateOf("") }
    var fullCfgRestore by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AdminSectionCard(
            title = "J1. लाइव एनालिटिक्स एवं कोटा मॉनिटर (Dashboard)",
            subtitle = "कुल विद्यार्थी, सक्रिय किताबें, पठन मिनट, क्विज़ प्रयास व स्टोरेज स्थिति।"
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                StatChipCard("विद्यार्थी", "${students.size}", Modifier.weight(1f))
                StatChipCard("किताबें", "${books.size}", Modifier.weight(1f))
                StatChipCard("क्विज़", "${quizzes.size}", Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                StatChipCard("क्विज़ प्रयास", "${reports.size}", Modifier.weight(1f))
                StatChipCard("पूछताछ", "${inquiries.size}", Modifier.weight(1f))
                StatChipCard("उपस्थिति", "${attendance.size}", Modifier.weight(1f))
            }
            val topBooks = books.sortedByDescending { it.readCount + it.downloadCount }.take(3)
            if (topBooks.isNotEmpty()) {
                Text("सबसे लोकप्रिय किताबें:", fontWeight = FontWeight.Bold)
                topBooks.forEach { b ->
                    Text("• ${b.titleHi}: ${b.readCount} बार पढ़ी गई, ${b.downloadCount} डाउनलोड", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        AdminSectionCard(
            title = "J2. पूर्ण डेटा बैकअप, रिस्टोर व CSV एक्सपोर्ट",
            subtitle = "सेटिंग्स JSON और विद्यार्थी/रिपोर्ट/उपस्थिति CSV कॉपी या रिस्टोर करें।"
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = {
                    clipboard.setText(AnnotatedString(vm.exportFullConfigJson()))
                    vm.showMessage("पूरी App Config JSON कॉपी हो गई ✓")
                }, modifier = Modifier.weight(1f)) { Text("Config JSON कॉपी") }
                FilledTonalButton(onClick = {
                    backupJson = vm.exportBackupJson()
                    clipboard.setText(AnnotatedString(backupJson))
                    vm.showMessage("Full Backup JSON कॉपी हो गई ✓")
                }, modifier = Modifier.weight(1f)) { Text("Full Backup JSON") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    clipboard.setText(AnnotatedString(vm.exportStudentsCsv()))
                    vm.showMessage("Students CSV कॉपी हुई ✓")
                }, modifier = Modifier.weight(1f)) { Text("Students CSV") }
                OutlinedButton(onClick = {
                    clipboard.setText(AnnotatedString(vm.exportAttendanceCsv()))
                    vm.showMessage("Attendance CSV कॉपी हुई ✓")
                }, modifier = Modifier.weight(1f)) { Text("Attendance CSV") }
            }
            if (backupJson.isNotBlank()) {
                OutlinedTextField(value = backupJson, onValueChange = {}, readOnly = true, maxLines = 4, modifier = Modifier.fillMaxWidth())
            }
            AdminField(fullCfgRestore, { fullCfgRestore = it }, "Paste App Config JSON to Import into Draft", minLines = 2)
            OutlinedButton(onClick = { if (fullCfgRestore.isNotBlank()) vm.importFullConfigJson(fullCfgRestore) }, modifier = Modifier.fillMaxWidth()) {
                Text("Config JSON ड्राफ़्ट में लोड करें")
            }
            AdminField(restoreJson, { restoreJson = it }, "Paste Full Institute Backup JSON to Restore", minLines = 2)
            Button(onClick = { if (restoreJson.isNotBlank()) vm.restoreBackupJson(restoreJson) }, modifier = Modifier.fillMaxWidth()) {
                Text("Full Backup से रिस्टोर करें")
            }
        }

        AdminSectionCard(
            title = "J3. एडमिन सहायता गाइड (कैसे इस्तेमाल करें)",
            subtitle = "हिंदी में त्वरित मार्गदर्शिका"
        ) {
            Text(
                "1. हर बदलाव पहले 'ड्राफ़्ट' (Draft) में सेव होता है।\n" +
                    "2. ऊपर 'पूर्वावलोकन (Preview)' बटन दबाकर आप खुद देख सकते हैं कि ऐप विद्यार्थियों को कैसा दिखेगा।\n" +
                    "3. संतुष्ट होने पर 'प्रकाशित करें (Publish)' दबाएँ — सभी विद्यार्थियों के ऐप में बदलाव बिना नया APK बनाए लाइव पहुँच जाएँगे।\n" +
                    "4. किसी गलती पर 'इतिहास / Undo' से तुरंत पिछले वर्शन पर लौट सकते हैं।\n" +
                    "5. NCERT कॉपीराइट सुरक्षा: NCERT किताबें E3 अनुभाग से आधिकारिक लिंक द्वारा जोड़ें या अनुमति चेकबॉक्स सत्यापित करें।",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun StatChipCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}
