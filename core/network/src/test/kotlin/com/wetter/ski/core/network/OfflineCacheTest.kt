package com.wetter.ski.core.network

import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.IOException
import java.util.concurrent.TimeUnit

/** The offline cache: saved answers without a connection, and on a connection that breaks off. */
class OfflineCacheTest {

    @get:Rule
    val folder = TemporaryFolder()

    private lateinit var server: MockWebServer
    private lateinit var client: OkHttpClient
    private var online = true

    @Before
    fun setUp() {
        server = MockWebServer().also { it.start() }
        client = OkHttpClient.Builder()
            .cache(Cache(folder.newFolder("http"), CACHE_BYTES))
            .readTimeout(1, TimeUnit.SECONDS)
            .addInterceptor(OfflineCacheInterceptor({ online }))
            .addNetworkInterceptor(CacheableResponseInterceptor(maxAgeSeconds = 0))
            .build()
    }

    @After
    fun tearDown() = server.shutdown()

    private fun get(path: String = "/ski-areas/4105"): Pair<Int, String> =
        client.newCall(Request.Builder().url(server.url(path)).build()).execute().use { it.code to it.body.string() }

    @Test
    fun `offline the stored answer is served even when the server forbade storing it`() {
        server.enqueue(MockResponse().setBody("fresh").setHeader("Cache-Control", "no-store"))
        assertEquals(200 to "fresh", get())

        online = false

        assertEquals(200 to "fresh", get())
        assertEquals(1, server.requestCount)
    }

    @Test
    fun `online a connection that breaks off falls back to the stored answer`() {
        server.enqueue(MockResponse().setBody("saved"))
        get()
        server.shutdown()

        assertEquals(200 to "saved", get())
    }

    @Test
    fun `online the server is asked again once the answer expired`() {
        server.enqueue(MockResponse().setBody("old"))
        server.enqueue(MockResponse().setBody("new"))
        get()

        assertEquals(200 to "new", get())
    }

    @Test
    fun `offline without a stored answer the network is still tried`() {
        online = false
        server.enqueue(MockResponse().setBody("reachable"))

        assertEquals(200 to "reachable", get())
    }

    @Test
    fun `a broken connection without a stored answer still fails`() {
        server.shutdown()

        val failure = runCatching { get("/never-loaded") }.exceptionOrNull()

        assertNotNull(failure)
        assertTrue(failure is IOException)
    }

    @Test
    fun `answers with their own lifetime keep it`() {
        server.enqueue(MockResponse().setBody("tile").setHeader("Cache-Control", "max-age=86400"))

        val control = client.newCall(Request.Builder().url(server.url("/tile")).build()).execute()
            .use { it.header("Cache-Control") }

        assertEquals("max-age=86400", control)
        assertNull(server.takeRequest().getHeader("Cache-Control"))
    }

    private companion object {
        const val CACHE_BYTES = 1024L * 1024
    }
}
