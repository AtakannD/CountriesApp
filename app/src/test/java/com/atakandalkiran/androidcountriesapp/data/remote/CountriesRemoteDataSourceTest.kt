package com.atakandalkiran.androidcountriesapp.data.remote

import com.atakandalkiran.androidcountriesapp.data.Result
import com.atakandalkiran.androidcountriesapp.data.api.CountriesService
import com.atakandalkiran.androidcountriesapp.data.api.dto.CountriesResponseDto
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.testing.FakeCountriesService
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class CountriesRemoteDataSourceTest {

    @Test
    fun followsPagesUntilTheLastOne() = runTest {
        val service = FakeCountriesService()

        val countries = CountriesRemoteDataSource(service).fetchCountries().names()

        assertEquals(List(250) { "Country $it" }, countries)
        assertEquals(listOf(0, 100, 200), service.offsets)
    }

    @Test
    fun oneFailedPageFailsTheWholeDownload() = runTest {
        val service = FakeCountriesService().apply { failAtOffset = 200 }
        assertEquals("offline", CountriesRemoteDataSource(service).fetchCountries().error())
    }

    @Test
    fun httpErrorIsAFailure() = runTest {
        val source = source { Response.error(401, "".toResponseBody()) }
        assertTrue(source.fetchCountries().error()!!.startsWith("401"))
    }

    @Test
    fun missingDataAndEmptyCatalogAreFailures() = runTest {
        assertEquals("Response has no data", source { page("{}") }.fetchCountries().error())
        assertEquals(
            "Response has no countries",
            source { page("""{"data":{"objects":[],"meta":{"more":false}}}""") }.fetchCountries().error()
        )
    }

    @Test
    fun emptyPageThatPromisesMoreDoesNotLoop() = runTest {
        val source = source { page("""{"data":{"objects":[],"meta":{"more":true}}}""") }
        assertEquals("Empty page at offset 0", source.fetchCountries().error())
    }

    @Test
    fun givesUpWhenThePagesNeverEnd() = runTest {
        var requests = 0
        val source = source {
            requests++
            page("""{"data":{"objects":[{"names":{"common":"A"}}],"meta":{"more":true}}}""")
        }
        assertEquals("More than 10 pages", source.fetchCountries().error())
        assertEquals(10, requests)
    }

    @Test
    fun withoutMoreFlagTheTotalDecides() = runTest {
        val source = source { offset ->
            page("""{"data":{"objects":[{"names":{"common":"C$offset"}}],"meta":{"total":3}}}""")
        }
        assertEquals(listOf("C0", "C1", "C2"), source.fetchCountries().names())
    }

    @Test
    fun withoutMetaAShortPageIsTheLast() = runTest {
        val source = source { page("""{"data":{"objects":[{"names":{"common":"A"}}]}}""") }
        assertEquals(listOf("A"), source.fetchCountries().names())
    }

    @Test
    fun dropsNamelessAndDuplicateCountries() = runTest {
        val source = source {
            page(
                """{"data":{"objects":[{"names":{"common":"A"}},{"names":{}},{"names":{"common":"A"}}],
                   "meta":{"more":false}}}"""
            )
        }
        assertEquals(listOf("A"), source.fetchCountries().names())
    }

    @Test
    fun cancellationIsNotReportedAsAFailure() = runTest {
        val service = FakeCountriesService().apply { gate = CompletableDeferred() }
        val download = async { CountriesRemoteDataSource(service).fetchCountries() }
        runCurrent()

        download.cancel()

        val thrown = runCatching { download.await() }.exceptionOrNull()
        assertTrue(thrown is CancellationException)
    }

    @Test(expected = CancellationException::class)
    fun cancellationThrownByTheServiceIsRethrown() = runTest {
        source { throw CancellationException("cancelled") }.fetchCountries()
    }

    private fun source(respond: (offset: Int) -> Response<CountriesResponseDto>) =
        CountriesRemoteDataSource(object : CountriesService {
            override suspend fun getCountries(limit: Int, offset: Int, omitFields: String) = respond(offset)
        })

    private fun page(json: String): Response<CountriesResponseDto> =
        Response.success(Gson().fromJson(json, CountriesResponseDto::class.java))

    private fun Result<List<CountryInfos>>.names() =
        (this as Result.Success).data.map { it.name.common }

    private fun Result<*>.error() = (this as Result.Failure).exception.message
}
