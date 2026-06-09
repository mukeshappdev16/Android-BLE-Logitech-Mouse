package com.ms.bleproject.logitech.di

import com.ms.bleproject.logitech.data.repository.BleScannerRepositoryImpl
import com.ms.bleproject.logitech.domain.repository.BleScannerRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BleModule {

    @Binds
    @Singleton
    abstract fun bindBleScannerRepository(
        bleScannerRepositoryImpl: BleScannerRepositoryImpl
    ): BleScannerRepository
}
