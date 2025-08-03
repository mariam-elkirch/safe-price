package com.example.safeprice.data.repository

import com.example.safeprice.data.local.SecureTokenStorage
import com.example.safeprice.data.remote.BitcoinApiService
import com.example.safeprice.domain.model.BitcoinPrice
import com.example.safeprice.domain.repository.BitcoinRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BitcoinRepositoryImpl @Inject constructor(
    private val apiService: BitcoinApiService,
    private val secureTokenStorage: SecureTokenStorage
) : BitcoinRepository {
    
    private val _bitcoinPriceFlow = MutableStateFlow<BitcoinPrice?>(null)
    
    override suspend fun getBitcoinPrice(): Result<BitcoinPrice> {
        return try {
            val response = apiService.getBitcoinPrice()
            val bitcoinPrice = BitcoinPrice(
                price = response.bitcoin.usd
            )
            saveBitcoinPrice(bitcoinPrice)
            Result.success(bitcoinPrice)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override fun observeBitcoinPrice(): Flow<BitcoinPrice?> {
        return _bitcoinPriceFlow.asStateFlow()
    }
    
    override suspend fun saveBitcoinPrice(price: BitcoinPrice) {
        _bitcoinPriceFlow.value = price
    }
} 