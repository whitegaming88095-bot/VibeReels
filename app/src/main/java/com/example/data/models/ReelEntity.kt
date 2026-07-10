package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reels")
data class ReelEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val videoUrl: String,
    val thumbnailUrl: String,
    val authorName: String,
    val authorAvatar: String,
    val caption: String,
    val audioName: String,
    val likesCount: Int,
    val isLiked: Boolean = false,
    val isBookmarked: Boolean = false,
    val followersCount: Int = 12500,
    val followingCount: Int = 340,
    val authorBio: String = "Creating amazing visual contents. Visual artist & world explorer. 🌍✨",
    val isFlagged: Boolean = false
)
