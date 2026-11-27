package com.example.ui.screens.admin

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AdminAuthResult
import com.example.model.*
import com.example.ui.theme.StambhGold
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class AdminCategoryTab(val code: String, val labelHi: String)

private val allAdminTabs = listOf(
    AdminCategoryTab("A", "A. ब्रांडिंग"),
    AdminCategoryTab("B", "B. लेआउट"),
    AdminCategoryTab("C", "C. सामग्री"),
    AdminCategoryTab("D", "D. संपर्क/मैप"),
    AdminCategoryTab("E", "E. लाइब्रेरी"),
    AdminCategoryTab("F", "F. क्विज़"),
    AdminCategoryTab("G", "G. विद्यार्थी/फीस"),
    AdminCategoryTab("H", "H. फ़ीचर स्विच"),
    AdminCategoryTab("I", "I. सुरक्षा/स्टाफ़"),
    AdminCategoryTab("J", "J. डेटा/मदद")
)

@Composable
fun AdminPanelHub(
    vm: MainViewModel,
    books: List<BookItem>,
    quizzes: List<QuizItem>,
    notices: List<Notice>,
    teachers: List<Teacher>,
    toppers: List<Topper>,
    gallery: List<GalleryItem>,
    quotes: List<QuoteItem>,
    onPreviewInStudentShell: () -> Unit,
    onOpenReportCardPdf: (BookItem) -> Unit
) {
    val adminUnlocked by vm.adminUnlocked.collectAsState()
    val mustChangeCreds by vm.mustChangeAdminCreds.collectAsState()
    val pinPending by vm.pinGatePending.collectAsState()

    when {
        !adminUnlocked -> AdminLoginGate(
            onCheckLockout = { vm.getAdminLockoutRemainingSeconds() },
            onLogin = { u, p -> vm.attemptAdminLogin(u, p) }
        )
        mustChangeCreds -> ForceChangeAdminCredentialsScreen(onSaveNewCreds = { u, p, cb -> vm.changeAdminCredentials(u, p, cb) })
        pinPending -> AdminPinGate(onVerify = { pin, err -> vm.verifyPinGate(pin, err) })
        else -> AdminCustomizationWorkspace(
            vm = vm,
            books = books,
            quizzes = quizzes,
            notices = notices,
            teachers = teachers,
            toppers = toppers,
            gallery = gallery,
            quotes = quotes,
            onPreviewInStudentShell = onPreviewInStudentShell,
            onOpenReportCardPdf = onOpenReportCardPdf
        )
    }
}

