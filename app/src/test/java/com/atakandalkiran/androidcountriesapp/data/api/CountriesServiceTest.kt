package com.atakandalkiran.androidcountriesapp.data.api

import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.junit4.MockWebServerRule
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** The real Retrofit service and interceptor against a local HTTP server. */
class CountriesServiceTest {

    @get:Rule
    val serverRule = MockWebServerRule()
    private val server get() = serverRule.server

    private val service by lazy {
        Retrofit.Builder()
            .baseUrl(server.url("/countries/"))
            .addConverterFactory(GsonConverterFactory.create())
            .client(OkHttpClient.Builder().addInterceptor(ApiKeyInterceptor("secret")).build())
            .build()
            .create(CountriesService::class.java)
    }

    @Test
    fun requestsAPageWithTheApiKey() = runTest {
        server.enqueue(MockResponse(body = "{}"))

        service.getCountries(offset = 100)

        val request = server.takeRequest()
        assertEquals("GET", request.method)
        // No slash after v5: real API keys get a 404 with one.
        assertEquals("/countries/v5", request.url.encodedPath)
        assertEquals("100", request.url.queryParameter("limit"))
        assertEquals("100", request.url.queryParameter("offset"))
        assertEquals("leaders", request.url.queryParameter("response_fields_omit"))
        assertEquals("Bearer secret", request.headers["Authorization"])
    }

    @Test
    fun parsesTheResponseEnvelope() = runTest {
        server.enqueue(
            MockResponse(
                body = """{"data":{"objects":[{"names":{"common":"Peru"},"population":34000000}],
                    "meta":{"total":250,"count":1,"limit":1,"offset":0,"more":true}}}"""
            )
        )

        val data = service.getCountries().body()!!.data!!

        assertEquals("Peru", data.objects!!.single().names!!.common)
        assertEquals(34_000_000L, data.objects.single().population)
        assertEquals(250, data.meta!!.total)
        assertEquals(true, data.meta.more)
    }

    @Test
    fun httpErrorIsReturnedNotThrown() = runTest {
        server.enqueue(MockResponse(code = 401))

        val response = service.getCountries()

        assertFalse(response.isSuccessful)
        assertEquals(401, response.code())
    }
}
