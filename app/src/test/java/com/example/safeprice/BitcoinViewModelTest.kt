package com.example.safeprice

import com.example.safeprice.domain.model.BitcoinPrice
import com.example.safeprice.domain.usecase.GetBitcoinPriceUseCase
import com.example.safeprice.presentation.bitcoin.BitcoinIntent
import com.example.safeprice.presentation.bitcoin.BitcoinState
import com.example.safeprice.presentation.bitcoin.BitcoinViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BitcoinViewModelTest {
    
    private lateinit var viewModel: BitcoinViewModel
    private lateinit var useCase: GetBitcoinPriceUseCase
    private val testDispatcher = StandardTestDispatcher()
    
    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        useCase = mockk()
        viewModel = BitcoinViewModel(useCase)
    }
    
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
    
    @Test
    fun `initial state is correct`() = runTest {
        // Given
        val initialState = BitcoinState()
        
        // When
        val state = viewModel.state.value
        
        // Then
        assertEquals(initialState.isLoading, state.isLoading)
        assertNull(state.bitcoinPrice)
        assertNull(state.error)
        assertNull(state.lastUpdated)
    }
    
    @Test
    fun `loadBitcoinPrice updates state to loading then success`() = runTest {
        // Given
        val bitcoinPrice = BitcoinPrice(50000.0)
        coEvery { useCase() } returns Result.success(bitcoinPrice)
        every { useCase.observeBitcoinPrice() } returns MutableStateFlow(null)
        
        // When
        viewModel.processIntent(BitcoinIntent.LoadBitcoinPrice)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertEquals(bitcoinPrice, state.bitcoinPrice)
        assertNull(state.error)
        assertNotNull(state.lastUpdated)
    }
    
    @Test
    fun `loadBitcoinPrice updates state to loading then error`() = runTest {
        // Given
        val exception = Exception("Network error")
        coEvery { useCase() } returns Result.failure(exception)
        every { useCase.observeBitcoinPrice() } returns MutableStateFlow(null)
        
        // When
        viewModel.processIntent(BitcoinIntent.LoadBitcoinPrice)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertNull(state.bitcoinPrice)
        assertEquals("Network error", state.error)
        assertNull(state.lastUpdated)
    }
    
    @Test
    fun `refreshBitcoinPrice triggers new load`() = runTest {
        // Given
        val bitcoinPrice = BitcoinPrice(60000.0)
        coEvery { useCase() } returns Result.success(bitcoinPrice)
        every { useCase.observeBitcoinPrice() } returns MutableStateFlow(null)
        
        // When
        viewModel.processIntent(BitcoinIntent.RefreshBitcoinPrice)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertEquals(bitcoinPrice, state.bitcoinPrice)
        assertNull(state.error)
        assertNotNull(state.lastUpdated)
    }
    
    @Test
    fun `observeBitcoinPrice updates state when flow emits`() = runTest {
        // Given
        val bitcoinPrice = BitcoinPrice(50000.0)
        val flow = MutableStateFlow<BitcoinPrice?>(null)
        coEvery { useCase() } returns Result.success(bitcoinPrice)
        every { useCase.observeBitcoinPrice() } returns flow
        
        // When
        viewModel.processIntent(BitcoinIntent.LoadBitcoinPrice)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        flow.value = bitcoinPrice
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = viewModel.state.value
        assertEquals(bitcoinPrice, state.bitcoinPrice)
        assertNotNull(state.lastUpdated)
    }
} 