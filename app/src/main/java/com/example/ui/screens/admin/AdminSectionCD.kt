package com.example.ui.screens.admin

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DefaultSeedData
import com.example.i18n.customizableLabelKeys
import com.example.model.*
import com.example.ui.viewmodel.MainViewModel

@Composable
fun AdminSectionC(
    draft: InstituteConfig,
    vm: MainViewModel,
    notices: List<Notice>,
    teachers: List<Teacher>,
    toppers: List<Topper>,
    gallery: List<GalleryItem>,
    quotes: List<QuoteItem>
) {
    var labelSearch by remember { mutableStateOf("") }

    // Batch editor state
    var batchNameHi by remember { mutableStateOf("") }
    var batchNameEn by remember { mutableStateOf("") }
    var batchTime by remember { mutableStateOf("") }
    var batchStart by remember { mutableStateOf("") }
    var batchFee by remember { mutableStateOf("") }

    // Fee row editor state
    var feeClass by remember { mutableStateOf("10") }
    var feeCourse by remember { mutableStateOf("") }
    var feeAmt by remember { mutableStateOf("") }
    var feeDisc by remember { mutableStateOf("") }

    // Holiday/Event editor
    var holDate by remember { mutableStateOf("") }
    var holTitleHi by remember { mutableStateOf("") }
    var holTitleEn by remember { mutableStateOf("") }
    var holType by remember { mutableStateOf("HOLIDAY") }

    // Notice editor
    var notTitleHi by remember { mutableStateOf("") }
    var notTitleEn by remember { mutableStateOf("") }
    var notBodyHi by remember { mutableStateOf("") }
    var notBodyEn by remember { mutableStateOf("") }
    var notCat by remember { mutableStateOf("GENERAL") }
    var notPinned by remember { mutableStateOf(false) }

    // Quote editor
    var qtHi by remember { mutableStateOf("") }
    var qtEn by remember { mutableStateOf("") }
    var qtAuthor by remember { mutableStateOf("") }

    // Study Material / Timetable / Homework editor
    var matTitleHi by remember { mutableStateOf("") }
    var matTitleEn by remember { mutableStateOf("") }
    var matType by remember { mutableStateOf("TIMETABLE") }
    var matClass by remember { mutableLongStateOf(10L) }
    var matSubject by remember { mutableStateOf("Mathematics") }
    var matContentHi by remember { mutableStateOf("") }
    var matPdfUrl by remember { mutableStateOf("") }

    // FAQ editor
    var faqQHi by remember { mutableStateOf("") }
    var faqQEn by remember { mutableStateOf("") }
    var faqAHi by remember { mutableStateOf("") }
    var faqAEn by remember { mutableStateOf("") }

    // Teacher editor
    var tId by remember { mutableStateOf("") }
    var tName by remember { mutableStateOf("") }
    var tRoleHi by remember { mutableStateOf("") }
    var tRoleEn by remember { mutableStateOf("") }
    var tSubjHi by remember { mutableStateOf("") }
    var tQual by remember { mutableStateOf("") }
    var tExp by remember { mutableStateOf("") }
    var tBioHi by remember { mutableStateOf("") }
    var tPhone by remember { mutableStateOf("") }
    var tShowPhone by remember { mutableStateOf(true) }
    var tPhoto by remember { mutableStateOf("") }

    // Topper editor
    var topName by remember { mutableStateOf("") }
    var topClass by remember { mutableLongStateOf(10L) }
    var topBoard by remember { mutableStateOf("BSEB") }
    var topPct by remember { mutableStateOf("") }
    var topYear by remember { mutableStateOf("2026") }
    var topRankHi by remember { mutableStateOf("") }
    var topPhoto by remember { mutableStateOf("") }
    var topConsent by remember { mutableStateOf(false) }

    // Testimonial editor
    var testName by remember { mutableStateOf("") }
    var testYear by remember { mutableStateOf("2026 Batch") }
    var testQuoteHi by remember { mutableStateOf("") }
    var testQuoteEn by remember { mutableStateOf("") }

    // Gallery editor
    var galTitleHi by remember { mutableStateOf("") }
    var galTitleEn by remember { mutableStateOf("") }
    var galCat by remember { mutableStateOf("Classroom") }
    var galType by remember { mutableStateOf("PHOTO") }
    var galImg by remember { mutableStateOf("") }
    var galVideo by remember { mutableStateOf("") }

    // Custom Page editor
    var pgTitleHi by remember { mutableStateOf("") }
    var pgTitleEn by remember { mutableStateOf("") }
    var pgBodyHi by remember { mutableStateOf("") }
    var pgBodyEn by remember { mutableStateOf("") }
    var pgImg by remember { mutableStateOf("") }
    var pgBtnLabel by remember { mutableStateOf("") }
    var pgBtnUrl by remember { mutableStateOf("") }
    var pgPdfUrl by remember { mutableStateOf("") }
    var pgVideoUrl by remember { mutableStateOf("") }
    var pgShowMenu by remember { mutableStateOf(true) }
    var pgShowHome by remember { mutableStateOf(true) }

    // Custom Button Card editor
    var cbTitleHi by remember { mutableStateOf("") }
    var cbTitleEn by remember { mutableStateOf("") }
    var cbSubHi by remember { mutableStateOf("") }
    var cbType by remember { mutableStateOf("URL") }
    var cbTarget by remember { mutableStateOf("") }

    var mediaPickTarget by remember { mutableStateOf("") }
    var pdfPickTarget by remember { mutableStateOf("") }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val target = mediaPickTarget
            vm.uploadAdminImage(uri, folder = target.ifBlank { "media" }, fileKey = "${target}_${System.currentTimeMillis()}") { cloudUrl ->
                when (target) {
                    "teacher" -> tPhoto = cloudUrl
                    "topper" -> topPhoto = cloudUrl
                    "gallery" -> galImg = cloudUrl
                    "page" -> pgImg = cloudUrl
                }
            }
        }
    }
    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val target = pdfPickTarget
            vm.uploadAdminPdfUrl(uri, fileKey = "${target}_${System.currentTimeMillis()}") { info ->
                when (target) {
                    "material" -> matPdfUrl = info.downloadUrl
                    "page" -> pgPdfUrl = info.downloadUrl
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AdminSectionCard(
            title = "C1. ऐप के सभी टेक्स्ट और लेबल (हिंदी/English शब्दकोश)",
            subtitle = "ऐप में दिखने वाले किसी भी बटन, शीर्षक या टैब का हिंदी व अंग्रेज़ी पाठ बदलें।",
            initiallyExpanded = false
        ) {
            AdminField(labelSearch, { labelSearch = it }, "लेबल खोजें (Search label key)...")
            val keys = customizableLabelKeys.filter {
                labelSearch.isBlank() ||
                    it.first.contains(labelSearch, ignoreCase = true) ||
                    it.second.contains(labelSearch, ignoreCase = true)
            }
            keys.forEach { (key, desc) ->
                Text("$desc [$key]", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = draft.customLabels["${key}_hi"] ?: "",
                        onValueChange = { v ->
                            val upd = draft.customLabels.toMutableMap().apply { put("${key}_hi", v) }
                            vm.updateDraftConfig { it.copy(customLabels = upd) }
                        },
                        label = { Text("हिंदी") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = draft.customLabels["${key}_en"] ?: "",
                        onValueChange = { v ->
                            val upd = draft.customLabels.toMutableMap().apply { put("${key}_en", v) }
                            vm.updateDraftConfig { it.copy(customLabels = upd) }
                        },
                        label = { Text("English") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        AdminSectionCard(
            title = "C2. संस्था परिचय, कक्षाएँ, विषय, बैच और फीस तालिका",
            subtitle = "संस्था का विवरण, बैच समय, परीक्षा लक्ष्य व कोर्स-वार फीस तालिका जोड़ें।"
        ) {
            AdminField(draft.aboutHi, { v -> vm.updateDraftConfig { it.copy(aboutHi = v) } }, "संस्था के बारे में (हिंदी)", minLines = 2)
            AdminField(draft.aboutEn, { v -> vm.updateDraftConfig { it.copy(aboutEn = v) } }, "About Institute (English)", minLines = 2)
            AdminField(draft.classesRangeText, { v -> vm.updateDraftConfig { it.copy(classesRangeText = v) } }, "कक्षाएँ व बोर्ड (e.g. 7 से 12 (BSEB & CBSE))")
            AdminField(draft.subjectsCsv, { v -> vm.updateDraftConfig { it.copy(subjectsCsv = v) } }, "विषय सूची (comma-separated)")
            AdminField(draft.newBatchDate, { v -> vm.updateDraftConfig { it.copy(newBatchDate = v) } }, "नया बैच तिथि")
            AdminField(draft.batch1Time, { v -> vm.updateDraftConfig { it.copy(batch1Time = v) } }, "पहला बैच समय")
            AdminField(draft.batch2Time, { v -> vm.updateDraftConfig { it.copy(batch2Time = v) } }, "दूसरा बैच समय")
            AdminField(draft.examTargetTitleHi, { v -> vm.updateDraftConfig { it.copy(examTargetTitleHi = v) } }, "परीक्षा काउंटडाउन लक्ष्य (हिंदी)")
            AdminField(draft.examTargetTitleEn, { v -> vm.updateDraftConfig { it.copy(examTargetTitleEn = v) } }, "Exam Target Title (English)")

            HorizontalDivider()
            Text("अतिरिक्त बैच (Add Batch)", fontWeight = FontWeight.Bold)
            AdminField(batchNameHi, { batchNameHi = it }, "बैच नाम (हिंदी)")
            AdminField(batchNameEn, { batchNameEn = it }, "Batch Name (English)")
            AdminField(batchTime, { batchTime = it }, "समय (Timing)")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = batchStart, onValueChange = { batchStart = it }, label = { Text("प्रारंभ तिथि") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = batchFee, onValueChange = { batchFee = it }, label = { Text("फीस नोट") }, modifier = Modifier.weight(1f))
            }
            FilledTonalButton(onClick = {
                if (batchNameHi.isNotBlank() || batchTime.isNotBlank()) {
                    val b = BatchInfo("b_${System.currentTimeMillis()}", batchNameHi, batchNameEn.ifBlank { batchNameHi }, batchTime, batchStart, batchFee)
                    vm.updateDraftConfig { it.copy(batches = it.batches + b) }
                    batchNameHi = ""; batchNameEn = ""; batchTime = ""; batchStart = ""; batchFee = ""
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("बैच जोड़ें") }
            draft.batches.forEach { b ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${b.nameHi} • ${b.timing}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    IconButton(onClick = { vm.updateDraftConfig { c -> c.copy(batches = c.batches.filterNot { it.id == b.id }) } }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            HorizontalDivider()
            AdminSettingSwitch(
                title = "केवल 'फीस हेतु संपर्क करें' दिखाएँ",
                description = "चालू होने पर संख्यात्मक तालिका की जगह केवल संपर्क संदेश दिखेगा।",
                checked = draft.showContactForFeeOnly,
                onCheckedChange = { v -> vm.updateDraftConfig { it.copy(showContactForFeeOnly = v) } }
            )
            AdminField(draft.feeInfoHi, { v -> vm.updateDraftConfig { it.copy(feeInfoHi = v) } }, "फीस संदेश (हिंदी)")
            AdminField(draft.feeInfoEn, { v -> vm.updateDraftConfig { it.copy(feeInfoEn = v) } }, "Fee Info (English)")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = feeClass, onValueChange = { feeClass = it }, label = { Text("कक्षा") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = feeCourse, onValueChange = { feeCourse = it }, label = { Text("कोर्स") }, modifier = Modifier.weight(1.4f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = feeAmt, onValueChange = { feeAmt = it }, label = { Text("फीस राशि") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = feeDisc, onValueChange = { feeDisc = it }, label = { Text("छूट / नोट") }, modifier = Modifier.weight(1f))
            }
            FilledTonalButton(onClick = {
                if (feeCourse.isNotBlank() && feeAmt.isNotBlank()) {
                    val row = FeeRow("f_${System.currentTimeMillis()}", feeClass, feeCourse, feeAmt, feeDisc)
                    vm.updateDraftConfig { it.copy(feeTable = it.feeTable + row) }
                    feeCourse = ""; feeAmt = ""; feeDisc = ""
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("फीस तालिका में पंक्ति जोड़ें") }
            draft.feeTable.forEach { fr ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Class ${fr.className} • ${fr.courseName}: ${fr.amount}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    IconButton(onClick = { vm.updateDraftConfig { c -> c.copy(feeTable = c.feeTable.filterNot { it.id == fr.id }) } }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        AdminSectionCard(
            title = "C3. समय-सारिणी, होमवर्क, सूत्र, छुट्टियाँ व परीक्षा कैलेंडर",
            subtitle = "नियमित होमवर्क/टाइमटेबल सामग्री और छुट्टी/परीक्षा कैलेंडर जोड़ें।",
            initiallyExpanded = false
        ) {
            Text("छुट्टियाँ एवं कार्यक्रम (Holidays & Events)", fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("HOLIDAY", "EVENT", "EXAM").forEach { tp ->
                    FilterChip(selected = holType == tp, onClick = { holType = tp }, label = { Text(tp) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = holDate, onValueChange = { holDate = it }, label = { Text("तिथि (dd/MM)") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = holTitleHi, onValueChange = { holTitleHi = it }, label = { Text("शीर्षक (हिंदी)") }, modifier = Modifier.weight(1.4f))
            }
            AdminField(holTitleEn, { holTitleEn = it }, "Title (English)")
            FilledTonalButton(onClick = {
                if (holDate.isNotBlank() && holTitleHi.isNotBlank()) {
                    val item = HolidayItem("h_${System.currentTimeMillis()}", holDate, holTitleHi, holTitleEn.ifBlank { holTitleHi }, holType)
                    vm.updateDraftConfig { it.copy(holidays = it.holidays + item) }
                    holDate = ""; holTitleHi = ""; holTitleEn = ""
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("कैलेंडर में जोड़ें") }
            draft.holidays.forEach { h ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${h.dateLabel} [${h.eventType}]: ${h.titleHi}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    IconButton(onClick = { vm.updateDraftConfig { c -> c.copy(holidays = c.holidays.filterNot { it.id == h.id }) } }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            HorizontalDivider()
            Text("समय-सारिणी / सूत्र / होमवर्क जोड़ें", fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(StudyMaterialType.entries) { mt ->
                    FilterChip(selected = matType == mt.name, onClick = { matType = mt.name }, label = { Text(mt.labelHi) })
                }
            }
            AdminField(matTitleHi, { matTitleHi = it }, "शीर्षक (हिंदी)")
            AdminField(matTitleEn, { matTitleEn = it }, "Title (English)")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = matClass.toString(), onValueChange = { matClass = it.toLongOrNull() ?: 10L }, label = { Text("Class") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = matSubject, onValueChange = { matSubject = it }, label = { Text("Subject") }, modifier = Modifier.weight(1.4f))
            }
            AdminField(matContentHi, { matContentHi = it }, "विवरण / सूत्र / समय-सारिणी", minLines = 2)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = matPdfUrl, onValueChange = { matPdfUrl = it }, label = { Text("PDF URL (Optional / फोन से अपलोड)") }, modifier = Modifier.weight(1f))
                FilledTonalIconButton(onClick = {
                    pdfPickTarget = "material"
                    vm.markExternalPickerLaunched()
                    pdfPicker.launch(arrayOf("application/pdf"))
                }) { Icon(Icons.Default.PictureAsPdf, contentDescription = "Pick & Upload PDF") }
            }
            Button(onClick = {
                if (matTitleHi.isNotBlank()) {
                    vm.saveStudyMaterialAdmin(
                        StudyMaterial(
                            titleHi = matTitleHi,
                            titleEn = matTitleEn.ifBlank { matTitleHi },
                            materialType = matType,
                            studentClass = matClass,
                            subject = matSubject,
                            contentHi = matContentHi,
                            contentEn = matContentHi,
                            pdfUrl = matPdfUrl
                        )
                    ) { matTitleHi = ""; matTitleEn = ""; matContentHi = ""; matPdfUrl = "" }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("सामग्री सेव करें") }
        }

        AdminSectionCard(
            title = "C4. सूचनाएँ, प्रेरक विचार व FAQ",
            subtitle = "नोटिस पिन करें, विचार जोड़ें व FAQ बनाएँ।",
            initiallyExpanded = false
        ) {
            Text("नई सूचना (Notice)", fontWeight = FontWeight.Bold)
            AdminField(notTitleHi, { notTitleHi = it }, "सूचना शीर्षक (हिंदी)")
            AdminField(notTitleEn, { notTitleEn = it }, "Notice Title (English)")
            AdminField(notBodyHi, { notBodyHi = it }, "विवरण (हिंदी)", minLines = 2)
            AdminField(notBodyEn, { notBodyEn = it }, "Body (English)", minLines = 2)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("GENERAL", "EXAM", "HOLIDAY", "URGENT").forEach { c ->
                    FilterChip(selected = notCat == c, onClick = { notCat = c }, label = { Text(c) })
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = notPinned, onCheckedChange = { notPinned = it })
                Text("शीर्ष पर पिन करें (Pin to Top)")
            }
            Button(onClick = {
                if (notTitleHi.isNotBlank()) {
                    vm.saveNoticeAdmin(
                        Notice(titleHi = notTitleHi, titleEn = notTitleEn.ifBlank { notTitleHi }, bodyHi = notBodyHi, bodyEn = notBodyEn.ifBlank { notBodyHi }, category = notCat, pinned = notPinned)
                    ) { notTitleHi = ""; notTitleEn = ""; notBodyHi = ""; notBodyEn = ""; notPinned = false }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("सूचना प्रकाशित करें") }
            notices.take(10).forEach { n ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${n.titleHi} (${n.category})", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    IconButton(onClick = { vm.deleteNoticeAdmin(n.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error) }
                }
            }

            HorizontalDivider()
            Text("प्रेरक विचार (Quotes: ${quotes.size})", fontWeight = FontWeight.Bold)
            AdminField(qtHi, { qtHi = it }, "विचार (हिंदी)")
            AdminField(qtEn, { qtEn = it }, "Quote (English)")
            AdminField(qtAuthor, { qtAuthor = it }, "लेखक / स्रोत")
            FilledTonalButton(onClick = {
                if (qtHi.isNotBlank()) {
                    vm.saveQuoteAdmin(QuoteItem(textHi = qtHi, textEn = qtEn.ifBlank { qtHi }, author = qtAuthor)) {
                        qtHi = ""; qtEn = ""; qtAuthor = ""
                    }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("विचार जोड़ें") }

            HorizontalDivider()
            Text("FAQ प्रबंधन", fontWeight = FontWeight.Bold)
            AdminField(faqQHi, { faqQHi = it }, "प्रश्न (हिंदी)")
            AdminField(faqQEn, { faqQEn = it }, "Question (English)")
            AdminField(faqAHi, { faqAHi = it }, "उत्तर (हिंदी)", minLines = 2)
            AdminField(faqAEn, { faqAEn = it }, "Answer (English)", minLines = 2)
            FilledTonalButton(onClick = {
                if (faqQHi.isNotBlank() && faqAHi.isNotBlank()) {
                    val item = FaqItem("faq_${System.currentTimeMillis()}", faqQHi, faqQEn.ifBlank { faqQHi }, faqAHi, faqAEn.ifBlank { faqAHi }, draft.faqs.size.toLong())
                    vm.updateDraftConfig { it.copy(faqs = it.faqs + item) }
                    faqQHi = ""; faqQEn = ""; faqAHi = ""; faqAEn = ""
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("FAQ जोड़ें") }
            val currentFaqs = draft.faqs.ifEmpty { DefaultSeedData.defaultFaqItems }
            currentFaqs.forEachIndexed { idx, fq ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${idx + 1}. ${fq.questionHi}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    IconButton(onClick = {
                        vm.updateDraftConfig { c -> c.copy(faqs = currentFaqs.filterNot { it.id == fq.id }) }
                    }) { Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error) }
                }
            }
        }

        AdminSectionCard(
            title = "C5. शिक्षक प्रोफ़ाइल (फोटो, योग्यता, अनुभव, बायो, फोन नियंत्रण)",
            subtitle = "शिक्षकों की पूरी जानकारी संपादित करें व विद्यार्थियों को नंबर दिखाना नियंत्रित करें।",
            initiallyExpanded = false
        ) {
            AdminField(tName, { tName = it }, "शिक्षक का नाम")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = tRoleHi, onValueChange = { tRoleHi = it }, label = { Text("पद (हिंदी)") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = tRoleEn, onValueChange = { tRoleEn = it }, label = { Text("Role (English)") }, modifier = Modifier.weight(1f))
            }
            AdminField(tSubjHi, { tSubjHi = it }, "विषय (Subjects)")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = tQual, onValueChange = { tQual = it }, label = { Text("योग्यता (M.Sc., B.Ed.)") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = tExp, onValueChange = { tExp = it }, label = { Text("अनुभव (e.g. 9 Years)") }, modifier = Modifier.weight(1f))
            }
            AdminField(tBioHi, { tBioHi = it }, "बायो / शिक्षण शैली (Bio)", minLines = 2)
            AdminField(tPhone, { tPhone = it }, "मोबाइल नंबर")
            AdminSettingSwitch("विद्यार्थियों को फोन नंबर दिखाएँ", checked = tShowPhone, onCheckedChange = { tShowPhone = it })
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = tPhoto, onValueChange = { tPhoto = it }, label = { Text("Photo URL") }, modifier = Modifier.weight(1f))
                FilledTonalIconButton(onClick = {
                    mediaPickTarget = "teacher"
                    vm.markExternalPickerLaunched()
                    imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Icon(Icons.Default.PhotoLibrary, contentDescription = "Pick Photo") }
            }
            Button(onClick = {
                if (tName.isNotBlank()) {
                    vm.saveTeacherAdmin(
                        Teacher(
                            id = tId,
                            name = tName,
                            roleHi = tRoleHi.ifBlank { "शिक्षक" },
                            roleEn = tRoleEn.ifBlank { tRoleHi.ifBlank { "Faculty" } },
                            subjectsHi = tSubjHi,
                            subjectsEn = tSubjHi,
                            qualification = tQual,
                            experienceYears = tExp,
                            bioHi = tBioHi,
                            bioEn = tBioHi,
                            phone = tPhone,
                            showPhoneToStudents = tShowPhone,
                            photoUrl = tPhoto
                        )
                    ) { tId = ""; tName = ""; tRoleHi = ""; tRoleEn = ""; tSubjHi = ""; tQual = ""; tExp = ""; tBioHi = ""; tPhone = ""; tPhoto = "" }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text(if (tId.isBlank()) "शिक्षक जोड़ें" else "शिक्षक अपडेट करें") }
            teachers.forEach { t ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${t.name} • ${t.subjectsHi} (${t.qualification})", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = {
                        tId = t.id; tName = t.name; tRoleHi = t.roleHi; tRoleEn = t.roleEn
                        tSubjHi = t.subjectsHi; tQual = t.qualification; tExp = t.experienceYears
                        tBioHi = t.bioHi; tPhone = t.phone; tShowPhone = t.showPhoneToStudents; tPhoto = t.photoUrl
                    }) { Text("संपादित") }
                    IconButton(onClick = { vm.deleteTeacherAdmin(t.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error) }
                }
            }
        }

        AdminSectionCard(
            title = "C6. टॉपर (सहमति सहित), प्रशंसापत्र व फोटो/वीडियो गैलरी",
            subtitle = "टॉपर प्रकाशन के लिए सहमति चेकबॉक्स अनिवार्य; गैलरी में फोटो, वीडियो व YouTube लिंक जोड़ें।",
            initiallyExpanded = false
        ) {
            Text("मेधावी विद्यार्थी (Toppers)", fontWeight = FontWeight.Bold)
            AdminField(topName, { topName = it }, "विद्यार्थी का नाम")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = topPct, onValueChange = { topPct = it }, label = { Text("% / अंक") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = topYear, onValueChange = { topYear = it }, label = { Text("वर्ष") }, modifier = Modifier.weight(1f))
            }
            AdminField(topRankHi, { topRankHi = it }, "रैंक / उपलब्धि")
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = topPhoto, onValueChange = { topPhoto = it }, label = { Text("Topper Photo URL") }, modifier = Modifier.weight(1f))
                FilledTonalIconButton(onClick = {
                    mediaPickTarget = "topper"
                    vm.markExternalPickerLaunched()
                    imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Icon(Icons.Default.PhotoLibrary, contentDescription = "Pick Photo") }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = topConsent, onCheckedChange = { topConsent = it })
                Text("विद्यार्थी एवं अभिभावक की सहमति प्राप्त है (Consent Verified)", style = MaterialTheme.typography.bodySmall)
            }
            Button(
                onClick = {
                    if (topName.isNotBlank() && topConsent) {
                        vm.saveTopperAdmin(
                            Topper(studentName = topName, studentClass = topClass, board = topBoard, percentage = topPct, year = topYear, rankTitleHi = topRankHi, rankTitleEn = topRankHi, studentConsentVerified = true, photoUrl = topPhoto)
                        ) { topName = ""; topPct = ""; topRankHi = ""; topPhoto = ""; topConsent = false }
                    }
                },
                enabled = topName.isNotBlank() && topConsent,
                modifier = Modifier.fillMaxWidth()
            ) { Text("टॉपर प्रकाशित करें") }
            toppers.forEach { top ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${top.studentName} (${top.percentage})", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    IconButton(onClick = { vm.deleteTopperAdmin(top.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error) }
                }
            }

            HorizontalDivider()
            Text("प्रशंसापत्र (Student/Parent Testimonials)", fontWeight = FontWeight.Bold)
            AdminField(testName, { testName = it }, "नाम (विद्यार्थी/अभिभावक)")
            AdminField(testYear, { testYear = it }, "बैच / वर्ष")
            AdminField(testQuoteHi, { testQuoteHi = it }, "प्रशंसा वाक्य (हिंदी)", minLines = 2)
            AdminField(testQuoteEn, { testQuoteEn = it }, "Testimonial (English)", minLines = 2)
            FilledTonalButton(onClick = {
                if (testName.isNotBlank() && testQuoteHi.isNotBlank()) {
                    val tm = TestimonialItem("tm_${System.currentTimeMillis()}", testName, testYear, testQuoteHi, testQuoteEn.ifBlank { testQuoteHi })
                    vm.updateDraftConfig { it.copy(testimonials = it.testimonials + tm) }
                    testName = ""; testQuoteHi = ""; testQuoteEn = ""
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("प्रशंसापत्र जोड़ें") }

            HorizontalDivider()
            Text("गैलरी (Photo, Video & YouTube Links)", fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("PHOTO", "VIDEO", "YOUTUBE").forEach { mt ->
                    FilterChip(selected = galType == mt, onClick = { galType = mt }, label = { Text(mt) })
                }
            }
            AdminField(galTitleHi, { galTitleHi = it }, "गैलरी शीर्षक (हिंदी)")
            AdminField(galCat, { galCat = it }, "श्रेणी (Classroom, Award, Event)")
            if (galType == "PHOTO") {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = galImg, onValueChange = { galImg = it }, label = { Text("Photo URL") }, modifier = Modifier.weight(1f))
                    FilledTonalIconButton(onClick = {
                        mediaPickTarget = "gallery"
                        vm.markExternalPickerLaunched()
                        imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }) { Icon(Icons.Default.PhotoLibrary, contentDescription = "Pick Photo") }
                }
            } else {
                AdminField(galVideo, { galVideo = it }, "Video / YouTube URL")
            }
            FilledTonalButton(onClick = {
                if (galTitleHi.isNotBlank()) {
                    vm.saveGalleryAdmin(
                        GalleryItem(titleHi = galTitleHi, titleEn = galTitleEn.ifBlank { galTitleHi }, category = galCat, mediaType = galType, imageUrl = galImg, videoUrl = galVideo)
                    ) { galTitleHi = ""; galTitleEn = ""; galImg = ""; galVideo = "" }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("गैलरी में जोड़ें") }
            gallery.forEach { g ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${g.titleHi} [${g.mediaType}]", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    IconButton(onClick = { vm.deleteGalleryAdmin(g.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error) }
                }
            }
        }

        AdminSectionCard(
            title = "C7. कस्टम पेज बिल्डर, कस्टम बटन व नियम/प्राइवेसी",
            subtitle = "नए सूचनात्मक पेज व कस्टम होम शॉर्टकट बटन बनाएँ तथा प्राइवेसी व नियम लिखें।",
            initiallyExpanded = false
        ) {
            Text("नया कस्टम पेज (Custom Page Builder)", fontWeight = FontWeight.Bold)
            AdminField(pgTitleHi, { pgTitleHi = it }, "पेज शीर्षक (हिंदी)")
            AdminField(pgTitleEn, { pgTitleEn = it }, "Page Title (English)")
            AdminField(pgBodyHi, { pgBodyHi = it }, "पेज सामग्री (हिंदी)", minLines = 3)
            AdminField(pgBodyEn, { pgBodyEn = it }, "Page Body (English)", minLines = 2)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = pgImg, onValueChange = { pgImg = it }, label = { Text("Image URL (Optional)") }, modifier = Modifier.weight(1f))
                FilledTonalIconButton(onClick = {
                    mediaPickTarget = "page"
                    vm.markExternalPickerLaunched()
                    imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Icon(Icons.Default.PhotoLibrary, contentDescription = "Pick Page Image") }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = pgPdfUrl, onValueChange = { pgPdfUrl = it }, label = { Text("PDF URL (Optional / फोन से अपलोड)") }, modifier = Modifier.weight(1f))
                FilledTonalIconButton(onClick = {
                    pdfPickTarget = "page"
                    vm.markExternalPickerLaunched()
                    pdfPicker.launch(arrayOf("application/pdf"))
                }) { Icon(Icons.Default.PictureAsPdf, contentDescription = "Pick & Upload Page PDF") }
            }
            AdminField(pgVideoUrl, { pgVideoUrl = it }, "Video / YouTube URL (Optional)")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = pgBtnLabel, onValueChange = { pgBtnLabel = it }, label = { Text("बटन टेक्स्ट") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = pgBtnUrl, onValueChange = { pgBtnUrl = it }, label = { Text("बटन URL") }, modifier = Modifier.weight(1.3f))
            }
            AdminSettingSwitch("ड्रॉअर मेनू में दिखाएँ (Show in Menu)", checked = pgShowMenu, onCheckedChange = { pgShowMenu = it })
            AdminSettingSwitch("होम स्क्रीन पर दिखाएँ (Show on Home)", checked = pgShowHome, onCheckedChange = { pgShowHome = it })
            Button(onClick = {
                if (pgTitleHi.isNotBlank()) {
                    val page = CustomPage(
                        id = "page_${System.currentTimeMillis()}",
                        titleHi = pgTitleHi,
                        titleEn = pgTitleEn.ifBlank { pgTitleHi },
                        bodyHi = pgBodyHi,
                        bodyEn = pgBodyEn.ifBlank { pgBodyHi },
                        imageUrl = pgImg,
                        buttonLabelHi = pgBtnLabel,
                        buttonUrl = pgBtnUrl,
                        pdfUrl = pgPdfUrl,
                        videoUrl = pgVideoUrl,
                        showInMenu = pgShowMenu,
                        showOnHome = pgShowHome
                    )
                    vm.updateDraftConfig { it.copy(customPages = it.customPages + page) }
                    pgTitleHi = ""; pgTitleEn = ""; pgBodyHi = ""; pgBodyEn = ""; pgImg = ""; pgBtnLabel = ""; pgBtnUrl = ""; pgPdfUrl = ""; pgVideoUrl = ""
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("कस्टम पेज जोड़ें") }
            draft.customPages.forEach { cp ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${cp.titleHi} (Menu:${cp.showInMenu}, Home:${cp.showOnHome})", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    IconButton(onClick = { vm.updateDraftConfig { c -> c.copy(customPages = c.customPages.filterNot { it.id == cp.id }) } }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            HorizontalDivider()
            Text("कस्टम बटन / शॉर्टकट कार्ड (Custom Action Cards)", fontWeight = FontWeight.Bold)
            AdminField(cbTitleHi, { cbTitleHi = it }, "बटन शीर्षक (हिंदी)")
            AdminField(cbTitleEn, { cbTitleEn = it }, "Card Title (English)")
            AdminField(cbSubHi, { cbSubHi = it }, "उपशीर्षक")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("URL", "PAGE", "PHONE", "WHATSAPP", "MAPS").forEach { tp ->
                    FilterChip(selected = cbType == tp, onClick = { cbType = tp }, label = { Text(tp) })
                }
            }
            AdminField(cbTarget, { cbTarget = it }, "Target (URL / Page ID / Phone)")
            FilledTonalButton(onClick = {
                if (cbTitleHi.isNotBlank() && cbTarget.isNotBlank()) {
                    val card = CustomActionCard("cb_${System.currentTimeMillis()}", cbTitleHi, cbTitleEn.ifBlank { cbTitleHi }, cbSubHi, cbSubHi, cbType, cbTarget)
                    vm.updateDraftConfig { it.copy(customButtons = it.customButtons + card) }
                    cbTitleHi = ""; cbTitleEn = ""; cbSubHi = ""; cbTarget = ""
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("कस्टम कार्ड जोड़ें") }
            draft.customButtons.forEach { cb ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${cb.titleHi} -> ${cb.actionType}:${cb.actionTarget}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    IconButton(onClick = { vm.updateDraftConfig { c -> c.copy(customButtons = c.customButtons.filterNot { it.id == cb.id }) } }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            HorizontalDivider()
            Text("प्राइवेसी पॉलिसी, शर्तें व ऐप के बारे में", fontWeight = FontWeight.Bold)
            AdminField(draft.privacyPolicyHi, { v -> vm.updateDraftConfig { it.copy(privacyPolicyHi = v) } }, "Privacy Policy (हिंदी)", minLines = 3)
            AdminField(draft.privacyPolicyEn, { v -> vm.updateDraftConfig { it.copy(privacyPolicyEn = v) } }, "Privacy Policy (English)", minLines = 2)
            AdminField(draft.termsHi, { v -> vm.updateDraftConfig { it.copy(termsHi = v) } }, "नियम व शर्तें (Terms - हिंदी)", minLines = 2)
            AdminField(draft.termsEn, { v -> vm.updateDraftConfig { it.copy(termsEn = v) } }, "Terms & Conditions (English)", minLines = 2)
            AdminField(draft.aboutAppHi, { v -> vm.updateDraftConfig { it.copy(aboutAppHi = v) } }, "About App (हिंदी)", minLines = 2)
            AdminField(draft.aboutAppEn, { v -> vm.updateDraftConfig { it.copy(aboutAppEn = v) } }, "About App (English)", minLines = 2)
        }
    }
}

@Composable
fun AdminSectionD(
    draft: InstituteConfig,
    vm: MainViewModel
) {
    var cpName by remember { mutableStateOf("") }
    var cpRole by remember { mutableStateOf("") }
    var cpPhone by remember { mutableStateOf("") }
    var cpCall by remember { mutableStateOf(true) }
    var cpWa by remember { mutableStateOf(true) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AdminSectionCard(
            title = "D1. प्राथमिक एवं अतिरिक्त संपर्क व्यक्ति",
            subtitle = "निदेशक/शिक्षक के नंबर, ईमेल व Call/WhatsApp टॉगल बदलें।"
        ) {
            AdminField(draft.primaryName, { v -> vm.updateDraftConfig { it.copy(primaryName = v) } }, "प्राथमिक संपर्क नाम")
            AdminField(draft.primaryPhone, { v -> vm.updateDraftConfig { it.copy(primaryPhone = v) } }, "प्राथमिक नंबर (Call & WhatsApp)")
            AdminField(draft.secondaryName, { v -> vm.updateDraftConfig { it.copy(secondaryName = v) } }, "द्वितीय संपर्क नाम")
            AdminField(draft.secondaryPhone, { v -> vm.updateDraftConfig { it.copy(secondaryPhone = v) } }, "द्वितीय नंबर")
            AdminField(draft.tertiaryPhone, { v -> vm.updateDraftConfig { it.copy(tertiaryPhone = v) } }, "तीसरा नंबर / हेल्पलाइन")
            AdminField(draft.instituteEmail, { v -> vm.updateDraftConfig { it.copy(instituteEmail = v) } }, "संस्था ईमेल (Institute Email)")

            HorizontalDivider()
            Text("अतिरिक्त संपर्क जोड़ें", fontWeight = FontWeight.Bold)
            AdminField(cpName, { cpName = it }, "नाम")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = cpRole, onValueChange = { cpRole = it }, label = { Text("पद") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = cpPhone, onValueChange = { cpPhone = it }, label = { Text("नंबर") }, modifier = Modifier.weight(1.2f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = cpCall, onCheckedChange = { cpCall = it }); Text("Call")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = cpWa, onCheckedChange = { cpWa = it }); Text("WhatsApp")
                }
            }
            FilledTonalButton(onClick = {
                if (cpName.isNotBlank() && cpPhone.isNotBlank()) {
                    val c = ContactPerson("cp_${System.currentTimeMillis()}", cpName, cpRole, cpPhone, cpCall, cpWa)
                    vm.updateDraftConfig { it.copy(contacts = it.contacts + c) }
                    cpName = ""; cpRole = ""; cpPhone = ""
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("संपर्क जोड़ें") }
            draft.contacts.forEach { c ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${c.name} (${c.role}) • ${c.phone}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    IconButton(onClick = { vm.updateDraftConfig { cfg -> cfg.copy(contacts = cfg.contacts.filterNot { it.id == c.id }) } }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        AdminSectionCard(
            title = "D2. सोशल मीडिया लिंक",
            subtitle = "YouTube, Instagram, Facebook, Telegram, WhatsApp चैनल व वेबसाइट जोड़ें।"
        ) {
            AdminField(draft.youtubeUrl, { v -> vm.updateDraftConfig { it.copy(youtubeUrl = v) } }, "YouTube Channel URL")
            AdminField(draft.instagramUrl, { v -> vm.updateDraftConfig { it.copy(instagramUrl = v) } }, "Instagram URL")
            AdminField(draft.facebookUrl, { v -> vm.updateDraftConfig { it.copy(facebookUrl = v) } }, "Facebook URL")
            AdminField(draft.telegramUrl, { v -> vm.updateDraftConfig { it.copy(telegramUrl = v) } }, "Telegram Channel URL")
            AdminField(draft.whatsappChannelUrl, { v -> vm.updateDraftConfig { it.copy(whatsappChannelUrl = v) } }, "WhatsApp Channel Link")
            AdminField(draft.websiteUrl, { v -> vm.updateDraftConfig { it.copy(websiteUrl = v) } }, "Official Website URL")
        }

        AdminSectionCard(
            title = "D3. पता, गूगल मैप्स पिन, खुलने का समय व पूछताछ फॉर्म",
            subtitle = "पता, Lat/Lng पिन, अस्थायी बंद बैनर और डायनामिक पूछताछ फॉर्म सेट करें।"
        ) {
            AdminField(draft.address, { v -> vm.updateDraftConfig { it.copy(address = v) } }, "पूरा पता (Full Address)", minLines = 2)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = draft.latitude.toString(),
                    onValueChange = { v -> vm.updateDraftConfig { it.copy(latitude = v.toDoubleOrNull() ?: it.latitude) } },
                    label = { Text("Latitude") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = draft.longitude.toString(),
                    onValueChange = { v -> vm.updateDraftConfig { it.copy(longitude = v.toDoubleOrNull() ?: it.longitude) } },
                    label = { Text("Longitude") },
                    modifier = Modifier.weight(1f)
                )
            }
            AdminField(draft.mapsUrl, { v -> vm.updateDraftConfig { it.copy(mapsUrl = v) } }, "Google Maps URL")
            AdminField(draft.mapZoom.toString(), { v -> vm.updateDraftConfig { it.copy(mapZoom = v.toLongOrNull() ?: 16L) } }, "Map Zoom Level (1-20)")
            AdminSettingSwitch("'रास्ता देखें (Directions)' बटन दिखाएँ", checked = draft.showDirectionsBtn, onCheckedChange = { v -> vm.updateDraftConfig { it.copy(showDirectionsBtn = v) } })
            AdminField(draft.trustLineHi, { v -> vm.updateDraftConfig { it.copy(trustLineHi = v) } }, "भरोसे की पंक्ति (हिंदी)", minLines = 2)
            AdminField(draft.trustLineEn, { v -> vm.updateDraftConfig { it.copy(trustLineEn = v) } }, "Trust Line (English)", minLines = 2)

            HorizontalDivider()
            AdminField(draft.openingHoursHi, { v -> vm.updateDraftConfig { it.copy(openingHoursHi = v) } }, "खुलने का समय (हिंदी)")
            AdminField(draft.openingHoursEn, { v -> vm.updateDraftConfig { it.copy(openingHoursEn = v) } }, "Opening Hours (English)")
            AdminField(draft.temporaryClosedNoticeHi, { v -> vm.updateDraftConfig { it.copy(temporaryClosedNoticeHi = v) } }, "अस्थायी अवकाश / बंद सूचना (खाली = खुला)")
            AdminField(draft.temporaryClosedNoticeEn, { v -> vm.updateDraftConfig { it.copy(temporaryClosedNoticeEn = v) } }, "Temporary Closed Notice (English)")

            HorizontalDivider()
            AdminField(draft.inquiryWhatsappPhone, { v -> vm.updateDraftConfig { it.copy(inquiryWhatsappPhone = v) } }, "पूछताछ WhatsApp लक्ष्य नंबर")
            AdminField(draft.inquiryExtraFieldsCsv, { v -> vm.updateDraftConfig { it.copy(inquiryExtraFieldsCsv = v) } }, "अतिरिक्त फॉर्म फ़ील्ड्स (comma-separated)", helper = "जैसे: अभिभावक का नाम,पिछली कक्षा,गाँव")
            AdminField(draft.inquirySuccessHi, { v -> vm.updateDraftConfig { it.copy(inquirySuccessHi = v) } }, "सफलता संदेश (हिंदी)")
            AdminField(draft.inquirySuccessEn, { v -> vm.updateDraftConfig { it.copy(inquirySuccessEn = v) } }, "Success Message (English)")
        }
    }
}
