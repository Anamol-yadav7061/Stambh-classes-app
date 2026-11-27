package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.model.*
import com.example.ui.components.StambhTopBar
import com.example.ui.screens.admin.AdminPanelHub
import com.example.ui.viewmodel.MainViewModel

@Composable
fun AdminScreen(
    vm: MainViewModel,
    config: InstituteConfig,
    books: List<BookItem>,
    quizzes: List<QuizItem>,
    notices: List<Notice>,
    teachers: List<Teacher>,
    toppers: List<Topper>,
    gallery: List<GalleryItem>,
    quotes: List<QuoteItem>,
    language: AppLanguage,
    themeMode: ThemeMode,
    onToggleLanguage: () -> Unit,
    onCycleTheme: () -> Unit,
    onPreviewInStudentShell: () -> Unit = {},
    onOpenReportCardPdf: (BookItem) -> Unit = {},
    onExit: () -> Unit
) {
    BackHandler {
        vm.lockAdminPanel()
        onExit()
    }

    val adminUnlocked by vm.adminUnlocked.collectAsState()

    Scaffold(
        topBar = {
            StambhTopBar(
                config = config,
                language = language,
                themeMode = themeMode,
                onToggleLanguage = onToggleLanguage,
                onCycleTheme = onCycleTheme,
                showBack = true,
                titleOverride = if (adminUnlocked) "STAMBH Master Control Panel" else "Developer Options Login",
                onBack = {
                    vm.lockAdminPanel()
                    onExit()
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            AdminPanelHub(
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
}
