package com.atakandalkiran.androidcountriesapp.data.model

import androidx.room.ColumnInfo

data class Car(
    @ColumnInfo("country_traffic_side") val side: String?,
    @ColumnInfo("country_traffic_code") val signs: List<String?>
)