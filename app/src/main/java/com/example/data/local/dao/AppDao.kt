package com.example.data.local.dao

import androidx.room.*
import com.example.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    // --- Users ---
    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: String): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun getAllUsersFlow(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET isActive = :isActive, updatedAt = :timestamp WHERE id = :userId")
    suspend fun updateUserStatus(userId: String, isActive: Boolean, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE users SET role = :role, updatedAt = :timestamp WHERE id = :userId")
    suspend fun updateUserRole(userId: String, role: String, timestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteUser(userId: String)

    @Query("SELECT COUNT(*) FROM users")
    fun getStudentCountFlow(): Flow<Int>

    @Query("SELECT COUNT(*) FROM users WHERE isActive = 1")
    fun getActiveStudentCountFlow(): Flow<Int>

    // --- Chapters ---
    @Query("SELECT * FROM chapters WHERE isPublished = 1 ORDER BY orderIndex ASC")
    fun getAllPublishedChaptersFlow(): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters ORDER BY orderIndex ASC")
    fun getAllChaptersFlow(): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters ORDER BY orderIndex ASC")
    suspend fun getAllChapters(): List<ChapterEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapters(chapters: List<ChapterEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapter(chapter: ChapterEntity)

    @Update
    suspend fun updateChapter(chapter: ChapterEntity)

    @Query("DELETE FROM chapters WHERE id = :chapterId")
    suspend fun deleteChapter(chapterId: String)

    @Query("SELECT COUNT(*) FROM chapters WHERE isPublished = 1")
    fun getChapterCountFlow(): Flow<Int>

    // --- Topics ---
    @Query("SELECT * FROM topics WHERE chapterId = :chapterId AND isPublished = 1 ORDER BY orderIndex ASC")
    fun getTopicsByChapterFlow(chapterId: String): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics WHERE isPublished = 1 ORDER BY orderIndex ASC")
    fun getAllTopicsFlow(): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics ORDER BY orderIndex ASC")
    fun getAllTopicsAdminFlow(): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics WHERE id = :topicId LIMIT 1")
    suspend fun getTopicById(topicId: String): TopicEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopics(topics: List<TopicEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopic(topic: TopicEntity)

    @Update
    suspend fun updateTopic(topic: TopicEntity)

    @Query("DELETE FROM topics WHERE id = :topicId")
    suspend fun deleteTopic(topicId: String)

    @Query("SELECT COUNT(*) FROM topics WHERE isPublished = 1")
    fun getTopicCountFlow(): Flow<Int>

    // --- Study Files ---
    @Query("SELECT * FROM study_files WHERE isPublished = 1 ORDER BY createdAt DESC")
    fun getAllStudyFilesFlow(): Flow<List<StudyFileEntity>>

    @Query("SELECT * FROM study_files ORDER BY createdAt DESC")
    fun getAllStudyFilesAdminFlow(): Flow<List<StudyFileEntity>>

    @Query("SELECT * FROM study_files WHERE chapterId = :chapterId AND isPublished = 1 ORDER BY createdAt DESC")
    fun getStudyFilesByChapterFlow(chapterId: String): Flow<List<StudyFileEntity>>

    @Query("SELECT * FROM study_files WHERE id = :fileId LIMIT 1")
    suspend fun getStudyFileById(fileId: String): StudyFileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyFiles(files: List<StudyFileEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyFile(file: StudyFileEntity)

    @Update
    suspend fun updateStudyFile(file: StudyFileEntity)

    @Query("DELETE FROM study_files WHERE id = :fileId")
    suspend fun deleteStudyFile(fileId: String)

    @Query("UPDATE study_files SET downloadCount = downloadCount + 1 WHERE id = :fileId")
    suspend fun incrementDownloadCount(fileId: String)

    @Query("UPDATE study_files SET viewCount = viewCount + 1 WHERE id = :fileId")
    suspend fun incrementViewCount(fileId: String)

    @Query("SELECT COUNT(*) FROM study_files WHERE isPublished = 1")
    fun getStudyFileCountFlow(): Flow<Int>

    // --- Announcements ---
    @Query("SELECT * FROM announcements ORDER BY date DESC")
    fun getAllAnnouncementsFlow(): Flow<List<AnnouncementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncements(announcements: List<AnnouncementEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncement(announcement: AnnouncementEntity)

    @Update
    suspend fun updateAnnouncement(announcement: AnnouncementEntity)

    @Query("DELETE FROM announcements WHERE id = :announcementId")
    suspend fun deleteAnnouncement(announcementId: String)

    // --- Notifications ---
    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY createdAt DESC")
    fun getNotificationsForUserFlow(userId: String): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :userId")
    suspend fun markAllNotificationsRead(userId: String)

    // --- Favorites ---
    @Query("SELECT * FROM favorites WHERE userId = :userId")
    fun getFavoritesForUserFlow(userId: String): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE userId = :userId AND itemId = :itemId")
    suspend fun removeFavorite(userId: String, itemId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE userId = :userId AND itemId = :itemId)")
    suspend fun isFavorite(userId: String, itemId: String): Boolean

    // --- Student Progress ---
    @Query("SELECT * FROM student_progress WHERE userId = :userId")
    fun getProgressForUserFlow(userId: String): Flow<List<StudentProgressEntity>>

    @Query("SELECT * FROM student_progress")
    fun getAllProgressFlow(): Flow<List<StudentProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: StudentProgressEntity)

    @Query("DELETE FROM student_progress WHERE userId = :userId AND topicId = :topicId")
    suspend fun removeProgress(userId: String, topicId: String)

    // --- Standard Exams ---
    @Query("SELECT * FROM exams WHERE isPublished = 1")
    fun getAllExamsFlow(): Flow<List<ExamEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExams(exams: List<ExamEntity>)

    @Query("SELECT COUNT(*) FROM exams WHERE isPublished = 1")
    fun getExamCountFlow(): Flow<Int>

    // --- Daily Exams & Submissions (Part 2 & 3) ---
    @Query("SELECT * FROM daily_exams ORDER BY createdAt DESC")
    fun getAllDailyExamsFlow(): Flow<List<DailyExamEntity>>

    @Query("SELECT * FROM daily_exams WHERE status = 'ACTIVE' AND isPublished = 1 ORDER BY createdAt DESC")
    fun getActiveDailyExamsFlow(): Flow<List<DailyExamEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyExam(exam: DailyExamEntity)

    @Update
    suspend fun updateDailyExam(exam: DailyExamEntity)

    @Query("DELETE FROM daily_exams WHERE id = :examId")
    suspend fun deleteDailyExam(examId: String)

    @Query("SELECT COUNT(*) FROM daily_exams WHERE status = 'ACTIVE'")
    fun getActiveDailyExamsCountFlow(): Flow<Int>

    @Query("SELECT * FROM daily_exam_submissions ORDER BY submittedAt DESC")
    fun getAllSubmissionsFlow(): Flow<List<DailyExamSubmissionEntity>>

    @Query("SELECT * FROM daily_exam_submissions WHERE examId = :examId ORDER BY submittedAt DESC")
    fun getSubmissionsForExamFlow(examId: String): Flow<List<DailyExamSubmissionEntity>>

    @Query("SELECT * FROM daily_exam_submissions WHERE studentId = :studentId ORDER BY submittedAt DESC")
    fun getSubmissionsForStudentFlow(studentId: String): Flow<List<DailyExamSubmissionEntity>>

    @Query("SELECT * FROM daily_exam_submissions WHERE id = :submissionId LIMIT 1")
    suspend fun getSubmissionById(submissionId: String): DailyExamSubmissionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubmission(submission: DailyExamSubmissionEntity)

    @Update
    suspend fun updateSubmission(submission: DailyExamSubmissionEntity)

    @Query("SELECT COUNT(*) FROM daily_exam_submissions WHERE status = 'PENDING_GRADING'")
    fun getPendingGradingCountFlow(): Flow<Int>

    // --- Teacher Support & Inquiries ---
    @Query("SELECT * FROM teacher_support_threads ORDER BY updatedAt DESC")
    fun getAllSupportThreadsFlow(): Flow<List<TeacherSupportThreadEntity>>

    @Query("SELECT * FROM teacher_support_threads WHERE studentId = :studentId ORDER BY updatedAt DESC")
    fun getSupportThreadsForStudentFlow(studentId: String): Flow<List<TeacherSupportThreadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupportThread(thread: TeacherSupportThreadEntity)

    @Query("UPDATE teacher_support_threads SET status = :status, updatedAt = :timestamp WHERE id = :threadId")
    suspend fun updateSupportThreadStatus(threadId: String, status: String, timestamp: Long = System.currentTimeMillis())

    @Query("SELECT * FROM teacher_support_messages WHERE threadId = :threadId ORDER BY createdAt ASC")
    fun getMessagesForThreadFlow(threadId: String): Flow<List<TeacherSupportMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupportMessage(message: TeacherSupportMessageEntity)

    // --- Administrative Audit Logs ---
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT 200")
    fun getAllAuditLogsFlow(): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLogEntity)

    // --- App Settings ---
    @Query("SELECT value FROM app_settings WHERE `key` = :key LIMIT 1")
    suspend fun getSetting(key: String): String?

    @Query("SELECT * FROM app_settings")
    fun getAllSettingsFlow(): Flow<List<AppSettingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setSetting(setting: AppSettingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSettings(settings: List<AppSettingEntity>)

    // --- Group Community Messages (Part 3) ---
    @Query("SELECT * FROM group_messages ORDER BY timestamp ASC")
    fun getAllGroupMessagesFlow(): Flow<List<GroupMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroupMessage(message: GroupMessageEntity)

    @Query("DELETE FROM group_messages WHERE id = :messageId")
    suspend fun deleteGroupMessage(messageId: String)

    // --- Private Conversations & Messages (Part 3) ---
    @Query("SELECT * FROM private_conversations WHERE user1Id = :userId OR user2Id = :userId ORDER BY lastMessageAt DESC")
    fun getConversationsForUserFlow(userId: String): Flow<List<PrivateConversationEntity>>

    @Query("SELECT * FROM private_conversations WHERE id = :conversationId LIMIT 1")
    suspend fun getConversationById(conversationId: String): PrivateConversationEntity?

    @Query("SELECT * FROM private_conversations WHERE (user1Id = :u1 AND user2Id = :u2) OR (user1Id = :u2 AND user2Id = :u1) LIMIT 1")
    suspend fun findConversationBetween(u1: String, u2: String): PrivateConversationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversation(conv: PrivateConversationEntity)

    @Query("SELECT * FROM private_messages WHERE conversationId = :conversationId ORDER BY timestamp ASC")
    fun getPrivateMessagesFlow(conversationId: String): Flow<List<PrivateMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrivateMessage(message: PrivateMessageEntity)

    @Query("UPDATE private_messages SET isRead = 1 WHERE conversationId = :conversationId AND senderId != :userId")
    suspend fun markPrivateMessagesRead(conversationId: String, userId: String)

    // --- Graded Submissions & Leaderboard (Part 3) ---
    @Query("SELECT * FROM daily_exam_submissions WHERE status = 'GRADED' ORDER BY grade DESC")
    fun getGradedSubmissionsFlow(): Flow<List<DailyExamSubmissionEntity>>

    @Query("SELECT * FROM users WHERE role = 'student'")
    fun getAllStudentsFlow(): Flow<List<UserEntity>>

    @Query("UPDATE users SET displayName = :displayName, showInLeaderboard = :showInLeaderboard WHERE id = :userId")
    suspend fun updateLeaderboardPrivacy(userId: String, displayName: String, showInLeaderboard: Boolean)
}
