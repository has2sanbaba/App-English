package app.petalspeak.kids.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LearnerProfileEntity::class,
        WordProgressEntity::class,
        LessonProgressEntity::class,
        AssessmentResultEntity::class,
        AchievementEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class PetalSpeakDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun wordProgressDao(): WordProgressDao
    abstract fun lessonProgressDao(): LessonProgressDao
    abstract fun assessmentDao(): AssessmentDao
    abstract fun achievementDao(): AchievementDao

    companion object {
        private const val DB_NAME = "petalspeak_kids_offline.db"

        @Volatile
        private var instance: PetalSpeakDatabase? = null

        fun getInstance(context: Context): PetalSpeakDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PetalSpeakDatabase::class.java,
                    DB_NAME,
                ).fallbackToDestructiveMigration(dropAllTables = false)
                    .build()
                    .also { instance = it }
            }
        }

        fun createInMemory(context: Context): PetalSpeakDatabase {
            return Room.inMemoryDatabaseBuilder(
                context.applicationContext,
                PetalSpeakDatabase::class.java,
            ).allowMainThreadQueries()
                .build()
        }
    }
}
