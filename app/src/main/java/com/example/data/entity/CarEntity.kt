package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cars")
data class CarEntity(
    @PrimaryKey val id: String,
    val name: String,
    val year: Int,
    val price: Double,
    val condition: String, // "NEW", "USED", "VINTAGE"
    val commissionRate: Double, // e.g. 0.025 for 2.5%
    val engine: String,
    val horsepower: Int,
    val transmission: String,
    val externalLink: String,
    val isFeatured: Boolean = false,
    val accentColorHex: String = "#0A0A0A" // Dark classy theme
)
