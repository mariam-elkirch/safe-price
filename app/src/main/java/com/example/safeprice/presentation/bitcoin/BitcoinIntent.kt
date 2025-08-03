package com.example.safeprice.presentation.bitcoin

sealed class BitcoinIntent {
    object LoadBitcoinPrice : BitcoinIntent()
    object RefreshBitcoinPrice : BitcoinIntent()
} 