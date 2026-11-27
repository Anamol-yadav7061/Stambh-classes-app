package com.example.ui.screens

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.i18n.stringsFor
import com.example.model.*
import com.example.ui.components.InstituteLogoImage
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.delay
import java.util.Locale

private data class ShuffledQuestion(
    val originalIndex: Int,
    val question: QuizQuestion,
    val optionIndices: List<Int>,
    val correctShuffledPositions: Set<Int>
)

private val answerMapSaver: Saver<SnapshotStateMap<Int, Set<Int>>, String> = Saver(
    save = { map ->
        map.entries.joinToString(";") { (qIdx, opts) ->
            "$qIdx:${opts.joinToString(",")}"
        }
    },
    restore = { raw ->
        mutableStateMapOf<Int, Set<Int>>().apply {
            if (raw.isNotBlank()) {
                raw.split(";").forEach { entry ->
                    val parts = entry.split(":")
                    val qIdx = parts.getOrNull(0)?.toIntOrNull()
                    val opts = parts.getOrNull(1)?.split(",")?.mapNotNull { it.toIntOrNull() }?.toSet()
                    if (qIdx != null && !opts.isNullOrEmpty()) {
                        put(qIdx, opts)
                    }
                }
            }
        }
    }
)

private val reviewListSaver: Saver<SnapshotStateList<Int>, String> = Saver(
    save = { list -> list.joinToString(",") },
    restore = { raw ->
        mutableStateListOf<Int>().apply {
            if (raw.isNotBlank()) {
                raw.split(",").mapNotNull { it.toIntOrNull() }.forEach { add(it) }
            }
        }
    }
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizPlayerScreen(
    quiz: QuizItem,
    config: InstituteConfig = InstituteConfig(),
    studentName: String = "Student",
    language: AppLanguage,
    onSubmitScore: (score: Long, correctCount: Long, wrongIndices: List<Long>, timeTakenSec: Long) -> Unit,
    onExit: () -> Unit
) {
    val s = stringsFor(language, config.customLabels)
    val isHindi = language == AppLanguage.HINDI

    var showExitConfirm by remember { mutableStateOf(false) }

    val orderPlanRaw = rememberSaveable(quiz.id) {
        val baseIndices = quiz.questions.indices.toList()
        val qOrder = if (quiz.shuffleQuestions) baseIndices.shuffled() else baseIndices
        qOrder.joinToString(";") { origIdx ->
            val q = quiz.questions[origIdx]
            val count = q.optionsEn.size.coerceAtLeast(q.optionsHi.size).coerceAtLeast(4)
            val baseOpts = (0 until count).toList()
            val optOrder = if (quiz.shuffleOptions) baseOpts.shuffled() else baseOpts
            "$origIdx:${optOrder.joinToString(",")}"
        }
    }

    val shuffledQuestions = remember(quiz.id, orderPlanRaw) {
        if (orderPlanRaw.isBlank()) {
            emptyList()
        } else {
            orderPlanRaw.split(";").mapNotNull { token ->
                val parts = token.split(":")
                val origIdx = parts.getOrNull(0)?.toIntOrNull() ?: return@mapNotNull null
                val q = quiz.questions.getOrNull(origIdx) ?: return@mapNotNull null
                val optOrder = parts.getOrNull(1)?.split(",")?.mapNotNull { it.toIntOrNull() }
                    ?.takeIf { it.isNotEmpty() } ?: (0 until q.optionsEn.size.coerceAtLeast(q.optionsHi.size).coerceAtLeast(4)).toList()
                val correctOriginals = if (q.multiSelect && q.correctIndices.isNotEmpty()) {
                    q.correctIndices.map { it.toInt() }.toSet()
                } else {
                    setOf(q.correctIndex.toInt())
                }
                val correctPositions = optOrder.mapIndexedNotNull { pos, orig ->
                    if (orig in correctOriginals) pos else null
                }.toSet()
                ShuffledQuestion(origIdx, q, optOrder, correctPositions)
            }
        }
    }

    var currentIndex by rememberSaveable(quiz.id) { mutableIntStateOf(0) }
    val selectedAnswers = rememberSaveable(quiz.id, saver = answerMapSaver) { mutableStateMapOf() }
    val markedForReview = rememberSaveable(quiz.id, saver = reviewListSaver) { mutableStateListOf() }
    var submitted by rememberSaveable(quiz.id) { mutableStateOf(false) }

    val totalDurationSec = (quiz.durationMinutes * 60L).coerceAtLeast(60L)
    val quizEndElapsedMs = rememberSaveable(quiz.id) {
        SystemClock.elapsedRealtime() + totalDurationSec * 1000L
    }
    var perQEndElapsedMs by rememberSaveable(quiz.id) {
        mutableLongStateOf(
            if (quiz.perQuestionSeconds > 0L) SystemClock.elapsedRealtime() + quiz.perQuestionSeconds * 1000L
            else 0L
        )
    }

    var remainingSec by remember(quiz.id) {
        mutableLongStateOf(((quizEndElapsedMs - SystemClock.elapsedRealtime() + 999L) / 1000L).coerceAtLeast(0L))
    }
    var perQRemaining by remember(quiz.id) {
        mutableLongStateOf(
            if (quiz.perQuestionSeconds > 0L) ((perQEndElapsedMs - SystemClock.elapsedRealtime() + 999L) / 1000L).coerceAtLeast(0L)
            else 0L
        )
    }

    fun moveToQuestion(targetIndex: Int) {
        val safeTarget = targetIndex.coerceIn(0, (shuffledQuestions.size - 1).coerceAtLeast(0))
        currentIndex = safeTarget
        if (quiz.perQuestionSeconds > 0L) {
            perQEndElapsedMs = SystemClock.elapsedRealtime() + quiz.perQuestionSeconds * 1000L
            perQRemaining = quiz.perQuestionSeconds
        }
    }

    fun evaluateScore(): Triple<Long, Long, List<Long>> {
        var correct = 0L
        var wrongCount = 0L
        val wrongList = mutableListOf<Long>()
        shuffledQuestions.forEachIndexed { idx, sq ->
            val chosen = selectedAnswers[idx] ?: emptySet()
            if (chosen.isNotEmpty() && chosen == sq.correctShuffledPositions) {
                correct++
            } else {
                if (chosen.isNotEmpty()) wrongCount++
                wrongList.add(sq.originalIndex.toLong())
            }
        }
        val maxScore = (shuffledQuestions.size * quiz.marksPerCorrect).coerceAtLeast(1L).toDouble()
        val rawMarks = (correct * quiz.marksPerCorrect) - (wrongCount * quiz.negativeMarks)
        val pct = ((rawMarks.coerceAtLeast(0.0) * 100.0) / maxScore).toLong().coerceIn(0L, 100L)
        return Triple(pct, correct, wrongList)
    }

    fun finishQuiz() {
        if (submitted) return
        submitted = true
        val (pct, correct, wrongList) = evaluateScore()
        val remNow = ((quizEndElapsedMs - SystemClock.elapsedRealtime()) / 1000L).coerceAtLeast(0L)
        val elapsed = (totalDurationSec - remNow).coerceAtLeast(1L)
        onSubmitScore(pct, correct, wrongList, elapsed)
    }

    fun syncClocks() {
        if (submitted) return
        val now = SystemClock.elapsedRealtime()
        val rem = ((quizEndElapsedMs - now + 999L) / 1000L).coerceAtLeast(0L)
        remainingSec = rem
        if (rem <= 0L) {
            finishQuiz()
            return
        }
        if (quiz.perQuestionSeconds > 0L) {
            val pq = ((perQEndElapsedMs - now + 999L) / 1000L).coerceAtLeast(0L)
            if (pq <= 0L) {
                if (currentIndex < shuffledQuestions.lastIndex) {
                    moveToQuestion(currentIndex + 1)
                } else {
                    finishQuiz()
                }
            } else {
                perQRemaining = pq
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, submitted) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                syncClocks()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(submitted) {
        while (!submitted) {
            syncClocks()
            delay(500L)
        }
    }

    BackHandler {
        if (submitted) onExit() else showExitConfirm = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = { if (submitted) onExit() else showExitConfirm = true },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text(if (isHindi) quiz.titleHi else quiz.titleEn, maxLines = 1, style = MaterialTheme.typography.titleMedium) },
                actions = {
                    if (!submitted) {
                        val mins = remainingSec / 60
                        val secs = remainingSec % 60
                        val label = if (quiz.perQuestionSeconds > 0L) {
                            "${String.format(Locale.US, "%02d:%02d", mins, secs)} (${perQRemaining}s)"
                        } else String.format(Locale.US, "%02d:%02d", mins, secs)
                        AssistChip(
                            onClick = {},
                            leadingIcon = { Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text(label) },
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (!submitted) {
            val current = shuffledQuestions.getOrNull(currentIndex)
            if (current == null) {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { Text(s.noDataYet) }
                return@Scaffold
            }

            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).widthIn(max = 700.dp)
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    itemsIndexed(shuffledQuestions) { idx, _ ->
                        val answered = !selectedAnswers[idx].isNullOrEmpty()
                        val review = idx in markedForReview
                        FilterChip(
                            selected = idx == currentIndex,
                            onClick = { moveToQuestion(idx) },
                            label = { Text("${idx + 1}" + if (review) "★" else "", fontWeight = if (answered) FontWeight.Bold else FontWeight.Normal) }
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Card(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth().weight(1f)) {
                    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            Text(
                                text = "Q${currentIndex + 1} / ${shuffledQuestions.size}" +
                                    if (current.question.multiSelect) (if (isHindi) " (एक से अधिक सही)" else " (Multi-Select)") else "",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(if (isHindi) current.question.questionHi else current.question.questionEn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (current.question.imageUrl.isNotBlank()) {
                                Spacer(Modifier.height(10.dp))
                                AsyncImage(
                                    model = current.question.imageUrl,
                                    contentDescription = "Question Image",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxWidth().heightIn(max = 180.dp).clip(RoundedCornerShape(12.dp))
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                        }

                        itemsIndexed(current.optionIndices) { shuffledPos, origIdx ->
                            val optionsList = if (isHindi && current.question.optionsHi.isNotEmpty()) current.question.optionsHi else current.question.optionsEn
                            val optionText = optionsList.getOrElse(origIdx) { "Option ${shuffledPos + 1}" }
                            val chosenSet = selectedAnswers[currentIndex] ?: emptySet()
                            val isSelected = shuffledPos in chosenSet

                            fun toggleOption() {
                                selectedAnswers[currentIndex] = if (current.question.multiSelect) {
                                    if (isSelected) chosenSet - shuffledPos else chosenSet + shuffledPos
                                } else setOf(shuffledPos)
                            }

                            OutlinedCard(
                                onClick = { toggleOption() },
                                border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                                colors = CardDefaults.outlinedCardColors(containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth().testTag("quiz_option_$shuffledPos")
                            ) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (current.question.multiSelect) {
                                        Checkbox(checked = isSelected, onCheckedChange = { toggleOption() })
                                    } else {
                                        RadioButton(selected = isSelected, onClick = { toggleOption() })
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(optionText, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    val isMarked = currentIndex in markedForReview
                    OutlinedButton(
                        onClick = { if (isMarked) markedForReview.remove(currentIndex) else markedForReview.add(currentIndex) },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(if (isMarked) Icons.Default.Flag else Icons.Default.OutlinedFlag, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isMarked) s.markedReview else s.markReview)
                    }
                    Button(
                        onClick = { finishQuiz() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                        modifier = Modifier.height(48.dp).testTag("submit_quiz_button")
                    ) { Text(s.submitQuiz) }
                }

                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilledTonalButton(onClick = { if (currentIndex > 0) moveToQuestion(currentIndex - 1) }, enabled = currentIndex > 0, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text(s.previous)
                    }
                    Button(
                        onClick = { if (currentIndex < shuffledQuestions.lastIndex) moveToQuestion(currentIndex + 1) else finishQuiz() },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text(if (currentIndex < shuffledQuestions.lastIndex) s.next else s.submitQuiz) }
                }
            }
        } else {
            val (pct, correctCount, _) = evaluateScore()
            val total = shuffledQuestions.size.coerceAtLeast(1)
            val passed = pct >= quiz.passMarksPercent

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.tertiary)
                            Spacer(Modifier.height(8.dp))
                            Text(s.scoreSummary, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            if (quiz.showResultImmediately) {
                                Text("$pct% ($correctCount / $total)", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (passed) (if (isHindi) "उत्तीर्ण (Passed) ✓" else "Passed ✓")
                                    else (if (isHindi) "उत्तीर्णांक: ${quiz.passMarksPercent}% — पुनः प्रयास करें" else "Pass mark: ${quiz.passMarksPercent}%"),
                                    color = if (passed) SuccessGreen else ErrorRed,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Text(
                                    if (isHindi) "आपका टेस्ट सुरक्षित जमा हो गया है। परिणाम एडमिन द्वारा जारी किया जाएगा।" else "Submitted! Results will be published by Admin.",
                                    textAlign = TextAlign.Center
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Button(onClick = onExit) { Text(if (isHindi) "क्विज़ सूची पर लौटें" else "Back to Quizzes") }
                        }
                    }
                }

                if (quiz.showResultImmediately && quiz.certificateEnabled && passed) {
                    item {
                        Card(
                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.tertiary),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)),
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                InstituteLogoImage(logoUrl = config.reportCardLogoUrl, size = 56.dp)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = if (isHindi) "उत्कृष्टता प्रमाणपत्र (Certificate)" else "Certificate of Achievement",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(config.instituteName, style = MaterialTheme.typography.labelLarge)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = if (isHindi) "$studentName ने '${quiz.titleHi}' में $pct% अंकों के साथ सफलता प्राप्त की।"
                                    else "Awarded to $studentName for passing '${quiz.titleEn}' with $pct%.",
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                if (quiz.showResultImmediately && quiz.showCorrectAnswers) {
                    item { Text(s.reviewAnswers, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                    itemsIndexed(shuffledQuestions) { idx, sq ->
                        val chosen = selectedAnswers[idx] ?: emptySet()
                        val isRight = chosen.isNotEmpty() && chosen == sq.correctShuffledPositions
                        val opts = if (isHindi && sq.question.optionsHi.isNotEmpty()) sq.question.optionsHi else sq.question.optionsEn
                        val correctText = sq.correctShuffledPositions.mapNotNull { pos ->
                            sq.optionIndices.getOrNull(pos)?.let { opts.getOrNull(it) }
                        }.joinToString(", ")
                        val chosenText = if (chosen.isEmpty()) "-" else chosen.mapNotNull { pos ->
                            sq.optionIndices.getOrNull(pos)?.let { opts.getOrNull(it) }
                        }.joinToString(", ")

                        Card(shape = MaterialTheme.shapes.medium, border = BorderStroke(1.5.dp, if (isRight) SuccessGreen else ErrorRed), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("Q${idx + 1}. ${if (isHindi) sq.question.questionHi else sq.question.questionEn}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(6.dp))
                                Text("${if (isHindi) "आपका उत्तर" else "Your Answer"}: $chosenText", color = if (isRight) SuccessGreen else ErrorRed)
                                Text("${if (isHindi) "सही उत्तर" else "Correct Answer"}: $correctText", color = SuccessGreen, fontWeight = FontWeight.SemiBold)
                                val exp = if (isHindi) sq.question.explanationHi else sq.question.explanationEn
                                if (exp.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text("${s.explanation}: $exp", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showExitConfirm && !submitted) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text(if (isHindi) "क्विज़ से बाहर निकलें?" else "Exit Quiz?") },
            text = {
                Text(
                    if (isHindi) "यदि आप अभी बाहर जाते हैं तो आपके चुने गए उत्तर जमा नहीं होंगे।"
                    else "If you exit now without submitting, your current answers will not be saved."
                )
            },
            confirmButton = {
                Button(onClick = { showExitConfirm = false; onExit() }) {
                    Text(if (isHindi) "बाहर जाएँ" else "Exit")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = { showExitConfirm = false; finishQuiz() }) {
                        Text(s.submitQuiz)
                    }
                    TextButton(onClick = { showExitConfirm = false }) {
                        Text(if (isHindi) "जारी रखें" else "Continue")
                    }
                }
            }
        )
    }
}
