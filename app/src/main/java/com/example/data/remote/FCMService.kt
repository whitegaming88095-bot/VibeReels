package com.example.data.remote

import android.app.Service
import android.content.Intent
import android.os.IBinder

class FCMService : Service() {
    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}
