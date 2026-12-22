package com.atakandalkiran.androidcountriesapp.data.api.dto

import com.atakandalkiran.androidcountriesapp.data.model.Car
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.data.model.Demonyms
import com.atakandalkiran.androidcountriesapp.data.model.DemonymsSubsets
import com.atakandalkiran.androidcountriesapp.data.model.Flags
import com.atakandalkiran.androidcountriesapp.data.model.Idd
import com.atakandalkiran.androidcountriesapp.data.model.Maps
import com.atakandalkiran.androidcountriesapp.data.model.Name

/**
 * Maps a hosted country onto the Room entity. Returns null without a common name,
 * since that is the Room primary key. [CountryInfos.isFavorite] is left false: favorites
 * are local state, merged in by the DAO when the catalog is replaced.
 */
fun HostedCountryDto.toCountryInfos(): CountryInfos? {
    val commonName = name?.common?.takeIf { it.isNotBlank() } ?: return null
    val codes = callingCodes.orEmpty().filter { it.isNotBlank() }

    return CountryInfos(
        area = areaKm2 ?: -1.0,
        borders = borders,
        capital = capitals,
        car = car?.let { Car(side = it.side, signs = it.signs.orEmpty()) },
        cca2 = cca2,
        continents = continents.orEmpty(),
        demonyms = demonym?.let { Demonyms(DemonymsSubsets(f = it.f, m = it.m)) },
        flags = Flags(alt = flag?.alt, png = flag?.png, svg = flag?.svg),
        idd = codes.firstOrNull()?.let { Idd(root = it, suffixes = codes) },
        independent = independent ?: false,
        landlocked = landlocked ?: false,
        maps = Maps(googleMaps = googleMaps),
        name = Name(common = commonName, official = name.official ?: commonName),
        population = (population ?: 0L).coerceIn(0L, Int.MAX_VALUE.toLong()).toInt(),
        region = region,
        subregion = subregion,
        timezones = timezones.orEmpty(),
        tld = tlds.orEmpty(),
        unMember = unMember ?: false,
        searchTerms = altNames.orEmpty().filter { it.isNotBlank() }.joinToString(SEARCH_TERMS_SEPARATOR)
    )
}

private const val SEARCH_TERMS_SEPARATOR = "|"
