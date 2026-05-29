package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val carId: String,
    val carName: String,
    val carPrice: Double,
    val condition: String,
    val quantity: Int = 1,
    val commissionAmount: Double
)
