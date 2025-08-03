package com.example.safeprice

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.safeprice.data.local.SecureTokenStorage
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class SecureTokenStorageTest {
    
    private lateinit var secureTokenStorage: SecureTokenStorage
    private lateinit var context: Context
    private lateinit var masterKey: MasterKey
    private lateinit var encryptedSharedPreferences: SharedPreferences
    private lateinit var editor: SharedPreferences.Editor
    
    @Before
    fun setup() {
        context = mockk()
        masterKey = mockk()
        encryptedSharedPreferences = mockk()
        editor = mockk(relaxed = true)
        
        // Mock static methods
        mockkStatic(MasterKey.Builder::class)
        mockkStatic(EncryptedSharedPreferences::class)
        
        val masterKeyBuilder = mockk<MasterKey.Builder>()
        every { MasterKey.Builder(context) } returns masterKeyBuilder
        every { masterKeyBuilder.setKeyScheme(any()) } returns masterKeyBuilder
        every { masterKeyBuilder.build() } returns masterKey
        
        // Fix the EncryptedSharedPreferences.create call
        every { 
            EncryptedSharedPreferences.create(
                context,
                "secure_tokens",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } returns encryptedSharedPreferences
        
        every { encryptedSharedPreferences.edit() } returns editor
        every { editor.putString(any(), any()) } returns editor
        every { editor.apply() } returns Unit
        every { editor.clear() } returns editor
        
        secureTokenStorage = SecureTokenStorage(context)
    }
    
    @Test
    fun `storeApiKey saves API key correctly`() {
        // Given
        val apiKey = "test-api-key"
        
        // When
        secureTokenStorage.storeApiKey(apiKey)
        
        // Then
        verify { editor.putString("api_key", apiKey) }
        verify { editor.apply() }
    }
    
    @Test
    fun `getApiKey returns stored API key`() {
        // Given
        val apiKey = "test-api-key"
        every { encryptedSharedPreferences.getString("api_key", null) } returns apiKey
        
        // When
        val result = secureTokenStorage.getApiKey()
        
        // Then
        assertEquals(apiKey, result)
    }
    
    @Test
    fun `getApiKey returns null when no key stored`() {
        // Given
        every { encryptedSharedPreferences.getString("api_key", null) } returns null
        
        // When
        val result = secureTokenStorage.getApiKey()
        
        // Then
        assertNull(result)
    }
    
    @Test
    fun `storeBearerToken saves bearer token correctly`() {
        // Given
        val bearerToken = "test-bearer-token"
        
        // When
        secureTokenStorage.storeBearerToken(bearerToken)
        
        // Then
        verify { editor.putString("bearer_token", bearerToken) }
        verify { editor.apply() }
    }
    
    @Test
    fun `getBearerToken returns stored bearer token`() {
        // Given
        val bearerToken = "test-bearer-token"
        every { encryptedSharedPreferences.getString("bearer_token", null) } returns bearerToken
        
        // When
        val result = secureTokenStorage.getBearerToken()
        
        // Then
        assertEquals(bearerToken, result)
    }
    
    @Test
    fun `getBearerToken returns null when no token stored`() {
        // Given
        every { encryptedSharedPreferences.getString("bearer_token", null) } returns null
        
        // When
        val result = secureTokenStorage.getBearerToken()
        
        // Then
        assertNull(result)
    }
    
    @Test
    fun `clearTokens clears all stored tokens`() {
        // When
        secureTokenStorage.clearTokens()
        
        // Then
        verify { editor.clear() }
        verify { editor.apply() }
    }
} 