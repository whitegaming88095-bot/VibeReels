package com.example.data

import androidx.room.*
import com.example.data.models.CommentEntity
import com.example.data.models.ReelEntity
import com.example.data.models.WalletTransaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ReelDao {
    @Query("SELECT * FROM reels ORDER BY id ASC")
    fun getAllReels(): Flow<List<ReelEntity>>

    @Query("DELETE FROM reels WHERE authorName IN ('@ocean_breeze', '@neon_rider', '@forest_dweller', '@travel_maven', '@coder_vibe')")
    suspend fun deleteDefaultReels()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReel(reel: ReelEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReels(reels: List<ReelEntity>)

    @Update
    suspend fun updateReel(reel: ReelEntity)

    @Query("SELECT * FROM comments WHERE reelId = :reelId ORDER BY timestamp DESC")
    fun getCommentsForReel(reelId: Int): Flow<List<CommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommentEntity): Long

    @Query("DELETE FROM comments WHERE id = :commentId")
    suspend fun deleteComment(commentId: Int)

    // ==========================================
    // Wallet Persistent Ledger Transactions
    // ==========================================

    @Query("SELECT * FROM wallet_transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<WalletTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: WalletTransaction): Long

    @Update
    suspend fun updateTransaction(tx: WalletTransaction)

    @Query("SELECT SUM(amount) FROM wallet_transactions WHERE status = 'SUCCESS' OR status = 'APPROVED' OR status = 'PENDING'")
    fun getCoinSum(): Flow<Int?>
}
