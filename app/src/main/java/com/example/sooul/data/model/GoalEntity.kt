package com.example.sooul.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val goalType: String,
    val targetValue: Int,
    val currentValue: Int = 0,
    val startDate: String,
    val endDate: String = "",
    val isCompleted: Boolean = false,
    val syncStatus: String = "PENDING"
)

