package com.example.sooul.data.remote

import com.example.sooul.data.remote.dto.AppointmentResponseDto
import com.example.sooul.data.remote.dto.CreateAppointmentDto
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface SupabaseRestApi {

    @POST("auth/v1/signup")
    suspend fun signUp(
        @Header("apikey") apiKey: String,
        @Body body: JsonObject
    ): Response<JsonObject>

    @POST("auth/v1/token")
    suspend fun signIn(
        @Header("apikey") apiKey: String,
        @Query("grant_type") grantType: String = "password",
        @Body body: JsonObject
    ): Response<JsonObject>


    @POST("auth/v1/token")
    suspend fun refreshToken(
        @Header("apikey") apiKey: String,
        @Query("grant_type") grantType: String = "refresh_token",
        @Body body: JsonObject
    ): Response<JsonObject>

    @GET("rest/v1/profiles")
    suspend fun getProfile(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("id") idFilter: String,
        @Query("select") select: String = "*"
    ): Response<JsonArray>

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/profiles")
    suspend fun updateProfile(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("id") idFilter: String,
        @Body body: JsonObject
    ): Response<JsonArray>

    @Headers("Prefer: resolution=merge-duplicates,return=representation")
    @POST("rest/v1/profiles")
    suspend fun upsertProfile(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("on_conflict") conflict: String = "id",
        @Body body: JsonObject
    ): Response<JsonArray>

    @GET("rest/v1/therapists")
    suspend fun getTherapists(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("select") select: String = "*",
        @Query("is_active") activeFilter: String = "eq.true",
        @Query("order") order: String = "name.asc"
    ): Response<JsonArray>

    @GET("rest/v1/support_tips")
    suspend fun getSupportTips(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "sort_order.asc"
    ): Response<JsonArray>

    @GET("rest/v1/daily_stories")
    suspend fun getDailyStories(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "sort_order.asc"
    ): Response<JsonArray>

    @GET("rest/v1/appointments")
    suspend fun getAppointments(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("user_id") userFilter: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "appointment_date.asc,appointment_time.asc"
    ): Response<JsonArray>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/appointments")
    suspend fun createAppointment(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Body body: JsonObject
    ): Response<JsonArray>

    @Headers("Content-Type: application/json", "Prefer: return=representation")
    @POST("rest/v1/appointments")
    suspend fun createAppointmentDto(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Body body: CreateAppointmentDto
    ): Response<List<AppointmentResponseDto>>

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/appointments")
    suspend fun updateAppointment(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("id") idFilter: String,
        @Query("user_id") userFilter: String,
        @Body body: JsonObject
    ): Response<JsonArray>

    @DELETE("rest/v1/appointments")
    suspend fun deleteAppointment(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("id") idFilter: String,
        @Query("user_id") userFilter: String
    ): Response<Unit>

    @GET("rest/v1/mood_entries")
    suspend fun getMoodEntries(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("user_id") userFilter: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "entry_date.asc"
    ): Response<JsonArray>

    @Headers("Prefer: resolution=merge-duplicates,return=representation")
    @POST("rest/v1/mood_entries")
    suspend fun upsertMoodEntry(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("on_conflict") conflict: String = "user_id,entry_date",
        @Body body: JsonObject
    ): Response<JsonArray>

    @POST("rest/v1/user_login_events")
    suspend fun createLoginEvent(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Body body: JsonObject
    ): Response<Unit>

    @GET("rest/v1/journal_entries")
    suspend fun getJournalEntries(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("user_id") userFilter: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): Response<JsonArray>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/journal_entries")
    suspend fun createJournalEntry(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Body body: JsonObject
    ): Response<JsonArray>

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/journal_entries")
    suspend fun updateJournalEntry(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("id") idFilter: String,
        @Query("user_id") userFilter: String,
        @Body body: JsonObject
    ): Response<JsonArray>

    @DELETE("rest/v1/journal_entries")
    suspend fun deleteJournalEntry(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("id") idFilter: String,
        @Query("user_id") userFilter: String
    ): Response<Unit>
}
