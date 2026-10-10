package com.wetter.ski.core.network

/**
 * Connection settings for the wetter.com "matlocq" API (see `network/matlocq/index.ts` in the web app).
 * The app passes the ski app's own credentials and the base URL of its environment (dev: QA, store: production).
 */
data class MatlocqConfig(
    val baseUrl: String,
    val token: String,
    val applicationId: String,
    val timeoutMillis: Long = 5_000,
)
