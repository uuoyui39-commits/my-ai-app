package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.AppDao
import com.example.data.local.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        ChapterEntity::class,
        TopicEntity::class,
        StudyFileEntity::class,
        AnnouncementEntity::class,
        NotificationEntity::class,
        FavoriteEntity::class,
        StudentProgressEntity::class,
        AppSettingEntity::class,
        ExamEntity::class,
        DailyExamEntity::class,
        DailyExamSubmissionEntity::class,
        TeacherSupportThreadEntity::class,
        TeacherSupportMessageEntity::class,
        GroupMessageEntity::class,
        AuditLogEntity::class,
        PrivateConversationEntity::class,
        PrivateMessageEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dahaji_physics_platform.db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                getInstance(context).let { database ->
                                    DatabasePrepopulator.populateInitialData(database.appDao())
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
