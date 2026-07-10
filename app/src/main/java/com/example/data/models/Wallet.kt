package com.example.data.models

import com.google.firebase.Timestamp

data class Wallet(
    val userId: String = "",
    val coinBalance: Long = 0,
    val dailyEarning: Long = 0,
    val lastRewardTimestamp: Timestamp = Timestamp.now()
)
