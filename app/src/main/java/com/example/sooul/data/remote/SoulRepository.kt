package com.example.sooul.repository

import com.example.sooul.data.local.SoulDao
import com.example.sooul.data.model.Appointment
import com.example.sooul.data.model.StoryModel // ÇÖZÜM: Eksik olan import eklendi!
import com.example.sooul.data.model.Therapist
import com.example.sooul.data.remote.SoulApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SoulRepository(
    private val soulDao: SoulDao,
    private val apiService: SoulApiService
) {

    // Günlük huzur notlarını sunucudan veya yerelden çeken fonksiyon
    suspend fun getDailyStories(): List<StoryModel> {
        return withContext(Dispatchers.IO) {
            try {
                apiService.getDailyStories()
            } catch (e: Exception) {
                // İnternet kesikse kullanıcıya boş liste dönmek yerine
                // varsayılan bir acil durum notu listesi oluşturup dönebiliriz.
                listOf(
                    StoryModel(1, "Huzur", "Zihnin sakinleştiğinde, dünya da sakinleşir.", "#4A90E2"),
                    StoryModel(2, "Nefes", "Derin bir nefes al. Şu an güvendesin.", "#50E3C2")
                )
            }
        }
    }

    suspend fun refreshTherapists() {
        withContext(Dispatchers.IO) {
            try {
                val remoteTherapists = apiService.getTherapists()
                soulDao.insertAllTherapists(remoteTherapists)
            } catch (e: Exception) {
                // Çevrimdışı hata yönetimi devrede
            }
        }
    }

    suspend fun getLocalTherapists(): List<Therapist> {
        return withContext(Dispatchers.IO) {
            soulDao.getAllTherapists()
        }
    }

    suspend fun addAppointment(appointment: Appointment, hasInternet: Boolean) {
        withContext(Dispatchers.IO) {
            if (hasInternet) {
                try {
                    val serverAppointment = appointment.copy(isSynced = true)
                    apiService.createAppointmentOnServer(serverAppointment)
                    soulDao.insertAppointment(serverAppointment)
                } catch (e: Exception) {
                    soulDao.insertAppointment(appointment.copy(isSynced = false))
                }
            } else {
                soulDao.insertAppointment(appointment.copy(isSynced = false))
            }
        }
    }

    suspend fun getAppointments(): List<Appointment> {
        return withContext(Dispatchers.IO) {
            soulDao.getAllAppointments()
        }
    }

    suspend fun cancelAppointment(appointment: Appointment) {
        withContext(Dispatchers.IO) {
            soulDao.deleteAppointment(appointment)
        }
    }

    suspend fun syncPendingAppointments() {
        withContext(Dispatchers.IO) {
            val unsyncedAppointments = soulDao.getUnsyncedAppointments()
            unsyncedAppointments.forEach { appointment ->
                try {
                    apiService.createAppointmentOnServer(appointment.copy(isSynced = true))
                    soulDao.markAppointmentSynced(appointment.localId)
                } catch (ignored: Exception) {
                    return@forEach
                }
            }
        }
    }
}