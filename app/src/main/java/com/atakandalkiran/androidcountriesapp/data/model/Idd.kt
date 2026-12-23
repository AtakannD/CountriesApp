package com.atakandalkiran.androidcountriesapp.data.model

import androidx.room.ColumnInfo

data class Idd(
    @ColumnInfo("country_phone_domains") val root: String?,
    @ColumnInfo("country_internet_domains") val suffixes: List<String?>?
)