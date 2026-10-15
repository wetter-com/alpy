package com.wetter.ski.demo.host

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import com.wetter.ski.core.host.NetworkStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Online while the default network reaches the internet (validated), as the wetter.com app's connectivity monitor. */
class AndroidNetworkStatus(context: Context) : NetworkStatus {
    private val connectivity = context.getSystemService(ConnectivityManager::class.java)

    // without any network there is no callback until one appears: the start state has to say so
    private val state = MutableStateFlow(
        connectivity == null ||
            connectivity.getNetworkCapabilities(connectivity.activeNetwork)?.reachesInternet() == true,
    )

    override val online: StateFlow<Boolean> = state.asStateFlow()

    init {
        runCatching {
            connectivity?.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                    state.value = capabilities.reachesInternet()
                }

                override fun onLost(network: Network) {
                    state.value = false
                }
            })
        }
    }

    private fun NetworkCapabilities.reachesInternet() =
        hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}
