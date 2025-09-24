package com.rodzicplaner.settings

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PerformanceSettings @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences("performance_settings", Context.MODE_PRIVATE)

    var enablePerformanceMonitoring: Boolean
        get() = prefs.getBoolean("enable_performance_monitoring", true)
        set(value) = prefs.edit().putBoolean("enable_performance_monitoring", value).apply()

    var enableMemoryOptimization: Boolean
        get() = prefs.getBoolean("enable_memory_optimization", true)
        set(value) = prefs.edit().putBoolean("enable_memory_optimization", value).apply()

    var enableImageOptimization: Boolean
        get() = prefs.getBoolean("enable_image_optimization", true)
        set(value) = prefs.edit().putBoolean("enable_image_optimization", value).apply()

    var enableDatabaseOptimization: Boolean
        get() = prefs.getBoolean("enable_database_optimization", true)
        set(value) = prefs.edit().putBoolean("enable_database_optimization", value).apply()

    var enableCacheOptimization: Boolean
        get() = prefs.getBoolean("enable_cache_optimization", true)
        set(value) = prefs.edit().putBoolean("enable_cache_optimization", value).apply()

    var enableNetworkOptimization: Boolean
        get() = prefs.getBoolean("enable_network_optimization", true)
        set(value) = prefs.edit().putBoolean("enable_network_optimization", value).apply()

    var maxImageSize: Int
        get() = prefs.getInt("max_image_size", 1024 * 1024) // 1MB
        set(value) = prefs.edit().putInt("max_image_size", value).apply()

    var maxImageDimension: Int
        get() = prefs.getInt("max_image_dimension", 1920)
        set(value) = prefs.edit().putInt("max_image_dimension", value).apply()

    var imageCompressionQuality: Int
        get() = prefs.getInt("image_compression_quality", 85)
        set(value) = prefs.edit().putInt("image_compression_quality", value).apply()

    var maxCacheSize: Long
        get() = prefs.getLong("max_cache_size", 100 * 1024 * 1024) // 100MB
        set(value) = prefs.edit().putLong("max_cache_size", value).apply()

    var cacheTTL: Long
        get() = prefs.getLong("cache_ttl", 3600000) // 1 hour
        set(value) = prefs.edit().putLong("cache_ttl", value).apply()

    var maxMemoryUsage: Int
        get() = prefs.getInt("max_memory_usage", 80) // 80%
        set(value) = prefs.edit().putInt("max_memory_usage", value).apply()

    var enableAutoOptimization: Boolean
        get() = prefs.getBoolean("enable_auto_optimization", true)
        set(value) = prefs.edit().putBoolean("enable_auto_optimization", value).apply()

    var optimizationFrequency: Long
        get() = prefs.getLong("optimization_frequency", 86400000) // 24 hours
        set(value) = prefs.edit().putLong("optimization_frequency", value).apply()

    var enableDebugLogging: Boolean
        get() = prefs.getBoolean("enable_debug_logging", false)
        set(value) = prefs.edit().putBoolean("enable_debug_logging", value).apply()

    var enableCrashReporting: Boolean
        get() = prefs.getBoolean("enable_crash_reporting", true)
        set(value) = prefs.edit().putBoolean("enable_crash_reporting", value).apply()

    var enableAnalytics: Boolean
        get() = prefs.getBoolean("enable_analytics", true)
        set(value) = prefs.edit().putBoolean("enable_analytics", value).apply()

    var enableBatteryOptimization: Boolean
        get() = prefs.getBoolean("enable_battery_optimization", true)
        set(value) = prefs.edit().putBoolean("enable_battery_optimization", value).apply()

    var enableBackgroundSync: Boolean
        get() = prefs.getBoolean("enable_background_sync", true)
        set(value) = prefs.edit().putBoolean("enable_background_sync", value).apply()

    var syncFrequency: Int
        get() = prefs.getInt("sync_frequency", 30) // 30 minutes
        set(value) = prefs.edit().putInt("sync_frequency", value).apply()

    var enablePushNotifications: Boolean
        get() = prefs.getBoolean("enable_push_notifications", true)
        set(value) = prefs.edit().putBoolean("enable_push_notifications", value).apply()

    var enableHapticFeedback: Boolean
        get() = prefs.getBoolean("enable_haptic_feedback", true)
        set(value) = prefs.edit().putBoolean("enable_haptic_feedback", value).apply()

    var enableAnimations: Boolean
        get() = prefs.getBoolean("enable_animations", true)
        set(value) = prefs.edit().putBoolean("enable_animations", value).apply()

    var animationDuration: Int
        get() = prefs.getInt("animation_duration", 300) // 300ms
        set(value) = prefs.edit().putInt("animation_duration", value).apply()

    fun resetToDefaults() {
        prefs.edit().clear().apply()
    }

    fun getAllSettings(): Map<String, Any> {
        return prefs.all
    }

    fun updateSettings(settings: Map<String, Any>) {
        val editor = prefs.edit()
        settings.forEach { (key, value) ->
            when (value) {
                is Boolean -> editor.putBoolean(key, value)
                is Int -> editor.putInt(key, value)
                is Long -> editor.putLong(key, value)
                is Float -> editor.putFloat(key, value)
                is String -> editor.putString(key, value)
            }
        }
        editor.apply()
    }
}
