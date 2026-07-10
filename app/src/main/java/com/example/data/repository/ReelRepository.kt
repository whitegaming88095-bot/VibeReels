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
        val currentReels = allReels.first()
        if (currentReels.isEmpty()) {
            val defaults = listOf(
                ReelEntity(
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                    thumbnailUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=500",
                    authorName = "@ocean_breeze",
                    authorAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150",
                    caption = "Catching the golden sunset breeze! 🌅 Infinite visual loops for a relaxing night. #ocean #sunset #aesthetic #vibes",
                    audioName = "Lofi Ocean Waves - @ocean_breeze",
                    likesCount = 1240,
                    isLiked = false,
                    isBookmarked = false,
                    followersCount = 42300,
                    followingCount = 180,
                    authorBio = "Chasing horizons and recording acoustic waves. Ocean lover. 🌊"
                ),
                ReelEntity(
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
                    thumbnailUrl = "https://images.unsplash.com/photo-1486916856992-e4db22c8df33?w=500",
                    authorName = "@neon_rider",
                    authorAvatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
                    caption = "Late night cruise in the cyberpunk city. 🌃 The lights are hypnotic tonight! #neon #synthwave #citylights #outrun",
                    audioName = "Cyberpunk Resonance - @neon_rider",
                    likesCount = 980,
                    isLiked = false,
                    isBookmarked = false,
                    followersCount = 18400,
                    followingCount = 450,
                    authorBio = "Outrun composer & pixel stylist. Exploring neon alleyways. 👾"
                ),
                ReelEntity(
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
                    thumbnailUrl = "https://images.unsplash.com/photo-1502082553048-f009c37129b9?w=500",
                    authorName = "@forest_dweller",
                    authorAvatar = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=150",
                    caption = "Lost in the whispering forest trees. 🌲 Breathe in, breathe out. Nature is the best therapy. #camping #woods #meditation #outdoors",
                    audioName = "Forest Whispers - @forest_dweller",
                    likesCount = 3125,
                    isLiked = false,
                    isBookmarked = false,
                    followersCount = 89000,
                    followingCount = 12,
                    authorBio = "Living off-grid. Documenting the beauty of wilderness. 🌲🏕️"
                ),
                ReelEntity(
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4",
                    thumbnailUrl = "https://images.unsplash.com/photo-1511739001486-6bfe10ce785f?w=500",
                    authorName = "@travel_maven",
                    authorAvatar = "https://images.unsplash.com/photo-1527980965255-d3b416303d12?w=150",
                    caption = "Parisian mornings are painted in gold. ✨ Counting down the days until my next flight! #wanderlust #paris #travelblogger",
                    audioName = "Paris Cafe Accordion - @travel_maven",
                    likesCount = 5210,
                    isLiked = false,
                    isBookmarked = false,
                    followersCount = 152000,
                    followingCount = 890,
                    authorBio = "Full-time traveler, part-time writer. Checking off cities one coffee at a time. ☕✈️"
                ),
                ReelEntity(
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4",
                    thumbnailUrl = "https://images.unsplash.com/photo-1461749280684-dccba630e2f6?w=500",
                    authorName = "@coder_vibe",
                    authorAvatar = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?w=150",
                    caption = "Turning premium coffee into clean code. ☕💻 What awesome things are you building tonight? #developer #tech #codinglife #setup",
                    audioName = "Lo-Fi Code Compilation - @coder_vibe",
                    likesCount = 8740,
                    isLiked = false,
                    isBookmarked = false,
                    followersCount = 210000,
                    followingCount = 240,
                    authorBio = "Software Architect. Sharing coding setups, lo-fi beats, and tips. 💻✨"
                )
            )
            reelDao.insertReels(defaults)

            // Let's add some starter comments for the first reel to make it look active
            reelDao.insertComment(CommentEntity(reelId = 1, authorName = "@chill_vibes", commentText = "This sunset is absolutely stunning! 🌅"))
            reelDao.insertComment(CommentEntity(reelId = 1, authorName = "@beach_bum", commentText = "What a beautiful lofi soundtrack!"))
            reelDao.insertComment(CommentEntity(reelId = 1, authorName = "@wanderer", commentText = "Adding this to my travel bucket list ASAP."))
            
            // Starter comments for reel 2
            reelDao.insertComment(CommentEntity(reelId = 2, authorName = "@retro_girl", commentText = "Classic synthwave vibes! 👾"))
            reelDao.insertComment(CommentEntity(reelId = 2, authorName = "@pixel_art", commentText = "Unbelievable cyberpunk mood. Love it."))
        }
    }
}
