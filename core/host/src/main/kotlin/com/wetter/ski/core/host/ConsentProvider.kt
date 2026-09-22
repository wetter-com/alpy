package com.wetter.ski.core.host

import kotlinx.coroutines.flow.StateFlow

/**
 * Replacement for the `consentStatus` bridge event. The host app owns the CMP (Usercentrics);
 * the ski feature only needs to know whether analytics may be fired.
 */
interface ConsentProvider {
    val hasFullConsent: StateFlow<Boolean>
}
