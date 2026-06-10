package com.example.sooul.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "support_tips")
data class SupportTip(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val body: String,
    val durationMinutes: Int,
    val sortOrder: Int
)