@Composable
private fun AdminCustomizationWorkspace(
    vm: MainViewModel,
    books: List<BookItem>,
    quizzes: List<QuizItem>,
    notices: List<Notice>,
    teachers: List<Teacher>,
    toppers: List<Topper>,
    gallery: List<GalleryItem>,
    quotes: List<QuoteItem>,
    onPreviewInStudentShell: () -> Unit,
    onOpenReportCardPdf: (BookItem) -> Unit
) {
    val draft by vm.draftConfig.collectAsState()
    val hasUnsaved by vm.hasUnsavedDraftChanges.collectAsState()
    val activeRole by vm.activeAdminRole.collectAsState()
    val allowedTabs by vm.activeAllowedTabs.collectAsState()
    val ncertLinks by vm.ncertLinksState.collectAsState()
    val students by vm.adminStudents.collectAsState()
    val inquiries by vm.adminInquiries.collectAsState()
    val doubts by vm.adminDoubts.collectAsState()
    val attendance by vm.adminAttendance.collectAsState()
    val feeRecords by vm.adminFeeRecords.collectAsState()
    val reports by vm.adminQuizReports.collectAsState()
    val staffAccounts by vm.staffAccounts.collectAsState()
    val activityLogs by vm.activityLogs.collectAsState()
    val configHistory by vm.configHistory.collectAsState()
    val uploadProgress by vm.uploadProgress.collectAsState()
    val uploadLabel by vm.uploadStatusLabel.collectAsState()

    val visibleTabs = remember(allowedTabs) {
        allAdminTabs.filter { it.code in allowedTabs }.ifEmpty { allAdminTabs }
    }
    var selectedCode by remember(visibleTabs) { mutableStateOf(visibleTabs.first().code) }
    var searchQuery by remember { mutableStateOf("") }
    var showHistoryDialog by remember { mutableStateOf(false) }
    var publishNote by remember { mutableStateOf("") }
    var showPublishDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Search & Status Bar
        Surface(tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        placeholder = { Text("कोई भी सेटिंग खोजें (logo, quiz, ncert, pin...)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { showHistoryDialog = true }) {
                        Icon(Icons.Default.History, contentDescription = "Version History / Undo")
                    }
                    IconButton(onClick = { vm.lockAdminPanel() }) {
                        Icon(Icons.Default.Lock, contentDescription = "Lock Panel")
                    }
                }

                // Category Chips filtered by Role permissions
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(visibleTabs) { tab ->
                        FilterChip(
                            selected = selectedCode == tab.code,
                            onClick = {
                                vm.resetAdminIdleTimer()
                                selectedCode = tab.code
                                searchQuery = ""
                            },
                            label = { Text(tab.labelHi) }
                        )
                    }
                }
            }
        }

        // Sticky Draft / Preview / Reset / Publish Bar
        Surface(
            color = if (hasUnsaved) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (hasUnsaved) "● ड्राफ़्ट में अप्रकाशित बदलाव ($activeRole)" else "✓ लाइव सिंक ($activeRole)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { vm.seedCloudDatabase() }) { Text("Sync Default") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { vm.saveDraftToCloud() },
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text("सेव (Draft)", maxLines = 1) }

                    FilledTonalButton(
                        onClick = {
                            vm.setPreviewMode(true)
                            onPreviewInStudentShell()
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text("पूर्वावलोकन", maxLines = 1) }

                    OutlinedButton(
                        onClick = { showResetConfirm = true },
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.weight(0.9f)
                    ) { Text("रीसेट", maxLines = 1) }

                    Button(
                        onClick = { showPublishDialog = true },
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.weight(1.1f).testTag("admin_publish_button")
                    ) { Text("प्रकाशित करें", maxLines = 1) }
                }
            }
        }

        if (uploadProgress != null) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                    val pct = ((uploadProgress ?: 0f) * 100f).toInt().coerceIn(0, 100)
                    Text(
                        "${uploadLabel ?: "क्लाउड अपलोड जारी..."} ($pct%)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { uploadProgress ?: 0f },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Search Results Jump List OR Active Section Content
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (searchQuery.isNotBlank()) {
                val matches = adminSearchDirectory.filter {
                    it.categoryCode in allowedTabs && (
                        it.titleHi.contains(searchQuery, ignoreCase = true) ||
                            it.keywords.contains(searchQuery, ignoreCase = true)
                        )
                }
                item {
                    Text("खोज परिणाम (${matches.size}):", fontWeight = FontWeight.Bold)
                }
                items(matches) { m ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedCode = m.categoryCode
                                searchQuery = ""
                            }
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            AssistChip(onClick = {}, label = { Text(m.categoryCode) })
                            Spacer(Modifier.width(10.dp))
                            Text(m.titleHi, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Icon(Icons.Default.ChevronRight, contentDescription = null)
                        }
                    }
                }
            } else {
                item {
                    when (selectedCode) {
                        "A" -> AdminSectionA(draft = draft, vm = vm)
                        "B" -> AdminSectionB(draft = draft, vm = vm)
                        "C" -> AdminSectionC(draft, vm, notices, teachers, toppers, gallery, quotes)
                        "D" -> AdminSectionD(draft = draft, vm = vm)
                        "E" -> AdminSectionE(draft, vm, books, ncertLinks, quizzes)
                        "F" -> AdminSectionF(vm, quizzes, reports)
                        "G" -> AdminSectionG(draft, vm, students, inquiries, doubts, attendance, feeRecords, onOpenReportCardPdf)
                        "H" -> AdminSectionH(draft = draft, vm = vm)
                        "I" -> AdminSectionI(draft, vm, staffAccounts, activityLogs)
                        "J" -> AdminSectionJ(draft, vm, books, quizzes, students, inquiries, reports, attendance)
                    }
                }
            }
        }
    }

    if (showPublishDialog) {
        AlertDialog(
            onDismissRequest = { showPublishDialog = false },
            title = { Text("सभी विद्यार्थियों के लिए प्रकाशित करें?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("प्रकाशन के बाद सभी बदलाव लाइव Firestore में पहुँच जाएँगे और सभी विद्यार्थियों के फोन पर तुरंत दिखने लगेंगे।")
                    OutlinedTextField(
                        value = publishNote,
                        onValueChange = { publishNote = it },
                        label = { Text("बदलाव का संक्षिप्त विवरण (History Note)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.publishDraftConfig(publishNote.ifBlank { "Updated Section $selectedCode" }) {
                        showPublishDialog = false
                        publishNote = ""
                    }
                }) { Text("प्रकाशित करें (Publish)") }
            },
            dismissButton = {
                TextButton(onClick = { showPublishDialog = false }) { Text("रद्द करें") }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("मूल डिफ़ॉल्ट पर लौटें?") },
            text = { Text("यह आपके वर्तमान ड्राफ़्ट को मूल STAMBH CLASSES डिफ़ॉल्ट सेटिंग्स पर वापस कर देगा।") },
            confirmButton = {
                Button(onClick = {
                    vm.resetDraftToDefaults { showResetConfirm = false }
                }) { Text("हाँ, रीसेट करें") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("नहीं") }
            }
        )
    }

    if (showHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            title = { Text("संस्करण इतिहास व Undo (${configHistory.size})") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 320.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (configHistory.isEmpty()) {
                        item { Text("अभी कोई पिछला प्रकाशित संस्करण सहेजा नहीं गया है।") }
                    } else {
                        items(configHistory) { snap ->
                            Card {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(snap.summary.ifBlank { "Published Snapshot" }, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                        Text("By ${snap.savedByEmail}", style = MaterialTheme.typography.labelSmall)
                                    }
                                    FilledTonalButton(onClick = {
                                        vm.rollbackToSnapshot(snap) { showHistoryDialog = false }
                                    }) { Text("Undo / लौटें") }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showHistoryDialog = false }) { Text("बंद करें") } }
        )
    }
}

