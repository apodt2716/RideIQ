package com.rideiq.app.accessibility

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent

class RideAccessibilityService : AccessibilityService() {

    private var lastActivePackage: String? = null

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || !event.isTrackedPackageChangeEvent()) return

        val activePackage = event.packageName?.toString() ?: return
        if (activePackage == lastActivePackage) return

        lastActivePackage = activePackage

        if (activePackage in MONITORED_PACKAGES) {
            Log.i(TAG, "Monitored driver app became active: $activePackage")
        }
    }

    override fun onInterrupt() {
        Log.d(TAG, "RideIQ accessibility service interrupted")
    }

    private fun AccessibilityEvent.isTrackedPackageChangeEvent(): Boolean {
        return eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ||
            eventType == AccessibilityEvent.TYPE_WINDOWS_CHANGED
    }

    companion object {
        private const val TAG = "RideAccessibility"

        private val MONITORED_PACKAGES = setOf(
            "com.ubercab.driver",
            "com.olacabs.driver",
            "com.rapido.captain",
        )
    }
}
