package com.example.safeprice.domain.usecase

import com.example.safeprice.domain.model.BitcoinPrice
import com.example.safeprice.domain.repository.BitcoinRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetBitcoinPriceUseCase @Inject constructor(
    private val repository: BitcoinRepository
) {
    
    suspend operator fun invoke(): Result<BitcoinPrice> {
        return repository.getBitcoinPrice()
    }
    
    fun observeBitcoinPrice(): Flow<BitcoinPrice?> {
        return repository.observeBitcoinPrice()
    }
} 