@Composable
private fun AdminLoginGate(
    onCheckLockout: suspend () -> Long,
    onLogin: suspend (String, String) -> AdminAuthResult
) {
    val scope = rememberCoroutineScope()
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var lockoutRemainingSec by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        lockoutRemainingSec = onCheckLockout()
    }

    LaunchedEffect(lockoutRemainingSec) {
        if (lockoutRemainingSec > 0) {
            delay(1000L)
            lockoutRemainingSec--
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(24.dp)
            .widthIn(max = 460.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "STAMBH CLASSES Logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(96.dp).clip(CircleShape).border(2.dp, StambhGold, CircleShape)
        )
        Spacer(Modifier.height(14.dp))
        Text("Developer Options • Admin Login", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("सुरक्षा हेतु हर बार पासवर्ड आवश्यक है।", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("admin_username_input"))
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth().testTag("admin_password_input"))
        if (lockoutRemainingSec > 0) {
            Spacer(Modifier.height(10.dp))
            Text("कई गलत प्रयास! कृपया $lockoutRemainingSec सेकंड प्रतीक्षा करें।", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
        } else if (!errorMsg.isNullOrBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(errorMsg ?: "", color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                if (username.isBlank() || password.isBlank()) {
                    errorMsg = "कृपया यूज़रनेम और पासवर्ड दोनों दर्ज करें / Enter username & password"
                    return@Button
                }
                scope.launch {
                    when (val res = onLogin(username, password)) {
                        is AdminAuthResult.Success -> errorMsg = null
                        is AdminAuthResult.Invalid -> errorMsg = "गलत यूज़रनेम या पासवर्ड! शेष प्रयास: ${res.attemptsLeft}"
                        is AdminAuthResult.LockedOut -> lockoutRemainingSec = res.remainingSeconds
                    }
                }
            },
            enabled = lockoutRemainingSec <= 0,
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_login_button")
        ) { Text("अनलॉक करें (Unlock)") }
    }
}

@Composable
private fun ForceChangeAdminCredentialsScreen(
    onSaveNewCreds: (String, String, (Result<Unit>) -> Unit) -> Unit
) {
    var newUser by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(24.dp)
            .widthIn(max = 460.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("पहला लॉगिन: नया यूज़रनेम और पासवर्ड सेट करें", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text("पासवर्ड कम से कम 10 अक्षरों का होना अनिवार्य है।", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.tertiary)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(value = newUser, onValueChange = { newUser = it }, label = { Text("नया Username (min 4 chars)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = newPass, onValueChange = { newPass = it }, label = { Text("नया Password (min 10 chars)") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
        if (!err.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(err ?: "", color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(16.dp))
        Button(onClick = { onSaveNewCreds(newUser, newPass) { res -> res.onFailure { err = it.localizedMessage } } }, modifier = Modifier.fillMaxWidth().height(50.dp)) {
            Text("पासवर्ड अपडेट करें और पैनल खोलें")
        }
    }
}

@Composable
private fun AdminPinGate(
    onVerify: (String, (String) -> Unit) -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(24.dp)
            .widthIn(max = 420.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Pin, contentDescription = null, modifier = Modifier.size(56.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(12.dp))
        Text("एडमिन सुरक्षा PIN दर्ज करें", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(value = pin, onValueChange = { pin = it.filter { c -> c.isDigit() }.take(6) }, label = { Text("PIN") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
        if (!err.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(err ?: "", color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(14.dp))
        Button(onClick = { onVerify(pin) { err = it } }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Text("सत्यापित करें")
        }
    }
}
