package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wallet_transactions")
data class WalletTransaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Int, // Positive for earnings/purchases, negative for tipping/withdrawals
    val type: String, // "EARN", "SPEND", "PURCHASE", "WITHDRAW"
    val description: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "SUCCESS", // "SUCCESS", "PENDING", "APPROVED", "REJECTED"
    val recipientName: String? = null, // Who received the tip, or bank account details
    val transactionHash: String = "" // Generated check hash
)
