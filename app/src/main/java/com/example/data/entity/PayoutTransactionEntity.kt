package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payout_transactions")
data class PayoutTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val gateway: String, // "JazzCash", "EasyPaisa", "IBAN_Card", "Payoneer", "PayPal", "Crypto"
    val targetAccount: String, // e.g. Phone, email, IBAN or BTC address
    val status: String = "PENDING", // "PENDING", "APPROVED", "COMPLETED"
    val timestamp: Long = System.currentTimeMillis()
)
