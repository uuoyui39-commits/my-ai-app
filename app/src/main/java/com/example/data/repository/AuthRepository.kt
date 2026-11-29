package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.dao.AppDao
import com.example.data.local.entity.NotificationEntity
import com.example.data.local.entity.UserEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class AuthRepository(private val dao: AppDao) {

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    init {
        // Automatically restore demo/student session on launch or switch to logged in student
        CoroutineScope(Dispatchers.IO).launch {
            val student = dao.getUserById("student_ali")
            _currentUser.value = student
        }
    }

    suspend fun login(email: String, passwordHash: String): Result<UserEntity> {
        val user = dao.getUserByEmail(email.trim())
            ?: return Result.failure(Exception("البريد الإلكتروني غير مسجل في المنصة"))

        if (user.passwordHash != passwordHash.trim()) {
            return Result.failure(Exception("كلمة المرور غير صحيحة"))
        }

        _currentUser.value = user
        return Result.success(user)
    }

    suspend fun register(
        fullName: String,
        email: String,
        passwordHash: String,
        governorate: String,
        grade: String
    ): Result<UserEntity> {
        val trimmedEmail = email.trim()
        val existing = dao.getUserByEmail(trimmedEmail)
        if (existing != null) {
            return Result.failure(Exception("هذا البريد الإلكتروني مسجل مسبقاً"))
        }

        // Students cannot assign themselves the admin role
        val newUser = UserEntity(
            id = "user_${UUID.randomUUID().toString().take(8)}",
            fullName = fullName.trim(),
            email = trimmedEmail,
            passwordHash = passwordHash.trim(),
            role = "student",
            governorate = governorate.trim().ifEmpty { "بغداد" },
            grade = grade.trim().ifEmpty { "السادس الإعدادي (العلمي)" }
        )
        dao.insertUser(newUser)

        // Send a welcome notification
        val welcomeNotif = NotificationEntity(
            id = "notif_${UUID.randomUUID().toString().take(8)}",
            userId = newUser.id,
            title = "مرحباً بك في منصة الأستاذ أحمد الدهاجي",
            message = "نتمنى لك رحلة موفقة نحو التفوق والـ 100 في الفيزياء الوزارية.",
            type = "WELCOME"
        )
        dao.insertNotification(welcomeNotif)

        _currentUser.value = newUser
        return Result.success(newUser)
    }

    suspend fun updateProfile(
        fullName: String,
        phoneNumber: String,
        governorate: String
    ): Result<UserEntity> {
        val current = _currentUser.value
            ?: return Result.failure(Exception("يجب تسجيل الدخول أولاً"))

        val updated = current.copy(
            fullName = fullName.trim().ifEmpty { current.fullName },
            phoneNumber = phoneNumber.trim(),
            governorate = governorate.trim().ifEmpty { current.governorate },
            updatedAt = System.currentTimeMillis()
        )
        dao.updateUser(updated)
        _currentUser.value = updated
        return Result.success(updated)
    }

    suspend fun resetPassword(email: String): Result<String> {
        val user = dao.getUserByEmail(email.trim())
            ?: return Result.failure(Exception("البريد الإلكتروني المدخل غير موجود في النظام"))

        return Result.success("تم إرسال رابط استعادة كلمة المرور إلى ${user.email} بنجاح.")
    }

    fun logout() {
        _currentUser.value = null
    }

    fun switchAccountTo(user: UserEntity) {
        _currentUser.value = user
    }

    companion object {
        @Volatile
        private var INSTANCE: AuthRepository? = null

        fun getInstance(context: Context): AuthRepository {
            return INSTANCE ?: synchronized(this) {
                val db = AppDatabase.getInstance(context)
                val instance = AuthRepository(db.appDao())
                INSTANCE = instance
                instance
            }
        }
    }
}
