package com.example.sooul.web

import android.content.Context
import android.content.SharedPreferences
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.webkit.JavascriptInterface
import com.example.sooul.BuildConfig
import com.example.sooul.data.local.SoulDao
import com.example.sooul.data.local.SoulDatabase
import com.example.sooul.data.model.DailyStory
import com.example.sooul.data.model.PendingWebAppointment
import com.example.sooul.data.model.SupportTip
import com.example.sooul.data.remote.RetrofitClient
import com.example.sooul.data.remote.SupabaseRestApi
import com.google.gson.JsonArray
import com.google.gson.JsonNull
import com.google.gson.JsonObject
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeParseException

class SoulWebBridge(context: Context) {
    private val appContext = context.applicationContext
    private val dao: SoulDao = SoulDatabase.getDatabase(appContext).soulDao()
    private val api: SupabaseRestApi = RetrofitClient.supabaseRestApi
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences("sooul_supabase_session", Context.MODE_PRIVATE)

    init {
        seedOfflineContent()
    }

    @JavascriptInterface
    fun register(displayName: String, email: String, password: String): String {
        val cleanName = displayName.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.length < 2 || cleanEmail.isBlank() || password.length < 6) {
            return error("Ad, e-posta ve en az 6 karakterli şifre girin.")
        }
        if (!hasSupabaseConfig()) return error("Supabase URL ve anon key ayarlarını kontrol et.")

