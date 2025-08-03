package com.example.safeprice.data.local

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.MessageDigest
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton
import androidx.core.content.edit

@Singleton
class SecureApiKeyManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .setUserAuthenticationRequired(false)
        .build()
    
    private val encryptedSharedPreferences = EncryptedSharedPreferences.create(
        context,
        "secure_api_keys",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
    
    fun storeApiKey(apiKey: String) {
        // Validate API key format
        if (!isValidApiKeyFormat(apiKey)) {
            throw IllegalArgumentException("Invalid API key format")
        }
        
        // Hash the API key for additional security
        val hashedKey = hashApiKey(apiKey)
        
        encryptedSharedPreferences.edit {
            putString(KEY_API_KEY, apiKey)
                .putString(KEY_API_KEY_HASH, hashedKey)
                .putLong(KEY_CREATED_AT, System.currentTimeMillis())
                .putInt(KEY_USAGE_COUNT, 0)
        }
    }
    
    fun getApiKey(): String? {
        val apiKey = encryptedSharedPreferences.getString(KEY_API_KEY, null)
        
        if (apiKey != null) {
            // Increment usage count
            val currentUsage = encryptedSharedPreferences.getInt(KEY_USAGE_COUNT, 0)
            encryptedSharedPreferences.edit()
                .putInt(KEY_USAGE_COUNT, currentUsage + 1)
                .apply()
            
            // Validate key integrity
            if (!validateApiKeyIntegrity(apiKey)) {
                clearApiKey()
                return null
            }
        }
        
        return apiKey
    }
    
    fun validateApiKey(): Boolean {
        val apiKey = getApiKey() ?: return false
        return isValidApiKeyFormat(apiKey) && validateApiKeyIntegrity(apiKey)
    }
    
    fun rotateApiKey(newApiKey: String) {
        // Store the new key
        storeApiKey(newApiKey)
        
        // Clear old key data
        encryptedSharedPreferences.edit()
            .remove(KEY_API_KEY_HASH)
            .remove(KEY_CREATED_AT)
            .remove(KEY_USAGE_COUNT)
            .apply()
    }
    
    fun clearApiKey() {
        encryptedSharedPreferences.edit { clear() }
    }
    
    fun getApiKeyMetadata(): ApiKeyMetadata? {
        val apiKey = encryptedSharedPreferences.getString(KEY_API_KEY, null) ?: return null
        
        return ApiKeyMetadata(
            createdAt = encryptedSharedPreferences.getLong(KEY_CREATED_AT, 0),
            usageCount = encryptedSharedPreferences.getInt(KEY_USAGE_COUNT, 0),
            isValid = validateApiKeyIntegrity(apiKey)
        )
    }
    
    private fun isValidApiKeyFormat(apiKey: String): Boolean {
        // CoinGecko API keys start with "CG-" and are typically 28+ characters
        return apiKey.startsWith("CG-") && apiKey.length >= 25
    }
    
    @RequiresApi(Build.VERSION_CODES.O)
    private fun hashApiKey(apiKey: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(apiKey.toByteArray())
        return Base64.getEncoder().encodeToString(hash)
    }
    
    @RequiresApi(Build.VERSION_CODES.O)
    private fun validateApiKeyIntegrity(apiKey: String): Boolean {
        val storedHash = encryptedSharedPreferences.getString(KEY_API_KEY_HASH, null) ?: return false
        val currentHash = hashApiKey(apiKey)
        return storedHash == currentHash
    }
    
    data class ApiKeyMetadata(
        val createdAt: Long,
        val usageCount: Int,
        val isValid: Boolean
    )
    
    companion object {
        private const val KEY_API_KEY = "api_key"
        private const val KEY_API_KEY_HASH = "api_key_hash"
        private const val KEY_CREATED_AT = "created_at"
        private const val KEY_USAGE_COUNT = "usage_count"
    }
} 