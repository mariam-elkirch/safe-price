package com.example.safeprice

import com.example.safeprice.data.local.SecureTokenStorage
import com.example.safeprice.data.remote.BitcoinApiService
import com.example.safeprice.data.remote.model.BitcoinPrice
import com.example.safeprice.data.remote.model.BitcoinPriceResponse
import com.example.safeprice.data.repository.BitcoinRepositoryImpl
import com.example.safeprice.domain.model.BitcoinPrice as DomainBitcoinPrice
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class BitcoinRepositoryTest {
    
    private lateinit var repository: BitcoinRepositoryImpl
    private lateinit var apiService: BitcoinApiService
    private lateinit var secureTokenStorage: SecureTokenStorage
    
    @Before
    fun setup() {
        apiService = mockk()
        secureTokenStorage = mockk(relaxed = true)
        repository = BitcoinRepositoryImpl(apiService, secureTokenStorage)
    }
    
    @Test
    fun `getBitcoinPrice returns success with valid API response`() = runTest {
        // Given
        val apiResponse = BitcoinPriceResponse(BitcoinPrice(50000.0))
        coEvery { apiService.getBitcoinPrice() } returns apiResponse
        
        // When
        val result = repository.getBitcoinPrice()
        
        // Then
        assertTrue(result.isSuccess)
        val bitcoinPrice = result.getOrNull()
        assertEquals(50000.0, bitcoinPrice?.price)
        assertTrue(bitcoinPrice?.timestamp != null)
    }
    
    @Test
    fun `getBitcoinPrice returns failure when API throws exception`() = runTest {
        // Given
        val exception = Exception("Network error")
        coEvery { apiService.getBitcoinPrice() } throws exception
        
        // When
        val result = repository.getBitcoinPrice()
        
        // Then
        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
    }
    
    @Test
    fun `saveBitcoinPrice updates the flow`() = runTest {
        // Given
        val bitcoinPrice = DomainBitcoinPrice(50000.0)
        
        // When
        repository.saveBitcoinPrice(bitcoinPrice)
        
        // Then
        val flowValue = repository.observeBitcoinPrice().first()
        assertEquals(bitcoinPrice, flowValue)
    }
    
    @Test
    fun `observeBitcoinPrice returns flow with latest price`() = runTest {
        // Given
        val bitcoinPrice = DomainBitcoinPrice(50000.0)
        repository.saveBitcoinPrice(bitcoinPrice)
        
        // When
        val flow = repository.observeBitcoinPrice()
        
        // Then
        val result = flow.first()
        assertEquals(bitcoinPrice, result)
    }
} 