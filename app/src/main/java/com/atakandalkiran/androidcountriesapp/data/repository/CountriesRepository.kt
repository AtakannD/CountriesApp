package com.atakandalkiran.androidcountriesapp.data.repository

import com.atakandalkiran.androidcountriesapp.data.Result
import com.atakandalkiran.androidcountriesapp.data.local.CountriesDao
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.data.model.SearchHistoryModel
import com.atakandalkiran.androidcountriesapp.data.remote.CountriesRemoteDataSource
import com.atakandalkiran.androidcountriesapp.di.DefaultDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Room is the single source of truth: screens only observe the database, and the network
 * only ever writes into it ([refreshCountries]).
 */
class CountriesRepository @Inject constructor(
    private val remoteDataSource: CountriesRemoteDataSource,
    private val localDataSource: CountriesDao,
    @DefaultDispatcher private val dispatcher: CoroutineDispatcher
) {
    private val refreshMutex = Mutex()

    fun observeCountries(): Flow<List<CountryInfos>> = localDataSource
        .observeCountries()
        .flowOn(dispatcher)

    /** Downloads countries.json and replaces the catalog in Room, keeping saved countries. */
    suspend fun refreshCountries(): Result<Unit> = withContext(dispatcher) {
        refreshMutex.withLock {
            when (val result = remoteDataSource.fetchCountries()) {
                is Result.Success -> {
                    localDataSource.replaceCatalog(result.data)
                    Result.Success(Unit)
                }
                is Result.Failure -> result
            }
        }
    }

    /** Fetches only when there is nothing local yet; otherwise succeeds immediately. */
    suspend fun refreshCountriesIfEmpty(): Result<Unit> =
        if (hasLocalCountries()) Result.Success(Unit) else refreshCountries()

    suspend fun hasLocalCountries(): Boolean = withContext(dispatcher) {
        localDataSource.countCountries() > 0
    }

    /** Case-insensitive (for ASCII) substring search over the local catalog. */
    fun searchCountries(searchKeyword: String): Flow<List<CountryInfos>> {
        val keyword = searchKeyword.trim()
        if (keyword.isEmpty()) return flowOf(emptyList())
        val escaped = keyword.escapeLike()
        return localDataSource
            .searchCountries(pattern = "%$escaped%", prefix = "$escaped%")
            .flowOn(dispatcher)
    }

    fun getSavedCountries(): Flow<List<CountryInfos>> = localDataSource
        .observeFavorites()
        .flowOn(dispatcher)

    suspend fun setSaved(countryInfos: CountryInfos, saved: Boolean) = withContext(dispatcher) {
        localDataSource.setFavorite(countryInfos.name.common, saved)
    }

    suspend fun clearSavedCountries() = withContext(dispatcher) {
        localDataSource.clearFavorites()
    }

    fun getSearchedCountries() = localDataSource
        .getSearchHistoryCountries()
        .flowOn(dispatcher)

    suspend fun saveSearchKeyword(searchModel: SearchHistoryModel) = withContext(dispatcher) {
        localDataSource.insert(searchModel)
    }

    suspend fun clearSearchHistory() = withContext(dispatcher) {
        localDataSource.clearSearchHistory()
    }

    suspend fun clearSearchHistoryCountries(searchedKeyword: SearchHistoryModel) = withContext(dispatcher) {
        localDataSource.clearSearchHistoryCountry(searchedKeyword)
    }

    private fun String.escapeLike(): String =
        replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
}
