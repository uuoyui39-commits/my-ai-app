package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.admin.AdminDashboardScreen
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.MidnightDark
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.BottomTab
import com.example.ui.viewmodel.PlatformViewModel
import com.example.ui.viewmodel.ScreenDestination

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // Enforce RTL Layout Direction across the entire application for Arabic
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    MainAppContent()
                }
            }
        }
    }
}

@Composable
fun MainAppContent(
    viewModel: PlatformViewModel = viewModel()
) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val chapters by viewModel.chapters.collectAsStateWithLifecycle()
    val allTopics by viewModel.allTopics.collectAsStateWithLifecycle()
    val allStudyFiles by viewModel.allStudyFiles.collectAsStateWithLifecycle()
    val announcements by viewModel.announcements.collectAsStateWithLifecycle()
    val exams by viewModel.exams.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val userProgress by viewModel.userProgress.collectAsStateWithLifecycle()
    val userFavorites by viewModel.userFavorites.collectAsStateWithLifecycle()
    val userNotifications by viewModel.userNotifications.collectAsStateWithLifecycle()

    val showAuthDialog by viewModel.showAuthDialog.collectAsStateWithLifecycle()
    val authDialogMode by viewModel.authDialogMode.collectAsStateWithLifecycle()
    val showAdminDialog by viewModel.showAdminDialog.collectAsStateWithLifecycle()
    val showNotificationsSheet by viewModel.showNotificationsSheet.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()

    val unreadNotificationsCount = userNotifications.count { !it.isRead }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(bannerMessage) {
        bannerMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.bannerMessage.value = null
        }
    }

    // Predictive back / Back navigation handler
    BackHandler(enabled = currentScreen !is ScreenDestination.Home) {
        if (!viewModel.navigateBack()) {
            viewModel.selectTab(BottomTab.HOME)
        }
    }

    val isSubScreen = currentScreen is ScreenDestination.TopicDetail ||
            currentScreen is ScreenDestination.FileViewer ||
            currentScreen is ScreenDestination.Dashboard ||
            currentScreen is ScreenDestination.SupportChat

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightDark),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (!isSubScreen) {
                AppTopBar(
                    viewModel = viewModel,
                    currentUser = currentUser,
                    unreadNotificationsCount = unreadNotificationsCount,
                    onOpenLibrary = { viewModel.navigateTo(ScreenDestination.Library) },
                    onOpenNotifications = { viewModel.showNotificationsSheet.value = true },
                    onOpenAuth = {
                        viewModel.authDialogMode.value = "LOGIN"
                        viewModel.showAuthDialog.value = true
                    }
                )
            }
        },
        bottomBar = {
            if (!isSubScreen) {
                AppBottomBar(
                    currentTab = currentTab,
                    onTabSelected = { tab -> viewModel.selectTab(tab) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val screen = currentScreen) {
                is ScreenDestination.Home -> {
                    HomeScreen(
                        viewModel = viewModel,
                        stats = stats,
                        chapters = chapters,
                        announcements = announcements,
                        onStartJourney = {
                            if (currentUser?.role == "admin") {
                                viewModel.navigateTo(ScreenDestination.Dashboard)
                            } else if (currentUser != null) {
                                viewModel.navigateTo(ScreenDestination.StudentProgress)
                            } else {
                                viewModel.selectTab(BottomTab.STUDY)
                            }
                        },
                        onOpenLibrary = { viewModel.navigateTo(ScreenDestination.Library) }
                    )
                }

                is ScreenDestination.Dashboard -> {
                    AdminDashboardScreen(
                        viewModel = viewModel,
                        currentUser = currentUser,
                        onExitAdmin = { viewModel.selectTab(BottomTab.HOME) }
                    )
                }

                is ScreenDestination.StudentProgress -> {
                    if (currentUser != null) {
                        DashboardScreen(
                            viewModel = viewModel,
                            currentUser = currentUser!!,
                            progressList = userProgress,
                            totalTopicsCount = allTopics.size,
                            allFiles = allStudyFiles,
                            exams = exams,
                            announcements = announcements
                        )
                    } else {
                        ProfileScreen(
                            viewModel = viewModel,
                            currentUser = null,
                            favorites = userFavorites,
                            onOpenAuth = {
                                viewModel.authDialogMode.value = "LOGIN"
                                viewModel.showAuthDialog.value = true
                            }
                        )
                    }
                }

                is ScreenDestination.Study -> {
                    StudyScreen(
                        viewModel = viewModel,
                        chapters = chapters,
                        topics = allTopics,
                        userProgress = userProgress,
                        userFavorites = userFavorites
                    )
                }

                is ScreenDestination.TopicDetail -> {
                    val isCompleted = userProgress.any { it.topicId == screen.topic.id && it.isCompleted }
                    val isFav = userFavorites.any { it.itemId == screen.topic.id }

                    TopicDetailScreen(
                        viewModel = viewModel,
                        topic = screen.topic,
                        isCompleted = isCompleted,
                        isFavorite = isFav,
                        onBack = { viewModel.navigateBack() }
                    )
                }

                is ScreenDestination.Library -> {
                    LibraryScreen(
                        viewModel = viewModel,
                        currentUser = currentUser,
                        chapters = chapters,
                        files = allStudyFiles,
                        userFavorites = userFavorites,
                        onOpenFile = { file -> viewModel.openStudyFile(file) }
                    )
                }

                is ScreenDestination.FileViewer -> {
                    FileViewerScreen(
                        viewModel = viewModel,
                        file = screen.file,
                        onBack = { viewModel.navigateBack() }
                    )
                }

                is ScreenDestination.Exams -> {
                    ExamsScreen(
                        viewModel = viewModel,
                        exams = exams
                    )
                }

                is ScreenDestination.Assistant -> {
                    AssistantScreen(viewModel = viewModel)
                }

                is ScreenDestination.Profile -> {
                    ProfileScreen(
                        viewModel = viewModel,
                        currentUser = currentUser,
                        favorites = userFavorites,
                        onOpenAuth = {
                            viewModel.authDialogMode.value = "LOGIN"
                            viewModel.showAuthDialog.value = true
                        }
                    )
                }

                is ScreenDestination.SupportChat -> {
                    SupportChatScreen(
                        viewModel = viewModel,
                        thread = screen.thread,
                        currentUser = currentUser,
                        onBack = { viewModel.navigateBack() }
                    )
                }
            }
        }
    }

    // Auth Dialog Modal
    if (showAuthDialog) {
        AuthDialog(
            viewModel = viewModel,
            initialMode = authDialogMode,
            onDismiss = { viewModel.showAuthDialog.value = false }
        )
    }

    // Admin Content Management Modal
    if (showAdminDialog) {
        AdminManagementDialog(
            viewModel = viewModel,
            onDismiss = { viewModel.showAdminDialog.value = false }
        )
    }

    // Notifications Modal
    if (showNotificationsSheet) {
        NotificationsDialog(
            notifications = userNotifications,
            onDismiss = { viewModel.showNotificationsSheet.value = false },
            onMarkAllRead = { viewModel.markNotificationsRead() }
        )
    }
}
