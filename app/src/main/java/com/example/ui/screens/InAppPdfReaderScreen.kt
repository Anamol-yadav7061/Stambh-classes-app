package com.example.ui.screens

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.graphics.createBitmap
import coil.compose.AsyncImage
import com.example.data.PdfDownloadManager
import com.example.i18n.stringsFor
import com.example.model.*
import com.example.ui.components.IntentActions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InAppPdfReaderScreen(
    book: BookItem,
    config: InstituteConfig = InstituteConfig(),
    studentProfile: StudentProfile? = null,
    language: AppLanguage,
    pdfManager: PdfDownloadManager,
    downloadProgress: Float?,
    existingProgress: BookProgress?,
    onDownloadClick: () -> Unit,
    onSaveProgress: (lastPage: Long, totalPages: Long, bookmarks: List<Long>, notes: List<BookNote>) -> Unit,
    onAddReadMinutes: (Long) -> Unit = {},
    onOpenLinkedQuiz: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val s = stringsFor(language, config.customLabels)
    val isHindi = language == AppLanguage.HINDI

    // Enforce screenshot & screen recording protection when book.blockScreenshots is true
    DisposableEffect(book.blockScreenshots) {
        val window = (context as? Activity)?.window
        if (book.blockScreenshots && window != null) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        onDispose {
            if (book.blockScreenshots && window != null) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
        }
    }

    // Track real reading minutes (log only if read >= 30 seconds)
    val startMs = remember(book.id) { System.currentTimeMillis() }
    DisposableEffect(book.id) {
        onDispose {
            val elapsedMs = System.currentTimeMillis() - startMs
            val mins = if (elapsedMs >= 30_000L) (elapsedMs / 60_000L).coerceAtLeast(1L) else 0L
            if (mins > 0L) onAddReadMinutes(mins)
        }
    }

    val localFile = remember(book.id) { pdfManager.getLocalPdfFile(book.id) }
    val fileReady = remember(book.id, downloadProgress) {
        pdfManager.isValidPdfFile(localFile)
    }

    var pageCount by remember { mutableIntStateOf(0) }
    var currentPage by rememberSaveable(book.id) {
        mutableIntStateOf((existingProgress?.lastPage ?: 0L).toInt().coerceAtLeast(0))
    }
    var hasUserNavigated by rememberSaveable(book.id) { mutableStateOf(false) }
    var initialSyncApplied by rememberSaveable(book.id) { mutableStateOf(existingProgress != null) }

    LaunchedEffect(existingProgress?.lastPage) {
        val remotePage = existingProgress?.lastPage?.toInt()
        if (remotePage != null && !hasUserNavigated && !initialSyncApplied) {
            currentPage = remotePage.coerceAtLeast(0)
            initialSyncApplied = true
        }
    }

    var nightMode by rememberSaveable(book.id) { mutableStateOf(false) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    var bookmarks by remember(existingProgress) {
        mutableStateOf(existingProgress?.bookmarkedPages?.toMutableList() ?: mutableListOf())
    }
    var notes by remember(existingProgress) {
        mutableStateOf(
            existingProgress?.notes?.map { map ->
                BookNote(
                    page = (map["page"] as? Number)?.toLong() ?: 0L,
                    text = map["text"] as? String ?: "",
                    highlightColor = map["highlightColor"] as? String ?: "YELLOW"
                )
            } ?: emptyList()
        )
    }

    var showBookmarksSheet by remember { mutableStateOf(false) }
    var showJumpDialog by remember { mutableStateOf(false) }
    var jumpInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }
    var noteSearchQuery by remember { mutableStateOf("") }
    var renderedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var renderError by remember { mutableStateOf<String?>(null) }

    // Recycle superseded or disposed page bitmaps to prevent OOM
    DisposableEffect(renderedBitmap) {
        val bmp = renderedBitmap
        onDispose {
            if (bmp != null && !bmp.isRecycled) {
                bmp.recycle()
            }
        }
    }

    fun navigateToPage(target: Int) {
        val maxIdx = (pageCount - 1).coerceAtLeast(0)
        val clamped = target.coerceIn(0, maxIdx)
        hasUserNavigated = true
        currentPage = clamped
        scale = 1f
        offsetX = 0f
        offsetY = 0f
    }

    LaunchedEffect(book.id) {
        if (!fileReady && book.pdfUrl.startsWith("http", ignoreCase = true)) {
            onDownloadClick()
        }
    }

    LaunchedEffect(fileReady, currentPage, nightMode) {
        if (!fileReady) return@LaunchedEffect
        val result = withContext(Dispatchers.IO) {
            try {
                ParcelFileDescriptor.open(localFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                    PdfRenderer(pfd).use { renderer ->
                        val count = renderer.pageCount
                        val safeIdx = currentPage.coerceIn(0, (count - 1).coerceAtLeast(0))
                        renderer.openPage(safeIdx).use { page ->
                            val bmpW = (page.width * 2).coerceIn(600, 2200)
                            val bmpH = (page.height * 2).coerceIn(800, 3200)
                            val raw = createBitmap(bmpW, bmpH)
                            val canvas = Canvas(raw)
                            canvas.drawColor(android.graphics.Color.WHITE)
                            page.render(raw, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

                            val finalBmp = if (nightMode) {
                                val inv = createBitmap(bmpW, bmpH)
                                val invCanvas = Canvas(inv)
                                val paint = Paint().apply {
                                    colorFilter = ColorMatrixColorFilter(
                                        ColorMatrix(
                                            floatArrayOf(
                                                -1f, 0f, 0f, 0f, 255f,
                                                0f, -1f, 0f, 0f, 255f,
                                                0f, 0f, -1f, 0f, 255f,
                                                0f, 0f, 0f, 1f, 0f
                                            )
                                        )
                                    )
                                }
                                invCanvas.drawBitmap(raw, 0f, 0f, paint)
                                raw.recycle()
                                inv
                            } else raw
                            Triple(count, safeIdx, finalBmp)
                        }
                    }
                }
            } catch (e: Exception) {
                renderError = e.localizedMessage ?: "Cannot render PDF"
                null
            }
        }
        if (result != null) {
            val (count, safeIdx, finalBmp) = result
            pageCount = count
            if (safeIdx != currentPage) currentPage = safeIdx
            renderedBitmap = finalBmp
            renderError = null
        }
    }

    LaunchedEffect(currentPage, pageCount, hasUserNavigated) {
        if (pageCount > 0 && hasUserNavigated) {
            onSaveProgress(currentPage.toLong(), pageCount.toLong(), bookmarks, notes)
        }
    }

    val allowExternalBrowser = book.pdfUrl.startsWith("http", ignoreCase = true) &&
        !book.blockCopy &&
        book.allowDownload &&
        config.offlineDownloadEnabled

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text(if (isHindi) book.titleHi else book.titleEn, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                        if (pageCount > 0) {
                            Text("${s.pages}: ${currentPage + 1} / $pageCount", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { nightMode = !nightMode }, modifier = Modifier.size(48.dp)) {
                        Icon(if (nightMode) Icons.Default.LightMode else Icons.Default.DarkMode, contentDescription = s.nightMode)
                    }
                    IconButton(onClick = {
                        val p = currentPage.toLong()
                        bookmarks = if (p in bookmarks) (bookmarks - p).toMutableList() else (bookmarks + p).toMutableList()
                        onSaveProgress(currentPage.toLong(), pageCount.toLong(), bookmarks, notes)
                    }, modifier = Modifier.size(48.dp)) {
                        Icon(
                            if (currentPage.toLong() in bookmarks) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = s.bookmarks,
                            tint = if (currentPage.toLong() in bookmarks) MaterialTheme.colorScheme.tertiary else LocalContentColor.current
                        )
                    }
                    IconButton(onClick = { showBookmarksSheet = true }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.EditNote, contentDescription = s.bookmarks)
                    }
                }
            )
        },
        bottomBar = {
            Surface(tonalElevation = 4.dp) {
                Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp)) {
                    if (pageCount > 1) {
                        Slider(
                            value = currentPage.toFloat().coerceIn(0f, (pageCount - 1).toFloat()),
                            onValueChange = { navigateToPage(it.toInt()) },
                            valueRange = 0f..(pageCount - 1).toFloat()
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (currentPage > 0) navigateToPage(currentPage - 1) }, enabled = currentPage > 0, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.AutoMirrored.Filled.NavigateBefore, contentDescription = s.previous)
                        }
                        TextButton(onClick = { jumpInput = "${currentPage + 1}"; showJumpDialog = true }) {
                            Text("${s.goToPage} (${currentPage + 1}/$pageCount)")
                        }
                        if (book.linkedQuizId.isNotBlank()) {
                            FilledTonalButton(onClick = { onOpenLinkedQuiz(book.linkedQuizId) }, modifier = Modifier.testTag("reader_take_quiz_button")) {
                                Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(s.takeChapterQuiz, maxLines = 1)
                            }
                        }
                        IconButton(onClick = { if (currentPage < pageCount - 1) navigateToPage(currentPage + 1) }, enabled = currentPage < pageCount - 1, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = s.next)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .clipToBounds()
                .onSizeChanged { containerSize = it }
                .background(if (nightMode) Color.Black else MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            when {
                downloadProgress != null -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        CircularProgressIndicator(progress = { downloadProgress })
                        Spacer(Modifier.height(12.dp))
                        Text("${(downloadProgress * 100).toInt()}% डाउनलोड हो रहा है...")
                    }
                }
                !fileReady -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(12.dp))
                        Text(if (isHindi) "PDF पढ़ने के लिए लोड करें" else "Load PDF to read in-app", style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (book.allowDownload && config.offlineDownloadEnabled) {
                                Button(onClick = onDownloadClick) { Text(s.download) }
                            }
                            if (allowExternalBrowser) {
                                OutlinedButton(onClick = { IntentActions.openUrl(context, book.pdfUrl) }) {
                                    Text(if (isHindi) "ब्राउज़र में खोलें" else "Open Link")
                                }
                            }
                        }
                    }
                }
                renderError != null -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        Text(renderError ?: "Error", color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(10.dp))
                        if (allowExternalBrowser) {
                            Button(onClick = { IntentActions.openUrl(context, book.pdfUrl) }) {
                                Text(if (isHindi) "बाहरी PDF व्यूअर में खोलें" else "Open External PDF")
                            }
                        }
                    }
                }
                renderedBitmap != null -> {
                    val bmp = renderedBitmap!!
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "PDF Page ${currentPage + 1}",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onDoubleTap = {
                                        if (scale > 1.2f) {
                                            scale = 1f
                                            offsetX = 0f
                                            offsetY = 0f
                                        } else {
                                            scale = 2.2f
                                        }
                                    }
                                )
                            }
                            .pointerInput(containerSize) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val newScale = (scale * zoom).coerceIn(1f, 4f)
                                    scale = newScale
                                    if (newScale > 1f) {
                                        val maxX = (containerSize.width * (newScale - 1f)) / 2f
                                        val maxY = (containerSize.height * (newScale - 1f)) / 2f
                                        offsetX = (offsetX + pan.x).coerceIn(-maxX, maxX)
                                        offsetY = (offsetY + pan.y).coerceIn(-maxY, maxY)
                                    } else {
                                        offsetX = 0f
                                        offsetY = 0f
                                    }
                                }
                            }
                            .graphicsLayer(scaleX = scale, scaleY = scale, translationX = offsetX, translationY = offsetY)
                    )
                }
                else -> CircularProgressIndicator()
            }

            // Diagonal Security Watermark Overlay (Student Name + Phone + Institute Logo)
            if (book.enableWatermark && fileReady) {
                val wmLabel = listOfNotNull(
                    config.instituteName,
                    studentProfile?.name?.takeIf { it.isNotBlank() },
                    studentProfile?.phone?.takeIf { it.isNotBlank() }
                ).joinToString(" • ")
                Column(
                    modifier = Modifier.fillMaxSize().rotate(-26f).alpha(0.16f),
                    verticalArrangement = Arrangement.SpaceEvenly,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (config.watermarkLogoUrl.isNotBlank()) {
                        AsyncImage(model = config.watermarkLogoUrl, contentDescription = null, modifier = Modifier.size(64.dp))
                    }
                    repeat(3) {
                        Text(
                            text = wmLabel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (nightMode) Color.White else Color.Black
                        )
                    }
                }
            }
        }
    }

    if (showJumpDialog) {
        AlertDialog(
            onDismissRequest = { showJumpDialog = false },
            title = { Text(s.goToPage) },
            text = {
                OutlinedTextField(value = jumpInput, onValueChange = { jumpInput = it.filter { ch -> ch.isDigit() } }, label = { Text("1 - $pageCount") }, singleLine = true)
            },
            confirmButton = {
                TextButton(onClick = {
                    val p = jumpInput.toIntOrNull()
                    if (p != null && p in 1..pageCount) {
                        navigateToPage(p - 1)
                    }
                    showJumpDialog = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showJumpDialog = false }) { Text("Cancel") } }
        )
    }

    if (showBookmarksSheet) {
        ModalBottomSheet(onDismissRequest = { showBookmarksSheet = false }) {
            Column(modifier = Modifier.fillMaxWidth().imePadding().padding(16.dp)) {
                Text(s.bookmarks, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                if (bookmarks.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                        bookmarks.sorted().forEach { pg ->
                            AssistChip(onClick = { navigateToPage(pg.toInt()); showBookmarksSheet = false }, label = { Text("P.${pg + 1}") })
                        }
                    }
                }
                OutlinedTextField(value = noteInput, onValueChange = { noteInput = it }, label = { Text("${s.addNoteHint} (P.${currentPage + 1})") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (noteInput.isNotBlank()) {
                            notes = notes + BookNote(currentPage.toLong(), noteInput.trim(), "YELLOW")
                            onSaveProgress(currentPage.toLong(), pageCount.toLong(), bookmarks, notes)
                            noteInput = ""
                        }
                    },
                    modifier = Modifier.align(Alignment.End)
                ) { Text(s.saveNote) }
                if (notes.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = noteSearchQuery,
                        onValueChange = { noteSearchQuery = it },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        placeholder = { Text(if (isHindi) "नोट्स खोजें..." else "Search notes...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(10.dp))
                val filteredNotes = remember(notes, noteSearchQuery) {
                    if (noteSearchQuery.isBlank()) notes
                    else notes.filter { it.text.contains(noteSearchQuery, ignoreCase = true) || "${it.page + 1}".contains(noteSearchQuery) }
                }
                LazyColumn(modifier = Modifier.heightIn(max = 220.dp)) {
                    items(filteredNotes) { n ->
                        Card(onClick = { navigateToPage(n.page.toInt()); showBookmarksSheet = false }, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Page ${n.page + 1}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(n.text, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}
