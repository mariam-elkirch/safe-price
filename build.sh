#!/bin/bash

# SafePrice - Secure Bitcoin Price Tracker Build Script

echo "🚀 Building SafePrice - Secure Bitcoin Price Tracker"
echo "=================================================="

# Clean the project
echo "🧹 Cleaning project..."
./gradlew clean

# Run tests
echo "🧪 Running tests..."
./gradlew test

# Build debug APK
echo "📱 Building debug APK..."
./gradlew assembleDebug

# Build release APK (if needed)
echo "🔒 Building release APK..."
./gradlew assembleRelease

echo "✅ Build completed successfully!"
echo ""
echo "📁 APK files location:"
echo "   Debug: app/build/outputs/apk/debug/app-debug.apk"
echo "   Release: app/build/outputs/apk/release/app-release.apk"
echo ""
echo "🔧 To install on device:"
echo "   adb install app/build/outputs/apk/debug/app-debug.apk" 