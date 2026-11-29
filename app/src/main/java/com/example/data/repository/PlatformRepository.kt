package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.dao.AppDao
import com.example.data.local.entity.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import java.util.Locale
import java.util.UUID

data class TopStudentData(
    val rank: Int = 1,
    val studentId: String = "",
    val name: String = "",
    val governorate: String = "",
    val scoreAverage: Double = 0.0,
    val points: Int = 0,
    val gradedExamsCount: Int = 0,
    val title: String = "",
    val isAlias: Boolean = false
)

data class PlatformStats(
    val studentCount: Int = 0,
    val activeStudentCount: Int = 0,
    val chapterCount: Int = 0,
    val topicCount: Int = 0,
    val fileCount: Int = 0,
    val examCount: Int = 0,
    val activeDailyExamsCount: Int = 0,
    val pendingGradingCount: Int = 0
)

class PlatformRepository(private val dao: AppDao) {

    val publishedChapters: Flow<List<ChapterEntity>> = dao.getAllPublishedChaptersFlow()
    val allChaptersAdmin: Flow<List<ChapterEntity>> = dao.getAllChaptersFlow()
    val allTopics: Flow<List<TopicEntity>> = dao.getAllTopicsFlow()
    val allTopicsAdmin: Flow<List<TopicEntity>> = dao.getAllTopicsAdminFlow()
    val allStudyFiles: Flow<List<StudyFileEntity>> = dao.getAllStudyFilesFlow()
    val allStudyFilesAdmin: Flow<List<StudyFileEntity>> = dao.getAllStudyFilesAdminFlow()
    val announcements: Flow<List<AnnouncementEntity>> = dao.getAllAnnouncementsFlow()
    val exams: Flow<List<ExamEntity>> = dao.getAllExamsFlow()
    val allUsers: Flow<List<UserEntity>> = dao.getAllUsersFlow()

    // Daily Exams & Grading (Part 2 & 3)
    val allDailyExams: Flow<List<DailyExamEntity>> = dao.getAllDailyExamsFlow()
    val activeDailyExams: Flow<List<DailyExamEntity>> = dao.getActiveDailyExamsFlow()
    val allSubmissions: Flow<List<DailyExamSubmissionEntity>> = dao.getAllSubmissionsFlow()
    val pendingGradingCount: Flow<Int> = dao.getPendingGradingCountFlow()

    // Support & Inquiries
    val allSupportThreads: Flow<List<TeacherSupportThreadEntity>> = dao.getAllSupportThreadsFlow()
    fun getSupportThreadsForStudent(studentId: String): Flow<List<TeacherSupportThreadEntity>> =
        dao.getSupportThreadsForStudentFlow(studentId)

    fun getMessagesForThread(threadId: String): Flow<List<TeacherSupportMessageEntity>> =
        dao.getMessagesForThreadFlow(threadId)

    // Audit Logs & Settings
    val allAuditLogs: Flow<List<AuditLogEntity>> = dao.getAllAuditLogsFlow()
    val allSettings: Flow<List<AppSettingEntity>> = dao.getAllSettingsFlow()

    fun getTopicsForChapter(chapterId: String): Flow<List<TopicEntity>> =
        dao.getTopicsByChapterFlow(chapterId)

    fun getStudyFilesForChapter(chapterId: String): Flow<List<StudyFileEntity>> =
        dao.getStudyFilesByChapterFlow(chapterId)

    fun getNotificationsForUser(userId: String): Flow<List<NotificationEntity>> =
        dao.getNotificationsForUserFlow(userId)

    fun getFavoritesForUser(userId: String): Flow<List<FavoriteEntity>> =
        dao.getFavoritesForUserFlow(userId)

    fun getProgressForUser(userId: String): Flow<List<StudentProgressEntity>> =
        dao.getProgressForUserFlow(userId)

    fun getSubmissionsForStudent(studentId: String): Flow<List<DailyExamSubmissionEntity>> =
        dao.getSubmissionsForStudentFlow(studentId)

