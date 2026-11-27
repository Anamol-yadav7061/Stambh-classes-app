package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.DefaultSeedData
import com.example.i18n.stringsFor
import com.example.model.*
import com.example.ui.components.InstituteLogoImage
import com.example.ui.components.IntentActions
import com.example.ui.theme.parseColorOrNull
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun HomeScreen(
    config: InstituteConfig,
    language: AppLanguage,
    quotes: List<QuoteItem>,
    goals: List<StudyGoal>,
    notices: List<Notice>,
    teachers: List<Teacher> = emptyList(),
    toppers: List<Topper> = emptyList(),
    targetedNotifications: List<TargetedNotification> = emptyList(),
    studentProfile: StudentProfile? = null,
    studentName: String,
    onToggleGoal: (String) -> Unit,
    onAddGoal: (String) -> Unit,
    onDeleteGoal: (String) -> Unit,
    onNavigateToSubScreen: (String) -> Unit,
    onOpenNoticesTab: () -> Unit
) {
    val context = LocalContext.current
    val s = stringsFor(language, config.customLabels)
    val isHindi = language == AppLanguage.HINDI

    var newGoalText by remember { mutableStateOf("") }
    var obtainedText by remember { mutableStateOf("") }
    var totalText by remember { mutableStateOf("500") }

    val quoteOfDay = remember(quotes) {
        if (quotes.isEmpty()) null else quotes[(System.currentTimeMillis() / 86400000L).toInt() % quotes.size]
    }
    val daysLeft = remember(config.examDateMillis) {
        val diff = config.examDateMillis - System.currentTimeMillis()
        TimeUnit.MILLISECONDS.toDays(diff).coerceAtLeast(0L)
    }

    val activeBlocks = remember(config.homeBlocks) {
        config.homeBlocks
            .ifEmpty { DefaultSeedData.defaultHomeBlocks }
            .filter { it.enabled }
            .sortedBy { it.orderIndex }
    }

    val bgColor1 = parseColorOrNull(config.homeBgColor1Hex) ?: MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
    val bgColor2 = parseColorOrNull(config.homeBgColor2Hex) ?: MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f)
    val bgModifier = when (config.homeBgType) {
        "SOLID" -> Modifier.background(bgColor1.copy(alpha = 0.22f))
        "GRADIENT" -> Modifier.background(Brush.verticalGradient(listOf(bgColor1.copy(alpha = 0.22f), bgColor2.copy(alpha = 0.14f), MaterialTheme.colorScheme.background)))
        else -> Modifier
    }

    val now = remember { System.currentTimeMillis() }
    val activeSlides = remember(config.bannerSlides, now) {
        config.bannerSlides.filter {
            it.enabled && (it.startMillis == 0L || it.startMillis <= now) && (it.endMillis == 0L || it.endMillis >= now)
        }
    }

    // Matching targeted notifications & birthday wish
    val relevantAlerts = remember(targetedNotifications, studentProfile) {
        targetedNotifications.filter { n ->
            when (n.targetScope) {
                "ALL" -> true
                "CLASS" -> studentProfile?.studentClass?.toString() == n.targetValue
                "BATCH" -> studentProfile?.assignedBatch?.equals(n.targetValue, ignoreCase = true) == true
                "STUDENTS" -> studentProfile?.userId in n.targetStudentUids
                else -> false
            }
        }.take(2)
    }

    val todayBirthdayMatch = remember(config.autoBirthdayWishEnabled, studentProfile?.dobLabel) {
        if (!config.autoBirthdayWishEnabled) false
        else {
            val dob = studentProfile?.dobLabel?.trim().orEmpty()
            val today = java.text.SimpleDateFormat("dd/MM", java.util.Locale.US).format(java.util.Date())
            dob.isNotBlank() && dob == today
        }
    }

    Box(modifier = Modifier.fillMaxSize().then(bgModifier)) {
        if (config.homeBgType == "IMAGE" && config.homeBgImageUrl.isNotBlank()) {
            AsyncImage(
                model = config.homeBgImageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().alpha(0.18f)
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (config.temporaryClosedNoticeHi.isNotBlank()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isHindi) config.temporaryClosedNoticeHi else config.temporaryClosedNoticeEn.ifBlank { config.temporaryClosedNoticeHi },
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            if (config.marqueeEnabled) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isHindi) config.marqueeTextHi else config.marqueeTextEn,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            maxLines = 1,
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .basicMarquee()
                        )
                    }
                }
            }

            if (todayBirthdayMatch) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Cake, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = if (isHindi) config.birthdayWishTemplateHi else config.birthdayWishTemplateEn,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (relevantAlerts.isNotEmpty()) {
                item {
                    relevantAlerts.forEach { al ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(if (isHindi) al.titleHi else al.titleEn, fontWeight = FontWeight.Bold)
                                    Text(if (isHindi) al.bodyHi else al.bodyEn, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }

            items(activeBlocks, key = { it.id }) { block ->
                when (block.id) {
                    "BANNER" -> {
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                            elevation = CardDefaults.cardElevation(defaultElevation = config.cardElevationDp.coerceIn(0L, 12L).toInt().dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                                        )
                                    )
                                    .padding(18.dp)
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        InstituteLogoImage(
                                            logoUrl = config.headerLogoUrl,
                                            size = 56.dp,
                                            borderWidth = 2.dp
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (studentName.isNotBlank()) {
                                                    if (isHindi) "नमस्ते, $studentName!" else "Welcome, $studentName!"
                                                } else s.welcomeStudent,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                            Text(
                                                text = if (isHindi) config.taglineHi else config.taglineEn,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                                            )
                                        }
                                    }

                                    Spacer(Modifier.height(14.dp))
                                    Surface(color = MaterialTheme.colorScheme.tertiary, shape = MaterialTheme.shapes.small) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiary)
                                            Spacer(Modifier.width(8.dp))
                                            Column {
                                                Text(
                                                    text = "${s.newBatchTitle}: ${config.newBatchDate}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onTertiary
                                                )
                                                Text(
                                                    text = "${s.newBatchDesc}${config.batch1Time}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.95f)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(14.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = { IntentActions.dialPhone(context, config.primaryPhone) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.surface,
                                                contentColor = MaterialTheme.colorScheme.primary
                                            ),
                                            modifier = Modifier.weight(1f).height(48.dp).testTag("home_call_now_button")
                                        ) {
                                            Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(s.callNow, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        Button(
                                            onClick = {
                                                val msg = if (isHindi)
                                                    "नमस्ते ${config.instituteName}, मुझे नए बैच व प्रवेश की जानकारी चाहिए।"
                                                else
                                                    "Hello ${config.instituteName}, I would like information about new batches and admission."
                                                IntentActions.openWhatsApp(context, config.primaryPhone, msg)
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                            ),
                                            modifier = Modifier.weight(1f).height(48.dp).testTag("home_whatsapp_button")
                                        ) {
                                            Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(s.askWhatsapp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "CAROUSEL" -> if (activeSlides.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(activeSlides, key = { it.id }) { sl ->
                                Card(
                                    onClick = {
                                        when (sl.actionType) {
                                            "ROUTE" -> onNavigateToSubScreen(sl.actionTarget)
                                            "PHONE" -> IntentActions.dialPhone(context, sl.actionTarget)
                                            "WHATSAPP" -> IntentActions.openWhatsApp(context, config.primaryPhone, sl.actionTarget)
                                            else -> if (sl.actionTarget.startsWith("http")) IntentActions.openUrl(context, sl.actionTarget)
                                        }
                                    },
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier.width(280.dp)
                                ) {
                                    Column {
                                        if (sl.imageUrl.isNotBlank()) {
                                            AsyncImage(
                                                model = sl.imageUrl,
                                                contentDescription = sl.titleHi,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxWidth().height(120.dp)
                                            )
                                        }
                                        Text(
                                            text = if (isHindi) sl.titleHi else sl.titleEn,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    "QUOTE_COUNTDOWN" -> if (config.quotesEnabled || config.countdownEnabled) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (config.quotesEnabled) {
                                Card(
                                    modifier = Modifier.weight(1.4f),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                                    shape = MaterialTheme.shapes.medium
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                            Spacer(Modifier.width(6.dp))
                                            Text(s.todaysThought, style = MaterialTheme.typography.labelLarge)
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = if (quoteOfDay != null) {
                                                if (isHindi) quoteOfDay.textHi else quoteOfDay.textEn
                                            } else config.taglineHi,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        if (quoteOfDay != null && quoteOfDay.author.isNotBlank()) {
                                            Spacer(Modifier.height(4.dp))
                                            Text("— ${quoteOfDay.author}", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                            if (config.countdownEnabled) {
                                Card(
                                    modifier = Modifier.weight(0.9f),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                                    shape = MaterialTheme.shapes.medium
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(Icons.Default.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                                        Spacer(Modifier.height(4.dp))
                                        Text("$daysLeft", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                                        Text(s.daysLeft, style = MaterialTheme.typography.labelLarge)
                                        Text(
                                            text = if (isHindi) config.examTargetTitleHi else config.examTargetTitleEn,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    "GOALS" -> {
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = config.cardElevationDp.coerceIn(0L, 12L).toInt().dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Checklist, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(8.dp))
                                    Text(s.studyGoals, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.height(8.dp))
                                goals.forEach { goal ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth().clickable { onToggleGoal(goal.id) }.padding(vertical = 4.dp)
                                    ) {
                                        Checkbox(checked = goal.done, onCheckedChange = { onToggleGoal(goal.id) })
                                        Text(
                                            text = goal.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            textDecoration = if (goal.done) TextDecoration.LineThrough else null,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(onClick = { onDeleteGoal(goal.id) }, modifier = Modifier.size(48.dp)) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete goal")
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = newGoalText,
                                        onValueChange = { newGoalText = it },
                                        placeholder = { Text(s.addGoalHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("add_goal_input")
                                    )
                                    FilledTonalButton(
                                        onClick = { val clean = newGoalText.trim(); if (clean.isNotEmpty()) { onAddGoal(clean); newGoalText = "" } },
                                        modifier = Modifier.height(52.dp).testTag("add_goal_button")
                                    ) { Text(s.add) }
                                }
                            }
                        }
                    }

                    "QUICK_TOOLS" -> {
                        Column {
                            Text(s.quickTools, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            val shortcuts = buildList {
                                add(Triple("about", s.aboutFaculty, Icons.Default.School))
                                add(Triple("inquiry", s.inquiryForm, Icons.Default.EditNote))
                                if (config.galleryEnabled || config.toppersEnabled) add(Triple("toppers", s.toppersGallery, Icons.Default.EmojiEvents))
                                if (config.homeworkEnabled) add(Triple("materials", s.studyMaterials, Icons.AutoMirrored.Filled.Assignment))
                                if (config.doubtsEnabled) add(Triple("doubts", s.askDoubt, Icons.AutoMirrored.Filled.HelpOutline))
                                if (config.attendanceEnabled) add(Triple("attendance", s.attendanceMarks, Icons.Default.FactCheck))
                                if (config.feesEnabled) add(Triple("fees", if (isHindi) "मेरी फीस व रसीद" else "My Fees & Receipts", Icons.Default.ReceiptLong))
                                add(Triple("holidays", if (isHindi) "छुट्टियाँ व कैलेंडर" else "Holidays & Events", Icons.Default.CalendarMonth))
                                config.customPages.filter { it.showOnHome }.forEach { cp ->
                                    add(Triple("page:${cp.id}", if (isHindi) cp.titleHi else cp.titleEn, Icons.Default.Article))
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                shortcuts.chunked(2).forEach { rowItems ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        rowItems.forEach { (route, label, icon) ->
                                            QuickToolCard(
                                                label = label,
                                                icon = icon,
                                                onClick = { onNavigateToSubScreen(route) },
                                                modifier = Modifier.weight(1f).testTag("quick_tool_$route")
                                            )
                                        }
                                        if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    "CUSTOM_CARDS" -> if (config.customButtons.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            config.customButtons.forEach { cb ->
                                Card(
                                    onClick = {
                                        when (cb.actionType) {
                                            "PAGE" -> onNavigateToSubScreen("page:${cb.actionTarget}")
                                            "PHONE" -> IntentActions.dialPhone(context, cb.actionTarget)
                                            "WHATSAPP" -> IntentActions.openWhatsApp(context, config.primaryPhone, cb.actionTarget)
                                            "MAPS" -> IntentActions.openMaps(context, config.latitude, config.longitude, config.instituteName, config.mapsUrl)
                                            else -> if (cb.actionTarget.startsWith("http")) IntentActions.openUrl(context, cb.actionTarget)
                                        }
                                    },
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(if (isHindi) cb.titleHi else cb.titleEn, fontWeight = FontWeight.Bold)
                                            val sub = if (isHindi) cb.subtitleHi else cb.subtitleEn
                                            if (sub.isNotBlank()) Text(sub, style = MaterialTheme.typography.bodySmall)
                                        }
                                        Icon(Icons.Default.ChevronRight, contentDescription = null)
                                    }
                                }
                            }
                        }
                    }

                    "CALCULATOR" -> if (config.calculatorEnabled) {
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Calculate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(8.dp))
                                    Text(s.percentCalc, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = obtainedText,
                                        onValueChange = { obtainedText = it.filter { c -> c.isDigit() || c == '.' } },
                                        label = { Text(s.obtainedMarks) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("calc_obtained_input")
                                    )
                                    OutlinedTextField(
                                        value = totalText,
                                        onValueChange = { totalText = it.filter { c -> c.isDigit() || c == '.' } },
                                        label = { Text(s.totalMarks) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("calc_total_input")
                                    )
                                }
                                val obt = obtainedText.toDoubleOrNull()
                                val tot = totalText.toDoubleOrNull()
                                if (obt != null && tot != null && tot > 0) {
                                    Spacer(Modifier.height(10.dp))
                                    if (obt > tot) {
                                        Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
                                            Text(
                                                text = if (isHindi) "प्राप्तांक कुल अंक से अधिक नहीं हो सकते" else "Obtained marks cannot exceed total marks",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                                modifier = Modifier.padding(12.dp)
                                            )
                                        }
                                    } else {
                                        val pct = (obt / tot) * 100.0
                                        val divText = when {
                                            pct >= 75.0 -> if (isHindi) "डिस्टिंक्शन (1st Division)" else "Distinction (1st Div)"
                                            pct >= 60.0 -> if (isHindi) "प्रथम श्रेणी (1st Division)" else "1st Division"
                                            pct >= 45.0 -> if (isHindi) "द्वितीय श्रेणी (2nd Division)" else "2nd Division"
                                            pct >= 30.0 -> if (isHindi) "तृतीय श्रेणी (3rd Division)" else "3rd Division"
                                            else -> if (isHindi) "पुनः प्रयास करें" else "Needs Improvement"
                                        }
                                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
                                            Text(
                                                text = String.format(Locale.US, "%.2f%% — %s", pct, divText),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "NOTICES" -> if (config.noticesEnabled) {
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(s.latestNotices, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                TextButton(onClick = onOpenNoticesTab) { Text(if (isHindi) "सभी देखें" else "View All") }
                            }
                            notices.take(3).forEach { notice ->
                                Card(onClick = onOpenNoticesTab, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(if (notice.pinned) Icons.Default.PushPin else Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(if (isHindi) notice.titleHi else notice.titleEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                            Text(if (isHindi) notice.bodyHi else notice.bodyEn, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "TEACHERS" -> if (config.teachersEnabled && teachers.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(s.facultyTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                TextButton(onClick = { onNavigateToSubScreen("about") }) { Text(if (isHindi) "सभी देखें" else "View All") }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(teachers, key = { it.id }) { t ->
                                    Card(shape = MaterialTheme.shapes.medium, modifier = Modifier.width(200.dp)) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(t.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(if (isHindi) t.subjectsHi else t.subjectsEn, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                            if (t.qualification.isNotBlank() || t.experienceYears.isNotBlank()) {
                                                Text("${t.qualification} ${t.experienceYears}".trim(), style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "TOPPERS" -> {
                        val verifiedToppers = remember(toppers) { toppers.filter { it.studentConsentVerified } }
                        if (config.toppersEnabled && verifiedToppers.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(s.toppersGallery, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    TextButton(onClick = { onNavigateToSubScreen("toppers") }) { Text(if (isHindi) "सभी देखें" else "View All") }
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(verifiedToppers, key = { it.id }) { top ->
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                                            modifier = Modifier.width(190.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Text(top.studentName, fontWeight = FontWeight.Bold)
                                                Text("${top.percentage} • ${top.board} (${top.year})", style = MaterialTheme.typography.labelMedium)
                                                Text(if (isHindi) top.rankTitleHi else top.rankTitleEn, style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "FAQ" -> if (config.faqEnabled) {
                        val faqsList = config.faqs.ifEmpty { DefaultSeedData.defaultFaqItems }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(s.faqTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            faqsList.take(4).forEach { fq ->
                                Card(shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(if (isHindi) fq.questionHi else fq.questionEn, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                        Spacer(Modifier.height(4.dp))
                                        Text(if (isHindi) fq.answerHi else fq.answerEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
private fun QuickToolCard(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.heightIn(min = 76.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = CircleShape, modifier = Modifier.size(40.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.width(10.dp))
            Text(text = label, style = MaterialTheme.typography.labelLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}
