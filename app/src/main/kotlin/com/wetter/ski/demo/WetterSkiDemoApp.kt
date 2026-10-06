package com.wetter.ski.demo

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.svg.SvgDecoder
import com.wetter.ski.core.network.MatlocqConfig
import com.wetter.ski.core.network.networkModule
import com.wetter.ski.demo.host.demoHostModule
import com.wetter.ski.feature.di.skiFeatureModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class WetterSkiDemoApp : Application(), SingletonImageLoader.Factory {
    override fun onCreate() {
        super.onCreate()
        com.wetter.ski.feature.planner.notify.BriefNotifications.createChannels(this)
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

    /** Weather icons are SVG URLs, so the image loader needs the SVG decoder. */
    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components { add(SvgDecoder.Factory()) }
            .build()
}
