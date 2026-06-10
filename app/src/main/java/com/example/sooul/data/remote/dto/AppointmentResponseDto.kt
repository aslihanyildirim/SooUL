package com.example.sooul.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AppointmentResponseDto(
    @SerializedName("id") val id: String,
    @SerializedName("user_id") val userId: String,
    @SerializedName("therapist_id") val therapistId: String,
    @SerializedName("therapist_name") val therapistName: String,
    @SerializedName("appointment_date") val appointmentDate: String,
    @SerializedName("appointment_time") val appointmentTime: String,
    @SerializedName("format") val format: String,
    @SerializedName("status") val status: String
)

