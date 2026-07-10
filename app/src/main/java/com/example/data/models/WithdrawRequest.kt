package com.example.data.models

import com.google.firebase.Timestamp

data class WithdrawRequest(
    val id: String = "",
    val userId: String = "",
    val amountCoins: Long = 0,
    val payoutMethod: String = "", // "UPI", "BANK", "PAYTM"
    val paymentDetails: Map<String, String> = emptyMap(),
    val status: String = "PENDING", // "PENDING", "APPROVED", "REJECTED"
    val timestamp: Timestamp = Timestamp.now()
)
