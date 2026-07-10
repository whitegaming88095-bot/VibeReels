package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val reelId: Int,
    val authorName: String,
    val commentText: String,
    val timestamp: Long = System.currentTimeMillis()
)