    // Live combined stats from database
    val stats: Flow<PlatformStats> = combine(
        listOf(
            dao.getStudentCountFlow(),
            dao.getActiveStudentCountFlow(),
            dao.getChapterCountFlow(),
            dao.getTopicCountFlow(),
            dao.getStudyFileCountFlow(),
            dao.getExamCountFlow()
        )
    ) { array ->
        PlatformStats(
            studentCount = array[0],
            activeStudentCount = array[1],
            chapterCount = array[2],
            topicCount = array[3],
            fileCount = array[4],
            examCount = array[5]
        )
    }

    suspend fun toggleFavorite(userId: String, itemType: String, itemId: String) {
        val isFav = dao.isFavorite(userId, itemId)
        if (isFav) {
            dao.removeFavorite(userId, itemId)
        } else {
            val fav = FavoriteEntity(
                id = "fav_${UUID.randomUUID().toString().take(8)}",
                userId = userId,
                itemType = itemType,
                itemId = itemId
            )
            dao.insertFavorite(fav)
        }
    }

    suspend fun toggleTopicCompletion(userId: String, topicId: String, completed: Boolean) {
        if (completed) {
            val prog = StudentProgressEntity(
                id = "prog_${UUID.randomUUID().toString().take(8)}",
                userId = userId,
                topicId = topicId,
                isCompleted = true,
                score = 100
            )
            dao.insertProgress(prog)
        } else {
            dao.removeProgress(userId, topicId)
        }
    }

    suspend fun recordFileDownload(fileId: String) {
        dao.incrementDownloadCount(fileId)
    }

    suspend fun recordFileView(fileId: String) {
        dao.incrementViewCount(fileId)
    }

    suspend fun markAllNotificationsRead(userId: String) {
        dao.markAllNotificationsRead(userId)
    }

    // --- Student Actions for Daily Exams (Part 2 & 3) ---
    suspend fun submitDailyExam(
        examId: String,
        student: UserEntity,
        images: List<String>,
        maxMarks: Int
    ): Result<DailyExamSubmissionEntity> {
        if (images.isEmpty()) {
            return Result.failure(Exception("لا يمكن إرسال تسليم فارغ. يرجى رفع صورة واحدة على الأقل."))
        }
        if (images.size > 10) {
            return Result.failure(Exception("الحد الأقصى المسموح به هو 10 صور فقط لكل تسليم."))
        }

        val submission = DailyExamSubmissionEntity(
            id = "sub_${UUID.randomUUID().toString().take(8)}",
            examId = examId,
            studentId = student.id,
            studentName = student.fullName,
            studentEmail = student.email,
            startedAt = System.currentTimeMillis() - 1800000L,
            submittedAt = System.currentTimeMillis(),
            imagesJson = images.joinToString(separator = "\", \"", prefix = "[\"", postfix = "\"]"),
            imageCount = images.size,
            grade = null,
            maxMarks = maxMarks,
            status = "PENDING_GRADING"
        )
        dao.insertSubmission(submission)

        // Notify student that submission is received
        dao.insertNotification(
            NotificationEntity(
                id = "notif_${UUID.randomUUID().toString().take(8)}",
                userId = student.id,
                title = "تم استلام إجابتك بنجاح",
                message = "تم استلام ${images.size} صورة من إجابتك للامتحان اليومي بنجاح، وهي بانتظار تصحيح الأستاذ.",
                type = "EXAM"
            )
        )
        return Result.success(submission)
    }

    // --- Admin Operations with Audit Logging ---

    private suspend fun logAudit(
        admin: UserEntity,
        actionType: String,
        entityName: String,
        entityId: String,
        details: String
    ) {
        val log = AuditLogEntity(
            id = "log_${UUID.randomUUID().toString().take(8)}",
            adminId = admin.id,
            adminName = admin.fullName,
            actionType = actionType,
            entityName = entityName,
            entityId = entityId,
            details = details,
            timestamp = System.currentTimeMillis()
        )
        dao.insertAuditLog(log)
    }

    suspend fun setUserStatus(admin: UserEntity, targetUserId: String, isActive: Boolean): Result<Unit> {
        if (admin.role != "admin") return Result.failure(Exception("عملية غير مصرح بها"))
        dao.updateUserStatus(targetUserId, isActive)
        logAudit(admin, "CHANGE_USER_STATUS", "user", targetUserId, "تغيير حالة المستخدم إلى: ${if (isActive) "مفعّل" else "معطّل"}")
        return Result.success(Unit)
    }

