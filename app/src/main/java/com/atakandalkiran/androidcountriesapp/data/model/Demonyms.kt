package com.atakandalkiran.androidcountriesapp.data.model

import androidx.room.Embedded

data class Demonyms(
    @Embedded val eng: DemonymsSubsets?
)