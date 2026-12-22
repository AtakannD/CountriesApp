package com.atakandalkiran.androidcountriesapp.data.api

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Adds the REST Countries v5 API key to every request as a bearer token.
 */
class ApiKeyInterceptor(private val apiKey: String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .header("Authorization", "Bearer $apiKey")
            .build()
        return chain.proceed(request)
    }
}
