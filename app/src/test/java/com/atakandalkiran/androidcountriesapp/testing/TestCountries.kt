package com.atakandalkiran.androidcountriesapp.testing

import com.atakandalkiran.androidcountriesapp.data.model.Car
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.data.model.Demonyms
import com.atakandalkiran.androidcountriesapp.data.model.DemonymsSubsets
import com.atakandalkiran.androidcountriesapp.data.model.Flags
import com.atakandalkiran.androidcountriesapp.data.model.Idd
import com.atakandalkiran.androidcountriesapp.data.model.Maps
import com.atakandalkiran.androidcountriesapp.data.model.Name

fun country(
    name: String,
    official: String = "Republic of $name",
    continents: List<String> = listOf("Europe"),
    searchTerms: String = "",
    isFavorite: Boolean = false
) = CountryInfos(
    area = 100.5,
    borders = listOf("AAA", "BBB"),
    capital = listOf("$name City"),
    car = Car(side = "right", signs = listOf("X")),
    cca2 = "XX",
    continents = continents,
    demonyms = Demonyms(DemonymsSubsets(f = "$name-ish", m = "$name-ish")),
    flags = Flags(alt = null, png = null, svg = null),
    idd = Idd(root = "+1", suffixes = listOf("1")),
    independent = true,
    landlocked = false,
    maps = Maps(googleMaps = null),
    name = Name(common = name, official = official),
    population = 1234,
    region = "$name Region",
    subregion = "$name Subregion",
    timezones = listOf("UTC", "UTC+01:00"),
    tld = listOf(".xx"),
    unMember = true,
    searchTerms = searchTerms,
    isFavorite = isFavorite
)

/** The same country with every optional field missing. */
fun bareCountry(name: String) = country(name).copy(
    area = -1.0,
    borders = null,
    capital = null,
    car = null,
    demonyms = null,
    idd = null,
    region = null,
    subregion = null
)
