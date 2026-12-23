package com.atakandalkiran.androidcountriesapp.data.model

import com.atakandalkiran.androidcountriesapp.testing.bareCountry
import com.atakandalkiran.androidcountriesapp.testing.country
import org.junit.Assert.assertEquals
import org.junit.Test

/** The display values derived from the stored fields. */
class CountryInfosTest {

    @Test
    fun formatsAvailableValues() {
        val country = country("Peru")

        assertEquals("100.5", country.countryArea)
        assertEquals("Peru-ish", country.countryDemonyms)
        assertEquals("1234", country.countryPopulation)
        assertEquals("Peru Region", country.countryRegion)
        assertEquals("Peru Subregion", country.countrySubregion)
        assertEquals("True", country.isIndependent)
        assertEquals("False", country.isLandlocked)
        assertEquals("True", country.isUnMember)
        assertEquals("+1", country.telefonDomain)
        assertEquals("Right", country.trafficSide)
    }

    @Test
    fun explainsMissingValues() {
        val country = bareCountry("Nowhere")

        assertEquals(CountryInfos.NO_AREA_MSG, country.countryArea)
        assertEquals(CountryInfos.NO_DEMONYMS_MSG, country.countryDemonyms)
        assertEquals(CountryInfos.NO_REGION_MSG, country.countryRegion)
        assertEquals(CountryInfos.NO_SUBREGION_MSG, country.countrySubregion)
        assertEquals(CountryInfos.NO_IDD_MSG, country.telefonDomain)
        assertEquals(CountryInfos.NO_TRAFFIC_SIDE_MSG, country.trafficSide)
        assertEquals("", country.flagPng)
    }
}
