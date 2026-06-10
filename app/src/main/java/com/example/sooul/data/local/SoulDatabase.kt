package com.example.sooul.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.sooul.data.model.Appointment
import com.example.sooul.data.model.DailyStory
import com.example.sooul.data.model.MoodEntry
import com.example.sooul.data.model.PendingWebAppointment
import com.example.sooul.data.model.SupportTip
import com.example.sooul.data.model.Therapist
import com.example.sooul.data.model.User
import com.example.sooul.data.model.UserProfile

@Database(
    entities = [
        Therapist::class,
        Appointment::class,
        User::class,
        UserProfile::class,
        SupportTip::class,
        DailyStory::class,
        MoodEntry::class,
        PendingWebAppointment::class
    ],
    version = 6,
    exportSchema = false
)
abstract class SoulDatabase : RoomDatabase() {

    abstract fun soulDao(): SoulDao

    companion object {
        @Volatile
        private var INSTANCE: SoulDatabase? = null

        fun getDatabase(context: Context): SoulDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SoulDatabase::class.java,
                    "soul_database"
                )
                    .addMigrations(MIGRATION_3_4, MIGRATION_4_5)
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS mood_entries (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userId INTEGER NOT NULL,
                        date TEXT NOT NULL,
                        score INTEGER NOT NULL,
                        note TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_mood_entries_userId_date ON mood_entries(userId, date)"
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS pending_web_appointments (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userUuid TEXT NOT NULL,
                        therapistUuid TEXT NOT NULL,
                        therapistName TEXT NOT NULL,
                        date TEXT NOT NULL,
                        time TEXT NOT NULL,
                        format TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }
    }
}
