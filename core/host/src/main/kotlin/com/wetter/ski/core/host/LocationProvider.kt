package com.wetter.ski.core.host

/** Replacement for the `geolocateUser` / `setUserLocation` bridge round trip. */
interface LocationProvider {
    suspend fun locate(): LocateResult
}

sealed interface LocateResult {
    data class Success(val lat: Double, val lng: Double) : LocateResult
    data object PermissionDenied : LocateResult
    data class Error(val cause: Throwable? = null) : LocateResult
}
