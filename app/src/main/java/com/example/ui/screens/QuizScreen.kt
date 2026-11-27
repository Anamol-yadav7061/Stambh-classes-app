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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.stringsFor
import com.example.model.*

@Composable
fun QuizScreen(
    quizzes: List<QuizItem>,
    attempts: List<QuizAttempt>,
    leaderboard: List<LeaderboardEntry>,
    studentProfile: StudentProfile?,
    config: InstituteConfig = InstituteConfig(),
    language: AppLanguage,
    onStartQuiz: (QuizItem) -> Unit,
    onToggleHideLeaderboard: (Boolean) -> Unit
) {
    val s = stringsFor(language, config.customLabels)
    val isHindi = language == AppLanguage.HINDI

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedSubject by remember { mutableStateOf<String?>(null) }

    val now = remember { System.currentTimeMillis() }
    val availableQuizzes = remember(quizzes, studentProfile, now) {
        quizzes.filter { q ->
            val timeOk = (q.startAtMillis == 0L || q.startAtMillis <= now) &&
                (q.endAtMillis == 0L || q.endAtMillis >= now)
            val batchOk = q.targetBatch.equals("ALL", ignoreCase = true) ||
                q.targetBatch.isBlank() ||
                studentProfile?.assignedBatch?.equals(q.targetBatch, ignoreCase = true) == true
            timeOk && batchOk
        }
    }

    val subjects = remember(availableQuizzes) { availableQuizzes.map { it.subject }.distinct() }
    val filteredQuizzes = remember(availableQuizzes, selectedSubject) {
        if (selectedSubject == null) availableQuizzes else availableQuizzes.filter { it.subject == selectedSubject }
    }
    val dailyQuiz = remember(availableQuizzes) {
        availableQuizzes.firstOrNull { it.dailyChallenge } ?: availableQuizzes.firstOrNull()
    }

    val avgScore = remember(attempts) {
        if (attempts.isEmpty()) 0 else attempts.map { it.score }.average().toInt()
    }
    val weakSubject = remember(attempts) {
        attempts.groupBy { it.subject }
            .mapValues { (_, list) -> list.map { it.score }.average() }
            .minByOrNull { it.value }?.key
    }

    Column(modifier = Modifier.fillMaxSize().widthIn(max = 720.dp)) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(if (isHindi) "सभी क्विज़" else "Quizzes") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(if (isHindi) "प्रगति व इतिहास" else "Progress") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text(s.leaderboard) })
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (dailyQuiz != null) {
                        val dailyAttemptsUsed = attempts.count { it.quizId == dailyQuiz.id }
                        val dailyAllowed = dailyQuiz.maxAttempts <= 0L || dailyAttemptsUsed < dailyQuiz.maxAttempts
                        item {
                            Card(
                                shape = MaterialTheme.shapes.large,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                                            Spacer(Modifier.width(6.dp))
                                            Text(s.dailyQuiz, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        }
                                        AssistChip(onClick = {}, label = { Text("${studentProfile?.streakCount ?: 0} ${s.streakLabel}") })
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(if (isHindi) dailyQuiz.titleHi else dailyQuiz.titleEn, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.height(10.dp))
                                    Button(
                                        onClick = { onStartQuiz(dailyQuiz) },
                                        enabled = dailyAllowed,
                                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("start_daily_quiz_button")
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (dailyAllowed) s.startQuiz else (if (isHindi) "प्रयास समाप्त" else "Max Attempts Used"))
                                    }
                                }
                            }
                        }
                    }

                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(selected = selectedSubject == null, onClick = { selectedSubject = null }, label = { Text(s.allSubjects) })
                            }
                            items(subjects) { subj ->
                                FilterChip(
                                    selected = selectedSubject == subj,
                                    onClick = { selectedSubject = if (selectedSubject == subj) null else subj },
                                    label = { Text(subj) }
                                )
                            }
                        }
                    }

                    items(filteredQuizzes, key = { it.id }) { quiz ->
                        val used = attempts.count { it.quizId == quiz.id }
                        val canAttempt = quiz.maxAttempts <= 0L || used < quiz.maxAttempts
                        ElevatedCard(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth().testTag("quiz_card_${quiz.id}")) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (isHindi) quiz.titleHi else quiz.titleEn,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (quiz.liveTest) {
                                        Badge { Text("LIVE") }
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                val negNote = if (quiz.negativeMarks > 0.0) " • -${quiz.negativeMarks} Neg" else ""
                                val attNote = if (quiz.maxAttempts > 0L) " • $used/${quiz.maxAttempts} tries" else ""
                                Text(
                                    text = "${if (isHindi) "कक्षा" else "Class"} ${quiz.studentClass} • ${quiz.subject} • ${quiz.questions.size} Qs • ${quiz.durationMinutes} min • ${quiz.difficulty}$negNote$attNote",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = { onStartQuiz(quiz) },
                                    enabled = canAttempt,
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("start_quiz_${quiz.id}")
                                ) {
                                    Text(if (canAttempt) s.startQuiz else (if (isHindi) "प्रयास सीमा पूर्ण ($used/${quiz.maxAttempts})" else "Max Attempts Reached"))
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("$avgScore%", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                                    Text(s.avgScore, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                            Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${studentProfile?.streakCount ?: 0}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                                    Text(s.streakLabel, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                    if (!weakSubject.isNullOrBlank()) {
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer), shape = RoundedCornerShape(16.dp)) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.TipsAndUpdates, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                                    Spacer(Modifier.width(10.dp))
                                    Text("${s.weakSubjectTip}: $weakSubject", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                    if (attempts.isEmpty()) {
                        item { Text(s.noDataYet, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(12.dp)) }
                    } else {
                        items(attempts, key = { it.id }) { att ->
                            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(att.quizTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text("${att.subject} • ${att.correctCount}/${att.totalQuestions} • ${att.timeTakenSec}s", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(10.dp)) {
                                        Text("${att.score}%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(s.hideMyName, style = MaterialTheme.typography.bodyMedium)
                                Switch(checked = studentProfile?.hideFromLeaderboard ?: false, onCheckedChange = onToggleHideLeaderboard)
                            }
                        }
                    }
                    if (leaderboard.isEmpty()) {
                        item { Text(s.noDataYet, modifier = Modifier.padding(12.dp)) }
                    } else {
                        items(leaderboard.mapIndexed { index, entry -> index to entry }, key = { it.second.userId }) { (idx, entry) ->
                            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("#${idx + 1}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(36.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (entry.hidden) (if (isHindi) "गुप्त विद्यार्थी" else "Anonymous Student") else entry.displayName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text("${if (isHindi) "कक्षा" else "Class"} ${entry.studentClass} • ${entry.quizzesTaken} quizzes • ${entry.streakCount} streak", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text("${entry.totalScore} pts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
