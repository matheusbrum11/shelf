package com.mns.shelf.di

import com.mns.shelf.data.preferences.DataStoreSettingsRepository
import com.mns.shelf.data.repository.OfflineFirstProductRepository
import com.mns.shelf.domain.repository.ProductRepository
import com.mns.shelf.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindProductRepository(impl: OfflineFirstProductRepository): ProductRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: DataStoreSettingsRepository): SettingsRepository
}
