package com.example.sooul.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true) val localId: Int = 0,
    val userId: Long = 0,
    val therapistId: String,
    val therapistName: String,
    val date: String,
    val time: String,
    val format: String,
    val isSynced: Boolean = false
)
