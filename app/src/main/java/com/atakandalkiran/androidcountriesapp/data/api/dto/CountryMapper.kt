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
 * Maps a REST Countries v5 object onto the app's existing [CountryInfos] model,
 * which is also the Room entity.
 * Returns null for objects without a common name, since that is the Room primary key.
 */
fun CountryDto.toCountryInfos(): CountryInfos? {
    val commonName = names?.common?.takeIf { it.isNotBlank() } ?: return null
    val eng = demonyms?.get("eng")
    val callingCode = callingCodes?.firstOrNull()

    return CountryInfos(
        area = area?.kilometers ?: -1.0,
        borders = borders,
        capital = capitals?.mapNotNull { it.name },
        car = cars?.let { Car(side = it.drivingSide, signs = it.signs.orEmpty()) },
        cca2 = codes?.alpha2,
        continents = continents.orEmpty(),
        demonyms = eng?.let { Demonyms(DemonymsSubsets(f = it.f, m = it.m)) },
        flags = Flags(alt = flag?.description, png = flag?.urlPng, svg = flag?.urlSvg),
        idd = callingCode?.let {
            Idd(root = if (it.startsWith("+")) it else "+$it", suffixes = callingCodes)
        },
        independent = classification?.sovereign ?: false,
        landlocked = landlocked ?: false,
        maps = Maps(googleMaps = links?.googleMaps),
        name = Name(common = commonName, official = names.official ?: commonName),
        population = (population ?: 0L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
        region = region,
        subregion = subregion,
        timezones = timezones.orEmpty(),
        tld = tlds.orEmpty(),
        unMember = classification?.unMember ?: false,
        searchTerms = names.searchTerms()
    )
}

/** Other names a user may type: alternates, native names and translations. */
private fun NamesDto.searchTerms(): String {
    val localized = native?.values.orEmpty() + translations?.values.orEmpty()
    return (alternates.orEmpty() + localized.flatMap { listOf(it?.common, it?.official) })
        .filterNot { it.isNullOrBlank() || it == common || it == official }
        .distinct()
        .joinToString("|")
}
