package com.atakandalkiran.androidcountriesapp.data.api.dto

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Checks the v5 -> CountryInfos mapping against a real (trimmed) v5 response. */
class CountryMapperTest {

    private val json = """
        {"data":{"objects":[{
          "names":{"common":"Canada","official":"Canada","alternates":["CA"],"native":{"fra":{"common":"Canada","official":"Canada"}},"translations":{"tur":{"common":"Kanada","official":"Kanada"}}},
          "codes":{"alpha_2":"CA","alpha_3":"CAN"},
          "capitals":[{"name":"Ottawa","coordinates":{"lat":45.42,"lng":-75.7}}],
          "flag":{"description":"Red maple leaf","url_png":"https://flags.restcountries.com/v5/w640/ca.png","url_svg":"https://flags.restcountries.com/v5/svg/ca.svg"},
          "region":"Americas","subregion":"North America",
          "area":{"kilometers":9984670,"miles":3855101.1},
          "borders":["USA"],"calling_codes":["1"],
          "cars":{"driving_side":"right","signs":["CDN"]},
          "classification":{"sovereign":true,"un_member":true},
          "continents":["North America"],
          "demonyms":{"eng":{"f":"Canadian","m":"Canadian"},"fra":{"f":"Canadienne","m":"Canadien"}},
          "landlocked":false,
          "links":{"google_maps":"https://goo.gl/maps/jmEVLugreeqiZXxbA"},
          "population":41859936,
          "timezones":["UTC-08:00","UTC-03:30"],"tlds":[".ca"]
        },{"names":{"official":"Nameless"}}],
        "meta":{"total":2,"count":2,"limit":100,"offset":0,"more":false}}}
    """.trimIndent()

    @Test
    fun mapsV5ObjectToCountryInfos() {
        val response = Gson().fromJson(json, CountriesResponseDto::class.java)
        val objects = response.data!!.objects!!
        val canada = objects[0].toCountryInfos()!!

        assertEquals("Canada", canada.name.common)
        assertEquals("CA", canada.cca2)
        assertEquals(listOf("Ottawa"), canada.capital)
        assertEquals("https://flags.restcountries.com/v5/w640/ca.png", canada.flagPng)
        assertEquals(9984670.0, canada.area, 0.0)
        assertEquals("+1", canada.telefonDomain)
        assertEquals("Right", canada.trafficSide)
        assertEquals("Canadian", canada.countryDemonyms)
        assertEquals(41859936, canada.population)
        assertTrue(canada.independent)
        assertTrue(canada.unMember)
        assertEquals(listOf(".ca"), canada.tld)
        assertEquals("CA|Kanada", canada.searchTerms)
        assertEquals(false, response.data.meta!!.more)

        // Objects without a common name (the Room primary key) are skipped.
        assertNull(objects[1].toCountryInfos())
    }

    @Test
    fun missingBlocksFallBackToDefaults() {
        val country = map("""{"names":{"common":"Nowhere"}}""")!!

        assertEquals("Nowhere", country.name.official)
        assertEquals(-1.0, country.area, 0.0)
        assertEquals(0, country.population)
        assertEquals(emptyList<String>(), country.continents)
        assertEquals("", country.flagPng)
        assertEquals("", country.searchTerms)
        assertNull(country.idd)
        assertNull(country.capital)
    }

    @Test
    fun blankNameIsSkipped() = assertNull(map("""{"names":{"common":"  "}}"""))

    @Test
    fun callingCodeKeepsAnExistingPlus() {
        assertEquals("+90", map("""{"names":{"common":"A"},"calling_codes":["+90"]}""")!!.telefonDomain)
    }

    @Test
    fun populationIsCappedAtIntMax() {
        val country = map("""{"names":{"common":"A"},"population":9000000000}""")!!
        assertEquals(Int.MAX_VALUE, country.population)
    }

    @Test
    fun searchTermsSkipNullsDuplicatesAndTheMainNames() {
        val country = map(
            """{"names":{"common":"A","official":"AA","alternates":["B",null,"","A","B"],
               "translations":{"x":null,"y":{"common":"C","official":"AA"}}}}"""
        )!!
        assertEquals("B|C", country.searchTerms)
    }

    private fun map(json: String) = Gson().fromJson(json, CountryDto::class.java).toCountryInfos()
}
