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
import com.wetter.ski.feature.planner.navigation.PlannerApp
import com.wetter.ski.feature.planner.notify.BriefNotifications

class MainActivity : ComponentActivity() {
    private var deepLink by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        deepLink = intent?.getStringExtra(BriefNotifications.EXTRA_DESTINATION)
        if (BuildConfig.DEBUG && intent?.getBooleanExtra("noBlur", false) == true) {
            com.wetter.ski.feature.planner.designsystem.GlassConfig.blurEnabled = false
        }
        setContent {
            PlannerApp(rememberNavController(), deepLink, onDeepLinkHandled = { deepLink = null })
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        deepLink = intent.getStringExtra(BriefNotifications.EXTRA_DESTINATION)
    }
}
