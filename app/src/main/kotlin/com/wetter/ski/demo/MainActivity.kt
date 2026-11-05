package com.wetter.ski.demo

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.navigation.compose.rememberNavController
import com.wetter.ski.core.host.ConsentProvider
import com.wetter.ski.feature.planner.navigation.AlpyLink
import com.wetter.ski.feature.planner.navigation.PlannerApp
import com.wetter.ski.feature.planner.notify.BriefNotifications
import org.koin.core.context.GlobalContext

class MainActivity : ComponentActivity() {
    private var deepLink by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // a tapped notification is applied once: not again after rotation, process death or a launch from Recents
        val fromHistory = intent?.flags?.and(Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0
        if (savedInstanceState == null && !fromHistory) deepLink = takeDeepLink(intent)
        if (BuildConfig.DEBUG && intent?.getBooleanExtra("noBlur", false) == true) {
            com.wetter.ski.feature.planner.designsystem.GlassConfig.blurEnabled = false
        }
        setContent {
            PlannerApp(rememberNavController(), deepLink, onDeepLinkHandled = { deepLink = null })
        }
    }

    override fun onStart() {
        super.onStart()
        // like the wetter.com app's ConsentLifecycleObserver: back in the foreground, check whether consent is due
        // again
        GlobalContext.get().get<ConsentProvider>().refresh()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        takeDeepLink(intent)?.let { deepLink = it }
    }

    /** A tapped brief notification or widget (extra), or an alpy:// link (Braze push or in-app message). */
    private fun takeDeepLink(intent: Intent?): String? = intent?.run {
        getStringExtra(BriefNotifications.EXTRA_DESTINATION)?.also { removeExtra(BriefNotifications.EXTRA_DESTINATION) }
            ?: data?.takeIf { it.scheme == AlpyLink.SCHEME }?.toString()?.also { data = null }
    }
}
