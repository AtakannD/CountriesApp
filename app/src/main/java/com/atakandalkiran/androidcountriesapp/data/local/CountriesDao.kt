package com.atakandalkiran.androidcountriesapp.data.local

import androidx.room.*
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.data.model.SearchHistoryModel
import kotlinx.coroutines.flow.Flow

/**
 * country_storage_table holds the whole catalog from countries.json and is the single
 * source of truth for every screen. Saved countries are rows with is_favorite = 1.
 */
@Dao
interface CountriesDao {

    // region Catalog

    @Query("SELECT * FROM country_storage_table ORDER BY country_common_names COLLATE NOCASE")
    fun observeCountries(): Flow<List<CountryInfos>>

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

    @Query("SELECT country_common_names FROM country_storage_table WHERE is_favorite = 1")
    suspend fun favoriteNames(): List<String>

    @Upsert
    suspend fun upsertAll(countries: List<CountryInfos>)

    /** Drops countries that left the catalog, unless the user saved them. */
    @Query("DELETE FROM country_storage_table WHERE is_favorite = 0 AND country_common_names NOT IN (:keep)")
    suspend fun deleteUnfavoritedExcept(keep: List<String>)

    /**
     * Replaces the catalog with a fresh download in one transaction, so observers see a
     * single update, while keeping the user's saved countries.
     */
    @Transaction
    suspend fun replaceCatalog(countries: List<CountryInfos>) {
        val favorites = favoriteNames().toHashSet()
        upsertAll(countries.map { it.copy(isFavorite = it.name.common in favorites) })
        deleteUnfavoritedExcept(countries.map { it.name.common })
    }

    // endregion

    // region Saved countries

    @Query("SELECT * FROM country_storage_table WHERE is_favorite = 1 ORDER BY country_common_names COLLATE NOCASE")
    fun observeFavorites(): Flow<List<CountryInfos>>

    @Query("UPDATE country_storage_table SET is_favorite = :favorite WHERE country_common_names = :commonName")
    suspend fun setFavorite(commonName: String, favorite: Boolean)

    @Query("UPDATE country_storage_table SET is_favorite = 0 WHERE is_favorite = 1")
    suspend fun clearFavorites()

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
