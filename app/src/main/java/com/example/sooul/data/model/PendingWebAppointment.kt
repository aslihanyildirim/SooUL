package com.example.sooul.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pending_web_appointments")
data class PendingWebAppointment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userUuid: String,
    val therapistUuid: String,
    val therapistName: String,
    val date: String,
    val time: String,
    val format: String,
    val createdAt: Long = System.currentTimeMillis()
)
