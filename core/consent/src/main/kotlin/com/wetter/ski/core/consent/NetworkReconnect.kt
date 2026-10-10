package com.wetter.ski.core.consent

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper

/**
 * wetter.com AA-5640: offline at the first start the CMP cannot load, so it is started again as soon as a
 * validated connection is back (`AppLifecycleListener` → `ConsentInitializer.reinitializeIfNot`).
 */
internal object NetworkReconnect {
    fun register(context: Context, manager: SkiConsentManager) {
        val connectivity = context.getSystemService(ConnectivityManager::class.java) ?: return
        val main = Handler(Looper.getMainLooper())
        runCatching {
            connectivity.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                    if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                    ) {
                        main.post { manager.onNetworkAvailable() }
                    }
                }
            })
        }
    }
}
