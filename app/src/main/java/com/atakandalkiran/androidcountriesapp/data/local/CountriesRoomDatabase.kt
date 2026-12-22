package com.atakandalkiran.androidcountriesapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.atakandalkiran.androidcountriesapp.data.model.CatalogState
import com.atakandalkiran.androidcountriesapp.data.model.Converters
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.data.model.SavedCountryName
import com.atakandalkiran.androidcountriesapp.data.model.SearchHistoryModel

@Database(
    entities = [
        CountryInfos::class,
        SearchHistoryModel::class,
        SavedCountryName::class,
        CatalogState::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class CountriesRoomDatabase : RoomDatabase() {

    abstract fun countriesDao(): CountriesDao

    companion object {
        /**
         * v1 stored only the countries the user saved; v2 stores the whole catalog and marks
         * saved ones with is_favorite. Every v1 row was a saved country, so flag them all.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE country_storage_table " +
                        "ADD COLUMN country_search_terms TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL("UPDATE country_storage_table SET is_favorite = 1")
            }
        }

        /**
         * v3 keeps saved names in their own table, so they survive catalog expiry, and records
         * when the catalog was downloaded. Existing rows have no download time and so count
         * as expired: the next refresh replaces them.
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS saved_country_names " +
                        "(common_name TEXT NOT NULL, PRIMARY KEY(common_name))"
                )
                db.execSQL(
                    "INSERT INTO saved_country_names SELECT country_common_names " +
                        "FROM country_storage_table WHERE is_favorite = 1"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS catalog_state " +
                        "(id INTEGER NOT NULL, fetched_at INTEGER NOT NULL, PRIMARY KEY(id))"
                )
            }
        }

        @Volatile
        private var INSTANCE: CountriesRoomDatabase? = null

        fun getDatabase(context: Context): CountriesRoomDatabase {
            val tempInstance = INSTANCE
            if (tempInstance != null) {
                return tempInstance
            }
            synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CountriesRoomDatabase::class.java,
                    "_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                INSTANCE = instance
                return instance
            }
        }
    }
}
