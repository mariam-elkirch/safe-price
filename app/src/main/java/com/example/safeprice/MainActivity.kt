package com.example.safeprice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.safeprice.data.local.SecureInitializationService
import com.example.safeprice.presentation.bitcoin.BitcoinScreen
import com.example.safeprice.security.SecurityUtils
import com.example.safeprice.ui.theme.SafePriceTheme
import com.example.safeprice.worker.WorkManagerScheduler
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    @Inject
    lateinit var workManagerScheduler: WorkManagerScheduler
    
    @Inject
    lateinit var secureInitializationService: SecureInitializationService
    
    @Inject
    lateinit var securityUtils: SecurityUtils
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize API key securely
        initializeApiKey()
        
        // Schedule periodic Bitcoin price updates
        workManagerScheduler.scheduleBitcoinPriceWork()
        
        setContent {
            SafePriceTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BitcoinScreen(
                        secureInitializationService = secureInitializationService,
                        securityUtils = securityUtils
                    )
                }
            }
        }
    }
    
    private fun initializeApiKey() {
        // Only initialize if not already configured
        if (!secureInitializationService.isApiKeyConfigured()) {
            // Initialize with the CoinGecko API key
            val apiKey = "CG-Np7teECgVXy7WK8h9PkJYYKH"
            val success = secureInitializationService.initializeApiKey(apiKey)
            
            if (!success) {
                // Handle initialization failure
                // In a real app, you might show an error dialog or retry
            }
        }
    }
}