package com.wetter.ski.demo.host

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import com.wetter.ski.core.host.LocateResult
import com.wetter.ski.core.host.LocationProvider
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/**
 * The user's location for "ski areas near you": precise when the user allowed it (fused with GPS), otherwise
 * approximate (network). The screen asks for the permission; without either the result is
 * [LocateResult.PermissionDenied].
 */
class AndroidLocationProvider(private val context: Context) : LocationProvider {

    override suspend fun locate(): LocateResult {
        val precise = isGranted(Manifest.permission.ACCESS_FINE_LOCATION)
        val granted = precise || isGranted(Manifest.permission.ACCESS_COARSE_LOCATION)
        return if (granted) locateWithPermission(precise) else LocateResult.PermissionDenied
    }

    private fun isGranted(permission: String) =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission") // checked in locate()
    private suspend fun locateWithPermission(precise: Boolean): LocateResult {
        val manager = context.getSystemService(LocationManager::class.java)
        // fused (Android 12+) combines network, Wi-Fi and GPS and is coarsened for the approximate permission;
        // GPS only with the precise one
        val fused = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) LocationManager.FUSED_PROVIDER else null
        val gps = LocationManager.GPS_PROVIDER.takeIf { precise }
        val provider = listOfNotNull(fused, gps, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
            .firstOrNull { manager.isProviderEnabled(it) }
            ?: return LocateResult.Error()
        // without a quick fix (indoors, emulator) the last known location is good enough for "near you"
        val location = withTimeoutOrNull(FIX_TIMEOUT_MILLIS) { current(manager, provider) }
            ?: manager.getLastKnownLocation(provider)
        return location?.let { LocateResult.Success(it.latitude, it.longitude) } ?: LocateResult.Error()
    }

    @SuppressLint("MissingPermission")
    private suspend fun current(manager: LocationManager, provider: String): Location? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        return suspendCancellableCoroutine { continuation ->
            val cancel = CancellationSignal()
            continuation.invokeOnCancellation { cancel.cancel() }
            manager.getCurrentLocation(
                provider,
                cancel,
                ContextCompat.getMainExecutor(context)
            ) { continuation.resume(it) }
        }
    }

    private companion object {
        const val FIX_TIMEOUT_MILLIS = 8_000L
    }
}
