package com.rideiq.app.overlay

data class OverlayUiState(
    val appName: String = "RideIQ",
    val rideScore: String = "8.5",
    val fare: String = "\u20B9250",
    val distance: String = "8.4 km",
    val earningsPerKm: String = "\u20B929.7/km",
    val verdict: String = "\u2705 Good Ride",
)
