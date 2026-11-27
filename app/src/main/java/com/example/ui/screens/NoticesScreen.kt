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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.stringsFor
import com.example.model.*
import com.example.ui.components.IntentActions
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun NoticesScreen(
    notices: List<Notice>,
    studyMaterials: List<StudyMaterial>,
    config: InstituteConfig = InstituteConfig(),
    language: AppLanguage
) {
    val context = LocalContext.current
    val s = stringsFor(language, config.customLabels)
    val isHindi = language == AppLanguage.HINDI
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedMaterialType by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(config.homeworkEnabled) {
        if (!config.homeworkEnabled) selectedTab = 0
    }
    val tabCount = if (config.homeworkEnabled) 2 else 1
    val safeTab = selectedTab.coerceIn(0, tabCount - 1)

    Column(modifier = Modifier.fillMaxSize().widthIn(max = 720.dp)) {
        TabRow(selectedTabIndex = safeTab) {
            Tab(selected = safeTab == 0, onClick = { selectedTab = 0 }, text = { Text(s.navNotices) })
            if (config.homeworkEnabled) {
                Tab(selected = safeTab == 1, onClick = { selectedTab = 1 }, text = { Text(s.studyMaterials) })
            }
        }

        if (safeTab == 0 || !config.homeworkEnabled) {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Text(s.expiredHiddenInfo, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (notices.isEmpty()) {
                    item { Text(s.noDataYet) }
                } else {
                    items(notices, key = { it.id }) { notice ->
                        ElevatedCard(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    AssistChip(onClick = {}, label = { Text(notice.category) })
                                    if (notice.pinned) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.PushPin, contentDescription = s.pinned, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(s.pinned, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(if (isHindi) notice.titleHi else notice.titleEn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(6.dp))
                                Text(if (isHindi) notice.bodyHi else notice.bodyEn, style = MaterialTheme.typography.bodyMedium)
                                val dateStr = remember(notice.createdAt, isHindi) {
                                    val d = notice.createdAt?.toDate()
                                    if (d != null) SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(d)
                                    else if (isHindi) "नवीनतम सूचना" else "Recent"
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(dateStr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        } else {
            val filteredMaterials = remember(studyMaterials, selectedMaterialType) {
                if (selectedMaterialType == null) studyMaterials else studyMaterials.filter { it.materialType == selectedMaterialType }
            }
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item { FilterChip(selected = selectedMaterialType == null, onClick = { selectedMaterialType = null }, label = { Text(s.allTypes) }) }
                        items(StudyMaterialType.entries) { mt ->
                            FilterChip(
                                selected = selectedMaterialType == mt.name,
                                onClick = { selectedMaterialType = if (selectedMaterialType == mt.name) null else mt.name },
                                label = { Text(if (isHindi) mt.labelHi else mt.labelEn) }
                            )
                        }
                    }
                }
                if (filteredMaterials.isEmpty()) {
                    item { Text(s.noDataYet) }
                } else {
                    items(filteredMaterials, key = { it.id }) { mat ->
                        ElevatedCard(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(if (isHindi) mat.titleHi else mat.titleEn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "${if (isHindi) "कक्षा" else "Class"} ${mat.studentClass} • ${mat.subject} • ${mat.materialType}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(if (isHindi) mat.contentHi else mat.contentEn, style = MaterialTheme.typography.bodyMedium)
                                if (mat.dueDateLabel.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        "${if (isHindi) "अंतिम तिथि" else "Due"}: ${mat.dueDateLabel}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                                if (mat.pdfUrl.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    OutlinedButton(onClick = { IntentActions.openUrl(context, mat.pdfUrl) }) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("PDF")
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
