package com.example.safeprice.presentation.bitcoin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.safeprice.domain.usecase.GetBitcoinPriceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BitcoinViewModel @Inject constructor(
    private val getBitcoinPriceUseCase: GetBitcoinPriceUseCase
) : ViewModel() {
    
    private val _state = MutableStateFlow(BitcoinState())
    val state: StateFlow<BitcoinState> = _state.asStateFlow()
    
    init {
        loadBitcoinPrice()
        observeBitcoinPrice()
    }
    
    fun processIntent(intent: BitcoinIntent) {
        when (intent) {
            is BitcoinIntent.LoadBitcoinPrice -> loadBitcoinPrice()
            is BitcoinIntent.RefreshBitcoinPrice -> refreshBitcoinPrice()
        }
    }
    
    private fun loadBitcoinPrice() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            getBitcoinPriceUseCase().fold(
                onSuccess = { bitcoinPrice ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        bitcoinPrice = bitcoinPrice,
                        lastUpdated = System.currentTimeMillis()
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Unknown error occurred"
                    )
                }
            )
        }
    }
    
    private fun refreshBitcoinPrice() {
        loadBitcoinPrice()
    }
    
    private fun observeBitcoinPrice() {
        viewModelScope.launch {
            getBitcoinPriceUseCase.observeBitcoinPrice().collect { bitcoinPrice ->
                bitcoinPrice?.let {
                    _state.value = _state.value.copy(
                        bitcoinPrice = it,
                        lastUpdated = System.currentTimeMillis()
                    )
                }
            }
        }
    }
} 