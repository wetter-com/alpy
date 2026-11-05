package com.wetter.ski.demo.host

import android.annotation.SuppressLint
import com.braze.push.BrazeFirebaseMessagingService

/**
 * The app's Firebase Cloud Messaging entry point. Braze is the only push provider: it registers through the Firebase
 * installation and handles the messages (wetter.com: `MessagingServiceFirebase`). Braze ignores everything while
 * messaging is not allowed.
 */
// no onNewToken: since Braze 43 the registration goes through the Firebase installation, not the token callback
@SuppressLint("MissingFirebaseInstanceTokenRefresh")
class AlpyMessagingService : BrazeFirebaseMessagingService()
