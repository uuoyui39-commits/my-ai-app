package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.entity.*
import com.example.data.repository.AuthRepository
import com.example.data.repository.PlatformRepository
import com.example.data.repository.PlatformStats
import com.example.data.repository.TopStudentData
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

sealed class ScreenDestination {
    object Home : ScreenDestination()
    object Dashboard : ScreenDestination() // Admin Dashboard strictly at /dashboard
    object StudentProgress : ScreenDestination() // Student's personalized dashboard
    object Study : ScreenDestination()
    data class TopicDetail(val topic: TopicEntity) : ScreenDestination()
    object Library : ScreenDestination()
    data class FileViewer(val file: StudyFileEntity) : ScreenDestination()
    object Exams : ScreenDestination()
    object Assistant : ScreenDestination()
    object Profile : ScreenDestination()
    data class SupportChat(val thread: TeacherSupportThreadEntity) : ScreenDestination()
}

enum class BottomTab {
    HOME,
    STUDY,
    EXAMS,
    ASSISTANT,
    PROFILE
}

enum class AdminTab {
    OVERVIEW,
    STUDENTS,
    CURRICULUM,
    FILES,
    ANNOUNCEMENTS,
    SUPPORT,
    EXAMS,
    SETTINGS,
    AUDIT_LOGS
}

class PlatformViewModel(application: Application) : AndroidViewModel(application) {

    private val platformRepo = PlatformRepository.getInstance(application)
    private val authRepo = AuthRepository.getInstance(application)

    // Navigation state
    private val _currentScreen = MutableStateFlow<ScreenDestination>(ScreenDestination.Home)
    val currentScreen: StateFlow<ScreenDestination> = _currentScreen.asStateFlow()

    private val _currentTab = MutableStateFlow(BottomTab.HOME)
    val currentTab: StateFlow<BottomTab> = _currentTab.asStateFlow()

    private val backStack = mutableListOf<ScreenDestination>()

    // Selected tab inside Admin Dashboard
    val selectedAdminTab = MutableStateFlow(AdminTab.OVERVIEW)

    // Auth & User
    val currentUser: StateFlow<UserEntity?> = authRepo.currentUser

