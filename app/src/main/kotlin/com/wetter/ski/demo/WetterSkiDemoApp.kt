package com.wetter.ski.demo

import android.app.Application
import com.wetter.ski.core.network.MatlocqConfig
import com.wetter.ski.core.network.networkModule
import com.wetter.ski.demo.host.demoHostModule
import com.wetter.ski.feature.di.skiFeatureModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class WetterSkiDemoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@WetterSkiDemoApp)
            modules(
                demoHostModule,
                flavorModule,
                networkModule(MatlocqConfig.fromBuildConfig(), debugLogging = BuildConfig.DEBUG),
                skiFeatureModule,
            )
        }
    }
}
