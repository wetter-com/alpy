package com.wetter.ski.core.network

/** Connection settings for the wetter.com "matlocq" API (see `network/matlocq/index.ts` in the web app). */
data class MatlocqConfig(
    val baseUrl: String,
    val token: String,
    val applicationId: String,
    val timeoutMillis: Long = 5_000,
) {
    companion object {
        fun fromBuildConfig() = MatlocqConfig(
            baseUrl = BuildConfig.MATLOCQ_BASE_URL,
            token = BuildConfig.MATLOCQ_TOKEN,
            applicationId = BuildConfig.MATLOCQ_APP_ID,
        )
    }
}
