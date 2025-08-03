package com.example.safeprice.presentation.bitcoin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.safeprice.data.local.SecureInitializationService
import com.example.safeprice.security.SecurityUtils
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BitcoinScreen(
    viewModel: BitcoinViewModel = hiltViewModel(),
    secureInitializationService: SecureInitializationService,
    securityUtils: SecurityUtils
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val apiKeyStatus by remember { mutableStateOf(secureInitializationService.getApiKeyStatus()) }
    val securityReport by remember { mutableStateOf(securityUtils.getSecurityReport()) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SafePrice - Bitcoin") },
                actions = {
                    IconButton(
                        onClick = { viewModel.processIntent(BitcoinIntent.RefreshBitcoinPrice) }
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            
            // Security Status Card
            SecurityStatusCard(securityReport, apiKeyStatus)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Bitcoin Price Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Bitcoin Price",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    when {
                        state.isLoading -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Fetching latest price...",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        state.error != null -> {
                            Text(
                                text = "Error",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = state.error!!,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.processIntent(BitcoinIntent.RefreshBitcoinPrice) }
                            ) {
                                Text("Retry")
                            }
                        }
                        state.bitcoinPrice != null -> {
                            Text(
                                text = "$${String.format("%.2f", state.bitcoinPrice!!.price)}",
                                style = MaterialTheme.typography.displayLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Text(
                                text = "USD",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        else -> {
                            Text(
                                text = "No data available",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            
            // Last Updated Info
            state.lastUpdated?.let { timestamp ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Last Updated",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatTimestamp(timestamp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SecurityStatusCard(
    securityReport: SecurityUtils.SecurityReport,
    apiKeyStatus: SecureInitializationService.ApiKeyStatus
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (securityReport.isSecure) 
                MaterialTheme.colorScheme.primaryContainer 
            else 
                MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (securityReport.isSecure) Icons.Default.CheckCircle else Icons.Default.Warning,
                    contentDescription = "Security Status",
                    tint = if (securityReport.isSecure) 
                        MaterialTheme.colorScheme.onPrimaryContainer 
                    else 
                        MaterialTheme.colorScheme.onErrorContainer
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (securityReport.isSecure) "Security Status: Secure" else "Security Status: Warning",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (securityReport.isSecure) 
                        MaterialTheme.colorScheme.onPrimaryContainer 
                    else 
                        MaterialTheme.colorScheme.onErrorContainer
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            SecurityFeatureItem("API Key: ${if (apiKeyStatus is SecureInitializationService.ApiKeyStatus.Valid) "Valid" else "Invalid"}")
            SecurityFeatureItem("Device Rooted: ${if (securityReport.isRooted) "Yes" else "No"}")
            SecurityFeatureItem("Emulator: ${if (securityReport.isEmulator) "Yes" else "No"}")
            SecurityFeatureItem("Debug Mode: ${if (securityReport.isDebugMode) "Yes" else "No"}")
            SecurityFeatureItem("App Signature: ${if (securityReport.isValidSignature) "Valid" else "Invalid"}")
            
            if (apiKeyStatus is SecureInitializationService.ApiKeyStatus.Valid) {
                SecurityFeatureItem("API Key Usage: ${apiKeyStatus.usageCount} times")
                SecurityFeatureItem("Created: ${formatTimestamp(apiKeyStatus.createdAt)}")
            }
        }
    }
}

@Composable
private fun SecurityFeatureItem(text: String) {
    Row(
        modifier = Modifier.padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "•",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm:ss", Locale.getDefault())
    return dateFormat.format(Date(timestamp))
} 