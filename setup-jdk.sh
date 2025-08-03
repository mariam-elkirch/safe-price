#!/bin/bash

echo "🔧 Setting up Java Development Kit for SafePrice"
echo "================================================"

# Check if Android Studio JDK exists
ANDROID_STUDIO_JDK="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
if [ -d "$ANDROID_STUDIO_JDK" ]; then
    echo "✅ Found Android Studio JDK at: $ANDROID_STUDIO_JDK"
    export JAVA_HOME="$ANDROID_STUDIO_JDK"
    export PATH=$JAVA_HOME/bin:$PATH
    echo "✅ JAVA_HOME set to: $JAVA_HOME"
else
    echo "❌ Android Studio JDK not found at: $ANDROID_STUDIO_JDK"
    echo ""
    echo "📋 Please install a JDK using one of these methods:"
    echo ""
    echo "1. Install Homebrew and JDK 11:"
    echo "   /bin/bash -c \"\$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)\""
    echo "   brew install openjdk@11"
    echo ""
    echo "2. Download JDK 11 from: https://adoptium.net/temurin/releases/"
    echo ""
    echo "3. Use Android Studio's embedded JDK (if Android Studio is installed)"
    echo ""
    exit 1
fi

# Verify Java installation
echo ""
echo "🔍 Verifying Java installation..."
java -version
javac -version

echo ""
echo "✅ Java setup complete! You can now run:"
echo "   ./gradlew build"
echo "   ./gradlew test" 