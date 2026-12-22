package com.atakandalkiran.androidcountriesapp.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Single row recording when the catalog was downloaded (epoch milliseconds). */
@Entity(tableName = "catalog_state")
data class CatalogState(
    @PrimaryKey val id: Int = 0,
    @ColumnInfo("fetched_at") val fetchedAt: Long
)
