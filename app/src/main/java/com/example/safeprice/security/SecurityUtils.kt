package com.example.safeprice.security

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecurityUtils @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    fun isDeviceSecure(): Boolean {
        return !isRooted() && !isEmulator() && !isDebugMode()
    }
    
    fun isRooted(): Boolean {
        val buildTags = Build.TAGS
        if (buildTags != null && buildTags.contains("test-keys")) {
            return true
        }
        
        // Check for common root paths
        val rootPaths = arrayOf(
            "/system/app/Superuser.apk",
            "/sbin/su",
            "/system/bin/su",
            "/system/xbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su"
        )
        
        for (path in rootPaths) {
            if (File(path).exists()) {
                return true
            }
        }
        
        // Check if su command is available
        return try {
            Runtime.getRuntime().exec(arrayOf("which", "su"))
            true
        } catch (e: Exception) {
            false
        }
    }
    
    fun isEmulator(): Boolean {
        return (Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.MANUFACTURER.contains("Genymotion")
                || (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
                || "google_sdk" == Build.PRODUCT)
    }
    
    fun isDebugMode(): Boolean {
        return (context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
    }
    
    fun isDeveloperModeEnabled(): Boolean {
        return Settings.Global.getInt(
            context.contentResolver,
            Settings.Global.ADB_ENABLED, 0
        ) == 1
    }
    
    fun validateAppSignature(): Boolean {
        return try {
            val packageInfo = context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.GET_SIGNATURES
            )
            
            // Handle nullable signatures array safely
            val signatures = packageInfo.signatures
            signatures?.isNotEmpty() == true
        } catch (e: Exception) {
            false
        }
    }
    
    fun getSecurityReport(): SecurityReport {
        return SecurityReport(
            isRooted = isRooted(),
            isEmulator = isEmulator(),
            isDebugMode = isDebugMode(),
            isDeveloperModeEnabled = isDeveloperModeEnabled(),
            isValidSignature = validateAppSignature(),
            androidVersion = Build.VERSION.SDK_INT,
            deviceModel = Build.MODEL,
            manufacturer = Build.MANUFACTURER
        )
    }
    
    data class SecurityReport(
        val isRooted: Boolean,
        val isEmulator: Boolean,
        val isDebugMode: Boolean,
        val isDeveloperModeEnabled: Boolean,
        val isValidSignature: Boolean,
        val androidVersion: Int,
        val deviceModel: String,
        val manufacturer: String
    ) {
        val isSecure: Boolean
            get() = !isRooted && !isEmulator && !isDebugMode && isValidSignature
    }
} 