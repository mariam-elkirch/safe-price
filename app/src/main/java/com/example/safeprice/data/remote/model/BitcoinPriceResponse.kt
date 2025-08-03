package com.example.safeprice.data.remote.model

import kotlinx.serialization.Serializable

@Serializable
data class BitcoinPriceResponse(
    val bitcoin: BitcoinPrice
)

@Serializable
data class BitcoinPrice(
    val usd: Double
) 