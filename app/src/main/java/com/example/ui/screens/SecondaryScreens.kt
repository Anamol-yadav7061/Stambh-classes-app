package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.DefaultSeedData
import com.example.data.InputValidator
import com.example.i18n.stringsFor
import com.example.model.*
import com.example.ui.components.IntentActions
import com.example.ui.components.StambhTopBar
import com.example.ui.theme.SuccessGreen

@Composable
fun AboutFacultyScreen(
    config: InstituteConfig,
    teachers: List<Teacher>,
    language: AppLanguage,
    themeMode: ThemeMode,
    onToggleLanguage: () -> Unit,
    onCycleTheme: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val s = stringsFor(language, config.customLabels)
    val isHindi = language == AppLanguage.HINDI
    val context = LocalContext.current

    Scaffold(
        topBar = {
            StambhTopBar(config, language, themeMode, onToggleLanguage, onCycleTheme, showBack = true, titleOverride = s.aboutFaculty, onBack = onBack)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("${config.instituteName} (${config.establishedYear})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text(if (isHindi) config.aboutHi else config.aboutEn, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(6.dp))
                        Text("${if (isHindi) "कक्षाएँ" else "Classes"}: ${config.classesRangeText}", fontWeight = FontWeight.SemiBold)
                        if (config.subjectsCsv.isNotBlank()) {
                            Text("${if (isHindi) "विषय" else "Subjects"}: ${config.subjectsCsv}", style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (isHindi) config.trustLineHi else config.trustLineEn,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            item {
                Card(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(s.batchesAndTimings, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("• ${if (isHindi) "नया बैच" else "New Batch"}: ${config.newBatchDate}")
                        Text("• ${if (isHindi) "पहला बैच" else "Batch 1"}: ${config.batch1Time}")
                        Text("• ${if (isHindi) "दूसरा बैच" else "Batch 2"}: ${config.batch2Time}")
                        config.batches.forEach { b ->
                            Text("• ${if (isHindi) b.nameHi else b.nameEn}: ${b.timing} (${b.startDate}) ${b.feeText}")
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                        if (config.showContactForFeeOnly || config.feeTable.isEmpty()) {
                            Text("• ${if (isHindi) "फीस" else "Fees"}: ${if (isHindi) config.feeInfoHi else config.feeInfoEn}", fontWeight = FontWeight.SemiBold)
                        } else {
                            Text(if (isHindi) "फीस तालिका:" else "Fee Structure:", fontWeight = FontWeight.Bold)
                            config.feeTable.forEach { fr ->
                                Text("• Class ${fr.className} (${fr.courseName}): ${fr.amount} ${fr.discountNote}")
                            }
                        }
                    }
                }
            }

            if (config.teachersEnabled && teachers.isNotEmpty()) {
                item { Text(s.facultyTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                items(teachers, key = { it.id }) { t ->
                    ElevatedCard(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (t.photoUrl.isNotBlank()) {
                                AsyncImage(model = t.photoUrl, contentDescription = t.name, contentScale = ContentScale.Crop, modifier = Modifier.size(56.dp).clip(RoundedCornerShape(14.dp)))
                            } else {
                                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(14.dp), modifier = Modifier.size(56.dp)) {
                                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.secondary) }
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(t.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(if (isHindi) t.roleHi else t.roleEn, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text(if (isHindi) t.subjectsHi else t.subjectsEn, style = MaterialTheme.typography.bodySmall)
                                if (t.qualification.isNotBlank() || t.experienceYears.isNotBlank()) {
                                    Text("${t.qualification} • ${t.experienceYears}".trim(' ', '•'), style = MaterialTheme.typography.labelSmall)
                                }
                                val bio = if (isHindi) t.bioHi else t.bioEn
                                if (bio.isNotBlank()) Text(bio, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (t.phone.isNotBlank() && t.showPhoneToStudents) {
                                IconButton(onClick = { IntentActions.dialPhone(context, t.phone) }, modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.Default.Call, contentDescription = "Call ${t.name}")
                                }
                            }
                        }
                    }
                }
            }

            if (config.faqEnabled) {
                val faqsList = config.faqs.ifEmpty { DefaultSeedData.defaultFaqItems }
                item { Text(s.faqTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                items(faqsList, key = { it.id }) { fq ->
                    Card(shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(if (isHindi) fq.questionHi else fq.questionEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(if (isHindi) fq.answerHi else fq.answerEn, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InquiryFormScreen(
    config: InstituteConfig,
    language: AppLanguage,
    themeMode: ThemeMode,
    myInquiries: List<Inquiry>,
    onToggleLanguage: () -> Unit,
    onCycleTheme: () -> Unit,
    onSubmitInquiry: (name: String, phone: String, studentClass: Long, message: String, extraAnswers: String, onSaved: () -> Unit) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val s = stringsFor(language, config.customLabels)
    val isHindi = language == AppLanguage.HINDI
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var studentClass by remember { mutableLongStateOf(10L) }
    var message by remember { mutableStateOf("") }
    var phoneError by remember { mutableStateOf<String?>(null) }

    val extraLabels = remember(config.inquiryExtraFieldsCsv) {
        config.inquiryExtraFieldsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }
    val extraValues = remember(extraLabels) { mutableStateMapOf<String, String>() }

    Scaffold(
        topBar = {
            StambhTopBar(config, language, themeMode, onToggleLanguage, onCycleTheme, showBack = true, titleOverride = s.inquiryForm, onBack = onBack)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).imePadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(s.fullName) }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("inquiry_name_input"))
                        OutlinedTextField(
                            value = phone,
                            onValueChange = {
                                phone = it.filter { c -> c.isDigit() || c == '+' }.take(15)
                                phoneError = null
                            },
                            label = { Text(s.phoneNumber) },
                            isError = phoneError != null,
                            supportingText = phoneError?.let { err -> { Text(err) } },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("inquiry_phone_input")
                        )
                        Text(s.selectClass, style = MaterialTheme.typography.labelMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            (7L..12L).forEach { cls ->
                                FilterChip(selected = studentClass == cls, onClick = { studentClass = cls }, label = { Text("$cls") })
                            }
                        }
                        extraLabels.forEach { fieldLabel ->
                            OutlinedTextField(
                                value = extraValues[fieldLabel] ?: "",
                                onValueChange = { extraValues[fieldLabel] = it },
                                label = { Text(fieldLabel) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text(s.messageHint) }, minLines = 3, modifier = Modifier.fillMaxWidth().testTag("inquiry_message_input"))
                        Button(
                            onClick = {
                                val normalizedPhone = InputValidator.normalizeIndianPhone(phone)
                                if (normalizedPhone == null) {
                                    phoneError = if (isHindi) "कृपया सही 10-अंकीय मोबाइल नंबर दर्ज करें"
                                    else "Please enter a valid 10-digit Indian mobile number"
                                    return@Button
                                }
                                if (name.isNotBlank()) {
                                    val extraStr = extraLabels.mapNotNull { lbl ->
                                        val v = extraValues[lbl]?.trim().orEmpty()
                                        if (v.isNotBlank()) "$lbl: $v" else null
                                    }.joinToString(" | ")
                                    onSubmitInquiry(name.trim(), normalizedPhone, studentClass, message.trim(), extraStr) {
                                        val waPhone = config.inquiryWhatsappPhone.ifBlank { config.primaryPhone }
                                        val waMsg = "नमस्ते ${config.instituteName}!\nनाम: ${name.trim()}\nकक्षा: $studentClass\nफोन: $normalizedPhone\n$extraStr\nसंदेश: ${message.trim()}"
                                        IntentActions.openWhatsApp(context, waPhone, waMsg)
                                        name = ""; phone = ""; message = ""; phoneError = null; extraValues.clear()
                                    }
                                }
                            },
                            enabled = name.isNotBlank() && phone.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_inquiry_button")
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(s.submitInquiry)
                        }
                    }
                }
            }

            if (myInquiries.isNotEmpty()) {
                item { Text(if (isHindi) "मेरी भेजी गई पूछताछ" else "My Submitted Inquiries", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                items(myInquiries, key = { it.id }) { inq ->
                    Card(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("${inq.studentName} (${if (isHindi) "कक्षा" else "Class"} ${inq.studentClass})", fontWeight = FontWeight.Bold)
                            Text(inq.message, style = MaterialTheme.typography.bodyMedium)
                            if (inq.extraAnswers.isNotBlank()) Text(inq.extraAnswers, style = MaterialTheme.typography.labelSmall)
                            Text(
                                text = if (inq.readMarked) (if (isHindi) "शिक्षक द्वारा पढ़ा गया ✓" else "Seen by Admin ✓")
                                else (if (isHindi) "समीक्षा हेतु प्रतीक्षारत" else "Pending review"),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (inq.readMarked) SuccessGreen else MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ToppersGalleryScreen(
    config: InstituteConfig,
    toppers: List<Topper>,
    gallery: List<GalleryItem>,
    language: AppLanguage,
    themeMode: ThemeMode,
    onToggleLanguage: () -> Unit,
    onCycleTheme: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val s = stringsFor(language, config.customLabels)
    val isHindi = language == AppLanguage.HINDI
    val context = LocalContext.current

    Scaffold(
        topBar = {
            StambhTopBar(config, language, themeMode, onToggleLanguage, onCycleTheme, showBack = true, titleOverride = s.toppersGallery, onBack = onBack)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (config.toppersEnabled) {
                item { Text(if (isHindi) "मेधावी विद्यार्थी एवं परिणाम" else "Toppers & Results", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                items(toppers.filter { it.studentConsentVerified }, key = { it.id }) { top ->
                    ElevatedCard(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (top.photoUrl.isNotBlank()) {
                                AsyncImage(model = top.photoUrl, contentDescription = top.studentName, contentScale = ContentScale.Crop, modifier = Modifier.size(60.dp).clip(RoundedCornerShape(12.dp)))
                            } else {
                                Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(56.dp)) {
                                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary) }
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(top.studentName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${if (isHindi) "कक्षा" else "Class"} ${top.studentClass} • ${top.board} (${top.year})", style = MaterialTheme.typography.bodySmall)
                                Text(if (isHindi) top.rankTitleHi else top.rankTitleEn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(10.dp)) {
                                Text(top.percentage, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                        }
                    }
                }
            }

            if (config.testimonials.isNotEmpty()) {
                item { Text(if (isHindi) "विद्यार्थी व अभिभावक अनुभव" else "Testimonials", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                items(config.testimonials, key = { it.id }) { tm ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("\"${if (isHindi) tm.quoteHi else tm.quoteEn}\"", style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(4.dp))
                            Text("— ${tm.studentName} (${tm.batchYear})", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (config.galleryEnabled) {
                item {
                    Spacer(Modifier.height(6.dp))
                    Text(if (isHindi) "संस्थान फोटो व वीडियो गैलरी" else "Institute Photo & Video Gallery", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                items(gallery, key = { it.id }) { item ->
                    Card(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                        Column {
                            if (item.imageUrl.isNotBlank()) {
                                AsyncImage(model = item.imageUrl, contentDescription = if (isHindi) item.titleHi else item.titleEn, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(180.dp))
                            }
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(if (isHindi) item.titleHi else item.titleEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${item.category} • ${item.mediaType}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (item.videoUrl.isNotBlank()) {
                                    FilledTonalButton(onClick = { IntentActions.openUrl(context, item.videoUrl) }) {
                                        Icon(Icons.Default.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (isHindi) "देखें" else "Watch")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DoubtsScreen(
    config: InstituteConfig,
    doubts: List<Doubt>,
    language: AppLanguage,
    themeMode: ThemeMode,
    onToggleLanguage: () -> Unit,
    onCycleTheme: () -> Unit,
    onSubmitDoubt: (subject: String, question: String, onSaved: () -> Unit) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val s = stringsFor(language, config.customLabels)
    val isHindi = language == AppLanguage.HINDI
    var subject by remember { mutableStateOf("Mathematics") }
    var question by remember { mutableStateOf("") }

    Scaffold(
        topBar = { StambhTopBar(config, language, themeMode, onToggleLanguage, onCycleTheme, showBack = true, titleOverride = s.askDoubt, onBack = onBack) }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).imePadding(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Card(shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text(if (isHindi) "विषय (Subject)" else "Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = question, onValueChange = { question = it }, label = { Text(if (isHindi) "अपना प्रश्न / शंका लिखें" else "Ask your academic question") }, minLines = 3, modifier = Modifier.fillMaxWidth().testTag("doubt_question_input"))
                        Button(
                            onClick = { if (question.isNotBlank()) onSubmitDoubt(subject, question) { question = "" } },
                            enabled = question.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_doubt_button")
                        ) { Text(if (isHindi) "शिक्षक को भेजें" else "Send to Teacher") }
                    }
                }
            }
            items(doubts, key = { it.id }) { d ->
                Card(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("${d.subject} • ${d.status}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(d.questionText, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        if (d.replyText.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(10.dp)) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("${if (isHindi) "शिक्षक उत्तर" else "Teacher Reply"} (${d.repliedBy}):", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    Text(d.replyText, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AttendanceScreen(
    config: InstituteConfig,
    records: List<AttendanceRecord>,
    language: AppLanguage,
    themeMode: ThemeMode,
    onToggleLanguage: () -> Unit,
    onCycleTheme: () -> Unit,
    onGenerateReportCard: (() -> Unit)? = null,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val s = stringsFor(language, config.customLabels)
    val isHindi = language == AppLanguage.HINDI

    Scaffold(
        topBar = { StambhTopBar(config, language, themeMode, onToggleLanguage, onCycleTheme, showBack = true, titleOverride = s.attendanceMarks, onBack = onBack) }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (onGenerateReportCard != null) {
                item {
                    Button(onClick = onGenerateReportCard, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (isHindi) "मेरा रिपोर्ट कार्ड PDF देखें / डाउनलोड करें" else "View My Report Card PDF")
                    }
                }
            }
            if (records.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(if (isHindi) "अभी उपस्थिति या टेस्ट रिपोर्ट कार्ड डेटा दर्ज नहीं है।" else "No attendance or test marks recorded yet.", modifier = Modifier.padding(20.dp))
                    }
                }
            } else {
                items(records, key = { it.id }) { r ->
                    Card(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(r.dateLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                if (r.testTitle.isNotBlank()) Text("${r.testTitle}: ${r.marksObtained}/${r.maxMarks}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                                if (r.remarks.isNotBlank()) Text(r.remarks, style = MaterialTheme.typography.bodySmall)
                            }
                            AssistChip(onClick = {}, label = { Text(if (r.present) (if (isHindi) "उपस्थित" else "Present") else (if (isHindi) "अनुपस्थित" else "Absent")) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FeeRecordsScreen(
    config: InstituteConfig,
    records: List<FeeRecord>,
    language: AppLanguage,
    themeMode: ThemeMode,
    onToggleLanguage: () -> Unit,
    onCycleTheme: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val isHindi = language == AppLanguage.HINDI
    Scaffold(
        topBar = { StambhTopBar(config, language, themeMode, onToggleLanguage, onCycleTheme, showBack = true, titleOverride = if (isHindi) "मेरी फीस एवं रसीद" else "My Fees & Receipts", onBack = onBack) }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (records.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(if (isHindi) config.feeInfoHi else config.feeInfoEn, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(6.dp))
                            Text(if (isHindi) "कार्यालय द्वारा रसीद दर्ज होते ही यहाँ दिखेगी।" else "Fee receipts recorded by office will appear here.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            } else {
                items(records, key = { it.id }) { fr ->
                    Card(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${if (isHindi) "रसीद" else "Receipt"} #${fr.receiptNumber}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("${if (isHindi) "कुल फीस" else "Total Fee"}: ₹${fr.totalFee} • ${if (isHindi) "जमा" else "Paid"}: ₹${fr.paidAmount} • ${if (isHindi) "बकाया" else "Due"}: ₹${fr.dueAmount}")
                            if (fr.lastPaidDate.isNotBlank()) Text("${if (isHindi) "तिथि" else "Date"}: ${fr.lastPaidDate}", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HolidaysScreen(
    config: InstituteConfig,
    language: AppLanguage,
    themeMode: ThemeMode,
    onToggleLanguage: () -> Unit,
    onCycleTheme: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val isHindi = language == AppLanguage.HINDI
    Scaffold(
        topBar = { StambhTopBar(config, language, themeMode, onToggleLanguage, onCycleTheme, showBack = true, titleOverride = if (isHindi) "छुट्टियाँ एवं कार्यक्रम" else "Holidays & Events", onBack = onBack) }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (config.holidays.isEmpty()) {
                item { Text(if (isHindi) "अभी कोई छुट्टी या कार्यक्रम सूचीबद्ध नहीं है।" else "No holidays or events listed yet.") }
            } else {
                items(config.holidays, key = { it.id }) { h ->
                    Card(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            AssistChip(onClick = {}, label = { Text(h.dateLabel) })
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(if (isHindi) h.titleHi else h.titleEn, fontWeight = FontWeight.Bold)
                                Text(h.eventType, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CustomPageScreen(
    page: CustomPage,
    config: InstituteConfig,
    language: AppLanguage,
    themeMode: ThemeMode,
    onToggleLanguage: () -> Unit,
    onCycleTheme: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val isHindi = language == AppLanguage.HINDI
    val context = LocalContext.current
    Scaffold(
        topBar = {
            StambhTopBar(config, language, themeMode, onToggleLanguage, onCycleTheme, showBack = true, titleOverride = if (isHindi) page.titleHi else page.titleEn, onBack = onBack)
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (page.imageUrl.isNotBlank()) {
                item {
                    AsyncImage(model = page.imageUrl, contentDescription = page.titleHi, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(16.dp)))
                }
            }
            item {
                Card(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(if (isHindi) page.titleHi else page.titleEn, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(if (isHindi) page.bodyHi else page.bodyEn, style = MaterialTheme.typography.bodyLarge)
                        if (page.pdfUrl.isNotBlank()) {
                            OutlinedButton(onClick = { IntentActions.openUrl(context, page.pdfUrl) }, modifier = Modifier.fillMaxWidth()) {
                                Text(if (isHindi) "PDF खोलें" else "Open PDF")
                            }
                        }
                        if (page.videoUrl.isNotBlank()) {
                            OutlinedButton(onClick = { IntentActions.openUrl(context, page.videoUrl) }, modifier = Modifier.fillMaxWidth()) {
                                Text(if (isHindi) "वीडियो देखें" else "Watch Video")
                            }
                        }
                        if (page.buttonUrl.isNotBlank()) {
                            Button(onClick = { IntentActions.openUrl(context, page.buttonUrl) }, modifier = Modifier.fillMaxWidth()) {
                                Text(page.buttonLabelHi.ifBlank { if (isHindi) "लिंक खोलें" else "Open Link" })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LegalInfoScreen(
    mode: String, // "privacy", "terms", "aboutApp"
    config: InstituteConfig,
    language: AppLanguage,
    themeMode: ThemeMode,
    onToggleLanguage: () -> Unit,
    onCycleTheme: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val s = stringsFor(language, config.customLabels)
    val isHindi = language == AppLanguage.HINDI
    val title = when (mode) {
        "terms" -> if (isHindi) "नियम और शर्तें" else "Terms & Conditions"
        "aboutApp" -> if (isHindi) "ऐप के बारे में" else "About App"
        else -> s.privacyPolicy
    }
    val body = when (mode) {
        "terms" -> if (isHindi) config.termsHi else config.termsEn
        "aboutApp" -> if (isHindi) config.aboutAppHi else config.aboutAppEn
        else -> if (isHindi) config.privacyPolicyHi else config.privacyPolicyEn
    }

    Scaffold(
        topBar = { StambhTopBar(config, language, themeMode, onToggleLanguage, onCycleTheme, showBack = true, titleOverride = title, onBack = onBack) }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp)) {
            item {
                Card(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(body, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}
