package com.example.data.repository

import com.example.data.ReelDao
import com.example.data.models.ReelEntity
import com.example.data.models.WalletTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class AdminRepository(
    private val reelDao: ReelDao,
    private val walletRepository: WalletRepository
) {

    val allReels: Flow<List<ReelEntity>> = reelDao.getAllReels()
    val allTransactions: Flow<List<WalletTransaction>> = walletRepository.transactionHistory

    suspend fun flagReel(reel: ReelEntity, isFlagged: Boolean) {
        val updated = reel.copy(isFlagged = isFlagged)
        reelDao.updateReel(updated)
    }

    suspend fun approveWithdrawal(transactionId: Int): Boolean {
        return walletRepository.updateTransactionStatus(transactionId, "APPROVED")
    }

    suspend fun rejectWithdrawal(transactionId: Int): Boolean {
        val all = walletRepository.transactionHistory.first()
        val tx = all.find { it.id == transactionId } ?: return false
        
        if (tx.status == "PENDING") {
            // Update status to REJECTED. Since REJECTED is not in getCoinSum, the coins are automatically refunded.
            walletRepository.updateTransactionStatus(transactionId, "REJECTED")
            return true
        }
        return false
    }
}
