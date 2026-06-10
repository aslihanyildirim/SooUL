package com.example.sooul.data.remote

import com.example.sooul.data.model.Appointment
import com.example.sooul.data.model.StoryModel
import com.example.sooul.data.model.Therapist
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface SoulApiService {

    @GET("therapists")
    suspend fun getTherapists(): List<Therapist>

    @POST("appointments")
    suspend fun createAppointmentOnServer(@Body appointment: Appointment): Appointment

    // YENİ: İnternetteki sunucudan günlük huzur notlarını/storyleri çeker
    @GET("stories/daily")
    suspend fun getDailyStories(): List<StoryModel>
}