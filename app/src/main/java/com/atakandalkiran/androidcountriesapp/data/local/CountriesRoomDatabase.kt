package com.atakandalkiran.androidcountriesapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.atakandalkiran.androidcountriesapp.data.model.Converters
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.data.model.SearchHistoryModel

@Database(
    entities = [CountryInfos::class, SearchHistoryModel::class],
    version = 2,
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
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                return instance
            }
        }
    }
}
