package com.example.safeprice.data.local

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecureInitializationService @Inject constructor(
    private val secureApiKeyManager: SecureApiKeyManager
) {
    
    fun initializeApiKey(apiKey: String): Boolean {
        return try {
            // Store the API key securely
            secureApiKeyManager.storeApiKey(apiKey)
            
            // Validate the stored key
            val isValid = secureApiKeyManager.validateApiKey()
            
            if (!isValid) {
                throw SecurityException("Failed to validate stored API key")
            }
            
            true
        } catch (e: Exception) {
            // Log error but don't expose sensitive information
            false
        }
    }
    
    fun isApiKeyConfigured(): Boolean {
        return secureApiKeyManager.validateApiKey()
    }
    
    fun getApiKeyStatus(): ApiKeyStatus {
        return if (secureApiKeyManager.validateApiKey()) {
            val metadata = secureApiKeyManager.getApiKeyMetadata()
            ApiKeyStatus.Valid(
                createdAt = metadata?.createdAt ?: 0,
                usageCount = metadata?.usageCount ?: 0
            )
        } else {
            ApiKeyStatus.Invalid
        }
    }
    
    fun rotateApiKey(newApiKey: String): Boolean {
        return try {
            secureApiKeyManager.rotateApiKey(newApiKey)
            true
        } catch (e: Exception) {
            false
        }
    }
    
    fun clearApiKey() {
        secureApiKeyManager.clearApiKey()
    }
    
    sealed class ApiKeyStatus {
        object Invalid : ApiKeyStatus()
        data class Valid(
            val createdAt: Long,
            val usageCount: Int
        ) : ApiKeyStatus()
    }
} 