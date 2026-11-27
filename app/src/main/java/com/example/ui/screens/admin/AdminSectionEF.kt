package com.example.ui.screens.admin

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.viewmodel.MainViewModel
import java.util.Locale

@Composable
fun AdminSectionE(
    draft: InstituteConfig,
    vm: MainViewModel,
    books: List<BookItem>,
    ncertLinks: List<NcertOfficialLink>,
    quizzes: List<QuizItem>
) {
    // Single/Multi PDF state
    var editBookId by remember { mutableStateOf("") }
    var titleHi by remember { mutableStateOf("") }
    var titleEn by remember { mutableStateOf("") }
    var sClass by remember { mutableLongStateOf(10L) }
    var subject by remember { mutableStateOf("Mathematics") }
    var chapter by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("STAMBH Faculty") }
    var bookType by remember { mutableStateOf("NOTES") }
    var board by remember { mutableStateOf("BSEB & CBSE") }
    var tagsCsv by remember { mutableStateOf("") }
    var mediaType by remember { mutableStateOf("PDF") }
    var pdfUrl by remember { mutableStateOf("") }
    var mediaUrl by remember { mutableStateOf("") }
    var descHi by remember { mutableStateOf("") }
    var allowRead by remember { mutableStateOf(true) }
    var allowDownload by remember { mutableStateOf(true) }
    var visibilityScope by remember { mutableStateOf("ALL") }
    var accessPasscode by remember { mutableStateOf("") }
    var allowedBatch by remember { mutableStateOf("") }
    var bookStatus by remember { mutableStateOf("PUBLISHED") }
    var enableWatermark by remember { mutableStateOf(true) }
    var blockScreenshots by remember { mutableStateOf(false) }
    var blockCopy by remember { mutableStateOf(false) }
    var pinned by remember { mutableStateOf(false) }
    var newBadge by remember { mutableStateOf(true) }
    var versionNo by remember { mutableLongStateOf(1L) }
    var linkedQuizId by remember { mutableStateOf("") }
    var ncertConfirmed by remember { mutableStateOf(false) }
    var pickedPdfUri by remember { mutableStateOf<Uri?>(null) }

    val singlePdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) pickedPdfUri = uri
    }
    val multiPdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) {
            val isNcert = bookType.equals("NCERT", ignoreCase = true)
            if (isNcert && !ncertConfirmed) {
                vm.showMessage("NCERT के लिए नीचे 'NCERT से अनुमति ली है' चेकबॉक्स अनिवार्य है!")
            } else {
                vm.saveBatchBooksAdmin(uris, sClass, subject, bookType, ncertConfirmed) {}
            }
        }
    }

    // NCERT Link state
    var ncClass by remember { mutableLongStateOf(10L) }
    var ncSubj by remember { mutableStateOf("Mathematics") }
    var ncTitleHi by remember { mutableStateOf("") }
    var ncTitleEn by remember { mutableStateOf("") }
    var ncUrl by remember { mutableStateOf("https://ncert.nic.in/textbook.php") }

    val totalUsedMb = remember(books) { books.sumOf { if (it.fileSizeMb > 0.0) it.fileSizeMb else 1.5 } }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AdminSectionCard(
            title = "E1. लाइब्रेरी कोटा, श्रेणियाँ व विश्लेषण",
            subtitle = "स्टोरेज उपयोग देखें और कस्टम कक्षा/श्रेणियाँ बदलें।"
        ) {
            val pct = (totalUsedMb / draft.storageQuotaMb.coerceAtLeast(100)).toFloat().coerceIn(0f, 1f)
            Text(
                "अनुमानित स्टोरेज उपयोग: ${String.format(Locale.US, "%.1f", totalUsedMb)} MB / ${draft.storageQuotaMb} MB",
                fontWeight = FontWeight.Bold
            )
            LinearProgressIndicator(progress = { pct }, modifier = Modifier.fillMaxWidth())
            if (pct > 0.8f) {
                Text("चेतावनी: स्टोरेज कोटा 80% से अधिक भर गया है!", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
            }
            AdminField(draft.customBookCategoriesCsv, { v -> vm.updateDraftConfig { it.copy(customBookCategoriesCsv = v) } }, "कस्टम श्रेणियाँ (comma-separated)")
            AdminField(draft.customClassesCsv, { v -> vm.updateDraftConfig { it.copy(customClassesCsv = v) } }, "कस्टम कक्षाएँ (e.g. 7,8,9,10,11,12)")
            AdminField(draft.storageQuotaMb.toString(), { v -> vm.updateDraftConfig { it.copy(storageQuotaMb = v.toLongOrNull() ?: 1024L) } }, "स्टोरेज कोटा सीमा (MB)")
        }

        AdminSectionCard(
            title = "E2. PDF / किताब / वीडियो / ऑडियो अपलोड एवं सुरक्षा",
            subtitle = "फ़ोन से PDF चुनकर सीधे Firebase Storage में अपलोड करें (सभी विद्यार्थियों तक अपने आप पहुँचेगी) या Drive/HTTPS URL जोड़ें।"
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(
                    onClick = {
                        vm.markExternalPickerLaunched()
                        singlePdfPicker.launch(arrayOf("application/pdf"))
                    },
                    modifier = Modifier.weight(1f)
                ) { Text(if (pickedPdfUri != null) "PDF चुनी ✓ (क्लाउड अपलोड)" else "1 PDF अपलोड") }
                FilledTonalButton(
                    onClick = {
                        vm.markExternalPickerLaunched()
                        multiPdfPicker.launch(arrayOf("application/pdf"))
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("अनेक PDF क्लाउड") }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("PDF", "VIDEO", "AUDIO").forEach { mt ->
                    FilterChip(selected = mediaType == mt, onClick = { mediaType = mt }, label = { Text(mt) })
                }
            }
            AdminField(titleHi, { titleHi = it }, "शीर्षक (हिंदी)")
            AdminField(titleEn, { titleEn = it }, "Title (English)")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = sClass.toString(), onValueChange = { sClass = it.toLongOrNull() ?: 10L }, label = { Text("Class") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, modifier = Modifier.weight(1.4f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = chapter, onValueChange = { chapter = it }, label = { Text("अध्याय") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("लेखक / स्रोत") }, modifier = Modifier.weight(1f))
            }
            AdminField(board, { board = it }, "बोर्ड (BSEB & CBSE)")
            AdminField(tagsCsv, { tagsCsv = it }, "टैग्स (comma-separated)")

            Text("श्रेणी (Book Type)", style = MaterialTheme.typography.labelLarge)
            val cats = draft.customBookCategoriesCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(cats) { c ->
                    FilterChip(selected = bookType == c, onClick = { bookType = c }, label = { Text(c) })
                }
            }

            if (bookType.equals("NCERT", ignoreCase = true)) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            "कॉपीराइट नियम: NCERT PDF अपलोड करने से पहले आधिकारिक अनुमति आवश्यक है; अन्यथा नीचे E3 से आधिकारिक ncert.nic.in लिंक जोड़ें।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = ncertConfirmed, onCheckedChange = { ncertConfirmed = it })
                            Text("NCERT से अनुमति ली है", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            AdminField(pdfUrl, { pdfUrl = it }, "PDF / Google Drive Direct URL")
            if (mediaType != "PDF") {
                AdminField(mediaUrl, { mediaUrl = it }, "$mediaType URL (YouTube / MP4 / MP3)")
            }
            AdminField(descHi, { descHi = it }, "विवरण (Description)")

            HorizontalDivider()
            Text("अधिकार, दृश्यता व सुरक्षा", fontWeight = FontWeight.Bold)
            AdminSettingSwitch("इन-ऐप पढ़ना चालू (Allow Read)", checked = allowRead, onCheckedChange = { allowRead = it })
            AdminSettingSwitch("ऑफ़लाइन डाउनलोड की अनुमति (Allow Download)", checked = allowDownload, onCheckedChange = { allowDownload = it })

            Text("किसको दिखे (Visibility Scope)", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("ALL", "CLASS", "BATCH", "PASSCODE", "SELECTED_STUDENTS")) { sc ->
                    FilterChip(selected = visibilityScope == sc, onClick = { visibilityScope = sc }, label = { Text(sc) })
                }
            }
            if (visibilityScope == "PASSCODE") {
                AdminField(accessPasscode, { accessPasscode = it }, "किताब पासकोड सेट करें")
            }
            if (visibilityScope == "BATCH") {
                AdminField(allowedBatch, { allowedBatch = it }, "लक्षित बैच नाम (e.g. Morning 7 AM)")
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("PUBLISHED", "DRAFT", "TRASH").forEach { st ->
                    FilterChip(selected = bookStatus == st, onClick = { bookStatus = st }, label = { Text(st) })
                }
            }

            AdminSettingSwitch("वॉटरमार्क (नाम + फोन + लोगो)", checked = enableWatermark, onCheckedChange = { enableWatermark = it })
            AdminSettingSwitch("स्क्रीनशॉट/स्क्रीन रिकॉर्डिंग रोकें (FLAG_SECURE)", checked = blockScreenshots, onCheckedChange = { blockScreenshots = it })
            AdminSettingSwitch("टेक्स्ट कॉपी रोकें", checked = blockCopy, onCheckedChange = { blockCopy = it })
            AdminSettingSwitch("शीर्ष पर पिन करें (Pin)", checked = pinned, onCheckedChange = { pinned = it })
            AdminSettingSwitch("'NEW' बैज दिखाएँ", checked = newBadge, onCheckedChange = { newBadge = it })

            if (quizzes.isNotEmpty()) {
                Text("अध्याय से जुड़ा क्विज़ चुनें", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item { FilterChip(selected = linkedQuizId.isBlank(), onClick = { linkedQuizId = "" }, label = { Text("कोई नहीं") }) }
                    items(quizzes) { qz ->
                        FilterChip(selected = linkedQuizId == qz.id, onClick = { linkedQuizId = qz.id }, label = { Text(qz.titleHi.take(18)) })
                    }
                }
            }

            val isNcertBlocked = bookType.equals("NCERT", ignoreCase = true) && !ncertConfirmed
            Button(
                onClick = {
                    val b = BookItem(
                        id = editBookId,
                        titleHi = titleHi,
                        titleEn = titleEn.ifBlank { titleHi },
                        studentClass = sClass,
                        subject = subject,
                        chapter = chapter,
                        authorSource = author,
                        bookType = bookType,
                        board = board,
                        tagsCsv = tagsCsv,
                        pdfUrl = pdfUrl,
                        mediaType = mediaType,
                        mediaUrl = mediaUrl,
                        descriptionHi = descHi,
                        descriptionEn = descHi,
                        allowRead = allowRead,
                        allowDownload = allowDownload,
                        visibilityScope = visibilityScope,
                        accessPasscode = accessPasscode,
                        allowedBatch = allowedBatch,
                        status = bookStatus,
                        enableWatermark = enableWatermark,
                        blockScreenshots = blockScreenshots,
                        blockCopy = blockCopy,
                        pinned = pinned,
                        newBadge = newBadge,
                        versionNumber = versionNo,
                        linkedQuizId = linkedQuizId,
                        ncertPermissionConfirmed = ncertConfirmed
                    )
                    vm.saveBookAdmin(b, pickedPdfUri) {
                        editBookId = ""; titleHi = ""; titleEn = ""; pdfUrl = ""; mediaUrl = ""; pickedPdfUri = null
                    }
                },
                enabled = titleHi.isNotBlank() && !isNcertBlocked,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (editBookId.isBlank()) "किताब प्रकाशित / सेव करें" else "किताब अपडेट करें (v${versionNo + 1})") }

            HorizontalDivider()
            Text("मौजूदा किताबें (${books.size})", fontWeight = FontWeight.Bold)
            books.forEach { b ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))) {
                    Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${b.titleHi} [${b.status}]", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                            Text("Class ${b.studentClass} • Read: ${b.readCount} • DL: ${b.downloadCount} • Min: ${b.totalReadMinutes}", style = MaterialTheme.typography.labelSmall)
                        }
                        TextButton(onClick = {
                            editBookId = b.id; titleHi = b.titleHi; titleEn = b.titleEn; sClass = b.studentClass
                            subject = b.subject; chapter = b.chapter; author = b.authorSource; bookType = b.bookType
                            board = b.board; tagsCsv = b.tagsCsv; mediaType = b.mediaType; pdfUrl = b.pdfUrl
                            mediaUrl = b.mediaUrl; descHi = b.descriptionHi; allowRead = b.allowRead
                            allowDownload = b.allowDownload; visibilityScope = b.visibilityScope
                            accessPasscode = b.accessPasscode; allowedBatch = b.allowedBatch; bookStatus = b.status
                            enableWatermark = b.enableWatermark; blockScreenshots = b.blockScreenshots
                            blockCopy = b.blockCopy; pinned = b.pinned; newBadge = b.newBadge
                            versionNo = b.versionNumber; linkedQuizId = b.linkedQuizId
                            ncertConfirmed = b.ncertPermissionConfirmed
                        }) { Text("Edit") }
                        if (b.status != "TRASH") {
                            IconButton(onClick = { vm.moveBookStatusAdmin(b, "TRASH") }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Move to Trash")
                            }
                        } else {
                            IconButton(onClick = { vm.moveBookStatusAdmin(b, "PUBLISHED") }) {
                                Icon(Icons.Default.RestoreFromTrash, contentDescription = "Restore")
                            }
                            IconButton(onClick = { vm.deleteBookAdmin(b.id) }) {
                                Icon(Icons.Default.DeleteForever, contentDescription = "Delete Forever", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        AdminSectionCard(
            title = "E3. आधिकारिक NCERT लिंक अनुभाग (कॉपीराइट सुरक्षित)",
            subtitle = "ncert.nic.in / DIKSHA के आधिकारिक लिंक कक्षा व विषय-वार जोड़ें या बदलें।"
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = ncClass.toString(), onValueChange = { ncClass = it.toLongOrNull() ?: 10L }, label = { Text("Class") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = ncSubj, onValueChange = { ncSubj = it }, label = { Text("Subject") }, modifier = Modifier.weight(1.4f))
            }
            AdminField(ncTitleHi, { ncTitleHi = it }, "अध्याय / पुस्तक शीर्षक (हिंदी)")
            AdminField(ncTitleEn, { ncTitleEn = it }, "Title (English)")
            AdminField(ncUrl, { ncUrl = it }, "Official NCERT URL")
            Button(onClick = {
                if (ncTitleHi.isNotBlank() && ncUrl.isNotBlank()) {
                    vm.saveNcertLinkAdmin(
                        NcertOfficialLink(studentClass = ncClass, subject = ncSubj, chapterTitleHi = ncTitleHi, chapterTitleEn = ncTitleEn.ifBlank { ncTitleHi }, officialUrl = ncUrl)
                    ) { ncTitleHi = ""; ncTitleEn = "" }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("आधिकारिक NCERT लिंक जोड़ें") }
            ncertLinks.forEach { nl ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Class ${nl.studentClass} • ${nl.chapterTitleHi}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    IconButton(onClick = { vm.deleteNcertLinkAdmin(nl.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminSectionF(
    vm: MainViewModel,
    quizzes: List<QuizItem>,
    reports: List<QuizReport>
) {
    val clipboard = LocalClipboardManager.current
    var titleHi by remember { mutableStateOf("") }
    var titleEn by remember { mutableStateOf("") }
    var qClass by remember { mutableLongStateOf(10L) }
    var subject by remember { mutableStateOf("Mathematics") }
    var chapter by remember { mutableStateOf("") }
    var difficulty by remember { mutableStateOf("MEDIUM") }
    var durationMin by remember { mutableLongStateOf(15L) }
    var perQSec by remember { mutableLongStateOf(0L) }
    var marksPerQ by remember { mutableLongStateOf(1L) }
    var negMarks by remember { mutableStateOf("0.0") }
    var shuffleQ by remember { mutableStateOf(true) }
    var shuffleOpt by remember { mutableStateOf(true) }
    var maxAttempts by remember { mutableLongStateOf(0L) }
    var passPct by remember { mutableLongStateOf(33L) }
    var targetBatch by remember { mutableStateOf("ALL") }
    var liveTest by remember { mutableStateOf(false) }
    var showResultImm by remember { mutableStateOf(true) }
    var showAnswers by remember { mutableStateOf(true) }
    var leaderboardEn by remember { mutableStateOf(true) }
    var certEnabled by remember { mutableStateOf(true) }
    var dailyChallenge by remember { mutableStateOf(false) }

    // Question list builder inside quiz
    val questionDrafts = remember { mutableStateListOf<QuizQuestion>() }
    var qTextHi by remember { mutableStateOf("") }
    var qTextEn by remember { mutableStateOf("") }
    var qImgUrl by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var multiSelect by remember { mutableStateOf(false) }
    var correctIdx by remember { mutableLongStateOf(0L) }
    var correctMultiSet by remember { mutableStateOf(setOf(0L)) }
    var expHi by remember { mutableStateOf("") }

    val quizImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            vm.uploadAdminImage(uri, folder = "quiz", fileKey = "q_${System.currentTimeMillis()}") { cloudUrl ->
                qImgUrl = cloudUrl
            }
        }
    }

    // CSV & Auto-quiz
    var csvText by remember { mutableStateOf("") }
    var autoCount by remember { mutableStateOf("10") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AdminSectionCard(
            title = "F1. क्विज़ निर्माता (कई प्रश्न, इमेज, टाइमर, निगेटिव मार्किंग, प्रमाणपत्र)",
            subtitle = "पूरा क्विज़ बनाएँ — एक से अधिक सही उत्तर, प्रति-प्रश्न टाइमर, प्रयास सीमा व तुरंत/देर से परिणाम।"
        ) {
            AdminField(titleHi, { titleHi = it }, "क्विज़ शीर्षक (हिंदी)")
            AdminField(titleEn, { titleEn = it }, "Quiz Title (English)")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = qClass.toString(), onValueChange = { qClass = it.toLongOrNull() ?: 10L }, label = { Text("Class") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, modifier = Modifier.weight(1.4f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = chapter, onValueChange = { chapter = it }, label = { Text("अध्याय") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = targetBatch, onValueChange = { targetBatch = it }, label = { Text("Target Batch (ALL)") }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("EASY", "MEDIUM", "HARD").forEach { d ->
                    FilterChip(selected = difficulty == d, onClick = { difficulty = d }, label = { Text(d) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = durationMin.toString(), onValueChange = { durationMin = it.toLongOrNull() ?: 10L }, label = { Text("कुल मिनट") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = perQSec.toString(), onValueChange = { perQSec = it.toLongOrNull() ?: 0L }, label = { Text("प्रति प्रश्न सेकंड (0=बंद)") }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = marksPerQ.toString(), onValueChange = { marksPerQ = it.toLongOrNull() ?: 1L }, label = { Text("सही अंक") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = negMarks, onValueChange = { negMarks = it }, label = { Text("निगेटिव अंक (e.g. 0.25)") }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = maxAttempts.toString(), onValueChange = { maxAttempts = it.toLongOrNull() ?: 0L }, label = { Text("अधिकतम प्रयास (0=असीमित)") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = passPct.toString(), onValueChange = { passPct = it.toLongOrNull() ?: 33L }, label = { Text("उत्तीर्ण % (Pass %)") }, modifier = Modifier.weight(1f))
            }
            AdminSettingSwitch("प्रश्नों का क्रम बदलें (Shuffle Questions)", checked = shuffleQ, onCheckedChange = { shuffleQ = it })
            AdminSettingSwitch("विकल्प क्रम बदलें (Shuffle Options)", checked = shuffleOpt, onCheckedChange = { shuffleOpt = it })
            AdminSettingSwitch("लाइव टेस्ट मोड (Live Test)", checked = liveTest, onCheckedChange = { liveTest = it })
            AdminSettingSwitch("आज का डेली चैलेंज (Daily Challenge)", checked = dailyChallenge, onCheckedChange = { dailyChallenge = it })
            AdminSettingSwitch("जमा करते ही परिणाम दिखाएँ", checked = showResultImm, onCheckedChange = { showResultImm = it })
            AdminSettingSwitch("सही उत्तर व व्याख्या दिखाएँ", checked = showAnswers, onCheckedChange = { showAnswers = it })
            AdminSettingSwitch("लीडरबोर्ड चालू", checked = leaderboardEn, onCheckedChange = { leaderboardEn = it })
            AdminSettingSwitch("पास होने पर प्रमाणपत्र (Certificate)", checked = certEnabled, onCheckedChange = { certEnabled = it })

            HorizontalDivider()
            Text("प्रश्न जोड़ें (अभी जुड़े प्रश्न: ${questionDrafts.size})", fontWeight = FontWeight.Bold)
            AdminField(qTextHi, { qTextHi = it }, "प्रश्न (हिंदी)")
            AdminField(qTextEn, { qTextEn = it }, "Question (English)")
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = qImgUrl,
                    onValueChange = { qImgUrl = it },
                    label = { Text("Question Image URL (Optional)") },
                    modifier = Modifier.weight(1f)
                )
                FilledTonalIconButton(onClick = {
                    vm.markExternalPickerLaunched()
                    quizImagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Icon(Icons.Default.PhotoLibrary, contentDescription = "Pick Question Image") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("विकल्प A") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("विकल्प B") }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("विकल्प C") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("विकल्प D") }, modifier = Modifier.weight(1f))
            }
            AdminSettingSwitch("एक से अधिक सही उत्तर (Multi-Select)", checked = multiSelect, onCheckedChange = { multiSelect = it })
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(0L to "A", 1L to "B", 2L to "C", 3L to "D").forEach { (idx, lbl) ->
                    val sel = if (multiSelect) idx in correctMultiSet else correctIdx == idx
                    FilterChip(
                        selected = sel,
                        onClick = {
                            if (multiSelect) {
                                correctMultiSet = if (idx in correctMultiSet && correctMultiSet.size > 1) correctMultiSet - idx else correctMultiSet + idx
                            } else correctIdx = idx
                        },
                        label = { Text("सही: $lbl") }
                    )
                }
            }
            AdminField(expHi, { expHi = it }, "व्याख्या (Explanation)")
            FilledTonalButton(onClick = {
                if (qTextHi.isNotBlank() && optA.isNotBlank() && optB.isNotBlank()) {
                    val opts = listOf(optA, optB, optC.ifBlank { "None" }, optD.ifBlank { "All" })
                    questionDrafts.add(
                        QuizQuestion(
                            questionHi = qTextHi,
                            questionEn = qTextEn.ifBlank { qTextHi },
                            optionsHi = opts,
                            optionsEn = opts,
                            correctIndex = correctIdx,
                            correctIndices = if (multiSelect) correctMultiSet.toList() else listOf(correctIdx),
                            multiSelect = multiSelect,
                            difficulty = difficulty,
                            explanationHi = expHi,
                            explanationEn = expHi,
                            imageUrl = qImgUrl
                        )
                    )
                    qTextHi = ""; qTextEn = ""; qImgUrl = ""; optA = ""; optB = ""; optC = ""; optD = ""; expHi = ""
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("+ इस प्रश्न को क्विज़ में जोड़ें") }

            Button(
                onClick = {
                    if (titleHi.isNotBlank() && questionDrafts.isNotEmpty()) {
                        vm.saveQuizAdmin(
                            QuizItem(
                                titleHi = titleHi,
                                titleEn = titleEn.ifBlank { titleHi },
                                studentClass = qClass,
                                subject = subject,
                                chapter = chapter,
                                difficulty = difficulty,
                                durationMinutes = durationMin,
                                perQuestionSeconds = perQSec,
                                marksPerCorrect = marksPerQ,
                                negativeMarks = negMarks.toDoubleOrNull() ?: 0.0,
                                shuffleQuestions = shuffleQ,
                                shuffleOptions = shuffleOpt,
                                maxAttempts = maxAttempts,
                                passMarksPercent = passPct,
                                liveTest = liveTest,
                                targetBatch = targetBatch,
                                showResultImmediately = showResultImm,
                                showCorrectAnswers = showAnswers,
                                leaderboardEnabled = leaderboardEn,
                                certificateEnabled = certEnabled,
                                dailyChallenge = dailyChallenge,
                                questions = questionDrafts.toList()
                            )
                        ) { titleHi = ""; titleEn = ""; questionDrafts.clear() }
                    }
                },
                enabled = titleHi.isNotBlank() && questionDrafts.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("क्विज़ प्रकाशित करें (${questionDrafts.size} प्रश्न)") }
        }

        AdminSectionCard(
            title = "F2. CSV इम्पोर्ट/एक्सपोर्ट व ऑटो-क्विज़ जनरेटर",
            subtitle = "मौजूदा प्रश्न बैंक से तुरंत क्विज़ बनाएँ या CSV से 100+ प्रश्न जोड़ें।"
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = autoCount, onValueChange = { autoCount = it.filter { c -> c.isDigit() } }, label = { Text("प्रश्न संख्या") }, modifier = Modifier.weight(1f))
                Button(onClick = {
                    vm.generateAutoQuizFromBank(titleHi, titleEn, qClass, subject, autoCount.toIntOrNull() ?: 10) {}
                }, modifier = Modifier.weight(1.4f)) { Text("ऑटो-क्विज़ बनाएँ") }
            }
            HorizontalDivider()
            AdminField(csvText, { csvText = it }, "CSV पेस्ट करें (questionHi|questionEn|opt1|opt2|opt3|opt4|correctIdx|exp)", minLines = 3)
            FilledTonalButton(onClick = {
                if (csvText.isNotBlank()) {
                    vm.importQuizCsvAdmin(titleHi.ifBlank { "CSV Quiz" }, titleEn.ifBlank { "CSV Quiz" }, qClass, subject, difficulty, csvText) { csvText = "" }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("CSV से क्विज़ बनाएँ") }

            HorizontalDivider()
            Text("मौजूदा क्विज़ (${quizzes.size}) — कॉपी / एक्सपोर्ट / डिलीट", fontWeight = FontWeight.Bold)
            quizzes.forEach { qz ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${qz.titleHi} (${qz.questions.size} Qs)", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    IconButton(onClick = { vm.duplicateQuizAdmin(qz) }) { Icon(Icons.Default.ContentCopy, contentDescription = "Duplicate") }
                    IconButton(onClick = {
                        clipboard.setText(AnnotatedString(vm.exportQuizQuestionsCsv(qz)))
                        vm.showMessage("क्विज़ प्रश्न CSV कॉपी हुए ✓")
                    }) { Icon(Icons.Default.Download, contentDescription = "Export CSV") }
                    IconButton(onClick = { vm.deleteQuizAdmin(qz.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error) }
                }
            }
        }

        AdminSectionCard(
            title = "F3. विद्यार्थी क्विज़ रिपोर्ट व सबसे ज़्यादा गलत प्रश्न",
            subtitle = "सभी परिणाम व कठिन प्रश्नों का विश्लेषण देखें।"
        ) {
            FilledTonalButton(onClick = {
                clipboard.setText(AnnotatedString(vm.exportQuizReportsCsv()))
                vm.showMessage("क्विज़ रिपोर्ट CSV कॉपी हुई ✓")
            }, modifier = Modifier.fillMaxWidth()) { Text("सभी रिपोर्ट CSV कॉपी करें") }

            val mostMissed = remember(reports) {
                reports.flatMap { r -> r.wrongQuestionIndices.map { idx -> r.quizTitle to (idx + 1) } }
                    .groupingBy { it }
                    .eachCount()
                    .entries
                    .sortedByDescending { it.value }
                    .take(5)
            }
            if (mostMissed.isNotEmpty()) {
                Text("सबसे ज़्यादा गलत प्रश्न (Most Missed):", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                mostMissed.forEach { (pair, cnt) ->
                    Text("• ${pair.first} — प्रश्न #${pair.second} ($cnt बार गलत)", style = MaterialTheme.typography.bodySmall)
                }
            }
            reports.take(12).forEach { r ->
                Text("${r.studentName} • ${r.quizTitle}: ${r.score}%", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
