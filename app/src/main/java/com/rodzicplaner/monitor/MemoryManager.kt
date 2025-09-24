package com.rodzicplaner.monitor

import android.app.ActivityManager
import android.content.Context
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MemoryManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    private val memoryInfo = ActivityManager.MemoryInfo()

    fun getMemoryInfo(): MemoryInfo {
        activityManager.getMemoryInfo(memoryInfo)
        
        return MemoryInfo(
            totalMemory = memoryInfo.totalMem,
            availableMemory = memoryInfo.availMem,
            usedMemory = memoryInfo.totalMem - memoryInfo.availMem,
            memoryThreshold = memoryInfo.threshold,
            lowMemory = memoryInfo.lowMemory,
            memoryPercentage = ((memoryInfo.totalMem - memoryInfo.availMem).toDouble() / memoryInfo.totalMem * 100).toInt()
        )
    }

    fun isLowMemory(): Boolean {
        activityManager.getMemoryInfo(memoryInfo)
        return memoryInfo.lowMemory
    }

    fun getMemoryUsagePercentage(): Int {
        activityManager.getMemoryInfo(memoryInfo)
        return ((memoryInfo.totalMem - memoryInfo.availMem).toDouble() / memoryInfo.totalMem * 100).toInt()
    }

    fun logMemoryUsage(tag: String) {
        val memoryInfo = getMemoryInfo()
        Log.d("MemoryManager", "$tag - Memory usage: ${memoryInfo.memoryPercentage}% (${memoryInfo.usedMemory / 1024 / 1024}MB used, ${memoryInfo.availableMemory / 1024 / 1024}MB available)")
        
        if (memoryInfo.lowMemory) {
            Log.w("MemoryManager", "$tag - Low memory warning!")
        }
        
        if (memoryInfo.memoryPercentage > 80) {
            Log.w("MemoryManager", "$tag - High memory usage: ${memoryInfo.memoryPercentage}%")
        }
    }

    fun getMemoryRecommendations(): List<String> {
        val memoryInfo = getMemoryInfo()
        val recommendations = mutableListOf<String>()
        
        if (memoryInfo.lowMemory) {
            recommendations.add("Low memory detected. Consider closing unused apps.")
        }
        
        if (memoryInfo.memoryPercentage > 80) {
            recommendations.add("High memory usage. Consider clearing cache.")
        }
        
        if (memoryInfo.memoryPercentage > 90) {
            recommendations.add("Very high memory usage. Consider restarting the app.")
        }
        
        if (memoryInfo.availableMemory < 100 * 1024 * 1024) { // Less than 100MB available
            recommendations.add("Very low available memory. Consider freeing up space.")
        }
        
        return recommendations
    }

    fun shouldClearCache(): Boolean {
        val memoryInfo = getMemoryInfo()
        return memoryInfo.memoryPercentage > 75 || memoryInfo.lowMemory
    }

    fun shouldReduceImageQuality(): Boolean {
        val memoryInfo = getMemoryInfo()
        return memoryInfo.memoryPercentage > 60
    }

    fun shouldLimitConcurrentOperations(): Boolean {
        val memoryInfo = getMemoryInfo()
        return memoryInfo.memoryPercentage > 70
    }
}

data class MemoryInfo(
    val totalMemory: Long,
    val availableMemory: Long,
    val usedMemory: Long,
    val memoryThreshold: Long,
    val lowMemory: Boolean,
    val memoryPercentage: Int
)
