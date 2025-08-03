package com.example.safeprice.di

import com.example.safeprice.data.repository.BitcoinRepositoryImpl
import com.example.safeprice.domain.repository.BitcoinRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {
    
    @Binds
    @Singleton
    abstract fun bindBitcoinRepository(
        bitcoinRepositoryImpl: BitcoinRepositoryImpl
    ): BitcoinRepository
} 