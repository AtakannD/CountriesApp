package com.atakandalkiran.androidcountriesapp.di

import android.content.Context
import com.atakandalkiran.androidcountriesapp.BuildConfig
import com.atakandalkiran.androidcountriesapp.data.api.CountriesService
import com.atakandalkiran.androidcountriesapp.data.local.CountriesDao
import com.atakandalkiran.androidcountriesapp.data.local.CountriesRoomDatabase
import com.atakandalkiran.androidcountriesapp.data.remote.CountriesRemoteDataSource
import com.atakandalkiran.androidcountriesapp.data.repository.CountriesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import okhttp3.Cache
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ServiceModule {

    private const val HTTP_CACHE_SIZE_BYTES = 5L * 1024 * 1024

    @BaseUrl
    @Provides
    @Singleton
    fun provideBaseUrl(): String = BuildConfig.COUNTRIES_DATA_BASE_URL

    /**
     * The HTTP cache lets OkHttp revalidate countries.json with the ETag GitHub Pages sends,
     * so an unchanged file costs a 304 instead of a full download.
     */
    @Provides
    @Singleton
    fun provideOkHttpClient(@ApplicationContext context: Context): OkHttpClient =
        OkHttpClient.Builder()
            .cache(Cache(File(context.cacheDir, "http"), HTTP_CACHE_SIZE_BYTES))
            .build()

    @Provides
    @Singleton
    fun provideRetrofit(@BaseUrl baseUrl: String, okHttpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()

    @Provides
    fun provideCountriesService(retrofit: Retrofit): CountriesService =
        retrofit.create(CountriesService::class.java)

    @Provides
    @Singleton
    fun provideCountriesRemoteDataSource(
        countriesService: CountriesService
    ): CountriesRemoteDataSource = CountriesRemoteDataSource(countriesService)

    @Provides
    @Singleton
    fun provideCountriesRepository(
        remoteDataSource: CountriesRemoteDataSource,
        countriesDao: CountriesDao,
        @DefaultDispatcher dispatcher: CoroutineDispatcher
    ): CountriesRepository = CountriesRepository(remoteDataSource, countriesDao, dispatcher)

    @Provides
    @Singleton
    fun provideCountriesDatabase(
        @ApplicationContext context: Context
    ): CountriesRoomDatabase = CountriesRoomDatabase.getDatabase(context)

    @Provides
    @Singleton
    fun provideCountriesDao(database: CountriesRoomDatabase): CountriesDao = database.countriesDao()

    @Provides
    @DefaultDispatcher
    fun provideDefaultDispatcher(): CoroutineDispatcher = Dispatchers.Default
}