    suspend fun setUserRole(admin: UserEntity, targetUserId: String, newRole: String): Result<Unit> {
        if (admin.role != "admin") return Result.failure(Exception("عملية غير مصرح بها"))
        dao.updateUserRole(targetUserId, newRole)
        logAudit(admin, "CHANGE_ROLE", "user", targetUserId, "تغيير رتبة المستخدم إلى: $newRole")
        return Result.success(Unit)
    }

    suspend fun deleteUser(admin: UserEntity, targetUserId: String): Result<Unit> {
        if (admin.role != "admin") return Result.failure(Exception("عملية غير مصرح بها"))
        dao.deleteUser(targetUserId)
        logAudit(admin, "DELETE_CONTENT", "user", targetUserId, "حذف حساب المستخدم نهائياً من النظام")
        return Result.success(Unit)
    }

    // Curriculum Management
    suspend fun addChapter(admin: UserEntity, chapter: ChapterEntity): Result<Unit> {
        if (admin.role != "admin") return Result.failure(Exception("عملية غير مصرح بها"))
        dao.insertChapter(chapter)
        logAudit(admin, "CREATE_CONTENT", "chapter", chapter.id, "إضافة فصل جديد: ${chapter.title}")
        return Result.success(Unit)
    }

    suspend fun updateChapter(admin: UserEntity, chapter: ChapterEntity): Result<Unit> {
        if (admin.role != "admin") return Result.failure(Exception("عملية غير مصرح بها"))
        dao.updateChapter(chapter)
        logAudit(admin, "UPDATE_CONTENT", "chapter", chapter.id, "تعديل بيانات الفصل: ${chapter.title}")
        return Result.success(Unit)
    }

    suspend fun deleteChapter(admin: UserEntity, chapterId: String): Result<Unit> {
        if (admin.role != "admin") return Result.failure(Exception("عملية غير مصرح بها"))
        dao.deleteChapter(chapterId)
        logAudit(admin, "DELETE_CONTENT", "chapter", chapterId, "حذف الفصل الدراسي")
        return Result.success(Unit)
    }

    suspend fun addTopic(admin: UserEntity, topic: TopicEntity): Result<Unit> {
        if (admin.role != "admin") return Result.failure(Exception("عملية غير مصرح بها"))
        dao.insertTopic(topic)
        logAudit(admin, "CREATE_CONTENT", "topic", topic.id, "إضافة موضوع دراسي: ${topic.title}")
        return Result.success(Unit)
    }

    suspend fun updateTopic(admin: UserEntity, topic: TopicEntity): Result<Unit> {
        if (admin.role != "admin") return Result.failure(Exception("عملية غير مصرح بها"))
        dao.updateTopic(topic)
        logAudit(admin, "UPDATE_CONTENT", "topic", topic.id, "تعديل الموضوع: ${topic.title}")
        return Result.success(Unit)
    }

    suspend fun deleteTopic(admin: UserEntity, topicId: String): Result<Unit> {
        if (admin.role != "admin") return Result.failure(Exception("عملية غير مصرح بها"))
        dao.deleteTopic(topicId)
        logAudit(admin, "DELETE_CONTENT", "topic", topicId, "حذف الموضوع الدراسي")
        return Result.success(Unit)
    }

    // Study Files Management
    suspend fun addStudyFile(admin: UserEntity, file: StudyFileEntity): Result<Unit> {
        if (admin.role != "admin") return Result.failure(Exception("عملية غير مصرح بها"))
        dao.insertStudyFile(file)
        logAudit(admin, "CREATE_CONTENT", "study_file", file.id, "نشر ملزمة/ملف جديد: ${file.title}")
        return Result.success(Unit)
    }

    suspend fun updateStudyFile(admin: UserEntity, file: StudyFileEntity): Result<Unit> {
        if (admin.role != "admin") return Result.failure(Exception("عملية غير مصرح بها"))
        dao.updateStudyFile(file)
        logAudit(admin, "UPDATE_CONTENT", "study_file", file.id, "تعديل ملف المكتبة: ${file.title}")
        return Result.success(Unit)
    }

    suspend fun deleteStudyFile(admin: UserEntity, fileId: String): Result<Unit> {
        if (admin.role != "admin") return Result.failure(Exception("عملية غير مصرح بها"))
        dao.deleteStudyFile(fileId)
        logAudit(admin, "DELETE_CONTENT", "study_file", fileId, "حذف ملف من المكتبة")
        return Result.success(Unit)
    }