        return try {
            val body = JsonObject().apply {
                addProperty("email", cleanEmail)
                addProperty("password", password)
                add("data", JsonObject().apply { addProperty("display_name", cleanName) })
            }
            val response = runBlocking { api.signUp(BuildConfig.SUPABASE_ANON_KEY, body) }
            if (!response.isSuccessful) {
                val message = response.errorBody()?.string().orEmpty()
                return error(authErrorMessage(message, "Kayıt oluşturulamadı."))
            }

            val payload = response.body() ?: return error("Supabase boş yanıt döndürdü.")
            val token = payload.stringOrNull("access_token")
            val refreshToken = payload.stringOrNull("refresh_token")
            val user = payload.objectOrNull("user")
            val userId = user?.stringOrNull("id") ?: return error("Kullanıcı oluşturuldu ama oturum bilgisi alınamadı.")
            if (token.isNullOrBlank()) {
                return error("Kayıt alındı. Supabase e-posta doğrulaması açıksa önce e-postanı doğrulayıp giriş yapmalısın.")
            }

            saveSession(userId, token, refreshToken, cleanEmail, cleanName)
            updateRemoteProfile(cleanName, "", "", "", "")
            recordLoginEvent(userId, token)
            ok(userPayload(userId, cleanEmail, cleanName))
        } catch (exception: Exception) {
            error("Supabase kayıt bağlantısı kurulamadı: ${exception.message ?: "bilinmeyen hata"}")
        }
    }

    @JavascriptInterface
    fun login(email: String, password: String): String {
        val cleanEmail = email.trim().lowercase()
        if (!hasSupabaseConfig()) return error("Supabase URL ve anon key ayarlarını kontrol et.")

        return try {
            val body = JsonObject().apply {
                addProperty("email", cleanEmail)
                addProperty("password", password)
            }
            val response = runBlocking { api.signIn(BuildConfig.SUPABASE_ANON_KEY, body = body) }
            if (!response.isSuccessful) {
                val message = response.errorBody()?.string().orEmpty()
                return error(authErrorMessage(message, "E-posta veya şifre hatalı."))
            }

            val payload = response.body() ?: return error("Supabase boş yanıt döndürdü.")
            val token = payload.stringOrNull("access_token") ?: return error("Oturum token'ı alınamadı.")
            val refreshToken = payload.stringOrNull("refresh_token")
            val user = payload.objectOrNull("user") ?: return error("Kullanıcı bilgisi alınamadı.")
            val userId = user.stringOrNull("id") ?: return error("Kullanıcı id alınamadı.")
            val name = getRemoteProfileName(userId, token).ifBlank { cleanEmail.substringBefore("@") }

            saveSession(userId, token, refreshToken, cleanEmail, name)
            recordLoginEvent(userId, token)
            ok(userPayload(userId, cleanEmail, name))
        } catch (exception: Exception) {
            error("Supabase giriş bağlantısı kurulamadı: ${exception.message ?: "bilinmeyen hata"}")
        }
    }

    @JavascriptInterface
    fun logout(): String {
        prefs.edit().clear().apply()
        return ok(JSONObject())
    }

    @JavascriptInterface
    fun getSession(): String {
        val userId = currentUserId()
        if (userId.isBlank() || accessToken().isBlank()) return ok(JSONObject.NULL)
        return ok(userPayload(userId, prefs.getString(KEY_EMAIL, "") ?: "", prefs.getString(KEY_NAME, "") ?: "SOOUL Kullanıcısı"))
    }

    @JavascriptInterface
    fun isOnline(): String = ok(isNetworkAvailable())

    @JavascriptInterface
    fun getTherapists(): String {
        val anonAuth = "Bearer ${BuildConfig.SUPABASE_ANON_KEY}"
        return try {
            val response = runBlocking { api.getTherapists(BuildConfig.SUPABASE_ANON_KEY, anonAuth) }
            if (!response.isSuccessful) {
                val cached = cachedJsonArray("therapists_cache")
                return if (cached.length() > 0) ok(cached) else error("Hekimler Supabase'den alınamadı: ${response.code()} ${response.errorBody()?.string().orEmpty()}")
            }
            val payload = therapistsPayload(response.body() ?: JsonArray())
            cacheJsonArray("therapists_cache", payload)
            ok(payload)
        } catch (exception: Exception) {
            val cached = cachedJsonArray("therapists_cache")
            if (cached.length() > 0) ok(cached) else error("Hekimler alınamadı: ${exception.message ?: "bağlantı hatası"}")
        }
    }

    @JavascriptInterface
    fun getSupportTips(): String {
        val anonAuth = "Bearer ${BuildConfig.SUPABASE_ANON_KEY}"
        return try {
            val response = runBlocking { api.getSupportTips(BuildConfig.SUPABASE_ANON_KEY, anonAuth) }
            if (!response.isSuccessful) return ok(localSupportTipsPayload())
            ok(supportTipsPayload(response.body() ?: JsonArray()))
        } catch (_: Exception) {
            ok(localSupportTipsPayload())
        }
    }

    @JavascriptInterface
    fun getDailyStories(): String {
        val anonAuth = "Bearer ${BuildConfig.SUPABASE_ANON_KEY}"
        return try {
            val response = runBlocking { api.getDailyStories(BuildConfig.SUPABASE_ANON_KEY, anonAuth) }
            if (!response.isSuccessful) return ok(localStoriesPayload())
            ok(storiesPayload(response.body() ?: JsonArray()))
        } catch (_: Exception) {
            ok(localStoriesPayload())
        }
    }

    @JavascriptInterface
    fun getProfile(): String {
        val userId = currentUserId()
        val auth = authOrRefresh() ?: return error("Oturum açmanız gerekiyor.")
        return try {
            val response = runBlocking { api.getProfile(BuildConfig.SUPABASE_ANON_KEY, auth, "eq.$userId") }
            if (!response.isSuccessful) return ok(profilePayload(null, userId))
            val profile = response.body()?.firstObject()
            ok(profilePayload(profile, userId))
        } catch (exception: Exception) {
            ok(profilePayload(null, userId))
        }
    }

    @JavascriptInterface
    fun saveProfile(
        fullName: String,
        phone: String,
        birthDate: String,
        emergencyContact: String,
        notes: String
    ): String {
        val existing = localProfile(userId = currentUserId())
        saveLocalProfile(
            existing
                .put("fullName", fullName.trim())
                .put("phone", phone.trim())
                .put("birthDate", birthDate.trim())
                .put("emergencyContact", emergencyContact.trim())
                .put("notes", notes.trim())
        )
        updateRemoteProfile(fullName, phone, birthDate, emergencyContact, notes)
        return getProfile()
    }

    @JavascriptInterface
    fun saveProfilePhoto(photoData: String): String {
        val userId = currentUserId()
        val auth = authOrRefresh() ?: return error("Oturum açmanız gerekiyor.")
        if (photoData.isBlank()) return error("Profil fotoğrafı boş.")
        saveLocalProfile(localProfile(userId).put("avatarUrl", photoData))
        return try {
            val body = JsonObject().apply {
                addProperty("id", userId)
                addProperty("avatar_url", photoData)
            }
            val response = runBlocking { api.upsertProfile(BuildConfig.SUPABASE_ANON_KEY, auth, body = body) }
            if (!response.isSuccessful) getProfile() else getProfile()
        } catch (exception: Exception) {
            getProfile()
        }
    }

    @JavascriptInterface
    fun getAppointments(): String {
        val userId = currentUserId()
        var auth = authOrRefresh() ?: return error("Oturum açmanız gerekiyor.")
        return try {
            syncPendingWebAppointments(userId, auth)
            var response = runBlocking {
                api.getAppointments(BuildConfig.SUPABASE_ANON_KEY, auth, "eq.$userId")
            }
            if (!response.isSuccessful && shouldRefresh(response.code()) && refreshSessionIfPossible()) {
                auth = authorizationOrError() ?: auth
                syncPendingWebAppointments(userId, auth)
                response = runBlocking { api.getAppointments(BuildConfig.SUPABASE_ANON_KEY, auth, "eq.$userId") }
            }
            if (!response.isSuccessful) {
                val errorBody = response.errorBody()?.string().orEmpty()
                return error("Randevular Supabase'den alınamadı: ${response.code()} $errorBody")
            }
            ok(mergePendingAppointments(appointmentsPayload(response.body() ?: JsonArray()), userId))
        } catch (exception: Exception) {
            ok(mergePendingAppointments(JSONArray(), userId))
        }
    }

    @JavascriptInterface
    fun addAppointment(
        therapistName: String,
        date: String,
        time: String,
        format: String,
        therapistId: String
    ): String {
        val userId = currentUserId()
        var auth = authOrRefresh() ?: return error("Oturum açmanız gerekiyor.")
        if (therapistName.isBlank() || date.isBlank() || time.isBlank() || therapistId.isBlank()) {
            return error("Uzman, tarih ve saat alanlarını doldurun.")
        }
        if (isPastDate(date)) return error("Geçmiş bir tarihe randevu alınamaz.")
        if (!isAllowedAppointmentTime(time)) return error("Lütfen doktorun uygun randevu saatlerinden birini seçin.")

        return try {
            val body = JsonObject().apply {
                addProperty("user_id", userId)
                addProperty("therapist_id", therapistId)
                addProperty("therapist_name", therapistName.trim())
                addProperty("appointment_date", date.trim())
                addProperty("appointment_time", time.trim())
                addProperty("format", format.ifBlank { "Online Görüşme" })
                addProperty("status", "scheduled")
            }
            var response = runBlocking { api.createAppointment(BuildConfig.SUPABASE_ANON_KEY, auth, body) }
            if (!response.isSuccessful && shouldRefresh(response.code()) && refreshSessionIfPossible()) {
                auth = authorizationOrError() ?: auth
                response = runBlocking { api.createAppointment(BuildConfig.SUPABASE_ANON_KEY, auth, body) }
            }
            if (!response.isSuccessful) {
                savePendingAppointment(userId, therapistId, therapistName, date, time, format)
                val errorBody = response.errorBody()?.string().orEmpty()
                return error("Randevu Supabase'e yazılamadı: ${response.code()} $errorBody")
            }
            getAppointments()
        } catch (exception: Exception) {
            savePendingAppointment(userId, therapistId, therapistName, date, time, format)
            getAppointments()
        }
    }

    @JavascriptInterface
    fun deleteAppointment(appointmentId: String): String {
        val userId = currentUserId()
        val auth = authOrRefresh() ?: return error("Oturum açmanız gerekiyor.")
        return try {
            val response = runBlocking {
                api.deleteAppointment(BuildConfig.SUPABASE_ANON_KEY, auth, "eq.$appointmentId", "eq.$userId")
            }
            if (!response.isSuccessful) return error("Randevu silinemedi.")
            getAppointments()
        } catch (exception: Exception) {
            error("Randevu silinemedi: ${exception.message ?: "bilinmeyen hata"}")
        }
    }

    @JavascriptInterface
    fun getMoodEntries(): String {
        val userId = currentUserId()
        var auth = authOrRefresh() ?: return error("Oturum acmaniz gerekiyor.")
        return try {
            syncPendingMoodEntries(userId, auth)
            var response = runBlocking { api.getMoodEntries(BuildConfig.SUPABASE_ANON_KEY, auth, "eq.$userId") }
            if (!response.isSuccessful && shouldRefresh(response.code()) && refreshSessionIfPossible()) {
                auth = authorizationOrError() ?: auth
                syncPendingMoodEntries(userId, auth)
                response = runBlocking { api.getMoodEntries(BuildConfig.SUPABASE_ANON_KEY, auth, "eq.$userId") }
            }
            if (!response.isSuccessful) return ok(localMoodEntriesPayload(userId))
            val payload = mergeLocalMoodEntries(moodEntriesPayload(response.body() ?: JsonArray()), userId)
            writeLocalMoodEntries(userId, payload)
            ok(payload)
        } catch (exception: Exception) {
            ok(localMoodEntriesPayload(userId))
        }
    }

    @JavascriptInterface
    fun saveMoodEntry(date: String, score: String): String {
        val userId = currentUserId()
        val auth = authOrRefresh() ?: return error("Oturum acmaniz gerekiyor.")
        val cleanScore = score.toIntOrNull()?.coerceIn(1, 10) ?: return error("Mood degeri gecersiz.")
        val cleanDate = date.trim()
        if (cleanDate.isBlank()) return error("Tarih bilgisi eksik.")
        saveLocalMoodEntry(userId, cleanDate, cleanScore)

        return try {
            val body = JsonObject().apply {
                addProperty("user_id", userId)
                addProperty("entry_date", cleanDate)
                addProperty("score", cleanScore)
                addProperty("note", "")
            }
            var response = runBlocking { api.upsertMoodEntry(BuildConfig.SUPABASE_ANON_KEY, auth, body = body) }
            if (!response.isSuccessful && shouldRefresh(response.code()) && refreshSessionIfPossible()) {
                val refreshedAuth = authorizationOrError() ?: auth
                response = runBlocking { api.upsertMoodEntry(BuildConfig.SUPABASE_ANON_KEY, refreshedAuth, body = body) }
            }
            if (!response.isSuccessful) return ok(localMoodEntriesPayload(userId))
            getMoodEntries()
        } catch (exception: Exception) {
            ok(localMoodEntriesPayload(userId))
        }
    }

    @JavascriptInterface
    fun getJournalEntries(): String {
        val userId = currentUserId()
        var auth = authOrRefresh() ?: return error("Oturum acmaniz gerekiyor.")
        return try {
            syncPendingJournalEntries(userId, auth)
            var response = runBlocking { api.getJournalEntries(BuildConfig.SUPABASE_ANON_KEY, auth, "eq.$userId") }
            if (!response.isSuccessful && shouldRefresh(response.code()) && refreshSessionIfPossible()) {
                auth = authorizationOrError() ?: auth
                syncPendingJournalEntries(userId, auth)
                response = runBlocking { api.getJournalEntries(BuildConfig.SUPABASE_ANON_KEY, auth, "eq.$userId") }
            }
            if (!response.isSuccessful) return ok(localJournalEntriesPayload(userId))
            val payload = mergeLocalJournalEntries(journalEntriesPayload(response.body() ?: JsonArray()), userId)
            writeLocalJournalEntries(userId, payload)
            ok(payload)
        } catch (_: Exception) {
            ok(localJournalEntriesPayload(userId))
        }
    }

    @JavascriptInterface
    fun saveJournalEntry(title: String, content: String): String {
        val userId = currentUserId()
        var auth = authOrRefresh() ?: return error("Oturum acmaniz gerekiyor.")
        val cleanTitle = title.trim()
        val cleanContent = content.trim()
        if (cleanTitle.isBlank() || cleanContent.isBlank()) return error("Günlük başlığı ve içeriği boş olamaz.")
        val localId = "local-${System.currentTimeMillis()}"
        saveLocalJournalEntry(userId, localId, cleanTitle, cleanContent, true)
        return try {
            val body = JsonObject().apply {
                addProperty("user_id", userId)
                addProperty("title", cleanTitle)
                addProperty("content", cleanContent)
                addProperty("sync_status", "SYNCED")
            }
            var response = runBlocking { api.createJournalEntry(BuildConfig.SUPABASE_ANON_KEY, auth, body) }
            if (!response.isSuccessful && shouldRefresh(response.code()) && refreshSessionIfPossible()) {
                auth = authorizationOrError() ?: auth
                response = runBlocking { api.createJournalEntry(BuildConfig.SUPABASE_ANON_KEY, auth, body) }
            }
            if (!response.isSuccessful) return ok(localJournalEntriesPayload(userId))
            val remote = journalEntriesPayload(response.body() ?: JsonArray())
            val merged = mergeLocalJournalEntries(remote, userId)
            writeLocalJournalEntries(userId, merged)
            getJournalEntries()
        } catch (_: Exception) {
            ok(localJournalEntriesPayload(userId))
        }
    }

    @JavascriptInterface
    fun deleteJournalEntry(journalId: String): String {
        val userId = currentUserId()
        var auth = authOrRefresh() ?: return error("Oturum acmaniz gerekiyor.")
        removeLocalJournalEntry(userId, journalId)
        if (journalId.startsWith("local-")) return getJournalEntries()
        runCatching {
            var response = runBlocking { api.deleteJournalEntry(BuildConfig.SUPABASE_ANON_KEY, auth, "eq.$journalId", "eq.$userId") }
            if (!response.isSuccessful && shouldRefresh(response.code()) && refreshSessionIfPossible()) {
                auth = authorizationOrError() ?: auth
                response = runBlocking { api.deleteJournalEntry(BuildConfig.SUPABASE_ANON_KEY, auth, "eq.$journalId", "eq.$userId") }
            }
        }
        return getJournalEntries()
    }

    private fun localJournalKey(userId: String): String = "journal_entries_$userId"

    private fun readLocalJournalEntries(userId: String): JSONArray {
        return runCatching { JSONArray(prefs.getString(localJournalKey(userId), "[]") ?: "[]") }.getOrElse { JSONArray() }
    }

    private fun writeLocalJournalEntries(userId: String, entries: JSONArray) {
        prefs.edit().putString(localJournalKey(userId), entries.toString()).apply()
    }

    private fun localJournalEntriesPayload(userId: String): JSONArray = readLocalJournalEntries(userId)

    private fun saveLocalJournalEntry(userId: String, id: String, title: String, content: String, pending: Boolean) {
        val entries = readLocalJournalEntries(userId)
        val next = JSONArray()
        for (index in 0 until entries.length()) {
            val item = entries.optJSONObject(index) ?: continue
            if (item.optString("id") != id) next.put(item)
        }
        val today = LocalDate.now().toString()
        next.put(
            JSONObject()
                .put("id", id)
                .put("title", title)
                .put("content", content)
                .put("createdAt", today)
                .put("updatedAt", today)
                .put("syncStatus", if (pending) "PENDING" else "SYNCED")
        )
        writeLocalJournalEntries(userId, next)
    }

    private fun removeLocalJournalEntry(userId: String, id: String) {
        val entries = readLocalJournalEntries(userId)
        val next = JSONArray()
        for (index in 0 until entries.length()) {
            val item = entries.optJSONObject(index) ?: continue
            if (item.optString("id") != id) next.put(item)
        }
        writeLocalJournalEntries(userId, next)
    }

    private fun journalEntriesPayload(items: JsonArray): JSONArray = JSONArray().also { output ->
        items.objects().forEach { entry ->
            output.put(
                JSONObject()
                    .put("id", entry.stringOrNull("id"))
                    .put("title", entry.stringOrNull("title"))
                    .put("content", entry.stringOrNull("content"))
                    .put("createdAt", entry.stringOrNull("created_at").take(10))
                    .put("updatedAt", entry.stringOrNull("updated_at").take(10))
                    .put("syncStatus", "SYNCED")
            )
        }
    }

    private fun mergeLocalJournalEntries(remoteEntries: JSONArray, userId: String): JSONArray {
        val byId = linkedMapOf<String, JSONObject>()
        val localEntries = readLocalJournalEntries(userId)
        for (index in 0 until remoteEntries.length()) {
            val item = remoteEntries.optJSONObject(index) ?: continue
            byId[item.optString("id")] = item
        }
        for (index in 0 until localEntries.length()) {
            val item = localEntries.optJSONObject(index) ?: continue
            val id = item.optString("id")
            if (item.optString("syncStatus") == "PENDING" || id.startsWith("local-")) {
                byId[id] = item
            }
        }
        return JSONArray().also { output -> byId.values.sortedByDescending { it.optString("createdAt") }.forEach(output::put) }
    }

    private fun syncPendingJournalEntries(userId: String, auth: String) {
        val entries = readLocalJournalEntries(userId)
        val synced = JSONArray()
        for (index in 0 until entries.length()) {
            val item = entries.optJSONObject(index) ?: continue
            if (item.optString("syncStatus") != "PENDING" && !item.optString("id").startsWith("local-")) {
                synced.put(item)
                continue
            }
            val body = JsonObject().apply {
                addProperty("user_id", userId)
                addProperty("title", item.optString("title"))
                addProperty("content", item.optString("content"))
                addProperty("sync_status", "SYNCED")
            }
            val response = runCatching { runBlocking { api.createJournalEntry(BuildConfig.SUPABASE_ANON_KEY, auth, body) } }.getOrNull()
            if (response?.isSuccessful == true) {
                val remote = journalEntriesPayload(response.body() ?: JsonArray())
                for (remoteIndex in 0 until remote.length()) synced.put(remote.getJSONObject(remoteIndex))
            } else {
                synced.put(item)
            }
        }
        writeLocalJournalEntries(userId, synced)
    }

    private fun savePendingAppointment(
        userId: String,
        therapistId: String,
        therapistName: String,
        date: String,
        time: String,
        format: String
    ) {
        dao.insertPendingWebAppointment(
            PendingWebAppointment(
                userUuid = userId,
                therapistUuid = therapistId,
                therapistName = therapistName.trim(),
                date = date.trim(),
                time = time.trim(),
                format = format.ifBlank { "Online Gorusme" }
            )
        )
    }

    private fun cachedJsonArray(key: String): JSONArray {
        return runCatching { JSONArray(prefs.getString(key, "[]") ?: "[]") }.getOrElse { JSONArray() }
    }

    private fun cacheJsonArray(key: String, value: JSONArray) {
        prefs.edit().putString(key, value.toString()).apply()
    }

    private fun localMoodKey(userId: String): String = "mood_entries_$userId"

    private fun readLocalMoodEntries(userId: String): JSONArray {
        return runCatching { JSONArray(prefs.getString(localMoodKey(userId), "[]") ?: "[]") }.getOrElse { JSONArray() }
    }

    private fun writeLocalMoodEntries(userId: String, entries: JSONArray) {
        prefs.edit().putString(localMoodKey(userId), entries.toString()).apply()
    }

    private fun saveLocalMoodEntry(userId: String, date: String, score: Int) {
        val entries = readLocalMoodEntries(userId)
        val next = JSONArray()
        for (index in 0 until entries.length()) {
            val item = entries.optJSONObject(index) ?: continue
            if (item.optString("date") != date) next.put(item)
        }
        next.put(JSONObject().put("id", "local-$date").put("date", date).put("score", score).put("note", ""))
        writeLocalMoodEntries(userId, next)
    }

    private fun localMoodEntriesPayload(userId: String): JSONArray = readLocalMoodEntries(userId)

    private fun mergeLocalMoodEntries(remoteEntries: JSONArray, userId: String): JSONArray {
        val byDate = linkedMapOf<String, JSONObject>()
        val localEntries = readLocalMoodEntries(userId)
        for (index in 0 until localEntries.length()) {
            val item = localEntries.optJSONObject(index) ?: continue
            byDate[item.optString("date")] = item
        }
        for (index in 0 until remoteEntries.length()) {
            val item = remoteEntries.optJSONObject(index) ?: continue
            byDate[item.optString("date")] = item
        }
        return JSONArray().also { output -> byDate.values.sortedBy { it.optString("date") }.forEach(output::put) }
    }

    private fun syncPendingMoodEntries(userId: String, auth: String) {
        val entries = readLocalMoodEntries(userId)
        for (index in 0 until entries.length()) {
            val item = entries.optJSONObject(index) ?: continue
            runCatching {
                val body = JsonObject().apply {
                    addProperty("user_id", userId)
                    addProperty("entry_date", item.optString("date"))
                    addProperty("score", item.optInt("score"))
                    addProperty("note", item.optString("note", ""))
                }
                runBlocking { api.upsertMoodEntry(BuildConfig.SUPABASE_ANON_KEY, auth, body = body) }
            }
        }
    }
    private fun updateRemoteProfile(
        fullName: String,
        phone: String,
        birthDate: String,
        emergencyContact: String,
        notes: String
    ): String? {
        val userId = currentUserId()
        val auth = authOrRefresh() ?: return error("Oturum açmanız gerekiyor.")
        return try {
            val body = JsonObject().apply {
                addProperty("id", userId)
                addProperty("full_name", fullName.trim())
                addProperty("phone", phone.trim())
                if (birthDate.isBlank()) add("birth_date", JsonNull.INSTANCE) else addProperty("birth_date", birthDate.trim())
                addProperty("emergency_contact", emergencyContact.trim())
                addProperty("notes", notes.trim())
            }
            val response = runBlocking { api.upsertProfile(BuildConfig.SUPABASE_ANON_KEY, auth, body = body) }
            if (!response.isSuccessful) error("Profil Supabase'e kaydedilemedi.") else null
        } catch (exception: Exception) {
            error("Profil kaydedilemedi: ${exception.message ?: "bilinmeyen hata"}")
        }
    }

    private fun getRemoteProfileName(userId: String, token: String): String {
        return try {
            val response = runBlocking { api.getProfile(BuildConfig.SUPABASE_ANON_KEY, "Bearer $token", "eq.$userId") }
            response.body()?.firstObject()?.stringOrNull("full_name").orEmpty()
        } catch (_: Exception) {
            ""
        }
    }

    private fun recordLoginEvent(userId: String, token: String) {
        runCatching {
            val body = JsonObject().apply {
                addProperty("user_id", userId)
                addProperty("platform", "android-webview")
            }
            runBlocking { api.createLoginEvent(BuildConfig.SUPABASE_ANON_KEY, "Bearer $token", body) }
        }
    }

    private fun syncPendingWebAppointments(userId: String, auth: String) {
        dao.getPendingWebAppointments(userId).forEach { pending ->
            runCatching {
                val body = JsonObject().apply {
                    addProperty("user_id", userId)
                    addProperty("therapist_id", pending.therapistUuid)
                    addProperty("therapist_name", pending.therapistName)
                    addProperty("appointment_date", pending.date)
                    addProperty("appointment_time", pending.time)
                    addProperty("format", pending.format)
                    addProperty("status", "scheduled")
                }
                val response = runBlocking { api.createAppointment(BuildConfig.SUPABASE_ANON_KEY, auth, body) }
                if (response.isSuccessful) dao.deletePendingWebAppointment(pending.id)
            }
        }
    }

    private fun saveSession(userId: String, token: String, refreshToken: String?, email: String, displayName: String) {
        prefs.edit()
            .putString(KEY_USER_ID, userId)
            .putString(KEY_ACCESS_TOKEN, token)
            .putString(KEY_REFRESH_TOKEN, refreshToken.orEmpty())
            .putString(KEY_EMAIL, email)
            .putString(KEY_NAME, displayName)
            .apply()
    }

    private fun currentUserId(): String = prefs.getString(KEY_USER_ID, "") ?: ""
    private fun accessToken(): String = prefs.getString(KEY_ACCESS_TOKEN, "") ?: ""
    private fun refreshTokenValue(): String = prefs.getString(KEY_REFRESH_TOKEN, "") ?: ""
    private fun authorizationOrError(): String? = accessToken().takeIf { it.isNotBlank() }?.let { "Bearer $it" }

    private fun refreshSessionIfPossible(): Boolean {
        val refreshToken = refreshTokenValue()
        if (refreshToken.isBlank()) return false
        return try {
            val body = JsonObject().apply { addProperty("refresh_token", refreshToken) }
            val response = runBlocking { api.refreshToken(BuildConfig.SUPABASE_ANON_KEY, body = body) }
            if (!response.isSuccessful) return false
            val payload = response.body() ?: return false
            val newAccess = payload.stringOrNull("access_token")
            val newRefresh = payload.stringOrNull("refresh_token").ifBlank { refreshToken }
            if (newAccess.isBlank()) return false
            prefs.edit()
                .putString(KEY_ACCESS_TOKEN, newAccess)
                .putString(KEY_REFRESH_TOKEN, newRefresh)
                .apply()
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun authOrRefresh(): String? {
        val current = authorizationOrError()
        if (!current.isNullOrBlank()) return current
        return if (refreshSessionIfPossible()) authorizationOrError() else null
    }

    private fun shouldRefresh(code: Int): Boolean = code == 401 || code == 403

    private fun hasSupabaseConfig(): Boolean {
        return BuildConfig.SOOUL_API_BASE_URL.contains("supabase.co") &&
            !BuildConfig.SOOUL_API_BASE_URL.contains("YOUR-PROJECT-REF") &&
            BuildConfig.SUPABASE_ANON_KEY.isNotBlank() &&
            !BuildConfig.SUPABASE_ANON_KEY.contains("YOUR-SUPABASE")
    }

    private fun authErrorMessage(raw: String, fallback: String): String {
        return when {
            raw.contains("Email not confirmed", ignoreCase = true) ->
                "E-posta doğrulaması açık. Supabase Authentication > Providers > Email bölümünden Confirm email ayarını kapat veya kullanıcıyı doğrula."
            raw.contains("Invalid login credentials", ignoreCase = true) ->
                "E-posta veya şifre hatalı."
            raw.contains("User already registered", ignoreCase = true) ->
                "Bu e-posta Auth tarafında zaten kayıtlı. Giriş yapmayı dene; giriş olmuyorsa e-posta doğrulamasını kapat."
            raw.isNotBlank() -> raw
            else -> fallback
        }
    }

    private fun isPastDate(date: String): Boolean {
        return try {
            LocalDate.parse(date.trim()).isBefore(LocalDate.now())
        } catch (_: DateTimeParseException) {
            true
        }
    }

    private fun isAllowedAppointmentTime(time: String): Boolean {
        val allowed = setOf(
            "09:00", "09:15", "09:30", "10:00", "10:15", "10:30", "10:45",
            "11:00", "11:30", "12:00", "12:15", "12:30", "13:00", "13:30",
            "13:45", "14:00", "14:15", "14:45", "15:00", "15:15", "15:30",
            "16:00", "16:30", "16:45", "17:00", "17:15"
        )
        return try {
            allowed.contains(LocalTime.parse(time.trim()).toString())
        } catch (_: DateTimeParseException) {
            false
        }
    }

    private fun isNetworkAvailable(): Boolean {
        val manager = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun seedOfflineContent() {
        if (dao.getSupportTipCount() == 0) {
            dao.insertSupportTips(
                listOf(
                    SupportTip(title = "4-7-8 nefes egzersizi", category = "Kaygı", body = "Burnundan 4 saniye nefes al, 7 saniye tut, 8 saniyede yavaşça ver.", durationMinutes = 3, sortOrder = 1),
                    SupportTip(title = "5-4-3-2-1 topraklanma", category = "Panik", body = "Gördüğün, duyduğun ve dokunduğun şeyleri adlandırarak ana dön.", durationMinutes = 5, sortOrder = 2),
                    SupportTip(title = "Duygu günlüğü", category = "Farkındalık", body = "Bugünkü duygunu ve kendine söyleyeceğin nazik cümleyi yaz.", durationMinutes = 8, sortOrder = 3)
                )
            )
        }
        if (dao.getDailyStoryCount() == 0) {
            dao.insertDailyStories(
                listOf(
                    DailyStory(title = "Fazla Düşünme", message = "Olayları zihninde tekrar tekrar büyütmek çoğu zaman durumun kendisinden daha yorucudur.", mood = "Dinginlik", sortOrder = 1),
                    DailyStory(title = "Duygularına Yer Aç", message = "Her duygu sende duyulmak ister. Bugün ona küçük bir alan aç.", mood = "Kabul", sortOrder = 2),
                    DailyStory(title = "Nazik Kal", message = "Bugün her şeyi çözmek zorunda değilsin. Küçük bir mola da ilerlemedir.", mood = "Şefkat", sortOrder = 3)
                )
            )
        }
    }

    private fun userPayload(userId: String, email: String, displayName: String): JSONObject {
        return JSONObject()
            .put("id", userId)
            .put("email", email)
            .put("displayName", displayName)
            .put("fullName", displayName)
    }

    private fun profilePayload(profile: JsonObject?, userId: String): JSONObject {
        val local = localProfile(userId)
        return JSONObject()
            .put("userId", userId)
            .put("fullName", local.optString("fullName").ifBlank { profile?.stringOrNull("full_name") ?: prefs.getString(KEY_NAME, "") })
            .put("phone", local.optString("phone").ifBlank { profile?.stringOrNull("phone") ?: "" })
            .put("birthDate", local.optString("birthDate").ifBlank { profile?.stringOrNull("birth_date") ?: "" })
            .put("emergencyContact", local.optString("emergencyContact").ifBlank { profile?.stringOrNull("emergency_contact") ?: "" })
            .put("notes", local.optString("notes").ifBlank { profile?.stringOrNull("notes") ?: "" })
            .put("avatarUrl", local.optString("avatarUrl").ifBlank { profile?.stringOrNull("avatar_url") ?: "" })
    }

    private fun localProfileKey(userId: String): String = "profile_$userId"

    private fun localProfile(userId: String): JSONObject {
        return runCatching { JSONObject(prefs.getString(localProfileKey(userId), "{}") ?: "{}") }.getOrElse { JSONObject() }
    }

    private fun saveLocalProfile(profile: JSONObject) {
        val userId = currentUserId()
        if (userId.isBlank()) return
        prefs.edit().putString(localProfileKey(userId), profile.toString()).apply()
    }

    private fun therapistsPayload(items: JsonArray): JSONArray = JSONArray().also { output ->
        items.objects().forEach { therapist ->
            output.put(
                JSONObject()
                    .put("id", therapist.stringOrNull("id"))
                    .put("name", therapist.stringOrNull("name"))
                    .put("specialty", therapist.stringOrNull("specialty"))
                    .put("rating", therapist.doubleOrZero("rating"))
                    .put("supportTips", therapist.stringOrNull("support_tips"))
            )
        }
    }

    private fun supportTipsPayload(items: JsonArray): JSONArray = JSONArray().also { output ->
        items.objects().forEach { tip ->
            output.put(
                JSONObject()
                    .put("id", tip.stringOrNull("id"))
                    .put("title", tip.stringOrNull("title"))
                    .put("category", tip.stringOrNull("category"))
                    .put("body", tip.stringOrNull("body"))
                    .put("durationMinutes", tip.intOrZero("duration_minutes"))
            )
        }
    }

    private fun storiesPayload(items: JsonArray): JSONArray = JSONArray().also { output ->
        items.objects().forEach { story ->
            output.put(
                JSONObject()
                    .put("id", story.stringOrNull("id"))
                    .put("title", story.stringOrNull("title"))
                    .put("message", story.stringOrNull("message"))
                    .put("mood", story.stringOrNull("mood"))
                    .put("backgroundColor", story.stringOrNull("background_color"))
            )
        }
    }

    private fun appointmentsPayload(items: JsonArray): JSONArray = JSONArray().also { output ->
        items.objects().forEach { appointment ->
            output.put(
                JSONObject()
                    .put("localId", appointment.stringOrNull("id"))
                    .put("therapistId", appointment.stringOrNull("therapist_id"))
                    .put("therapistName", appointment.stringOrNull("therapist_name"))
                    .put("date", appointment.stringOrNull("appointment_date"))
                    .put("time", appointment.stringOrNull("appointment_time").take(5))
                    .put("format", appointment.stringOrNull("format"))
                    .put("isSynced", true)
            )
        }
    }

    private fun mergePendingAppointments(remoteAppointments: JSONArray, userId: String): JSONArray {
        val merged = JSONArray()
        for (index in 0 until remoteAppointments.length()) {
            merged.put(remoteAppointments.getJSONObject(index))
        }
        dao.getPendingWebAppointments(userId).forEach { pending ->
            merged.put(
                JSONObject()
                    .put("localId", "pending-${pending.id}")
                    .put("therapistId", pending.therapistUuid)
                    .put("therapistName", pending.therapistName)
                    .put("date", pending.date)
                    .put("time", pending.time.take(5))
                    .put("format", pending.format)
                    .put("isSynced", false)
            )
        }
        return merged
    }

    private fun moodEntriesPayload(items: JsonArray): JSONArray = JSONArray().also { output ->
        items.objects().forEach { entry ->
            output.put(
                JSONObject()
                    .put("id", entry.stringOrNull("id"))
                    .put("date", entry.stringOrNull("entry_date"))
                    .put("score", entry.intOrZero("score"))
                    .put("note", entry.stringOrNull("note"))
            )
        }
    }

    private fun localSupportTipsPayload(): JSONArray = JSONArray().also { output ->
        dao.getSupportTips().forEach { tip ->
            output.put(JSONObject().put("id", tip.id).put("title", tip.title).put("category", tip.category).put("body", tip.body).put("durationMinutes", tip.durationMinutes))
        }
    }

    private fun localStoriesPayload(): JSONArray = JSONArray().also { output ->
        dao.getDailyStories().forEach { story ->
            output.put(JSONObject().put("id", story.id).put("title", story.title).put("message", story.message).put("mood", story.mood))
        }
    }

    private fun therapistsPayloadFromLocalSeed(): JSONArray = JSONArray()

    private fun ok(data: Any): String = JSONObject().put("ok", true).put("data", data).toString()
    private fun error(message: String): String = JSONObject().put("ok", false).put("message", message).toString()

    private fun JsonArray.objects(): List<JsonObject> = mapNotNull { if (it.isJsonObject) it.asJsonObject else null }
    private fun JsonArray.firstObject(): JsonObject? = objects().firstOrNull()

    private fun JsonObject.stringOrNull(name: String): String {
        val value = get(name) ?: return ""
        return if (value.isJsonNull) "" else value.asString
    }

    private fun JsonObject.objectOrNull(name: String): JsonObject? {
        val value = get(name) ?: return null
        return if (value.isJsonObject) value.asJsonObject else null
    }

    private fun JsonObject.intOrZero(name: String): Int = runCatching { get(name).asInt }.getOrDefault(0)
    private fun JsonObject.doubleOrZero(name: String): Double = runCatching { get(name).asDouble }.getOrDefault(0.0)

    private companion object {
        const val KEY_USER_ID = "supabase_user_id"
        const val KEY_ACCESS_TOKEN = "supabase_access_token"
        const val KEY_REFRESH_TOKEN = "supabase_refresh_token"
        const val KEY_EMAIL = "supabase_email"
        const val KEY_NAME = "supabase_display_name"
    }
}

