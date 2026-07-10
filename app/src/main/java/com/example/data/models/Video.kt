package com.example.data.models

import com.google.firebase.Timestamp

data class Video(
    val id: String = "",
    val uploaderId: String = "",
    val videoUrl: String = "",
    val thumbnailUrl: String = "",
    val caption: String = "",
    val viewsCount: Long = 0,
    val likesCount: Long = 0,
    val commentsCount: Long = 0,
    val timestamp: Timestamp = Timestamp.now()
)
