package com.rodzicplaner.optimizer

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NetworkOptimizer @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    fun getNetworkType(): NetworkType {
        val network = connectivityManager.activeNetwork ?: return NetworkType.NONE
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return NetworkType.NONE

        return when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkType.WIFI
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkType.CELLULAR
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkType.ETHERNET
            else -> NetworkType.UNKNOWN
        }
    }

    fun isConnected(): Boolean {
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun isWifiConnected(): Boolean {
        return getNetworkType() == NetworkType.WIFI
    }

    fun isCellularConnected(): Boolean {
        return getNetworkType() == NetworkType.CELLULAR
    }

    fun shouldUseHighQualityImages(): Boolean {
        return isWifiConnected()
    }

    fun shouldSyncData(): Boolean {
        return isConnected() && (isWifiConnected() || isCellularConnected())
    }

    fun shouldDownloadLargeFiles(): Boolean {
        return isWifiConnected()
    }

    fun shouldUploadData(): Boolean {
        return isWifiConnected()
    }

    fun getOptimalImageQuality(): ImageQuality {
        return when (getNetworkType()) {
            NetworkType.WIFI -> ImageQuality.HIGH
            NetworkType.CELLULAR -> ImageQuality.MEDIUM
            NetworkType.ETHERNET -> ImageQuality.HIGH
            else -> ImageQuality.LOW
        }
    }

    fun getOptimalSyncFrequency(): SyncFrequency {
        return when (getNetworkType()) {
            NetworkType.WIFI -> SyncFrequency.HIGH
            NetworkType.CELLULAR -> SyncFrequency.MEDIUM
            NetworkType.ETHERNET -> SyncFrequency.HIGH
            else -> SyncFrequency.LOW
        }
    }

    fun getOptimalBatchSize(): Int {
        return when (getNetworkType()) {
            NetworkType.WIFI -> 100
            NetworkType.CELLULAR -> 50
            NetworkType.ETHERNET -> 100
            else -> 25
        }
    }

    fun shouldCompressData(): Boolean {
        return isCellularConnected()
    }

    fun getOptimalTimeout(): Long {
        return when (getNetworkType()) {
            NetworkType.WIFI -> 30000L // 30 seconds
            NetworkType.CELLULAR -> 60000L // 60 seconds
            NetworkType.ETHERNET -> 30000L // 30 seconds
            else -> 120000L // 120 seconds
        }
    }

    fun logNetworkStatus(tag: String) {
        val networkType = getNetworkType()
        val isConnected = isConnected()
        
        Log.d("NetworkOptimizer", "$tag - Network: $networkType, Connected: $isConnected")
        
        if (!isConnected) {
            Log.w("NetworkOptimizer", "$tag - No network connection")
        }
    }

    fun getNetworkRecommendations(): List<String> {
        val recommendations = mutableListOf<String>()
        val networkType = getNetworkType()
        
        when (networkType) {
            NetworkType.NONE -> {
                recommendations.add("No network connection. Some features may be unavailable.")
            }
            NetworkType.CELLULAR -> {
                recommendations.add("Using cellular data. Large downloads may consume data.")
                recommendations.add("Consider using Wi-Fi for better performance.")
            }
            NetworkType.WIFI -> {
                recommendations.add("Connected to Wi-Fi. Full functionality available.")
            }
            NetworkType.ETHERNET -> {
                recommendations.add("Connected via Ethernet. Full functionality available.")
            }
            NetworkType.UNKNOWN -> {
                recommendations.add("Unknown network type. Some features may be limited.")
            }
        }
        
        return recommendations
    }

    fun shouldRetryRequest(attempt: Int): Boolean {
        val networkType = getNetworkType()
        val maxRetries = when (networkType) {
            NetworkType.WIFI -> 3
            NetworkType.CELLULAR -> 2
            NetworkType.ETHERNET -> 3
            else -> 1
        }
        
        return attempt < maxRetries && isConnected()
    }

    fun getRetryDelay(attempt: Int): Long {
        val baseDelay = when (getNetworkType()) {
            NetworkType.WIFI -> 1000L
            NetworkType.CELLULAR -> 2000L
            NetworkType.ETHERNET -> 1000L
            else -> 5000L
        }
        
        return baseDelay * (attempt + 1) // Exponential backoff
    }
}

enum class NetworkType {
    NONE,
    WIFI,
    CELLULAR,
    ETHERNET,
    UNKNOWN
}

enum class ImageQuality {
    LOW,
    MEDIUM,
    HIGH
}

enum class SyncFrequency {
    LOW,
    MEDIUM,
    HIGH
}
