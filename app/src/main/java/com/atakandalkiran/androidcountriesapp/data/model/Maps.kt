package com.atakandalkiran.androidcountriesapp.data.model

import androidx.room.ColumnInfo

data class Maps(
    @ColumnInfo("country_maps") val googleMaps: String?,
)