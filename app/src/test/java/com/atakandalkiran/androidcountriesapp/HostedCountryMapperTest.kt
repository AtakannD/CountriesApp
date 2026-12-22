package com.atakandalkiran.androidcountriesapp

import com.atakandalkiran.androidcountriesapp.data.api.dto.CountriesDocumentDto
import com.atakandalkiran.androidcountriesapp.data.api.dto.toCountryInfos
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Checks countries.json (tools/countries-data, schema 1) -> Room entity mapping. */
class HostedCountryMapperTest {

    private val json = """
        {"schemaVersion":1,"generatedAt":"2026-12-21T00:00:00.000Z","count":3,"countries":[
          {"name":{"common":"Canada","official":"Canada"},
           "altNames":["Kanada","Canadá"],
           "cca2":"CA","cca3":"CAN","capitals":["Ottawa"],
           "region":"Americas","subregion":"North America","continents":["North America"],
           "population":41859936,"areaKm2":9984670,"borders":["USA"],
           "landlocked":false,"independent":true,"unMember":true,
           "demonym":{"f":"Canadian","m":"Canadian"},
           "flag":{"png":"https://flags.example/ca.png","svg":"https://flags.example/ca.svg","alt":"Maple leaf"},
           "callingCodes":["+1"],"car":{"side":"right","signs":["CDN"]},
           "googleMaps":"https://goo.gl/maps/x","timezones":["UTC-08:00"],"tlds":[".ca"],
           "someFutureField":{"ignored":true}},
          {"name":{"common":"Bouvet Island"},"areaKm2":null,"population":0},
          {"name":{"official":"Nameless"}}
        ]}
    """.trimIndent()

    private val document = Gson().fromJson(json, CountriesDocumentDto::class.java)

    @Test
    fun mapsHostedCountryToCountryInfos() {
        val canada = document.countries!![0].toCountryInfos()!!

        assertEquals(1, document.schemaVersion)
        assertEquals("Canada", canada.name.common)
        assertEquals("CA", canada.cca2)
        assertEquals(listOf("Ottawa"), canada.capital)
        assertEquals("https://flags.example/ca.png", canada.flagPng)
        assertEquals(9984670.0, canada.area, 0.0)
        assertEquals("+1", canada.telefonDomain)
        assertEquals("Right", canada.trafficSide)
        assertEquals("Canadian", canada.countryDemonyms)
        assertEquals(41859936, canada.population)
        assertTrue(canada.independent)
        assertTrue(canada.unMember)
        assertEquals(listOf(".ca"), canada.tld)
        assertEquals("Kanada|Canadá", canada.searchTerms)
        // Saved state is local; the hosted file never sets it.
        assertFalse(canada.isFavorite)
    }

    @Test
    fun sparseCountryUsesFallbacks() {
        val bouvet = document.countries!![1].toCountryInfos()!!

        assertEquals("Bouvet Island", bouvet.name.official)
        assertEquals(CountryInfosMessages.NO_AREA, bouvet.countryArea)
        assertNull(bouvet.idd)
        assertNull(bouvet.car)
        assertEquals("", bouvet.searchTerms)
    }

    @Test
    fun skipsCountryWithoutCommonName() {
        // The common name is the Room primary key.
        assertNull(document.countries!![2].toCountryInfos())
    }

    private object CountryInfosMessages {
        const val NO_AREA = "There is no information about area."
    }
}
