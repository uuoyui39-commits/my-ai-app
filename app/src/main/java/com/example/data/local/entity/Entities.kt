package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val role: String = "student", // "student" or "admin"
    val avatarUrl: String = "",
    val phoneNumber: String = "",
    val governorate: String = "بغداد",
    val grade: String = "السادس الإعدادي (العلمي)",
    val isActive: Boolean = true,
    val displayName: String = "",
    val showInLeaderboard: Boolean = true,
    val lastActiveAt: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chapters")
data class ChapterEntity(
    @PrimaryKey val id: String,
    val number: Int,
    val title: String,
    val description: String,
    val orderIndex: Int,
    val totalHours: Int = 12,
    val iconName: String = "atom",
    val isPublished: Boolean = true
)

@Entity(tableName = "topics")
data class TopicEntity(
    @PrimaryKey val id: String,
    val chapterId: String,
    val title: String,
    val summary: String,
    val content: String,
    val orderIndex: Int,
    val isPublished: Boolean = true,
    val estimatedMinutes: Int = 25,
    val keyFormulas: String = "",
    val ministerialNotes: String = ""
)

@Entity(tableName = "study_files")
data class StudyFileEntity(
    @PrimaryKey val id: String,
    val chapterId: String,
    val topicId: String = "",
    val title: String,
    val description: String,
    val fileType: String = "PDF", // "PDF", "MINISTERIAL", "SUMMARY"
    val fileUrl: String = "",
    val fileSize: String = "3.5 MB",
    val downloadCount: Int = 0,
    val viewCount: Int = 0,
    val isPublished: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val pdfPreviewContent: String = ""
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val author: String = "الأستاذ أحمد الدهاجي",
    val targetAudience: String = "ALL", // "ALL", "STUDENTS", "ADMINS"
    val priority: String = "NORMAL", // "HIGH", "NORMAL"
    val date: String = "",
    val isPublished: Boolean = true,
    val isRead: Boolean = false
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val message: String,
    val type: String = "GENERAL", // "EXAM", "FILE", "ANNOUNCEMENT", "WELCOME", "GRADE"
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val itemType: String, // "TOPIC", "FILE"
    val itemId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "student_progress")
data class StudentProgressEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val topicId: String,
    val isCompleted: Boolean = true,
    val completedAt: Long = System.currentTimeMillis(),
    val score: Int = 100
)

@Entity(tableName = "app_settings")
data class AppSettingEntity(
    @PrimaryKey val key: String,
    val value: String
)

@Entity(tableName = "exams")
data class ExamEntity(
    @PrimaryKey val id: String,
    val chapterId: String,
    val title: String,
    val description: String,
    val durationMinutes: Int = 45,
    val questionCount: Int = 15,
    val totalMarks: Int = 100,
    val passingMarks: Int = 50,
    val isPublished: Boolean = true
)

// Part 2 & 3: Daily Exams with Photo Submissions
@Entity(tableName = "daily_exams")
data class DailyExamEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val chapterId: String = "ch_1",
    val topicId: String = "",
    val durationMinutes: Int = 60,
    val totalMarks: Int = 100,
    val instructions: String = "يرجى كتابة الحل بخط واضح ورفع ما بين 1 إلى 10 صور كحد أقصى للتسليم.",
    val questionImagesJson: String = "[]", // JSON array of question image descriptions or URIs
    val startTime: Long = System.currentTimeMillis() - 3600000L,
    val endTime: Long = System.currentTimeMillis() + 86400000L,
    val status: String = "ACTIVE", // "ACTIVE", "DRAFT", "ENDED", "CANCELLED"
    val isPublished: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_exam_submissions")
data class DailyExamSubmissionEntity(
    @PrimaryKey val id: String,
    val examId: String,
    val studentId: String,
    val studentName: String,
    val studentEmail: String,
    val startedAt: Long = System.currentTimeMillis(),
    val submittedAt: Long = System.currentTimeMillis(),
    val imagesJson: String = "[]", // Array of up to 10 answer images
    val imageCount: Int = 1,
    val grade: Int? = null,
    val maxMarks: Int = 100,
    val status: String = "PENDING_GRADING", // "IN_PROGRESS", "SUBMITTED", "PENDING_GRADING", "GRADED"
    val teacherNotes: String = "",
    val gradedBy: String = "",
    val gradedAt: Long? = null
)

// Teacher Support & Inquiries
@Entity(tableName = "teacher_support_threads")
data class TeacherSupportThreadEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val studentName: String,
    val title: String,
    val category: String = "سؤال علمي", // "سؤال علمي", "استفسار وزاري", "ملاحظة فنية"
    val status: String = "NEW", // "NEW", "IN_PROGRESS", "ANSWERED", "CLOSED"
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "teacher_support_messages")
data class TeacherSupportMessageEntity(
    @PrimaryKey val id: String,
    val threadId: String,
    val senderId: String,
    val senderName: String,
    val senderRole: String, // "student" or "admin"
    val content: String,
    val attachmentUrl: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

// Group Chat Community (Prepared for Part 3)
@Entity(tableName = "group_messages")
data class GroupMessageEntity(
    @PrimaryKey val id: String,
    val senderId: String,
    val senderName: String,
    val senderRole: String = "student",
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

// Administrative Audit Logs
@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey val id: String,
    val adminId: String,
    val adminName: String,
    val actionType: String, // "CREATE_CONTENT", "UPDATE_CONTENT", "DELETE_CONTENT", "GRADE_SUBMISSION", "CHANGE_USER_STATUS", "UPDATE_SETTINGS"
    val entityName: String,
    val entityId: String,
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)

// Part 3: Private Conversations Between Students
@Entity(tableName = "private_conversations")
data class PrivateConversationEntity(
    @PrimaryKey val id: String,
    val user1Id: String,
    val user1Name: String,
    val user2Id: String,
    val user2Name: String,
    val lastMessage: String = "",
    val lastMessageAt: Long = System.currentTimeMillis(),
    val unreadCountUser1: Int = 0,
    val unreadCountUser2: Int = 0
)

@Entity(tableName = "private_messages")
data class PrivateMessageEntity(
    @PrimaryKey val id: String,
    val conversationId: String,
    val senderId: String,
    val senderName: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
