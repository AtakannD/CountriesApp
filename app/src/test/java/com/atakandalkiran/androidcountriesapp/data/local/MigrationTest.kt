package com.atakandalkiran.androidcountriesapp.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Opens databases of earlier app versions. Room compares the migrated schema with the entities
 * and throws if they differ, so opening the database is part of the test.
 */
@RunWith(AndroidJUnit4::class)
class MigrationTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private var database: CountriesRoomDatabase? = null

    @After
    fun close() {
        database?.close()
        context.deleteDatabase(NAME)
    }

    @Test
    fun version1RowsBecomeSavedCountries() = runBlocking<Unit> {
        createDatabase(version = 1) { insertCountry("Peru", favorite = 0) }

        val dao = migrate()

        assertEquals(listOf("Peru"), dao.observeFavorites().first().map { it.name.common })
        assertEquals("", dao.observeCountry("Peru").first()!!.searchTerms)
        assertEquals(listOf("Peru"), dao.savedNames())
        assertEquals(listOf("old search"), dao.getSearchHistoryCountries().first().map { it.searchedKeyword })
    }

    @Test
    fun version2KeepsOnlyTheSavedNamesAndCountsAsExpired() = runBlocking<Unit> {
        createDatabase(version = 2) {
            insertCountry("Peru", favorite = 1)
            insertCountry("Chile", favorite = 0)
        }

        val dao = migrate()

        assertEquals(listOf("Peru"), dao.savedNames())
        assertEquals(2, dao.countCountries())
        assertNull(dao.catalogFetchedAt())
    }

    private fun migrate(): CountriesDao =
        Room.databaseBuilder(context, CountriesRoomDatabase::class.java, NAME)
            .addMigrations(CountriesRoomDatabase.MIGRATION_1_2, CountriesRoomDatabase.MIGRATION_2_3)
            .build()
            .also { database = it }
            .countriesDao()

    private fun createDatabase(version: Int, fill: SQLiteDatabase.() -> Unit) {
        val file = context.getDatabasePath(NAME).apply { parentFile!!.mkdirs() }
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            db.execSQL(COUNTRIES_V1)
            if (version == 2) {
                db.execSQL(
                    "ALTER TABLE country_storage_table " +
                        "ADD COLUMN country_search_terms TEXT NOT NULL DEFAULT ''"
                )
            }
            db.execSQL(
                "CREATE TABLE search_history_storage " +
                    "(id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, searched_country_name TEXT NOT NULL)"
            )
            db.execSQL("INSERT INTO search_history_storage (searched_country_name) VALUES ('old search')")
            db.fill()
            db.version = version
        }
    }

    private fun SQLiteDatabase.insertCountry(name: String, favorite: Int) = execSQL(
        "INSERT INTO country_storage_table (country_area, country_continent, country_is_indipendent, " +
            "country_is_landlocked, country_common_names, country_official_names, country_population, " +
            "country_timezones, country_domain_extensions, country_is_unMember, is_favorite) " +
            "VALUES (1.0, '[]', 1, 0, ?, ?, 5, '[]', '[]', 1, ?)",
        arrayOf<Any>(name, name, favorite)
    )

    private companion object {
        const val NAME = "migration-test"

        /** country_storage_table as the first release created it. */
        const val COUNTRIES_V1 = """
            CREATE TABLE country_storage_table (
                country_area REAL NOT NULL, country_borders TEXT, country_capitals TEXT,
                country_code TEXT, country_continent TEXT NOT NULL,
                country_is_indipendent INTEGER NOT NULL, country_is_landlocked INTEGER NOT NULL,
                country_population INTEGER NOT NULL, country_region TEXT, country_subregion TEXT,
                country_timezones TEXT NOT NULL, country_domain_extensions TEXT NOT NULL,
                country_is_unMember INTEGER NOT NULL, is_favorite INTEGER NOT NULL,
                country_traffic_side TEXT, country_traffic_code TEXT,
                country_demonyms_female TEXT, country_demonyms_male TEXT,
                country_flag_description TEXT, country_flag_png TEXT, country_flag_svg TEXT,
                country_phone_domains TEXT, country_internet_domains TEXT, country_maps TEXT,
                country_common_names TEXT NOT NULL, country_official_names TEXT NOT NULL,
                PRIMARY KEY(country_common_names)
            )"""
    }
}
