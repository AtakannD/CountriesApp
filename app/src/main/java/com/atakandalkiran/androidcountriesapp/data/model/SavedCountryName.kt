package com.atakandalkiran.androidcountriesapp.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A country the user saved, by common name. Kept apart from the catalog so it survives
 * when the downloaded data expires.
 */
@Entity(tableName = "saved_country_names")
data class SavedCountryName(
    @PrimaryKey @ColumnInfo("common_name") val commonName: String
)
