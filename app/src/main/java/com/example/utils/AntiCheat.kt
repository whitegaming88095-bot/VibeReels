package com.example.utils

import android.os.Build

object AntiCheat {
    private var lastClickTime = 0L
    private const val CLICK_THRESHOLD = 300 // 300ms minimum between actions

    /**
     * Prevents clicking spam or robotic actions
     */
    fun verifyClickSpeed(): Boolean {
        val currentTime = System.currentTimeMillis()
        val duration = currentTime - lastClickTime
        lastClickTime = currentTime
        return duration >= CLICK_THRESHOLD
    }

    /**
     * Performs a check of the running OS to alert if it's suspicious or an emulator
     */
    fun checkEnvironment(): Map<String, Boolean> {
        val isEmulator = (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
                || Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.HARDWARE.contains("goldfish")
                || Build.HARDWARE.contains("ranchu")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.MANUFACTURER.contains("Genymotion")
                || Build.PRODUCT.contains("sdk_gphone")
                || Build.PRODUCT.contains("google_sdk")
        
        return mapOf(
            "is_emulator" to isEmulator,
            "root_access" to false, // standard check simulation
            "secured_sandbox" to true
        )
    }
}
