package com.gabrielfreire.wardex.di

import android.content.Context
import androidx.room.Room
import com.gabrielfreire.wardex.data.local.ChampionDao
import com.gabrielfreire.wardex.data.local.ItemDao
import com.gabrielfreire.wardex.data.local.WardexDatabase
import com.gabrielfreire.wardex.data.remote.DataLanguageProvider
import com.gabrielfreire.wardex.data.remote.DeviceDataLanguageProvider
import com.gabrielfreire.wardex.data.repository.DefaultChampionRepository
import com.gabrielfreire.wardex.data.repository.DefaultItemRepository
import com.gabrielfreire.wardex.domain.repository.ChampionRepository
import com.gabrielfreire.wardex.domain.repository.ItemRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): WardexDatabase =
        Room.databaseBuilder(context, WardexDatabase::class.java, WardexDatabase.NAME).build()

    @Provides
    fun provideChampionDao(database: WardexDatabase): ChampionDao = database.championDao()

    @Provides
    fun provideItemDao(database: WardexDatabase): ItemDao = database.itemDao()
}

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {
    @Binds
    fun bindChampionRepository(impl: DefaultChampionRepository): ChampionRepository

    @Binds
    fun bindItemRepository(impl: DefaultItemRepository): ItemRepository

    @Binds
    fun bindDataLanguageProvider(impl: DeviceDataLanguageProvider): DataLanguageProvider
}
