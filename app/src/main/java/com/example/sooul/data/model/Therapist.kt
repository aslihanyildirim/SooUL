package com.example.sooul.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "therapists")
data class Therapist(
    @PrimaryKey val id: String,
    val name: String,
    val specialty: String,
    val rating: Double,
    val imageUrl: String,
    val supportTips: String = "Günün Egzersizi: 4-7-8 Nefes Tekniğini uygula. Kendine nazik davran.",
    var isBooked: Boolean = false,
    var appointmentDate: String? = null,
    val availableHours: String = "09:00,10:00,11:00,14:00,15:00,16:00"
)