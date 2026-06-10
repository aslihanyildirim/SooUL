package com.example.sooul.data.repository

import android.util.Log
import com.example.sooul.BuildConfig
import com.example.sooul.data.local.SoulDao
import com.example.sooul.data.model.Appointment
import com.example.sooul.data.remote.SupabaseRestApi
import com.example.sooul.data.remote.dto.CreateAppointmentDto
import com.example.sooul.utils.ApiResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class AppointmentRepository(
    private val dao: SoulDao,
    private val api: SupabaseRestApi
) {
    suspend fun createAppointment(
        localAppointment: Appointment,
        supabaseUserId: String,
        accessToken: String
    ): ApiResult<Appointment> = withContext(Dispatchers.IO) {
        val localId = dao.insertAppointmentSync(localAppointment.copy(isSynced = false))
        val pending = localAppointment.copy(localId = localId.toInt(), isSynced = false)
        if (supabaseUserId.isBlank() || accessToken.isBlank()) {
            return@withContext ApiResult.Error("Randevu cihazda kaydedildi, oturum açınca senkronize edilecek.")
        }

        val dto = CreateAppointmentDto(
            userId = supabaseUserId,
            therapistId = localAppointment.therapistId,
            therapistName = localAppointment.therapistName,
            appointmentDate = normalizeDate(localAppointment.date),
            appointmentTime = localAppointment.time,
            format = localAppointment.format
        )

        return@withContext try {
            val response = api.createAppointmentDto(
                apiKey = BuildConfig.SUPABASE_ANON_KEY,
                authorization = "Bearer $accessToken",
                body = dto
            )
            if (response.isSuccessful) {
                dao.markAppointmentSynced(pending.localId)
                ApiResult.Success(pending.copy(isSynced = true))
            } else {
                val errorBody = response.errorBody()?.string()
                Log.e("AppointmentApi", "Code: ${response.code()} Error: $errorBody")
                ApiResult.Error("Supabase yazma hatası: HTTP ${response.code()} ${errorBody.orEmpty()}", response.code())
            }
        } catch (exception: Exception) {
            Log.e("AppointmentApi", "Network error", exception)
            ApiResult.Error("Supabase bağlantı hatası: ${exception.message ?: "bilinmeyen hata"}")
        }
    }

    private fun normalizeDate(value: String): String {
        return runCatching {
            if (value.contains(".")) {
                LocalDate.parse(value, DateTimeFormatter.ofPattern("dd.MM.yyyy")).toString()
            } else {
                LocalDate.parse(value).toString()
            }
        }.getOrElse { value }
    }
}

