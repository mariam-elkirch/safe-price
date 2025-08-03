package com.example.safeprice.domain.repository

import com.example.safeprice.domain.model.BitcoinPrice
import kotlinx.coroutines.flow.Flow

interface BitcoinRepository {
    suspend fun getBitcoinPrice(): Result<BitcoinPrice>
    fun observeBitcoinPrice(): Flow<BitcoinPrice?>
    suspend fun saveBitcoinPrice(price: BitcoinPrice)
} 