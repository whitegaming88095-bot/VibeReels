package com.example.data.models

import com.google.firebase.Timestamp

data class Transaction(
    val id: String = "",
    val userId: String = "",
    val amountCoins: Long = 0,
    val type: String = "", // "REWARD", "REFERRAL", "WITHDRAWAL"
    val status: String = "COMPLETED", // "PENDING", "APPROVED", "REJECTED"
    val timestamp: Timestamp = Timestamp.now()
)
