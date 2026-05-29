package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerName: String,
    val customerEmail: String,
    val carIds: String, // Comma separated list of carIDs
    val totalAmount: Double,
    val preBookingDeposit: Double, // The booking deposit paid (e.g. $500/car)
    val paymentGatewayUsed: String, // "JazzCash", "EasyPaisa", "Paypal", "Payoneer", "Crypto", etc.
    val status: String = "UNDER_REVIEW", // "UNDER_REVIEW", "DOCUMENTS_MATCHED", "CREDIT_CHECKED", "PREPARING_DELIVERY", "COMPLETED"
    val timestamp: Long = System.currentTimeMillis(),
    val totalCommissionEarned: Double
)
