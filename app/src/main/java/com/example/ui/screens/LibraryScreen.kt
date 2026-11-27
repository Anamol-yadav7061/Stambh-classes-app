package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DefaultSeedData
import com.example.i18n.stringsFor
import com.example.model.*
import com.example.ui.components.IntentActions

@Composable
fun LibraryScreen(
    books: List<BookItem>,
    config: InstituteConfig = InstituteConfig(),
    studentProfile: StudentProfile? = null,
    ncertLinks: List<NcertOfficialLink> = DefaultSeedData.defaultNcertLinks,
    language: AppLanguage,
    downloadedIds: Set<String>,
    downloadProgress: Map<String, Float>,
    bookProgressMap: Map<String, BookProgress>,
    onOpenBook: (BookItem) -> Unit,
    onDownloadBook: (BookItem) -> Unit,
    onRemoveOffline: (String) -> Unit,
    onOpenLinkedQuiz: (String) -> Unit
) {
    val context = LocalContext.current
    val s = stringsFor(language, config.customLabels)
    val isHindi = language == AppLanguage.HINDI

    var searchQuery by remember { mutableStateOf("") }
    var selectedClass by remember { mutableStateOf<Long?>(null) }
    var selectedType by remember { mutableStateOf<String?>(null) }
    var offlineOnly by remember { mutableStateOf(false) }

    var passcodeTargetBook by remember { mutableStateOf<BookItem?>(null) }
    var passcodeInput by remember { mutableStateOf("") }
    var passcodeError by remember { mutableStateOf(false) }

    val now = remember { System.currentTimeMillis() }
    val classChips = remember(config.customClassesCsv) {
        config.customClassesCsv.split(",").mapNotNull { it.trim().toLongOrNull() }.ifEmpty { (7L..12L).toList() }
    }
    val categoryChips = remember(config.customBookCategoriesCsv) {
        config.customBookCategoriesCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }

    val filteredBooks = remember(books, searchQuery, selectedClass, selectedType, offlineOnly, downloadedIds, studentProfile, now) {
        books.filter { book ->
            val publishedOk = book.status == "PUBLISHED" &&
                (book.publishAtMillis == 0L || book.publishAtMillis <= now) &&
                (book.expiresAtMillis == 0L || book.expiresAtMillis >= now)
            val scopeOk = when (book.visibilityScope) {
                "CLASS" -> studentProfile == null || studentProfile.studentClass == book.studentClass
                "BATCH" -> book.allowedBatch.isBlank() || studentProfile?.assignedBatch?.equals(book.allowedBatch, ignoreCase = true) == true
                "SELECTED_STUDENTS" -> studentProfile != null && studentProfile.userId in book.allowedStudentUids
                else -> true
            }
            val matchQuery = searchQuery.isBlank() ||
                book.titleHi.contains(searchQuery, ignoreCase = true) ||
                book.titleEn.contains(searchQuery, ignoreCase = true) ||
                book.subject.contains(searchQuery, ignoreCase = true) ||
                book.tagsCsv.contains(searchQuery, ignoreCase = true)
            val matchClass = selectedClass == null || book.studentClass == selectedClass
            val matchType = selectedType == null || book.bookType.equals(selectedType, ignoreCase = true)
            val matchOffline = !offlineOnly || book.id in downloadedIds
            publishedOk && scopeOk && matchQuery && matchClass && matchType && matchOffline
        }.sortedWith(compareByDescending<BookItem> { it.pinned }.thenBy { it.orderIndex })
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text(s.searchHint) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("library_search_input")
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(selected = selectedClass == null, onClick = { selectedClass = null }, label = { Text(s.allClasses) })
                }
                items(classChips) { cls ->
                    FilterChip(
                        selected = selectedClass == cls,
                        onClick = { selectedClass = if (selectedClass == cls) null else cls },
                        label = { Text(if (isHindi) "कक्षा $cls" else "Class $cls") }
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedType == null && !offlineOnly,
                        onClick = { selectedType = null; offlineOnly = false },
                        label = { Text(s.allTypes) }
                    )
                }
                items(categoryChips) { cat ->
                    val label = BookType.entries.firstOrNull { it.name == cat }?.let { if (isHindi) it.labelHi else it.labelEn } ?: cat
                    FilterChip(
                        selected = selectedType == cat,
                        onClick = { selectedType = if (selectedType == cat) null else cat },
                        label = { Text(label) }
                    )
                }
                if (config.offlineDownloadEnabled) {
                    item {
                        FilterChip(
                            selected = offlineOnly,
                            onClick = { offlineOnly = !offlineOnly },
                            leadingIcon = { Icon(Icons.Default.OfflinePin, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text(s.offlineSaved) }
                        )
                    }
                }
            }
        }

        // Dedicated Dynamic Official NCERT Section
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(8.dp))
                        Text(s.ncertOfficialSection, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(s.ncertOfficialDesc, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                    val sourceNcert = ncertLinks.ifEmpty { DefaultSeedData.defaultNcertLinks }
                    val filteredNcert = sourceNcert.filter { selectedClass == null || it.studentClass == selectedClass }
                    if (filteredNcert.isEmpty()) {
                        Text(
                            text = if (isHindi) "इस कक्षा के लिए अभी NCERT लिंक नहीं जुड़ा है।" else "No official NCERT link added for this class yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(filteredNcert, key = { it.id }) { nl ->
                                FilledTonalButton(
                                    onClick = { IntentActions.openUrl(context, nl.officialUrl) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(if (isHindi) nl.chapterTitleHi else nl.chapterTitleEn)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (filteredBooks.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.LibraryBooks, contentDescription = null, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(s.noDataYet, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        } else {
            items(filteredBooks, key = { it.id }) { book ->
                val isDownloaded = book.id in downloadedIds
                val progress = downloadProgress[book.id]
                val readingProgress = bookProgressMap[book.id]

                ElevatedCard(
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth().testTag("book_card_${book.id}")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.size(54.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    val icon = when (book.mediaType) {
                                        "VIDEO" -> Icons.Default.PlayCircle
                                        "AUDIO" -> Icons.Default.Audiotrack
                                        else -> Icons.Default.PictureAsPdf
                                    }
                                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (book.pinned) {
                                        Icon(Icons.Default.PushPin, contentDescription = s.pinned, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = if (isHindi) book.titleHi else book.titleEn,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (book.newBadge) {
                                        Spacer(Modifier.width(6.dp))
                                        Badge { Text("NEW") }
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${if (isHindi) "कक्षा" else "Class"} ${book.studentClass} • ${book.subject} • ${book.bookType}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                val desc = if (isHindi) book.descriptionHi else book.descriptionEn
                                if (desc.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(desc, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }

                        if (readingProgress != null && readingProgress.totalPages > 0) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = if (isHindi) "अंतिम पढ़ा गया पृष्ठ: ${readingProgress.lastPage + 1} / ${readingProgress.totalPages}"
                                else "Last read: Page ${readingProgress.lastPage + 1} / ${readingProgress.totalPages}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        if (progress != null) {
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                        }

                        Spacer(Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (book.allowRead) {
                                Button(
                                    onClick = {
                                        if (book.visibilityScope == "PASSCODE" && book.accessPasscode.isNotBlank()) {
                                            passcodeTargetBook = book; passcodeInput = ""; passcodeError = false
                                        } else if (book.mediaType != "PDF" && book.mediaUrl.isNotBlank()) {
                                            IntentActions.openUrl(context, book.mediaUrl)
                                        } else {
                                            onOpenBook(book)
                                        }
                                    },
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("open_book_${book.id}")
                                ) {
                                    Icon(if (book.mediaType == "PDF") Icons.Default.ChromeReaderMode else Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (book.mediaType == "PDF") s.readBook else (if (isHindi) "चलाएँ" else "Play"))
                                }
                            }

                            if (book.allowDownload && config.offlineDownloadEnabled && book.mediaType == "PDF") {
                                if (isDownloaded) {
                                    FilledTonalButton(onClick = { onRemoveOffline(book.id) }, modifier = Modifier.height(48.dp)) {
                                        Icon(Icons.Default.OfflinePin, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(s.downloaded)
                                    }
                                } else {
                                    OutlinedButton(onClick = { onDownloadBook(book) }, enabled = progress == null, modifier = Modifier.height(48.dp)) {
                                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(s.download)
                                    }
                                }
                            }

                            if (book.linkedQuizId.isNotBlank()) {
                                IconButton(onClick = { onOpenLinkedQuiz(book.linkedQuizId) }, modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.Default.Quiz, contentDescription = s.takeChapterQuiz, tint = MaterialTheme.colorScheme.tertiary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val pBook = passcodeTargetBook
    if (pBook != null) {
        AlertDialog(
            onDismissRequest = { passcodeTargetBook = null },
            title = { Text(if (isHindi) "पासकोड दर्ज करें" else "Enter Book Passcode") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = passcodeInput,
                        onValueChange = { passcodeInput = it; passcodeError = false },
                        label = { Text("Passcode") },
                        singleLine = true
                    )
                    if (passcodeError) {
                        Text(if (isHindi) "गलत पासकोड" else "Incorrect passcode", color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (passcodeInput == pBook.accessPasscode) {
                        val b = pBook
                        passcodeTargetBook = null
                        if (b.mediaType != "PDF" && b.mediaUrl.isNotBlank()) IntentActions.openUrl(context, b.mediaUrl)
                        else onOpenBook(b)
                    } else {
                        passcodeError = true
                    }
                }) { Text(if (isHindi) "खोलें" else "Unlock") }
            },
            dismissButton = { TextButton(onClick = { passcodeTargetBook = null }) { Text(if (isHindi) "रद्द करें" else "Cancel") } }
        )
    }
}