    // Curriculum & Content
    val chapters: StateFlow<List<ChapterEntity>> = platformRepo.publishedChapters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allChaptersAdmin: StateFlow<List<ChapterEntity>> = platformRepo.allChaptersAdmin
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTopics: StateFlow<List<TopicEntity>> = platformRepo.allTopics
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTopicsAdmin: StateFlow<List<TopicEntity>> = platformRepo.allTopicsAdmin
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allStudyFiles: StateFlow<List<StudyFileEntity>> = platformRepo.allStudyFiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allStudyFilesAdmin: StateFlow<List<StudyFileEntity>> = platformRepo.allStudyFilesAdmin
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val announcements: StateFlow<List<AnnouncementEntity>> = platformRepo.announcements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val exams: StateFlow<List<ExamEntity>> = platformRepo.exams
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stats: StateFlow<PlatformStats> = platformRepo.stats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlatformStats())

    // Admin Specific Collections
    val allUsers: StateFlow<List<UserEntity>> = platformRepo.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDailyExams: StateFlow<List<DailyExamEntity>> = platformRepo.allDailyExams
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeDailyExams: StateFlow<List<DailyExamEntity>> = platformRepo.activeDailyExams
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSubmissions: StateFlow<List<DailyExamSubmissionEntity>> = platformRepo.allSubmissions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingGradingCount: StateFlow<Int> = platformRepo.pendingGradingCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val allSupportThreads: StateFlow<List<TeacherSupportThreadEntity>> = platformRepo.allSupportThreads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAuditLogs: StateFlow<List<AuditLogEntity>> = platformRepo.allAuditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSettings: StateFlow<List<AppSettingEntity>> = platformRepo.allSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // User-specific states
    val userProgress: StateFlow<List<StudentProgressEntity>> = currentUser.flatMapLatest { user ->
        if (user != null) platformRepo.getProgressForUser(user.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userFavorites: StateFlow<List<FavoriteEntity>> = currentUser.flatMapLatest { user ->
        if (user != null) platformRepo.getFavoritesForUser(user.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userNotifications: StateFlow<List<NotificationEntity>> = currentUser.flatMapLatest { user ->
        if (user != null) platformRepo.getNotificationsForUser(user.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userSubmissions: StateFlow<List<DailyExamSubmissionEntity>> = currentUser.flatMapLatest { user ->
        if (user != null) platformRepo.getSubmissionsForStudent(user.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userSupportThreads: StateFlow<List<TeacherSupportThreadEntity>> = currentUser.flatMapLatest { user ->
        if (user != null) platformRepo.getSupportThreadsForStudent(user.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Part 3: Group Community, Private Messages, and Dynamic Leaderboard
    val groupMessages: StateFlow<List<GroupMessageEntity>> = platformRepo.groupMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val leaderboard: StateFlow<List<TopStudentData>> = platformRepo.leaderboard
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allStudents: StateFlow<List<UserEntity>> = platformRepo.allStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userConversations: StateFlow<List<PrivateConversationEntity>> = currentUser.flatMapLatest { user ->
        if (user != null) platformRepo.getPrivateConversations(user.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeConversationMessages = MutableStateFlow<List<PrivateMessageEntity>>(emptyList())

    // Dialog & UI transient states
    val showAuthDialog = MutableStateFlow(false)
    val authDialogMode = MutableStateFlow("LOGIN") // "LOGIN", "REGISTER", "FORGOT"
    val showNotificationsSheet = MutableStateFlow(false)
    val showAdminDialog = MutableStateFlow(false)
    val bannerMessage = MutableStateFlow<String?>(null)

    // Active thread for chat
    val activeThreadMessages = MutableStateFlow<List<TeacherSupportMessageEntity>>(emptyList())

    fun navigateTo(destination: ScreenDestination) {
        if (_currentScreen.value != destination) {
            backStack.add(_currentScreen.value)
            _currentScreen.value = destination
        }
    }

    fun navigateBack(): Boolean {
        if (backStack.isNotEmpty()) {
            _currentScreen.value = backStack.removeAt(backStack.size - 1)
            return true
        }
        return false
    }

    fun selectTab(tab: BottomTab) {
        _currentTab.value = tab
        when (tab) {
            BottomTab.HOME -> _currentScreen.value = ScreenDestination.Home
            BottomTab.STUDY -> _currentScreen.value = ScreenDestination.Study
            BottomTab.EXAMS -> _currentScreen.value = ScreenDestination.Exams
            BottomTab.ASSISTANT -> _currentScreen.value = ScreenDestination.Assistant
            BottomTab.PROFILE -> _currentScreen.value = ScreenDestination.Profile
        }
    }

    fun openTopic(topic: TopicEntity) {
        navigateTo(ScreenDestination.TopicDetail(topic))
    }

    fun openStudyFile(file: StudyFileEntity) {
        viewModelScope.launch {
            platformRepo.recordFileView(file.id)
        }
        navigateTo(ScreenDestination.FileViewer(file))
    }

    fun downloadStudyFile(file: StudyFileEntity) {
        viewModelScope.launch {
            platformRepo.recordFileDownload(file.id)
            bannerMessage.value = "جاري تنزيل: ${file.title} (تم الحفظ بنجاح)"
        }
    }

    fun toggleTopicProgress(topicId: String, completed: Boolean) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            platformRepo.toggleTopicCompletion(user.id, topicId, completed)
        }
    }

    fun toggleFavorite(itemType: String, itemId: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            platformRepo.toggleFavorite(user.id, itemType, itemId)
        }
    }

    fun markNotificationsRead() {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            platformRepo.markAllNotificationsRead(user.id)
        }
    }

    // Submit daily exam (Part 2 & 3)
    fun submitDailyExam(examId: String, images: List<String>, maxMarks: Int, onResult: (Boolean, String) -> Unit) {
        val user = currentUser.value
        if (user == null) {
            onResult(false, "يجب تسجيل الدخول لإرسال الإجابة")
            return
        }
        viewModelScope.launch {
            val res = platformRepo.submitDailyExam(examId, user, images, maxMarks)
            if (res.isSuccess) {
                bannerMessage.value = "تم إرسال إجابتك بنجاح للأستاذ أحمد الدهاجي للتصحيح"
                onResult(true, "تم تسليم الامتحان بنجاح!")
            } else {
                onResult(false, res.exceptionOrNull()?.message ?: "فشل تسليم الامتحان")
            }
        }
    }

    // Support thread messages
    fun loadThreadMessages(threadId: String) {
        viewModelScope.launch {
            platformRepo.getMessagesForThread(threadId).collect {
                activeThreadMessages.value = it
            }
        }
    }

    fun sendSupportMessage(threadId: String, content: String) {
        val user = currentUser.value ?: return
        if (content.isBlank()) return
        viewModelScope.launch {
            platformRepo.sendSupportMessage(user, threadId, content)
        }
    }

    // Auth actions
    fun login(email: String, password: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val res = authRepo.login(email, password)
            if (res.isSuccess) {
                showAuthDialog.value = false
                val user = res.getOrNull()
                onResult(true, "تم تسجيل الدخول بنجاح! أهلاً بك يا ${user?.fullName}")
            } else {
                onResult(false, res.exceptionOrNull()?.message ?: "فشل تسجيل الدخول")
            }
        }
    }

    fun register(
        fullName: String,
        email: String,
        password: String,
        governorate: String,
        grade: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val res = authRepo.register(fullName, email, password, governorate, grade)
            if (res.isSuccess) {
                showAuthDialog.value = false
                onResult(true, "تم إنشاء الحساب بنجاح! أهلاً بك في المنصة.")
            } else {
                onResult(false, res.exceptionOrNull()?.message ?: "فشل إنشاء الحساب")
            }
        }
    }

    fun resetPassword(email: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val res = authRepo.resetPassword(email)
            if (res.isSuccess) {
                onResult(true, res.getOrNull() ?: "تم إرسال التعليمات")
            } else {
                onResult(false, res.exceptionOrNull()?.message ?: "حدث خطأ")
            }
        }
    }

    fun updateProfile(fullName: String, phone: String, governorate: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val res = authRepo.updateProfile(fullName, phone, governorate)
            if (res.isSuccess) {
                onResult(true, "تم تحديث الملف الشخصي بنجاح")
            } else {
                onResult(false, res.exceptionOrNull()?.message ?: "فشل التحديث")
            }
        }
    }

    fun logout() {
        authRepo.logout()
        selectTab(BottomTab.HOME)
    }

    // Role switch for testing
    fun switchToAdmin() {
        viewModelScope.launch {
            val admin = AppDatabase.getInstance(getApplication<Application>()).appDao().getUserById("admin_dahaji")
            if (admin != null) {
                authRepo.switchAccountTo(admin)
                bannerMessage.value = "تم تسجيل الدخول كمسؤول: الأستاذ أحمد الدهاجي"
            }
        }
    }

    fun switchToStudent() {
        viewModelScope.launch {
            val student = AppDatabase.getInstance(getApplication<Application>()).appDao().getUserById("student_ali")
            if (student != null) {
                authRepo.switchAccountTo(student)
                bannerMessage.value = "تم تسجيل الدخول كطالب: علي حيدر"
            }
        }
    }

    // --- Admin Operations ---

    fun toggleUserStatus(targetUserId: String, currentActive: Boolean) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            platformRepo.setUserStatus(admin, targetUserId, !currentActive)
            bannerMessage.value = if (!currentActive) "تم تفعيل الحساب بنجاح" else "تم تعطيل الحساب"
        }
    }

    fun toggleUserRole(targetUserId: String, currentRole: String) {
        val admin = currentUser.value ?: return
        val newRole = if (currentRole == "admin") "student" else "admin"
        viewModelScope.launch {
            platformRepo.setUserRole(admin, targetUserId, newRole)
            bannerMessage.value = "تم تحديث رتبة المستخدم إلى: $newRole"
        }
    }

    fun deleteUser(targetUserId: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            platformRepo.deleteUser(admin, targetUserId)
            bannerMessage.value = "تم حذف الحساب نهائياً من المنصة"
        }
    }

    // Curriculum
    fun saveChapter(chapter: ChapterEntity, isNew: Boolean) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            if (isNew) {
                platformRepo.addChapter(admin, chapter)
            } else {
                platformRepo.updateChapter(admin, chapter)
            }
            bannerMessage.value = "تم حفظ بيانات الفصل بنجاح"
        }
    }

    fun deleteChapter(chapterId: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            platformRepo.deleteChapter(admin, chapterId)
            bannerMessage.value = "تم حذف الفصل الدراسي"
        }
    }

    fun saveTopic(topic: TopicEntity, isNew: Boolean) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            if (isNew) {
                platformRepo.addTopic(admin, topic)
            } else {
                platformRepo.updateTopic(admin, topic)
            }
            bannerMessage.value = "تم حفظ الموضوع بنجاح"
        }
    }

    fun deleteTopic(topicId: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            platformRepo.deleteTopic(admin, topicId)
            bannerMessage.value = "تم حذف الموضوع"
        }
    }

    // Files
    fun saveStudyFile(file: StudyFileEntity, isNew: Boolean) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            if (isNew) {
                platformRepo.addStudyFile(admin, file)
            } else {
                platformRepo.updateStudyFile(admin, file)
            }
            bannerMessage.value = "تم حفظ ونشر الملف في المكتبة بنجاح"
        }
    }

    fun addStudyFile(title: String, desc: String, chapterId: String, type: String, size: String, content: String) {
        val newFile = StudyFileEntity(
            id = "file_${UUID.randomUUID().toString().take(8)}",
            title = title,
            description = desc,
            chapterId = chapterId,
            fileType = type,
            fileSize = size,
            pdfPreviewContent = content,
            isPublished = true,
            downloadCount = 0
        )
        saveStudyFile(newFile, isNew = true)
    }

    fun deleteStudyFile(fileId: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            platformRepo.deleteStudyFile(admin, fileId)
            bannerMessage.value = "تم حذف الملف من المكتبة"
        }
    }

    // Announcements
    fun addAnnouncement(title: String, content: String, priority: String) {
        val dateFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val newAnn = AnnouncementEntity(
            id = "ann_${UUID.randomUUID().toString().take(8)}",
            title = title,
            content = content,
            priority = priority,
            date = dateFormat.format(java.util.Date())
        )
        saveAnnouncement(newAnn, isNew = true)
    }

    fun saveAnnouncement(ann: AnnouncementEntity, isNew: Boolean) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            if (isNew) {
                platformRepo.addAnnouncement(admin, ann)
            } else {
                platformRepo.updateAnnouncement(admin, ann)
            }
            bannerMessage.value = "تم نشر الإعلان للطلاب بنجاح"
        }
    }

    fun deleteAnnouncement(annId: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            platformRepo.deleteAnnouncement(admin, annId)
            bannerMessage.value = "تم حذف الإعلان"
        }
    }

    // Daily Exams
    fun saveDailyExam(exam: DailyExamEntity, isNew: Boolean) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            if (isNew) {
                platformRepo.createDailyExam(admin, exam)
            } else {
                platformRepo.updateDailyExam(admin, exam)
            }
            bannerMessage.value = "تم حفظ الامتحان اليومي بنجاح"
        }
    }

    fun deleteDailyExam(examId: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            platformRepo.deleteDailyExam(admin, examId)
            bannerMessage.value = "تم حذف الامتحان اليومي"
        }
    }

    // Grading
    fun gradeSubmission(submissionId: String, grade: Int, notes: String, onDone: (Boolean, String) -> Unit) {
        val admin = currentUser.value
        if (admin == null || admin.role != "admin") {
            onDone(false, "غير مصرح لك بتصحيح الامتحانات")
            return
        }
        viewModelScope.launch {
            val res = platformRepo.gradeSubmission(admin, submissionId, grade, notes)
            if (res.isSuccess) {
                bannerMessage.value = "تم اعتماد ونشر الدرجة للطالب بنجاح"
                onDone(true, "تم التصحيح بنجاح!")
            } else {
                onDone(false, res.exceptionOrNull()?.message ?: "فشل اعتماد الدرجة")
            }
        }
    }

    // Support thread status
    fun updateSupportStatus(threadId: String, status: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            platformRepo.updateSupportStatus(admin, threadId, status)
            bannerMessage.value = "تم تحديث حالة الاستفسار إلى: $status"
        }
    }

    // Settings
    fun saveSetting(key: String, value: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            platformRepo.saveSetting(admin, key, value)
            bannerMessage.value = "تم حفظ الإعدادات بنجاح"
        }
    }

    fun exportStudentsCsv(): String {
        val users = allUsers.value
        val sb = StringBuilder("معرّف الطالب,الاسم الكامل,البريد الإلكتروني,المحافظة,الصف,الرتبة,الحالة\n")
        users.forEach { u ->
            sb.append("${u.id},${u.fullName},${u.email},${u.governorate},${u.grade},${u.role},${if (u.isActive) "مفعّل" else "معطّل"}\n")
        }
        return sb.toString()
    }

    // --- Part 3 Group & Community Actions ---
    fun sendGroupMessage(content: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val res = platformRepo.sendGroupMessage(user, content)
            if (res.isFailure) {
                bannerMessage.value = res.exceptionOrNull()?.message
            }
        }
    }

    fun deleteGroupMessage(messageId: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val res = platformRepo.deleteGroupMessage(user, messageId)
            if (res.isSuccess) {
                bannerMessage.value = "تم حذف الرسالة بنجاح"
            }
        }
    }

    // --- Part 3 Private Student Conversations ---
    fun loadPrivateMessages(conversationId: String) {
        viewModelScope.launch {
            platformRepo.getPrivateMessages(conversationId).collect {
                activeConversationMessages.value = it
            }
        }
    }

    fun sendPrivateMessage(conversationId: String, content: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val res = platformRepo.sendPrivateMessage(user, conversationId, content)
            if (res.isFailure) {
                bannerMessage.value = res.exceptionOrNull()?.message
            }
        }
    }

    fun startPrivateConversation(targetUser: UserEntity, onReady: (String) -> Unit) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val res = platformRepo.startPrivateConversation(user, targetUser)
            if (res.isSuccess) {
                onReady(res.getOrNull()!!)
            }
        }
    }

    // --- Part 3 Privacy Settings ---
    fun updateLeaderboardPrivacy(displayName: String, showInLeaderboard: Boolean) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            platformRepo.updateLeaderboardPrivacy(user.id, displayName, showInLeaderboard)
            bannerMessage.value = "تم تحديث إعدادات الخصوصية والاسم بنجاح"
        }
    }

    // --- Part 3 Clone Daily Exam ---
    fun cloneDailyExam(originalExamId: String, newTitle: String, duration: Int) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = platformRepo.cloneDailyExam(admin, originalExamId, newTitle, duration)
            if (res.isSuccess) {
                bannerMessage.value = "تم استنساخ الامتحان وإنشاء اليومي الجديد بنجاح!"
            } else {
                bannerMessage.value = res.exceptionOrNull()?.message ?: "فشل استنساخ الامتحان"
            }
        }
    }

    // --- Part 3 Start Support Thread with Teacher ---
    fun startSupportThread(title: String, category: String, initialMessage: String, onDone: (Boolean) -> Unit) {
        val user = currentUser.value
        if (user == null) {
            onDone(false)
            return
        }
        viewModelScope.launch {
            val threadId = "thread_${UUID.randomUUID().toString().take(8)}"
            val thread = TeacherSupportThreadEntity(
                id = threadId,
                studentId = user.id,
                studentName = user.fullName,
                title = title,
                category = category,
                status = "NEW",
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            val db = AppDatabase.getInstance(getApplication())
            db.appDao().insertSupportThread(thread)
            platformRepo.sendSupportMessage(user, threadId, initialMessage)
            bannerMessage.value = "تم إرسال استفسارك بنجاح للأستاذ أحمد الدهاجي وسيصلك الرد قريباً."
            onDone(true)
        }
    }
}
