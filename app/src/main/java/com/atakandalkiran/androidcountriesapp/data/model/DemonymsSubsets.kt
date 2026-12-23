package com.atakandalkiran.androidcountriesapp.data.model

import androidx.room.ColumnInfo

data class DemonymsSubsets(
    @ColumnInfo("country_demonyms_female") val f: String?,
    @ColumnInfo("country_demonyms_male") val m: String?
)