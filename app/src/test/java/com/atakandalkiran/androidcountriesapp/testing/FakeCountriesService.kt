package com.atakandalkiran.androidcountriesapp.testing

import com.atakandalkiran.androidcountriesapp.data.api.CountriesService
import com.atakandalkiran.androidcountriesapp.data.api.dto.CountriesResponseDto
import com.google.gson.Gson
import kotlinx.coroutines.CompletableDeferred
import retrofit2.Response
import java.io.IOException

/** Serves "Country 0" to "Country 249" in pages, like the real API does. */
class FakeCountriesService : CountriesService {
    val offsets = mutableListOf<Int>()
    var failAtOffset: Int? = null
    var total = 250

    /** When set, requests wait until it completes. */
    var gate: CompletableDeferred<Unit>? = null

    override suspend fun getCountries(limit: Int, offset: Int, omitFields: String): Response<CountriesResponseDto> {
        offsets += offset
        gate?.await()
        if (offset == failAtOffset) throw IOException("offline")
        val end = minOf(offset + limit, total)
        val objects = (offset until end).joinToString(",") { """{"names":{"common":"Country $it"}}""" }
        val json = """{"data":{"objects":[$objects],"meta":{"total":$total,"more":${end < total}}}}"""
        return Response.success(Gson().fromJson(json, CountriesResponseDto::class.java))
    }
}
