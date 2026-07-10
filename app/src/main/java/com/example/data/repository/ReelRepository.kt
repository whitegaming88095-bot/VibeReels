package com.example.data.repository

import com.example.data.ReelDao
import com.example.data.models.CommentEntity
import com.example.data.models.ReelEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class ReelRepository(private val reelDao: ReelDao) {

    val allReels: Flow<List<ReelEntity>> = reelDao.getAllReels()

    fun getCommentsForReel(reelId: Int): Flow<List<CommentEntity>> = reelDao.getCommentsForReel(reelId)

    suspend fun insertReel(reel: ReelEntity) {
        reelDao.insertReel(reel)
    }

    suspend fun updateReel(reel: ReelEntity) {
        reelDao.updateReel(reel)
    }

    suspend fun insertComment(comment: CommentEntity) {
        reelDao.insertComment(comment)
    }

    suspend fun deleteComment(commentId: Int) {
        reelDao.deleteComment(commentId)
    }

    suspend fun checkAndPopulateDefaultReels() {
        // Active clean-up: delete the default pre-populated reels so the user starts with an empty feed,
        // displaying only newly uploaded reels.
        reelDao.deleteDefaultReels()
    }
}
