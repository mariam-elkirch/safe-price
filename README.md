# SafePrice - Secure Bitcoin Price Tracker

A secure Android application built with Jetpack Compose that fetches and displays live Bitcoin prices using the CoinGecko API. The app implements modern Android development best practices with a focus on network security and data protection.

## Features

- **Live Bitcoin Price**: Real-time Bitcoin price fetching from CoinGecko API
- **Secure Network Communication**: HTTPS with proper TLS validation
- **Encrypted Storage**: Secure token storage using EncryptedSharedPreferences
- **Periodic Updates**: Background price updates every 15 minutes using WorkManager
- **Modern UI**: Clean Material 3 design with Jetpack Compose
- **MVI Architecture**: Model-View-Intent pattern for clean separation of concerns
- **Dependency Injection**: Hilt for dependency management

## Architecture

The app follows Clean Architecture principles with the following structure:

```
app/src/main/java/com/example/safeprice/
├── data/
│   ├── local/
│   │   └── SecureTokenStorage.kt
│   ├── remote/
│   │   ├── BitcoinApiService.kt
│   │   └── model/
│   │       └── BitcoinPriceResponse.kt
│   └── repository/
│       └── BitcoinRepositoryImpl.kt
├── domain/
│   ├── model/
│   │   └── BitcoinPrice.kt
│   ├── repository/
│   │   └── BitcoinRepository.kt
│   └── usecase/
│       └── GetBitcoinPriceUseCase.kt
├── presentation/
│   └── bitcoin/
│       ├── BitcoinIntent.kt
│       ├── BitcoinScreen.kt
│       ├── BitcoinState.kt
│       └── BitcoinViewModel.kt
├── worker/
│   ├── BitcoinPriceWorker.kt
│   └── WorkManagerScheduler.kt
├── di/
│   └── AppModule.kt
├── MainActivity.kt
└── SafePriceApplication.kt
```

## Security Features

### Network Security
- **HTTPS Only**: All network requests use HTTPS
- **TLS Validation**: Proper certificate validation
- **Network Security Config**: Custom SSL/TLS configuration
- **Certificate Pinning**: Ready for production certificate pinning

### Data Security
- **Encrypted SharedPreferences**: Secure storage for API keys and tokens
- **AES-256 Encryption**: Military-grade encryption for sensitive data
- **Secure Key Management**: Android Keystore integration

### API Security
- **Bearer Token Authentication**: Secure API authentication
- **API Key Management**: Encrypted storage of API keys
- **Request Headers**: Proper security headers for API requests

## Technologies Used

- **Kotlin**: Primary programming language
- **Jetpack Compose**: Modern UI toolkit
- **Ktor Client**: HTTP client for network requests
- **Hilt**: Dependency injection
- **WorkManager**: Background task scheduling
- **EncryptedSharedPreferences**: Secure data storage
- **Material 3**: Design system
- **Coroutines**: Asynchronous programming
- **Flow**: Reactive streams

## Setup Instructions

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd SafePrice
   ```

2. **Open in Android Studio**
   - Open Android Studio
   - Select "Open an existing project"
   - Navigate to the SafePrice directory and select it

3. **Build and Run**
   - Sync the project with Gradle files
   - Connect an Android device or start an emulator
   - Click the "Run" button or press Shift+F10

## API Configuration

The app uses the CoinGecko public API. For production use:

1. **Get API Key**: Register at [CoinGecko](https://www.coingecko.com/en/api)
2. **Update API Key**: Replace the demo API key in `BitcoinApiService.kt`
3. **Enable Certificate Pinning**: Uncomment and configure certificate pinning in `network_security_config.xml`

## WorkManager Configuration

The app automatically schedules Bitcoin price updates every 15 minutes. The worker:
- Requires network connectivity
- Uses exponential backoff for retries
- Runs in the background with proper constraints

## Security Best Practices Implemented

1. **Network Security**
   - HTTPS enforcement
   - Certificate validation
   - Network security configuration
   - Certificate pinning (ready for production)

2. **Data Security**
   - Encrypted storage for sensitive data
   - Secure key management
   - No hardcoded secrets

3. **API Security**
   - Bearer token authentication
   - Secure header management
   - Error handling without exposing sensitive information

4. **App Security**
   - No cleartext traffic
   - Proper permission handling
   - Secure WorkManager configuration

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Disclaimer

This app is for educational purposes and demonstrates secure Android development practices. Always follow your organization's security policies and guidelines when implementing similar features in production applications. 