package com.atakandalkiran.androidcountriesapp.data.api.dto

import com.google.gson.annotations.SerializedName

/**
 * REST Countries v5 response envelope: `{"data": {"objects": [...], "meta": {...}}}`.
 * Every field is nullable because Gson ignores Kotlin null-safety.
 */
data class CountriesResponseDto(
    @SerializedName("data") val data: CountriesDataDto?
)

data class CountriesDataDto(
    @SerializedName("objects") val objects: List<CountryDto>?,
    @SerializedName("meta") val meta: MetaDto?
)

data class MetaDto(
    @SerializedName("total") val total: Int?,
    @SerializedName("count") val count: Int?,
    @SerializedName("limit") val limit: Int?,
    @SerializedName("offset") val offset: Int?,
    @SerializedName("more") val more: Boolean?
)

data class CountryDto(
    @SerializedName("names") val names: NamesDto?,
    @SerializedName("codes") val codes: CodesDto?,
    @SerializedName("area") val area: AreaDto?,
    @SerializedName("borders") val borders: List<String>?,
    @SerializedName("capitals") val capitals: List<CapitalDto>?,
    @SerializedName("cars") val cars: CarsDto?,
    @SerializedName("continents") val continents: List<String>?,
    @SerializedName("demonyms") val demonyms: Map<String, DemonymDto>?,
    @SerializedName("flag") val flag: FlagDto?,
    @SerializedName("calling_codes") val callingCodes: List<String>?,
    @SerializedName("classification") val classification: ClassificationDto?,
    @SerializedName("landlocked") val landlocked: Boolean?,
    @SerializedName("links") val links: LinksDto?,
    @SerializedName("population") val population: Long?,
    @SerializedName("region") val region: String?,
    @SerializedName("subregion") val subregion: String?,
    @SerializedName("timezones") val timezones: List<String>?,
    @SerializedName("tlds") val tlds: List<String>?
)

data class NamesDto(
    @SerializedName("common") val common: String?,
    @SerializedName("official") val official: String?,
    @SerializedName("alternates") val alternates: List<String?>?,
    @SerializedName("native") val native: Map<String, LocalizedNameDto?>?,
    @SerializedName("translations") val translations: Map<String, LocalizedNameDto?>?
)

data class LocalizedNameDto(
    @SerializedName("common") val common: String?,
    @SerializedName("official") val official: String?
)

data class CodesDto(
    @SerializedName("alpha_2") val alpha2: String?,
    @SerializedName("alpha_3") val alpha3: String?
)

data class AreaDto(
    @SerializedName("kilometers") val kilometers: Double?
)

data class CapitalDto(
    @SerializedName("name") val name: String?
)

data class CarsDto(
    @SerializedName("driving_side") val drivingSide: String?,
    @SerializedName("signs") val signs: List<String>?
)

data class DemonymDto(
    @SerializedName("f") val f: String?,
    @SerializedName("m") val m: String?
)

data class FlagDto(
    @SerializedName("description") val description: String?,
    @SerializedName("url_png") val urlPng: String?,
    @SerializedName("url_svg") val urlSvg: String?
)

data class ClassificationDto(
    @SerializedName("sovereign") val sovereign: Boolean?,
    @SerializedName("un_member") val unMember: Boolean?
)

data class LinksDto(
    @SerializedName("google_maps") val googleMaps: String?
)
