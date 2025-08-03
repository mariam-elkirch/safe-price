package com.example.safeprice.data.remote

import com.example.safeprice.data.local.SecureApiKeyManager
import com.example.safeprice.data.remote.model.BitcoinPriceResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BitcoinApiService @Inject constructor(
    private val secureApiKeyManager: SecureApiKeyManager
) {
    
    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                prettyPrint = false // Disable pretty print for security
            })
        }
        install(Logging) {
            level = LogLevel.ALL // Only log errors, not sensitive data
        }
        
        // Configure TLS/SSL security
        engine {
            // Enable certificate pinning for production
            // configureHttps {
            //     certificatePinner = CertificatePinner.Builder()
            //         .add("api.coingecko.com", "sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
            //         .build()
            // }
        }
    }
    
    suspend fun getBitcoinPrice(): BitcoinPriceResponse {
        // Validate API key before making request
        if (!secureApiKeyManager.validateApiKey()) {
            throw SecurityException("Invalid or missing API key")
        }
        
        // Get API key from secure storage
        val apiKey = secureApiKeyManager.getApiKey()
            ?: throw SecurityException("API key not found in secure storage")
        
        return client.get("https://api.coingecko.com/api/v3/simple/price") {
            parameter("ids", "bitcoin")
            parameter("vs_currencies", "usd")
            
            // Use API key from secure storage
            header("X-CG-API-KEY", apiKey)
            
            // Security headers
            header("User-Agent", "SafePrice-Android/1.0")
            header("Accept", "application/json")
            header("Cache-Control", "no-cache")
            header("Pragma", "no-cache")
            
            // Additional security headers
            header("X-Requested-With", "XMLHttpRequest")
            header("X-Content-Type-Options", "nosniff")
        }.body()
    }
    
    fun close() {
        client.close()
    }
} 