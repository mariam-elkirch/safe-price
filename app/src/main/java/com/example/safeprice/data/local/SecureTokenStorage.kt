package com.example.safeprice.data.local

import android.annotation.SuppressLint
import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import androidx.core.content.edit

@Singleton
class SecureTokenStorage @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()
    
    private val encryptedSharedPreferences = EncryptedSharedPreferences.create(
        context,
        "secure_tokens",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
    
    fun storeApiKey(apiKey: String) {
        encryptedSharedPreferences.edit {
            putString(KEY_API_KEY, apiKey)
        }
    }
    
    fun getApiKey(): String? {
        return encryptedSharedPreferences.getString(KEY_API_KEY, null)
    }
    
    fun storeBearerToken(token: String) {
        encryptedSharedPreferences.edit {
            putString(KEY_BEARER_TOKEN, token)
        }
    }
    
    fun getBearerToken(): String? {
        return encryptedSharedPreferences.getString(KEY_BEARER_TOKEN, null)
    }
    
    fun clearTokens() {
        encryptedSharedPreferences.edit { clear() }
    }
    
    companion object {
        private const val KEY_API_KEY = "api_key"
        private const val KEY_BEARER_TOKEN = "bearer_token"
    }
} 