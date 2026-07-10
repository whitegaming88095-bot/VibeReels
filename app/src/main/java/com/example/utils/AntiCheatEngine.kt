package com.example.utils

import android.os.SystemClock

object AntiCheatEngine {
    private val videoWatchProgress = mutableMapOf<String, Long>()
    private var lastRewardDisbursementTime: Long = 0L
    private const val MINIMUM_WATCH_DURATION_MS = 10_000L // 10s minimum watch time
    private const val RATE_LIMIT_COOLDOWN_MS = 12_000L // System-wide cooldown

    fun recordStartWatch(videoId: String) {
        videoWatchProgress[videoId] = SystemClock.elapsedRealtime()
    }

    fun validateWatchSession(videoId: String): Boolean {
        val startTime = videoWatchProgress[videoId] ?: return false
        val totalElapsedTime = SystemClock.elapsedRealtime() - startTime
        val currentSysTime = SystemClock.elapsedRealtime()

        // Structural verification tests
        val isDurationValid = totalElapsedTime >= MINIMUM_WATCH_DURATION_MS
        val isRateLimitRespected = (currentSysTime - lastRewardDisbursementTime) >= RATE_LIMIT_COOLDOWN_MS

        if (isDurationValid && isRateLimitRespected) {
            lastRewardDisbursementTime = currentSysTime
            videoWatchProgress.remove(videoId) // Consume token
            return true
        }
        return false
    }
}
