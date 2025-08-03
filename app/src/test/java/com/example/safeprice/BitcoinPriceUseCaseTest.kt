package com.example.safeprice

import com.example.safeprice.domain.model.BitcoinPrice
import com.example.safeprice.domain.repository.BitcoinRepository
import com.example.safeprice.domain.usecase.GetBitcoinPriceUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class BitcoinPriceUseCaseTest {
    
    private lateinit var repository: BitcoinRepository
    private lateinit var useCase: GetBitcoinPriceUseCase
    
    @Before
    fun setup() {
        repository = mockk()
        useCase = GetBitcoinPriceUseCase(repository)
    }
    
    @Test
    fun `getBitcoinPrice returns success with valid price`() = runTest {
        // Given
        val expectedPrice = BitcoinPrice(50000.0)
        coEvery { repository.getBitcoinPrice() } returns Result.success(expectedPrice)
        
        // When
        val result = useCase()
        
        // Then
        assertTrue(result.isSuccess)
        assertEquals(expectedPrice, result.getOrNull())
    }
    
    @Test
    fun `getBitcoinPrice returns failure when repository fails`() = runTest {
        // Given
        val exception = Exception("Network error")
        coEvery { repository.getBitcoinPrice() } returns Result.failure(exception)
        
        // When
        val result = useCase()
        
        // Then
        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
    }
    
    @Test
    fun `observeBitcoinPrice returns flow with price`() = runTest {
        // Given
        val expectedPrice = BitcoinPrice(50000.0)
        every { repository.observeBitcoinPrice() } returns flowOf(expectedPrice)
        
        // When
        val flow = useCase.observeBitcoinPrice()
        
        // Then
        flow.collect { price ->
            assertEquals(expectedPrice, price)
        }
    }
    
    @Test
    fun `observeBitcoinPrice returns empty flow when no data`() = runTest {
        // Given
        every { repository.observeBitcoinPrice() } returns flowOf(null)
        
        // When
        val flow = useCase.observeBitcoinPrice()
        
        // Then
        flow.collect { price ->
            assertEquals(null, price)
        }
    }
} 