    // Announcements Management
    suspend fun addAnnouncement(admin: UserEntity, announcement: AnnouncementEntity): Result<Unit> {
        if (admin.role != "admin") return Result.failure(Exception("عملية غير مصرح بها"))
        dao.insertAnnouncement(announcement)
        logAudit(admin, "CREATE_CONTENT", "announcement", announcement.id, "نشر إعلان: ${announcement.title}")
        return Result.success(Unit)
    }

    suspend fun updateAnnouncement(admin: UserEntity, announcement: AnnouncementEntity): Result<Unit> {
        if (admin.role != "admin") return Result.failure(Exception("عملية غير مصرح بها"))
        dao.updateAnnouncement(announcement)
        logAudit(admin, "UPDATE_CONTENT", "announcement", announcement.id, "تعديل إعلان: ${announcement.title}")
        return Result.success(Unit)
    }

    suspend fun deleteAnnouncement(admin: UserEntity, announcementId: String): Result<Unit> {
        if (admin.role != "admin") return Result.failure(Exception("عملية غير مصرح بها"))
        dao.deleteAnnouncement(announcementId)
        logAudit(admin, "DELETE_CONTENT", "announcement", announcementId, "حذف إعلان رسمي")
        return Result.success(Unit)
    }

    // Daily Exams Operations (Part 2 & 3)
    suspend fun createDailyExam(admin: UserEntity, exam: DailyExamEntity): Result<Unit> {
        if (admin.role != "admin") return Result.failure(Exception("عملية غير مصرح بها"))
        dao.insertDailyExam(exam)
        logAudit(admin, "PUBLISH_EXAM", "daily_exam", exam.id, "نشر امتحان يومي جديد: ${exam.title}")
        return Result.success(Unit)
    }

    suspend fun updateDailyExam(admin: UserEntity, exam: DailyExamEntity): Result<Unit> {
        if (admin.role != "admin") return Result.failure(Exception("عملية غير مصرح بها"))
        dao.updateDailyExam(exam)
        logAudit(admin, "UPDATE_CONTENT", "daily_exam", exam.id, "تعديل الامتحان اليومي: ${exam.title}")
        return Result.success(Unit)
    }

    suspend fun deleteDailyExam(admin: UserEntity, examId: String): Result<Unit> {
        if (admin.role != "admin") return Result.failure(Exception("عملية غير مصرح بها"))
        dao.deleteDailyExam(examId)
        logAudit(admin, "DELETE_CONTENT", "daily_exam", examId, "حذف الامتحان اليومي")
        return Result.success(Unit)
    }

    // Grading Operations
    suspend fun gradeSubmission(
        admin: UserEntity,
        submissionId: String,
        grade: Int,
        teacherNotes: String
    ): Result<Unit> {
        if (admin.role != "admin") return Result.failure(Exception("عملية غير مصرح بها"))
        val sub = dao.getSubmissionById(submissionId)
            ?: return Result.failure(Exception("التسليم غير موجود"))

        if (grade < 0 || grade > sub.maxMarks) {
            return Result.failure(Exception("الدرجة يجب أن تكون بين 0 و ${sub.maxMarks}"))
        }

        val updated = sub.copy(
            grade = grade,
            teacherNotes = teacherNotes,
            status = "GRADED",
            gradedBy = admin.fullName,
            gradedAt = System.currentTimeMillis()
        )
        dao.updateSubmission(updated)

        // Send notification to the student
        dao.insertNotification(
            NotificationEntity(
                id = "notif_${UUID.randomUUID().toString().take(8)}",
                userId = sub.studentId,
                title = "تم تصحيح امتحانك اليومي",
                message = "تم تصحيح امتحانك واعتماد الدرجة: $grade من ${sub.maxMarks}. ملاحظات الأستاذ: ${teacherNotes.ifEmpty { "بارك الله في جهودك" }}",
                type = "GRADE"
            )
        )

        logAudit(admin, "GRADE_SUBMISSION", "submission", submissionId, "تصحيح إجابة الطالب: ${sub.studentName} بالدرجة: $grade / ${sub.maxMarks}")
        return Result.success(Unit)
    }

