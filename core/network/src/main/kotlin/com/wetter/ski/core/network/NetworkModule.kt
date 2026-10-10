package com.wetter.ski.core.network

import com.wetter.ski.core.common.LocaleMap
import com.wetter.ski.core.host.SkiHostConfigProvider
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/** Qualifier for extra OkHttp interceptors the host or a build flavor may contribute (e.g. fixtures). */
val MATLOCQ_EXTRA_INTERCEPTORS = named("matlocqExtraInterceptors")

val matlocqJson: Json = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    coerceInputValues = true
    isLenient = true
}

fun networkModule(config: MatlocqConfig, debugLogging: Boolean = false): Module = module {
    single { config }
    single { matlocqJson }

    single<OkHttpClient> {
        val hostConfig = get<SkiHostConfigProvider>()
        val builder = OkHttpClient.Builder()
            .connectTimeout(config.timeoutMillis, TimeUnit.MILLISECONDS)
            .readTimeout(config.timeoutMillis, TimeUnit.MILLISECONDS)
            .addInterceptor(
                MatlocqHeadersInterceptor(config) {
                    LocaleMap.acceptLanguageFor(hostConfig.config.value.country)
                },
            )
        getOrNull<List<okhttp3.Interceptor>>(MATLOCQ_EXTRA_INTERCEPTORS)?.forEach { builder.addInterceptor(it) }
        if (debugLogging) {
            builder.addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        }
        builder.build()
    }

    single<Retrofit> {
        Retrofit.Builder()
            .baseUrl(config.baseUrl)
            .client(get())
            .addConverterFactory(get<Json>().asConverterFactory("application/json".toMediaType()))
            .build()
    }

    single<MatlocqApi> { get<Retrofit>().create(MatlocqApi::class.java) }
}
