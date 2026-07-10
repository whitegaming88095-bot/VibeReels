package com.example.data.models

data class UserModel(
    val username: String = "@vibe_explorer",
    val avatarUrl: String = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=200",
    val bio: String = "Digital Nomad | Cyberpunk Wanderer 🌆 SF / Tokyo",
    val coinBalance: Int = 150, // Starts with some coins
    val isLoggedIn: Boolean = false,
    val phoneNumber: String = "",
    val isAdmin: Boolean = false // Toggle for accessing the secret Admin moderation view
)
