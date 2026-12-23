package com.atakandalkiran.androidcountriesapp.data.repository

import com.atakandalkiran.androidcountriesapp.data.Result
import com.atakandalkiran.androidcountriesapp.data.local.CountriesDao
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.data.model.SearchHistoryModel
import com.atakandalkiran.androidcountriesapp.data.remote.CountriesRemoteDataSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

/**
 * Room is the single source of truth: screens only observe the database, and the network
 * only ever writes into it ([refreshIfStale]).
 *
 * REST Countries allows caching responses for at most three days
 * (https://restcountries.com/legal/terms-of-service), so an older catalog is deleted.
 * The names of saved countries are the user's own data and are kept.
 */
class CountriesRepository(
    private val remoteDataSource: CountriesRemoteDataSource,
    private val localDataSource: CountriesDao,
    private val dispatcher: CoroutineDispatcher,
    private val now: () -> Long = System::currentTimeMillis
) {
    private val refreshMutex = Mutex()

    fun observeCountries(): Flow<List<CountryInfos>> = localDataSource
        .observeCountries()
        .flowOn(dispatcher)

    /** Emits null while the country is not in the local catalog. */
    fun observeCountry(commonName: String): Flow<CountryInfos?> = localDataSource
        .observeCountry(commonName)
        .flowOn(dispatcher)

    /**
     * Deletes the catalog once it is too old to keep, then downloads a new one if the local
     * copy is missing, incomplete or older than a day. Succeeds without touching the network
     * otherwise.
     */
    suspend fun refreshIfStale(): Result<Unit> = withContext(dispatcher) {
        refreshMutex.withLock {
            val age = localDataSource.catalogFetchedAt()?.let { now() - it }
            // A negative age means the clock was set back; the real age is unknown.
            if (age == null || age !in 0 until MAX_AGE_MS) localDataSource.clearCatalog()

            val isFresh = age != null && age in 0 until REFRESH_AFTER_MS &&
                localDataSource.countCountries() >= MIN_FULL_CATALOG
            if (isFresh) return@withLock Result.Success(Unit)

            // Taken before the request, so the copy never outlives the limit.
            val requestedAt = now()
            when (val result = remoteDataSource.fetchCountries()) {
                is Result.Success -> {
                    localDataSource.replaceCatalog(result.data, requestedAt)
                    Result.Success(Unit)
                }
                is Result.Failure -> result
            }
        }
    }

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
        localDataSource.setSaved(countryInfos.name.common, saved)
    }

    suspend fun clearSavedCountries() = withContext(dispatcher) {
        localDataSource.clearSaved()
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

    companion object {
        val MAX_AGE_MS: Long = TimeUnit.DAYS.toMillis(3)
        val REFRESH_AFTER_MS: Long = TimeUnit.DAYS.toMillis(1)

        /** The demo key returns one sample country; never treat that as a complete catalog. */
        const val MIN_FULL_CATALOG = 200
    }
}
