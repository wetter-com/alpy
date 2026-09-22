package com.wetter.ski.core.network

import java.util.concurrent.TimeUnit
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** Retrofit + interceptor wiring against a MockWebServer, mirroring `network/matlocq/index.ts`. */
class MatlocqApiTest {

    private lateinit var server: MockWebServer
    private lateinit var api: MatlocqApi

    @Before
    fun setUp() {
        server = MockWebServer().also { it.start() }
        val config = MatlocqConfig(
            baseUrl = server.url("/web-app/v2/").toString(),
            token = "test-token",
            applicationId = "test-app-id",
        )
        val client = OkHttpClient.Builder()
            .connectTimeout(config.timeoutMillis, TimeUnit.MILLISECONDS)
            .addInterceptor(MatlocqHeadersInterceptor(config) { "de-AT" })
            .build()
        api = Retrofit.Builder()
            .baseUrl(config.baseUrl)
            .client(client)
            .addConverterFactory(matlocqJson.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(MatlocqApi::class.java)
    }

    @After
    fun tearDown() = server.shutdown()

    @Test
    fun `sends the same headers as the web app`() = runBlocking {
        server.enqueue(MockResponse().setBody(Fixtures.json("ski_area_4105")))

        val skiArea = api.getSkiArea("4105")

        val request = server.takeRequest()
        assertEquals("/web-app/v2/ski-areas/4105", request.path)
        assertEquals("test-token", request.getHeader("token"))
        assertEquals("test-app-id", request.getHeader("X-Application-ID"))
        assertEquals("de-AT", request.getHeader("Accept-Language"))
        assertEquals("4105", skiArea.id)
    }

    @Test
    fun `list query joins array params with commas`() = runBlocking {
        server.enqueue(MockResponse().setBody(Fixtures.json("ski_areas_page_1")))

        api.getSkiAreas(
            limit = 14,
            offset = 28,
            sortType = "slopes",
            sortDirection = "desc",
            reviews = listOf("families", "snow").joinToString(","),
            seasonMonths = listOf(12, 1).joinToString(","),
            status = "open",
        )

        val url = server.takeRequest().requestUrl!!
        assertEquals("/web-app/v2/ski-areas/", url.encodedPath)
        assertEquals("14", url.queryParameter("limit"))
        assertEquals("28", url.queryParameter("offset"))
        assertEquals("families,snow", url.queryParameter("reviews"))
        assertEquals("12,1", url.queryParameter("seasonMonths"))
        assertEquals("open", url.queryParameter("status"))
    }
}
