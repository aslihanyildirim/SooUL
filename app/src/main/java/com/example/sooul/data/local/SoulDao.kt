package com.example.sooul.data.local

import androidx.room.*
import com.example.sooul.data.model.Appointment
import com.example.sooul.data.model.DailyStory
import com.example.sooul.data.model.MoodEntry
import com.example.sooul.data.model.PendingWebAppointment
import com.example.sooul.data.model.SupportTip
import com.example.sooul.data.model.Therapist
import com.example.sooul.data.model.User
import com.example.sooul.data.model.UserProfile

@Dao
interface SoulDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllTherapists(therapists: List<Therapist>)

    @Query("SELECT * FROM therapists")
    fun getAllTherapists(): List<Therapist>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: Appointment)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAppointmentSync(appointment: Appointment): Long

    @Query("SELECT * FROM appointments ORDER BY localId DESC")
    fun getAllAppointments(): List<Appointment>

    @Delete
    suspend fun deleteAppointment(appointment: Appointment)

    // Çevrimdışı alınan randevuları bulma sorgusu (Senkronizasyon için)
    @Query("SELECT * FROM appointments WHERE isSynced = 0")
    suspend fun getUnsyncedAppointments(): List<Appointment>

    @Update
    suspend fun updateAppointment(appointment: Appointment)

    @Query("UPDATE appointments SET isSynced = 1 WHERE localId = :appointmentId")
    suspend fun markAppointmentSynced(appointmentId: Int)

    @Query("SELECT * FROM appointments WHERE userId = :userId ORDER BY date ASC, time ASC")
    fun getAppointmentsForUser(userId: Long): List<Appointment>

    @Query("SELECT * FROM appointments WHERE localId = :appointmentId AND userId = :userId LIMIT 1")
    fun getAppointmentForUser(appointmentId: Int, userId: Long): Appointment?

    @Query("DELETE FROM appointments WHERE localId = :appointmentId AND userId = :userId")
    fun deleteAppointmentForUser(appointmentId: Int, userId: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertUser(user: User): Long

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun getUserById(userId: Long): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertProfile(profile: UserProfile)

    @Query("SELECT * FROM user_profiles WHERE userId = :userId LIMIT 1")
    fun getProfile(userId: Long): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertSupportTips(tips: List<SupportTip>)

    @Query("DELETE FROM support_tips")
    fun clearSupportTips()

    @Query("SELECT COUNT(*) FROM support_tips")
    fun getSupportTipCount(): Int

    @Query("SELECT * FROM support_tips ORDER BY sortOrder ASC")
    fun getSupportTips(): List<SupportTip>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertDailyStories(stories: List<DailyStory>)

    @Query("DELETE FROM daily_stories")
    fun clearDailyStories()

    @Query("SELECT COUNT(*) FROM daily_stories")
    fun getDailyStoryCount(): Int

    @Query("SELECT * FROM daily_stories ORDER BY sortOrder ASC")
    fun getDailyStories(): List<DailyStory>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertMoodEntry(entry: MoodEntry)

    @Query("SELECT * FROM mood_entries WHERE userId = :userId ORDER BY date ASC")
    fun getMoodEntriesForUser(userId: Long): List<MoodEntry>

    @Query("DELETE FROM mood_entries WHERE userId = :userId AND date = :date")
    fun deleteMoodEntryForDate(userId: Long, date: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertPendingWebAppointment(appointment: PendingWebAppointment)

    @Query("SELECT * FROM pending_web_appointments WHERE userUuid = :userUuid ORDER BY date ASC, time ASC")
    fun getPendingWebAppointments(userUuid: String): List<PendingWebAppointment>

    @Query("DELETE FROM pending_web_appointments WHERE id = :id")
    fun deletePendingWebAppointment(id: Long)
}
