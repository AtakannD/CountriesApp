package com.atakandalkiran.androidcountriesapp.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.atakandalkiran.androidcountriesapp.data.model.SearchHistoryModel
import com.atakandalkiran.androidcountriesapp.testing.bareCountry
import com.atakandalkiran.androidcountriesapp.testing.country
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** The real SQL against an in-memory SQLite database. */
@RunWith(AndroidJUnit4::class)
class CountriesDaoTest {

    private val database = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext<Context>(), CountriesRoomDatabase::class.java
    ).build()
    private val dao = database.countriesDao()

    @After
    fun close() = database.close()

    @Test
    fun storesEveryFieldOfACountry() = runBlocking<Unit> {
        val countries = listOf(bareCountry("Bare"), country("Full", searchTerms = "a|b"))
        dao.insertAll(countries)
        assertEquals(countries, dao.observeCountries().first())
    }

    @Test
    fun countriesAreSortedIgnoringCase() = runBlocking<Unit> {
        dao.insertAll(listOf("chile", "Peru", "Brazil").map { country(it) })
        assertEquals(listOf("Brazil", "chile", "Peru"), dao.observeCountries().first().map { it.name.common })
    }

    @Test
    fun observesASingleCountry() = runBlocking<Unit> {
        assertNull(dao.observeCountry("Peru").first())
        dao.insertAll(listOf(country("Peru"), country("Chile")))
        assertEquals("Peru", dao.observeCountry("Peru").first()?.name?.common)
    }

    @Test
    fun searchCoversCommonOfficialAndOtherNames() = runBlocking<Unit> {
        dao.insertAll(
            listOf(
                country("Germany", official = "Federal Republic", searchTerms = "Almanya|Deutschland"),
                country("Peru", official = "Incas")
            )
        )
        listOf("GERM", "federal", "almanya").forEach { assertEquals(listOf("Germany"), search(it)) }
        assertEquals(emptyList<String>(), search("atlantis"))
    }

    @Test
    fun namesStartingWithTheKeywordComeFirst() = runBlocking<Unit> {
        dao.insertAll(listOf("Equatorial Guinea", "Guinea", "Papua New Guinea").map { country(it) })
        assertEquals(listOf("Guinea", "Equatorial Guinea", "Papua New Guinea"), search("guinea"))
    }

    @Test
    fun escapedWildcardsMatchLiterally() = runBlocking<Unit> {
        dao.insertAll(listOf(country("A_B"), country("AxB")))
        assertEquals(listOf("A_B"), search("a\\_b"))
    }

    @Test
    fun replacingTheCatalogKeepsSavedCountries() = runBlocking<Unit> {
        dao.replaceCatalog(listOf(country("Peru"), country("Chile")), fetchedAt = 1)
        dao.setSaved("Peru", saved = true)

        dao.replaceCatalog(listOf(country("Peru"), country("Cuba")), fetchedAt = 2)

        assertEquals(listOf("Cuba", "Peru"), dao.observeCountries().first().map { it.name.common })
        assertEquals(listOf("Peru"), dao.observeFavorites().first().map { it.name.common })
        assertEquals(2L, dao.catalogFetchedAt())
    }

    @Test
    fun clearingTheCatalogKeepsSavedNames() = runBlocking<Unit> {
        dao.replaceCatalog(listOf(country("Peru")), fetchedAt = 1)
        dao.setSaved("Peru", saved = true)

        dao.clearCatalog()

        assertEquals(0, dao.countCountries())
        assertNull(dao.catalogFetchedAt())
        assertEquals(listOf("Peru"), dao.savedNames())
    }

    @Test
    fun unsavingAndClearingUpdateBothTables() = runBlocking<Unit> {
        dao.insertAll(listOf(country("Peru"), country("Chile"), country("Cuba")))
        listOf("Peru", "Chile", "Cuba").forEach { dao.setSaved(it, saved = true) }

        dao.setSaved("Peru", saved = false)
        assertEquals(listOf("Chile", "Cuba"), dao.observeFavorites().first().map { it.name.common })
        assertEquals(setOf("Chile", "Cuba"), dao.savedNames().toSet())

        dao.clearSaved()
        assertTrue(dao.observeFavorites().first().isEmpty())
        assertTrue(dao.savedNames().isEmpty())
        assertEquals(3, dao.countCountries())
    }

    @Test
    fun historyIsNewestFirst() = runBlocking<Unit> {
        listOf("a", "b", "c").forEach { dao.insert(SearchHistoryModel(0, it)) }
        val history = dao.getSearchHistoryCountries().first()
        assertEquals(listOf("c", "b", "a"), history.map { it.searchedKeyword })

        dao.clearSearchHistoryCountry(history[1])
        assertEquals(listOf("c", "a"), dao.getSearchHistoryCountries().first().map { it.searchedKeyword })

        dao.clearSearchHistory()
        assertTrue(dao.getSearchHistoryCountries().first().isEmpty())
    }

    private suspend fun search(escaped: String) =
        dao.searchCountries("%$escaped%", "$escaped%").first().map { it.name.common }
}