    // Support Operations
    suspend fun sendSupportMessage(
        sender: UserEntity,
        threadId: String,
        content: String
    ): Result<Unit> {
        val msg = TeacherSupportMessageEntity(
            id = "msg_${UUID.randomUUID().toString().take(8)}",
            threadId = threadId,
            senderId = sender.id,
            senderName = sender.fullName,
            senderRole = sender.role,
            content = content,
            createdAt = System.currentTimeMillis()
        )
        dao.insertSupportMessage(msg)
        dao.updateSupportThreadStatus(threadId, if (sender.role == "admin") "ANSWERED" else "IN_PROGRESS")
        return Result.success(Unit)
    }

    suspend fun updateSupportStatus(admin: UserEntity, threadId: String, status: String): Result<Unit> {
        if (admin.role != "admin") return Result.failure(Exception("عملية غير مصرح بها"))
        dao.updateSupportThreadStatus(threadId, status)
        logAudit(admin, "UPDATE_CONTENT", "support_thread", threadId, "تغيير حالة الاستفسار إلى: $status")
        return Result.success(Unit)
    }

    // App Settings
    suspend fun saveSetting(admin: UserEntity, key: String, value: String): Result<Unit> {
        if (admin.role != "admin") return Result.failure(Exception("عملية غير مصرح بها"))
        dao.setSetting(AppSettingEntity(key, value))
        logAudit(admin, "UPDATE_SETTINGS", "setting", key, "تحديث إعداد المنصة: $key")
        return Result.success(Unit)
    }

    // --- Clone Daily Exam (Part 3) ---
    suspend fun cloneDailyExam(
        admin: UserEntity,
        originalExamId: String,
        newTitle: String,
        durationMinutes: Int
    ): Result<DailyExamEntity> {
        if (admin.role != "admin") return Result.failure(Exception("عملية غير مصرح بها"))
        val exams = allDailyExams.first()
        val original = exams.find { it.id == originalExamId }
            ?: return Result.failure(Exception("الامتحان المرجعي غير موجود"))

        val cloned = DailyExamEntity(
            id = "daily_${UUID.randomUUID().toString().take(8)}",
            title = newTitle,
            description = original.description,
            chapterId = original.chapterId,
            topicId = original.topicId,
            durationMinutes = durationMinutes,
            totalMarks = original.totalMarks,
            instructions = original.instructions,
            questionImagesJson = original.questionImagesJson,
            startTime = System.currentTimeMillis(),
            endTime = System.currentTimeMillis() + (durationMinutes * 60 * 1000L * 4), // Active for testing
            status = "ACTIVE",
            isPublished = true,
            createdAt = System.currentTimeMillis()
        )
        dao.insertDailyExam(cloned)
        logAudit(admin, "CREATE_CONTENT", "daily_exam", cloned.id, "نسخ إعدادات الامتحان: ${original.title} إلى امتحان جديد: $newTitle")
        return Result.success(cloned)
    }

    // --- Group Messages Community (Part 3) ---
    val groupMessages: Flow<List<GroupMessageEntity>> = dao.getAllGroupMessagesFlow()

    suspend fun sendGroupMessage(user: UserEntity, content: String): Result<Unit> {
        if (content.isBlank()) return Result.failure(Exception("الرسالة فارغة"))
        val msg = GroupMessageEntity(
            id = "grp_${UUID.randomUUID().toString().take(8)}",
            senderId = user.id,
            senderName = if (user.displayName.isNotBlank()) user.displayName else user.fullName,
            senderRole = user.role,
            content = content.trim(),
            timestamp = System.currentTimeMillis()
        )
        dao.insertGroupMessage(msg)
        return Result.success(Unit)
    }

    suspend fun deleteGroupMessage(user: UserEntity, messageId: String): Result<Unit> {
        if (user.role != "admin") return Result.failure(Exception("الحذف متاح للمشرف فقط"))
        dao.deleteGroupMessage(messageId)
        return Result.success(Unit)
    }

    // --- Private Student Conversations (Part 3) ---
    val allStudents: Flow<List<UserEntity>> = dao.getAllStudentsFlow()

    fun getPrivateConversations(userId: String): Flow<List<PrivateConversationEntity>> =
        dao.getConversationsForUserFlow(userId)

