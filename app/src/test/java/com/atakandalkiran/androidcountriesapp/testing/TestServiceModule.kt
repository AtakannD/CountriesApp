package com.atakandalkiran.androidcountriesapp.testing

import android.content.Context
import androidx.room.Room
import com.atakandalkiran.androidcountriesapp.data.local.CountriesDao
import com.atakandalkiran.androidcountriesapp.data.local.CountriesRoomDatabase
import com.atakandalkiran.androidcountriesapp.data.remote.CountriesRemoteDataSource
import com.atakandalkiran.androidcountriesapp.data.repository.CountriesRepository
import com.atakandalkiran.androidcountriesapp.di.ServiceModule
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import kotlinx.coroutines.Dispatchers
import javax.inject.Singleton

/** The app's object graph with an in-memory database and no network. */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [ServiceModule::class])
object TestServiceModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): CountriesRoomDatabase =
        Room.inMemoryDatabaseBuilder(context, CountriesRoomDatabase::class.java).build()

    @Provides
    @Singleton
    fun provideDao(database: CountriesRoomDatabase): CountriesDao = database.countriesDao()

    @Provides
    @Singleton
    fun provideRepository(dao: CountriesDao): CountriesRepository = CountriesRepository(
        CountriesRemoteDataSource(FakeCountriesService()), dao, Dispatchers.Default
    )
}
