package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "test_drives")
data class TestDriveEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val carId: String,
    val carName: String,
    val clientName: String,
    val clientPhone: String,
    val dateTime: String, // String ISO or custom format, e.g., "YYYY-MM-DD HH:MM"
    val notes: String = "",
    val status: String = "SCHEDULED" // "SCHEDULED", "COMPLETED", "CANCELLED"
)
