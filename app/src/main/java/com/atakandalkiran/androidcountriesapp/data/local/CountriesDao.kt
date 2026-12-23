package com.atakandalkiran.androidcountriesapp.data.local

import androidx.room.*
import com.atakandalkiran.androidcountriesapp.data.model.CatalogState
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.data.model.SavedCountryName
import com.atakandalkiran.androidcountriesapp.data.model.SearchHistoryModel
import kotlinx.coroutines.flow.Flow

/**
 * country_storage_table holds the whole downloaded catalog and is the single source of truth
 * for every screen. saved_country_names holds what the user saved and outlives the catalog;
 * is_favorite mirrors it on the catalog rows.
 */
@Dao
interface CountriesDao {

    // region Catalog

    @Query("SELECT * FROM country_storage_table ORDER BY country_common_names COLLATE NOCASE")
    fun observeCountries(): Flow<List<CountryInfos>>

    @Query("SELECT * FROM country_storage_table WHERE country_common_names = :commonName")
    fun observeCountry(commonName: String): Flow<CountryInfos?>

    @Query("SELECT COUNT(*) FROM country_storage_table")
    suspend fun countCountries(): Int

    /**
     * Local search over common, official and alternate names. [pattern] must already be a
     * LIKE pattern with `\` as the escape character (see CountriesRepository.searchCountries).
     * Names that start with [prefix] are listed first.
     */
    @Query(
        """
        SELECT * FROM country_storage_table
        WHERE country_common_names LIKE :pattern ESCAPE '\'
           OR country_official_names LIKE :pattern ESCAPE '\'
           OR country_search_terms LIKE :pattern ESCAPE '\'
        ORDER BY (country_common_names LIKE :prefix ESCAPE '\') DESC,
                 country_common_names COLLATE NOCASE
        """
    )
    fun searchCountries(pattern: String, prefix: String): Flow<List<CountryInfos>>

    @Query("SELECT fetched_at FROM catalog_state WHERE id = 0")
    suspend fun catalogFetchedAt(): Long?

    @Upsert
    suspend fun setCatalogState(state: CatalogState)

    @Query("DELETE FROM catalog_state")
    suspend fun deleteCatalogState()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(countries: List<CountryInfos>)

    @Query("DELETE FROM country_storage_table")
    suspend fun deleteAllCountries()

    /** Removes all downloaded data; saved country names stay. */
    @Transaction
    suspend fun clearCatalog() {
        deleteAllCountries()
        deleteCatalogState()
    }

    /** Swaps in a fresh download in one transaction, so observers see a single update. */
    @Transaction
    suspend fun replaceCatalog(countries: List<CountryInfos>, fetchedAt: Long) {
        val saved = savedNames().toHashSet()
        deleteAllCountries()
        insertAll(countries.map { it.copy(isFavorite = it.name.common in saved) })
        setCatalogState(CatalogState(fetchedAt = fetchedAt))
    }

    // endregion

    // region Saved countries

    @Query("SELECT * FROM country_storage_table WHERE is_favorite = 1 ORDER BY country_common_names COLLATE NOCASE")
    fun observeFavorites(): Flow<List<CountryInfos>>

    @Query("SELECT common_name FROM saved_country_names")
    suspend fun savedNames(): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSavedName(name: SavedCountryName)

    @Delete
    suspend fun deleteSavedName(name: SavedCountryName)

    @Query("DELETE FROM saved_country_names")
    suspend fun deleteAllSavedNames()

    @Query("UPDATE country_storage_table SET is_favorite = :favorite WHERE country_common_names = :commonName")
    suspend fun setFavorite(commonName: String, favorite: Boolean)

    @Query("UPDATE country_storage_table SET is_favorite = 0 WHERE is_favorite = 1")
    suspend fun clearFavorites()

    @Transaction
    suspend fun setSaved(commonName: String, saved: Boolean) {
        val name = SavedCountryName(commonName)
        if (saved) insertSavedName(name) else deleteSavedName(name)
        setFavorite(commonName, saved)
    }

    @Transaction
    suspend fun clearSaved() {
        deleteAllSavedNames()
        clearFavorites()
    }

    // endregion

    // region Search history

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(historyModel: SearchHistoryModel)

    @Query("SELECT * FROM search_history_storage ORDER BY id DESC")
    fun getSearchHistoryCountries(): Flow<List<SearchHistoryModel>>

    @Query("DELETE FROM search_history_storage")
    suspend fun clearSearchHistory()

    @Delete
    suspend fun clearSearchHistoryCountry(searchedKeyword: SearchHistoryModel)

    // endregion
}
