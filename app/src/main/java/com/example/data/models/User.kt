package com.example.data.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.PropertyName

data class User(
    @get:PropertyName("uid") @set:PropertyName("uid") var uid: String = "",
    val username: String = "",
    val email: String = "",
    val phone: String = "",
    val profilePic: String = "",
    val referralCode: String = "",
    val referredBy: String? = null,
    val role: String = "USER", // "USER" or "ADMIN"
    val isBanned: Boolean = false,
    val createdAt: Timestamp = Timestamp.now()
)
