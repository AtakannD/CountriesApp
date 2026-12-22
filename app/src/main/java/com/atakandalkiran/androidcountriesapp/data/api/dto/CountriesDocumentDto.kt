package com.atakandalkiran.androidcountriesapp.data.api.dto

import com.google.gson.annotations.SerializedName

/**
 * The single countries.json published to GitHub Pages by tools/countries-data.
 * The schema is documented in tools/countries-data/README.md.
 * Every field is nullable because Gson ignores Kotlin null-safety.
 */
data class CountriesDocumentDto(
    @SerializedName("schemaVersion") val schemaVersion: Int?,
    @SerializedName("generatedAt") val generatedAt: String?,
    @SerializedName("countries") val countries: List<HostedCountryDto>?
) {
    companion object {
        /** The newest schema this app version understands. */
        const val SUPPORTED_SCHEMA_VERSION = 1
    }
}

data class HostedCountryDto(
    @SerializedName("name") val name: HostedNameDto?,
    @SerializedName("altNames") val altNames: List<String>?,
    @SerializedName("cca2") val cca2: String?,
    @SerializedName("capitals") val capitals: List<String>?,
    @SerializedName("region") val region: String?,
    @SerializedName("subregion") val subregion: String?,
    @SerializedName("continents") val continents: List<String>?,
    @SerializedName("population") val population: Long?,
    @SerializedName("areaKm2") val areaKm2: Double?,
    @SerializedName("borders") val borders: List<String>?,
    @SerializedName("landlocked") val landlocked: Boolean?,
    @SerializedName("independent") val independent: Boolean?,
    @SerializedName("unMember") val unMember: Boolean?,
    @SerializedName("demonym") val demonym: HostedDemonymDto?,
    @SerializedName("flag") val flag: HostedFlagDto?,
    @SerializedName("callingCodes") val callingCodes: List<String>?,
    @SerializedName("car") val car: HostedCarDto?,
    @SerializedName("googleMaps") val googleMaps: String?,
    @SerializedName("timezones") val timezones: List<String>?,
    @SerializedName("tlds") val tlds: List<String>?
)

data class HostedNameDto(
    @SerializedName("common") val common: String?,
    @SerializedName("official") val official: String?
)

data class HostedDemonymDto(
    @SerializedName("f") val f: String?,
    @SerializedName("m") val m: String?
)

data class HostedFlagDto(
    @SerializedName("png") val png: String?,
    @SerializedName("svg") val svg: String?,
    @SerializedName("alt") val alt: String?
)

data class HostedCarDto(
    @SerializedName("side") val side: String?,
    @SerializedName("signs") val signs: List<String>?
)
