package com.example.safeprice.domain.model

data class BitcoinPrice(
    val price: Double,
    val timestamp: Long = System.currentTimeMillis()
) 