package com.example.safeprice.presentation.bitcoin

import com.example.safeprice.domain.model.BitcoinPrice

data class BitcoinState(
    val isLoading: Boolean = false,
    val bitcoinPrice: BitcoinPrice? = null,
    val error: String? = null,
    val lastUpdated: Long? = null
) 