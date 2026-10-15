package com.wetter.ski.core.host

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Whether the device has a working internet connection (the wetter.com app has its own connectivity monitor).
 * Without one, the ski screens show the data saved on the device.
 */
interface NetworkStatus {
    val online: StateFlow<Boolean>

    /** For previews, tests and hosts without a monitor. */
    object AlwaysOnline : NetworkStatus {
        override val online: StateFlow<Boolean> = MutableStateFlow(true)
    }
}