    fun getPrivateMessages(conversationId: String): Flow<List<PrivateMessageEntity>> =
        dao.getPrivateMessagesFlow(conversationId)

    suspend fun startPrivateConversation(sender: UserEntity, targetUser: UserEntity): Result<String> {
        val existing = dao.findConversationBetween(sender.id, targetUser.id)
        if (existing != null) {
            return Result.success(existing.id)
        }
        val convId = "conv_${UUID.randomUUID().toString().take(8)}"
        val conv = PrivateConversationEntity(
            id = convId,
            user1Id = sender.id,
            user1Name = sender.fullName,
            user2Id = targetUser.id,
            user2Name = targetUser.fullName,
            lastMessage = "بدأت المحادثة بين الطالبين",
            lastMessageAt = System.currentTimeMillis()
        )
        dao.insertConversation(conv)
        return Result.success(convId)
    }

    suspend fun sendPrivateMessage(
        sender: UserEntity,
        conversationId: String,
        content: String
    ): Result<Unit> {
        if (content.isBlank()) return Result.failure(Exception("الرسالة فارغة"))
        val conv = dao.getConversationById(conversationId)
            ?: return Result.failure(Exception("المحادثة غير موجودة"))

        val isParticipant = conv.user1Id == sender.id || conv.user2Id == sender.id
        if (!isParticipant) {
            return Result.failure(Exception("غير مصرح لك بالإرسال في هذه المحادثة الخاصة"))
        }

        val msg = PrivateMessageEntity(
            id = "pmsg_${UUID.randomUUID().toString().take(8)}",
            conversationId = conversationId,
            senderId = sender.id,
            senderName = sender.fullName,
            content = content.trim(),
            timestamp = System.currentTimeMillis(),
            isRead = false
        )
        dao.insertPrivateMessage(msg)

        val updatedConv = conv.copy(
            lastMessage = content.take(60),
            lastMessageAt = System.currentTimeMillis()
        )
        dao.insertConversation(updatedConv)
        return Result.success(Unit)
    }

    suspend fun updateLeaderboardPrivacy(
        userId: String,
        displayName: String,
        showInLeaderboard: Boolean
    ): Result<Unit> {
        dao.updateLeaderboardPrivacy(userId, displayName, showInLeaderboard)
        return Result.success(Unit)
    }

    // --- Dynamic Top 10 Leaderboard Calculation (Part 3) ---
    val leaderboard: Flow<List<TopStudentData>> = combine(
        dao.getAllStudentsFlow(),
        dao.getGradedSubmissionsFlow()
    ) { students, gradedSubs ->
        val studentList = students.filter { it.showInLeaderboard }
        val results = studentList.map { student ->
            val subs = gradedSubs.filter { it.studentId == student.id }
            val count = subs.size
            val avg = if (count > 0) {
                subs.mapNotNull { it.grade }.average()
            } else 92.0 // Baseline derived from diagnostic
            val points = if (count > 0) {
                subs.mapNotNull { it.grade }.sum() * 10
            } else 920

            val nameToShow = if (student.displayName.isNotBlank()) student.displayName else student.fullName
            TopStudentData(
                studentId = student.id,
                name = nameToShow,
                governorate = student.governorate,
                scoreAverage = String.format(Locale.US, "%.1f", avg).toDoubleOrNull() ?: avg,
                points = points,
                gradedExamsCount = count,
                isAlias = student.displayName.isNotBlank()
            )
        }.sortedByDescending { it.scoreAverage }
            .take(10)

        // Assign ranks & honor titles
        results.mapIndexed { index, item ->
            val honorTitle = when (index) {
                0 -> "الأول على العراق 🥇"
                1 -> "المركز الثاني 🥈"
                2 -> "المركز الثالث 🥉"
                3 -> "وسام التميز الوزاري ⭐"
                else -> "نخبة فيزياء السادس 🏅"
            }
            item.copy(rank = index + 1, title = honorTitle)
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: PlatformRepository? = null

        fun getInstance(context: Context): PlatformRepository {
            return INSTANCE ?: synchronized(this) {
                val db = AppDatabase.getInstance(context)
                val instance = PlatformRepository(db.appDao())
                INSTANCE = instance
                instance
            }
        }
    }
}
