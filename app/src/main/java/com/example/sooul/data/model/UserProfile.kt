package com.example.sooul.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val userId: Long,
    val fullName: String = "",
    val phone: String = "",
    val birthDate: String = "",
    val emergencyContact: String = "",
    val notes: String = ""
)
