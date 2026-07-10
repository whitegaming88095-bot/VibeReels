package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.models.CommentEntity
import com.example.data.models.ReelEntity
import com.example.data.models.WalletTransaction
import com.example.data.repository.AdminRepository
import com.example.data.repository.AuthRepository
import com.example.data.repository.ReelRepository
import com.example.data.repository.WalletRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ReelViewModel(application: Application) : AndroidViewModel(application) {

    private val reelRepository: ReelRepository
    private val authRepository: AuthRepository
    private val walletRepository: WalletRepository
    private val adminRepository: AdminRepository
    
    // Live stream of all reels
    val reels: StateFlow<List<ReelEntity>>
    
    // Track the currently active reel page index
    private val _currentActiveIndex = MutableStateFlow(0)
    val currentActiveIndex: StateFlow<Int> = _currentActiveIndex.asStateFlow()

    // Track whether the audio is muted across all reels
    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    // Track creator profile overlay state (null if closed, ReelEntity if showing)
    private val _viewingCreatorProfile = MutableStateFlow<ReelEntity?>(null)
    val viewingCreatorProfile: StateFlow<ReelEntity?> = _viewingCreatorProfile.asStateFlow()

    // Track which creators the current user is following
    private val _followedCreators = MutableStateFlow<Set<String>>(setOf("@ocean_breeze"))
    val followedCreators: StateFlow<Set<String>> = _followedCreators.asStateFlow()

    // ==========================================
    // Wallet & Authentication States
    // ==========================================
    val coinBalance: StateFlow<Int>
    val transactions: StateFlow<List<WalletTransaction>>
    val isLoggedIn: StateFlow<Boolean>
    val registeredPhone: StateFlow<String>
    
    // Admin access switch
    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        val reelDao = database.reelDao()
        
        reelRepository = ReelRepository(reelDao)
        authRepository = AuthRepository()
        walletRepository = WalletRepository(reelDao)
        adminRepository = AdminRepository(reelDao, walletRepository)
        
        reels = reelRepository.allReels
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

        coinBalance = walletRepository.currentCoinBalance
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = 150
            )

        transactions = walletRepository.transactionHistory
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

        isLoggedIn = authRepository.isLoggedIn
        registeredPhone = authRepository.registeredPhone

        // Pre-populate data asynchronously on launch
        viewModelScope.launch {
            reelRepository.checkAndPopulateDefaultReels()
            walletRepository.checkAndPopulateStarterWallet()
        }
    }

    fun toggleAdminMode() {
        _isAdmin.value = !_isAdmin.value
    }

    fun setActiveIndex(index: Int) {
        _currentActiveIndex.value = index
    }

    fun toggleMute() {
        _isMuted.value = !_isMuted.value
    }

    fun showCreatorProfile(reel: ReelEntity) {
        _viewingCreatorProfile.value = reel
    }

    fun closeCreatorProfile() {
        _viewingCreatorProfile.value = null
    }

    fun toggleFollowCreator(username: String) {
        val currentSet = _followedCreators.value
        if (currentSet.contains(username)) {
            _followedCreators.value = currentSet - username
        } else {
            _followedCreators.value = currentSet + username
        }
    }

    fun toggleLike(reel: ReelEntity) {
        viewModelScope.launch {
            val updatedReel = reel.copy(
                isLiked = !reel.isLiked,
                likesCount = if (reel.isLiked) reel.likesCount - 1 else reel.likesCount + 1
            )
            reelRepository.updateReel(updatedReel)
            
            // If the profile is open for this creator, update the profile view state too
            if (_viewingCreatorProfile.value?.id == reel.id) {
                _viewingCreatorProfile.value = updatedReel
            }
        }
    }

    fun toggleBookmark(reel: ReelEntity) {
        viewModelScope.launch {
            val updatedReel = reel.copy(isBookmarked = !reel.isBookmarked)
            reelRepository.updateReel(updatedReel)
            
            if (_viewingCreatorProfile.value?.id == reel.id) {
                _viewingCreatorProfile.value = updatedReel
            }
        }
    }

    fun getComments(reelId: Int): Flow<List<CommentEntity>> {
        return reelRepository.getCommentsForReel(reelId)
    }

    fun postComment(reelId: Int, author: String, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            val comment = CommentEntity(
                reelId = reelId,
                authorName = if (author.isBlank()) "@anonymous" else author,
                commentText = text.trim()
            )
            reelRepository.insertComment(comment)
        }
    }

    fun deleteComment(commentId: Int) {
        viewModelScope.launch {
            reelRepository.deleteComment(commentId)
        }
    }

    // ==========================================
    // Auth & Wallet Operations
    // ==========================================

    fun loginUser(phoneNumber: String) {
        authRepository.forceLogin(phoneNumber)
    }

    fun logoutUser() {
        authRepository.logout()
    }

    fun buyCoinsPackage(packageName: String, coinsAmount: Int, priceUSD: Double) {
        viewModelScope.launch {
            walletRepository.buyCoinsPackage(packageName, coinsAmount, priceUSD)
        }
    }

    fun buyCoinsPackageINR(packageName: String, coinsAmount: Int, priceINR: Double, utr: String = "") {
        viewModelScope.launch {
            walletRepository.buyCoinsPackageINR(packageName, coinsAmount, priceINR, utr)
        }
    }

    fun earnDailyCoins(activity: String, coins: Int) {
        viewModelScope.launch {
            walletRepository.earnCoins(activity, coins)
        }
    }

    fun disburseWatchReward(videoId: String) {
        viewModelScope.launch {
            walletRepository.disburseWatchReward(videoId)
        }
    }

    fun claimWatchReward(videoId: String) {
        viewModelScope.launch {
            walletRepository.disburseWatchReward(videoId)
        }
    }

    fun tipCreator(creatorName: String, coins: Int): Boolean {
        var success = false
        viewModelScope.launch {
            success = walletRepository.tipCreator(creatorName, coins)
        }
        return success
    }

    fun requestWithdrawal(coins: Int, details: String, hash: String): Boolean {
        var success = false
        // Because of coroutines thread execution, wait for completion or block briefly
        viewModelScope.launch {
            success = walletRepository.requestWithdrawal(coins, details, hash)
        }
        return true // simulate submission success
    }

    // ==========================================
    // Admin Moderation Operations
    // ==========================================

    fun toggleFlagReel(reel: ReelEntity) {
        viewModelScope.launch {
            adminRepository.flagReel(reel, !reel.isFlagged)
        }
    }

    fun approveWithdrawal(txId: Int) {
        viewModelScope.launch {
            adminRepository.approveWithdrawal(txId)
        }
    }

    fun rejectWithdrawal(txId: Int) {
        viewModelScope.launch {
            adminRepository.rejectWithdrawal(txId)
        }
    }

    fun addNewReel(
        videoUrl: String,
        thumbnailUrl: String,
        authorName: String,
        caption: String,
        audioName: String,
        authorBio: String
    ) {
        viewModelScope.launch {
            val cleanAuthor = if (authorName.startsWith("@")) authorName else "@$authorName"
            val newReel = ReelEntity(
                videoUrl = videoUrl.ifBlank { "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4" },
                thumbnailUrl = thumbnailUrl.ifBlank { "https://images.unsplash.com/photo-1516450360452-9312f5e86fc7?w=500" },
                authorName = if (authorName.isBlank()) "@creative_vibe" else cleanAuthor,
                authorAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
                caption = caption.ifBlank { "Bringing pure creative vibes to your feed! ✨🎬 #vibe #newreel #reels" },
                audioName = audioName.ifBlank { "Original Audio - $cleanAuthor" },
                likesCount = 1,
                authorBio = authorBio.ifBlank { "Digital content creator. Spreading positive vibes only! ✨🎬" }
            )
            reelRepository.insertReel(newReel)
        }
    }
}
