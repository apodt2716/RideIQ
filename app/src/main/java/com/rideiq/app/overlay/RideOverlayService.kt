package com.rideiq.app.overlay

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log

class RideOverlayService : Service() {

    private lateinit var overlayManager: OverlayManager

    override fun onCreate() {
        super.onCreate()
        overlayManager = OverlayManager(applicationContext)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (overlayManager.canDrawOverlays()) {
            overlayManager.showOverlay()
        } else {
            Log.w(TAG, "SYSTEM_ALERT_WINDOW permission is not granted")
            stopSelf()
        }

        return START_STICKY
    }

    override fun onDestroy() {
        overlayManager.hideOverlay()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val TAG = "RideOverlayService"
    }
}
